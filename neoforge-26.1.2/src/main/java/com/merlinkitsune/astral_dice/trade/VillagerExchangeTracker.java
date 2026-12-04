package com.merlinkitsune.astral_dice.trade;

import net.minecraft.world.item.trading.VillagerTrade;

public interface VillagerExchangeTracker {
    void astralDice$recordGeneratedExchange(VillagerTrade trade);
}
