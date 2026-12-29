package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.item.chip.CompanionChips;
import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.astral_dice.shop.AddonChipRegistry;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import com.merlinkitsune.astral_dice.shop.ChipSchoolRules;
import com.merlinkitsune.astral_dice.shop.ChipShopCatalog.School;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.merlinkitsune.starengine.item.CuriosCompat;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.SlotContext;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import net.minecraft.server.level.ServerPlayer;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.EnumSet;
import java.util.Set;

/**
 * 栏位校验与装备工具:立牌/筹码/骰子只能放入各自原本的饰品栏,
 * 提供下蹲右键自动装备与重复装备限制的通用逻辑。
 */
public final class CurioSlotUtil {
    static boolean equipmentActive(ICurioStacksHandler handler, int index) {
        return true; // Curios 5 has no per-slot active flags.
    }

    public static java.util.Optional<ICurioStacksHandler> equipmentHandler(LivingEntity holder, String group) {
        return CuriosCompat.getCuriosInventory(holder).flatMap(inv -> inv.getStacksHandler(group));
    }

    private static final Logger LOGGER = LoggerFactory.getLogger(CurioSlotUtil.class);

    private CurioSlotUtil() {
    }

    // 是否已装备了与给定物品相同的物品(遍历玩家全部 Curios 槽位)
    // 排除"与传入栈引用相同"的槽位物品:Curios 对已装备物品重新校验 canEquip 时,
    // 传入的栈就是槽位中的栈本身,若不排除会误判"重复装备"导致物品被 Curios 弹出。
    public static boolean hasSameItemEquipped(LivingEntity entity, ItemStack stack) {
        var curios = CuriosCompat.getCuriosInventory(entity);
        if (curios.isEmpty()) return false;
        var handler = curios.get();
        var curiosMap = handler.getCurios();
        for (var key : curiosMap.keySet()) {
            var stacks = curiosMap.get(key).getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                var s = stacks.getStackInSlot(i);
                if (!s.isEmpty() && s != stack && s.is(stack.getItem())) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 玩家是否装备了**任一满足条件**的饰品(遍历全部饰品槽)。
     *
     * <p>充能类筹码的装备判定需按「物品类型集合」(10 枚)筛选,而三条线的
     * Curios 入口各不相同(官方 API / 库 `CuriosCompat` / 模组 `compat.curios`)⇒ 统一收敛到
     * 本类,调用方(如 {@code ChargeManager})不再直接触碰 Curios API。
     */
    /** 当前装备在**全部饰品槽**里的物品（副本，按槽位顺序；2026-10-21 死亡不掉落用）。 */
    public static java.util.List<ItemStack> allEquipped(LivingEntity entity) {
        java.util.List<ItemStack> out = new java.util.ArrayList<>();
        if (CompanionEquipment.merged(entity)) {
            for (var e : CompanionEquipment.INSTANCE.loadout(entity).entries())
                if (e.slot().external()) out.add(e.stack().copy());
        }
        var curios = CuriosCompat.getCuriosInventory(entity);
        if (curios.isEmpty()) return out;
        var curiosMap = curios.get().getCurios();
        for (var key : curiosMap.keySet()) {
            var stacks = curiosMap.get(key).getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack s = stacks.getStackInSlot(i);
                if (!s.isEmpty()) out.add(s.copy());
            }
        }
        return out;
    }

    public static boolean hasAnyCurioMatching(LivingEntity entity, java.util.function.Predicate<ItemStack> predicate) {
        if (CompanionEquipment.merged(entity)) return CompanionEquipment.activeStacks(entity).stream().anyMatch(predicate);
        var curios = CuriosCompat.getCuriosInventory(entity);
        if (curios.isEmpty()) return false;
        var curiosMap = curios.get().getCurios();
        for (var key : curiosMap.keySet()) {
            var stacks = curiosMap.get(key).getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                var s = stacks.getStackInSlot(i);
                if (!s.isEmpty() && predicate.test(s)) {
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 返回**第一个**满足条件的已装备饰品（副本）；未命中返回 {@link ItemStack#EMPTY}。
     *
     * <p>非玩家骰战的骰子能力注册表需要拿到实际物品栈（hasAnyCurioMatching
     * 只返回 boolean），同时继续遵守「Curios 入口一律收敛到本类」的纪律。
     */
    public static ItemStack findFirstCurioMatching(LivingEntity entity, java.util.function.Predicate<ItemStack> predicate) {
        if (CompanionEquipment.merged(entity)) return CompanionEquipment.activeStacks(entity).stream()
                .filter(predicate).findFirst().map(ItemStack::copy).orElse(ItemStack.EMPTY);
        var curios = CuriosCompat.getCuriosInventory(entity);
        if (curios.isEmpty()) return ItemStack.EMPTY;
        var curiosMap = curios.get().getCurios();
        for (var key : curiosMap.keySet()) {
            var stacks = curiosMap.get(key).getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack s = stacks.getStackInSlot(i);
                if (!s.isEmpty() && predicate.test(s)) {
                    return s.copy();
                }
            }
        }
        return ItemStack.EMPTY;
    }

    /**
     * 遍历并**就地**修改首个匹配的饰品栈（G6，2026-11-08）。
     *
     * <p>{@link #findFirstCurioMatching} 故意返回 {@code .copy()}（只读调用方改副本不会回写）；
     * 但「扣战斗牌耐久」这类写操作必须落在**真实栈**上，否则改动会随副本被丢弃。
     */
    public static boolean mutateFirstCurioMatching(LivingEntity entity,
                                                   java.util.function.Predicate<ItemStack> predicate,
                                                   java.util.function.Consumer<ItemStack> mutator) {
        if (CompanionEquipment.merged(entity)) {
            for (ItemStack live : CompanionEquipment.activeStacks(entity)) {
                if (!predicate.test(live)) continue;
                mutator.accept(live);
                return true;
            }
            return false;
        }
        var curios = CuriosCompat.getCuriosInventory(entity);
        if (curios.isEmpty()) return false;
        var curiosMap = curios.get().getCurios();
        for (var key : curiosMap.keySet()) {
            var stacks = curiosMap.get(key).getStacks();
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack s = stacks.getStackInSlot(i);
                if (!s.isEmpty() && predicate.test(s)) {
                    mutator.accept(s);
                    return true;
                }
            }
        }
        return false;
    }

    /**
     * 遍历**指定饰品栏**（仅该 {@code slotId}）的非空槽位并执行动作（按槽序号升序）。
     *
     * <p>2026-10-12 新增（筹码商店移植）：筹码商店的「已拥有筹码」与「已装备流派计数」都要读筹码栏
     * （{@code ChipShopRoller} 的 {@code CHIP_SLOT_ID = "chip"}），按既有纪律（Curios 入口一律收敛到本类、
     * 调用方不直接触碰 Curios API）在此提供遍历入口。
     *
     * <p><b>平台差异（forge-1.20.1 / Curios 5.x）</b>：拿 handler 的路子照抄本类既有写法
     * （{@code CuriosCompat.getCuriosInventory(entity)} → {@code getStacksHandler(slotId)} →
     * {@code getStacks().getStackInSlot(i)}，与 {@link #tryAutoEquip} 同一路径）；1.21.1 蓝本（Curios 9.x）
     * 只差获取入口（{@code CuriosApi.getCuriosInventory(entity)}），遍历语义逐行一致（只走指定 slotId、跳过空栈、升序）。
     */
    public static void forEachCurioStack(LivingEntity entity, String slotId, java.util.function.Consumer<ItemStack> action) {
        if (CompanionEquipment.merged(entity)) {
            for (var e : CompanionEquipment.INSTANCE.loadout(entity).entries())
                if (e.active() && CompanionEquipment.group(e.kind()).equals(slotId)) action.accept(e.stack());
            return;
        }
        var curios = CuriosCompat.getCuriosInventory(entity);
        if (curios.isEmpty()) return;
        var handlerOpt = curios.get().getStacksHandler(slotId);
        if (handlerOpt.isEmpty()) return;
        var stacks = handlerOpt.get().getStacks();
        for (int i = 0; i < stacks.getSlots(); i++) {
            var s = stacks.getStackInSlot(i);
            if (!s.isEmpty()) {
                action.accept(s);
            }
        }
    }

    /** Checks addon chip equip scope and optional predicate (unregistered chips return {@code true}). */
    public static boolean canEquipChip(LivingEntity holder, ItemStack stack) {
        return AddonChipRegistry.canEquip(holder, stack);
    }

    /** Curios also checks the live stack already in a slot. Never exempt a replacement or copy. */
    public static boolean deniesChipEquip(SlotContext context, ItemStack stack) {
        if (stack.isEmpty()) return false;
        // The owner may not have joined yet. Keep saved chips in place, with effects still gated.
        if (CompanionEquipment.restoringCurio(context, stack)) return false;
        if (!canEquipChip(context.entity(), stack)) return true;
        boolean addonAdvanced = AddonChipRegistry.isAdvanced(stack);
        if (ChipResearch.required(stack.getItem()) == null && !addonAdvanced) return false;
        // Non-player inventories do not synchronize their owner's research to the inspecting client.
        if (!(context.entity() instanceof Player) && context.entity().level().isClientSide()) return false;
        var mask = ChipResearch.loadoutPermissions(context.entity());
        if (mask.isPresent()) {
            return ChipResearch.locked(mask.getAsInt(), stack.getItem())
                    || AddonChipRegistry.isAdvancedLocked(mask.getAsInt(), stack.getItem());
        }
        if (!"chip".equals(context.identifier()) || context.cosmetic() || context.index() < 0
                || !CompanionChips.retained(context.entity(), context.index(), stack)) return true;
        return CuriosCompat.getCuriosInventory(context.entity())
                .flatMap(inventory -> inventory.getStacksHandler("chip"))
                .map(handler -> context.index() >= handler.getStacks().getSlots()
                        || handler.getStacks().getStackInSlot(context.index()) != stack)
                .orElse(true);
    }

    /** Remember restored contents once. A later direct write is not an approved Curios equip. */
    public static void restoredChips(LivingEntity holder) {
        if (!CompanionChips.tracked(holder)) return;
        CuriosCompat.getCuriosInventory(holder).flatMap(inv -> inv.getStacksHandler("chip")).ifPresent(handler -> {
            var slots = handler.getStacks();
            for (int i = 0; i < slots.getSlots(); i++) CompanionChips.remember(holder, i, slots.getStackInSlot(i));
        });
    }

    public static boolean canEquipChipSchool(SlotContext context, ItemStack stack) {
        if (deniesChipEquip(context, stack)) return false;
        return context.cosmetic() || CuriosCompat.getCuriosInventory(context.entity())
                .flatMap(inventory -> inventory.getStacksHandler("chip"))
                .map(handler -> canEquipChipSchool(handler, context.index(), stack))
                .orElse(true);
    }

    private static boolean canEquipChipSchool(ICurioStacksHandler handler, int replacedSlot, ItemStack stack) {
        School candidate = ChipSchoolRules.schoolOf(stack);
        if (candidate == School.GENERIC) {
            return true;
        }
        var stacks = handler.getStacks();
        Set<School> schools = EnumSet.noneOf(School.class);
        for (int i = 0; i < stacks.getSlots(); i++) {
            ItemStack equipped = stacks.getStackInSlot(i);
            if (i == replacedSlot) {
                // Curios can revalidate the stack already in this slot.
                if (equipped == stack) {
                    return true;
                }
                continue;
            }
            School school = ChipSchoolRules.schoolOf(equipped);
            if (school != School.GENERIC) {
                schools.add(school);
            }
        }
        return ChipSchoolRules.allows(schools, candidate);
    }

    public static Set<School> equippedChipSchools(LivingEntity holder) {
        Set<School> schools = EnumSet.noneOf(School.class);
        forEachCurioStack(holder, "chip",
                stack -> ChipSchoolRules.tryInclude(schools, ChipSchoolRules.schoolOf(stack)));
        return schools;
    }

    /** Direct slot writes can skip Curios validation. Check before passive and equip callbacks. */
    public static void rejectLockedChips(Player player) {
        CuriosCompat.getCuriosInventory(player).flatMap(inv -> inv.getStacksHandler("chip")).ifPresent(handler -> {
            var stacks = handler.getStacks();
            int mask = -1;
            for (int i = 0; i < stacks.getSlots(); i++) {
                ItemStack stack = stacks.getStackInSlot(i);
                if (stack.isEmpty()) continue;
                if (mask == -1) mask = ChipResearch.permissions(player);
                if (canEquipChip(player, stack) && !ChipResearch.locked(mask, stack.getItem())
                        && !AddonChipRegistry.isAdvancedLocked(mask, stack.getItem())) continue;
                stacks.setStackInSlot(i, ItemStack.EMPTY);
                returnUnequippedChip(player, handler, i, stack);
            }
        });
    }

    /** Reconciles legacy loadouts and restores that same invariant after a slot rebuild. */
    public static void enforceChipSchoolLimit(LivingEntity holder, ICurioStacksHandler handler) {
        if (CompanionEquipment.merged(holder)) return;
        var stacks = handler.getStacks();
        if (stacks.getSlots() == 0) return;
        var permissions = ChipResearch.loadoutPermissions(holder);
        boolean unavailable = permissions.isEmpty() && CompanionChips.tracked(holder);
        int mask = permissions.orElse(0);
        Set<School> schools = EnumSet.noneOf(School.class);
        for (int i = 0; i < stacks.getSlots(); i++) {
            ItemStack stack = stacks.getStackInSlot(i);
            if (stack.isEmpty()) {
                CompanionChips.remember(holder, i, ItemStack.EMPTY);
                continue;
            }
            School school = ChipResearch.permittedSchool(mask, stack.getItem().builtInRegistryHolder());
            boolean allowed = !AddonChipRegistry.isAdvancedLocked(mask, stack.getItem())
                    && canEquipChip(holder, stack);
            if (allowed && school != null && ChipSchoolRules.tryInclude(schools, school)) {
                CompanionChips.remember(holder, i, stack);
                continue;
            }
            if (unavailable && CompanionChips.retained(holder, i, stack)) continue;
            CompanionChips.remember(holder, i, ItemStack.EMPTY);
            stacks.setStackInSlot(i, ItemStack.EMPTY);
            returnUnequippedChip(holder, handler, i, stack);
        }
    }

    public static void returnUnequippedChip(LivingEntity holder, ICurioStacksHandler handler,
                                           int index, ItemStack stack) {
        if (stack.isEmpty()) {
            return;
        }
        notifyChipUnequipIfUntracked(holder, handler, index, stack);
        if (holder instanceof Player player) {
            if (ChipResearch.locked(player, stack) || AddonChipRegistry.isAdvancedLocked(player, stack)) {
                // An existing possession is being returned. Do not send it through new-item pickup.
                var inventory = player.getInventory();
                int slot = inventory.getFreeSlot();
                if (slot < 0) player.drop(stack, false);
                else inventory.setItem(slot, stack);
            } else {
                player.getInventory().placeItemBackInInventory(stack);
            }
        } else if (!PlayerLikeTargets.giveItem(holder, stack) && !stack.isEmpty()) {
            holder.spawnAtLocation(stack);
        }
    }

    private static void notifyChipUnequipIfUntracked(LivingEntity holder, ICurioStacksHandler handler,
                                                      int index, ItemStack stack) {
        var stacks = handler.getStacks();
        try {
            if (index < stacks.getSlots() && stacks.getPreviousStackInSlot(index).is(stack.getItem())) {
                return; // Curios will dispatch the normal unequip on its next update.
            }
        } catch (IndexOutOfBoundsException ignored) {
            // Curios can restore the slot contents before resizing its previous-stack list.
        }
        // A loaded or rebuilt slot can lack the previous stack while its equip bonuses persist.
        SlotContext context = new SlotContext("chip", holder, index, false, handler.isVisible());
        try {
            CuriosApi.getCurio(stack).ifPresent(curio -> curio.onUnequip(context, ItemStack.EMPTY));
        } catch (RuntimeException exception) {
            LOGGER.warn("Failed to clear unequipped chip {} from {} in slot {}", stack, holder.getName().getString(),
                    index, exception);
        }
    }

    // 下蹲右键自动装备:将手中物品放入指定饰品栏的第一个空槽位(仅服务端执行)
    public static InteractionResultHolder<ItemStack> tryAutoEquip(Player player, ItemStack stack, String slotId) {
        if ("chip".equals(slotId)) {
            if (ChipResearch.locked(player, stack) || AddonChipRegistry.isAdvancedLocked(player, stack)) {
                if (player instanceof ServerPlayer sp) {
                    ActionBars.deny(sp, "msg.astral_dice.chip_locked");
                }
                return InteractionResultHolder.fail(stack);
            }
            if (!AddonChipRegistry.equipScope(stack).allowsOwner()) {
                return InteractionResultHolder.fail(stack);
            }
        }
        if (player.level().isClientSide()) {
            return InteractionResultHolder.success(stack);
        }
        if ("chip".equals(slotId) && !canEquipChip(player, stack)) {
            return InteractionResultHolder.fail(stack);
        }
        // 立牌/筹码需要先佩戴骰子
        if (!"dice".equals(slotId) && !hasDiceEquipped(player)) {
            if (player instanceof ServerPlayer sp) {
                ActionBars.deny(sp, "msg.astral_dice.need_dice");
            }
            return InteractionResultHolder.fail(stack);
        }

        // 重复装备限制:同类型饰品已装备时不允许自动装备
        if (hasSameItemEquipped(player, stack)) {
            return InteractionResultHolder.fail(stack);
        }
        var curios = CuriosCompat.getCuriosInventory(player);
        if (curios.isEmpty()) {
            return InteractionResultHolder.pass(stack);
        }
        var handlerOpt = curios.get().getStacksHandler(slotId);
        if (handlerOpt.isEmpty()) {
            return InteractionResultHolder.pass(stack);
        }
        var handler = handlerOpt.get();
        if ("chip".equals(slotId) && !canEquipChipSchool(handler, -1, stack)) {
            if (player instanceof ServerPlayer sp) {
                ActionBars.deny(sp, "msg.astral_dice.chip_school_limit");
            }
            return InteractionResultHolder.fail(stack);
        }
        for (int i = 0; i < handler.getSlots(); i++) {
            if (handler.getStacks().getStackInSlot(i).isEmpty()) {
                handler.getStacks().setStackInSlot(i, stack.copy());
                stack.shrink(1);
                return InteractionResultHolder.success(stack);
            }
        }
        return InteractionResultHolder.pass(stack);
    }

    // 是否为"玩家/系统真实移除该饰品"(2026-09-15 用户裁决:仅真实移除才清理,
    // Curios 自身原因在槽位内触发的回调不清理,否则累计值会被反复清零)。
    //
    // —— 参数语义(两加载器缓存 jar 反编译核实,非猜测)——
    // ICurioItem.onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack):
    //   ItemizedCurioCapability.onUnequip(ctx, newStack) 的实现是
    //     curioItem.onUnequip(ctx, newStack /*aload_2*/, this.getStack() /*getStack()*/)
    //   ⇒ 第 2 参 = 调用方交给 ICurio.onUnequip(ctx, X) 的那个 X("将要占用槽位的栈");
    //     第 3 参 = 该 ICurio 能力自己持有的栈 = **被卸下的那件饰品**(接口 LocalVariableTable 亦命名为 stack)。
    //   故"被卸下的那件"只能取第 3 参;旧实现把第 2 参当成被卸下的物品是绑定错误。
    //
    // —— 三个调用点(jar 内全部调用都只传 X,无第四处)——
    //   ① CuriosEventHandler 的 tick:闸门为 `!ItemStack.matches(当前槽位栈, getPreviousStackInSlot(i) 快照)`,
    //      随后 `prevCurio.onUnequip(ctx, 当前槽位栈)`、`currentCurio.onEquip(ctx, 快照)`,
    //      末尾 `setPreviousStackInSlot(i, 当前栈.copy())` 刷新快照。
    //      ⇒ 真实卸下时第 2 参 = EMPTY;换装 A→B 时第 2 参 = B(与被卸下的 A 不是同一物品)。
    //   ② CurioStacksHandler.loseStacks:`getCurio(槽位栈).onUnequip(ctx, ItemStack.EMPTY)`
    //      (回调之后才 setStackInSlot(i, EMPTY))⇒ 第 2 参 = EMPTY。
    //   ③ CPacketDestroy / CuriosServerPayloadHandler.handleDestroyPacket(玩家销毁饰品):
    //      `getCurio(槽位栈).onUnequip(ctx, 同一个槽位栈)` ⇒ 第 2 参 = 第 3 参(同物品同实例)。
    //
    // —— 为什么"同物品"这一支不能删(可达性证据)——
    //   ① 的闸门是 ItemStack.matches(含 NBT 比较:1.20.1 为 item+count+tag),而本模组自己会在
    //   **装备中的槽位栈**上写数据组件(如 PadmanSignItem.onCurioTick 写 PADMAN_*、JasmineSignItem 写移动累计、
    //   MisakiSignItem.handleUse 写剑气);Curios 在同一轮迭代里**先**调 curioTick 再**才**做 matches 比较
    //   ⇒ 写入当 tick 就会产生一次 `第2参=当前槽位栈(非空)`、`第3参=上一刻快照(同物品)` 的回调,
    //   而物品仍安稳在槽位中——属"Curios 自身原因"那一类;若在此清理,刚写入的累计值会被自己反复清零
    //   (正是旧注释警告的"治愈点数等累计值被反复清零")。故:同物品且第 3 参非空 ⇒ 不清理。
    //   (审计所称"重载不可达"仅对**同一个栈实例**成立——matches 相等时根本不回调;
    //     "同一物品、组件被改动"这一支可达,见上。)
    //
    // 结论:第 3 参为空 ⇒ 无可清理对象(也杜绝把组件写进 ItemStack.EMPTY 全局单例);
    //       第 2 参为空(真实卸下)或与被卸下者不是同一物品(换装)⇒ 真实移除 ⇒ 清理;
    //       第 2 参非空且与被卸下者同一物品 ⇒ Curios 在槽位内触发的回调 ⇒ 不清理。
    // 已知残留缺口:③ 销毁路径第 2/3 参同物品同实例,本判据按"不清理"处理——与改动前行为一致
    //       (旧实现同样跳过),且物品随即被销毁,仅"玩家级清理"被跳过。
    public static boolean isIntentionalUnequip(ItemStack newStack, ItemStack removedStack) {
        // 被卸下的那件本身为空 ⇒ 没有可清理的对象,不算真实移除
        // (同时从源头杜绝"对 ItemStack.EMPTY 调 set 污染全局单例"的问题)
        if (removedStack == null || removedStack.isEmpty()) return false;
        // newStack 为空(① 真实卸下 / ② loseStacks)⇒ 真实移除
        if (newStack == null || newStack.isEmpty()) return true;
        // 与第 3 参同一物品 ⇒ ① 槽位内组件变更引起的回调(物品仍在槽位)⇒ 不清理;换成别的物品(换装)⇒ 清理
        return !newStack.is(removedStack.getItem());
    }

    // 仅在"玩家有意卸除"时执行动作(判据见 isIntentionalUnequip;排除 Curios 重载场景,防止累计值被反复清零)
    public static void runOnIntentionalUnequip(ItemStack newStack, ItemStack removedStack, LivingEntity entity,
                                               java.util.function.Consumer<Player> action) {
        if (!(entity instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (isIntentionalUnequip(newStack, removedStack)) {
            action.accept(player);
        }
    }
    /**
     * 玩家是否佩戴着骰子 —— 全部立牌 / 筹码功能的**总闸门**。
     *
     * <p>口径（2026-10-01 用户裁定「骰子装备和卸除调整」）：筹码栏与立牌栏的一切功能都以
     * 「已佩戴骰子」为前提；未佩戴时**功能一律不生效**，但已经累计的**数值保留**（不清零），
     * 直到重生 / 重新进入仍未佩戴时由 {@code DiceCurioItem#enforceNoDiceState} 强制复位。
     */
    public static boolean hasDiceEquipped(net.minecraft.world.entity.LivingEntity player) {
        if (CompanionEquipment.merged(player)) return !CompanionEquipment.INSTANCE.loadout(player).dice().isEmpty();
        if (player == null) return false;
        var curios = CuriosCompat.getCuriosInventory(player);
        return curios.isPresent() && curios.get().findFirstCurio(DiceCurioItem::isDiceItem).isPresent();
    }
}
