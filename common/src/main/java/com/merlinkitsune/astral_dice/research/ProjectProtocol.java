package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.screen.PartyTerminalMenu;
import com.merlinkitsune.starengine.api.astral.ResearchAccess.Result;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.List;

import static com.merlinkitsune.starengine.api.astral.research.ResearchProjects.*;

/** No client sends an item, amount, permission, project ID, or reward. One page is bound to one live menu. */
public final class ProjectProtocol {
    private ProjectProtocol() {}

    public enum Action { PREVIOUS_PROJECT, NEXT_PROJECT, PREVIOUS_TASK, NEXT_TASK, ACCEPT, SUBMIT, REQUEST, CONFIRM, CANCEL }

    public record Order(int menu, long revision, Action action) {
        public void write(FriendlyByteBuf out) {
            out.writeVarInt(menu);
            out.writeVarLong(revision);
            out.writeEnum(action);
        }

        public static Order read(FriendlyByteBuf in) {
            return new Order(in.readVarInt(), in.readVarLong(), in.readEnum(Action.class));
        }

        public void handle(ServerPlayer sender) {
            if (ResearchService.online(sender) && sender.containerMenu instanceof PartyTerminalMenu terminal
                    && terminal.containerId == menu && terminal.stillValid(sender)) terminal.projectOrder(sender, this);
        }
    }

    public record Cost(String item, int count, int required) {}

    public record Page(int index, int total, String title, String description,
                       boolean accepted, boolean claimed, boolean ready, int completed,
                       int task, int tasks, String name, String detail, int progress, int goal,
                       boolean available, boolean done, List<String> prerequisites,
                       List<Cost> costs, List<String> rewards) {
        public Page {
            prerequisites = List.copyOf(prerequisites);
            costs = List.copyOf(costs);
            rewards = List.copyOf(rewards);
            if (total < 1 || index < 0 || index >= total || tasks < 1 || tasks > MAX_TASKS
                    || task < 0 || task >= tasks || completed < 0 || completed > tasks
                    || goal < 0 || progress < 0 || progress > goal || costs.size() > MAX_COSTS
                    || rewards.isEmpty() || rewards.size() > MAX_REWARDS || prerequisites.size() > MAX_TASKS)
                throw new IllegalArgumentException("Invalid terminal page");
        }

        private void write(FriendlyByteBuf out) {
            out.writeVarInt(index);
            out.writeVarInt(total);
            out.writeUtf(title, MAX_KEY);
            out.writeUtf(description, MAX_KEY);
            out.writeBoolean(accepted);
            out.writeBoolean(claimed);
            out.writeBoolean(ready);
            out.writeVarInt(completed);
            out.writeVarInt(task);
            out.writeVarInt(tasks);
            out.writeUtf(name, MAX_KEY);
            out.writeUtf(detail, MAX_KEY);
            out.writeVarInt(progress);
            out.writeVarInt(goal);
            out.writeBoolean(available);
            out.writeBoolean(done);
            writeKeys(out, prerequisites);
            out.writeVarInt(costs.size());
            for (var cost : costs) {
                out.writeUtf(cost.item, MAX_KEY);
                out.writeVarInt(cost.count);
                out.writeVarInt(cost.required);
            }
            writeKeys(out, rewards);
        }

        private static Page read(FriendlyByteBuf in) {
            int index = in.readVarInt(), total = in.readVarInt();
            String title = in.readUtf(MAX_KEY), description = in.readUtf(MAX_KEY);
            boolean accepted = in.readBoolean(), claimed = in.readBoolean(), ready = in.readBoolean();
            int completed = in.readVarInt(), task = in.readVarInt(), tasks = in.readVarInt();
            String name = in.readUtf(MAX_KEY), detail = in.readUtf(MAX_KEY);
            int progress = in.readVarInt(), goal = in.readVarInt();
            boolean available = in.readBoolean(), done = in.readBoolean();
            var prerequisites = readKeys(in, MAX_TASKS);
            int size = bounded(in, MAX_COSTS);
            var costs = new ArrayList<Cost>(size);
            for (int i = 0; i < size; i++) {
                var cost = new Cost(in.readUtf(MAX_KEY), in.readVarInt(), in.readVarInt());
                if (cost.count < 0 || cost.required < 1) throw new IllegalArgumentException("Invalid cost");
                costs.add(cost);
            }
            return new Page(index, total, title, description, accepted, claimed, ready, completed,
                    task, tasks, name, detail, progress, goal, available, done, prerequisites, costs,
                    readKeys(in, MAX_REWARDS));
        }
    }

