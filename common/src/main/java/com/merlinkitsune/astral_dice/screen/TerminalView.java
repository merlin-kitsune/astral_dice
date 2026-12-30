package com.merlinkitsune.astral_dice.screen;

import com.merlinkitsune.astral_dice.research.ResearchTasks;
import com.merlinkitsune.astral_dice.research.ProjectProtocol;
import com.merlinkitsune.astral_dice.research.ProjectProtocol.Action;
import com.merlinkitsune.astral_dice.research.ResearchTopic;
import com.merlinkitsune.astral_dice.research.TerminalState;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

import static com.merlinkitsune.astral_dice.research.ResearchTopic.*;
import static com.merlinkitsune.astral_dice.screen.TerminalLayout.*;

final class TerminalView {
    interface Canvas {
        void command(int command);
        void project(com.merlinkitsune.astral_dice.research.ProjectProtocol.Order order);
        void onClose();
        void image(String name, int x, int y, int u, int v, int width, int height, int tw, int th);
        void fill(int x, int y, int width, int height, int color);
        int measure(String text);
        void text(String text, int x, int y, int width, int color, boolean center);
        void item(ItemStack stack, int x, int y, int size, boolean count);
    }

    private enum Mode { EMPTY, OFFER, TASKS, DELIVER, CONFIRM, ARCHIVE, STORY }
    private enum Stage { OPEN, REPLY, END }
    private record Line(Stage stage, int index) {}
    private record Control(int x, int y, int w, int h, Runnable action) {}

    private static final int WHITE = 0xffffffff, DARK = 0xff191e2c;
    private static final int BLUE = 0xff0d257e, GRAY = 0xffc7c7c7, BLACK = 0xff000000;
    private static final int SELF_YELLOW = 0xffffff55;
    private static final int[] COLORS = {0xffffce53, 0xff4bf5bd, 0xffff8582, 0xff62dcfa, 0xfffba2ff};
    private static final int[] INKS = {0xff824500, 0xff006343, 0xffa41c1e, 0xff005e8a, 0xff722b8e};
    private final PartyTerminalMenu menu;
    private final TerminalState state;
    private final Canvas g;
    private final List<ItemStack> archiveIcons = ResearchTopic.ALL.stream()
            .map(entry -> entry.flash.get().getDefaultInstance()).toList();
    private final List<Control> controls = new ArrayList<>();
    private final List<Line> lines = new ArrayList<>();
    private final int[] acknowledged = new int[5];
    private boolean showProjects;
    private int projectTab, projectPage;
    private long paymentRevision = -1, displayedRevision = -1;
    private ResearchTopic installed;
    private ResearchTopic topic;
    private ResearchTopic closing;
    private Mode mode = Mode.EMPTY;
    private Mode returnTo;
    private boolean replay, instant;
    private int current, job, tab, page, returnPage;
    private int drag = -1, mx, my, feedback;
    private long lineStarted, noticeEnd;
    private String notice = "", previous = "";
    private List<String> wrapped = List.of();

    TerminalView(PartyTerminalMenu menu, Canvas canvas) {
        this.menu = menu;
        this.g = canvas;
        state = menu.state;
    }

    private String tr(String key, Object... args) {
        return Component.translatable("terminal.astral_dice." + key, args).getString();
    }

    private String info(String name) { return tr(topic.id() + "." + name); }
    private String title(int i) { return info("task." + i + ".name"); }
    private int tint() { return COLORS[topic.ordinal()]; }
    private int done() { return Integer.bitCount(state.done(topic)); }
    private boolean passed(int i) { return (state.done(topic) & (1 << i)) != 0; }

    private void select(int index) {
        job = index;
        tab = 0;
        page = 0;
        mode = Mode.TASKS;
    }

    private void enter(ResearchTopic next) {
        topic = next;
        page = tab = job = 0;
        drag = -1;
        if (next == null) {
            mode = Mode.EMPTY;
        } else if (next == ADVANCED && state.pending()) {
            ending();
        } else if (readOnly(next)) {
            mode = Mode.ARCHIVE;
        } else if (!state.accepted(next)) {
            if (state.seen(next)) mode = Mode.OFFER;
            else story(Stage.OPEN, 0, 4, Mode.OFFER);
        } else {
            select(0);
            for (int i = 0; i < next.jobs(); i++) {
                if (!passed(i)) { job = i; break; }
            }
        }
    }

