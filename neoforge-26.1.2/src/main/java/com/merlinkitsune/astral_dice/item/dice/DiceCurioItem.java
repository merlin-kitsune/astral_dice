package com.merlinkitsune.astral_dice.item.dice;

import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import com.merlinkitsune.astral_dice.item.chip.CompanionChips;
import com.merlinkitsune.astral_dice.item.chip.BaseChipItem;
import com.merlinkitsune.astral_dice.item.sign.SignDiceState;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.item.AstralCurioItem;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.api.type.capability.ICuriosItemHandler;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.astral_dice.item.sign.MimiSignItem;

import java.util.ArrayList;
import java.util.List;

public class DiceCurioItem extends Item implements AstralCurioItem {
    private static final Logger LOGGER = LoggerFactory.getLogger(DiceCurioItem.class);
    // 未佩戴骰子时的筹码栏位数量(对应 curios/slots/chip.json 的 size:0,需求:必须佩戴骰子才有筹码栏)
    private static final int CHIP_NO_DICE_SLOTS = 0;
    // 筹码栏尺寸的槽位修饰符 id(Curios 15:尺寸 = baseSize + Σ ADD_VALUE 修饰符;见 applySlotCount)
    private static final Identifier CHIP_SLOT_MODIFIER = Identifier.fromNamespaceAndPath("astral_dice", "chip_slots");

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
    public InteractionResult use(net.minecraft.world.level.Level level,
                                                                      Player player, net.minecraft.world.InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 下蹲右键:自动装备到"dice"饰品栏
        if (player.isShiftKeyDown()) {
            return CurioSlotUtil.tryAutoEquip(player, stack, "dice");
        }
        return net.minecraft.world.InteractionResult.PASS;
    }

    @Override
    public void onEquip(SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        handleAddonEquip(slotContext.entity(), prevStack, stack);
    }

