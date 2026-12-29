package com.merlinkitsune.astral_dice.item.sign;
import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import com.merlinkitsune.astral_dice.apiimpl.PackService;
import com.merlinkitsune.starengine.api.astral.PackAccess.Kind;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.starengine.item.CuriosCompat;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.core.registries.BuiltInRegistries;
import com.merlinkitsune.starengine.api.astral.AstralDiceApi;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import net.minecraft.ChatFormatting;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.level.Level;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.item.AstralCurioItem;
import com.merlinkitsune.astral_dice.item.chip.FanBigChipItem;
import com.merlinkitsune.astral_dice.item.chip.FanSmallChipItem;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;

public abstract class BaseSignItem extends Item implements AstralCurioItem {
    private static final Logger LOGGER = LoggerFactory.getLogger(BaseSignItem.class);
    public BaseSignItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        if (!CompanionEquipment.acceptsCurio(slotContext, stack)) return false;
        // 立牌只能放入"stand"饰品栏
        if (!"stand".equals(slotContext.identifier())) return false;
        // 禁止重复装备相同的立牌(服务端校验;客户端直接放行避免误判)
        if (slotContext.entity().level().isClientSide()) return true;
        // During replacement the old inventory may still contain a separate copy of this sign.
        if (CompanionEquipment.restoringCurio(slotContext, stack)) return true;
        boolean dup = CurioSlotUtil.hasSameItemEquipped(slotContext.entity(), stack);
        if (dup) {
            LOGGER.warn("[Astral Dice][canEquip] 立牌被判定为重复装备被拒: item={}",
                    stack);
        }
        return !dup;
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        if (slotContext.cosmetic() || !"stand".equals(slotContext.identifier())) return;
        tickEquipped(slotContext, stack);
    }

    public final void removedFromSource(LivingEntity holder, ItemStack original, ItemStack saved) {
        SignCounterTransfer.untrack(original);
        clearEntitySignData(holder, saved);
        ActorSigns.removed(holder, this);
    }

    public final void tickEquipped(SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        SignCounterTransfer.trackEquipped(holder, stack);
        // 总闸门:未佩戴骰子 / 槽位未激活 / 非玩家缺 SIGNS 能力 ⇒ 立牌的一切持续被动都不生效(值保留在物品数据/附件上)
        if (SignEquipCheck.findActiveSign(holder, this) != stack) {
            if (!(holder instanceof Player)) {
                SignDiceState.suspendEntitySkills(holder);
            }
            return;
        }

        if (!(holder instanceof Player)) ActorSigns.reconcile(holder, this);
        onCurioTick(slotContext, stack);
    }

    protected void onCurioTick(SlotContext slotContext, ItemStack stack) {
    }

    /**
     * 立牌主动技能触发(服务端):触发立牌栏(唯一槽位)中立牌的技能。
     * 判定顺序:
     * 0. 锁定(生效中)态(第二批「三态化」):本主动施加的计时器仍在跑时按键无效;
     * 1. 玩家级冷却（重新装备外发型立牌须重新计时）:冷却中按键无效;
     * 2. 目标选择会话(占星师/秘密侦探等需选择目标的技能):选择进行中按键无效;
     * 3. 触发成功:非选择器类技能立即开始玩家级冷却;选择器类技能待其确认目标/超时后再计算。
     */
    public static void performSkillForCurio(Player player) {
        if (player.level().isClientSide()) return;
        performSkill(player, equippedSignStack(player));
    }

    /** 当前装备立牌施放后的冷却时长，单位为 tick。 */
    public static int equippedActiveCooldownTicks(Player player) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return 0;
        ItemStack equipped = equippedSignStack(player);
        if (equipped.getItem() instanceof BaseSignItem sign) {
            return sign.activeCooldownBaseTicks(player);
        }
        com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec addon = AddonSignRegistry.find(equipped);
        return addon == null ? 0 : (int) ChargeManager.signCooldownTicks(player, addon.activeCooldownTicks());
    }

    public static boolean refreshUpgradeAttributes(Player player) {
        return refreshUpgradeAttributes(player, CurioSlotUtil.hasDiceEquipped(player));
    }

    public static boolean refreshUpgradeAttributes(Player player, boolean diceEquipped) {
        ItemStack physicalSign = diceEquipped ? equippedSignStack(player) : ItemStack.EMPTY;
        ItemStack sign = ((physicalSign.getItem() instanceof BaseSignItem baseSign
                && SignEquipCheck.findActiveSign(player, baseSign) == physicalSign)
                || (AddonSignRegistry.isAddonSign(physicalSign)
                && SignEquipCheck.findActiveSign(player, s -> s == physicalSign) == physicalSign))
                ? physicalSign : ItemStack.EMPTY;
        PadmanSignItem.refreshUpgradeSpeed(player, sign);
        SignLevelUpgrade.StatBonuses bonuses = SignLevelUpgrade.passiveBonuses(sign);
        int revival = sign.getItem() instanceof HiroSignItem ? HiroSignItem.revivalBonus(player) : 0;
        DiceCombatModifiers.setAttackPowerBonus(player, "sign_level_attack", bonuses.attackPower() + revival);
        DiceCombatModifiers.setDefenseArmorBonus(player, "sign_level_defense", bonuses.defensePower());
        SignAttributeUtil.apply(player, Attributes.MOVEMENT_SPEED, "sign_level_movement_speed",
                bonuses.movementSpeedPercent() / 100.0D, AttributeModifier.Operation.MULTIPLY_TOTAL);
        int health = bonuses.maxHealth() + revival;
        float previousMaximum = player.getMaxHealth();
        // Vanilla restores saved health before ticking equipped items.
        SignAttributeUtil.applyPersistent(player, Attributes.MAX_HEALTH, "sign_level_max_health", health,
                AttributeModifier.Operation.ADDITION);
        float maximum = player.getMaxHealth();
        if (maximum < previousMaximum && player.getHealth() > maximum) {
            player.setHealth(maximum);
        }
        return health > 0;
    }

    /** Whether this is the equipped stack that receives the active skill key. */
    public static boolean isActiveSkillSource(Player player, ItemStack stack) {
        return player != null && !stack.isEmpty() && equippedSignStack(player) == stack;
    }

    public static ItemStack equippedSignStack(Player player) {
        return equippedSignStack((net.minecraft.world.entity.LivingEntity) player);
    }

    public static ItemStack equippedSignStack(net.minecraft.world.entity.LivingEntity player) {
        if (CompanionEquipment.merged(player)) return CompanionEquipment.INSTANCE.loadout(player).sign();
        var curios = CuriosCompat.getCuriosInventory(player);
        if (curios.isEmpty()) return ItemStack.EMPTY;
        var handlerOpt = curios.get().getStacksHandler("stand");
        if (handlerOpt.isEmpty()) return ItemStack.EMPTY;
        var handler = handlerOpt.get();
        if (handler.getSlots() <= 0) return ItemStack.EMPTY;
        return handler.getStacks().getStackInSlot(0);
    }

    // 服务端统一执行立牌栏主动技能，集中处理冷却、目标选择和筹码响应。
    // 1. 玩家级冷却（重新装备外发型立牌须重新计时）:冷却中按键无效;
    // 2. 目标选择会话检查(占星师/秘密侦探等需选择目标的技能):选择进行中按键无效;
    // 3. 触发成功:非选择器类技能立即开始玩家级冷却;选择器类技能待确认目标后再开始冷却(取消/超时不冷却)。
    private static void performSkill(Player player, ItemStack stack) {
        if (!(stack.getItem() instanceof BaseSignItem sign)) {
            com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec addon = AddonSignRegistry.find(stack);
            if (addon != null) {
                performAddonSkill(player, stack, addon);
            }
            return;
        }
        // 总闸门:未佩戴骰子 ⇒ 立牌主动技能不可用(与被动同一口径)
        if (!CurioSlotUtil.hasDiceEquipped(player)) {
            notifyActionBar(player, "msg.astral_dice.need_dice", net.minecraft.network.chat.Component.empty(), ChatFormatting.RED);
            return;
        }
        if (SignEquipCheck.findActiveSign(player, sign) != stack) return;
        // A packet can equip and activate before Curios has ticked the slot.
        SignReequipCooldown.equipped(player, sign);
        SignDiceState.reconcile(player, true);
        long now = player.level().getGameTime();
        net.minecraft.network.chat.Component signName = stack.getHoverName();
        // 0. 锁定(生效中)态检查(第二批「三态化」第 1/4 条):本主动技能施加的计时器仍在跑时按键无效,
        //    提示"<立牌名>主动技能生效中!"。判定**置于冷却分支之前**,因此锁定期内电流核心筹码
        //    根本走不到冷却分支(不触发、不扣充能),第 5 条自然满足。
        tickSignActiveLock(player);
        if (isSignActiveLocked(player)) {
            notifyActionBar(player, "msg.astral_dice.sign_active_in_effect", signName, ChatFormatting.RED);
            return;
        }
        // 1. 玩家级冷却检查:冷却中按键默认无效,并明确提示"<立牌名>冷却中"(修复:触发成功与冷却拒绝的反馈混淆)
        //    电流核心筹码:冷却中按下主动技能键 → 按剩余冷却占比消耗充能并立即使冷却完成(佩戴且充能足够时)
        long cdEnd = ModAttachments.getSignActiveCooldownEnd(player);
        if (cdEnd > 0 && now < cdEnd) {
            int coreResult = com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem
                    .tryFinishCooldown(player, cdEnd, now);
            if (coreResult != com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem.FINISH_NONE) {
                // 已完成冷却(等待玩家再次按键释放)或充能不足(已提示):不再叠加默认冷却提示
                return;
            }
            notifyActionBar(player, "hud.astral_dice.sign_active_cooldown", signName, ChatFormatting.RED);
            return;
        }
        // 2. 目标选择会话检查:已处于**按键开启的**选择模式时按键无效(防重复进入)。
        //    ⚠️ 2026-10-05 起客户端主动技能键**不再**先取消选择 ⇒ 本判定是该场景下**唯一**的闸门
        //    (该会话中按 J 会静默无效;要取消请用 右键+潜行 / ESC / 等超时)。
        //    ⚠️ 「手持即选择」会话(效果牌握在主手时自动开启,由物品而非按键驱动)不在此列 ——
        //    玩家从未按过键开它,故不得拦住主动技能键(2026-09-24 用户报 BUG:
        //    「手持活体书页时,无法触发主动技能」)。
        if (com.merlinkitsune.astral_dice.target.TargetSelectionManager.isSelectingByKey(player)
                || com.merlinkitsune.astral_dice.target.ListTargetSelectionManager.isSelecting(player)) return;
        // 2.5 「目标选择器类」立牌的前置门控:按下主动键**只**开启目标选择会话并立即返回。
        //     本次主动的效果、玩家级冷却/锁定、电流核心充能、风扇筹码发牌与立牌主动响应事件(含默认提示)
        //     **全部推迟到确认合法目标之后**(恢复点见 resumeGatedActiveSkill);效果与冷却/充能由各
        //     TargetSelectionAction#apply 负责,恢复流程不重复写一次。
        //     AstralGameplayConstants.SKILL_WAIT_SECONDS(秒)内未选择或取消 ⇒ 记录被清除,
        //     该次主动等同「未使用」(不发牌/不进冷却/不施效果)。
        //     actionId 为 null 的立牌(其余全部立牌)不走本分支,下方原流程逐字不变。
        String gatedActionId = sign.selectorActionId();
        if (gatedActionId != null) {
            // 2026-10-29 用户裁决 D4(动画窗口,同日收窄):窗口期内**只**拦「会打开选择器/界面」的这条分支 ——
            // 动画播放中不得再开第二个界面;handleUse 直通类立牌不受影响,照旧施放。
            // 本类主动技能唯一的节流手段仍是技能自身冷却(D1:不查、也不占用全局事件窗口)。
            if (player instanceof net.minecraft.server.level.ServerPlayer animPlayer
                    && com.merlinkitsune.astral_dice.event.EventAnimationLock.isAnimating(animPlayer)) {
                LOGGER.info("AP_EVENT_ANIM: block:{}:{}", player.getGameProfile().getName(), "sign_active_skill");
                sendSignActionBarColored(player, ChatFormatting.RED,
                        com.merlinkitsune.astral_dice.event.EventAnimationLock.NOTICE_KEY);
                return;
            }
            // 2.4 「选择器类」立牌的**前置拒绝**钩子(2026-09-27 新增,为教主立牌「降神生效中不可重复施放」):
            //     返回 false ⇒ 只发提示并立即返回 —— 不开选择会话、不发牌、不进冷却/锁定、不充能。
            //     缺省实现恒为 true ⇒ 其余立牌走与原流程逐字相同的分支。
            if (!sign.canBeginSelectorSession(player)) return;
            if (!(player instanceof net.minecraft.server.level.ServerPlayer serverPlayer)) return;
            if (sign.usesListTargetSelector()) {
                var req = sign.createListTargetRequest(serverPlayer, stack);
                if (req != null && com.merlinkitsune.astral_dice.target.ListTargetSelectionManager.open(serverPlayer, req)) {
                    com.merlinkitsune.starengine.target.SignSelectionGate.arm(player, gatedActionId, stack);
                    playSkillUseSound(player);
                }
                return;
            }
            if (com.merlinkitsune.astral_dice.target.TargetSelectionManager.start(serverPlayer, gatedActionId, true)) {
                com.merlinkitsune.starengine.target.SignSelectionGate.arm(player, gatedActionId, stack);
            }
            // 主动技能**生效**音效（2026-09-27 用户裁决：进入目标选择器也算生效）
            playSkillUseSound(player);
            return;
        }
        // 3. 触发主动技能
        InteractionResultHolder<ItemStack> result = sign.handleUse(player.level(), player, stack);
        if (result.getResult() != InteractionResult.SUCCESS) return;
        // 主动技能**生效**音效（非选择器类立牌的实际施放）
        // 所有立牌统一「按下主动技能键（本方法走到 SUCCESS）即播」，
        // 不再有「点击使用时不播、等玩家在界面里确认才播」的立牌门控。
        playSkillUseSound(player);
        // 4. 手持风扇-大筹码:使用主动技能后,获得一张随机效果牌(不含专属),并对周围范围内敌对目标施加标记
        FanBigChipItem.applyAfterSignSkill(player);
        FanSmallChipItem.applyAfterSignSkill(player);
        // 5. 立牌主动技能响应事件:立牌类订阅本事件注册自身 ActionBar 反馈(见 SignActiveTriggeredEvent);
        //    无任何处理器响应(未注册)时,发送默认提示"xxx立牌:主动技能已启动!"
        com.merlinkitsune.starengine.event.SignActiveTriggeredEvent triggered =
                new com.merlinkitsune.starengine.event.SignActiveTriggeredEvent(player, stack);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(triggered);
        if (!triggered.isHandled()) {
            notifyActionBar(player, "msg.astral_dice.sign_active_triggered", signName, ChatFormatting.YELLOW);
        }
        SignActivationBus.fire(player, stack);
        // 6. 冷却:目标选择器类技能(已进入选择会话)待确认目标后在 apply 中开始冷却;其余立牌立即开始玩家级冷却。
        //    ⚠️ 判据用 isSelectingByKey:「手持即选择」会话不算「本次主动开了会话」,否则玩家握着效果牌
        //    放技能时会被误判 ⇒ 冷却/锁定与电流核心充能**全部不生效**。
        if (!com.merlinkitsune.astral_dice.target.TargetSelectionManager.isSelectingByKey(player)) {
            boolean enteredLock = sign.startActiveLockOnUse(player, now);
            sign.recordActiveCooldown(player, now, enteredLock);
            // 电流核心筹码:主动技能实际生效时充能 +1(进入锁定时同样计一次;与是否立即起冷却无关)
            com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem.onActiveSkillUsed(player);
            // 诡异骰子:主动技能**结束** ⇒ 获得 5 点治愈。
            // 瞬时型立牌没有生效期 ⇒ 结束与施放完成同一刻;有生效期的立牌(enteredLock)
            // 由 SignActiveLockMachine#endLockAndStartCooldown 在锁定寿终时结算,两条互斥。
            if (!enteredLock) {
                com.merlinkitsune.astral_dice.event.WeirdDiceHandler.onSignActiveEnded(player);
            }
        }
    }

    private static void performAddonSkill(Player player, ItemStack stack,
                                          com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec addon) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) {
            notifyActionBar(player, "msg.astral_dice.need_dice", net.minecraft.network.chat.Component.empty(), ChatFormatting.RED);
            return;
        }
        if (SignEquipCheck.findActiveSign(player, s -> s == stack) != stack) return;
        long now = player.level().getGameTime();
        net.minecraft.network.chat.Component signName = stack.getHoverName();
        tickSignActiveLock(player);
        if (isSignActiveLocked(player)) {
            notifyActionBar(player, "msg.astral_dice.sign_active_in_effect", signName, ChatFormatting.RED);
            return;
        }
        long cdEnd = ModAttachments.getSignActiveCooldownEnd(player);
        if (cdEnd > 0 && now < cdEnd) {
            int coreResult = com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem
                    .tryFinishCooldown(player, cdEnd, now);
            if (coreResult != com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem.FINISH_NONE) {
                return;
            }
            notifyActionBar(player, "hud.astral_dice.sign_active_cooldown", signName, ChatFormatting.RED);
            return;
        }
        if (com.merlinkitsune.astral_dice.target.TargetSelectionManager.isSelectingByKey(player)
                || com.merlinkitsune.astral_dice.target.ListTargetSelectionManager.isSelecting(player)) return;
        var target = resolveAddonPlayerTarget(player, addon.ability());
        var preview = addon.preview().apply(player, stack, target);
        if (preview == null || !preview.ready()) return;
        var outcome = addon.activate().apply(player, stack, target);
        if (outcome == null || !outcome.committed()) return;
        playSkillUseSound(player);
        FanBigChipItem.applyAfterSignSkill(player);
        FanSmallChipItem.applyAfterSignSkill(player);
        com.merlinkitsune.starengine.event.SignActiveTriggeredEvent triggered =
                new com.merlinkitsune.starengine.event.SignActiveTriggeredEvent(player, stack);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(triggered);
        if (!triggered.isHandled()) {
            notifyActionBar(player, "msg.astral_dice.sign_active_triggered", signName, ChatFormatting.YELLOW);
        }
        SignActivationBus.fire(player, stack);
        int cooldown = (int) ChargeManager.signCooldownTicks(player, addon.activeCooldownTicks());
        int cooldownBase = (int) ChargeManager.signCooldownTicksBase(player, addon.activeCooldownTicks());
        ModAttachments.setSignActiveCooldownEnd(player, now + cooldown);
        ModAttachments.setSignActiveMaxCooldown(player, cooldown);
        ModAttachments.setSignActiveMaxCooldownBase(player, cooldownBase);
        if (player instanceof net.minecraft.server.level.ServerPlayer server) {
            PackService.emit(Kind.SIGN_ACTIVATED, server, null, addon.itemId(), cooldown);
        }
        com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem.onActiveSkillUsed(player);
        com.merlinkitsune.astral_dice.event.WeirdDiceHandler.onSignActiveEnded(player);
    }

    private static com.merlinkitsune.starengine.api.astral.EntityActions.Target resolveAddonPlayerTarget(
            Player player, com.merlinkitsune.starengine.api.astral.EntityActions.Ability ability) {
        if (ability.aim() == com.merlinkitsune.starengine.api.astral.EntityActions.Aim.BLOCK && ability.range() > 0.0D) {
            var ray = player.pick(ability.range(), 1.0F, false);
            if (ray instanceof net.minecraft.world.phys.BlockHitResult hit
                    && hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                return com.merlinkitsune.starengine.api.astral.EntityActions.Target.at(hit.getBlockPos(), hit.getDirection());
            }
            return com.merlinkitsune.starengine.api.astral.EntityActions.Target.NONE;
        }
        if (ability.aim() == com.merlinkitsune.starengine.api.astral.EntityActions.Aim.ENTITY && ability.allowSelf()) {
            return com.merlinkitsune.starengine.api.astral.EntityActions.Target.at(player);
        }
        return com.merlinkitsune.starengine.api.astral.EntityActions.Target.NONE;
    }

    /** Unequip cleanup hook for addon signs that do not subclass BaseSignItem. */
    public static void handleAddonUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (slotContext == null || slotContext.entity() == null) return;
        LivingEntity holder = slotContext.entity();
        if (holder.level().isClientSide()) return;
        if (!"stand".equals(slotContext.identifier()) || slotContext.cosmetic()) return;
        if (!CurioSlotUtil.isIntentionalUnequip(newStack, stack)) return;
        com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec addon = AddonSignRegistry.find(stack);
        if (addon == null) return;
        SignCounterTransfer.untrack(stack);
        try {
            addon.onUnequip().accept(holder, stack);
        } finally {
            if (holder instanceof Player player
                    && !(newStack.getItem() instanceof BaseSignItem)
                    && !AddonSignRegistry.isAddonSign(newStack)) {
                com.merlinkitsune.astral_dice.event.PlayerEffectProtection.removeNow(player,
                        com.merlinkitsune.astral_dice.effect.ModEffects.SIGN_COOLDOWN.get());
            }
        }
    }

    /**
     * 「目标选择器类」立牌的主动技能 action id(默认 null = 非选择器类立牌,按原流程即时执行)。
     *
     * <p>返回非 null 时 {@link #performSkill} 会把该次主动**门控**在目标选择会话之后:
     * 按下主动键只开启选择会话并立即返回(不发牌、不抛事件、不进冷却、不施效果),
     * 确认合法目标后由 {@link #resumeGatedActiveSkill} 恢复原流程的剩余步骤。
     */
    protected String selectorActionId() {
        return null;
    }

    /** 是否改用「列表目标选择器」（默认 false，保持原有射线/3D 选择器）。 */
    protected boolean usesListTargetSelector() {
        return false;
    }

    /** 构建列表目标选择器的打开请求（仅在 {@link #usesListTargetSelector()} 为 true 时调用）。 */
    protected com.merlinkitsune.astral_dice.target.ListTargetRequest createListTargetRequest(
            net.minecraft.server.level.ServerPlayer player, ItemStack stack) {
        return null;
    }

    /**
     * 「选择器类」立牌开启选择会话前的**前置拒绝**钩子(缺省恒为 {@code true} = 照原流程开会话)。
     *
     * <p>返回 {@code false} 时 {@link #performSkill} 的 2.5 分支只负责提示并立即返回:
     * 不开选择会话、不发牌、不进冷却/锁定、不充能 —— 即该次按键**等同未使用**
     * (适用场景:教主立牌 {@code teru} 的「降神生效中不可重复施放」)。
     *
     * @param player 触发主动技能的玩家(服务端)
     * @return true = 允许开启选择会话(缺省);false = 本次主动被拒绝
     */
    /** 主动技能**生效**时的音效（2026-09-27 用户裁决，源素材 {@code skill_use.wav}）。
     *
     * <p>「生效」两种形态都算：① 选择器类立牌**成功进入目标选择器**（含后续确认）；
     * ② 其余立牌的 {@code handleUse} 返回 SUCCESS。被前置门控拒绝 / 取消 / 未确认的路径不播。
     */
    public static void playSkillUseSound(Player player) {
        if (player == null) return;
        // 机器行：主动技能音效「按下即时播放」的唯一打点。
        // 实机判据：按技能键 ⇒ 本行出现一次；随后在事件选择界面点确认 ⇒ **不再**新增本行。
        LOGGER.info("AP_SIGN_SOUND: skill_use:player={}:pos={},{},{}",
                player.getName().getString(),
                (int) player.getX(), (int) player.getY(), (int) player.getZ());
        com.merlinkitsune.astral_dice.audio.SoundPlayback.playAt(player.level(),
                player.getX(), player.getY(), player.getZ(),
                com.merlinkitsune.astral_dice.audio.ModSounds.SKILL_USE.get());
    }

    protected boolean canBeginSelectorSession(Player player) {
        return true;
    }

    /**
     * 目标选择**确认成功**后的恢复点(由 {@code TargetSelectionManager#confirm} 在 action.apply 之后调用)。
     *
     * <p>只对「由立牌门控登记的会话」生效:非立牌会话没有待执行记录 ⇒ 直接返回,
     * 原有行为不受影响。恢复的是原 performSkill 的第 4/5 步(风扇筹码发牌 + 立牌主动响应事件);
     * **不**重复写玩家级冷却/锁定与电流核心充能 —— 那两件事已由各 TargetSelectionAction#apply 完成。
     *
     * <p>⚠️ 事件本身照旧抛出(订阅方行为不变),但**有意不补发**默认「主动技能已启动」提示(2026-09-17
     * 用户裁决 O1,结论不变):本方法只由门控路径到达,而该 tick 已经发过反馈 —— 通用「已确认」提示由
     * {@code TargetSelectionManager#confirm} 在 {@code action.apply} **之前**发出,各动作的专属提示又在
     * {@code apply} 里发出;客户端 actionbar 是**单槽位**(starengine 的 {@code ActionBarManager#show}
     * 直接覆盖,同 tick 后发者覆盖先发者)⇒ 若在此补发,它反而会成为玩家唯一看到的那条,而这不是期望反馈。
     * 非门控立牌的原流程(performSkill 第 5 步)仍保留默认提示。
     */
    public static void resumeGatedActiveSkill(Player player, String actionId) {
        com.merlinkitsune.starengine.target.SignSelectionGate.Pending pending =
                com.merlinkitsune.starengine.target.SignSelectionGate.take(player, actionId);
        if (pending != null) completeTargetedSkill(player, pending.stack());
    }

    /** Finishes a targeted skill after any required server-side follow-up choice. */
    protected static void completeTargetedSkill(Player player, ItemStack stack) {
        if (!CurioSlotUtil.hasDiceEquipped(player)) return;
        // 4. 手持风扇-大/小筹码:确认释放后才发牌(未确认绝不发牌)
        FanBigChipItem.applyAfterSignSkill(player);
        FanSmallChipItem.applyAfterSignSkill(player);
        // 5. 立牌主动技能响应事件:立牌类订阅本事件注册自身 ActionBar 反馈。
        //    默认「主动技能已启动」提示**有意不补发**(见方法 javadoc:该 tick 已由通用提示与动作专属
        //    提示反馈过,再补发它会成为唯一可见的那条)。
        com.merlinkitsune.starengine.event.SignActiveTriggeredEvent triggered =
                new com.merlinkitsune.starengine.event.SignActiveTriggeredEvent(player, stack);
        net.minecraftforge.common.MinecraftForge.EVENT_BUS.post(triggered);
        SignActivationBus.fire(player, stack);
        // 诡异骰子:目标选择器类立牌的主动在 apply 执行完毕后即「结束」⇒ 结算 5 点治愈。
        // 若该次施放同时进入了锁定(生效中)态,则改由 SignActiveLockMachine 在锁定寿终时结算,此处跳过。
        if (stack.getItem() instanceof BaseSignItem sign && sign.endsAtTargetSelection()
                && getSignActiveLockSignId(player).isEmpty()) {
            com.merlinkitsune.astral_dice.event.WeirdDiceHandler.onSignActiveEnded(player);
        }
    }

    /** 调酒师在选择目标后还要确认材料牌。 */
    protected boolean endsAtTargetSelection() {
        return true;
    }

    // 立牌主动技能反馈统一发送入口(黄色;供立牌类注册的 SignActiveTriggeredEvent 处理器与 handleUse 调用)
    protected static void sendSignActionBar(Player player, String langKey, Object... args) {
        SignActionBar.sendSignActionBar(player, langKey, args);
    }

    /** 发一条 actionbar 提示（**显式颜色**）。拒绝 / 阻止类提示必须为**红色**。 */
    protected static void sendSignActionBarColored(Player player, net.minecraft.ChatFormatting color, String langKey, Object... args) {
        SignActionBar.sendSignActionBarColored(player, color, langKey, args);
    }

    // 服务端发送立牌技能反馈(actionbar 提示,带立牌名称前缀;统一由服务端判定成功/拒绝,避免客户端推测混淆)
    private static void notifyActionBar(Player player, String langKey, net.minecraft.network.chat.Component signName, ChatFormatting color) {
        SignActionBar.notifyActionBar(player, langKey, signName, color);
    }

    // ===== 立牌主动技能"三态化"(可用 / 锁定-生效中 / 冷却)=====
    // 第二批改动(见 docs/batch2/PLAN.md §3):主动技能施加的"带时长效果 / 自身计时器"跑完之前处于
    // **锁定(生效中)**态,期间按键无效(提示 msg.astral_dice.sign_active_in_effect);
    // 锁定结束**必起冷却**(无空档),并一次性抵扣锁定期间累计的冷却减免池。
    // 状态机实现已整体抽到 {@link SignActiveLockMachine}(判定顺序/阈值/附件键不变,此处只做薄委托)。

    /** 忍者立牌的锁定标记(其主动无任何自身计时器,锁定跟随出牌周期,由周期完全重置结束) */
    public static final String KOMACHI_LOCK_ID = SignActiveLockMachine.KOMACHI_LOCK_ID;

    /** 正在生效中的主动所属立牌注册 id("" = 未锁定) */
    public static String getSignActiveLockSignId(Player player) {
        return SignActiveLockMachine.getSignActiveLockSignId(player);
    }

    /**
     * 锁定(生效中)态判定(第 1/4 条):"本技能施加的计时器"是否仍在跑。
     * 实现见 {@link SignActiveLockMachine#isSignActiveLocked},判据/口径逐字不变。
     */
    public static boolean isSignActiveLocked(Player player) {
        return SignActiveLockMachine.isSignActiveLocked(player);
    }

    /**
     * 本主动施加的"门控效果"实例是否仍在生效中(默认 true ⇒ 只按 {@code sign_active_lock_end} 硬上界判定)。
     * 效果可被其它路径提前移除的立牌覆写本方法(如骇客的隐身被攻击解除),使锁定随之提前结束。
     */
    protected boolean isGateEffectActive(Player player) {
        return true;
    }

    /**
     * 各立牌覆写:本次主动触发成功时登记"本技能施加的计时器"(写 {@code sign_active_lock_end}),
     * 返回 true = 需要进入锁定(生效中)态(而非立即起冷却)。默认 false(无计时器 ⇒ 与改动前逐字一致)。
     *
     * <p>无法用固定效果常量覆盖的立牌(随机效果)在本方法内读回**刚施加的效果实例**剩余时长,
     * 不新增全局注册表、不硬编码时长表。
     */
    protected boolean startActiveLockOnUse(Player player, long now) {
        return false;
    }

    protected int actorLockTicks(net.minecraft.world.entity.LivingEntity actor) {
        return 0;
    }

    /** 立牌注册的原始冷却，未计入额外电池。 */
    final int registeredActiveCooldownTicks() {
        var id = BuiltInRegistries.ITEM.getKey(this);
        var entry = AstralDiceApi.sign(id.toString());
        if (entry == null) {
            entry = AstralDiceApi.sign(id.getPath());
        }
        // 未登记描述符的旧附属立牌沿用历史时长。
        return entry == null ? 180 * 20 : entry.activeCooldownTicks();
    }

    protected int activeCooldownBaseTicks(Player player) {
        return (int) ChargeManager.signCooldownTicks(player, registeredActiveCooldownTicks());
    }

    protected int activeCooldownBaseTicksNoBattery(Player player) {
        return (int) ChargeManager.signCooldownTicksBase(player, registeredActiveCooldownTicks());
    }

    /** 旧存档没有冷却基准时，使用锁定中的立牌或当前装备的立牌。 */
    public static int resolveActiveCooldownBase(Player player) {
        BaseSignItem locked = SignActiveLockMachine.lockSignItem(getSignActiveLockSignId(player));
        if (locked != null) return locked.activeCooldownBaseTicksNoBattery(player);
        ItemStack equipped = equippedSignStack(player);
        if (equipped.getItem() instanceof BaseSignItem sign) {
            return sign.activeCooldownBaseTicksNoBattery(player);
        }
        com.merlinkitsune.starengine.api.astral.sign.AddonSignSpec addon = AddonSignRegistry.find(equipped);
        return addon == null ? 0 : (int) ChargeManager.signCooldownTicksBase(player, addon.activeCooldownTicks());
    }

    /** 选目标或选牌确认后，由触发的立牌记录冷却和两个减免基准。 */
    protected static void recordActiveCooldown(Player player, String signId) {
        recordActiveCooldown(player, signId, false);
    }

    protected static void recordActiveCooldown(Player player, String signId, boolean locked) {
        BaseSignItem sign = SignActiveLockMachine.lockSignItem(signId);
        if (sign != null) sign.recordActiveCooldown(player, player.level().getGameTime(), locked);
    }

    protected static void startTargetActiveCooldown(Player caster, LivingEntity target, String signId, boolean applied) {
        SignDiceState.reconcile(caster, true);
        if (applied) {
            SignActiveTargetLocks.begin(caster, target, signId);
            beginActiveLock(caster, signId, 0L);
        }
        recordActiveCooldown(caster, signId, applied);
    }

    private void recordActiveCooldown(Player player, long now, boolean locked) {
        int cooldown = activeCooldownBaseTicks(player);
        ModAttachments.setSignActiveCooldownEnd(player, locked ? 0L : now + cooldown);
        ModAttachments.setSignActiveMaxCooldown(player, cooldown);
        ModAttachments.setSignActiveMaxCooldownBase(player, activeCooldownBaseTicksNoBattery(player));
        if (player instanceof net.minecraft.server.level.ServerPlayer server) {
            PackService.emit(Kind.SIGN_ACTIVATED, server, null, BuiltInRegistries.ITEM.getKey(this).getPath(), cooldown);
        }
    }

    /** 使用刚施加的效果实例确定自用技能的生效时长。 */
    protected final boolean lockForEffect(Player player, long now, MobEffectInstance effect) {
        if (effect == null || effect.getDuration() <= 0) return false;
        beginActiveLock(player, BuiltInRegistries.ITEM.getKey(this).toString(), now + effect.getDuration());
        return true;
    }

    /** 进入锁定态:写锁定标记与硬上界(宽限/减免池归零,避免跨技能残留) */
    protected static void beginActiveLock(Player player, String signId, long lockEndTick) {
        SignActiveLockMachine.beginActiveLock(player, signId, lockEndTick);
    }

    /**
     * 玩家级 tick(幂等):0. 离线补偿;1. 忍者宽限保险;2. 其余立牌锁定结束时必起冷却。
     *
     * <p>为什么挂在**玩家级 tick**(见 {@code event/PlayerTickEvents}):
     * 判定必须与立牌是否仍在饰品槽无关;并且玩家离线时不 tick ⇒ 锁定结束那一刻离线的话,
     * 由上线后的第一次判定迁移到冷却(等效"离线期间冷却不走")。
     *
     * <p><b>步骤 0 = 让上面这条本意对"硬上界"也成立</b>:门控效果的剩余时长只在
     * {@code LivingEntity#tickEffects} 里递减(玩家离线期间冻结),而 {@code sign_active_lock_end} /
     * {@code sign_active_lock_grace_end} 是**绝对 gameTime**(服务器在跑就照常推进)⇒ 多人服务器上
     * 「离线时长 &gt; 上界剩余」后重登会看到"上界已过、效果却还在",{@link #isSignActiveLocked} 一过界即判
     * 未锁定 ⇒ 锁定被墙钟单方面提前结束。补偿**不读任何效果实例**,只把玩家错过的 gameTime 间隔 gap
     * 整体后移锁定自己的两个截止刻,使两个时钟对称。冷却({@code sign_active_cooldown_end})**刻意不补偿**:
     * 冷却照旧离线也流逝(既有预期)。
     *
     * <p>实现已抽到 {@link SignActiveLockMachine#tickSignActiveLock}:判定顺序、阈值、离线补偿与
     * 幂等性口径逐字不变(该方法随 {@code TickEvent.PlayerTickEvent} 的 START/END 每 tick 被调用两次)。
     */
    public static void tickSignActiveLock(Player player) {
        SignActiveLockMachine.tickSignActiveLock(player);
    }

    /**
     * 出牌轮"完全重置"回调(忍者专用,第 4 条):由 {@link com.merlinkitsune.astral_dice.item.card.EffectCardPeriod}
     * 的**两处**周期边界调用,使忍者的主动冷却从"该轮出牌状态完全重置那一刻"开始。
     * 实现见 {@link SignActiveLockMachine#onEffectCardRoundReset}。
     */
    public static void onEffectCardRoundReset(Player player) {
        SignActiveLockMachine.onEffectCardRoundReset(player);
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 下蹲右键:自动装备到"stand"饰品栏
        if (player.isShiftKeyDown()) {
            return CurioSlotUtil.tryAutoEquip(player, stack, "stand");
        }
        // 右键行为仅为装备:主动技能统一由快捷键(立牌栏)触发,手持右键不触发任何技能
        return InteractionResultHolder.fail(stack);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        if (slotContext.entity() != null && !slotContext.entity().level().isClientSide()
                && "stand".equals(slotContext.identifier()) && !slotContext.cosmetic()) {
            SignCounterTransfer.trackEquipped(slotContext.entity(), stack);
        }
        if (slotContext.entity() instanceof Player player && "stand".equals(slotContext.identifier())
                && !slotContext.cosmetic()) SignReequipCooldown.equipped(player, this);
    }

    // 立牌被移除时:清除该立牌获得的增益/计数器/累计值,防止反复更换立牌实现效果叠加。
    // 主动技能冷却随玩家保存，重装冷却由装备逻辑单独处理。
    // 语义(2026-09-15 用户裁决,S6-C1):只有"玩家有意卸除"才清理;Curios 自身原因导致的重载
    // (from=to 同一物品、物品仍留在槽位)不清理,否则治愈点数等累计值会被反复清零。
    // Curios 官方签名为 onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack):
    //   第 2 参 newStack 是"将要占用槽位的栈"(玩家真正卸下时为 EMPTY,换装时为新放入的那件),
    //   第 3 参 stack 才是**被卸下的那件饰品**。旧实现把第 2 参当成被卸下的物品,后果是:
    //   clearSignData 的组件归零写到了 newStack(常为 EMPTY,会污染 ItemStack.EMPTY 这个全局单例)上,
    //   被卸下的立牌自身反而没被清零;旧 stillInSlot 判据又用第 2 参比对槽位内容,换装时误判"仍在槽位"而跳过整段清理。
    // 现在:判据走 CurioSlotUtil.isIntentionalUnequip(只依赖 Curios 的两个参数,不再查槽位内容),
    //       清理对象固定为"被卸下的那个栈"(第 3 参),各立牌 clearSignData 的组件归零才会落在正确的物品上。
    // GUI 移出的真实栈由容器转移路径处理，onUnequip 仍负责饰品后端的卸下清理。
    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) {
            if (!slotContext.entity().level().isClientSide() && "stand".equals(slotContext.identifier())
                    && !slotContext.cosmetic()) {
                if (CurioSlotUtil.isIntentionalUnequip(newStack, stack)) {
                    SignCounterTransfer.untrack(stack);
                    clearEntitySignData(slotContext.entity(), stack);
                    ActorSigns.removed(slotContext.entity(), this);
                } else if (Tier1SignLogic.reconcileSignAbsence(
                        SignEquipCheck.isEquipped(slotContext.entity(), this),
                        SignEquipCheck.hasSign(slotContext.entity(), this))
                        == Tier1SignLogic.UnequipAction.SUSPEND_ONLY) {
                    SignDiceState.suspendEntitySkills(slotContext.entity());
                }
            }
            return;
        }
        if (player.level().isClientSide()) return;
        if (!"stand".equals(slotContext.identifier()) || slotContext.cosmetic()) return;
        if (!CurioSlotUtil.isIntentionalUnequip(newStack, stack)) {
            if (Tier1SignLogic.reconcileSignAbsence(
                            SignEquipCheck.isEquipped(player, this),
                            SignEquipCheck.hasSign(player, this))
                    == Tier1SignLogic.UnequipAction.SUSPEND_ONLY) {
                SignDiceState.suspendStandSlot(player);
            }
            return;
        }
        SignCounterTransfer.untrack(stack);
        SignReequipCooldown.removed(player, this);
        if (!(newStack.getItem() instanceof BaseSignItem) && !AddonSignRegistry.isAddonSign(newStack)) {
            com.merlinkitsune.astral_dice.event.PlayerEffectProtection.removeNow(player,
                    com.merlinkitsune.astral_dice.effect.ModEffects.SIGN_COOLDOWN.get());
        }
        clearSignData(player, stack);
    }

    // 各立牌覆写以清除自身累计数据
    protected void clearSignData(Player player, ItemStack stack) {
    }

    // 非玩家宿主卸下立牌时的清理点（在 ActorSigns.removed 之前调用）
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
    }

    // === 战斗钩子(供事件系统统一分发;子类覆写以响应玩家级事件) ===

    /**
     * 佩戴本立牌的玩家造成击杀时触发(由 {@link SignHookDispatcher#fireKillHooks} 分发)。
     * 子类覆写以实现击杀类被动(如秘密侦探/占星师的击杀奖励)。
     */
    protected void onKill(Player killer, net.minecraft.world.entity.LivingEntity killed) {
    }

    /**
     * 佩戴本立牌的玩家被**敌对目标攻击**时触发(由 {@link SignHookDispatcher#fireHurtHooks} 分发,并在此统一过闸门)。
     * 环境伤害(摔落 / 仙人掌 / 着火 / 饥饿…)与自伤**不算**。
     * 子类覆写以实现受击类被动(如史莱姆立牌的受击 +1 治愈)。
     *
     * <p><b>{@code amount} 口径(2026-10-27 近战审计 D3;2026-10-27 复核订正)</b>:两条线**不同** ——
     * 本线(forge)传的是 {@code LivingDamageEvent#getAmount()}(护甲 / 药水 / 吸收已结算、骰战覆盖之前的平台值);
     * neo 线传的是 {@code LivingDamageEvent.Pre#getNewDamage()}(护甲 / 药水之后、**吸收之前**)。
     * 另有闪避取消路径传入的是 {@code LivingAttackEvent} 的**未减免原始值**。
     * 该数值只用于「是否受击」这类开关判定,<b>禁止</b>拿它做数值计算 —— 落地终值以骰战自算值为准
     * (本线是 {@code DiceCombatEvents#settleDiceDamage} 的返回值,已扣过吸收)。
     */
    protected void onHurt(Player player, DamageSource source, float amount) {
    }

    /**
     * 实体级击杀钩子（2026-11-08 类玩家能力面）：玩家以外的宿主（例：经
     * {@code target/PlayerLikeTargets} 注册的女仆）走这里。
     *
     * <p>默认实现把 {@link Player} 宿主委派回 {@link #onKill}，因此既有子类**零改动**；
     * 非玩家宿主默认无动作，需要支持的立牌覆写本方法。
     */
    protected void onKillEntity(net.minecraft.world.entity.LivingEntity killer, net.minecraft.world.entity.LivingEntity killed) {
        if (killer instanceof Player player) {
            onKill(player, killed);
        }
    }

    /**
     * 实体级受击钩子（2026-11-08 类玩家能力面）。默认把 {@link Player} 宿主委派回 {@link #onHurt}；
     * 非玩家宿主默认无动作。
     */
    protected void onHurtEntity(net.minecraft.world.entity.LivingEntity holder, DamageSource source, float amount) {
        if (holder instanceof Player player) {
            onHurt(player, source, amount);
        }
    }

    /** 玩家沿用原技能流程。非玩家无目标入口复用公开动作的装备、目标与冷却校验。 */
    public static boolean activateFor(net.minecraft.world.entity.LivingEntity holder) {
        if (holder == null || holder.level().isClientSide() || !CurioSlotUtil.hasDiceEquipped(holder)) return false;
        if (holder instanceof Player player) {
            performSkillForCurio(player);
            return true;
        }
        return com.merlinkitsune.astral_dice.apiimpl.EntityActionService.INSTANCE
                .legacySign(holder, equippedSignStack(holder));
    }

    /**
     * 非玩家宿主的主动技能实现点（默认无动作）。
     *
     * <p>选择器型立牌在玩家侧依赖 {@code ServerPlayer} 会话，非玩家宿主需要各自的会话形态；
     * 因此默认返回 {@code false}，由具体立牌按能力位实现。
     */
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity holder) {
        LOGGER.warn("[Astral Dice][SignSkill] activateForEntity 未被覆写: item={} —— 非玩家宿主的主动无效果",
                this);
        return false;
    }

    /**
     * 非门控立牌主动技能的实际效果(子类覆写;返回 {@code SUCCESS} 才算触发成功)。
     *
     * <p>默认实现 = {@code fail}:「目标选择器类」立牌的主动已被 {@link #performSkill} 第 2.5 步的前置门控
     * 接管 —— 门控分支末尾直接 {@code return},**永远走不到本方法** ⇒ 覆写 {@link #selectorActionId()}
     * 的立牌(占星师 / 秘密侦探 / 枪匠)不再需要、也不再保留一份"进入目标选择模式"的重复实现
     * (那等于第二处 {@code TargetSelectionManager.start} 入口;2026-09-17 用户裁决 O2 已删除)。
     * 其余立牌**必须**覆写本方法,否则其主动无任何效果(返回 fail ⇒ 不发牌、不进冷却);
     * 为弥补由 {@code abstract} 改为默认实现后失去的编译期约束,未覆写时会打一条 WARN。
     */
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        LOGGER.warn("[Astral Dice][SignSkill] handleUse 未被覆写: item={} —— 该立牌主动无效果"
                + "(目标选择器类立牌走 performSkill 第 2.5 步门控,不会到达这里)", stack);
        return InteractionResultHolder.fail(stack);
    }
}
