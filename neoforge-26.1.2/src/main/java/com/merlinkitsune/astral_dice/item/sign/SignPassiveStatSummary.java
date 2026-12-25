package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.effect.SherryReasoningEffect;
import com.merlinkitsune.astral_dice.effect.WeaknessRevealEffect;
import com.merlinkitsune.astral_dice.item.AbyssMarkManager;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

/** Computes passive-skill attribute bonuses shown in the top tooltip summary bar. */
public final class SignPassiveStatSummary {
    private SignPassiveStatSummary() {
    }

    public static SignLevelUpgrade.StatBonuses bonuses(ItemStack stack, Player player, boolean equipped) {
        if (!SignLevelUpgrade.isSign(stack)) return SignLevelUpgrade.NO_BONUSES;
        String path = SignLevelUpgrade.astralSignPath(stack);
        if (path.isEmpty()) return SignLevelUpgrade.NO_BONUSES;

        int atk = 0;
        int def = 0;
        int maxHp = 0;
        int speed = 0;

        // Inherent and stack-carried passives (visible even when unequipped in inventory/JEI).
        switch (path) {
            case "ame_sign" -> def += SignSkillUpgrade.AME_BASE_DEFENSE.value(stack, AmeSignItem.BASE_DEFENSE);
            case "jasmine_sign" -> {
                atk += JasmineSignItem.getAttackBonus(stack);
                def += JasmineSignItem.getTotalDefenseBonus(stack);
            }
            case "padman_sign" -> {
                atk += PadmanSignItem.getAttackBonus(stack);
                def += PadmanSignItem.getDefenseBonus(stack);
            }
            case "misaki_sign" -> {
                int stacks = stack.getOrDefault(ModDataComponents.MISAKI_SIGN_STACKS.get(), 0);
                atk += switch (stacks) {
                    case 1 -> 1;
                    case 2 -> 2;
                    case 3 -> 5;
                    default -> 0;
                };
            }
            default -> {
            }
        }

        // Dynamic passives require the stand to be actively worn with a die equipped.
        if (equipped && player != null && CurioSlotUtil.hasDiceEquipped(player)) {
            switch (path) {
                case "al_sign" -> {
                    int steps = Math.max(0, StarLightManager.get(player) / AlSignItem.STARLIGHT_PER_ATTRIBUTE);
                    atk += steps;
                    def += steps;
                }
                case "alana_sign" -> atk += ModAttachments.getAlanaPassiveBonus(player);
                case "dorothy_sign" -> def += DorothySignItem.warmthStacks(player);
                case "fen_sign" -> {
                    if (ModAttachments.getFenRecharge(player) > 0) {
                        atk += 2;
                        def += 2;
                    }
                }
                case "hiro_sign" -> {
                    int growth = HiroSignItem.revivalBonus(player);
                    atk += growth;
                    maxHp += growth;
                }
                case "inkshadow_sign" -> atk += (int) Math.round(
                        SignAttributeUtil.modifierAmount(player, Attributes.ATTACK_DAMAGE, InkShadowSignItem.ATTACK_MODIFIER_KEY));
                case "mamushi_sign" -> {
                    if (MamushiSignItem.isDragonForm(player)) atk += MamushiSignItem.DRAGON_FORM_ATTACK_BONUS;
                }
                case "moses_sign" -> atk += WeaknessRevealEffect.attackBonus(player);
                case "nancy_lu_sign" -> {
                    atk += NancyLuSignItem.getAttackBonus(player);
                    def += NancyLuSignItem.getDefenseBonus(player);
                }
                case "nardis_sign" -> {
                    var enh = NardisSignItem.equippedEnhancement(player);
                    atk += NardisSignItem.BONUS_PER_CARD * NardisSignItem.countStones(enh, false);
                    def += NardisSignItem.BONUS_PER_CARD * NardisSignItem.countStones(enh, true);
                }
                case "pandaman_sign" -> maxHp += ModAttachments.getPandamanMaxHealthBonus(player);
                case "papara_sign" -> {
                    if (player.getHealth() <= player.getMaxHealth() / 2.0F) {
                        int bonus = SignSkillUpgrade.PAPARA_POWER.value(stack, 3);
                        atk += bonus;
                        def += bonus;
                    }
                }
                case "sherry_sign" -> atk += SherryReasoningEffect.getStacks(player);
                case "souri_sign" -> def += SouriSignManager.getGoldScales(player) * SouriSignManager.DEFENSE_PER_SCALE;
                case "sykes_sign" -> atk += (int) Math.round(
                        SignAttributeUtil.modifierAmount(player, Attributes.ATTACK_DAMAGE, AbyssMarkManager.ATTACK_BONUS_KEY));
                case "z3000_sign" -> atk += Math.min(Z3000SignItem.ATTACK_CAP, ModAttachments.getZ3000AttackStacks(player));
                default -> {
                }
            }
        }

        return (atk == 0 && def == 0 && maxHp == 0 && speed == 0)
                ? SignLevelUpgrade.NO_BONUSES
                : new SignLevelUpgrade.StatBonuses(atk, def, maxHp, speed);
    }
}
