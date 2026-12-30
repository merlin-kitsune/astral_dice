package com.merlinkitsune.astral_dice.shop;

import com.google.gson.JsonParser;
import com.merlinkitsune.astral_dice.client.ChipResearchDisplay;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
import net.minecraft.core.Holder;
import net.minecraft.tags.TagKey;
import net.minecraft.world.item.Item;

import java.io.IOException;
import java.lang.reflect.Proxy;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Optional;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;

public final class ChipResearchTest {
    private record Topic(String tag, int bit, School school) {}

    private static final Map<String, Topic> TOPICS = Map.of(
            "starlight", new Topic("school_starlight", 1, School.STARLIGHT),
            "healing", new Topic("school_healing", 2, School.HEALING),
            "mark", new Topic("school_mark", 4, School.MARK),
            "charge", new Topic("school_charge", 8, School.CHARGE),
            "advanced", new Topic("exclusive_chips", 16, School.GENERIC));

    private static void check(boolean condition, String reason) {
        if (!condition) throw new AssertionError(reason);
    }

    // A reload can change tags without replacing the holder.
    @SuppressWarnings("unchecked")
    private static Holder<Item> holder(Set<String> tags) {
        return (Holder<Item>) Proxy.newProxyInstance(Holder.class.getClassLoader(), new Class<?>[]{Holder.class},
                (proxy, method, args) -> {
                    if (method.getName().equals("is") && args[0] instanceof TagKey<?> tag)
                        return tags.contains(tag.location().toString());
                    throw new AssertionError(method);
                });
    }

    private static void testSavedPage() {
        var first = ChipShopCatalog.byId("bank_card_high_chip").orElseThrow();
        var last = ChipShopCatalog.byId("airbag_chip").orElseThrow();
        var replacement = ChipShopCatalog.byId("perfect_branch_chip").orElseThrow();
        var retained = List.of(Optional.<ChipShopCatalog.Entry>empty(), Optional.of(first), Optional.of(last));
        var tooFew = ChipSchoolRules.fillPage(new ArrayList<>(List.of(last)), retained, (pool, i) -> pool.get(0));
        check(tooFew.equals(retained), "empty slot must not move either retained offer");
        var ids = tooFew.stream().map(entry -> entry.map(ChipShopCatalog.Entry::id).orElse("")).toList();
        var sparse = ChipShopState.EMPTY.withOfferIds(ids, "test");
        check(sparse.offerTier(0) == 0 && sparse.offerTier(1) == first.tier()
                && sparse.offerTier(2) == last.tier(), "saved offer positions");
        var refill = ChipSchoolRules.fillPage(new ArrayList<>(List.of(last, replacement)), retained, (pool, slot) -> {
            check(slot == 0 && pool.size() == 1, "only the missing slot needs a draw");
            return pool.get(0);
        });
        check(refill.get(0).orElseThrow().equals(replacement) && refill.subList(1, 3).equals(retained.subList(1, 3)),
                "a temporarily hidden offer must remain in place when its school is absent from the pool");
    }

    public static void main(String[] args) throws IOException {
        com.merlinkitsune.astral_dice.event.TooltipLinesTest.run(
                Path.of(args[0]).resolve("../../../../assets/astral_dice/lang").normalize());
        com.merlinkitsune.astral_dice.loot.FlashLootTest.run();
        com.merlinkitsune.astral_dice.item.DiceUpgradeTest.run();
        com.merlinkitsune.astral_dice.research.TerminalTest.run();
        StarlightExchangeTest.run();
        com.merlinkitsune.astral_dice.item.chip.CompanionChipTest.run();
        com.merlinkitsune.astral_dice.apiimpl.ActorTargetTest.run();
        com.merlinkitsune.astral_dice.event.EventOfferTest.run();
        com.merlinkitsune.astral_dice.item.sign.ActorLockTest.run();
        com.merlinkitsune.astral_dice.item.card.ActorCardRoundTest.run();
        com.merlinkitsune.astral_dice.item.card.CardSettlementTest.run();
        com.merlinkitsune.astral_dice.item.FriendlyHealingTest.run();
        com.merlinkitsune.astral_dice.combat.CompanionRivalTest.run();
        check(ChipResearch.values().length == TOPICS.size(), "topic count");
        Map<String, Topic> requirements = new HashMap<>();
        for (ChipResearch research : ChipResearch.values()) {
            Topic expected = TOPICS.get(research.id());
            check(expected != null, research.id());
            String json = Files.readString(Path.of(args[0], expected.tag + ".json"));
            for (var value : JsonParser.parseString(json).getAsJsonObject().getAsJsonArray("values")) {
                String key = value.getAsString();
                check(requirements.put(key, expected) == null, "duplicate or overlapping tags " + key);
            }
            for (int mask = 0; mask < 32; mask++) {
                int old = mask | 256;
                check(research.change(old, true) == (old | expected.bit), "grant " + research);
                check(research.change(old, false) == (old & ~expected.bit), "revoke " + research);
            }
        }

        Set<String> catalog = new HashSet<>();
        int locked = 0;
        for (var entry : ChipShopCatalog.entries()) {
            String key = "astral_dice:" + entry.id();
            check(catalog.add(key), "duplicate " + key);
            Topic topic = requirements.get(key);
            if (topic != null) locked++;
            Holder<Item> item = holder(topic == null ? Set.of() : Set.of("astral_dice:" + topic.tag));
            for (int mask = 0; mask < 32; mask++) {
                School actual = ChipResearch.permittedSchool(mask, item);
                School expected = topic == null ? School.GENERIC : (mask & topic.bit) != 0 ? topic.school : null;
                check(actual == expected, key + " mask " + mask + " expected " + expected + " got " + actual);
            }
        }
        check(catalog.containsAll(requirements.keySet()), "unknown tagged chip");
        check(locked > 0 && locked < catalog.size(), "expected both free and locked chips");

        Set<String> tags = new HashSet<>();
        Holder<Item> item = holder(tags);
        check(ChipResearch.permittedSchool(0, item) == School.GENERIC, "untagged");
        tags.add("astral_dice:school_charge");
        check(ChipResearch.permittedSchool(0, item) == null, "added a tag");
        tags.add("astral_dice:exclusive_chips");
        check(ChipResearch.permittedSchool(8, item) == null, "advanced takes precedence");
        check(ChipResearch.permittedSchool(16, item) == School.GENERIC, "advanced has no school");
        tags.clear();
        check(ChipResearch.permittedSchool(0, item) == School.GENERIC, "removed tags");
        testSavedPage();
        var lines = ChipResearchDisplay.tooltip();
        check(!lines.isEmpty() && lines.stream().allMatch(line -> line.getStyle().isObfuscated()
                        && line.getString().matches("X+") && line.getSiblings().isEmpty()), "obfuscated placeholders");
        System.out.printf("PASS chip research: %d chips (%d locked), 32 masks, grant/revoke, tag changes, slot repair and masked text%n",
                catalog.size(), locked);
        com.merlinkitsune.astral_dice.event.ChestPartnersTest.run();
        com.merlinkitsune.astral_dice.research.ResearchFacadeTest.run();
    }
}
