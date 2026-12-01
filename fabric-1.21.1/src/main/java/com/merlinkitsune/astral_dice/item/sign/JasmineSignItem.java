package com.merlinkitsune.astral_dice.item.sign;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.compat.curios.CuriosApi;

import com.merlinkitsune.starengine.event.EffectTimerGuard;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import com.merlinkitsune.astral_dice.compat.curios.CuriosApi;
import com.merlinkitsune.astral_dice.compat.curios.SlotContext;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;
import com.merlinkitsune.astral_dice.platform.util.Effects;

public class JasmineSignItem extends BaseSignItem implements SignStackCounters {
    // 被动:每移动 300 米触发一次增益
    private static final float DISTANCE_THRESHOLD = 300f;

    private static final Map<UUID, Vec3> lastPosMap = new HashMap<>();
    private static final Map<UUID, Float> walkAccumMap = new HashMap<>();

    public JasmineSignItem(Properties properties) {
        super(properties);
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        // 被动:移动距离累计
        tickJasmineWalk(player, stack);
        // 防御力折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值;经 ARMOR 属性,骰战与原版伤害均生效)
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, "jasmine_def_armor", getDefenseBonus(stack));
    }

    @Override
    public void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        // 卸下立牌:清除攻击力/防御力增益计数与移动累计,并移除护甲折算修饰器
        ModDataComponents.JASMINE_ATK_BONUS.set(stack, 0);
        ModDataComponents.JASMINE_DEF_BONUS.set(stack, 0);
        lastPosMap.remove(player.getUUID());
        walkAccumMap.remove(player.getUUID());
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(player, "jasmine_def_armor", 0);
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide) {
            // 主动:获得"清扫"效果 2 分钟(迅捷 + 护甲 -30%)
            player.addEffect(new MobEffectInstance(Effects.holder(ModEffects.JASMINE_SWEEP.get()) , 2400, 0, false, false, true));
            // 随机获得以下任一效果(时长与主动技能同步 2 分钟)
            if (ThreadLocalRandom.current().nextBoolean()) {
                EffectTimerGuard.apply(player, new MobEffectInstance(Effects.holder(MobEffects.DAMAGE_RESISTANCE) , 2400, 0, false, true)); // 抗性提升 2 分钟
            } else {
                EffectTimerGuard.apply(player, new MobEffectInstance(Effects.holder(MobEffects.DAMAGE_BOOST) , 2400, 0, false, true)); // 力量 2 分钟
            }
        }
        return InteractionResultHolder.success(stack);
    }

    // 第二批「三态化」:主动施加 "清扫" 2 分钟(随机附加的抗性提升/力量同长)⇒ 进入锁定(生效中)态
    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        net.minecraft.world.effect.MobEffectInstance instance = player.getEffect(Effects.holder(ModEffects.JASMINE_SWEEP.get()));
        if (instance == null) return false;
        beginActiveLock(player, "astral_dice:jasmine_sign", now + instance.getDuration());
        return true;
    }

    // 门控效果实例仍在:效果被外力提前移除时锁定提前结束(硬上界不延长)
    @Override
    protected boolean isGateEffectActive(Player player) {
        return player.hasEffect(Effects.holder(ModEffects.JASMINE_SWEEP.get()));
    }

    // === 被动:加急加快联动(扫地机立牌被动追加) ===

    // 玩家是否佩戴扫地机立牌
    public static boolean isEquipped(Player player) {
        // 总闸门(骰子装备和卸除调整):未佩戴骰子 ⇒ 本件功能一律不生效(数值保留)
        if (!CurioSlotUtil.hasDiceEquipped(player)) return false;
        if (player == null) return false;
        var curios = CuriosApi.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(s -> s.is(ModItems.JASMINE_SIGN.get())).isPresent();
    }

    // 使用「加急加快」效果牌后调用:立牌主动技能冷却立即减少最大冷却的 50%
    // (路线 A:基准取起冷却时记录的 sign_active_max_cooldown,记录缺失时兜底回退旧行为——
    //  按通用常量 SIGN_ACTIVE_COOLDOWN_TICKS 计算)
    public static void onExpressDeliveryUsed(Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (!isEquipped(player)) return;
        long now = player.level().getGameTime();
        long maxCooldown = ModAttachments.getSignActiveMaxCooldown(player);
        if (maxCooldown <= 0) {
            // 记录缺失时的兜底基线:与起冷却时同一口径(含「有充能时封顶 160 秒」,2026-09-25 改口径)
            maxCooldown = ChargeManager.signCooldownTicks(player, AstralGameplayConstants.SIGN_ACTIVE_COOLDOWN_TICKS);
        }
        // 第二批「三态化」:主动仍在锁定(生效中)态时冷却尚未起算 ⇒ 把同一减半量累加进锁定减免池,
        // 由锁定结束起冷却时一次性抵扣(不在这里改任何冷却数值)
        if (BaseSignItem.isSignActiveLocked(player)) {
            ModAttachments.addSignActiveReductionPool(player, maxCooldown / 2);
            return;
        }
        long cdEnd = ModAttachments.getSignActiveCooldownEnd(player);
        // 冷却为 0(无冷却哨兵值)或已过期:视作无冷却,直接返回
        if (cdEnd > now) {
            ModAttachments.setSignActiveCooldownEnd(player,
                    Math.max(now, cdEnd - maxCooldown / 2));
        }
    }

    // === 被动:移动距离累计 ===
    private static void tickJasmineWalk(Player player, ItemStack stack) {
        UUID uuid = player.getUUID();
        Vec3 pos = player.position();
        Vec3 lastPos = lastPosMap.get(uuid);
        if (lastPos == null) {
            lastPosMap.put(uuid, pos);
            walkAccumMap.put(uuid, 0f);
            return;
        }
        double dx = pos.x - lastPos.x;
        double dy = pos.y - lastPos.y;
        double dz = pos.z - lastPos.z;
        float dist = (float) Math.sqrt(dx * dx + dy * dy + dz * dz);
        lastPosMap.put(uuid, pos);

        float total = walkAccumMap.getOrDefault(uuid, 0f) + dist;
        while (total >= DISTANCE_THRESHOLD) {
            total -= DISTANCE_THRESHOLD;
            applyMovementBonus(player, stack);
        }
        walkAccumMap.put(uuid, total);
    }

    // === 被动:交替增加攻击力/防御力(骰神赐福点数,各自上限 AstralGameplayConstants.JASMINE_MAX_BONUS) ===
    private static void applyMovementBonus(Player player, ItemStack stack) {
        int atkBonus = ModDataComponents.JASMINE_ATK_BONUS.getOrDefault(stack, 0);
        int defBonus = ModDataComponents.JASMINE_DEF_BONUS.getOrDefault(stack, 0);

        // 按交替顺序决定本次增加项;若该项已达上限则改加另一项
        boolean tryAtk = (atkBonus + defBonus) % 2 == 0;
        if (tryAtk && atkBonus >= AstralGameplayConstants.JASMINE_MAX_BONUS) {
            tryAtk = false;
        } else if (!tryAtk && defBonus >= AstralGameplayConstants.JASMINE_MAX_BONUS) {
            tryAtk = true;
        }

        if (tryAtk) {
            if (atkBonus >= AstralGameplayConstants.JASMINE_MAX_BONUS) return; // 两者均已到上限
            ModDataComponents.JASMINE_ATK_BONUS.set(stack, atkBonus + 1);
        } else {
            if (defBonus >= AstralGameplayConstants.JASMINE_MAX_BONUS) return; // 两者均已到上限
            ModDataComponents.JASMINE_DEF_BONUS.set(stack, defBonus + 1);
        }
    }

    public static int getAttackBonus(ItemStack stack) {
        return ModDataComponents.JASMINE_ATK_BONUS.getOrDefault(stack, 0);
    }

    public static int getDefenseBonus(ItemStack stack) {
        return ModDataComponents.JASMINE_DEF_BONUS.getOrDefault(stack, 0);
    }

    // 2026-11-11 P1 补齐：与玩家路径同效果、同时长（玩家免疫前置在生物侧无意义，直接施加）。
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        if (owner.level().isClientSide()) {
            return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("jasmine", owner, "client_side");
        }
        owner.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.merlinkitsune.astral_dice.platform.util.Effects.holder(com.merlinkitsune.astral_dice.effect.ModEffects.JASMINE_SWEEP.get()), 2400, 0, false, false, true));
        if (java.util.concurrent.ThreadLocalRandom.current().nextBoolean()) {
            owner.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE, 2400, 0, false, true, true));
        } else {
            owner.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                    net.minecraft.world.effect.MobEffects.DAMAGE_BOOST, 2400, 0, false, true, true));
        }
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.ok("jasmine", owner, 2400);
    }
}