    /** Handles equip lifecycle for both built-in {@link DiceCurioItem} and addon dice items. */
    public static void handleAddonEquip(LivingEntity holder, ItemStack prevStack, ItemStack stack) {
        if (!stack.isEmpty() && !stack.has(ModDataComponents.WEAPON_ENHANCEMENT.get())) {
            stack.set(ModDataComponents.WEAPON_ENHANCEMENT.get(), WeaponEnhancement.EMPTY);
        }
        if (holder == null || holder.level().isClientSide()) return;
        if (holder instanceof Player player) {
            refreshChipSlotCount(player, chipSlotsFor(player, stack), true, false);
        } else {
            reconcileEquippedDice(new SlotContext("dice", holder, 0, false, true), stack);
            com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.onEntityDiceEquipped(holder);
        }
        if (!isDiceItem(prevStack)) {
            setRetainedChipAttributes(holder, true);
        }
        if (holder instanceof Player player) SignDiceState.reconcile(player, true);
    }

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        handleAddonUnequip(slotContext.entity(), newStack, stack);
    }

    /** Handles unequip lifecycle for both built-in {@link DiceCurioItem} and addon dice items. */
    public static void handleAddonUnequip(LivingEntity holder, ItemStack newStack, ItemStack stack) {
        if (holder == null || holder.level().isClientSide()) return;
        tryRemoveChipBonus(holder);
        if (!isDiceItem(newStack) && !CurioSlotUtil.hasDiceEquipped(holder)) {
            setRetainedChipAttributes(holder, false);
            if (holder instanceof Player player) {
                SignDiceState.reconcile(player, false);
            } else {
                SignDiceState.suspendEntitySkills(holder);
            }
        }
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        handleAddonTick(slotContext.entity(), stack);
    }

    /** Handles periodic dice reconciliation for both built-in and addon dice items. */
    public static void handleAddonTick(LivingEntity actor, ItemStack stack) {
        if (actor == null || actor.level().isClientSide()) return;
        if (CompanionChips.changed(actor)) setRetainedChipAttributes(actor, true);
        if (actor.tickCount % 20 != 0) return;
        if (actor instanceof Player player) {
            refreshChipSlotCount(player, null, false, true);
        } else if (com.merlinkitsune.astral_dice.target.PlayerLikeTargets.isPlayerLike(actor)
                || com.merlinkitsune.astral_dice.combat.DiceCombatParticipants.isParticipant(actor)) {
            refreshChipSlotCountForEntity(actor);
            com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.tickEntity(actor);
        }
    }

    public static boolean tryAutoEquipDice(Player player, ItemStack stack) {
        if (player == null || stack == null || stack.isEmpty()) return false;
        return CurioSlotUtil.tryAutoEquip(player, stack, "dice").consumesAction();
    }

    @Override
    public void onStateChange(SlotContext context, ItemStack previous, ItemStack stack) {
        AstralCurioItem.super.onStateChange(context, previous, stack);
        if (!(context.entity() instanceof Player) && !context.entity().level().isClientSide()
                && targetChipSlots(previous) != targetChipSlots(stack)) reconcileEquippedDice(context, stack);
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

    /** 类玩家生物(经 PlayerLikeTargets / DiceCombatParticipants 注册)的筹码栏对账;未注册生物整段跳过。 */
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

    // 找不到 chip 栏位处理器时不能静默:旧实现直接 return,这种情况什么都不做、日志里也没有痕迹。
    // 该支(Curios 时序 / 槽位表问题)与「有 chip 但尺寸没长」(本模组逻辑问题)的修复方向完全不同,
    // 必须能一眼区分,故带上当前 curiosKeys。
    private static void warnMissingChipHandler(Player player, ICuriosItemHandler inventory, boolean throttled) {
        if (throttled && player.tickCount % 200 != 0) return;
        LOGGER.warn("[Astral Dice][chip] 未找到 chip 槽位处理器,筹码栏位未调整:player={}, curiosKeys={}",
                player.getGameProfile().name(), inventory.getCurios().keySet());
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
        tryRemoveChipBonus(slotContext.entity());
    }

    private static void tryRemoveChipBonus(LivingEntity holder) {
        if (CompanionEquipment.merged(holder)) { refreshChipSlotCountForEntity(holder); return; }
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

    /**
     * 按**当前佩戴的骰子**重算并应用筹码栏尺寸（供登录迁移的恢复阶段 {@code ChipSlotMigrationHandler#restore}
     * 与登录/数据包同步后的对账调用）。
     *
     * <p>迁移刚结束时 Curios 才重建完栏位、骰子的 {@code onEquip} 还没跑，
     * 故必须由这里主动把尺寸调到「应有的值」再往栏内放物品 —— 否则 0 格的栏位放不下任何东西，
     * 筹码又会被交还到背包（等于没修）。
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

    // 通用槽位调整:
    // forceRemove=true(佩戴/卸下骰子时):暂存移出的筹码，调整槽位后清理装备效果并返还物品。
    // forceRemove=false(每 tick 维持 / 登录迁移后恢复):**不缩掉仍在使用的槽位**——
    //   目标值可能来自「骰子槽内容瞬时为空」的读数(迁移当拍就会发生),若照收会把还在使用的
    //   槽位连同物品一起交给背包;故把目标值抬到「最靠后的非空槽位 + 1」,只允许增长或保持。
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

    // 尺寸改写必须走 Curios 的「槽位修饰符 → update() → resize()」链路(2026-09-17 修,崩溃级)。
    //   - Curios 15 的 ICurioStacksHandler 已**没有** grow/shrink(1.21.1 的 handler.grow/shrink 即此法,
    //     由 CurioStacksHandler 一并调整 stacks 与 cosmeticStacks);尺寸 = baseSize + Σ(ADD_VALUE 修饰符),
    //     由 CurioStacksHandler#update() 重算并调用其私有 resize()。
    //   - resize() 同时调整 stackHandler / cosmeticStackHandler / renderHandler / activeStates。
    // ⚠️ 反面写法(移植初版)直接 `handler.getStacks().grow/shrink(...)`,只改 stackHandler:
    //     Curios 自身 tick 循环以 getSlots()(=stackHandler 尺寸)为界,却**无保护地**读
    //     getCosmeticStacks().getStackInSlot(i)(实测 CuriosCommonEvents 行 599)→ 一旦两者不等,
    //     玩家一装备 ≥1★ 骰子(筹码栏 0→N)即抛 `Slot 0 not in valid range - [0,0)` 并**崩服**。
    //
    // ⚠️ 用 addPermanentModifier 而不是 addTransientModifier:
    //     permanent 会随存档保留(`CurioStacksHandler#deserialize` 逐条 addPermanentModifier;序列化键实测为
    //     `PermanentModifiers`),于是**登录第一刻**槽位数就是目标值,而不是先按数据包尺寸(0)装载、
    //     再由 DiceCurioItem#curioTick 在 20 tick 内补回来 —— 槽数与「玩家实际拥有的筹码栏」从登录起就一致,
    //     也避免了登录窗口内 Curios 登录迁移(`CurioInventory#loadInventoryConfiguration`,按数据包重建默认栏位
    //     并按新栏位槽数搬移物品)看到新旧槽数不一致而走补偿分支。
    //     ⚠️ 槽内**合法**筹码在重登后被搬出到玩家背包的缺陷已定位并修复：
    //     根因在 Curios 15.0.0 的登录迁移 `CurioInventory#loadInventoryConfiguration()` ——
    //     其搬移循环上界取 `curioStacksHandler.getSlots()`，而 `CurioStacksHandler#getSlots()`
    //     → `update()` 首行是 `if (this.dataLoaded)`，`setDataLoaded()` 又只在该方法**末尾**
    //     才调用 ⇒ 循环期间读到的是构造函数里的**数据包原始尺寸**（本模组 chip 槽写死 0），
    //     于是上界为 0、一次都不搬，旧内容全部进 `invalidStacks` 并被交还玩家背包。
    //     CuriosChipMigrationMixin 在 Curios 实际重建库存时暂存筹码，完成后按新尺寸原位恢复。
    //     回归用例：`scripts/test/cases/CHIP-RELOG-{A,B}-26.1.2.json`（两个槽位都要留存）。
    private static void applySlotCount(ICurioStacksHandler handler, int target) {
        int wanted = Math.max(0, target);
        // ⚠️ 本线**不做**「值未变就早退」的优化(1.21.1/1.20.1 侧做了):Curios 15 的
        //    `getSlots()` = `stackHandler.getSlots()`,而 `update()` 只在 `this.update` 脏标记为真时
        //    才重算并 `resize()`;实测经 `/curios reset` 重建后的 handler 会出现
        //    「修饰符已写入(2)但 stackHandler 仍为 0」的失配,此时只有再写一次(remove+add → flagUpdate)
        //    才能把它拉回一致。故本线保持**无条件写入**(每 20 tick 一次,tick 路径不早退也只会
        //    在尺寸真的一致时多推一次同步包,代价可接受;判据与实测见 TESTING-SPEC 附录 A 的 t34 条)。
        handler.removeModifier(CHIP_SLOT_MODIFIER);
        // addPermanentModifier 内部先 addTransientModifier(会 flagUpdate())再登记到 persistentModifiers。
        // 归零时也保留这个 0 值修饰符:它同时是「本模组接管该栏位尺寸」的标记,移除后无修饰符可 flagUpdate,
        // 尺寸会停在旧值(Curios 只在被 flag 时才重算)。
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
                    LOGGER.info("[Astral Dice] 玻璃骰子死亡丢失: {} 的玻璃骰子及其卡牌已移除", player.getGameProfile().name());
                }
            });
        });
    }
}
