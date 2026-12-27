package com.merlinkitsune.astral_dice.item.dice;

import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import com.merlinkitsune.astral_dice.item.chip.CompanionChips;
import com.merlinkitsune.astral_dice.item.sign.SignDiceState;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.item.AstralCurioItem;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.chip.BaseChipItem;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.item.sign.MimiSignItem;

import java.util.ArrayList;
import java.util.List;

public class DiceCurioItem extends Item implements AstralCurioItem {
    private static final Logger LOGGER = LoggerFactory.getLogger(DiceCurioItem.class);
    // 未佩戴骰子时的筹码栏位数量(对应 curios/slots/chip.json 的 size:0,需求:必须佩戴骰子才有筹码栏)
    private static final int CHIP_NO_DICE_SLOTS = 0;
    // 筹码栏绝对尺寸的修饰符 id:自有命名,与 Curios 私有的 curios:legacy 区分开
    private static final ResourceLocation CHIP_SLOT_MODIFIER =
            ResourceLocation.fromNamespaceAndPath(AstralDiceMod.MODID, "chip_slots");
    // Curios 的 grow/shrink 累加器使用的私有修饰符 id(CurioStacksHandler.LEGACY_ID),
    // 1.2.x 的本模组实现曾依赖它;迁移时必须清掉,否则会与上面的绝对修饰符叠加(筹码栏翻倍)
    private static final ResourceLocation CURIO_LEGACY_MODIFIER =
            ResourceLocation.fromNamespaceAndPath("curios", "legacy");

    public DiceCurioItem(Properties properties) {
        super(properties);
    }

    // 判断物品栈是否是任意一种骰子,供其它逻辑统一识别
    public static boolean isDiceItem(ItemStack stack) {
        return DiceTierRegistry.isDice(stack);
    }

    // 卡牌放置栏总槽位数**由骰子品质(品阶)决定,与星级无关**:
    // 基础 4(各 2) / T1 8(各 4) / T2 10(各 5) / T3 12(各 6) / T4 12(各 6),
    // 由 {@link DiceTier#cardSlots()} 逐骰子登记;星级影响筹码栏位、费用上限与赐福强度。
    // 未登记的骰子(理论上不存在)回退 AstralGameplayConstants.CARD_SLOTS_TOTAL。

    /** 卡牌配置星级:下界之星骰子恒为 3★(最高档),其余骰子取实际星级 */
    public static int configStarLevel(ItemStack stack) {
        if (!stack.isEmpty() && stack.is(ModItems.NETHER_STAR_DICE.get())) {
            return 3;
        }
        return Math.max(0, Math.min(3, starLevel(stack)));
    }

    public static int getCardSlots(ItemStack stack) {
        DiceTier tier = DiceTierRegistry.get(stack);
        return tier != null ? tier.cardSlots() : AstralGameplayConstants.CARD_SLOTS_TOTAL;
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        if (!CompanionEquipment.acceptsCurio(slotContext, stack)) return false;
        // 骰子只能放入"dice"饰品栏
        return "dice".equals(slotContext.identifier());
    }

