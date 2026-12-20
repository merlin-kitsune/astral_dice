package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.combat.ElectricShockDamage;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.combat.TeamTargets;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.event.RailgunStrikeScheduler;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.player.Player;
import top.theillusivec4.curios.api.CuriosApi;

/** A confirmed player attack can release a skill lightning strike around the victim. */
public class RailgunChipItem extends BaseChipItem {
    public static final int COOLDOWN_TICKS = 20 * 60;
    private static final float STRIKE_BASE = 5.0F;
    private static final float STRIKE_RATIO = 0.5F;

    public RailgunChipItem(Properties properties) {
        super(properties);
    }

    public static boolean isEquipped(net.minecraft.world.entity.LivingEntity player) {
        // 总闸门(骰子装备和卸除调整):未佩戴骰子 ⇒ 本件功能一律不生效(数值保留)
        if (player == null || !CurioSlotUtil.hasDiceEquipped(player)) return false;
        var curios = CuriosApi.getCuriosInventory(player);
        return curios.isPresent()
                && curios.get().findFirstCurio(s -> s.is(ModItems.RAILGUN_CHIP.get())).isPresent();
    }

    public static boolean isOnCooldown(Player player) {
        return player.level().getGameTime() < ModAttachments.getRailgunCooldownEnd(player);
    }

    public static void onAttackHit(LivingEntity target, DamageSource source, float damage) {
        if (!(damage > 0.0F) || !(source.getEntity() instanceof ServerPlayer attacker)
                || target == attacker || !(target.level() instanceof ServerLevel level)
                || isOnCooldown(attacker) || !isEquipped(attacker)) return;
        boolean attack = switch (DamageRuleRegistry.hitCategory(source, target)) {
            case DICE_MELEE, MELEE, RANGED, GUN, EXPLOSION, EXTERNAL_MAGIC -> true;
            case MAGIC -> source.is(ModDamageTypes.CARD_SPELL);
            default -> false;
        };
        if (!attack) return;
        if (!isStrikeTarget(attacker, target)
                && RadiusTargets.find(level, LivingEntity.class, target.position(), ElectricShockDamage.RADIUS,
                        victim -> victim.isAlive() && isStrikeTarget(attacker, victim)).isEmpty()) return;
        float strikeDamage = STRIKE_BASE + damage * STRIKE_RATIO;
        RailgunStrikeScheduler.schedule(level, target, attacker, RailgunStrikeScheduler.StrikeKind.RAILGUN,
                (world, center, cause, attemptedVictims) -> {
                    if (isOnCooldown(cause)) return ElectricShockDamage.Result.MISSED;
                    var result = ElectricShockDamage.strike(world, center,
                            ModDamageTypes.railgunLightning(world), strikeDamage,
                            victim -> isStrikeTarget(cause, victim), attemptedVictims, () -> {});
                    if (result.landed()) {
                        ModAttachments.setRailgunCooldownEnd(cause, world.getGameTime() + COOLDOWN_TICKS);
                    }
                    return result;
                });
    }

    private static boolean isStrikeTarget(ServerPlayer cause, LivingEntity victim) {
        if (!TeamTargets.isHostileTo(cause, victim)) return false;
        if (!(victim instanceof OwnableEntity ownable)) return true;
        var owner = ownable.getOwnerReference();
        return owner == null || !cause.getUUID().equals(owner.getUUID());
    }
}
