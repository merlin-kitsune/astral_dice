package com.merlinkitsune.astral_dice.init;

import com.merlinkitsune.astral_dice.item.ModItems;
import java.util.function.Consumer;
import net.minecraft.world.item.Item;

/** 仅控制展示顺序，物品在注册完成后按需解析。 */
public final class CreativeItemOrder {
    private CreativeItemOrder() {}

    public static void addSigns(Consumer<Item> output) {
        // https://astralparty.miraheze.org/wiki/Characters · Visual List，金鲤补在常规角色末尾。
        output.accept(ModItems.MIMI_SIGN.get());
        output.accept(ModItems.PARUNAN_SIGN.get());
        output.accept(ModItems.FANNY_SIGN.get());
        output.accept(ModItems.ALANA_SIGN.get());
        output.accept(ModItems.KOMACHI_SIGN.get());
        output.accept(ModItems.PADMAN_SIGN.get());
        output.accept(ModItems.PAPARA_SIGN.get());
        output.accept(ModItems.REN_SIGN.get());
        output.accept(ModItems.Z3000_SIGN.get());
        output.accept(ModItems.PANDAMAN_SIGN.get());
        output.accept(ModItems.LULU_SIGN.get());
        output.accept(ModItems.FEN_SIGN.get());
        output.accept(ModItems.HAIQING_SIGN.get());
        output.accept(ModItems.MISAKI_SIGN.get());
        output.accept(ModItems.NARDIS_SIGN.get());
        output.accept(ModItems.JASMINE_SIGN.get());
        output.accept(ModItems.LUKA_SIGN.get());
        output.accept(ModItems.NANCY_LU_SIGN.get());
        output.accept(ModItems.MEGAS_SIGN.get());
        output.accept(ModItems.ZHAO_SIGN.get());
        output.accept(ModItems.AL_SIGN.get());
        output.accept(ModItems.RIN_SIGN.get());
        output.accept(ModItems.TERU_SIGN.get());
        output.accept(ModItems.MOSES_SIGN.get());
        output.accept(ModItems.MAMUSHI_SIGN.get());
        output.accept(ModItems.INKSHADOW_SIGN.get());
        output.accept(ModItems.BONNIE_SIGN.get());
        output.accept(ModItems.LINGLING_SIGN.get());
        output.accept(ModItems.SYKES_SIGN.get());
        output.accept(ModItems.SOURI_SIGN.get());

        // 联动角色
        output.accept(ModItems.KANGEL_SIGN.get());
        output.accept(ModItems.AME_SIGN.get());
        output.accept(ModItems.JILL_SIGN.get());
        output.accept(ModItems.DOROTHY_SIGN.get());
        output.accept(ModItems.HANNA_SIGN.get());
        output.accept(ModItems.SHERRY_SIGN.get());
        output.accept(ModItems.HIRO_SIGN.get());
        output.accept(ModItems.EMA_SIGN.get());

        // AI 娘
        output.accept(ModItems.DEEPSEEK_SIGN.get());
        output.accept(ModItems.CLAUDE_SIGN.get());
        output.accept(ModItems.GPT_SIGN.get());
        output.accept(ModItems.GEMINI_SIGN.get());
    }

