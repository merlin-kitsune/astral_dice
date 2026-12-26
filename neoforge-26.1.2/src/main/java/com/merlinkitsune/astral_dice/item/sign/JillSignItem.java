package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Adv;
import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.item.FriendlyHealing;
import com.merlinkitsune.astral_dice.resource.ResourceConversion;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;

import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.effect.StandSwiftnessEffect;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import java.util.Optional;
import net.minecraft.server.level.ServerLevel;
import com.merlinkitsune.astral_dice.event.WeirdDiceHandler;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.choice.CardChoiceManager;
import com.merlinkitsune.starengine.api.astral.choice.CardChoiceType;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import com.merlinkitsune.astral_dice.shop.CardShopCatalog;
import com.merlinkitsune.astral_dice.shop.CardTradeFilter;
import com.merlinkitsune.starengine.target.SelfTargetable;
import com.merlinkitsune.starengine.economy.StarEngineEconomy;
import com.merlinkitsune.starengine.target.TargetSelectionAction;
import com.merlinkitsune.starengine.target.TargetSelectionRegistry;
import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.SlotContext;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/**
 * 调酒师立牌（jill，奇特）。
 *
 * <p><b>被动「改变生活」</b>：调制结算时 3 张牌**全部同类型** ⇒ 自身与目标各获迅捷(1:00)；
 * 否则各 +3 星币。攻击、防御、效果各 1 张时，调酒师额外获得 2 星币。
 *
 * <p><b>主动「调制人生」</b>：目标选择器选一名玩家 → 选卡界面选 3 张（背包现有牌，不足 3 张直接取消、
 * 不进冷却）→ 按槽位顺序结算：攻击牌 +2 攻/张、防御牌 +2 防/张（均叠加，2:00）；效果牌每张各结算
 * 1 次 {@code heal(HEAL_AMOUNT)}（2 点/次；3 张 = 3 次治疗 = 6 点）—— **刻意逐张调用、不合并成一次
 * heal(6)**，这样治疗事件按张数各触发一次（多萝西「温暖」按次数叠层；赵赐福溢出 / 治疗失效等下游
 * 按每个治疗事件各结算一次，即 3 张共 3 次），无状态图标；随后消耗这 3 张、
 * 从商店可售池补 3 张。非全效果牌时目标另获 {@code jill_mixed}(2:00)，攻/防修饰符与内部的
 * 目标 + 到期刻只在攻击牌 + 防御牌 &gt; 0 时记录（全效果牌不写计时器）。
 */
public class JillSignItem extends BaseSignItem {
    private static final Logger LOGGER = LoggerFactory.getLogger(JillSignItem.class);

    public static final String ACTION_ID = "astral_dice:jill_mix";

    private static final int DURATION_TICKS = 2400;
    /** 每张效果牌提供的即时治疗量（每张各结算 1 次治疗：1 张 1 次 = 2 点、3 张 3 次 = 6 点）。 */
    private static final float HEAL_AMOUNT = 2.0F;
    public static final int COIN_PER_PROC = 3;
    public static final int THREE_TYPE_BONUS = 2;
    private static final String TARGET_ATTACK_KEY = "jill_target_attack";
    private static final String TARGET_ARMOR_KEY = "jill_target_armor";

    public JillSignItem(Properties properties) {
        super(properties);
    }

    static {
        TargetSelectionRegistry.register(new JillMixAction());
    }

    @Override
    protected boolean endsAtTargetSelection() {
        return false;
    }

    @Override
    protected String selectorActionId() {
        return ACTION_ID;
    }

    @Override
    protected boolean usesListTargetSelector() {
        return true;
    }

    @Override
    protected com.merlinkitsune.astral_dice.target.ListTargetRequest createListTargetRequest(
            ServerPlayer player, ItemStack stack) {
        return com.merlinkitsune.astral_dice.target.ListTargetRequest.playersAndMaids(
                        ACTION_ID, com.merlinkitsune.astral_dice.target.ListTargetScope.ALL_PLAYERS,
                        (sel, target) -> {
                            var action = TargetSelectionRegistry.get(ACTION_ID);
                            if (action != null) {
                                action.apply(sel, target);
                            }
                        })
                .includeSelf(true)
                .requiresDice(true)
                .gateActiveSkill(true)
                .build();
    }

