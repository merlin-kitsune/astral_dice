package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.item.CounterStateManager;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.entity.SouriDrinkEntity;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import top.theillusivec4.curios.api.SlotContext;

/**
 * 金鲤立牌（souri，传奇）。
 *
 * <h2>主动「把酒言欢」</h2>
 * 在准星指定的地块上方放置一个【葫芦饮】；若自身已获得【金鲤化龙】，改放【仙酿】。
 * 并使自身 +1 层【反击】。施放成功后立即开始冷却。
 *
 * <h2>被动「不醉不归」</h2>
 * <ul>
 *   <li>10 秒反击状态**成功激活**时 +1 层【金鳞】（反击命中本身不再增加）；</li>
 *   <li>任意角色拾取【葫芦饮】/【仙酿】后，佩戴者 +1 层【反击】。</li>
 * </ul>
 *
 * <h2>联动「留给你的」</h2>
 * 拾取者佩戴蛟龙立牌时：拾取葫芦饮 +1 层蛟龙觉醒，拾取仙酿 +2 层蛟龙觉醒
 * （见 {@link SouriSignManager#onDrinkPicked}）。
 *
 * <h2>26.1.2 平台适配（本线）</h2>
 * <ul>
 *   <li>{@code BaseSignItem#handleUse} 在本线返回 {@link InteractionResult}（1.21.1 为
 *       {@code InteractionResultHolder<ItemStack>}）；</li>
 *   <li>2026-11-11 已补 {@code SignEntitySkills} 与基类 {@code activateForEntity}；
 *       非玩家 owner 走本类覆写（前方放饮品；玩家分支额外记反击）。</li>
 * </ul>
 */
public class SouriSignItem extends BaseSignItem {

    public static final String SIGN_ID = SouriSignManager.SIGN_ID;


    /** 放置射程（格） */
    public static final double PLACE_RANGE = 8.0D;

    static {
        com.merlinkitsune.starengine.target.TargetSelectionRegistry.register(
                new com.merlinkitsune.starengine.target.TargetSelectionAction() {
                    @Override
                    public String id() {
                        return com.merlinkitsune.astral_dice.target.GroundTargetActions.SOURI_ACTION;
                    }

                    @Override
                    public com.merlinkitsune.starengine.api.target.TargetType targetType() {
                        return com.merlinkitsune.starengine.api.target.TargetType.LIVING;
                    }

                    @Override
                    public double radius() {
                        return PLACE_RANGE;
                    }

                    @Override
                    public void apply(net.minecraft.server.level.ServerPlayer player, LivingEntity target) {
                        // 地面选点技能走 confirmGroundPlace，此处仅占位满足注册契约。
                    }
                });
    }

    @Override
    protected String selectorActionId() {
        return com.merlinkitsune.astral_dice.target.GroundTargetActions.SOURI_ACTION;
    }

    /** 两段式地面选点确认（R2）：校验并放置葫芦饮/仙酿。 */
    public static boolean confirmGroundPlace(net.minecraft.server.level.ServerPlayer player, BlockPos target) {
        if (player == null || target == null || player.level().isClientSide() || !isEquipped(player)) return false;
        Level level = player.level();
        if (!level.isLoaded(target) || !level.getBlockState(target).canBeReplaced()) {
            sendSignActionBarColored(player, SignActionBar.DENY_COLOR, "msg.astral_dice.souri_no_ground");
            return false;
        }
        double distSq = player.distanceToSqr(target.getX() + 0.5D, target.getY() + 0.5D, target.getZ() + 0.5D);
        if (distSq > PLACE_RANGE * PLACE_RANGE + 1.0D) {
            sendSignActionBarColored(player, SignActionBar.DENY_COLOR, "msg.astral_dice.souri_no_ground");
            return false;
        }
        boolean dragon = hasDragon(player);
        SouriDrinkEntity drink = new SouriDrinkEntity(level, player.getUUID(),
                dragon ? SouriDrinkEntity.Variant.BREW : SouriDrinkEntity.Variant.GOURD);
        drink.setPos(target.getX() + 0.5D, target.getY() + 0.25D, target.getZ() + 0.5D);
        Attempt.begin(player, "carp").forTicks(2);
        level.addFreshEntity(drink);
        CounterStateManager.grant(player, 1);
        recordActiveCooldown(player, SIGN_ID);
        com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem.onActiveSkillUsed(player);
        sendSignActionBar(player, dragon
                ? "msg.astral_dice.souri_place_brew"
                : "msg.astral_dice.souri_place_gourd");
        return true;
    }

