package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.advancement.Attempt;

import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.player.Player;

import org.slf4j.LoggerFactory;

import org.slf4j.Logger;

import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.card.ExclusiveCardUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.astral_dice.target.TargetSelectionManager;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import net.minecraft.ChatFormatting;
import net.minecraft.server.level.ServerPlayer;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.minecraft.world.entity.LivingEntity;
import java.util.Optional;
import java.util.UUID;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;

/**
 * 占星师立牌(命名:haiqing)。
 * 被动 1:骰神赐福期间骰点=6 时立即获得 6 星币。
 * 被动 2：带「虚弱印记」的目标死亡时，施印者获得 3 星币。完成击杀的玩家获得「命运的指引」。
 * 主动:使用目标选择器选择目标并施加"虚弱印记"5:00(选择器目标规则:敌对生物或非队友玩家,
 * 选择者无队伍时对所有玩家生效;不符合规则的目标不可选中)。
 *
 * 主动为"目标选择器"类技能:触发后经 {@link TargetSelectionManager} 进入选择模式,
 * 确认时由 {@link TargetSelectionAction#apply} 施加效果并开始玩家级冷却;取消/超时不冷却。
 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class HaiqingSignItem extends BaseSignItem {
    private static final Logger LOGGER = LoggerFactory.getLogger(HaiqingSignItem.class);
    public static final int WEAK_MARK_COINS = 3;

    static {
        TargetSelectionRegistry.register(new TargetSelectionAction() {
            @Override
            public String id() {
                return "haiqing_weak_mark";
            }

            @Override
            public TargetType targetType() {
                return TargetType.ENEMY_OR_RIVAL;
            }

            @Override
            public void apply(ServerPlayer player, LivingEntity target) {
                // 施加"虚弱印记"5:00 + 虚弱效果,记录施印者，供击杀奖励结算
                ModAttachments.setWeakMarkSource(target, Optional.of(player.getUUID()));
                PlayerEffectProtection.apply(target, new MobEffectInstance(ModEffects.WEAK_MARK, 6000, 0, false, true));
                PlayerEffectProtection.apply(target, new MobEffectInstance(MobEffects.WEAKNESS, 6000, 0, false, true));
                recordActiveCooldown(player, "astral_dice:haiqing_sign");
                CurrentCoreChipItem.onActiveSkillUsed(player);
                ActionBars.notice(player, "msg.astral_dice.haiqing_weak_mark_applied", target.getDisplayName());
                LOGGER.debug("[Astral Dice][TargetSelection] haiqing_weak_mark applied to {}({}) by {}",
                        target.getId(), target.getName().getString(), player.getName().getString());
            }
        });
    }

    public HaiqingSignItem(Properties properties) {
        super(properties);
    }

    // 目标选择器前置门控:本立牌主动为选择器类 —— 按下主动键只开启目标选择会话,
    // 会话时长取自 AstralGameplayConstants.SKILL_WAIT_SECONDS(秒),此处不写死数字;
    // 确认合法目标后才继续原流程(风扇筹码发牌 + 立牌主动响应事件;冷却与电流核心充能由
    // 本类注册的 TargetSelectionAction#apply 在确认时写入)。
    @Override
    protected String selectorActionId() {
        return "haiqing_weak_mark";
    }

    public static void giveCoins(LivingEntity receiver, int count) {
        if (receiver == null || count <= 0 || receiver.level().isClientSide()) return;
        ItemStack coins = new ItemStack(ModItems.STAR_COIN.get(), count);
        if (!com.merlinkitsune.astral_dice.target.PlayerLikeTargets.giveItem(receiver, coins) && !coins.isEmpty()) {
            net.minecraft.world.Containers.dropItemStack(
                    receiver.level(), receiver.getX(), receiver.getY(), receiver.getZ(), coins);
        }
    }

    public static boolean canApplyWeakMark(LivingEntity target) {
        if (target == null || !target.isAlive()) return false;
        MobEffectInstance probe = new MobEffectInstance(ModEffects.WEAK_MARK, 6000, 0, false, true);
        return target.canBeAffected(probe) && SignControls.replacesActive(target, probe);
    }

    public static boolean applyWeakMark(LivingEntity caster, LivingEntity target) {
        if (caster == null || target == null || caster.level().isClientSide()) return false;
        if (!SignEquipCheck.isEquipped(caster, ModItems.HAIQING_SIGN.get())) return false;
        MobEffectInstance mark = new MobEffectInstance(ModEffects.WEAK_MARK, 6000, 0, false, true);
        if (!target.canBeAffected(mark) || !SignControls.replacesActive(target, mark)) return false;
        if (!PlayerEffectProtection.apply(target, mark)) return false;
        PlayerEffectProtection.apply(target, new MobEffectInstance(MobEffects.WEAKNESS, 6000, 0, false, true));
        ModAttachments.setWeakMarkSource(target, Optional.of(caster.getUUID()));
        return SignEntitySkills.ok("haiqing", caster, 6000);
    }

    public static void grantWeakMarkKillReward(Player applier, Player killer) {
        grantWeakMarkKillReward((LivingEntity) applier, (LivingEntity) killer);
    }

    public static void grantWeakMarkKillReward(LivingEntity applier, LivingEntity killer) {
        if (applier == null || applier.level().isClientSide()) return;
        if (!SignEquipCheck.isEquipped(applier, ModItems.HAIQING_SIGN.get())) return;
        int coins = SignSkillUpgrade.HAIQING_MARK_COINS.value(applier, WEAK_MARK_COINS);
        giveCoins(applier, coins);

        if (applier instanceof Player applierPlayer && killer != applier) {
            sendSignActionBarColored(applierPlayer, ChatFormatting.YELLOW, "msg.astral_dice.weak_mark_assist_reward",
                    coins);
        }
        if (killer == null) return;

        ItemStack card = new ItemStack(ModItems.FATE_GUIDANCE_CARD.get());
        if (killer instanceof Player killerPlayer) {
            ExclusiveCardUtil.setOwner(card, killerPlayer);
            VitaminPillChipItem.giveCard(killerPlayer, card);
            if (killer == applier) {
                if (card.isEmpty()) Attempt.begin(killerPlayer, "fortune");
                sendSignActionBarColored(killerPlayer, ChatFormatting.YELLOW, "msg.astral_dice.weak_mark_own_reward",
                        coins);
            } else {
                sendSignActionBarColored(killerPlayer, ChatFormatting.YELLOW, "msg.astral_dice.weak_mark_kill_reward");
            }
        } else {
            ExclusiveCardUtil.setActorOwner(card, killer);
            if (!com.merlinkitsune.astral_dice.target.PlayerLikeTargets.giveCardFrom(applier, killer, card)
                    && !card.isEmpty()) {
                net.minecraft.world.Containers.dropItemStack(
                        killer.level(), killer.getX(), killer.getY(), killer.getZ(), card);
            }
        }
    }

    private static LivingEntity findEntity(net.minecraft.server.MinecraftServer server, UUID id) {
        if (server == null || id == null) return null;
        Player player = server.getPlayerList().getPlayer(id);
        if (player != null) return player;
        for (net.minecraft.server.level.ServerLevel world : server.getAllLevels()) {
            if (world.getEntity(id) instanceof LivingEntity living) return living;
        }
        return null;
    }

    @SubscribeEvent
    public static void onWeakMarkKill(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        if (!target.hasEffect(ModEffects.WEAK_MARK)) return;
        Optional<UUID> source = ModAttachments.getWeakMarkSource(target);
        if (!com.merlinkitsune.astral_dice.combat.DeathTriggerGuard.claim(event.getEntity(), "weak_mark")) return;
        if (source.isEmpty()) return;
        if (target.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            LivingEntity applier = findEntity(serverLevel.getServer(), source.get());
            if (applier != null) {
                LivingEntity killer = event.getSource().getEntity() instanceof LivingEntity k
                        && com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(k) ? k : null;
                HaiqingSignItem.grantWeakMarkKillReward(applier, killer);
            }
        }
    }


    // 虚弱印记结束(计时归零或目标死亡):清除印记来源
    @SubscribeEvent
    public static void onWeakMarkExpired(MobEffectEvent.Expired event) {
        MobEffectInstance effect = event.getEffectInstance();
        if (effect == null || effect.getEffect() == null
                || effect.getEffect().value() != ModEffects.WEAK_MARK.get()) return;
        LivingEntity entity = event.getEntity();
        if (entity.level().isClientSide()) return;
        ModAttachments.setWeakMarkSource(entity, Optional.empty());
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("haiqing", owner, "needs_player_session");
    }
}
