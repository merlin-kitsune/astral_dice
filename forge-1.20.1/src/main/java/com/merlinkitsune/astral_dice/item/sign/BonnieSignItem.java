package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.starengine.api.combat.HostileTargets;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import com.merlinkitsune.astral_dice.item.MarkManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.astral_dice.target.TargetSelectionManager;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.Optional;
import java.util.UUID;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/** 秘密侦探。调查目标的击杀归属由 InvestigationEventUtil 处理。 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public class BonnieSignItem extends BaseSignItem {
    private static final Logger LOGGER = LoggerFactory.getLogger(BonnieSignItem.class);

    static {
        TargetSelectionRegistry.register(new TargetSelectionAction() {
            @Override
            public String id() {
                return "bonnie_undercover";
            }

            @Override
            public TargetType targetType() {
                return TargetType.ENEMY_OR_RIVAL;
            }

            @Override
            public void apply(ServerPlayer player, LivingEntity target) {
                // 服务端唯一权威闸门;按裁决**不发 ActionBar**,提示只出现在目标选择器里(见 TargetSelectionClient#targetTagKey)。
                if (target.hasEffect(ModEffects.UNDERCOVER_INVESTIGATION.get())) {
                    LOGGER.info("AP_UNDERCOVER_REJECT: already_marked:target={}", target.getDisplayName().getString());
                    return;
                }
                ModAttachments.setUndercoverSource(target, Optional.of(player.getUUID()));
                target.addEffect(new MobEffectInstance(ModEffects.UNDERCOVER_INVESTIGATION.get(),
                        MobEffectInstance.INFINITE_DURATION, 0, false, true));
                int markLevel = MarkManager.apply(target);
                ItemStack coinStack = new ItemStack(ModItems.STAR_COIN.get(), markLevel * 2);
                // 全模组发币统一走中央漏斗(钱包开启且「获得即入钱包」打开时折算进钱包)。
                com.merlinkitsune.astral_dice.resource.ResourceConversion.giveItem(player, coinStack);
                if (markLevel * 2 >= 6)
                    Attempt.current(player, "undercover").targets.add(target.getUUID());
                recordActiveCooldown(player, "astral_dice:bonnie_sign");
                CurrentCoreChipItem.onActiveSkillUsed(player);
                ChatNotices.send(player, "msg.astral_dice.bonnie_undercover_applied", target.getDisplayName());
                LOGGER.debug("[Astral Dice][TargetSelection] bonnie_undercover applied to {}({}) by {} markLevel={}",
                        target.getId(), target.getName().getString(), player.getName().getString(), markLevel);
            }
        });
    }

    public BonnieSignItem(Properties properties) {
        super(properties);
    }

    @Override
    public void onEquip(top.theillusivec4.curios.api.SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        if (slotContext.entity() instanceof ServerPlayer serverPlayer
                && "stand".equals(slotContext.identifier()) && !slotContext.cosmetic()) {
            com.merlinkitsune.astral_dice.party.PartyManager.syncInvestigationDetective(serverPlayer);
        }
    }

    public static boolean canTarget(LivingEntity target) {
        return target != null && target.isAlive() && !target.hasEffect(ModEffects.UNDERCOVER_INVESTIGATION.get());
    }

    public static boolean castUndercover(LivingEntity actor, LivingEntity target) {
        if (actor == null || target == null || actor.level().isClientSide()) return false;
        if (!canTarget(target)) return false;
        boolean applied = target.addEffect(new MobEffectInstance(ModEffects.UNDERCOVER_INVESTIGATION.get(),
                MobEffectInstance.INFINITE_DURATION, 0, false, true));
        if (!applied || !target.hasEffect(ModEffects.UNDERCOVER_INVESTIGATION.get())) return false;
        ModAttachments.setUndercoverSource(target, Optional.of(actor.getUUID()));
        int markLevel = MarkManager.apply(target);
        int coins = markLevel * 2;
        if (coins > 0) {
            if (actor instanceof Player player) {
                com.merlinkitsune.astral_dice.resource.ResourceConversion.giveStarCoins(player, coins);
            } else {
                ServerPlayer owner = com.merlinkitsune.astral_dice.apiimpl.ActorAuthority.owner(actor);
                if (owner != null) {
                    com.merlinkitsune.astral_dice.resource.ResourceConversion.giveStarCoins(owner, coins);
                }
            }
        }
        return true;
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        if (player instanceof ServerPlayer serverPlayer) {
            com.merlinkitsune.astral_dice.party.PartyManager.onDetectiveUnequipped(serverPlayer);
        } else {
            ModAttachments.setInvestigationStage(player, 1);
            ModEffectRemoval.remove(player, ModEffects.INVESTIGATION_BONUS.get());
        }
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        if (holder == null) return;
        ModAttachments.setInvestigationStage(holder, 1);
        ModEffectRemoval.remove(holder, ModEffects.INVESTIGATION_BONUS.get());
    }

    @Override
    protected String selectorActionId() {
        return "bonnie_undercover";
    }

    @Override
    protected void onKill(Player killer, net.minecraft.world.entity.LivingEntity killed) {
        if (MarkManager.getLevel(killed) > 0
                && !(killed instanceof Player)
                && PartyRelations.isHostileTo(killer, killed)
                && killed.getMaxHealth() >= 20) {
            RandomCardHandler.giveCardTo(killer, RandomCardHandler.CardCategory.BATTLE);
            var run = Attempt.find(killer, "undercover");
            if (run != null && run.targets.remove(killed.getUUID())) Adv.award(killer, "h40");
        }
    }

    @Override
    protected void onKillEntity(LivingEntity killer, LivingEntity killed) {
        if (killer instanceof Player player) {
            onKill(player, killed);
            return;
        }
        if (killer == null || killed == null) return;
        if (MarkManager.getLevel(killed) > 0
                && !(killed instanceof Player)
                && PartyRelations.isHostileTo(killer, killed)
                && killed.getMaxHealth() >= 20) {
            RandomCardHandler.giveCardTo(killer, RandomCardHandler.CardCategory.BATTLE);
        }
    }

    @SubscribeEvent
    public static void onBonnieKill(LivingDeathEvent event) {
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        if (!(event.getSource().getEntity() instanceof LivingEntity killer)) return;
        if (!com.merlinkitsune.astral_dice.combat.DeathTriggerGuard.claim(event.getEntity(), "sign_kill")) return;
        SignHookDispatcher.fireKillHooks(killer, target);
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("bonnie", owner, "needs_player_session");
    }
}
