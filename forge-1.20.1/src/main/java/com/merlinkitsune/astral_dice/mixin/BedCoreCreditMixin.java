package com.merlinkitsune.astral_dice.mixin;

import com.merlinkitsune.astral_dice.event.DiceKillLootHandler;
import com.merlinkitsune.astral_dice.loot.DiceKillCredit;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.ExplosionDamageCalculator;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BedBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.BlockHitResult;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(BedBlock.class)
abstract class BedCoreCreditMixin {
    @Redirect(method = "use", at = @At(value = "INVOKE",
            target = "Lnet/minecraft/world/level/Level;explode(Lnet/minecraft/world/entity/Entity;"
                    + "Lnet/minecraft/world/damagesource/DamageSource;Lnet/minecraft/world/level/ExplosionDamageCalculator;"
                    + "Lnet/minecraft/world/phys/Vec3;FZLnet/minecraft/world/level/Level$ExplosionInteraction;)Lnet/minecraft/world/level/Explosion;"))
    private Explosion astralDice$creditBed(Level level, Entity source, DamageSource damage, ExplosionDamageCalculator calculator,
                                       Vec3 position, float radius, boolean fire, Level.ExplosionInteraction interaction,
                                       BlockState clickedState, Level clickedLevel, BlockPos clickedPos, Player player,
                                       InteractionHand hand, BlockHitResult hit) {
        return DiceKillCredit.withBlockExplosion(DiceKillLootHandler.equippedCredit(player), damage, () ->
                level.explode(source, damage, calculator, position, radius, fire, interaction));
    }
}