    private boolean readOnly(ResearchTopic entry) {
        return state.archived(entry) || state.unlocked(entry) || state.paused(entry);
    }

    private void sync() {
        if (feedback != state.feedback()) {
            feedback = state.feedback();
            switch (feedback & 7) {
                case TerminalState.MISSING_ITEMS -> alert("missing");
                case TerminalState.FULL -> alert("full");
                default -> { }
            }
        }
        if (installed != state.installed()) {
            installed = state.installed();
            if (installed == null && closing != null && (state.archived(closing) || closing == ADVANCED && state.pending())) {
                topic = closing;
                ending();
            } else {
                enter(installed);
            }
            closing = null;
        }
        if (installed != null && !replay && topic == installed && (installed != ADVANCED || !state.pending())) {
            boolean readOnly = readOnly(installed);
            if (readOnly != (mode == Mode.ARCHIVE) || !readOnly && mode == Mode.TASKS && !state.accepted(topic)) {
                enter(installed);
            }
        }
        if (mode == Mode.OFFER && state.accepted(topic)) enter(topic);
        if (mode == Mode.DELIVER && passed(0)) select(0);
        if (mode != Mode.TASKS) return;
        int order = state.order(topic);
        int read = state.read(topic) | acknowledged[topic.ordinal()];
        while (order != 0) {
            int id = (order & 15) - 1;
            if ((read & (1 << id)) == 0) {
                story(Stage.REPLY, id, id + 1, Mode.TASKS);
                return;
            }
            order >>= 4;
        }
    }

    ItemStack draw(int x, int y) {
        mx = x;
        my = y;
        controls.clear();
        sync();
        g.image("frame", 0, 0, 0, 0, WIDTH, 184, WIDTH, 184);
        g.item(menu.held(), 6, 6, 16, false);
        g.text(Component.translatable("item.astral_dice.party_terminal").getString(), 26, 10, 179, WHITE, false);
        button(267, 5, 17, 17, "−", false, g::onClose);
        button(286, 5, 17, 17, "X", false, g::onClose);
        if (installed != null) {
            int i = installed.ordinal();
            g.image("drives", 308, 76, 9, portY(i), portWidth(i), 32, 99, 210);
            if (!listening()) control(308, 76, portWidth(i), 32, this::eject);
        }
        if (mode == Mode.EMPTY) {
            if (menu.projectView != null) {
                button(211, 5, 54, 17, tr(showProjects ? "archive" : "projects"), false, () -> {
                    if (menu.projectView.confirming()) g.project(menu.projectView.request(Action.CANCEL));
                    showProjects = !showProjects;
                    projectTab = projectPage = 0;
                    paymentRevision = -1;
                });
            }
            if (showProjects && menu.projectView != null) project(menu.projectView);
            else archiveList();
        } else {
            showProjects = false;
            header();
            g.image("emblem", 16, 59, 0, 0, 66, 50, 66, 50);
            g.image("logo", 16, 115, 0, 0, 66, 50, 66, 50);
            switch (mode) {
                case STORY -> dialogue();
                case OFFER -> offer();
                case TASKS -> tasks();
                case DELIVER, CONFIRM -> confirm();
                case ARCHIVE -> archive();
                default -> { }
            }
        }
        return inventory();
    }

    private String label(String key) { return Component.translatable(key).getString(); }

