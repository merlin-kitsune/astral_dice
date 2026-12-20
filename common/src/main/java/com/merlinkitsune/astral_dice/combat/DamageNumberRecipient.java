package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

final class DamageNumberRecipient {
    private DamageNumberRecipient() {}

    /** 仅向伤害来源玩家展示对其他目标造成的伤害。 */
    static ServerPlayer resolve(LivingEntity target, DamageSource source, ServerLevel hitLevel) {
        var attacker = source.getEntity() instanceof Player owner ? owner : source.getDirectEntity();
        if (!(attacker instanceof ServerPlayer player) || player == target || player.level() != hitLevel) {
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