    public static void addChips(Consumer<Item> output) {
        // 星光
        output.accept(ModItems.EIGHT_SIDED_DICE.get());
        output.accept(ModItems.ATM.get());
        output.accept(ModItems.BANK_CARD_LOW.get());
        output.accept(ModItems.FLASHLIGHT_CHIP.get());
        output.accept(ModItems.FORTUNE_STICK_CHIP.get());
        output.accept(ModItems.BANK_CARD_HIGH.get());
        output.accept(ModItems.PURPLE_SHOOTING_STAR_CHIP.get());
        output.accept(ModItems.FLASHLIGHT_BURST_CHIP.get());
        output.accept(ModItems.BANK_CARD_UNLIMITED.get());
        output.accept(ModItems.STAR_COIN_HAMMER.get());
        output.accept(ModItems.GOLDEN_SHOOTING_STAR_CHIP.get());

        // 治愈
        output.accept(ModItems.MEDKIT_EMERGENCY_CHIP.get());
        output.accept(ModItems.BUFFER_SHIELD.get());
        output.accept(ModItems.VITAMIN_PILL_CHIP.get());
        output.accept(ModItems.ABYSS_REAGENT_CHIP.get());
        output.accept(ModItems.CUTTER_CHIP.get());
        output.accept(ModItems.CANDY_CHIP.get());
        output.accept(ModItems.FRIENDSHIP_BADGE.get());
        output.accept(ModItems.MEDKIT_COMPLETE_CHIP.get());
        output.accept(ModItems.CUTTER_BLADE_CHIP.get());
        output.accept(ModItems.BIG_BOWL_STEW_CHIP.get());

        // 标记
        output.accept(ModItems.TARGET_CHIP.get());
        output.accept(ModItems.MARKER_SPRAYER_CHIP.get());
        output.accept(ModItems.HAND_FAN_SMALL_CHIP.get());
        output.accept(ModItems.SENSOR_CHIP.get());
        output.accept(ModItems.SCOPE_CHIP.get());
        output.accept(ModItems.HAND_FAN_BIG_CHIP.get());
        output.accept(ModItems.MAGIC_QUIVER.get());
        output.accept(ModItems.EAGLE_SCOPE_CHIP.get());
        output.accept(ModItems.NINJA_STAR_CHIP.get());

        // 充能
        output.accept(ModItems.WARP_ENGINE_CHIP.get());
        output.accept(ModItems.ENERGY_RECYCLER.get());
        output.accept(ModItems.ELECTRIC_SWORD.get());
        output.accept(ModItems.INFINITE_GRID_CHIP.get());
        output.accept(ModItems.ADVANCED_PERIPHERALS.get());
        output.accept(ModItems.CURRENT_CORE_CHIP.get());
        output.accept(ModItems.ELECTRIC_GLOVE_CHIP.get());
        output.accept(ModItems.AIRBAG_CHIP.get());
        output.accept(ModItems.PERPETUAL_MOTION.get());
        output.accept(ModItems.RAILGUN_CHIP.get());
        output.accept(ModItems.PRIMORDIAL_CORE_CHIP.get());

        // 无流派
        output.accept(ModItems.BOXING_GLOVES_LOW.get());
        output.accept(ModItems.SPEED_SKATES_LOW.get());
        output.accept(ModItems.MOTO_HELMET_LOW.get());
        output.accept(ModItems.SANDWICH_LOW.get());
        output.accept(ModItems.MEMBER_RECOMMENDATION_CHIP.get());
        output.accept(ModItems.BOOKMARK_CHIP.get());
        output.accept(ModItems.PIGGY_BANK_CHIP.get());
        output.accept(ModItems.RECURRENCE_CHIP.get());
        output.accept(ModItems.ELEGANT_FEATHER_CHIP.get());
        output.accept(ModItems.TEA_CAKE_CHIP.get());
        output.accept(ModItems.MAGIC_TOME_CHIP.get());
        output.accept(ModItems.BIG_BACKPACK_CHIP.get());
        output.accept(ModItems.BOXING_GLOVES_MEDIUM.get());
        output.accept(ModItems.SPEED_SKATES_MEDIUM.get());
        output.accept(ModItems.MOTO_HELMET_MEDIUM.get());
        output.accept(ModItems.SANDWICH_MEDIUM.get());
        output.accept(ModItems.ADRENALINE_LOW.get());
        output.accept(ModItems.SMART_WATCH_CHIP.get());
        output.accept(ModItems.WHETSTONE_CHIP.get());
        output.accept(ModItems.EXTRA_BATTERY_CHIP.get());
        output.accept(ModItems.LITTLE_SNAKE_PLUSH_CHIP.get());
        output.accept(ModItems.LITTLE_CARP_PLUSH_CHIP.get());
        output.accept(ModItems.BOXING_GLOVES_HIGH.get());
        output.accept(ModItems.SPEED_SKATES_HIGH.get());
        output.accept(ModItems.MOTO_HELMET_HIGH.get());
        output.accept(ModItems.SANDWICH_HIGH.get());
        output.accept(ModItems.ADRENALINE_HIGH.get());
        output.accept(ModItems.SATELLITE_CHIP.get());

        // 高阶
        output.accept(ModItems.CURSED_SWORD.get());
        output.accept(ModItems.SURGING_TIDE_CHARM_CHIP.get());
        output.accept(ModItems.PSYCHEDELIC_SEAFOOD_SOUP_CHIP.get());
        output.accept(ModItems.REVENGE_HALBERD.get());
        output.accept(ModItems.SWORD_IN_STONE_EPIC_CHIP.get());
        output.accept(ModItems.ANCIENT_STAFF_CHIP.get());
        output.accept(ModItems.SWORD_SHIELD_PENDANT_CHIP.get());
        output.accept(ModItems.PIERCING_GUN.get());
        output.accept(ModItems.SWORD_IN_STONE_LEGENDARY_CHIP.get());
        output.accept(ModItems.PERFECT_BRANCH_CHIP.get());
        output.accept(ModItems.FINE_SWORD_SHIELD_CHIP.get());
        output.accept(ModItems.DESSERT_FLAG_CHIP.get());
    }
}