    private void project(ProjectProtocol.View view) {
        var p = view.page();
        if (view.revision() != displayedRevision) {
            displayedRevision = view.revision();
            switch (view.result()) {
                case INVENTORY_FULL -> alert("full");
                case LOCKED_REWARD -> alert("locked_reward");
                case MISSING_ITEMS -> alert("missing");
                case OK -> { }
                default -> alert("outdated");
            }
        }
        if (view.confirming()) projectTab = 2;
        boolean paying = paymentRevision == view.revision();
        boolean modal = paying || view.confirming();
        center(tr("projects"), 49, 31, 84, DARK);
        center(label(p.title()), 167, 31, 135, BLUE);
        center(tr("jobs", p.completed(), p.tasks()), 272, 31, 60, DARK);
        if (p.total() > 1 && !modal) {
            button(9, 51, 16, 16, "<", false, () -> navigate(view, Action.PREVIOUS_PROJECT));
            button(73, 51, 16, 16, ">", false, () -> navigate(view, Action.NEXT_PROJECT));
        }
        center((p.index() + 1) + " / " + p.total(), 49, 55, 43, DARK);
        String[] labels = {tr("brief"), tr("project_tasks"), tr("rewards")};
        for (int i = 0; i < labels.length; i++) {
            int selected = i;
            if (!modal) button(10, 75 + 23 * i, 78, 19, labels[i], selected == projectTab, () -> {
                projectTab = selected;
                projectPage = 0;
            });
            else center(labels[i], 49, 80 + 23 * i, 72, i == projectTab ? BLUE : DARK);
        }
        center(tr(p.claimed() ? "claimed" : p.ready() ? "ready" : p.accepted() ? "in_progress" : "available"),
                49, 155, 78, p.ready() || p.claimed() ? 0xff006343 : BLUE);

        var body = new ArrayList<String>();
        String heading = labels[projectTab];
        if (paying) {
            heading = tr("list");
            body.add(tr("spend_materials"));
        } else if (projectTab == 0) {
            body.add(label(p.description()));
        } else if (projectTab == 1) {
            heading = label(p.name());
            body.add(label(p.detail()));
            if (!p.prerequisites().isEmpty()) {
                body.add(tr("requires"));
                for (String key : p.prerequisites()) body.add("• " + label(key));
            }
        } else {
            for (String key : p.rewards()) body.add("• " + label(key));
        }
        if (projectTab == 1 && !p.costs().isEmpty() && !p.done()) {
            if (!paying) body.add(tr("list"));
            for (var cost : p.costs())
                body.add(label(cost.item()) + " " + cost.count() + "/" + cost.required());
        }
        g.fill(98, 49, 138, 15, BLUE);
        center(heading, 167, 52, 130, WHITE);
        var rows = TerminalLayout.wrap(String.join("\n", body), g::measure, 132);
        int pages = Math.max(1, (rows.size() + 7) / 8);
        projectPage = Math.min(projectPage, pages - 1);
        for (int i = 0; i < 8 && i + projectPage * 8 < rows.size(); i++)
            g.text(rows.get(i + projectPage * 8), 101, 68 + i * 11, 132, DARK, false);
        if (pages > 1) {
            button(101, 160, 17, 15, "<", false, () -> projectPage = Math.floorMod(projectPage - 1, pages));
            button(216, 160, 17, 15, ">", false, () -> projectPage = (projectPage + 1) % pages);
            center((projectPage + 1) + " / " + pages, 167, 164, 85, DARK);
        }
        if (modal) {
            center(tr(paying ? "list" : "rewards"), 272, 62, 57, BLUE);
            button(242, 93, 60, 19, tr(paying ? "submit" : "confirm_claim"), true, () -> {
                paymentRevision = -1;
                g.project(view.request(paying ? Action.SUBMIT : Action.CONFIRM));
            });
            button(242, 122, 60, 19, tr("cancel"), false, () -> {
                paymentRevision = -1;
                if (!paying) g.project(view.request(Action.CANCEL));
            });
            return;
        }
        if (projectTab == 1) {
            center((p.task() + 1) + " / " + p.tasks(), 272, 55, 55, BLUE);
            if (p.tasks() > 1) {
                button(243, 69, 26, 16, "<", false, () -> navigate(view, Action.PREVIOUS_TASK));
                button(275, 69, 26, 16, ">", false, () -> navigate(view, Action.NEXT_TASK));
            }
            if (p.goal() > 0) {
                center(p.progress() + "/" + p.goal(), 272, 95, 56, DARK);
                g.fill(245, 109, 54, 4, GRAY);
                g.fill(245, 109, Math.round(54F * p.progress() / p.goal()), 4, BLUE);
            }
            if (p.done()) center(tr("task_done"), 272, 124, 55, 0xff006343);
            else if (p.accepted() && !p.available()) center(tr("requires"), 272, 124, 55, DARK);
            else if (p.available() && p.progress() >= p.goal() && !p.costs().isEmpty()) {
                button(242, 120, 60, 18, tr("submit"), false, () -> {
                    if (p.costs().stream().anyMatch(cost -> cost.count() < cost.required())) alert("missing");
                    else {
                        paymentRevision = view.revision();
                        projectPage = 0;
                    }
                });
            }
        }
        if (!p.accepted()) button(242, 151, 60, 20, tr("accept"), true, () -> {
            projectTab = 1;
            projectPage = 0;
            g.project(view.request(Action.ACCEPT));
        });
        else if (p.ready()) button(242, 151, 60, 20, tr("claim"), true, () -> {
            projectTab = 2;
            projectPage = 0;
            g.project(view.request(Action.REQUEST));
        });
        else if (p.claimed()) center(tr("claimed"), 272, 156, 55, BLUE);
    }