    @Override
    public net.minecraft.world.InteractionResultHolder<ItemStack> use(net.minecraft.world.level.Level level,
                                                                      Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 下蹲右键:自动装备到"dice"饰品栏
        if (player.isShiftKeyDown()) {
            return CurioSlotUtil.tryAutoEquip(player, stack, "dice");
        }
        return net.minecraft.world.InteractionResultHolder.pass(stack);
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        // Curios 官方签名:第 2 参 prevStack = **槽位原内容**(普通装备时是空栈),第 3 参 stack = 刚装上的骰子。
        // 旧实现把第 2 参当骰子用 ⇒ targetChipSlots(EMPTY) 恒为 0、「装备即加筹码栏」整条路径是空操作,
        // 只能等 curioTick 每 20 tick(≈1 秒)补上 —— 玩家反馈的「装备骰子时偶发不增加筹码栏位」即此。
        if (!stack.isEmpty() && !stack.has(ModDataComponents.WEAPON_ENHANCEMENT.get())) {
            stack.set(ModDataComponents.WEAPON_ENHANCEMENT.get(), WeaponEnhancement.EMPTY);
        }
        LivingEntity holder = slotContext.entity();
        if (holder.level().isClientSide()) return;
        if (holder instanceof Player player) {
            // 装备/换装骰子：此刻 dice 槽里就是**刚装上的**那件（第 3 参 stack），目标尺寸可确定，
            // 故走**强制收缩**（forceRemove=true）—— 佩戴可用筹码栏更少的骰子时，超出新上限的筹码
            // 会被取出并退回物品栏（需求）。注意与登录/数据包同步/tick 那条 forceRemove=false 的
            // 防御式路径区分开：那条路径下 dice 槽可能瞬时为空、目标被算成 0，强制收缩会误伤在用槽位。
            refreshChipSlotCount(player, chipSlotsFor(player, stack), true, false);
        } else {
            reconcileEquippedDice(slotContext, stack);
            com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.onEntityDiceEquipped(holder);
        }
        if (!isDiceItem(prevStack)) setRetainedChipAttributes(holder, true);
        if (holder instanceof Player player) SignDiceState.reconcile(player, true);
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (!slotContext.entity().level().isClientSide()) {
            // Curios 官方签名:第 2 参 newStack = 将要占用槽位的栈,第 3 参 stack = **被卸下的那件骰子**。
            // 旧实现误把第 2 参(newStack)传给了 tryRemoveChipBonus——那不是被卸下的骰子。
            tryRemoveChipBonus(slotContext, stack);
            if (!isDiceItem(newStack) && !CurioSlotUtil.hasDiceEquipped(slotContext.entity())) {
                setRetainedChipAttributes(slotContext.entity(), false);
                if (slotContext.entity() instanceof Player player) {
                    SignDiceState.reconcile(player, false);
                } else {
                    SignDiceState.suspendEntitySkills(slotContext.entity());
                }
            }
        }
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        if (slotContext.entity().level().isClientSide()) return;
        // 每 20 tick 对账一次(兜底:/curios reset、同步包丢失、旧存档漂移);
        // 正常路径(装备/卸下/登录/数据包同步)已即时生效,不再依赖这条 20 tick 轮询。
        var actor = slotContext.entity();
        if (CompanionChips.changed(actor)) setRetainedChipAttributes(actor, true);
        if (actor.tickCount % 20 != 0) return;
        if (slotContext.entity() instanceof Player player) {
            refreshChipSlotCount(player, null, false, true);
        } else if (com.merlinkitsune.astral_dice.target.PlayerLikeTargets
                .isPlayerLike(slotContext.entity())
                || com.merlinkitsune.astral_dice.combat.DiceCombatParticipants
                .isParticipant(slotContext.entity())) {
            // G6:注册的类玩家生物与玩家同口径 —— 佩戴骰子即获得筹码栏。
            // 玩家侧的「装备即生效」走 onEquip/登录/同步包三条路径;生物的 Curios 装备不触发那些钩子,
            // 故统一由这条 20 tick 对账兜底(尺寸按骰子档位,不叠加 Mimi 立牌的 +1 —— 那是玩家装备检查)。
            refreshChipSlotCountForEntity(slotContext.entity());
            com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.tickEntity(actor);
            // 2026-11-09（D）：类玩家首次拿到商店状态时幂等播种一次候选，下游不必自己 prepareOffers。
            if (com.merlinkitsune.astral_dice.shop.ChipShopState.get(slotContext.entity()).offers().isEmpty()) {
                com.merlinkitsune.astral_dice.shop.ChipShopService.prepareOffers(slotContext.entity());
                LOGGER.info("AP_CHIP_SHOP_AUTOSEED: holder={}:offers={}",
                        slotContext.entity().getName().getString(),
                        com.merlinkitsune.astral_dice.shop.ChipShopState.get(slotContext.entity()).offers().size());
            }
        }
    }