    public SouriSignItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        return SignEquipCheck.isEquipped(player, ModItems.SOURI_SIGN.get());
    }

    /** 是否已获得【金鲤化龙】 */
    public static boolean hasDragon(Player player) {
        return player != null && player.hasEffect(ModEffects.SOURI_DRAGON);
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;
        BlockPos target = resolvePlacePos(player);
        if (target == null) {
            sendSignActionBarColored(player, SignActionBar.DENY_COLOR, "msg.astral_dice.souri_no_ground");
            return InteractionResult.FAIL;
        }
        boolean dragon = hasDragon(player);
        SouriDrinkEntity drink = new SouriDrinkEntity(level, player.getUUID(),
                dragon ? SouriDrinkEntity.Variant.BREW : SouriDrinkEntity.Variant.GOURD);
        drink.setPos(target.getX() + 0.5D, target.getY() + 0.25D, target.getZ() + 0.5D);
        Attempt.begin(player, "carp").forTicks(2);
        level.addFreshEntity(drink);

        CounterStateManager.grant(player, 1);
        sendSignActionBar(player, dragon
                ? "msg.astral_dice.souri_place_brew"
                : "msg.astral_dice.souri_place_gourd");
        return InteractionResult.SUCCESS;
    }

    /** 准星命中方块的上表面；命中液体/空气或目标不可替换 ⇒ null。 */
    private static BlockPos resolvePlacePos(Player player) {
        HitResult hit = player.pick(PLACE_RANGE, 0.0F, false);
        if (!(hit instanceof BlockHitResult blockHit) || hit.getType() != HitResult.Type.BLOCK) return null;
        BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
        if (!player.level().getBlockState(pos).canBeReplaced()) return null;
        return pos;
    }

    @Override
    protected void onCurioTick(top.theillusivec4.curios.api.SlotContext slotContext, ItemStack stack) {
        var actor = slotContext.entity();
        if ("stand".equals(slotContext.identifier()) && !slotContext.cosmetic() && actor.tickCount % 20 == 0)
            SouriSignManager.resync(actor);
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        SouriSignManager.clearAll(player);
    }

    /** 2026-11-11 P1 补齐：在自身前方放置饮品并获得 1 层反击（玩家 owner 仍走玩家分支）。 */
    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        if (owner == null || owner.level().isClientSide()) return false;
        return placeDrink(owner, null);
    }

    boolean placeDrink(net.minecraft.world.entity.LivingEntity owner, net.minecraft.core.BlockPos placement) {
        boolean dragon = owner.hasEffect(ModEffects.SOURI_DRAGON);
        com.merlinkitsune.astral_dice.entity.SouriDrinkEntity drink =
                new com.merlinkitsune.astral_dice.entity.SouriDrinkEntity(owner.level(), owner.getUUID(), dragon
                        ? com.merlinkitsune.astral_dice.entity.SouriDrinkEntity.Variant.BREW
                        : com.merlinkitsune.astral_dice.entity.SouriDrinkEntity.Variant.GOURD);
        if (placement != null) {
            drink.setPos(placement.getX() + 0.5D, placement.getY() + 0.25D, placement.getZ() + 0.5D);
        } else {
            drink.setPos(owner.getX() + owner.getLookAngle().x * 1.5D, owner.getY() + 0.25D,
                    owner.getZ() + owner.getLookAngle().z * 1.5D);
        }
        if (!owner.level().addFreshEntity(drink)) return false;
        CounterStateManager.grantEntity(owner, 1);
        return true;
    }
}
