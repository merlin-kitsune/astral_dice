package com.merlinkitsune.astral_dice.damage;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry.Category;

import java.util.HashMap;
import java.util.Map;

/** Built-in source registrations. A data pack can override any entry by damage type ID. */
final class DefaultDamageCategories {
    static final String CARD_SPELL_SOURCE = "astral_dice:card_spell";
    static final String CHIP_SPELL_SOURCE = "astral_dice:chip_spell";
    static final String COUNTER_SOURCE = "astral_dice:counter_damage";
    private static final Map<String, Category> SOURCES = create();

    private DefaultDamageCategories() {
    }

    static Category find(String id) {
        return id == null ? null : SOURCES.get(id);
    }

    static boolean isNativeMagic(String id) {
        return CARD_SPELL_SOURCE.equals(id) || CHIP_SPELL_SOURCE.equals(id);
    }

    private static Map<String, Category> create() {
        Map<String, Category> sources = new HashMap<>();
        register(sources, Category.DICE_MELEE,
                "astral_dice:dice_damage");
        register(sources, Category.COUNTER, COUNTER_SOURCE);
        register(sources, Category.RANGED,
                "minecraft:arrow", "minecraft:trident",
                "minecraft:thrown", "minecraft:mob_projectile",
                "minecraft:spit");
        register(sources, Category.GUN,
                "tacz:bullet", "tacz:bullet_ignore_armor",
                "tacz:bullet_void", "tacz:bullet_void_ignore_armor",
                "bf:bullet", "irons_artifice:bullet",
                "terra_guns:bullet_damage", "immersiveengineering:railgun",
                "immersiveengineering:railgun_turret", "immersiveengineering:revolver_armorpiercing",
                "immersiveengineering:revolver_armorpiercing_turret", "immersiveengineering:revolver_buckshot",
                "immersiveengineering:revolver_buckshot_turret", "immersiveengineering:revolver_casull",
                "immersiveengineering:revolver_casull_turret", "immersiveengineering:revolver_dragonsbreath",
                "immersiveengineering:revolver_dragonsbreath_turret", "immersiveengineering:revolver_homing",
                "immersiveengineering:revolver_homing_turret", "immersiveengineering:revolver_potion",
                "immersiveengineering:revolver_potion_turret", "immersiveengineering:revolver_silver",
                "immersiveengineering:revolver_silver_turret", "immersiveengineering:revolver_wolfpack",
                "immersiveengineering:revolver_wolfpack_turret", "pneumaticcraft:minigun",
                "pneumaticcraft:minigun_ap", "superbwarfare:gunfire",
                "superbwarfare:gunfire_absolute", "superbwarfare:gunfire_headshot",
                "superbwarfare:gunfire_headshot_absolute", "superbwarfare:grapeshot_hit",
                "superbwarfare:projectile_hit", "superbwarfare:projectile_hit_headshot",
                "superbwarfare:laser", "superbwarfare:laser_headshot",
                "superbwarfare:laser_static");
        register(sources, Category.EXPLOSION,
                "minecraft:explosion", "minecraft:player_explosion",
                "minecraft:fireworks", "minecraft:bad_respawn_point",
                "superbwarfare:projectile_explosion", "superbwarfare:custom_explosion",
                "superbwarfare:vehicle_explosion", "superbwarfare:mine",
                "superbwarfare:lunge_mine");
        register(sources, Category.MAGIC, CARD_SPELL_SOURCE, CHIP_SPELL_SOURCE);
        register(sources, Category.EXTERNAL_MAGIC,
                "minecraft:magic", "minecraft:indirect_magic",
                "ars_nouveau:generic_spell_damage",
                "ars_nouveau:windshear", "ars_nouveau:cold_snap",
                "ars_nouveau:flare", "ars_nouveau:crush",
                "goety:summon", "goety:shock",
                "goety:direct_shock", "goety:indirect_shock",
                "goety:lightning", "goety:direct_freeze",
                "goety:indirect_freeze", "goety:ice_spike",
                "goety:drench", "goety:direct_drench",
                "goety:indirect_drench", "goety:wind_blast",
                "goety:ice_bouquet", "goety:hellfire",
                "goety:indirect_hellfire", "goety:magic_fire",
                "goety:magic_fireball", "goety:no_owner_magic_fireball",
                "goety:fire_breath", "goety:frost_breath",
                "goety:bubble_stream", "goety:magic_bolt",
                "irons_spellbooks:fire_magic", "irons_spellbooks:ice_magic",
                "irons_spellbooks:lightning_magic", "irons_spellbooks:holy_magic",
                "irons_spellbooks:ender_magic", "irons_spellbooks:blood_magic",
                "irons_spellbooks:evocation_magic", "irons_spellbooks:eldritch_magic",
                "irons_spellbooks:nature_magic", "irons_spellbooks:cauldron",
                "irons_spellbooks:heartstop", "irons_spellbooks:dragon_breath_pool",
                "irons_spellbooks:fire_field", "irons_spellbooks:poison_cloud");
        register(sources, Category.SKILL, "astral_dice:skill_damage", "astral_dice:railgun_lightning");
        register(sources, Category.OTHER,
                "astral_dice:extra_damage", "astral_dice:self_damage",
                "astral_dice:card_cost", "astral_dice:unreducible_damage");
        return Map.copyOf(sources);
    }

    private static void register(Map<String, Category> sources, Category category, String... ids) {
        for (String id : ids) {
            sources.put(id, category);
        }
    }
}