    private void navigate(ProjectProtocol.View view, Action action) {
        projectPage = 0;
        if (action == Action.PREVIOUS_PROJECT || action == Action.NEXT_PROJECT) projectTab = 0;
        g.project(view.request(action));
    }

    private void header() {
        if (mode == Mode.TASKS || mode == Mode.OFFER || mode == Mode.ARCHIVE) {
            button(211, 5, 54, 17, tr("replay"), false, this::replay);
        }
        center(tr("study", info("school")), 49, 31, 84, INKS[topic.ordinal()]);
        center(info("title"), 167, 31, 135, DARK);
        String label = mode == Mode.STORY && replay ? tr("replay")
                : mode == Mode.ARCHIVE ? tr("archive") : tr("jobs", done(), topic.jobs());
        center(label, 272, 31, 60, DARK);
    }

    private void archiveList() {
        if (!state.hasArchive()) {
            center(tr("insert_flash"), 167, 108, 135, DARK);
            return;
        }
        int unlocked = 0;
        for (var entry : ResearchTopic.ALL) {
            if (state.unlocked(entry)) unlocked++;
        }
        center(tr("archive"), 49, 31, 84, DARK);
        center(tr("license") + "  " + unlocked + " / " + ResearchTopic.ALL.size(), 167, 31, 135, DARK);
        center(tr("dialogue"), 272, 31, 60, DARK);
        for (var entry : ResearchTopic.ALL) archiveRow(entry);
    }

    private void archiveRow(ResearchTopic entry) {
        int index = entry.ordinal();
        int y = 48 + index * 26;
        boolean unlocked = state.unlocked(entry);
        boolean resume = entry == ADVANCED && state.pending();
        boolean enabled = state.archived(entry) || resume;
        boolean hover = enabled && inside(mx, my, 4, y, 301, 25);
        int ink = enabled ? INKS[index] : 0xff676d78;
        if (index > 0) g.fill(4, y - 1, 301, 1, 0xffdadde2);
        if (hover) {
            g.fill(4, y, 90, 25, 0xffe4eefe);
            g.fill(95, y, 143, 25, 0xffe4eefe);
            g.fill(239, y, 66, 25, 0xffe4eefe);
        }
        if (enabled) g.fill(4, y + 3, 2, 19, COLORS[index]);
        g.item(archiveIcons.get(index), 10, y + 4, 16, false);
        g.text(tr(entry.id() + ".school"), 31, y + 9, 60, ink, false);
        g.text(tr(entry.id() + ".name"), 102, y + 9, 60, enabled ? DARK : ink, false);
        if (unlocked) {
            int green = 0xff006343;
            for (int i = 0; i < 3; i++) g.fill(168 + i, y + 11 + i, 2, 2, green);
            for (int i = 0; i < 6; i++) g.fill(171 + i, y + 14 - i, 2, 2, green);
            g.text(tr("permit_granted"), 182, y + 9, 53, green, false);
        } else {
            g.text(tr(resume || state.accepted(entry) && !state.archived(entry) && !state.paused(entry) ? "in_progress" : "permit_locked"),
                    182, y + 9, 53, resume ? ink : 0xff676d78, false);
        }
        if (!enabled) return;
        int link = hover ? 0xff174cbd : BLUE;
        for (int i = 0; i < 4; i++) g.fill(245 + i, y + 9 + i, 1, 7 - i * 2, link);
        g.text(tr(resume ? "resume" : "replay"), 254, y + 9, 47, link, false);
        control(4, y, 301, 25, () -> {
            topic = entry;
            if (resume) ending();
            else replay();
        });
    }

