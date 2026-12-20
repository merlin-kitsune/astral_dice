package com.merlinkitsune.astral_dice.mixin.trade;

import com.merlinkitsune.astral_dice.world.RetiredTraders;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.monster.zombie.ZombieVillager;
import net.minecraft.world.entity.npc.villager.Villager;
import net.minecraft.world.entity.npc.villager.VillagerProfession;
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.storage.ValueInput;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Villager.class, ZombieVillager.class})
public abstract class RetiredVillagerSaveMixin {

    @Inject(method = "readAdditionalSaveData", at = @At("RETURN"))
    private void astralDice$removeRetiredTrades(ValueInput input, CallbackInfo callback) {
        if (input.child("VillagerData")
                .flatMap(data -> data.getString("profession"))
                .filter(RetiredTraders::isRetiredProfession)
                .isEmpty()) {
            return;
        }

        Object entity = this;
        if (entity instanceof Villager villager) {
            villager.setVillagerData(villager.getVillagerData()
                    .withProfession(villager.registryAccess(), VillagerProfession.NONE).withLevel(1));
            villager.setOffers(new MerchantOffers());
            villager.setVillagerXp(0);
            villager.getBrain().eraseMemory(MemoryModuleType.JOB_SITE);
            villager.getBrain().eraseMemory(MemoryModuleType.POTENTIAL_JOB_SITE);
        } else if (entity instanceof ZombieVillager zombie) {
            zombie.setVillagerData(zombie.getVillagerData()
                    .withProfession(zombie.registryAccess(), VillagerProfession.NONE).withLevel(1));
            zombie.setTradeOffers(new MerchantOffers());
            zombie.setVillagerXp(0);
        }
    }
}
