package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.Entry;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.EnumSet;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.function.BiFunction;

/** Counts distinct specialized schools. Generic chips never occupy a place. */
public final class ChipSchoolRules {
    public static final int MAX_SCHOOLS = 2;
    /** The equipped school mask uses this order for its bits and for the shop icons. */
    public static final List<School> SPECIALIZED_SCHOOLS =
            List.of(School.HEALING, School.STARLIGHT, School.MARK, School.CHARGE);

    private ChipSchoolRules() {
    }

    public static School schoolOf(ItemStack stack) {
        return stack.isEmpty() ? School.GENERIC : ChipResearch.schoolOf(stack.getItem());
    }

    /** Shop catalogs may be loaded before the item tags. Project them when the page is used. */
    static Entry permitted(Entry entry, int permissions) {
        if (AddonChipRegistry.isAdvancedLocked(permissions, entry.item())) return null;
        School school = ChipResearch.permittedSchool(permissions, entry.item().builtInRegistryHolder());
        if (school == null) return null;
        return school == entry.school() ? entry : new Entry(entry.id(), entry.tier(), school, entry.category());
    }

    /** The supplied set contains only specialized schools. */
    public static boolean allows(Set<School> schools, School candidate) {
        return candidate == School.GENERIC || schools.contains(candidate) || schools.size() < MAX_SCHOOLS;
    }

    public static boolean tryInclude(Set<School> schools, School candidate) {
        if (!allows(schools, candidate)) {
            return false;
        }
        if (candidate != School.GENERIC) {
            schools.add(candidate);
        }
        return true;
    }

    static int schoolMask(Set<School> schools) {
        int mask = 0;
        for (int index = 0; index < SPECIALIZED_SCHOOLS.size(); index++) {
            if (schools.contains(SPECIALIZED_SCHOOLS.get(index))) {
                mask |= 1 << index;
            }
        }
        return mask;
    }

    /** Keep eligible saved slots even when a player's current loadout temporarily hides their school. */
    static List<Optional<Entry>> retainedOffers(List<String> ids, int permissions) {
        return ids.stream().map(id -> ChipShopCatalog.byId(id).map(entry -> permitted(entry, permissions))).toList();
    }

    /** Draw only for open slots. Empty replacements keep their index until the next visit. */
    static List<Optional<Entry>> fillPage(List<Entry> pool, List<Optional<Entry>> retained,
                                          BiFunction<List<Entry>, Integer, Entry> pick) {
        Set<School> schools = EnumSet.noneOf(School.class);
        for (var offer : retained) {
            offer.ifPresent(entry -> {
                pool.remove(entry);
                tryInclude(schools, entry.school());
            });
        }
        if (schools.size() == MAX_SCHOOLS) pool.removeIf(entry -> !allows(schools, entry.school()));

        boolean repair = !retained.isEmpty();
        int slots = repair ? retained.size() : ChipShopCatalog.OFFER_COUNT;
        List<Optional<Entry>> result = new ArrayList<>(slots);
        for (int slot = 0; slot < slots; slot++) {
            if (repair && retained.get(slot).isPresent()) {
                result.add(retained.get(slot));
                continue;
            }
            Entry chosen = pool.isEmpty() ? null : pick.apply(pool, slot);
            if (chosen == null && !repair) break;
            result.add(Optional.ofNullable(chosen));
            if (chosen == null) continue;
            pool.remove(chosen);
            if (chosen.school() != School.GENERIC && schools.add(chosen.school()) && schools.size() == MAX_SCHOOLS) {
                pool.removeIf(entry -> !allows(schools, entry.school()));
            }
        }
        return result;
    }

    /** Projects a saved page without drawing new offers or shifting their slot indices. */
    static List<Optional<Entry>> visibleOffers(List<String> ids, Set<School> equipped, Set<Item> owned,
                                               int permissions) {
        Set<School> pageSchools = EnumSet.noneOf(School.class);
        List<Optional<Entry>> visible = new ArrayList<>(ids.size());
        for (String id : ids) {
            visible.add(ChipShopCatalog.byId(id)
                    .map(entry -> permitted(entry, permissions))
                    .filter(entry -> !owned.contains(entry.item()))
                    .filter(entry -> allows(equipped, entry.school()) && tryInclude(pageSchools, entry.school())));
        }
        return visible;
    }
}