    private void archive() {
        if (!state.archived(topic)) {
            String status = tr(state.unlocked(topic) ? "permit_granted" : "permit_locked");
            body(tr("license"), status, false, null);
            footer(flash(), tr("license"), info("school"), status, null);
            button(242, 96, 60, 20, tr("eject"), false, this::eject);
            return;
        }
        body(tr("archive"), tr("archived"), true, null);
        footer(flash(), tr("archive"), info("school"), tr("replay"), this::replay);
        button(242, 70, 60, 20, tr("replay"), true, this::replay);
        button(242, 96, 60, 20, tr("eject"), false, this::eject);
    }

    private void offer() {
        body(tr("brief"), tr("brief_text", topic.jobs(), info("flash")), false, null);
        footer(flash(), tr("license"), info("school"), tr("jobs", 0, topic.jobs()), null);
        center(tr("brief"), 272, 55, 57, DARK);
        button(242, 70, 60, 20, tr("accept"), true, () -> g.command(PartyTerminalMenu.ACCEPT + topic.ordinal()));
        button(242, 96, 60, 20, tr("eject"), false, this::eject);
    }

    private void confirm() {
        boolean bill = mode == Mode.DELIVER;
        String text = bill ? tr("spend_materials") : tr(topic == ADVANCED ? "spend_neon" : "spend_flash", info("flash"));
        body(tr(bill ? "submit" : "finish"), text, !bill, null);
        footer(bill ? ingredient() : flash(), tr(bill ? "list" : "consume"), bill ? title(0) : info("flash"),
                bill ? "" : "× 1", null);
        button(242, 70, 60, 20, tr(bill ? "submit" : "finish"), true, () -> {
            if (bill) {
                if (canPay()) g.command(PartyTerminalMenu.SUBMIT + topic.ordinal());
                else alert("missing");
                select(0);
            } else {
                closing = topic;
                g.command(PartyTerminalMenu.CONFIRM + topic.ordinal());
            }
        });
        button(242, 96, 60, 20, tr("cancel"), false, () -> select(job));
    }

    private boolean listening() {
        return mode == Mode.STORY && !replay && topic == ADVANCED && lines.get(current).stage() == Stage.END;
    }

    private void ending() {
        story(Stage.END, topic == ADVANCED ? state.line() : 0, 4, installed == null ? Mode.EMPTY : Mode.ARCHIVE);
    }

    private void story(Stage stage, int first, int end, Mode after) {
        lines.clear();
        for (int i = Math.max(0, first); i < end; i++) lines.add(new Line(stage, i));
        returnTo = after;
        mode = Mode.STORY;
        replay = false;
        jump(0);
    }

    private void replay() {
        returnPage = page;
        story(Stage.OPEN, 0, 4, mode);
        replay = true;
        int order = state.order(topic);
        while (order > 0) {
            lines.add(new Line(Stage.REPLY, (order & 15) - 1));
            order >>= 4;
        }
        if (state.archived(topic)) {
            for (int i = 0; i < 4; i++) lines.add(new Line(Stage.END, i));
        }
    }

    private void jump(int index) {
        current = index;
        page = 0;
        instant = false;
        lineStarted = System.nanoTime();
    }

    private void advance() {
        Line line = lines.get(current);
        if (listening() && line.index() < 3) g.command(PartyTerminalMenu.RECORD + line.index());
        if (current + 1 == lines.size()) leaveStory(false);
        else jump(current + 1);
    }

    private void leaveStory(boolean skip) {
        if (!replay) {
            Line line = lines.get(current);
            switch (line.stage()) {
                case OPEN -> g.command(PartyTerminalMenu.SEEN + topic.ordinal());
                case REPLY -> {
                    acknowledged[topic.ordinal()] |= 1 << line.index();
                    g.command(PartyTerminalMenu.READ + 4 * topic.ordinal() + line.index());
                }
                case END -> {
                    if (topic == ADVANCED) g.command(skip ? PartyTerminalMenu.SKIP : PartyTerminalMenu.RECEIVE);
                }
            }
        }
        mode = returnTo;
        page = replay ? returnPage : 0;
        replay = false;
    }

