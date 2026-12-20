package com.merlinkitsune.astral_dice.mixin.trade;

import com.merlinkitsune.astral_dice.world.RetiredTraders;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.monster.ZombieVillager;
import net.minecraft.world.entity.npc.Villager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Villager.class, ZombieVillager.class})
public abstract class RetiredVillagerSaveMixin {

    @Inject(method = "readAdditionalSaveData", at = @At("HEAD"))
    private void astralDice$removeRetiredTrades(CompoundTag tag, CallbackInfo callback) {
        CompoundTag villagerData = tag.getCompound("VillagerData");
        if (!RetiredTraders.isRetiredProfession(villagerData.getString("profession"))) {
            return;
        }

        villagerData.putString("profession", "minecraft:none");
        villagerData.putInt("level", 1);
        tag.remove("Offers");
        tag.remove("Xp");
        CompoundTag memories = tag.getCompound("Brain").getCompound("memories");
        memories.remove("minecraft:job_site");
        memories.remove("minecraft:potential_job_site");
    }
}
