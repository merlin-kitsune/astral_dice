package com.merlinkitsune.astral_dice.item;

import com.merlinkitsune.astral_dice.research.ResearchCombat;
import com.merlinkitsune.astral_dice.screen.PartyTerminalMenu;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.Level;

public final class PartyTerminalItem extends Item {
    public PartyTerminalItem(Properties properties) {
        super(properties.stacksTo(1));
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        if (player instanceof ServerPlayer server) {
            if (player.isShiftKeyDown()) {
                ResearchCombat.lockTarget(server);
            } else {
                String world = level.getServer().getWorldData().getLevelName();
                net.minecraftforge.network.NetworkHooks.openScreen(server, new SimpleMenuProvider(
                        (id, inventory, owner) -> new PartyTerminalMenu(id, inventory, hand, world),
                        Component.translatable("item.astral_dice.party_terminal")), buf -> {
                    buf.writeEnum(hand);
                    buf.writeUtf(world);
                });
            }
        }
        return InteractionResultHolder.sidedSuccess(player.getItemInHand(hand), level.isClientSide());
    }

    public static ItemStack flash(ItemStack terminal) {
        CompoundTag tag = terminal.getTag();
        return tag != null && tag.contains("astral_dice:flash")
                ? ItemStack.of(tag.getCompound("astral_dice:flash")) : ItemStack.EMPTY;
    }

    public static void store(ItemStack terminal, ItemStack flash, int model) {
        if (flash.isEmpty()) {
            terminal.removeTagKey("astral_dice:flash");
            terminal.removeTagKey("CustomModelData");
        } else {
            terminal.getOrCreateTag().put("astral_dice:flash", flash.save(new CompoundTag()));
            terminal.getOrCreateTag().putInt("CustomModelData", model);
        }
    }
}