    private void dialogue() {
        Line line = lines.get(current);
        boolean reply = line.stage() == Stage.REPLY;
        String key = reply ? "task." + line.index() + ".reply"
                : (line.stage() == Stage.OPEN ? "open." : "end.") + line.index();
        String words = info(key).replace("[player]", menu.inventory.player.getName().getString()).replace("[world]", menu.world);
        boolean self = !reply && line.index() == 1;
        String stage = reply ? title(line.index()) : tr(line.stage() == Stage.OPEN ? "opening" : "ending");
        String speaker = self ? tr("you") : topic == ADVANCED ? tr("recording") : info("name");
        Runnable next = body(speaker, self ? SELF_YELLOW : tint(), words, line.stage() != Stage.OPEN, this::advance);
        String count = replay ? (current + 1) + "/" + lines.size() : reply ? "" : (line.index() + 1) + "/4";
        boolean last = current == lines.size() - 1;
        String label = tr(last ? listening() ? "receive" : "continue" : "next");
        footer(flash(), stage, label, count, null);
        control(98, 139, 138, 36, next);
        center(tr(replay ? "replay" : "dialogue"), 272, 55, 57, DARK);
        button(242, 70, 60, 20, label, true, next);
        if (replay && current > 0) button(242, 96, 60, 20, tr("previous"), false, () -> jump(current - 1));
        button(242, replay ? 122 : 96, 60, 20, tr(replay ? "back" : "skip"), false, () -> leaveStory(true));
    }

    private void tasks() {
        boolean done = passed(job);
        int step = topic.jobs() == 4 ? 26 : 33;
        for (int i = 0; i < topic.jobs(); i++) {
            int index = i;
            String label = (passed(i) ? "✓ " : (i + 1) + " ") + title(i);
            button(242, 52 + i * step, 60, step - 4, label, job == i, () -> select(index));
        }
        if (state.complete(topic)) {
            button(242, 156, 60, 18, tr("finish"), true, () -> {
                g.command(PartyTerminalMenu.REQUEST + topic.ordinal());
                mode = Mode.CONFIRM;
                page = 0;
            });
        } else {
            button(242, 156, 60, 18, tr("eject"), false, this::eject);
        }
        String key = "task." + job + ".";
        if (job == 0) {
            body(title(0), progress(), done, null);
            if (done) {
                footer(ingredient(), info(key + "kind"), null, tr("task_done"), null);
            } else {
                footer(ingredient(), info(key + "kind"), null, tr("submit_short"), () -> {
                    if (canPay()) { mode = Mode.DELIVER; page = 0; }
                    else alert("missing");
                });
            }
            return;
        }
        String description = tab == 2 ? progress() : info(key + (tab == 0 ? "brief" : "more"));
        String header = tab == 0 ? title(job) : tr(tab == 2 ? "progress" : "details");
        body(header, description, done, null);
        String more = tr(tab == 0 ? "details" : tab == 1 ? "progress" : "back");
        footer(flash(), info(key + "kind"), null, more, () -> {
            tab = (tab + 1) % 3;
            page = 0;
        });
    }

    private ItemStack flash() { return topic.flash.get().getDefaultInstance(); }
    private ItemStack ingredient() { return topic.costs.get(0).item().get().getDefaultInstance(); }

    private boolean canPay() {
        for (var cost : topic.costs) {
            if (ResearchTasks.inventoryCount(menu.inventory, cost) < cost.count()) return false;
        }
        return true;
    }

    private String progress() {
        if (passed(job)) return info("task." + job + ".reply");
        if (job == 0) {
            List<String> entries = new ArrayList<>();
            for (var cost : topic.costs) {
                String name = cost.item().get().getDefaultInstance().getHoverName().getString();
                int have = Math.min(cost.count(), ResearchTasks.inventoryCount(menu.inventory, cost));
                entries.add(name + " " + have + "/" + cost.count());
            }
            return String.join("\n", entries);
        }
        return switch (topic) {
            case STARLIGHT -> job == 1 ? tr("vendor", d(0), state.progress(1))
                    : tr("treasure", d(1), d(2), Math.min(128, d(3) + d(4) + d(5)), d(3), d(4), d(5));
            case HEALING -> job == 1 ? healingCropsProgress() : healingBirthProgress();
            case MARK -> job == 1 ? tr("foes", d(0), d(1)) : markPursuitProgress();
            case CHARGE -> job == 1 ? tr("absorbed", state.progress(1)) : tr("surge", d(0), state.progress(2));
            case ADVANCED -> switch (job) {
                case 1 -> tr("licenses", state.progress(1));
                case 2 -> {
                    var status = state.drillStatus();
                    yield status == TerminalState.DrillStatus.READY
                            ? tr("actions", d(0) & 1, d(0) >> 1 & 1, d(0) >> 2 & 1) : tr(status.key);
                }
                default -> d(4) == 1 ? tr("wait")
                        : tr("siege", d(1), d(2));
            };
        };
    }