    private static void reconcileEquippedDice(SlotContext context, ItemStack stack) {
        if (CompanionEquipment.merged(context.entity())) { refreshChipSlotCountForEntity(context.entity()); return; }
        LivingEntity holder = context.entity();
        if (context.cosmetic() || !"dice".equals(context.identifier()) || context.index() != 0 || !isDiceItem(stack)) return;
        if (!com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(holder)
                && !com.merlinkitsune.astral_dice.combat.DiceCombatParticipants.isParticipant(holder)) return;
        // Only a confirmed live replacement may return excess chips. Periodic reconciliation remains conservative.
        CuriosApi.getCuriosInventory(holder).ifPresent(inventory -> {
            var dice = inventory.getStacksHandler("dice").orElse(null);
            if (dice == null || dice.getStacks().getSlots() == 0 || dice.getStacks().getStackInSlot(0) != stack) return;
            inventory.getStacksHandler("chip").ifPresent(chip ->
                    setSlotCount(holder, chip, chipSlotsFor(holder, stack), true));
        });
    }

    /** 类玩家生物(经 {@code PlayerLikeTargets} 注册)的筹码栏对账;未注册生物整段跳过。 */
    public static void refreshChipSlotCountForEntity(net.minecraft.world.entity.LivingEntity holder) {
        if (CompanionEquipment.merged(holder)) {
            if (holder.level().isClientSide()) return;
            var view = CompanionEquipment.INSTANCE.loadout(holder);
            int occupied = (int) view.entries().stream().filter(e -> e.slot().external()
                    && e.kind() == com.merlinkitsune.starengine.api.astral.EquipmentAccess.Kind.CHIP
                    && e.reason() != com.merlinkitsune.starengine.api.astral.EquipmentAccess.Reason.INACTIVE).count();
            CurioSlotUtil.equipmentHandler(holder, "chip").ifPresent(handler ->
                    setSlotCount(holder, handler, Math.max(0, view.chipCapacity() - occupied), false));
            return;
        }
        if (holder == null || holder.level().isClientSide()) return;
        if (holder instanceof Player player) {
            refreshChipSlotCount(player);
            return;
        }
        // 两条注册面都认：类玩家能力面(PlayerLikeTargets) 与 骰战参与者(DiceCombatParticipants)。
        // TLMDice 目前只注册后者，若只认前者则真实女仆永远拿不到筹码栏。
        if (!com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(holder)
                && !com.merlinkitsune.astral_dice.combat.DiceCombatParticipants.isParticipant(holder)) return;
        CuriosApi.getCuriosInventory(holder).ifPresent(inventory -> {
            ItemStack dice = inventory.getStacksHandler("dice")
                    .map(handler -> handler.getStacks().getStackInSlot(0))
                    .orElse(ItemStack.EMPTY);
            inventory.getStacksHandler("chip").ifPresent(chip ->
                    setSlotCount(holder, chip, chipSlotsFor(holder, dice), false));
        });
    }

    // === 筹码栏位 ===

    /**
     * 按**当前真正佩戴在 dice 栏里的骰子**重算筹码栏尺寸。
     *
     * <p>不依赖任何事件入参 —— Curios 的 {@code onEquip(SlotContext, ItemStack prevStack, ItemStack stack)}
     * 第 2 参是槽位原内容(普通装备时为空栈),旧实现把它当骰子用,导致目标恒为 0、
     * 「装备即加筹码栏」整条路径是空操作,只能等 {@link #curioTick} 每 20 tick(≈1 秒)补上。
     * 入口同时供登录 / 数据包同步 / 复活克隆后的对账使用。
     */
    public static void refreshChipSlotCount(Player player) {
        refreshChipSlotCount(player, null, false, false);
    }

    /** 真正卸下看板娘时收回额外槽。摘骰期间保留的物品等下一次装骰时再核对。 */
    public static void onMimiUnequipped(Player player) {
        onMimiUnequipped((LivingEntity) player, ItemStack.EMPTY);
    }

