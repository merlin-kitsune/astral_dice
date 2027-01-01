package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.audio.ModSounds;
import com.merlinkitsune.astral_dice.audio.SoundPlayback;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.List;

/** 每轮剑雨独立合并相邻的同类声音，不改变任何一把剑的特效或伤害。 */
final class SwordRainSounds {
    private static final Logger LOGGER = LoggerFactory.getLogger(SwordRainSounds.class);
    private static final int GAP_TICKS = 3;
    // 只合并半个常规听距内的落剑，避免远端声音盖掉施法者身边的剑。
    private static final double GROUP_RADIUS = 8.0;
    private record Played(long tick, Vec3 point) {}

    private final List<Played> falls = new ArrayList<>();
    private final List<Played> impacts = new ArrayList<>();

    void fall(ServerLevel level, Vec3 point, long now) {
        play(level, point, now, falls, false);
    }

    void impact(ServerLevel level, Vec3 point, long now) {
        play(level, point, now, impacts, true);
    }

    private static void play(ServerLevel level, Vec3 point, long now, List<Played> recent, boolean impact) {
        recent.removeIf(sound -> now - sound.tick >= GAP_TICKS);
        for (Played sound : recent) {
            if (point.distanceToSqr(sound.point) <= GROUP_RADIUS * GROUP_RADIUS) return;
        }
        recent.add(new Played(now, point));
        try {
            SoundPlayback.playAt(level, point.x, point.y, point.z,
                    impact ? ModSounds.SWORD_IN_STONE_IMPACT.get() : ModSounds.SWORD_IN_STONE_FALL.get());
        } catch (RuntimeException ex) {
            // 音效失败不能中断后续落剑和伤害结算。
            LOGGER.warn("[Astral Dice] 石中剑音效播放失败", ex);
        }
    }
}