    public record View(int menu, long revision, Page page, boolean confirming, Result result) {
        public void write(FriendlyByteBuf out) {
            out.writeVarInt(menu);
            out.writeVarLong(revision);
            page.write(out);
            out.writeBoolean(confirming);
            out.writeEnum(result);
        }
        public static View read(FriendlyByteBuf in) {
            return new View(in.readVarInt(), in.readVarLong(), Page.read(in), in.readBoolean(), in.readEnum(Result.class));
        }
        public Order request(Action action) { return new Order(menu, revision, action); }
    }

    private static void writeKeys(FriendlyByteBuf out, List<String> values) {
        out.writeVarInt(values.size());
        for (String key : values) out.writeUtf(key, MAX_KEY);
    }

    private static int bounded(FriendlyByteBuf in, int max) {
        int size = in.readVarInt();
        if (size < 0 || size > max) throw new IllegalArgumentException("Invalid list size");
        return size;
    }

    private static List<String> readKeys(FriendlyByteBuf in, int max) {
        int size = bounded(in, max);
        var keys = new ArrayList<String>(size);
        for (int i = 0; i < size; i++) keys.add(in.readUtf(MAX_KEY));
        return keys;
    }

    public record DetailEntry(String key, int count, int goal, boolean done) {}

    public record Details(int menu, List<DetailEntry> crops, List<DetailEntry> species, List<DetailEntry> elites) {
        private static final int MAX_DETAILS = 32;

        public Details {
            crops = List.copyOf(crops);
            species = List.copyOf(species);
            elites = List.copyOf(elites);
            if (crops.size() > MAX_DETAILS || species.size() > MAX_DETAILS || elites.size() > MAX_DETAILS) {
                throw new IllegalArgumentException("Invalid terminal details size");
            }
        }

        public void write(FriendlyByteBuf out) {
            out.writeVarInt(menu);
            writeEntries(out, crops);
            writeEntries(out, species);
            writeEntries(out, elites);
        }

        public static Details read(FriendlyByteBuf in) {
            return new Details(in.readVarInt(), readEntries(in), readEntries(in), readEntries(in));
        }

        private static void writeEntries(FriendlyByteBuf out, List<DetailEntry> list) {
            out.writeVarInt(list.size());
            for (DetailEntry entry : list) {
                out.writeUtf(entry.key, MAX_KEY);
                out.writeVarInt(entry.count);
                out.writeVarInt(entry.goal);
                out.writeBoolean(entry.done);
            }
        }

        private static List<DetailEntry> readEntries(FriendlyByteBuf in) {
            int size = bounded(in, MAX_DETAILS);
            var list = new ArrayList<DetailEntry>(size);
            for (int i = 0; i < size; i++) {
                list.add(new DetailEntry(in.readUtf(MAX_KEY), in.readVarInt(), in.readVarInt(), in.readBoolean()));
            }
            return list;
        }
    }

    // Installed by the client menu constructor. The common networking classes never load client-only types.
    private static WeakReference<PartyTerminalMenu> client = new WeakReference<>(null);
    public static void bind(PartyTerminalMenu menu) { client = new WeakReference<>(menu); }
    public static void receive(View view) {
        var menu = client.get();
        if (menu != null && menu.containerId == view.menu()) menu.projectView = view;
    }
    public static void receive(Details details) {
        var menu = client.get();
        if (menu != null && menu.containerId == details.menu()) menu.terminalDetails = details;
    }
}