    public static void onMimiUnequipped(LivingEntity holder) {
        onMimiUnequipped(holder, ItemStack.EMPTY);
    }

    public static void onMimiUnequipped(LivingEntity holder, ItemStack removedStack) {
        if (CompanionEquipment.merged(holder)) { refreshChipSlotCountForEntity(holder); return; }
        if (holder == null || holder.level().isClientSide()) return;
        if (!CurioSlotUtil.hasDiceEquipped(holder)) return;
        if (hasOtherActiveMimi(holder, removedStack)) return;
        CuriosApi.getCuriosInventory(holder).ifPresent(inventory -> {
            ItemStack dice = inventory.getStacksHandler("dice")
                    .map(handler -> handler.getStacks().getStackInSlot(0))
                    .orElse(ItemStack.EMPTY);
            inventory.getStacksHandler("chip").ifPresent(chip ->
                    setSlotCount(holder, chip, targetChipSlots(dice), true));
        });
    }

    private static boolean hasOtherActiveMimi(LivingEntity holder, ItemStack excluded) {
        if (excluded == null || excluded.isEmpty()) return MimiSignItem.isEquipped(holder);
        if (!CurioSlotUtil.hasDiceEquipped(holder)) return false;
        return CuriosApi.getCuriosInventory(holder).map(inventory -> {
            var stand = inventory.getStacksHandler("stand").orElse(null);
            if (stand == null) return false;
            var stacks = stand.getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack s = stacks.getStackInSlot(i);
                if (s != excluded && !s.isEmpty() && s.is(ModItems.MIMI_SIGN.get())) return true;
            }
            return false;
        }).orElse(false);
    }

    /**
     * 骰子已离开槽位:目标固定为 0。
     *
     * <p>不在 {@code onUnequip} 里回读 dice 栏 —— 该回调发生时那件骰子可能还没从栏位里摘掉,
     * 读数会把它算进去,导致筹码栏不归零。
     */
    private static void clearChipSlotCount(Player player, boolean forceRemove) {
        refreshChipSlotCount(player, CHIP_NO_DICE_SLOTS, forceRemove, false);
    }

    /**
     * @param forcedTarget  非 null 时直接使用该目标值;null 表示按当前 dice 栏内容推算
     * @param throttledWarn true 时节流「chip 处理器缺失」的告警(供每 20 tick 的 tick 路径使用)
     */
    private static void refreshChipSlotCount(Player player, Integer forcedTarget, boolean forceRemove, boolean throttledWarn) {
        if (player == null || player.level().isClientSide()) return;
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            ICurioStacksHandler chip = inventory.getStacksHandler("chip").orElse(null);
            if (chip == null) {
                warnMissingChipHandler(player, inventory, throttledWarn);
                return;
            }
            int target;
            if (forcedTarget != null) {
                target = forcedTarget;
            } else {
                ItemStack dice = inventory.getStacksHandler("dice")
                        .map(handler -> handler.getStacks().getStackInSlot(0))
                        .orElse(ItemStack.EMPTY);
                target = chipSlotsFor(player, dice);
            }
            setSlotCount(player, chip, target, forceRemove);
        });
    }

    // 找不到 chip 栏位处理器时不能静默:旧实现是 flatMap(...).ifPresent(...),这种情况什么都不做,
    // 日志里也没有任何痕迹。该支(Curios 时序 / 槽位表问题)与「有 chip 但尺寸没长」(本模组逻辑问题)
    // 的修复方向完全不同,必须能一眼区分,故带上当前 curiosKeys。
    private static void warnMissingChipHandler(Player player, ICuriosItemHandler inventory, boolean throttled) {
        if (throttled && player.tickCount % 200 != 0) return;
        LOGGER.warn("[Astral Dice][chip] 未找到 chip 槽位处理器,筹码栏位未调整:player={}, curiosKeys={}",
                player.getGameProfile().getName(), inventory.getCurios().keySet());
    }

    /**
     * 由**某件骰子**推算筹码栏目标尺寸；骰子为空时为 0（未佩戴骰子就没有筹码栏）。
     *
     * <p>看板娘立牌被动的 +1 只在其「已佩戴骰子」的前提下生效，故放在骰子非空分支内。
     */
    private static int chipSlotsFor(LivingEntity holder, ItemStack dice) {
        return equipmentCapacity(dice, dice != null && !dice.isEmpty() && MimiSignItem.isEquipped(holder));
    }

    public static int equipmentCapacity(ItemStack dice, boolean mimi) {
        if (dice == null || dice.isEmpty()) return CHIP_NO_DICE_SLOTS;
        int target = targetChipSlots(dice);
        if (mimi) {
            target += 1;
        }
        return target;
    }

    private static int targetChipSlots(ItemStack stack) {
        // 筹码栏规则统一由 DiceTierRegistry 提供(必须佩戴骰子才有筹码栏)
        DiceTier tier = DiceTierRegistry.get(stack);
        if (tier == null) return CHIP_NO_DICE_SLOTS;
        return tier.targetChipSlots(starLevel(stack));
    }

    /**
     * 由骰子推算筹码栏格数（不含立牌加成；非骰子 / 未登记骰子返回 0）。
     *
     * <p>对外只读入口：门面 {@code AstralDiceApi.diceChipSlots} 与附属的换装刷新共用同一口径。
     */
    public static int chipSlots(ItemStack stack) {
        return targetChipSlots(stack);
    }

    private static int starLevel(ItemStack stack) {
        return stack.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(), WeaponEnhancement.EMPTY).starLevel();
    }

    // 摘骰时保留槽位和累计值。只恢复 Curios 已经处理过的物品，待装备的由正常回调处理。
    private static void setRetainedChipAttributes(LivingEntity holder, boolean enabled) {
        CuriosApi.getCuriosInventory(holder).flatMap(inventory -> inventory.getStacksHandler("chip")).ifPresent(handler -> {
            var stacks = handler.getStacks();
            var active = handler.getActiveStates();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack stack = appliedChip(handler, i);
                if (stack.isEmpty()) continue;
                if (enabled && (!ItemStack.matches(stack, stacks.getStackInSlot(i))
                        || i < active.size() && !active.get(i))) continue;
                BaseChipItem.setChipAttributes(new SlotContext("chip", holder, i, false, handler.isVisible()), stack,
                        enabled && CompanionChips.usable(holder, stacks.getStackInSlot(i)));
            }
        });
    }

    private static ItemStack appliedChip(ICurioStacksHandler handler, int index) {
        try {
            return handler.getStacks().getPreviousStackInSlot(index);
        } catch (IndexOutOfBoundsException ignored) {
            // 登录迁移时，槽位可能比 Curios 的上一刻快照先恢复。
            return ItemStack.EMPTY;
        }
    }

    private void tryRemoveChipBonus(SlotContext slotContext, ItemStack stack) {
        if (CompanionEquipment.merged(slotContext.entity())) { refreshChipSlotCountForEntity(slotContext.entity()); return; }
        net.minecraft.world.entity.LivingEntity holder = slotContext.entity();
        if (holder instanceof Player player) {
            // 骰子已卸下(或即将离开槽位):目标 0。仍走防御式收缩 —— 栏内还有筹码时保持占用它的那些槽位,
            // 不会像强制收缩那样把合法筹码交给背包。
            clearChipSlotCount(player, false);
            return;
        }
        // G6 后续(2026-11-09, TLMDice 汇报):类玩家生物卸骰也要缩回筹码栏。
        // 判定不能依赖「类玩家 / 参与者」注册谓词 —— 卸骰当拍骰子已离位，参与者谓词可能已为 false。
        // 本模组只会给自己曾经发放过修饰符的宿主调用到这里；forceRemove=false 的防御式收缩
        // 在栏内仍有筹码时会把目标抬到最高占用位，因此不会误丢物品。
        CuriosApi.getCuriosInventory(holder)
                .flatMap(inventory -> inventory.getStacksHandler("chip"))
                .ifPresent(chip -> setSlotCount(holder, chip, CHIP_NO_DICE_SLOTS, false));
    }

    // 通用槽位调整:
    // forceRemove=true(玻璃骰死亡等主动回收):暂存移出的筹码，调整槽位后清理装备效果并返还物品。
    // forceRemove=false(装备/卸下/登录/数据包同步/每 tick 对账):**不缩掉仍在使用的槽位** ——
    //   目标值在「骰子槽瞬时为空」的读数下会算成 0(登录、数据包同步当拍都会发生),照收会把还在使用的
    //   槽位连同筹码一起交给背包;故把目标抬到「最靠后的非空槽位 + 1」,只允许增长或保持。
    private static void setSlotCount(net.minecraft.world.entity.LivingEntity player, ICurioStacksHandler handler, int target, boolean forceRemove) {
        int current = handler.getSlots();
        var stacks = handler.getStacks();
        current = Math.min(current, stacks.getSlots());
        List<ItemStack> removed = List.of();
        try {
            if (current > target && forceRemove) {
                removed = new ArrayList<>(current - target);
                for (int i = target; i < current; i++) {
                    ItemStack stack = stacks.getStackInSlot(i);
                    if (!stack.isEmpty()) {
                        stacks.setStackInSlot(i, ItemStack.EMPTY);
                    }
                    removed.add(stack);
                }
            } else if (current > target) {
                // A temporary slot count change must not eject equipped chips.
                for (int i = current - 1; i >= target; i--) {
                    if (!stacks.getStackInSlot(i).isEmpty()) {
                        target = i + 1;
                        break;
                    }
                }
            }
            // 物品由本模组返还，Curios 缩槽时只看见空栈。用原槽位撤销上次实际应用的属性。
            for (int i = target; i < current; i++) {
                ItemStack applied = appliedChip(handler, i);
                if (applied.isEmpty() && !removed.isEmpty()) applied = removed.get(i - target);
                if (!applied.isEmpty()) {
                    BaseChipItem.setChipAttributes(new SlotContext("chip", player, i, false, handler.isVisible()), applied, false);
                }
            }
            applySlotCount(handler, target);
        } finally {
            for (int i = 0; i < removed.size(); i++) {
                CurioSlotUtil.returnUnequippedChip(player, handler, target + i, removed.get(i));
            }
        }
        CurioSlotUtil.enforceChipSchoolLimit(player, handler);
    }

    // 尺寸改写走 Curios 的「槽位修饰符 → update() → resize()」链路(2026-09-17 修,与 26.1.2 线同口径)。
    // Curios 的 grow/shrink 只是在**它自己的 legacy 累加器**上做相对加减(尺寸是存档里的缓存值,
    // 一旦偏了不会自愈);改用自有 id 的**绝对**修饰符后,尺寸 = baseSize(0) + 本修饰符,写入即覆盖、幂等。
    //   - addPermanentModifier 内部先 addTransientModifier(会 flagUpdate())再登记到 persistentModifiers
    //     ⇒ 随存档保留,登录第一刻尺寸就是目标值,不必等 curioTick 补;
    //   - 归零时也保留 0 值修饰符:它同时是「本模组接管该栏位尺寸」的标记(移除后无修饰符可 flagUpdate,
    //     尺寸会停在旧值);
    //   - 值未变时直接返回:否则每 20 tick 的 tick 路径都会 flagUpdate 一次,Curios 会每秒推一次同步包。
    private static void applySlotCount(ICurioStacksHandler handler, int target) {
        int wanted = Math.max(0, target);
        boolean migratedLegacy = false;
        // 1.2.x 旧实现用 Curios 的 grow/shrink,其累加器以 Curios 私有的 legacy 修饰符留在存档里;
        // 不清理就会与下面的绝对修饰符叠加(筹码栏翻倍)。不存在时 removeModifier 是 no-op。
        if (handler.getModifiers().containsKey(CURIO_LEGACY_MODIFIER)) {
            handler.removeModifier(CURIO_LEGACY_MODIFIER);
            migratedLegacy = true;
            LOGGER.info("[Astral Dice][chip] 迁移:清除 Curios legacy 槽位修饰符(旧 grow/shrink 累加器残留),改由 {} 绝对控制, target={}",
                    CHIP_SLOT_MODIFIER, wanted);
        }
        AttributeModifier existing = handler.getModifiers().get(CHIP_SLOT_MODIFIER);
        if (!migratedLegacy && existing != null && (int) existing.amount() == wanted && handler.getSlots() == wanted) {
            return;
        }
        handler.removeModifier(CHIP_SLOT_MODIFIER);
        handler.addPermanentModifier(new AttributeModifier(CHIP_SLOT_MODIFIER, wanted,
                AttributeModifier.Operation.ADD_VALUE));
        handler.update();
    }

    /**
     * 兜底复位：玩家**未佩戴骰子**时，把筹码栏强制收缩为 0，并把槽内筹码退回物品栏。
     *
     * <p>挂载点 = 登录/重新进入 与 死亡重生克隆 ⇒ 兑现需求「重生或离开后重新进入时仍然不佩戴骰子，
     * 则强制恢复无筹码栏的初始状态并强制排空安装的筹码（退回物品栏）」。
     *
     * <p>与 {@link #refreshChipSlotCount(Player)} 的区别是**强制**：后者为防御式（目标在「骰子槽瞬时
     * 为空」的读数下会算成 0，故它把目标抬到「最靠后的非空槽位 + 1」、绝不缩掉占用中的槽位）；
     * 本方法只在**确认 dice 栏为空**的前提下动作，因此可以安全地把占位筹码交给背包。
     */
    public static void enforceNoDiceState(Player player) {
        if (player == null || player.level().isClientSide()) return;
        CuriosApi.getCuriosInventory(player).ifPresent(inventory -> {
            ItemStack dice = inventory.getStacksHandler("dice")
                    .map(handler -> handler.getStacks().getStackInSlot(0))
                    .orElse(ItemStack.EMPTY);
            if (!dice.isEmpty()) return;
            inventory.getStacksHandler("chip").ifPresent(chip ->
                    setSlotCount(player, chip, CHIP_NO_DICE_SLOTS, true));
        });
    }

    // 玻璃骰子死亡惩罚:移除骰子本体(连同其 WEAPON_ENHANCEMENT 中已装备的全部卡牌),
    // 并把筹码栏收缩归零(forceRemove=true,槽内筹码归还物品栏)。
    public static void removeGlassDiceOnDeath(Player player) {
        if (player == null || player.level().isClientSide()) return;
        CuriosApi.getCuriosInventory(player).ifPresent(handler -> {
            handler.getStacksHandler("dice").ifPresent(diceHandler -> {
                ItemStack dice = diceHandler.getStacks().getStackInSlot(0);
                if (!dice.isEmpty() && dice.is(ModItems.GLASS_DICE.get())) {
                    diceHandler.getStacks().setStackInSlot(0, ItemStack.EMPTY);
                    // 音效：佩戴玻璃骰子并死亡（在死亡玩家位置播放，附近玩家都听得到）
                    com.merlinkitsune.astral_dice.audio.SoundPlayback.playAt(player.level(),
                            player.getX(), player.getY(), player.getZ(),
                            com.merlinkitsune.astral_dice.audio.ModSounds.GLASS_DICE_BROKEN.get());
                    handler.getStacksHandler("chip").ifPresent(chip ->
                            setSlotCount(player, chip, CHIP_NO_DICE_SLOTS, true));
                    LOGGER.info("[Astral Dice] 玻璃骰子死亡丢失: {} 的玻璃骰子及其卡牌已移除", player.getGameProfile().getName());
                }
            });
        });
    }
}
