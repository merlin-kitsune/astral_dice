package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.PartyTerminalItem;
import com.merlinkitsune.astral_dice.research.TerminalSession;
import com.merlinkitsune.astral_dice.research.ProjectProtocol;
import com.merlinkitsune.astral_dice.research.ProjectPanel;
import com.merlinkitsune.astral_dice.research.ProjectWire;
import com.merlinkitsune.astral_dice.research.ResearchFarm;
import com.merlinkitsune.starengine.api.astral.ResearchAccess;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Action;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Request;
import com.merlinkitsune.astral_dice.research.ResearchTopic;
import com.merlinkitsune.astral_dice.research.TerminalState;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;

import static com.merlinkitsune.astral_dice.research.ResearchTopic.ADVANCED;

public final class PartyTerminalMenu extends TerminalContainer {
    // 0..35 select an inventory slot. Other actions name the expected topic to reject stale clicks.
    public static final int EJECT = 36, ACCEPT = 41, SUBMIT = 46, CONFIRM = 51, READ = 56;
    public static final int SEEN = 76, RECORD = 81, RECEIVE = 84, SKIP = 85;
    // 86 was retired (market stop registration).
    public static final int REQUEST = 87;
    public final TerminalState state = new TerminalState();
    public final String world;
    public final Inventory inventory;
    private final InteractionHand hand;
    private final ItemStack terminal;
    private ResearchAccess.Session actions;
    private final ProjectPanel projects = new ProjectPanel(this);
    public ProjectProtocol.View projectView;
    public ProjectProtocol.Details terminalDetails;
    private ProjectProtocol.Details lastDetails;

    public PartyTerminalMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readEnum(InteractionHand.class), buf.readUtf());
    }

    public PartyTerminalMenu(int id, Inventory inventory, InteractionHand hand, String world) {
        super(id);
        this.inventory = inventory;
        this.hand = hand;
        this.world = world;
        this.terminal = held();
        if (inventory.player.level().isClientSide()) ProjectProtocol.bind(this);
        for (int i = 0; i < 36; i++) addSlot(new Slot(inventory, i, -10000, -10000));
        addSlot(new Slot(inventory, Inventory.SLOT_OFFHAND, -10000, -10000));
        addDataSlots(state);
        refresh();
    }

    public ItemStack held() {
        return inventory.player.getItemInHand(hand);
    }

    @Override
    public boolean stillValid(Player player) {
        return player == inventory.player && player.isAlive() && !player.isRemoved() && !player.isSpectator()
                && held().getCount() == 1 && held().is(ModItems.PARTY_TERMINAL.get())
                && (!(player instanceof ServerPlayer) || held() == terminal);
    }

    private void refresh() {
        if (inventory.player instanceof ServerPlayer server) {
            state.refresh(server, ResearchTopic.flashOf(PartyTerminalItem.flash(terminal)));
        }
    }

    @Override
    public void broadcastChanges() {
        refresh();
        super.broadcastChanges();
        if (inventory.player instanceof ServerPlayer server) {
            projects.poll(server);
            if (ProjectWire.availableDetails(server)) {
                ProjectProtocol.Details next = ResearchFarm.detailsSnapshot(
                        containerId, server, ResearchTopic.flashOf(PartyTerminalItem.flash(terminal)));
                if (!next.equals(lastDetails)) {
                    lastDetails = next;
                    ProjectWire.sendDetails(server, next);
                }
            }
        }
    }

    public void projectOrder(ServerPlayer player, ProjectProtocol.Order order) {
        if (inventory.player != player || player.containerMenu != this || !stillValid(player)) return;
        if (actions == null) actions = TerminalSession.open(player, hand).orElse(null);
        projects.handle(player, order, actions);
    }

    @Override
    public boolean clickMenuButton(Player player, int command) {
        if (!(player instanceof ServerPlayer server) || player.containerMenu != this
                || player.isSpectator() || !stillValid(player) || command < 0) return false;
        if (actions == null) actions = TerminalSession.open(server, hand).orElse(null);
        if (actions == null) return false;
        projects.invalidate();
        var result = actions.perform(decode(command));
        return switch (result) {
            case INVENTORY_FULL -> state.notifyResult(TerminalState.FULL);
            case MISSING_ITEMS, PREREQUISITE -> state.notifyResult(TerminalState.MISSING_ITEMS);
            default -> result.success();
        };
    }

    private Request decode(int command) {
        if (command < 36) {
            ResearchTopic next = ResearchTopic.flashOf(inventory.getItem(command));
            return next == null ? null : new Request(Action.INSTALL, next.id(), command);
        }
        return decodeButton(command);
    }

    /** Decode the protocol, never trust the client's topic, task or recording position. */
    static Request decodeButton(int command) {
        if (command >= RECORD && command < RECEIVE) return new Request(Action.RECORD, ADVANCED.id(), command - RECORD);
        if (command == RECEIVE || command == SKIP)
            return new Request(command == RECEIVE ? Action.RECEIVE : Action.SKIP, ADVANCED.id());
        for (var t : ResearchTopic.ALL) {
            int i = t.ordinal();
            if (command == EJECT + i) return new Request(Action.EJECT, t.id());
            if (command == ACCEPT + i) return new Request(Action.ACCEPT, t.id());
            if (command == SUBMIT + i) return new Request(Action.SUBMIT, t.id());
            if (command == REQUEST + i) return new Request(Action.REQUEST, t.id());
            if (command == CONFIRM + i) return new Request(Action.CONFIRM, t.id());
            if (command == SEEN + i) return new Request(Action.SEEN, t.id());
            int job = command - READ - i * 4;
            if (job >= 0 && job < t.jobs()) return new Request(Action.READ, t.id(), job);
        }
        return null;
    }
}