    private int d(int i) { return state.detail(i); }

    private String healingCropsProgress() {
        var details = menu.terminalDetails;
        if (details == null || details.menu() != menu.containerId) {
            return tr("crops", d(0), d(1), d(2), d(3));
        }
        var crops = details.crops();
        if (crops.isEmpty()) {
            return tr("crops_empty");
        }
        List<String> linesOut = new ArrayList<>(crops.size());
        for (var entry : crops) {
            linesOut.add(label(entry.key()) + " " + entry.count() + "/" + entry.goal() + (entry.done() ? " ✓" : ""));
        }
        return String.join("\n", linesOut);
    }

    private String healingBirthProgress() {
        String header = tr("birth", state.progress(2));
        var details = menu.terminalDetails;
        if (details == null || details.menu() != menu.containerId || details.species().isEmpty()) {
            return header;
        }
        List<String> linesOut = new ArrayList<>(1 + details.species().size());
        linesOut.add(header);
        for (var entry : details.species()) {
            linesOut.add(label(entry.key()) + " ✓");
        }
        return String.join("\n", linesOut);
    }

    private String markPursuitProgress() {
        String header = tr("pursuit", d(4), d(2), d(3));
        var details = menu.terminalDetails;
        if (details == null || details.menu() != menu.containerId || details.elites().isEmpty()) {
            return header;
        }
        List<String> linesOut = new ArrayList<>(1 + details.elites().size());
        linesOut.add(header);
        for (var entry : details.elites()) {
            linesOut.add(label(entry.key()) + " ✓");
        }
        return String.join("\n", linesOut);
    }

    private Runnable body(String caption, String text, boolean happy, Runnable next) {
        return body(caption, tint(), text, happy, next);
    }

    private Runnable body(String caption, int captionColor, String text, boolean happy, Runnable next) {
        g.image("speaker", 98, 59, 0, 0, 138, 72, 138, 72);
        boolean altFace = topic == ADVANCED
                ? (mode == Mode.STORY && current >= 0 && current < lines.size() && lines.get(current).stage() == Stage.END)
                : happy;
        g.image("faces", 100, 61, 352 + topic.ordinal() * 32, altFace ? 224 : 272,
                32, 32, 721, 317);
        center(info("name"), 116, 96, 31, tint());
        if (!previous.equals(text) || wrapped.isEmpty()) {
            wrapped = TerminalLayout.wrap(text, g::measure);
            previous = text;
        }
        int last = (wrapped.size() - 1) / ROWS;
        page = Math.min(page, last);
        if (last > 0) {
            String pager = (page + 1) + "/" + (last + 1);
            int pagerWidth = Math.min(28, g.measure(pager));
            g.text(caption, 139, 62, 93 - pagerWidth - 4, captionColor, false);
            g.text(pager, 232 - pagerWidth, 62, pagerWidth, tint(), false);
        } else {
            g.text(caption, 139, 62, 93, captionColor, false);
        }
        int available = next != null && !instant ? (int) ((System.nanoTime() - lineStarted) / 27000000L) : Integer.MAX_VALUE;
        int start = page * ROWS;
        boolean typing = false;
        for (int i = start; i < Math.min(start + ROWS, wrapped.size()); i++) {
            String s = wrapped.get(i);
            int length = s.codePointCount(0, s.length());
            if (length > available) {
                s = s.substring(0, s.offsetByCodePoints(0, available));
                typing = true;
            }
            g.text(s, 138, 76 + 10 * (i - start), BODY_WIDTH, WHITE, false);
            if (typing) break;
            available -= length;
        }
        Runnable action;
        if (typing) action = () -> instant = true;
        else if (page < last || next == null && last > 0) {
            action = () -> {
                page = page < last ? page + 1 : 0;
                instant = false;
                lineStarted = System.nanoTime();
            };
        } else action = next;
        if (action != null) {
            if (!typing) {
                for (int h = 0; h < 3; h++) g.fill(226 + h, 125 + h, 5 - 2 * h, 1, tint());
            }
            control(98, 59, 138, 72, action);
        }
        return action;
    }

