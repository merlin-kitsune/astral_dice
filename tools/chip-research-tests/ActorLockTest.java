package com.merlinkitsune.astral_dice.item.sign;

public final class ActorLockTest {
    public static void run() {
        long cooldown = 3600L;
        for (long now : new long[]{0, 1000, 1_000_000}) {
            // Gear can disappear before unloading. Once the effect ends the stored deadline
            // must count down even while there is no handler, and must not restart on re-equip.
            long locked = -cooldown - 1;
            long ended = ActorSigns.afterEffect(locked, 0, now);
            if (ActorSigns.afterEffect(locked, 1, now) != locked || ended != now + cooldown
                    || ActorSigns.afterEffect(ended, 0, now + 500) != ended
                    || ActorSigns.duration(ended, 0, now + cooldown + 1) != 0
                    || ActorSigns.afterEffect(-1, 0, now) != now || ActorSigns.afterEffect(0, 0, now) != 0)
                throw new AssertionError("effect lock stalled or restarted");
            long pending = ActorSigns.reduced(-cooldown - 1, cooldown / 2, now);
            if (ActorSigns.duration(pending, 20, now) != 1820
                    || ActorSigns.reduced(pending, cooldown, now) != -1
                    || ActorSigns.duration(-1, 20, now) != 20
                    || ActorSigns.reduced(now + cooldown, cooldown / 2, now) != now + 1800
                    || ActorSigns.reduced(now + 20, cooldown, now) != now
                    || ActorSigns.reduced(0, cooldown, now) != 0)
                throw new AssertionError("reduction skipped, overlapped the effect or invented a cooldown");
            if (ActorSigns.duration(-cooldown - 1, 20, now) != 3620
                    || ActorSigns.duration(-cooldown - 1, 0, now) != cooldown
                    || ActorSigns.duration(now + cooldown, 0, now + 1) != cooldown - 1
                    || ActorSigns.duration(now + cooldown, 0, now + cooldown) != 0)
                throw new AssertionError("active effect and cooldown must be separate intervals");
        }
        System.out.println("PASS entity sign effect locks, early end, unload and cooldown expiry");
    }
}
