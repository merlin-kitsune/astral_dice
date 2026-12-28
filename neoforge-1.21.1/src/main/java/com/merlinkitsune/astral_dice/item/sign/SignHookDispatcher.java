package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Consumer;

/**
 * 立牌战斗钩子的**唯一分发入口**（B1 注册式分发）。
 *
 * <p>分发口径与 {@link BaseSignItem#invokeKillHooks} / {@code invokeHurtHooks} 一致：
 * 遍历玩家当前**装备中的立牌**（Curios {@code findCurios}），按 {@code instanceof}
 * 调用实现了对应 {@link SignHooks} 接口的实例；不维护 {@code signId → 回调} 注册表。
 *
 * <p>调用顺序/触发条件/参数与改造前的直调逐字对齐：客户端早退、{@code null} 检查、
 * 各立牌内部的 {@code isEquipped} 闸门均保留在原有位置（分发器只多做一次"是否装备"判定，
 * 与原直调前的 {@code isEquipped} 前置门等价）。
 */
public final class SignHookDispatcher {
    private SignHookDispatcher() {
    }

    /**
     * 显式分发优先级表(2026-10-19 FX2 回归修复):改造前的直调是**固定顺序**,而 Curios 槽位序
     * 不保证与之一致 —— 同一钩子被多个立牌实现时(如骰神赐福结束:{@link NancyLuSignItem} 与
     * {@link MamushiSignItem} 都实现 {@link SignHooks.BlessingEnded}),只按槽位序分发会与旧实现相反。
     *
     * <p>表序 = 改造前 {@code combat/DiceCombatEvents} 的直调次序:赐福触发时**先 Fen**(大当家
     * 「战斗爽·溅射」排定溅射)**再 Mamushi**(蛟龙「撕咬」);赐福结束时**先 NancyLu 再 Mamushi**。
     * 这三者按表序前置后,其余立牌仍按 Curios 槽位序(稳定排序 ⇒ 表外/同级元素保持原序)。
     */
    private static final List<String> SIGN_PRIORITY = List.of(
            "astral_dice:fen_sign",
            "astral_dice:nancy_lu_sign",
            "astral_dice:mamushi_sign");

    /** 立牌在 {@link #SIGN_PRIORITY} 中的位次;表外立牌统一排在表尾(彼此仍按槽位序) */
    private static int priorityOf(BaseSignItem sign) {
        int index = SIGN_PRIORITY.indexOf(BuiltInRegistries.ITEM.getKey(sign).toString());
        return index < 0 ? SIGN_PRIORITY.size() : index;
    }

    /** 仅在服务端分发给佩戴骰子且位于激活非外观 {@code stand} 槽位中的立牌。 */
    private static void forEachSign(LivingEntity player, Consumer<BaseSignItem> action) {
        List<BaseSignItem> signs = SignEquipCheck.collectActiveSigns(player);
        if (signs.isEmpty()) return;
        // 稳定排序:优先表内的立牌按表序前置,其余保持 Curios 槽位序
        if (signs.size() > 1) {
            signs = new ArrayList<>(signs);
            signs.sort(Comparator.comparingInt(SignHookDispatcher::priorityOf));
        }
        for (BaseSignItem sign : signs) {
            action.accept(sign);
        }
    }

    public static void fireKillHooks(LivingEntity killer, LivingEntity killed) {
        forEachSign(killer, sign -> sign.onKillEntity(killer, killed));
    }

    /** 受击被动只响应敌对攻击，排除环境伤害、自伤与惩罚/附加伤害段。 */
    public static void fireHurtHooks(LivingEntity entity, DamageSource source, float amount) {
        if (entity == null || source == null || entity.level().isClientSide()) return;
        if (!com.merlinkitsune.astral_dice.combat.DiceCombatEvents.isHostileAttack(entity, source)) return;
        forEachSign(entity, sign -> sign.onHurtEntity(entity, source, amount));
    }

    /**
     * 骰神赐福触发：先派发无返回值钩子，再派发"是否需要溅射"钩子。
     *
     * @return 是否有立牌请求本次攻击引爆溅射（原 {@code fenSplashArmed} 语义）
     */
    public static boolean fireBlessingTriggered(Player player) {
        return fireBlessingTriggered((LivingEntity) player);
    }

    public static boolean fireBlessingTriggered(LivingEntity actor) {
        final boolean[] splashArmed = {false};
        forEachSign(actor, sign -> {
            if (actor instanceof Player player && sign instanceof SignHooks.BlessingTriggered hook) {
                hook.handleBlessingTriggered(player);
            }
            if (sign instanceof SignHooks.SplashBlessingTrigger hook) {
                splashArmed[0] |= hook.handleBlessingTriggered(actor);
            }
        });
        return splashArmed[0];
    }

