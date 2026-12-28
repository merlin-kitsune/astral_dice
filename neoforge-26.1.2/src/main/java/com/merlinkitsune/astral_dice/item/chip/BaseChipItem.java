package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.CompanionEquipment;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.resources.Identifier;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import top.theillusivec4.curios.api.SlotContext;
import com.merlinkitsune.astral_dice.item.AstralCurioItem;
import top.theillusivec4.curios.api.type.capability.ICurioItem;
import com.merlinkitsune.astral_dice.combat.SpellDamageRegistry;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;

/**
 * 筹码基类:统一全部筹码的公共模板,新增筹码只需继承本类并实现业务钩子。
 *
 * 公共行为(所有筹码一致):
 * - {@link #canEquip}:仅允许放入 "chip" 饰品栏,并禁止重复装备相同筹码(服务端校验;客户端放行避免误判);
 * - {@link #use}:下蹲右键自动装备到 "chip" 饰品栏;
 * - {@link #curioTick}:默认空实现,子类可覆写;
 * - {@link #onUnequip}:仅在"玩家有意卸除"时调用清理钩子 {@link #onChipUnequip}(子类覆写实现自身清理,
 *   如八面骰累计点清空、魔法秘典计数重置、手电筒已发放目标清空等)。
 *
 * 新增筹码时:
 * 1. 继承本类,覆写业务钩子(如 `curioTick` / `onChipUnequip`);
 *    装备时的逻辑覆写 ICurioItem#onEquip，参见 MedkitEmergencyChipItem。
 * 2. 战斗/资源加成统一注册到对应修饰器注册表(DiceCombatModifiers / SpellDamageRegistry / EffectCardPeriod),
 *    不要散落硬编码在事件类中。
 */
public abstract class BaseChipItem extends Item implements AstralCurioItem {

    public BaseChipItem(Properties properties) {
        super(properties);
    }

    @Override
    public boolean canEquip(SlotContext slotContext, ItemStack stack) {
        if (slotContext.cosmetic() && CompanionEquipment.restoringCurio(slotContext, stack)) return true;
        if (!slotContext.cosmetic() && CompanionEquipment.merged(slotContext.entity()))
            return "chip".equals(slotContext.identifier()) && CompanionEquipment.acceptsCurio(slotContext, stack);
        // 筹码只能放入"chip"饰品栏
        if (!"chip".equals(slotContext.identifier()) || CurioSlotUtil.deniesChipEquip(slotContext, stack)) return false;
        // 流派与重复装备均由服务端校验。
        if (slotContext.entity().level().isClientSide()) return true;
        return !CurioSlotUtil.hasSameItemEquipped(slotContext.entity(), stack)
                && CurioSlotUtil.canEquipChipSchool(slotContext, stack);
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        // 下蹲右键:自动装备到"chip"饰品栏
        if (player.isShiftKeyDown()) {
            return CurioSlotUtil.tryAutoEquip(player, stack, "chip");
        }
        return InteractionResult.PASS;
    }

    @Override
    public void onEquip(SlotContext context, ItemStack previous, ItemStack stack) {
        AstralCurioItem.super.onEquip(context, previous, stack);
        var holder = context.entity();
        if (holder.level().isClientSide()) return;
        reconcileAttributes(context, stack);
    }

    // Curios 15 re-applies modifiers on same-item state changes without calling onEquip.
    @Override
    public void onStateChange(SlotContext context, ItemStack previous, ItemStack stack) {
        AstralCurioItem.super.onStateChange(context, previous, stack);
        if (!context.entity().level().isClientSide())
            reconcileAttributes(context, stack);
    }

    private static void reconcileAttributes(SlotContext context, ItemStack stack) {
        LivingEntity holder = context.entity();
        if (!context.cosmetic() && !(holder instanceof Player) && !ChipResearch.locked(holder, stack))
            CompanionChips.remember(holder, context.index(), stack);
        if (!CompanionChips.usable(holder, stack) || !CurioSlotUtil.hasDiceEquipped(holder))
            setChipAttributes(context, stack, false);
    }

