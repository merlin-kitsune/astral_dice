package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.starengine.api.target.TargetType;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public final class GptSignItem extends AiTargetSignItem {
    public static final String SIGN_ID = "astral_dice:gpt_sign", ACTION_ID = "gpt_breath";
    public static final int RANGE = 24;

    public GptSignItem(Properties properties) {
        super(properties, SIGN_ID, ACTION_ID, RANGE, TargetType.ENEMY_OR_RIVAL, false);
    }

    @Override protected boolean eligible(Player player, LivingEntity target) { return hostile(player, target); }

    @Override protected boolean cast(ServerPlayer player, LivingEntity target, ItemStack stack) {
        DragonSkill.cast(player, target, stack);
        return true;
    }

    @Override protected void clearSignData(Player player, ItemStack stack) {
        super.clearSignData(player, stack);
        AiSignRuntime.unequipGpt(player);
    }

    @Override public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        AiSignRuntime.unequipGpt(holder);
    }
}
