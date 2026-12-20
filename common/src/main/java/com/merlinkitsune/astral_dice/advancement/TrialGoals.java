package com.merlinkitsune.astral_dice.advancement;

import com.merlinkitsune.astral_dice.effect.HannaFloatEffect;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.sign.*;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import java.util.WeakHashMap;

public final class TrialGoals {
    private TrialGoals() {}

    public static void equip(Player p) {
        var run = Attempt.begin(p, "initial");
        for (var ally : PartyRelations.collectTeamPlayers(p)) {
            if (ally.isAlive() && EmaSignItem.isEquipped(ally)) run.targets.add(ally.getUUID());
        }
    }

    public static void protection(Player victim) {
        if (!HannaSignItem.isEquipped(victim)) return;
        for (var ally : PartyRelations.collectTeamPlayers(victim)) {
            if (SherrySignItem.isEquipped(ally)) {
                Attempt.begin(victim, "guardian").target = ally.getUUID();
                break;
            }
        }
    }

    public static void pass(Player wearer, Player recipient, Player blessed, boolean floating) {
        var guardian = Attempt.find(wearer, "guardian");
        if (floating && blessed == recipient && guardian != null && guardian.matches(recipient))
            Adv.pair(wearer, recipient, "h18");
    }

    public static void doll(Player wearer, Player recipient, boolean floating) {
        var run = Attempt.find(wearer, "initial");
        if (floating && run != null && run.targets.contains(recipient.getUUID()) && EmaSignItem.isEquipped(recipient))
            Adv.pair(wearer, recipient, "h20");
    }

    public static void blessed(Player sherry, Player hanna, int previous, int ticks) {
        if (!Adv.teammates(sherry, hanna)) return;
        var blessing = Attempt.begin(sherry, "blessing").forTicks(ticks);
        blessing.source = hanna.getUUID();
        blessing.ready = previous == 3 && SherrySignItem.getLayers(sherry) == 4;
    }

    public static final class Throw {
        final Set<UUID> reasoned, supporters;
        final Attempt blessing;
        final Set<UUID> landed = new HashSet<>();

        Throw(Set<UUID> reasoned, Set<UUID> supporters, Attempt blessing) {
            this.reasoned = Set.copyOf(reasoned);
            this.supporters = Set.copyOf(supporters);
            this.blessing = blessing;
        }

        boolean threeReasoned() {
            return landed.stream().filter(reasoned::contains).limit(3).count() == 3;
        }
    }

    public static Throw startThrow(Player caster, boolean enhanced) {
        if (!enhanced) return null;
        var reasoning = Attempt.find(caster, "reasoning");
        var initial = Attempt.find(caster, "initial");
        return new Throw(reasoning == null ? Set.of() : reasoning.targets,
                initial == null ? Set.of() : initial.targets, Attempt.find(caster, "blessing"));
    }

    private record Witness(UUID sherry, Attempt blessing) {}
    // The specific gift owns the evidence. A new gift cannot reuse an earlier landing.
    private static final Map<Attempt, Map<UUID, Witness>> WITNESSES = new WeakHashMap<>();

    public static void land(Player caster, LivingEntity target, Throw cast) {
        if (cast == null || !cast.landed.add(target.getUUID())) return;
        if (cast.threeReasoned()) Adv.award(caster, "h27");
        if (cast.reasoned.size() >= 2) {
            for (var id : cast.supporters) Adv.pair(caster, Adv.online(caster, id), "h19");
        }
        var blessing = cast.blessing;
        if (blessing == null || blessing != Attempt.find(caster, "blessing") || !HannaSignItem.blessed(caster)) return;
        var hanna = Adv.online(caster, blessing.source);
        if (!Adv.teammates(caster, hanna)) return;
        if (blessing.ready && cast.landed.size() >= 2) Adv.pair(caster, hanna, "h17");
        for (var hiro : PartyRelations.collectTeamPlayers(caster)) {
            if (HiroSignItem.markedDamageBonus(hiro, target) <= 0) continue;
            var gift = Attempt.find(hiro, "gift");
            if (gift == null || !EmaSignItem.giftActive(hiro)) continue;
            WITNESSES.computeIfAbsent(gift, ignored -> new HashMap<>())
                    .put(target.getUUID(), new Witness(caster.getUUID(), blessing));
        }
    }

    public static void judgment(Player hiro, LivingEntity target) {
        var gift = Attempt.find(hiro, "gift");
        if (gift == null || !EmaSignItem.giftActive(hiro)) return;
        var proof = WITNESSES.getOrDefault(gift, Map.of()).get(target.getUUID());
        if (proof == null) return;
        var sherry = Adv.online(hiro, proof.sherry());
        if (proof.blessing() != Attempt.find(sherry, "blessing")) return;
        var hanna = Adv.online(hiro, proof.blessing().source);
        var ema = Adv.online(hiro, gift.source);
        if (!Adv.teammates(hiro, sherry) || !Adv.teammates(hiro, hanna) || !Adv.teammates(hiro, ema)
                || !HannaSignItem.blessed(sherry)) return;
        var group = List.of(hiro, sherry, hanna, ema);
        if (Set.copyOf(group).size() == 4) for (var p : group) Adv.award(p, "h22");
    }

    public static void attack(Player p, LivingEntity target) {
        var dodge = Attempt.find(p, "floating");
        if (dodge != null && dodge.targets.size() >= 2 && dodge.targets.contains(target.getUUID())
                && HannaFloatEffect.has(p)) Adv.award(p, "h28");
        var chase = Attempt.take(p, "chase");
        if (chase != null && chase.matches(target) && HiroSignItem.markedDamageBonus(p, target) > 0)
            Adv.award(p, "h29");
        var courage = Attempt.find(p, "courage");
        if (courage != null && courage.ready && ModEffects.hasDiceBlessing(p)
                && com.merlinkitsune.astral_dice.component.ModAttachments.getAlanaPassiveBonus(p) > 0)
            Adv.award(p, "h54");
    }
}