    private void footer(ItemStack icon, String phase, String hint, String label, Runnable action) {
        g.image("progress", 98, 139, 0, 0, 138, 36, 144, 48);
        g.item(icon, 100, 141, 32, false);
        center(phase, 162, 144, 52, tint());
        if (action == null) center(label, 212, 144, 41, WHITE);
        else button(195, 142, 36, 13, label, false, action);
        if (hint != null) {
            center(hint, 185, 161, 94, WHITE);
        } else {
            int value = state.progress(job), goal = topic.goal(job);
            String counter = value + "/" + goal;
            g.text(counter, 139, 161, 35, tint(), false);
            g.fill(177, 163, 51, 4, 0xff373e50);
            g.fill(177, 163, Math.round(51F * Math.min(value, goal) / goal), 4, tint());
        }
    }

    private void center(String s, int x, int y, int w, int color) { g.text(s, x, y, w, color, true); }

    private void control(int x, int y, int w, int h, Runnable action) {
        controls.add(new Control(x, y, w, h, action));
    }

    private void bevel(int x, int y, int w, int h, int color, boolean sunken) {
        g.fill(x, y, w, h, sunken ? WHITE : 0xff555555);
        g.fill(x, y, w - 1, h - 1, sunken ? 0xff454545 : WHITE);
        g.fill(x + 1, y + 1, w - 2, h - 2, color);
    }

    private void button(int x, int y, int w, int h, String text, boolean selected, Runnable action) {
        boolean hover = inside(mx, my, x, y, w, h);
        bevel(x, y, w, h, selected ? hover ? 0xff253e98 : BLUE : hover ? 0xffd9e8fa : GRAY, selected);
        center(text, x + w / 2, y + (h - 8) / 2, w - 5, selected ? WHITE : DARK);
        control(x, y, w, h, action);
    }

    private ItemStack inventory() {
        g.fill(79, 190, 176, 96, BLACK);
        bevel(80, 191, 174, 94, GRAY, false);
        if (System.nanoTime() < noticeEnd) {
            g.text(notice, 159, 193, 91, 0xff9e211a, false);
        }
        int hover = slotAt(mx, my);
        for (int i = 0; i < 36; i++) {
            int x = slotX(i), y = slotY(i);
            bevel(x - 1, y - 1, 18, 18, hover == i ? 0xffabb6c8 : 0xff888888, true);
            if (i != drag) g.item(menu.inventory.getItem(i), x, y, 16, true);
        }
        if (drag >= 0) {
            g.item(menu.inventory.getItem(drag), mx - 8, my - 8, 16, false);
            return ItemStack.EMPTY;
        }
        return hover < 0 ? ItemStack.EMPTY : menu.inventory.getItem(hover);
    }

    private void alert(String key) {
        notice = tr(key);
        noticeEnd = System.nanoTime() + 2500000000L;
    }

    private void eject() {
        if (menu.inventory.getFreeSlot() < 0) alert("full");
        else g.command(PartyTerminalMenu.EJECT + installed.ordinal());
    }

    boolean press(int x, int y) {
        if (!listening()) {
            int index = slotAt(x, y);
            if (index >= 0 && ResearchTopic.flashOf(menu.inventory.getItem(index)) != null) {
                drag = index;
                return true;
            }
        }
        for (Control c : controls) {
            if (inside(x, y, c.x(), c.y(), c.w(), c.h())) {
                c.action().run();
                controls.clear();
                return true;
            }
        }
        return false;
    }

    boolean release(int x, int y) {
        if (drag < 0) return false;
        int slot = drag;
        drag = -1;
        if (slotAt(x, y) == slot || inside(x, y, 308, 76, installed == ADVANCED ? 76 : 62, 32)) {
            g.command(slot);
        }
        return true;
    }
}