    /** 骰神赐福触发（蛟龙：觉醒加层 / 锁存撕咬加成）。 */
    public static void fireDiceBlessingTriggered(Player player) {
        fireDiceBlessingTriggered((LivingEntity) player);
    }

    public static void fireDiceBlessingTriggered(LivingEntity actor) {
        forEachSign(actor, sign -> {
            if (sign instanceof SignHooks.BiteBlessingTrigger hook) {
                hook.handleDiceBlessingTriggered(actor);
            }
        });
    }

    /** 骰神赐福结束。 */
    public static void fireDiceBlessingEnded(Player player) {
        fireDiceBlessingEnded((LivingEntity) player);
    }

    public static void fireDiceBlessingEnded(LivingEntity actor) {
        forEachSign(actor, sign -> {
            if (sign instanceof SignHooks.BlessingEnded hook) {
                hook.handleDiceBlessingEnded(actor);
            }
        });
    }

    /** 骰点定稿（风水师：1 ⇒ 符卡-祸 / 6 ⇒ 符卡-福）。 */
    public static void fireDiceJudgmentRoll(Player player, int dice) {
        fireDiceJudgmentRoll((LivingEntity) player, dice);
    }

    public static void fireDiceJudgmentRoll(LivingEntity actor, int dice) {
        forEachSign(actor, sign -> {
            if (sign instanceof SignHooks.DiceJudgmentRoll hook) {
                hook.handleDiceRollResult(actor, dice);
            }
        });
    }

    /** 骰点定稿（人偶师：骰点 6 ⇒ 1 星币）。 */
    public static void fireDiceRollResult(Player player, int dice) {
        fireDiceRollResult((LivingEntity) player, dice);
    }

    public static void fireDiceRollResult(LivingEntity actor, int dice) {
        forEachSign(actor, sign -> {
            if (sign instanceof SignHooks.DiceRollResult hook) {
                hook.handleDiceRollResult(actor, dice);
            }
        });
    }

    /** 闪避成功或反击通过去重后派发一次。 */
    public static void fireDodgeCounter(LivingEntity actor, LivingEntity target) {
        if (actor instanceof Player player) fireDodgeCounter(player, target);
        else MosesSignItem.onDodgeCounter(actor, target);
    }

    public static void fireDodgeCounter(Player player, LivingEntity target) {
        forEachSign(player, sign -> {
            if (sign instanceof SignHooks.DodgeCounter hook) {
                hook.handleDodgeCounter(player, target);
            }
        });
    }

    /** 命中时施加龙之咆哮减益（蛟龙）。 */
    public static void fireDragonRoar(Player attacker, LivingEntity victim) {
        fireDragonRoar((LivingEntity) attacker, victim);
    }

    public static void fireDragonRoar(LivingEntity attacker, LivingEntity victim) {
        forEachSign(attacker, sign -> {
            if (sign instanceof SignHooks.DragonRoar hook) {
                hook.handleDragonRoar(attacker, victim);
            }
        });
    }

    /** 扣除非门控立牌主动的实际代价（大当家「战斗爽·溅射」）。 */
    public static void fireSplashCost(Player player) {
        fireSplashCost((LivingEntity) player);
    }

    public static void fireSplashCost(LivingEntity actor) {
        forEachSign(actor, sign -> {
            if (sign instanceof SignHooks.SplashCost hook) {
                hook.handleSplashCost(actor);
            }
        });
    }
    /** 实际扣除生命后的立牌反应。免伤或完全吸收的命中不进入这里。 */
    public static void fireHealthDamage(LivingEntity victim, DamageSource source, float damage) {
        if (victim.level().isClientSide() || damage <= 0.0F) return;
        var hit = DamageRuleRegistry.currentHit(source, victim);
        if (hit != null && hit.actualHealthDamage() > 0.0F) {
            AlanaSignItem.onHealthDamage(victim, hit.actualHealthDamage());
        }
        HiroSignItem.onHealthDamage(victim, source);
        PaparaSignItem.onHealthDamage(victim, source, damage);
        KangelSignItem.onHealthDamage(victim, source);
        if (AmeSignItem.isEquipped(victim)) {
            AmeSignItem.addLoveWithGate(victim);
        }
        com.merlinkitsune.astral_dice.combat.DiceCombatEvents.settleDescentFollowUp(victim, source);
    }

}
