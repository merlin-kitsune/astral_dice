package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.event.DiceKillLootHandler;
import com.merlinkitsune.astral_dice.loot.DiceKillCredit;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.RespawnAnchorBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(RespawnAnchorBlock.class)
abstract class AnchorCoreCreditMixin {
    @Shadow
    private void explode(BlockState state, ServerLevel level, BlockPos pos) {
        throw new AssertionError();
    }

    @Redirect(method = "useWithoutItem", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/block/RespawnAnchorBlock;explode(Lnet/minecraft/world/level/block/state/BlockState;"
                    + "Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/core/BlockPos;)V"))
    private void astralDice$creditAnchor(RespawnAnchorBlock anchor, BlockState state, ServerLevel level, BlockPos pos,
                                          BlockState clickedState, Level clickedLevel, BlockPos clickedPos, Player player,
                                          BlockHitResult hit) {
        DiceKillCredit.withBlockExplosion(DiceKillLootHandler.equippedCredit(player), null, () -> {
            this.explode(state, level, pos);
            return null;
        });
    }

    @ModifyArg(method = "explode", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/server/level/ServerLevel;explode(Lnet/minecraft/world/entity/Entity;"
                    + "Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;"
                    + "Lnet/minecraft/world/phys/Vec3;FZLnet/minecraft/world/level/Level$ExplosionInteraction;)V"),
            index = 1)
    private DamageSource astralDice$bindAnchorDamageSource(DamageSource source) {
        return DiceKillCredit.bindAnchorDamageSource(source);
    }
}
