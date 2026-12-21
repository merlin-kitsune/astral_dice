package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.starengine.api.astral.ResearchAccess.Result;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Progress;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Project;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Reward;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.State;
import com.merlinkitsune.starengine.api.astral.research.ResearchProjects.Task;
import net.minecraft.nbt.CompoundTag;

import java.util.ArrayList;
import java.util.function.BooleanSupplier;
import java.util.function.Supplier;

import static com.merlinkitsune.astral_dice.research.ResearchJournal.child;

/** Addon IDs and task IDs are durable keys. Never reuse the built-in topic ordinals or reset absent entries. */
final class ProjectJournal {
    private static final String ROOT = "projects";
    private final CompoundTag data;

    ProjectJournal(CompoundTag data) { this.data = data; }

    CompoundTag entry(Project project) {
        return data.get(ROOT) instanceof CompoundTag all && all.get(project.id()) instanceof CompoundTag tag ? tag : null;
    }

    private static boolean done(CompoundTag tag, String task) {
        return tag != null && tag.get("done") instanceof CompoundTag done && done.contains(task);
    }

    private static int count(CompoundTag tag, Task task) {
        if (done(tag, task.id())) return task.goal();
        if (tag == null || !(tag.get("progress") instanceof CompoundTag progress)) return 0;
        return Math.min(task.goal(), Math.max(0, ResearchNbt.number(progress, task.id())));
    }

    State state(Project project) {
        var tag = entry(project);
        boolean active = tag != null && !tag.contains("claimed");
        var tasks = new ArrayList<Progress>();
        var finished = new java.util.HashSet<String>();
        for (Task task : project.tasks()) {
            boolean open = finished.containsAll(task.prerequisites());
            int count = count(tag, task);
            // A definition can lower the goal. Saved counts then satisfy a bill-free task on read,
            // while an explicit completion survives later increases or reordered definitions.
            boolean complete = done(tag, task.id()) || tag != null && open && task.costs().isEmpty() && count >= task.goal();
            if (complete) finished.add(task.id());
            tasks.add(new Progress(task.id(), count, task.goal(), active && open && !complete, complete));
        }
        return new State(project.id(), tag != null, tag != null && tag.contains("claimed"), tasks);
    }

    private Progress progress(Project project, Task task) {
        return state(project).tasks().get(project.tasks().indexOf(task));
    }

    Result accept(Project project) {
        if (entry(project) != null) return Result.ALREADY_DONE;
        child(child(data, ROOT), project.id());
        return Result.OK;
    }

    int advance(Project project, Task task, int amount) {
        var tag = entry(project);
        if (amount <= 0 || !progress(project, task).available()) return 0;
        int old = count(tag, task);
        int gain = Math.min(amount, task.goal() - old);
        if (gain <= 0) return 0;
        child(tag, "progress").putInt(task.id(), old + gain);
        if (old + gain == task.goal() && task.costs().isEmpty()) child(tag, "done").putBoolean(task.id(), true);
        return gain;
    }

    Result submit(Project project, Task task, BooleanSupplier pay) {
        var tag = entry(project);
        if (tag == null) return Result.NOT_ACCEPTED;
        Progress progress = progress(project, task);
        if (tag.contains("claimed") || progress.complete()) return Result.ALREADY_DONE;
        if (!progress.available()) return Result.PREREQUISITE;
        if (count(tag, task) < task.goal()) return Result.INCOMPLETE;
        if (!pay.getAsBoolean()) return Result.MISSING_ITEMS;
        child(tag, "done").putBoolean(task.id(), true);
        return Result.OK;
    }

    Result claim(Project project, CompoundTag confirmation, Supplier<Result> deliver) {
        var tag = entry(project);
        if (tag == null) return Result.NOT_ACCEPTED;
        if (tag.contains("claimed")) return Result.ALREADY_DONE;
        if (tag != confirmation) return Result.CONFIRMATION_REQUIRED;
        if (!state(project).ready()) return Result.INCOMPLETE;
        Result delivery = deliver.get();
        if (delivery != Result.OK) return delivery;
        var receipt = child(tag, "claimed");
        for (Reward reward : project.rewards()) {
            child(receipt, "rewards").putBoolean(reward.id(), true);
            for (String permission : reward.permissions()) child(receipt, "permissions").putBoolean(permission, true);
        }
        return Result.OK;
    }

    boolean permitted(Project project, String permission) {
        var tag = entry(project);
        return tag != null && tag.get("claimed") instanceof CompoundTag receipt
                && receipt.get("permissions") instanceof CompoundTag permissions && permissions.contains(permission);
    }
}