    /** Curios 正常穿脱时自行管理属性。只有停用、恢复和移除槽位时才需手动同步。 */
    public static void setChipAttributes(SlotContext context, ItemStack stack, boolean enabled) {
        if (!(stack.getItem() instanceof BaseChipItem)) return;
        ICurioItem.forEachModifier(stack, context, (attribute, modifier) -> {
            var instance = context.entity().getAttribute(attribute);
            if (instance == null) return;
            if (!enabled) {
                instance.removeModifier(modifier);
            } else if (instance.getModifier(modifier.id()) == null) {
                instance.addTransientModifier(modifier);
            }
        });
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
    }

    /**
     * 生成唯一的属性修饰器 id(按本物品注册名派生)。
     * 同一属性在不同筹码间必须使用不同修饰器 id,否则 Curios 应用属性时后装者会覆盖先装者。
     */
    protected Identifier attributeModifierId(String suffix) {
        return attributeModifierId(this, suffix);
    }

    /**
     * {@link #attributeModifierId(String)} 的**静态版**:按物品注册名派生**同一条**修饰器 id。
     * <p>外部需要「按物品反查本筹码加到实体属性上的那条修饰器」时**必须**走本方法 ——
     * 不得另抄一份 id 拼装规则:两处一旦漂移,"按 id 查修饰器"会静默查空(不报错、只是行为不对)。
     * <p>⚠️ 只可在**注册完成之后**调用(内部读 {@code BuiltInRegistries.ITEM}),不得做成静态常量。
     */
    public static Identifier attributeModifierId(
            net.minecraft.world.item.Item item, String suffix) {
        Identifier key =
                net.minecraft.core.registries.BuiltInRegistries.ITEM.getKey(item);
        return Identifier.fromNamespaceAndPath(
                AstralDiceMod.MODID,
                "chip_" + key.getPath() + "_" + suffix);
    }

    /** Curios 15 在实际应用属性时把槽名和槽位序号追加到基础 ID。 */
    public static Identifier slottedModifierId(Identifier baseId, int index) {
        return baseId.withSuffix("/chip/" + index);
    }

    // 卸下时通用清理(空实现;子类若需在真正卸下时清理自身数据可覆写)
    protected void onChipUnequip(Player player, ItemStack stack) {
    }

    public final void removedFromSource(LivingEntity actor, ItemStack stack) {
        onActorUnequip(actor, stack);
    }

    protected void onActorUnequip(LivingEntity actor, ItemStack stack) {}

    @Override
    public void onUnequip(SlotContext slotContext, ItemStack newStack, ItemStack stack) {
        if (!(slotContext.entity() instanceof Player player)) {
            if (!slotContext.cosmetic() && newStack != stack
                    && !slotContext.entity().level().isClientSide()
                    && !CompanionChips.retained(slotContext.entity(), slotContext.index(), newStack)) {
                CompanionChips.remember(slotContext.entity(), slotContext.index(), ItemStack.EMPTY);
                if (!newStack.is(this)) onActorUnequip(slotContext.entity(), stack);
            }
            return;
        }
        if (player.level().isClientSide()) return;
        // Curios 官方签名:第 2 参 newStack = 将要占用槽位的栈(玩家真正卸下时为 EMPTY,换装时为新放入的那件),
        // 第 3 参 stack = **被卸下的那件饰品**;旧实现误把第 2 参当成了被卸下的物品。
        // 通用清理:仅"玩家有意卸除"时调用(排除 Curios 自身重载 from=to 同一物品仍在槽位),
        // 并把被卸下的那个栈(第 3 参)交给清理钩子。
        CurioSlotUtil.runOnIntentionalUnequip(newStack, stack, player, p -> onChipUnequip(p, stack));
    }
}