    /** 背包里可用的卡牌数量（战斗牌 + 效果牌）。 */
    public static int countCards(Player player) {
        int count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (ModItems.isCardItem(stack)) count += stack.getCount();
        }
        return count;
    }

    private static final class JillMixAction implements TargetSelectionAction, SelfTargetable {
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
        public void onStarted(ServerPlayer player) {
            sendSignActionBar(player, "msg.astral_dice.jill_ready");
        }

        @Override
        public void apply(ServerPlayer player, LivingEntity target) {
            // The follow-up menu owns this activation. Cancelling it must not fire fan rewards.
            var pending = com.merlinkitsune.starengine.target.SignSelectionGate.take(player, ACTION_ID);
            if (!com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(target)) return;
            if (countCards(player) < 3) {
                sendSignActionBarColored(player, ChatFormatting.RED, "msg.astral_dice.jill_not_enough_cards");
                return;
            }
            ModAttachments.setJillPendingTarget(player, target.getUUID().toString());
            boolean opened = CardChoiceManager.startSign(player, CardChoiceManager.SLOTS_TRIPLE, 3,
                    CardChoiceType.ANY, ModItems.JILL_SIGN.get(),
                    com.merlinkitsune.astral_dice.target.ListTargetRequest.retain(target), chosen -> resolve(player, chosen, pending)) > 0;
            if (!opened) {
                ModAttachments.setJillPendingTarget(player, "");
                sendSignActionBarColored(player, ChatFormatting.RED, "msg.astral_dice.jill_not_enough_cards");
            }
        }
    }

    /** 选卡确认后的结算（服务端）。chosen 少于 3 ⇒ 视为取消：不结算、不进冷却。 */
    private static void resolve(ServerPlayer caster, List<ItemStack> chosen,
                                com.merlinkitsune.starengine.target.SignSelectionGate.Pending pending) {
        String uuid = ModAttachments.getJillPendingTarget(caster);
        ModAttachments.setJillPendingTarget(caster, "");
        if (chosen == null || chosen.size() < 3 || uuid.isEmpty()) return;
        LivingEntity target = resolveLivingTarget(caster, uuid);
        if (target == null) return;

        int attack = 0, defense = 0, effect = 0;
        for (ItemStack stack : chosen) {
            String type = CardRegistry.itemToType(stack);
            if (type != null) {
                if (CardRegistry.isDefense(type)) defense++;
                else attack++;
            } else if (ModItems.isEffectCard(stack)) {
                effect++;
            }
        }
        int total = attack + defense + effect;
        if (total < 3) return;

        // 全效果牌(3 张效果牌)只免去 jill_mixed 与内部计时器;被动(迅捷/星币)照常按「同类型 / 混搭」判定。
        boolean allEffect = effect == 3;
        boolean allSame = attack == 3 || defense == 3 || effect == 3;

        clearTargetBuff(caster);
        boolean mixed = !allEffect && PlayerEffectProtection.apply(target,
                new MobEffectInstance(ModEffects.JILL_MIXED, DURATION_TICKS, 0, false, true, true));
        if (mixed) {
            clearMixedModifiers(target);
            // A maid can unload while the saved Mix effect and caster lock are running.
            boolean persist = com.merlinkitsune.astral_dice.item.MaidHealing.isMaid(target);
            if (attack > 0) {
                SignAttributeUtil.apply(target, Attributes.ATTACK_DAMAGE, TARGET_ATTACK_KEY, attack * 2.0D,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE, persist);
            }
            if (defense > 0) {
                SignAttributeUtil.apply(target, Attributes.ARMOR, TARGET_ARMOR_KEY,
                        DiceCombatModifiers.armorValueForDefensePoints(defense * 2, target),
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE, persist);
            }
            ModAttachments.setJillBuffTarget(caster, target.getUUID().toString());
            ModAttachments.setJillBuffEnd(caster, target.level().getGameTime() + DURATION_TICKS);
        }
        int initialWarmth = DorothySignItem.warmthStacks(target);
        int healed = 0;
        if (effect > 0) {
            // 每张效果牌各结算 1 次 heal(2 点):3 张 = 3 次治疗 = 6 点。
            // 刻意逐张调用(不合并成一次 heal(6)) —— 治疗事件按张数各触发一次,多萝西「温暖」因此按次数叠层
            // (3 张 = +3 层),赵赐福溢出 / 治疗失效事件等下游也各结算一次。
            for (int i = 0; i < effect; i++) {
                if (FriendlyHealing.heal(caster, target, HEAL_AMOUNT) > 0) healed++;
            }
        }
        if (allSame) {
            int speedTicks = SignSkillUpgrade.JILL_SPEED_TICKS.value(caster, 1200);
            endSwiftnessCast(caster);
            ModAttachments.setJillSwiftnessTarget(caster, Optional.of(target.getUUID()));
            giveSwiftness(caster, caster, speedTicks);
            if (isSwiftnessEnabled(caster)) Adv.step(caster, "h25", "same");
            if (healed == 3 && initialWarmth == 2 && DorothySignItem.warmthStacks(target) == 5
                    && Adv.teammates(caster, target)) Attempt.begin(target, "warmth").forTicks(1200).target = caster.getUUID();
            if (target != caster) {
                giveSwiftness(caster, target, speedTicks);
                ChatNotices.sendToOther(caster, target, "msg.astral_dice.jill_received_swift", caster.getDisplayName());
            }
        } else {
            boolean allDifferent = attack == 1 && defense == 1 && effect == 1;
            boolean paid = StarEngineEconomy.deposit(caster, COIN_PER_PROC + (allDifferent ? THREE_TYPE_BONUS : 0));
            if (paid && allDifferent)
                Adv.step(caster, "h25", "mixed");
            if (allDifferent && mixed && Adv.teammates(caster, target))
                Attempt.begin(target, "mixed").forTicks(DURATION_TICKS).target = caster.getUUID();
            depositCoinsForActor(target, COIN_PER_PROC);
            ChatNotices.sendToOther(caster, target, "msg.astral_dice.jill_received_coins", caster.getDisplayName(), COIN_PER_PROC);
        }

        grantRandomCards(caster, 3);

        startTargetActiveCooldown(caster, target, SignActiveTargetLocks.JILL, mixed);
        CurrentCoreChipItem.onActiveSkillUsed(caster);
        if (pending != null) completeTargetedSkill(caster, pending.stack());
        if (!mixed) WeirdDiceHandler.onSignActiveEnded(caster);
        sendSignActionBar(caster, "msg.astral_dice.jill_done");
        LOGGER.info("AP_JILL: player={}:target={}:atk={}:def={}:eff={}:same={}:allEffect={}", caster.getName().getString(),
                target.getName().getString(), attack, defense, effect, allSame, allEffect);
    }

    /** 从商店可售池随机补 {@code count} 张牌（战斗牌 + 效果牌）。 */
    private static void grantRandomCards(ServerPlayer player, int count) {
        List<CardShopCatalog.PoolEntry> pool = new ArrayList<>();
        for (CardShopCatalog.PoolEntry entry : CardShopCatalog.entries()) {
            ItemStack probe = new ItemStack(entry.item().get());
            if (CardTradeFilter.isSellable(probe)) pool.add(entry);
        }
        if (pool.isEmpty()) return;
        for (int i = 0; i < count; i++) {
            CardShopCatalog.PoolEntry pick = CardShopCatalog.pickWeighted(player.getRandom(), pool);
            if (pick == null) return;
            ItemStack stack = new ItemStack(pick.item().get());
            if (!player.getInventory().add(stack)) player.drop(stack, false);
        }
    }

    /** 清除当前受惠目标身上的 jill 攻/防修饰符,并复位目标/到期刻记录(改投新目标前、到期、卸下时调用)。 */
    private static void giveSwiftness(LivingEntity caster, LivingEntity recipient, int ticks) {
        if (PlayerEffectProtection.apply(recipient,
                new MobEffectInstance(ModEffects.JILL_SWIFTNESS, ticks, 0, false, false, false))) {
            ModAttachments.setJillSwiftnessCaster(recipient, Optional.of(caster.getUUID()));
            StandSwiftnessEffect.refreshSpeed(recipient);
        }
    }

    public static boolean isSwiftnessEnabled(LivingEntity recipient) {
        if (recipient == null || !recipient.hasEffect(ModEffects.JILL_SWIFTNESS)) return false;
        UUID source = ModAttachments.getJillSwiftnessCaster(recipient).orElse(null);
        if (source == null || !(recipient.level() instanceof ServerLevel)) return false;
        if (!source.equals(recipient.getUUID())) return true;
        return CurioSlotUtil.hasDiceEquipped(recipient)
                && ModAttachments.getJillSwiftnessTarget(recipient).isPresent();
    }

    static void endOwnSwiftness(LivingEntity caster) {
        if (caster != null) removeOwnedSwiftness(caster, caster.getUUID());
    }

    private static void endSwiftnessCast(LivingEntity caster) {
        var targetId = ModAttachments.getJillSwiftnessTarget(caster);
        if (targetId.isEmpty()) return;
        ModAttachments.setJillSwiftnessTarget(caster, Optional.empty());
        removeOwnedSwiftness(caster, caster.getUUID());
        if (caster.level() instanceof ServerLevel) {
            LivingEntity target = SignActiveTargetLocks.findTarget(caster, targetId.get());
            if (target != null && target != caster) removeOwnedSwiftness(target, caster.getUUID());
        }
    }

    private static void removeOwnedSwiftness(LivingEntity recipient, UUID caster) {
        if (ModAttachments.getJillSwiftnessCaster(recipient).filter(caster::equals).isEmpty()) return;
        PlayerEffectProtection.removeNow(recipient, ModEffects.JILL_SWIFTNESS);
        ModAttachments.setJillSwiftnessCaster(recipient, Optional.empty());
        StandSwiftnessEffect.refreshSpeed(recipient);
    }

    private static void clearTargetBuff(LivingEntity caster) {
        String uuid = ModAttachments.getJillBuffTarget(caster);
        ModAttachments.setJillBuffTarget(caster, "");
        ModAttachments.setJillBuffEnd(caster, 0L);
        if (uuid.isEmpty()) return;
        LivingEntity target = resolveLivingTarget(caster, uuid);
        if (target == null) return;
        if (SignActiveTargetLocks.ownsActiveCast(caster, target, SignActiveTargetLocks.JILL)) {
            SignActiveTargetLocks.endEffect(target, SignActiveTargetLocks.JILL);
            PlayerEffectProtection.removeNow(target, ModEffects.JILL_MIXED);
        } else if (!SignActiveTargetLocks.hasActiveCast(target, SignActiveTargetLocks.JILL)) {
            clearMixedModifiers(target);
        }
    }

    static void clearMixedModifiers(LivingEntity target) {
        if (target == null) return;
        SignAttributeUtil.remove(target, Attributes.ATTACK_DAMAGE, TARGET_ATTACK_KEY);
        SignAttributeUtil.remove(target, Attributes.ARMOR, TARGET_ARMOR_KEY);
    }

    private static LivingEntity resolveLivingTarget(LivingEntity caster, String uuid) {
        if (caster == null || uuid == null || uuid.isEmpty() || !(caster.level() instanceof ServerLevel)) return null;
        try {
            return SignActiveTargetLocks.findTarget(caster, UUID.fromString(uuid));
        } catch (IllegalArgumentException ignored) {
            return null;
        }
    }

    private static void depositCoinsForActor(LivingEntity recipient, int amount) {
        if (recipient == null || amount <= 0) return;
        if (recipient instanceof ServerPlayer player) {
            StarEngineEconomy.deposit(player, amount);
            return;
        }
        ServerPlayer owner = ActorAuthority.owner(recipient);
        if (owner != null) {
            ResourceConversion.giveStarCoins(owner, amount);
        }
    }

    private static void grantRandomCardsForEntity(LivingEntity actor, int count) {
        List<CardShopCatalog.PoolEntry> pool = new ArrayList<>();
        for (CardShopCatalog.PoolEntry entry : CardShopCatalog.entries()) {
            ItemStack probe = new ItemStack(entry.item().get());
            if (CardTradeFilter.isSellable(probe)) pool.add(entry);
        }
        if (pool.isEmpty()) return;
        for (int i = 0; i < count; i++) {
            CardShopCatalog.PoolEntry pick = CardShopCatalog.pickWeighted(actor.getRandom(), pool);
            if (pick == null) return;
            ItemStack stack = new ItemStack(pick.item().get());
            if (!PlayerLikeTargets.giveCardFrom(null, actor, stack) && !stack.isEmpty()
                    && actor.level() instanceof ServerLevel serverLevel) {
                actor.spawnAtLocation(serverLevel, stack);
            }
        }
    }

    /** 实体动作前置校验：要求 3 张非临时实卡（与玩家选卡槽口径一致，禁止洗白临时牌）。 */
    public static boolean canApplyMixForEntity(LivingEntity caster, LivingEntity target, List<ItemStack> chosen) {
        if (caster == null || target == null || caster.level().isClientSide() || chosen == null || chosen.size() != 3) {
            return false;
        }
        int total = 0;
        for (ItemStack stack : chosen) {
            if (stack == null || stack.isEmpty()
                    || com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.isTemporary(stack)) {
                return false;
            }
            if (CardRegistry.itemToType(stack) != null || ModItems.isEffectCard(stack)) {
                total++;
            }
        }
        return total == 3;
    }

    /** 实体动作入口：调用方已完成 3 张实卡扣除，此处按与玩家同口径结算调制、被动与补牌。 */
    public static boolean applyMixForEntity(LivingEntity caster, LivingEntity target, List<ItemStack> chosen) {
        if (!canApplyMixForEntity(caster, target, chosen)) {
            return false;
        }
        int attack = 0, defense = 0, effect = 0;
        for (ItemStack stack : chosen) {
            String type = CardRegistry.itemToType(stack);
            if (type != null) {
                if (CardRegistry.isDefense(type)) defense++;
                else attack++;
            } else if (ModItems.isEffectCard(stack)) {
                effect++;
            }
        }
        if (attack + defense + effect != 3) return false;

        boolean allEffect = effect == 3;
        boolean allSame = attack == 3 || defense == 3 || effect == 3;

        clearTargetBuff(caster);
        boolean mixed = !allEffect && PlayerEffectProtection.apply(target,
                new MobEffectInstance(ModEffects.JILL_MIXED, DURATION_TICKS, 0, false, true, true));
        if (mixed) {
            clearMixedModifiers(target);
            if (attack > 0) {
                SignAttributeUtil.apply(target, Attributes.ATTACK_DAMAGE, TARGET_ATTACK_KEY, attack * 2.0D,
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE);
            }
            if (defense > 0) {
                SignAttributeUtil.apply(target, Attributes.ARMOR, TARGET_ARMOR_KEY,
                        DiceCombatModifiers.armorValueForDefensePoints(defense * 2, target),
                        net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE);
            }
            ModAttachments.setJillBuffTarget(caster, target.getUUID().toString());
            ModAttachments.setJillBuffEnd(caster, target.level().getGameTime() + DURATION_TICKS);
            SignActiveTargetLocks.begin(caster, target, SignActiveTargetLocks.JILL);
        }
        if (effect > 0) {
            for (int i = 0; i < effect; i++) {
                FriendlyHealing.heal(caster, target, HEAL_AMOUNT);
            }
        }
        if (allSame) {
            int speedTicks = SignSkillUpgrade.JILL_SPEED_TICKS.value(
                    SignEquipCheck.findActiveSign(caster, ModItems.JILL_SIGN.get()), 1200);
            endSwiftnessCast(caster);
            ModAttachments.setJillSwiftnessTarget(caster, Optional.of(target.getUUID()));
            giveSwiftness(caster, caster, speedTicks);
            if (target != caster) {
                giveSwiftness(caster, target, speedTicks);
                ChatNotices.sendToOther(caster, target, "msg.astral_dice.jill_received_swift", caster.getDisplayName());
            }
        } else {
            boolean allDifferent = attack == 1 && defense == 1 && effect == 1;
            depositCoinsForActor(caster, COIN_PER_PROC + (allDifferent ? THREE_TYPE_BONUS : 0));
            depositCoinsForActor(target, COIN_PER_PROC);
            ChatNotices.sendToOther(caster, target, "msg.astral_dice.jill_received_coins", caster.getDisplayName(), COIN_PER_PROC);
        }

        grantRandomCardsForEntity(caster, 3);
        LOGGER.info("AP_JILL_ENTITY: actor={}:target={}:atk={}:def={}:eff={}:same={}:allEffect={}",
                caster.getName().getString(), target.getName().getString(), attack, defense, effect, allSame, allEffect);
        return true;
    }

    @Override
    protected int actorLockTicks(LivingEntity owner) {
        return SignActiveTargetLocks.actorLockTicks(owner, SignActiveTargetLocks.JILL);
    }

    @Override
    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity caster = slotContext.entity();
        if (caster == null) return;
        Level level = caster.level();
        if (level.isClientSide()) return;
        long end = ModAttachments.getJillBuffEnd(caster);
        if (end > 0L && level.getGameTime() >= end) {
            LivingEntity target = resolveLivingTarget(caster, ModAttachments.getJillBuffTarget(caster));
            if (target == null || !SignActiveTargetLocks.ownsActiveCast(caster, target, SignActiveTargetLocks.JILL)) {
                clearTargetBuff(caster);
            }
        }
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        if (player.getUUID().toString().equals(ModAttachments.getJillBuffTarget(player))) clearTargetBuff(player);
    }

    @Override
    public void clearEntitySignData(LivingEntity owner, ItemStack stack) {
        super.clearEntitySignData(owner, stack);
        if (owner == null || owner.level().isClientSide()) return;
        if (owner.getUUID().toString().equals(ModAttachments.getJillBuffTarget(owner))) clearTargetBuff(owner);
        endOwnSwiftness(owner);
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("jill", owner, "needs_cards_input");
    }
}
