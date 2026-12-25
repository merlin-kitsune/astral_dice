package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.starengine.api.combat.HostileTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.astral_dice.item.FriendlyHealing;
import com.merlinkitsune.starengine.target.SelfTargetable;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

import java.util.List;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/** 治愈归玩家持有。卸下立牌只重置潜能的消耗进度，已放置的小史莱姆保留。 */
public class LuluSignItem extends BaseSignItem implements SignPotentialUpgrade.Awakenable {
    @Override
    public List<Component> potentialDescription(ItemStack stack) {
        return List.of(
                Component.translatable("tooltip.astral_dice.sign.lulu_potential",
                        LuluPotential.COST, LuluPotential.RADIUS, LuluPotential.MAX_PER_SETTLEMENT),
                Component.translatable("tooltip.astral_dice.sign.lulu_potential_melt", LuluPotential.LIFETIME_MINUTES),
                Component.translatable("tooltip.astral_dice.sign.lulu_potential_pickup",
                        LuluPotential.HEALING_POINTS, LuluPotential.RECOVERY));
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        LuluPotential.resetProgress(player);
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(LuluSignItem.class);

    public static final String ACTION_ID = "lulu_healing_slime";

    /** 缓慢时长(60 秒;与旧行为同值,不引入新常量) */
    private static final int SLOWDOWN_TICKS = 1200;

    /** 受击被动冷却(15 秒 = 300 tick;防止被围攻时治愈点数暴涨;2026-10-22 用户裁决:由 20 tick 放宽到 300 tick) */
    private static final int HURT_COOLDOWN_TICKS = 300;

    /** 主动技能冷却减免(10 秒 = 200 tick;绝对量,与最大冷却无关) */
    private static final long COOLDOWN_REDUCTION_TICKS = 200L;

    /**
     * 主动「治愈粘液」:选任意玩家(或右键对自身)⇒ 主体治愈施加到该目标,以该目标为中心对敌人施加缓慢。
     *
     * <p>用具名类而不是匿名类:匿名类只能实现被 new 的那一个接口,而本动作要同时实现
     * {@link TargetSelectionAction} 与 {@link SelfTargetable}(自选目标)。
     */
    private static final class HealingSlimeAction implements TargetSelectionAction, SelfTargetable {
        @Override
        public String id() {
            return ACTION_ID;
        }

        @Override
        public TargetType targetType() {
            return TargetType.PLAYER;
        }

        @Override
        public boolean allowSelf() {
            return true;
        }

        @Override
        public void apply(ServerPlayer player, LivingEntity target) {
            // ── 1. 主体效果:目标获得 3 点治愈 + 瞬间治疗 ───────────────────────────────
            FriendlyHealing.giveLayers(player, target, 3);
            boolean applied = PlayerEffectProtection.apply(target, new MobEffectInstance(MobEffects.INSTANT_HEALTH, 1, SignSkillUpgrade.LULU_HEAL_AMPLIFIER.value(player, 0), false, true));
            int slowed = slowEnemies(player, target);
            if (applied) {
                var cast = Attempt.begin(target, "slime").forTicks(3);
                cast.source = player.getUUID();
                cast.ready = player == target && slowed >= 3;
            }
            recordActiveCooldown(player, "astral_dice:lulu_sign");
            CurrentCoreChipItem.onActiveSkillUsed(player);

            // 主动成功施加的 actionbar 反馈(带目标名;对自身时名字即自己)
            ChatNotices.send(player, "msg.astral_dice.lulu_healing_slime_applied", target.getDisplayName());
            ChatNotices.sendToOther(player, target, "msg.astral_dice.lulu_healing_slime_received", player.getDisplayName());
            LOGGER.debug("[Astral Dice][TargetSelection] {} applied to {}({}) by {} self={}",
                    ACTION_ID, target.getId(), target.getName().getString(), player.getName().getString(),
                    target == player);
        }
    }

    static {
        TargetSelectionRegistry.register(new HealingSlimeAction());
    }

    public LuluSignItem(Properties properties) {
        super(properties);
    }

    // 目标选择器前置门控:本立牌主动为选择器类 —— 按下主动键只开启目标选择会话并立即返回,
    // 会话时长取自 AstralGameplayConstants.SKILL_WAIT_SECONDS(秒),此处不写死数字;
    // 确认合法目标后才由 resumeGatedActiveSkill 走「风扇筹码发牌 + 立牌主动响应事件」。
    // 语义基准 = 1.21.1 `LuluSignItem.java` 第 153-156 行(逐字同形,纯平台无关代码)。
    @Override
    protected String selectorActionId() {
        return ACTION_ID;
    }

    // 第 0 刻也能触发被动并开始计算冷却。
    @Override
    protected void onHurt(Player player, DamageSource source, float amount) {
        long nowTick = player.level().getGameTime();
        long lastHurtTick = ModAttachments.getLuluLastHurtTick(player);
        if (lastHurtTick >= 0 && nowTick - lastHurtTick < HURT_COOLDOWN_TICKS) {
            return;
        }
        ModAttachments.setLuluLastHurtTick(player, nowTick);
        // 主动仍在生效时暂存减免，进入冷却时统一抵扣。
        long cdEnd = ModAttachments.getSignActiveCooldownEnd(player);
        if (BaseSignItem.isSignActiveLocked(player)) {
            ModAttachments.addSignActiveReductionPool(player, COOLDOWN_REDUCTION_TICKS);
        } else if (cdEnd > nowTick) {
            ModAttachments.setSignActiveCooldownEnd(player,
                    Math.max(nowTick, cdEnd - COOLDOWN_REDUCTION_TICKS));
        }
        HealingManager.add(player, 1);
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return assist(owner, owner);
    }

    static boolean assist(LivingEntity actor, LivingEntity target) {
        if (!FriendlyHealing.canReceive(target)) return false;
        int before = ModAttachments.getHealingPoints(target);
        int own = ModAttachments.getHealingPoints(actor);
        FriendlyHealing.giveLayers(actor, target, 3);
        int level = SignSkillUpgrade.LULU_HEAL_AMPLIFIER.value(BaseSignItem.equippedSignStack(actor), 0);
        boolean healed = PlayerEffectProtection.apply(target,
                new MobEffectInstance(MobEffects.INSTANT_HEALTH, 1, level, false, true));
        int slowed = slowEnemies(actor, target);
        return healed || slowed > 0 || ModAttachments.getHealingPoints(target) > before
                || ModAttachments.getHealingPoints(actor) > own;
    }

    private static int slowEnemies(LivingEntity player, LivingEntity target) {
        int slowed = 0;

        // ── 2. 范围能力(2026-09-28 起仅剩「敌对生物缓慢」):以**被指向的目标**为中心 ──────
        // 目标自身已吃到主体效果,故与旧实现排除施放者同构,这里排除目标本身。
        List<LivingEntity> nearby = RadiusTargets.find(target.level(), LivingEntity.class, target.position(), AstralGameplayConstants.LULU_ACTIVE_RANGE,
                e -> e != target);
        for (LivingEntity entity : nearby) {
            if (PartyRelations.isHostileTo(player, entity) && (player instanceof Player
                        || com.merlinkitsune.astral_dice.apiimpl.ActorTargets.mayDamage(player, entity))) {
                // 敌对生物:缓慢 1:00
                var slow = new MobEffectInstance(MobEffects.SLOWNESS, SLOWDOWN_TICKS, 0, false, true);
                if (SignControls.replacesActive(entity, slow) && PlayerEffectProtection.apply(entity, slow)) {
                    slowed++;
                    SignControls.applied(player, entity, SignControls.Kind.SLOW);
                }
            }
        }
        return slowed;
    }
}
