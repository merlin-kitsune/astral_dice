package com.merlinkitsune.astral_dice.init;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.config.ModCommonConfig;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.fml.ModList;
import net.minecraftforge.registries.RegistryObject;
import vazkii.patchouli.common.item.ItemModBook;
import net.minecraftforge.registries.DeferredRegister;

public class ModCreativeTabs {

    public static final DeferredRegister<CreativeModeTab> CREATIVE_TABS = DeferredRegister
            .create(Registries.CREATIVE_MODE_TAB, AstralDiceMod.MODID);

    public static final RegistryObject<CreativeModeTab> DICE_TAB = CREATIVE_TABS
            .register("dice_tab", () -> CreativeModeTab.builder()
            .title(Component.translatable("itemGroup." + AstralDiceMod.MODID))
            .withTabsBefore(CreativeModeTabs.COMBAT)
            .icon(() -> ModItems.DICE.get().getDefaultInstance())
            .displayItems((params, output) -> {
                // 恋的规则书、米米的设计稿（帕秋莉手册，置顶）
                if (ModList.get().isLoaded("patchouli")) {
                    output.accept(ItemModBook.forBook(new ResourceLocation(AstralDiceMod.MODID, "astral_guide")));
                    output.accept(ItemModBook.forBook(new ResourceLocation(AstralDiceMod.MODID, "mimi_design")));
                }
                // 材料（最前端）
                output.accept(ModItems.STAR_COIN.get());
                output.accept(ModItems.STAR_COIN_BAG.get());
                output.accept(ModItems.STAR_PLATE.get());
                output.accept(ModItems.GOLDEN_STAR_PLATE.get());
                output.accept(ModItems.MAGIC_CORE.get());
                output.accept(ModItems.PARTY_TERMINAL.get());
                output.accept(ModItems.BLANK_SIGN.get());
                output.accept(ModItems.BLANK_CHIP.get());
                output.accept(ModItems.REGENERATION_REAGENT.get());
                output.accept(ModItems.CONDUCTIVE_WIRE.get());
                output.accept(ModItems.STAR_COIN_DUST.get());
                output.accept(ModItems.MARK_PAINT.get());
                output.accept(ModItems.MYSTERY_FLASH_STARLIGHT.get());
                output.accept(ModItems.MYSTERY_FLASH_HEALING.get());
                output.accept(ModItems.MYSTERY_FLASH_MARK.get());
                output.accept(ModItems.MYSTERY_FLASH_CHARGE.get());
                output.accept(ModItems.MYSTERY_FLASH_ADVANCED.get());
                // 骰子
                output.accept(ModItems.DICE.get());
                output.accept(ModItems.GOLDEN_DICE.get());
                output.accept(ModItems.DIAMOND_DICE.get());
                output.accept(ModItems.NETHERITE_DICE.get());
                output.accept(ModItems.NETHER_STAR_DICE.get());
                output.accept(ModItems.GLASS_DICE.get());
                output.accept(ModItems.NETHERRACK_DICE.get());
                output.accept(ModItems.CRIMSON_DICE.get());
                output.accept(ModItems.EMERALD_DICE.get());
                output.accept(ModItems.OBSIDIAN_DICE.get());
                output.accept(ModItems.WEIRD_DICE.get());
                output.accept(ModItems.AMETHYST_DICE.get());
                output.accept(ModItems.ENDER_DICE.get());
                // 攻击牌
                output.accept(ModItems.ATTACK_CARD_MEDIUM.get());
                output.accept(ModItems.ATTACK_CARD_LARGE.get());
                output.accept(ModItems.ATTACK_CARD_EPIC.get());
                output.accept(ModItems.ATTACK_CARD_SHADOW_STRIKE.get());
                output.accept(ModItems.ATTACK_CARD_MEITO.get());
                output.accept(ModItems.ATTACK_CARD_CHARGE.get());
                output.accept(ModItems.ATTACK_CARD_FULL_POWER.get());
                // 蛟龙立牌(mamushi)专属战斗牌(紧随攻击牌段;专属绑定获得者,无配方)
                output.accept(ModItems.ATTACK_CARD_BITE.get());
                output.accept(ModItems.ATTACK_CARD_DRAGON_ROAR.get());
                // 防御牌
                output.accept(ModItems.DEFENSE_CARD_MEDIUM.get());
                output.accept(ModItems.DEFENSE_CARD_LARGE.get());
                output.accept(ModItems.DEFENSE_CARD_EPIC.get());
                output.accept(ModItems.DEFENSE_CARD_DODGE_COUNTER.get());
                // 功能效果牌（狂暴在王之力前）
                output.accept(ModItems.EFFECT_CARD_BERSERK.get());
                output.accept(ModItems.EFFECT_CARD_KING_POWER.get());
                output.accept(ModItems.EFFECT_CARD_UNWAVERING.get());
                output.accept(ModItems.EFFECT_CARD_FIGHT_POISON_WITH_POISON.get());
                // 新效果牌（在岿然不动之后）
                output.accept(ModItems.CHOCOLATE_CAKE.get());
                output.accept(ModItems.HAMBURGER.get());
                output.accept(ModItems.EFFECT_CARD_DONUT.get());
                output.accept(ModItems.EFFECT_CARD_RALLY.get());
                output.accept(ModItems.EFFECT_CARD_ASSAULT_CHALLENGE.get());
                output.accept(ModItems.LUXURY_FEAST.get());
                output.accept(ModItems.YOU_HAVE_I_HAVE.get());
                output.accept(ModItems.EXPRESS_DELIVERY.get());
                output.accept(ModItems.FATE_GUIDANCE_CARD.get());
                output.accept(ModItems.EFFECT_CARD_BARRICADE.get());
                output.accept(ModItems.EFFECT_CARD_REPULSION.get());
                // 强化拒止（repulsion）不列入创造栏：2026-10-25 用户裁决从创造栏与 JEI 隐藏。
                //   理由：JEI 的物品列表直接取自创造栏 displayItems（见本方法末尾注释），故这一处移除即同时从 JEI 消失。
                //   物品本体仍注册：强化拒止实体死亡时照常掉落（entity/RepulsionEntity），效果牌 effect_card_repulsion 不受影响。
                // 风水师立牌专属符卡(专属绑定获得者的效果牌)
                output.accept(ModItems.FU_CARD.get());
                output.accept(ModItems.HUO_CARD.get());
                // 伤害效果牌（活体书页在定向爆破之后）
                output.accept(ModItems.MONSTER_LASER_CARD.get());
                output.accept(ModItems.MONSTER_BRICK_CARD.get());
                output.accept(ModItems.ORBITAL_STRIKE_CARD.get());
                output.accept(ModItems.DIRECTIONAL_BLAST_CARD.get());
                output.accept(ModItems.LIVING_PAGE.get());

                CreativeItemOrder.addSigns(output::accept);
                CreativeItemOrder.addChips(output::accept);

                output.accept(ModItems.EVENT_TICKET.get());
                output.accept(ModItems.EVENT_DRAWER.get());
                output.accept(ModItems.ASTRAL_ANVIL.get());
                output.accept(ModItems.CARD_SHOP.get());
                output.accept(ModItems.CHIP_SHOP.get());
            }).build());
}
