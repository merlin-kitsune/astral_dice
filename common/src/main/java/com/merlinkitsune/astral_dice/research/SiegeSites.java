package com.merlinkitsune.astral_dice.research;

import com.merlinkitsune.astral_dice.research.ResearchJournal.Project;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.IntArrayTag;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.monster.Shulker;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.StructureStart;

import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.Predicate;

/** A siege belongs to a structure start, even when the fight moves between distant pieces. */
final class SiegeSites {
    private SiegeSites() {}

    private record ChunkKey(int x, int z) {
        ChunkKey(BlockPos pos) { this(pos.getX() >> 4, pos.getZ() >> 4); }
    }

    record Contact(BlockPos pos, BlockPos support) {
        static Contact of(LivingEntity entity) {
            BlockPos pos = entity.blockPosition();
            if (entity.isPassenger()) return new Contact(pos, null);
            if (entity instanceof Shulker shulker) return new Contact(pos, pos.relative(shulker.getAttachFace()));
            return new Contact(pos, entity.onGround() ? entity.getOnPos() : null);
        }

        void addChunks(Set<ChunkKey> chunks) {
            chunks.add(new ChunkKey(pos));
            if (support != null) chunks.add(new ChunkKey(support));
        }
    }

    record Site(String key, BoundingBox bounds, boolean multipart, Predicate<BlockPos> inPiece) {
        boolean touchesPiece(Contact contact) {
            // A shulker can cling to the outer wall and feet can be one block above a roof.
            // Only accept the supporting block on a real piece, never an inflated envelope.
            return multipart && (inPiece.test(contact.pos())
                    || contact.support() != null && inPiece.test(contact.support()));
        }

        boolean contains(Contact contact) {
            return bounds.isInside(contact.pos()) || touchesPiece(contact);
        }
    }

    @FunctionalInterface
    interface Lookup {
        List<Site> starts(int x, int z, boolean nearby);
    }

    static boolean battle(Project project, ServerLevel level, LivingEntity target, LivingEntity player, boolean elite) {
        Set<StructureStart> seen = new HashSet<>();
        return battle(project, ResearchPlatform.dimension(level), Contact.of(target), Contact.of(player),
                (x, z, nearby) -> starts(level, x, z, nearby, seen), elite);
    }

    private static List<Site> starts(ServerLevel level, int x, int z, boolean nearby, Set<StructureStart> seen) {
        LevelChunk chunk = level.getChunkSource().getChunkNow(x, z);
        if (chunk == null) return List.of();
        var manager = level.structureManager();
        var starts = nearby ? loadedStarts(level, chunk) : manager.startsForStructure(chunk.getPos(), structure -> true);
        if (starts.isEmpty()) return List.of();
        List<Site> sites = new ArrayList<>();
        for (var start : starts) {
            if (!start.isValid() || !seen.add(start)) continue;
            sites.add(new Site(ResearchPlatform.site(level, start), start.getBoundingBox(),
                    start.getPieces().size() > 1, point -> manager.structureHasPieceAt(point, start)));
        }
        return sites;
    }

    // Unlike startsForStructure, a neighboring reference must never load its origin chunk.
    private static Collection<StructureStart> loadedStarts(ServerLevel level, LevelChunk chunk) {
        if (chunk.getAllReferences().isEmpty()) return chunk.getAllStarts().values();
        var starts = new LinkedHashSet<>(chunk.getAllStarts().values());
        chunk.getAllReferences().forEach((structure, refs) -> {
            for (long ref : refs) {
                var origin = level.getChunkSource().getChunkNow(ChunkPos.getX(ref), ChunkPos.getZ(ref));
                if (origin == null) continue;
                var start = origin.getStartForStructure(structure);
                if (start != null) starts.add(start);
            }
        });
        return starts;
    }

    static boolean battle(Project project, String dimension, Contact target, Contact player, Lookup lookup, boolean elite) {
        Map<String, Site> hits = findSites(target, player, lookup);
        hits.keySet().removeIf(key -> !ResearchChallenges.eligibleSite(project, key));
        List<String> candidates = new ArrayList<>(hits.keySet());
        // A distant chunk can lack a reference back to the start. Reuse only confirmed bounds
        // from this blessing. A support block still needs a live piece match.
        if (project.tag().get("roundSites") instanceof CompoundTag round) {
            for (String key : ResearchNbt.keys(round)) {
                if (hits.containsKey(key) || !(round.get(key) instanceof CompoundTag entry)
                        || !dimension.equals(ResearchNbt.text(entry, "dimension"))
                        || !(entry.get("bounds") instanceof IntArrayTag bounds)) continue;
                int[] box = bounds.getAsIntArray();
                if (inside(box, target.pos()) || inside(box, player.pos())) candidates.add(key);
            }
        }
        if (!ResearchChallenges.battle(project, candidates, elite)) return false;
        // Completing a site consumes the blessing and removes roundSites. Never recreate it here.
        if (project.tag().get("roundSites") instanceof CompoundTag round) {
            for (Site site : hits.values()) {
                if (!site.multipart() || !(round.get(site.key()) instanceof CompoundTag entry)) continue;
                BoundingBox box = site.bounds();
                entry.putString("dimension", dimension);
                entry.putIntArray("bounds", new int[]{
                        box.minX(), box.minY(), box.minZ(), box.maxX(), box.maxY(), box.maxZ()});
            }
        }
        return true;
    }

    private static Map<String, Site> findSites(Contact target, Contact player, Lookup lookup) {
        Set<ChunkKey> direct = new LinkedHashSet<>();
        target.addChunks(direct);
        player.addChunks(direct);
        Set<ChunkKey> nearby = new LinkedHashSet<>();
        Map<String, Site> hits = new LinkedHashMap<>();
        // Either endpoint can supply the reference needed to check the other one.
        for (ChunkKey chunk : direct) {
            for (Site site : lookup.starts(chunk.x(), chunk.z(), false)) {
                if (site.contains(target) || site.contains(player)) hits.putIfAbsent(site.key(), site);
            }
            for (int x = chunk.x() - 1; x <= chunk.x() + 1; x++) {
                for (int z = chunk.z() - 1; z <= chunk.z() + 1; z++) nearby.add(new ChunkKey(x, z));
            }
        }
        // An overlapping site must not mask a missing reference. Nearby starts require
        // a piece hit, including when only the supporting block crosses the chunk edge.
        for (ChunkKey chunk : nearby) {
            for (Site site : lookup.starts(chunk.x(), chunk.z(), true)) {
                if (site.touchesPiece(target) || site.touchesPiece(player)) hits.putIfAbsent(site.key(), site);
            }
        }
        return hits;
    }

    private static boolean inside(int[] box, BlockPos pos) {
        return box.length == 6 && box[0] <= pos.getX() && pos.getX() <= box[3]
                && box[1] <= pos.getY() && pos.getY() <= box[4]
                && box[2] <= pos.getZ() && pos.getZ() <= box[5];
    }
}
