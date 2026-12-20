package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.PartyTerminalItem;
import com.merlinkitsune.astral_dice.research.ResearchJournal;
import com.merlinkitsune.astral_dice.research.PackResearch;
import com.merlinkitsune.astral_dice.research.ResearchTasks;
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
    private ResearchTopic confirmation;

    public PartyTerminalMenu(int id, Inventory inventory, FriendlyByteBuf buf) {
        this(id, inventory, buf.readEnum(InteractionHand.class), buf.readUtf());
    }

    public PartyTerminalMenu(int id, Inventory inventory, InteractionHand hand, String world) {
        super(id);
        this.inventory = inventory;
        this.hand = hand;
        this.world = world;
        this.terminal = held();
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
        return player == inventory.player && player.isAlive() && held().is(ModItems.PARTY_TERMINAL.get())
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
    }

    @Override
    public boolean clickMenuButton(Player player, int command) {
        if (!(player instanceof ServerPlayer server) || player.containerMenu != this
                || player.isSpectator() || !stillValid(player) || command < 0) return false;
        ItemStack old = PartyTerminalItem.flash(terminal);
        ResearchTopic topic = ResearchTopic.flashOf(old);
        ResearchTopic requested = confirmation;
        confirmation = null;
        if (command < 36) {
            ItemStack incoming = inventory.getItem(command);
            ResearchTopic next = ResearchTopic.flashOf(incoming);
            if (next == null || !PackResearch.terminalAllowed(next) || incoming.getCount() != 1 || !old.isEmpty() && topic == null) return false;
            PartyTerminalItem.store(terminal, incoming, next.ordinal() + 1);
            inventory.setItem(command, old);
            inventory.setChanged();
            return true;
        }

        ResearchJournal journal = ResearchJournal.of(server);
        if (command >= RECORD && command < RECEIVE) return PackResearch.terminalAllowed(ADVANCED) && journal.advanceRecording(command - RECORD);
        if (command == SKIP || command == RECEIVE && journal.recording() == 3) {
            if (!PackResearch.terminalAllowed(ADVANCED)) return false;
            boolean wasUnlocked = ADVANCED.permission.unlocked(server);
            if (!journal.receiveRecording()) return false;
            PackResearch.completed(server, ADVANCED, wasUnlocked);
            return true;
        }
        if (topic == null) return false;
        int index = topic.ordinal();
        if (command == EJECT + index) {
            int slot = inventory.getFreeSlot();
            if (slot < 0) return state.notifyResult(TerminalState.FULL);
            PartyTerminalItem.store(terminal, ItemStack.EMPTY, 0);
            inventory.setItem(slot, old);
            inventory.setChanged();
            return true;
        }
        if (!PackResearch.terminalAllowed(topic) || topic.permission.unlocked(server) || journal.archived(topic) || topic == ADVANCED && journal.pending()) {
            return false;
        }
        if (command == SEEN + index) {
            journal.markSeen(topic);
            return true;
        }
        if (command == ACCEPT + index) {
            if (!journal.accept(topic)) return false;
            journal.markSeen(topic);
            ResearchTasks.checkLicenses(server);
            return true;
        }
        ResearchJournal.Project project = journal.project(topic);
        if (project == null) return false;
        int job = command - READ - index * 4;
        if (job >= 0 && job < topic.jobs() && project.done(job)) {
            project.read(job);
            return true;
        }
        if (command == SUBMIT + index) {
            return ResearchTasks.submit(server, topic) || state.notifyResult(TerminalState.MISSING_ITEMS);
        }
        if (command == REQUEST + index && project.complete()) {
            confirmation = topic;
            return true;
        }
        if (command != CONFIRM + index || requested != topic || !journal.confirm(topic)) return false;
        PartyTerminalItem.store(terminal, ItemStack.EMPTY, 0);
        inventory.setChanged();
        if (topic != ADVANCED) PackResearch.completed(server, topic, false);
        return true;
    }
}
