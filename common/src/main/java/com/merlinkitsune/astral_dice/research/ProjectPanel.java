package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.item.PartyTerminalItem;
import com.merlinkitsune.astral_dice.screen.PartyTerminalMenu;
import com.merlinkitsune.starengine.api.astral.ResearchAccess;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Action;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Request;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Result;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.*;

import net.minecraft.server.level.ServerPlayer;

import java.util.ArrayList;
import java.util.concurrent.atomic.AtomicLong;

import static com.merlinkitsune.astral_dice.research.ProjectProtocol.*;

/** The server owns the selection. Old clicks cannot act on the next project or replay a confirmation. */
public final class ProjectPanel {
    private static final AtomicLong REVISIONS = new AtomicLong();
    private final PartyTerminalMenu menu;
    private int index, task;
    private View sent;
    private boolean confirming;
    private long nextPoll;

    public ProjectPanel(PartyTerminalMenu menu) { this.menu = menu; }

    public void invalidate() {
        confirming = false;
        sent = null;
    }

    private boolean available(ServerPlayer player) {
        return !AddonResearch.INSTANCE.projects().isEmpty() && player.containerMenu == menu
                && ResearchService.online(player) && menu.stillValid(player) && player == menu.inventory.player
                && PartyTerminalItem.flash(menu.held()).isEmpty() && ProjectWire.available(player);
    }

    public void poll(ServerPlayer player) {
        if (AddonResearch.INSTANCE.projects().isEmpty()) return;
        if (!available(player)) {
            invalidate();
            return;
        }
        long now = player.level().getGameTime();
        if (sent != null && nextPoll > now) return;
        nextPoll = now + 5;
        send(player, Result.OK, false);
    }

    private void send(ServerPlayer player, Result result, boolean force) {
        var page = snapshot(player);
        if (!force && sent != null && sent.page().equals(page)) return;
        sent = new View(menu.containerId, REVISIONS.incrementAndGet(), page, confirming, result);
        ProjectWire.send(player, sent);
    }

    public void handle(ServerPlayer player, Order order, ResearchAccess.Session session) {
        if (session == null || !available(player) || sent == null || order.revision() != sent.revision()
                || order.menu() != menu.containerId) return;
        var project = AddonResearch.INSTANCE.projects().get(index);
        boolean confirmed = confirming;
        invalidate();
        Result result = Result.OK;
        switch (order.action()) {
            case PREVIOUS_PROJECT, NEXT_PROJECT -> {
                int delta = order.action() == ProjectProtocol.Action.NEXT_PROJECT ? 1 : -1;
                index = Math.floorMod(index + delta, AddonResearch.INSTANCE.projects().size());
                task = 0;
            }
            case PREVIOUS_TASK, NEXT_TASK -> {
                int delta = order.action() == ProjectProtocol.Action.NEXT_TASK ? 1 : -1;
                task = Math.floorMod(task + delta, project.tasks().size());
            }
            case ACCEPT -> result = session.perform(new Request(Action.ACCEPT, project.id()));
            case SUBMIT -> result = session.perform(new Request(Action.SUBMIT, project.id(), task));
            case REQUEST -> {
                result = session.perform(new Request(Action.REQUEST, project.id()));
                confirming = result.success();
            }
            case CONFIRM -> result = confirmed ? session.perform(new Request(Action.CONFIRM, project.id()))
                    : Result.CONFIRMATION_REQUIRED;
            case CANCEL -> { }
        }
        if (available(player)) send(player, result, true);
    }

    private Page snapshot(ServerPlayer player) {
        var catalog = AddonResearch.INSTANCE.projects();
        var project = catalog.get(index);
        var state = ResearchJournal.of(player).addons().state(project);
        var step = project.tasks().get(task);
        var progress = state.tasks().get(task);
        var costs = new ArrayList<Cost>();
        for (var material : step.costs()) {
            costs.add(new Cost(material.item().getDescriptionId(),
                    ResearchInventory.count(player.getInventory(), menu.held(), material), material.count()));
        }
        var needed = new ArrayList<String>();
        for (int i = 0; i < project.tasks().size(); i++) {
            if (step.prerequisites().contains(project.tasks().get(i).id()) && !state.tasks().get(i).complete())
                needed.add(project.tasks().get(i).nameKey());
        }
        return new Page(index, catalog.size(), project.nameKey(), project.descriptionKey(), state.accepted(),
                state.claimed(), state.ready(), (int) state.tasks().stream().filter(Progress::complete).count(),
                task, project.tasks().size(), step.nameKey(), step.descriptionKey(), progress.count(), progress.goal(),
                progress.available(), progress.complete(), needed, costs,
                project.rewards().stream().map(Reward::nameKey).toList());
    }
}
