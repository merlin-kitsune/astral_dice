package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.block.ModBlocks;
import com.merlinkitsune.astral_dice.entity.ModEntityTypes;
import com.merlinkitsune.astral_dice.entity.SykeTentacleEntity;
import com.merlinkitsune.astral_dice.item.AbyssMarkManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import top.theillusivec4.curios.api.SlotContext;

/**
 * 魔渊幼体立牌（sykes，传奇）。
 *
 * <p><b>主动「魔域转化」</b>：对着方块右键，在准星指向的相邻格放置一根 {@link SykeTentacleEntity}
 * （同时占格：放下 {@code abyss_tentacle_collision} 隐形方块），触须周围半径 2.5 格内的区域即「魔渊区域」，
 * 任何进入的敌对目标都会被触须主动攻击。
 *
 * <p><b>被动「触须深渊」</b>：进入「魔渊区域」的敌对目标立即获得 1 层「渊蚀印记」，此后每次被
 * 「魔渊触须」命中再 +1 层（2:00，上限 20 层）；每层使目标受到魔渊幼体与魔渊触须的伤害 +1。
 * 场上每有 1 个由佩戴者施加且仍存活的目标，佩戴者攻击力 +1；印记绑定施印者直到目标被击杀。
 *
 * <p><b>附带的自身抗性</b>（用户裁决 m12998）：无法触发幽匿感测体 / 尖啸体（振动源被静音，
 * 见 {@code mixin/sculk/*}）、不会被尖啸体施加黑暗、受到来自监守者的伤害 -50%。
 *
 * <p><b>26.1.2 平台差异</b>（本线实读源码 jar）：{@code BaseSignItem#handleUse} 返回
 * {@link InteractionResult}（不是 1.21.1 的 {@code InteractionResultHolder}）；
 * Curios 侧统一用 {@code findFirstCurio} 判佩戴；效果比较走 {@code Holder#value()}。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class SykesSignItem extends BaseSignItem {

    public static final String SIGN_ID = AstralDiceMod.MODID + ":sykes_sign";

    /** 主动施放距离（格）。 */
    private static final int PLACE_RANGE = 12;

    public SykesSignItem(Properties properties) {
        super(properties);
    }

    public static boolean wearsSign(Player player) {
        return SignEquipCheck.isEquipped(player, ModItems.SYKES_SIGN.get());
    }

    /** 供振动拦截 mixin 使用：该实体的振动不应触发幽匿感测体 / 尖啸体。 */
    public static boolean isSilencedVibrationSource(Entity entity) {
        return entity instanceof Player player && wearsSign(player);
    }

    @Override
    protected InteractionResult handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide()) return InteractionResult.SUCCESS;

        if (!(player.pick(PLACE_RANGE, 0.0F, false) instanceof BlockHitResult hit)) {
            sendSignActionBarColored(player, SignActionBar.DENY_COLOR, "msg.astral_dice.abyss_no_ground");
            return InteractionResult.FAIL;
        }
        BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
        BlockState target = level.getBlockState(pos);
        if (!target.canBeReplaced()) {
            sendSignActionBarColored(player, SignActionBar.DENY_COLOR, "msg.astral_dice.abyss_no_ground");
            return InteractionResult.FAIL;
        }
        BlockPos below = pos.below();
        if (!level.getBlockState(below).isFaceSturdy(level, below, Direction.UP)) {
            sendSignActionBarColored(player, SignActionBar.DENY_COLOR, "msg.astral_dice.abyss_no_ground");
            return InteractionResult.FAIL;
        }
        if (player.distanceToSqr(pos.getX() + 0.5D, pos.getY() + 0.5D, pos.getZ() + 0.5D)
                > (double) (PLACE_RANGE * PLACE_RANGE)) {
            sendSignActionBarColored(player, SignActionBar.DENY_COLOR, "msg.astral_dice.abyss_no_ground");
            return InteractionResult.FAIL;
        }

        SykeTentacleEntity tentacle = ModEntityTypes.SYKE_TENTACLE.get().create(level, net.minecraft.world.entity.EntitySpawnReason.COMMAND);
        if (tentacle == null) {
            return InteractionResult.FAIL;
        }
        tentacle.bindTo(pos, player.getUUID(),
                SignSkillUpgrade.SYKES_TENTACLE_TICKS.value(stack, SykeTentacleEntity.ATTACK_INTERVAL_TICKS),
                SignSkillUpgrade.SYKES_AGGRO_RADIUS.value(stack, (int) SykeTentacleEntity.AGGRO_RADIUS));
        level.setBlockAndUpdate(pos, ModBlocks.ABYSS_TENTACLE_COLLISION.get().defaultBlockState());
        level.addFreshEntity(tentacle);

        level.playSound(null, pos, net.minecraft.sounds.SoundEvents.SCULK_CATALYST_BLOOM,
                net.minecraft.sounds.SoundSource.BLOCKS, 1.0F, 0.8F);
        sendSignActionBar(player, "msg.astral_dice.abyss_summoned");
        return InteractionResult.CONSUME;
    }

    /** 监守者的伤害减半，沿用同一次命中的受击方倍率。 */
    public static double wardenDamageFactor(LivingEntity victim, net.minecraft.world.damagesource.DamageSource source) {
        return source.getEntity() instanceof Warden && victim instanceof Player player && wearsSign(player) ? 0.5D : 1.0D;
    }

    /**
     * 状态下发闸门（{@code LivingEntity#addEffect} 走本事件）：魔渊触须一律不吃任何状态效果；
     * 佩戴者不吃尖啸体的黑暗。
     */
    private static final ThreadLocal<Boolean> SHRIEKER_DARKNESS = new ThreadLocal<>();

    public static void applyShriekerDarkness(ServerLevel level, net.minecraft.world.phys.Vec3 position,
                                               Entity source, int radius) {
        Boolean previous = SHRIEKER_DARKNESS.get();
        SHRIEKER_DARKNESS.set(true);
        try {
            Warden.applyDarknessAround(level, position, source, radius);
        } finally {
            if (previous == null) SHRIEKER_DARKNESS.remove();
            else SHRIEKER_DARKNESS.set(previous);
        }
    }

    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        if (event.getEntity() instanceof SykeTentacleEntity) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
            return;
        }
        MobEffectInstance instance = event.getEffectInstance();
        if (instance == null) return;
        if (instance.getEffect().value() != MobEffects.DARKNESS.value()) return;
        if (Boolean.TRUE.equals(SHRIEKER_DARKNESS.get()) && event.getEntity() instanceof Player player && wearsSign(player)) {
            event.setResult(MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @Override
    public void curioTick(SlotContext slotContext, ItemStack stack) {
        super.curioTick(slotContext, stack);
        if (!(slotContext.entity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (!wearsSign(player)) {
            AbyssMarkManager.clearOwnerBonus(player);
        super.clearSignData(player, stack);
            return;
        }
        if (player.tickCount % 20 == 0) {
            AbyssMarkManager.refreshAttackBonus(player);
        }
    }

    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        AbyssMarkManager.clearOwnerBonus(player);
        super.clearSignData(player, stack);
    }


    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        return com.merlinkitsune.astral_dice.item.sign.SignEntitySkills.deny("sykes", owner, "needs_player_aim");
    }
}
