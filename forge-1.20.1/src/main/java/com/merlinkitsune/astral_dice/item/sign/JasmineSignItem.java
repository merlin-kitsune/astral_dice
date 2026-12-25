package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.starengine.item.CuriosCompat;


import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.stats.Stats;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;

import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

public class JasmineSignItem extends BaseSignItem implements SignStackCounters, SignPotentialUpgrade.Awakenable {
    // 原版将步行与飞行、骑乘等移动方式记入不同统计项。
    public static final int WALK_THRESHOLD_CM = 50_000;
    public static final int POTENTIAL_WALK_THRESHOLD_CM = WALK_THRESHOLD_CM / 2;
    public static final int MAX_BONUS = 10;

    /** 主动技能「清扫」的持续时间(2 分钟) */
    private static final int DURATION_TICKS = 2400;
    private static final int POTENTIAL_LUCK_REFRESH_TICKS = 40;

    private static final Map<UUID, WalkProgress> WALKING = new HashMap<>();
    private static final Set<UUID> POTENTIAL_ACTIVE_CAST = new HashSet<>();

    private record WalkProgress(int stat, int remainder) {}

    public JasmineSignItem(Properties properties) {
        super(properties);
    }

    @Override
    public List<Component> potentialDescription(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.astral_dice.sign.jasmine_potential_luck"),
                Component.translatable("tooltip.astral_dice.sign.jasmine_potential_walk", POTENTIAL_WALK_THRESHOLD_CM / 100),
                Component.translatable("tooltip.astral_dice.sign.jasmine_potential_active"));
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        boolean potentialActive = SignPotentialUpgrade.isActive(player, stack);
        if (potentialActive) {
            refreshHiddenLuck(player);
        } else {
            clearHiddenLuck(player);
        }
        if (!player.hasEffect(ModEffects.JASMINE_SWEEP.get())) {
            POTENTIAL_ACTIVE_CAST.remove(player.getUUID());
        }
        // 被动:步行距离累计
        tickJasmineWalk(player, stack, potentialActive);
        // 防御力折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值;经 ARMOR 属性,骰战与原版伤害均生效)
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(
                player, "jasmine_def_armor", getTotalDefenseBonus(stack));
    }

    @Override
    public void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        // 卸下立牌:清除攻击力/防御力增益计数与移动累计,并移除护甲折算修饰器
        ModDataComponents.JASMINE_ATK_BONUS.set(stack, 0);
        ModDataComponents.JASMINE_DEF_BONUS.set(stack, 0);
        WALKING.remove(player.getUUID());
        clearPotentialEffects(player, true);
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(player, "jasmine_def_armor", 0);
    }

    @Override
    public void clearEntitySignData(net.minecraft.world.entity.LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        if (stack != null && !stack.isEmpty()) {
            ModDataComponents.JASMINE_ATK_BONUS.set(stack, 0);
            ModDataComponents.JASMINE_DEF_BONUS.set(stack, 0);
        }
        WALKING.remove(holder.getUUID());
        POTENTIAL_ACTIVE_CAST.remove(holder.getUUID());
        com.merlinkitsune.starengine.event.ModEffectRemoval.remove(holder, ModEffects.JASMINE_SWEEP.get());
        com.merlinkitsune.astral_dice.combat.DiceCombatModifiers.setDefenseArmorBonus(holder, "jasmine_def_armor", 0);
    }

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (!level.isClientSide) {
            // 主动:获得"清扫"效果 2 分钟(迅捷 + 护甲 -30%)
            PlayerEffectProtection.apply(player, new MobEffectInstance(ModEffects.JASMINE_SWEEP.get(), DURATION_TICKS, 0, false, false, true));
            if (SignPotentialUpgrade.isActive(player, stack)) {
                PlayerEffectProtection.apply(player, new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, DURATION_TICKS, 0, false, true, true));
                PlayerEffectProtection.apply(player, new MobEffectInstance(MobEffects.FIRE_RESISTANCE, DURATION_TICKS, 0, false, true, true));
                POTENTIAL_ACTIVE_CAST.add(player.getUUID());
            } else {
                POTENTIAL_ACTIVE_CAST.remove(player.getUUID());
            }
        }
        return InteractionResultHolder.success(stack);
    }

    // 第二批「三态化」:主动施加 "清扫" 2 分钟⇒ 进入锁定(生效中)态
    @Override
    protected boolean startActiveLockOnUse(Player player, long now) {
        net.minecraft.world.effect.MobEffectInstance instance = player.getEffect(ModEffects.JASMINE_SWEEP.get());
        if (instance == null) return false;
        if (player instanceof ServerPlayer user) Attempt.begin(player, "sweep").forTicks(instance.getDuration()).count =
                user.getStats().getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM));
        beginActiveLock(player, "astral_dice:jasmine_sign", now + instance.getDuration());
        return true;
    }

    // 门控效果实例仍在:效果被外力提前移除时锁定提前结束(硬上界不延长)
    @Override
    protected boolean isGateEffectActive(Player player) {
        return player.hasEffect(ModEffects.JASMINE_SWEEP.get());
    }

    @Override
    protected int actorLockTicks(net.minecraft.world.entity.LivingEntity actor) {
        var effect = actor.getEffect(ModEffects.JASMINE_SWEEP.get());
        return effect == null ? 0 : Math.max(0, effect.getDuration());
    }

    // === 被动:加急加快联动(扫地机立牌被动追加) ===

    public static boolean isEquipped(Player player) {
        return isEquipped((net.minecraft.world.entity.LivingEntity) player);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.JASMINE_SIGN.get());
    }

    // 使用「加急加快」效果牌后调用:立牌主动技能冷却立即减少最大冷却的 50%
    // 优先读取本次施放的冷却基准，旧存档缺失时使用当前立牌。
    public static void onExpressDeliveryUsed(Player player) {
        if (player == null || player.level().isClientSide()) return;
        if (!isEquipped(player)) return;
        tickSignActiveLock(player);
        long now = player.level().getGameTime();
        long maxCooldown = ModAttachments.getSignActiveMaxCooldown(player);
        if (maxCooldown <= 0) {
            maxCooldown = equippedActiveCooldownTicks(player);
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

    // === 被动:步行距离累计 ===
    private static void tickJasmineWalk(Player player, ItemStack stack, boolean potentialActive) {
        if (!(player instanceof ServerPlayer serverPlayer)) return;
        UUID id = player.getUUID();
        int current = serverPlayer.getStats().getValue(Stats.CUSTOM.get(Stats.WALK_ONE_CM));
        var sweep = Attempt.find(player, "sweep");
        if (sweep != null && current - sweep.count >= 50_000) {
            Adv.award(player, "h32");
            Attempt.take(player, "sweep");
        }
        WalkProgress previous = WALKING.get(id);
        if (previous == null) {
            WALKING.put(id, new WalkProgress(current, 0));
            return;
        }
        long walked = previous.remainder() + Math.max(0L, (long) current - previous.stat());
        int threshold = potentialActive ? POTENTIAL_WALK_THRESHOLD_CM : WALK_THRESHOLD_CM;
        int awards = (int) Math.min(walked / threshold, 2L * MAX_BONUS);
        for (int i = 0; i < awards; i++) {
            applyMovementBonus(stack);
        }
        WALKING.put(id, new WalkProgress(current, (int) (walked % threshold)));
    }

    private static void refreshHiddenLuck(Player player) {
        MobEffectInstance luck = player.getEffect(MobEffects.LUCK);
        if (luck == null || (!luck.isVisible() && !luck.showIcon() && luck.getAmplifier() == 0 && luck.getDuration() <= 20)) {
            player.addEffect(new MobEffectInstance(MobEffects.LUCK, POTENTIAL_LUCK_REFRESH_TICKS, 0, true, false, false));
        }
    }

    private static void clearHiddenLuck(Player player) {
        MobEffectInstance luck = player.getEffect(MobEffects.LUCK);
        if (luck != null && !luck.isVisible() && !luck.showIcon()
                && luck.getAmplifier() == 0 && luck.getDuration() <= POTENTIAL_LUCK_REFRESH_TICKS) {
            com.merlinkitsune.starengine.event.ModEffectRemoval.remove(player, MobEffects.LUCK);
        }
    }

    public static void clearPotentialEffects(Player player, boolean clearActiveBuffs) {
        if (player == null) return;
        clearHiddenLuck(player);
        if (clearActiveBuffs && POTENTIAL_ACTIVE_CAST.remove(player.getUUID())) {
            MobEffectInstance resistance = player.getEffect(MobEffects.DAMAGE_RESISTANCE);
            if (resistance != null && resistance.getAmplifier() == 0 && resistance.getDuration() <= DURATION_TICKS) {
                PlayerEffectProtection.removeNow(player, MobEffects.DAMAGE_RESISTANCE);
            }
            MobEffectInstance fire = player.getEffect(MobEffects.FIRE_RESISTANCE);
            if (fire != null && fire.getAmplifier() == 0 && fire.getDuration() <= DURATION_TICKS) {
                PlayerEffectProtection.removeNow(player, MobEffects.FIRE_RESISTANCE);
            }
        }
    }

    public static boolean isPotentialFullStackActive(Player player) {
        if (player == null || !POTENTIAL_ACTIVE_CAST.contains(player.getUUID())) return false;
        if (!player.hasEffect(ModEffects.JASMINE_SWEEP.get())
                || !player.hasEffect(MobEffects.DAMAGE_RESISTANCE)
                || !player.hasEffect(MobEffects.FIRE_RESISTANCE)) {
            return false;
        }
        ItemStack sign = BaseSignItem.equippedSignStack(player);
        return !sign.isEmpty() && sign.getItem() instanceof JasmineSignItem
                && SignPotentialUpgrade.isActive(player, sign)
                && getAttackBonus(sign) >= MAX_BONUS && getDefenseBonus(sign) >= MAX_BONUS;
    }

    public static int walkThresholdMeters(ItemStack stack) {
        return (SignPotentialUpgrade.isAwakened(stack) ? POTENTIAL_WALK_THRESHOLD_CM : WALK_THRESHOLD_CM) / 100;
    }

    public static int getFullStackDefenseBonus(ItemStack stack) {
        return getAttackBonus(stack) >= MAX_BONUS && getDefenseBonus(stack) >= MAX_BONUS
                ? SignSkillUpgrade.JASMINE_FULL_STACK_DEFENSE.value(stack, 0) : 0;
    }

    public static int getTotalDefenseBonus(ItemStack stack) {
        return getDefenseBonus(stack) + getFullStackDefenseBonus(stack);
    }

    // === 被动:交替增加攻击力/防御力(骰神赐福点数,各自上限 MAX_BONUS) ===
    private static void applyMovementBonus(ItemStack stack) {
        int atkBonus = getAttackBonus(stack);
        int defBonus = getDefenseBonus(stack);

        // 按交替顺序决定本次增加项;若该项已达上限则改加另一项
        boolean tryAtk = (atkBonus + defBonus) % 2 == 0;
        if (tryAtk && atkBonus >= MAX_BONUS) {
            tryAtk = false;
        } else if (!tryAtk && defBonus >= MAX_BONUS) {
            tryAtk = true;
        }

        if (tryAtk) {
            if (atkBonus >= MAX_BONUS) return; // 两者均已到上限
            ModDataComponents.JASMINE_ATK_BONUS.set(stack, atkBonus + 1);
        } else {
            if (defBonus >= MAX_BONUS) return; // 两者均已到上限
            ModDataComponents.JASMINE_DEF_BONUS.set(stack, defBonus + 1);
        }
    }

    public static int getAttackBonus(ItemStack stack) {
        return Math.max(0, Math.min(MAX_BONUS, ModDataComponents.JASMINE_ATK_BONUS.getOrDefault(stack, 0)));
    }

    public static int getDefenseBonus(ItemStack stack) {
        return Math.max(0, Math.min(MAX_BONUS, ModDataComponents.JASMINE_DEF_BONUS.getOrDefault(stack, 0)));
    }
    // 2026-11-09（A）：类玩家宿主的主动 —— 与玩家路径同效果、同时长（玩家免疫前置在生物侧无意义，直接施加）。
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        if (owner.level().isClientSide()) {
            return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("jasmine", owner, "client_side");
        }
        if (!owner.addEffect(new net.minecraft.world.effect.MobEffectInstance(
                com.merlinkitsune.astral_dice.effect.ModEffects.JASMINE_SWEEP.get(), DURATION_TICKS, 0, false, false, true))) return false;
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.ok("jasmine", owner, DURATION_TICKS);
    }
}
