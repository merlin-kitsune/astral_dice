package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.damage.DamageRuleRegistry;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

final class DamageNumberRecipient {
    private DamageNumberRecipient() {}

    private static LivingEntity attacker(DamageSource source) {
        if (source.getEntity() instanceof LivingEntity actor) return actor;
        return source.getDirectEntity() instanceof LivingEntity direct ? direct : null;
    }

    /** Only registered companions get this fallback, after explicit tags and native damage types. */
    static boolean companionAttack(DamageSource source) {
        LivingEntity actor = attacker(source);
        if (actor == null || actor instanceof Player || ActorAuthority.owner(actor) == null) return false;
        return switch (DamageRuleRegistry.sourceCategory(source)) {
            case MELEE, DICE_MELEE, RANGED, GUN -> true;
            default -> false;
        };
    }

    /** A companion's hit belongs only to its live owner in the hit dimension. */
    static ServerPlayer resolve(LivingEntity target, DamageSource source, ServerLevel hitLevel) {
        LivingEntity actor = attacker(source);
        if (actor == null || actor == target || actor.level() != hitLevel) return null;
        ServerPlayer player = actor instanceof ServerPlayer direct ? direct : ActorAuthority.owner(actor);
        if (player == null || player == target || player.level() != hitLevel) {
            return null;
        }
        // 全体事件可能命中攻击者追踪范围外的玩家。
        if (target instanceof ServerPlayer victim && source.is(ModDamageTypes.UNREDUCIBLE_DAMAGE)
                && !hitLevel.getChunkSource().chunkMap.getPlayers(victim.chunkPosition(), false).contains(player)) {
            return null;
        }
        return player;
    }
}
