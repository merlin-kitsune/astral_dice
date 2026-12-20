package com.merlinkitsune.astral_dice.command;

import com.merlinkitsune.astral_dice.shop.ChipResearch;
import com.mojang.brigadier.builder.LiteralArgumentBuilder;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.EntityArgument;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;

import java.util.Collection;
import java.util.StringJoiner;

final class ChipResearchCommand {
    private ChipResearchCommand() {}

    static LiteralArgumentBuilder<CommandSourceStack> build() {
        return Commands.literal("research")
                .then(Commands.literal("query")
                        .then(Commands.argument("targets", EntityArgument.players())
                                .executes(ctx -> query(ctx.getSource(), EntityArgument.getPlayers(ctx, "targets")))))
                .then(edit("grant", true))
                .then(edit("revoke", false));
    }

    private static LiteralArgumentBuilder<CommandSourceStack> edit(String name, boolean grant) {
        var targets = Commands.argument("targets", EntityArgument.players());
        for (ChipResearch topic : ChipResearch.values()) {
            targets.then(Commands.literal(topic.id()).executes(ctx -> update(ctx.getSource(),
                    EntityArgument.getPlayers(ctx, "targets"), topic, grant)));
        }
        targets.then(Commands.literal("all").executes(ctx -> update(ctx.getSource(),
                EntityArgument.getPlayers(ctx, "targets"), null, grant)));
        return Commands.literal(name).then(targets);
    }

    private static int query(CommandSourceStack source, Collection<ServerPlayer> players) {
        for (ServerPlayer player : players) {
            StringJoiner bits = new StringJoiner(", ");
            for (ChipResearch topic : ChipResearch.values()) {
                bits.add(topic.id() + "=" + (topic.unlocked(player) ? 1 : 0));
            }
            source.sendSuccess(() -> Component.translatable("command.astral_dice.research.query",
                    player.getDisplayName(), bits.toString()), false);
        }
        return players.size();
    }

    private static int update(CommandSourceStack source, Collection<ServerPlayer> players,
                              ChipResearch topic, boolean grant) {
        int count = 0;
        for (ServerPlayer player : players) {
            boolean changed = topic == null ? ChipResearch.setAll(player, grant)
                    : grant ? topic.grant(player) : topic.revoke(player);
            if (changed) count++;
        }
        int changedCount = count;
        String key = grant ? "command.astral_dice.research.grant" : "command.astral_dice.research.revoke";
        source.sendSuccess(() -> Component.translatable(key, topic == null ? "all" : topic.id(), changedCount), true);
        return count;
    }
}
