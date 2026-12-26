package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

import java.lang.ref.WeakReference;

/** 只为原版物品装饰提供进度，不向 ItemCooldowns 写入会拦截出牌的冷却。 */
public final class EffectCardCooldownDisplay {
    private EffectCardCooldownDisplay() {}

    private static WeakReference<Player> viewer = new WeakReference<>(null);
    private static int checkedTick, checkedPlays;
    private static long checkedEnd;
    private static boolean blocked;

    public static float progress(ItemStack stack, float vanilla) {
        if (stack.isEmpty() || (!(stack.getItem() instanceof BaseEffectCardItem) && !ModItems.isEffectCard(stack))) {
            return vanilla;
        }
        Player player = Minecraft.getInstance().player;
        if (player == null) return vanilla;
        long end = ModAttachments.getEffectCardCooldownEnd(player);
        long now = player.level().getGameTime();
        if (end <= now) return vanilla;

        // 冻结世界时间时玩家仍能换装备或连续出牌。按玩家刻复查额度，同刻出牌也立即失效。
        int plays = EffectCardPeriod.getPlayCount(player);
        if (viewer.get() != player || checkedTick != player.tickCount || checkedEnd != end || checkedPlays != plays) {
            if (viewer.get() != player) viewer = new WeakReference<>(player);
            checkedTick = player.tickCount;
            checkedPlays = plays;
            checkedEnd = end;
            blocked = EffectCardPeriod.isBlocked(player);
        }
        if (!blocked) return vanilla;
        long duration = ModAttachments.getEffectCardCooldownDuration(player);
        // 旧存档只有到期时刻，按基础时长显示剩余进度，不改写原计时。
        if (duration <= 0) duration = EffectCardPeriod.COOLDOWN_SECONDS * 20L;
        return Math.max(vanilla, Math.min(1.0F, (float) (end - now) / duration));
    }
}
