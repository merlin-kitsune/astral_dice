package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.UUIDUtil;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.memory.MemoryModuleType;
import net.minecraft.world.entity.ai.memory.MemoryStatus;
import net.minecraft.world.entity.player.Player;

import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

/** 只记录敌方控制。每个目标的同种效果归最后一次成功施加者，卸牌时只解除自己施加的控制。 */
public final class SignControls {
    public enum Kind {
        SLOW("lulu_sign"), TAUNT("pandaman_sign"), INCORRECT("hiro_sign"),
        BAN("claude_sign"), RESTRICT("claude_sign"), BROKEN("moses_sign");

        final String sign;
        Kind(String sign) { this.sign = sign; }
    }

    private static final Kind[] KINDS = Kind.values();
    private record Key(UUID target, Kind kind) {}

    record Entry(UUID target, Kind kind, UUID caster, boolean released) {
        static final Codec<Entry> CODEC = RecordCodecBuilder.create(b -> b.group(
                UUIDUtil.CODEC.fieldOf("target").forGetter(Entry::target),
                Codec.STRING.xmap(Kind::valueOf, Kind::name).fieldOf("kind").forGetter(Entry::kind),
                UUIDUtil.CODEC.fieldOf("caster").forGetter(Entry::caster),
                Codec.BOOL.optionalFieldOf("released", false).forGetter(Entry::released)
        ).apply(b, Entry::new));

        Key key() { return new Key(target, kind); }
    }

    private final Map<Key, Entry> entries = new HashMap<>();

    SignControls(List<Entry> saved) {
        for (Entry entry : saved) entries.put(entry.key(), entry);
    }

    List<Entry> saved() { return List.copyOf(entries.values()); }

    // 三线的 Added 都在 MobEffectInstance.update 之前发出。只看可见层级和时长，忽略粒子、图标等变化。
    static boolean supersedes(int oldLevel, int oldTicks, int level, int ticks) {
        if (level != oldLevel) return level > oldLevel;
        return oldTicks != MobEffectInstance.INFINITE_DURATION
                && (ticks == MobEffectInstance.INFINITE_DURATION || ticks > oldTicks);
    }

    static boolean replacesActive(LivingEntity target, MobEffectInstance next) {
        var current = target.getEffect(next.getEffect());
        return current == null || supersedes(current.getAmplifier(), current.getDuration(),
                next.getAmplifier(), next.getDuration());
    }

    static void applied(LivingEntity caster, LivingEntity target, Kind kind) {
        if (!(target.level() instanceof ServerLevel level) || target == caster) return;
        var storage = SignActiveTargetStorage.get(level.getServer());
        Entry entry = new Entry(target.getUUID(), kind, caster.getUUID(), false);
        storage.state.controls.entries.put(entry.key(), entry);
        storage.setDirty();
    }

    static void release(LivingEntity caster, String id) {
        if (!(caster.level() instanceof ServerLevel level)) return;
        boolean relevant = false;
        for (Kind kind : KINDS) if (kind.sign.equals(id)) relevant = true;
        if (!relevant) return;
        var storage = SignActiveTargetStorage.find(level.getServer());
        if (storage == null || storage.state.controls.entries.isEmpty()) return;
        var controls = storage.state.controls;
        // 移除效果会同步回调事件，遍历快照避免重入影响其他目标。
        for (Entry entry : controls.saved()) {
            if (entry.released() || !id.equals(entry.kind.sign) || !caster.getUUID().equals(entry.caster)) continue;
            LivingEntity target = SignActiveTargetLocks.findTarget(caster, entry.target);
            if (target == null) {
                controls.entries.put(entry.key(), new Entry(entry.target, entry.kind, entry.caster, true));
            } else if (controls.entries.remove(entry.key(), entry) && present(target, entry)) {
                clear(target, entry);
            }
            storage.setDirty();
        }
    }

    static void loaded(LivingEntity target) {
        if (!(target.level() instanceof ServerLevel level)) return;
        var broken = target.getEffect(ModEffects.control(Kind.BROKEN));
        if (broken != null) {
            // 旧版已触发过的破绽只剩有限倒计时，不能再次兑换。
            var caster = ModAttachments.getMosesBrokenSource(target);
            if (!broken.isInfiniteDuration() || caster.isEmpty()) MosesSignItem.removeBroken(target);
            else recover(level, target, Kind.BROKEN, caster.get());
        }
        if (target.hasEffect(ModEffects.control(Kind.TAUNT)))
            ModAttachments.getPandamanTauntSource(target).ifPresent(id -> recover(level, target, Kind.TAUNT, id));
        if (target.hasEffect(ModEffects.control(Kind.INCORRECT)))
            HiroSignItem.markOwner(target).ifPresent(id -> recover(level, target, Kind.INCORRECT, id));
        var storage = SignActiveTargetStorage.find(level.getServer());
        if (storage == null || storage.state.controls.entries.isEmpty()) return;
        var controls = storage.state.controls;
        for (Kind kind : KINDS) {
            var entry = controls.entries.get(new Key(target.getUUID(), kind));
            if (entry == null) continue;
            boolean present = present(target, entry);
            if (!controls.retireOnLoad(entry, present)) continue;
            storage.setDirty();
            if (present && entry.released) clear(target, entry);
        }
    }

    private static boolean present(LivingEntity target, Entry entry) {
        // 不正确由目标附件保持，玩家重连时可能先载入实体，随后才恢复效果图标。
        if (entry.kind == Kind.INCORRECT) return HiroSignItem.markOwner(target).filter(entry.caster::equals).isPresent();
        if (entry.kind == Kind.BROKEN && ModAttachments.getMosesBrokenSource(target).filter(entry.caster::equals).isEmpty()) return false;
        return target.hasEffect(ModEffects.control(entry.kind));
    }

    boolean retireOnLoad(Entry entry, boolean present) {
        return (!present || entry.released) && entries.remove(entry.key(), entry);
    }

    private static LivingEntity findCaster(MinecraftServer server, UUID caster) {
        if (server == null || caster == null) return null;
        Player player = server.getPlayerList().getPlayer(caster);
        if (player != null) return player;
        for (ServerLevel world : server.getAllLevels()) {
            if (world.getEntity(caster) instanceof LivingEntity living) return living;
        }
        return null;
    }

    private static void recover(ServerLevel level, LivingEntity target, Kind kind, UUID caster) {
        var storage = SignActiveTargetStorage.get(level.getServer());
        var entries = storage.state.controls.entries;
        var key = new Key(target.getUUID(), kind);
        if (entries.containsKey(key)) return;
        LivingEntity owner = findCaster(level.getServer(), caster);
        boolean released = owner != null && !switch (kind) {
            case TAUNT -> SignEquipCheck.isEquipped(owner, ModItems.PANDAMAN_SIGN.get());
            case BROKEN -> SignEquipCheck.isEquipped(owner, ModItems.MOSES_SIGN.get());
            case INCORRECT -> SignEquipCheck.isEquipped(owner, ModItems.HIRO_SIGN.get());
            default -> true;
        };
        entries.put(key, new Entry(key.target, kind, caster, released));
        storage.setDirty();
    }

    static void changed(LivingEntity target, MobEffectInstance effect) {
        if (effect == null || !(target.level() instanceof ServerLevel level)) return;
        for (Kind kind : KINDS) {
            if (!effect.getEffect().equals(ModEffects.control(kind))) continue;
            if (kind == Kind.INCORRECT && HiroSignItem.hasMark(target)) return;
            var storage = SignActiveTargetStorage.find(level.getServer());
            if (storage != null && storage.state.controls.entries.remove(new Key(target.getUUID(), kind)) != null)
                storage.setDirty();
            return;
        }
    }

    static void forget(LivingEntity target) {
        if (!(target.level() instanceof ServerLevel level)) return;
        var storage = SignActiveTargetStorage.find(level.getServer());
        if (storage == null || storage.state.controls.entries.isEmpty()) return;
        for (Kind kind : KINDS) {
            if (storage.state.controls.entries.remove(new Key(target.getUUID(), kind)) != null) storage.setDirty();
        }
    }

    private static void clear(LivingEntity target, Entry entry) {
        if (entry.kind == Kind.BROKEN) {
            if (ModAttachments.getMosesBrokenSource(target).filter(entry.caster::equals).isPresent())
                MosesSignItem.removeBroken(target);
            return;
        }
        if (entry.kind == Kind.TAUNT) {
            if (ModAttachments.getPandamanTauntSource(target).filter(entry.caster::equals).isEmpty()) return;
            ModAttachments.setPandamanTauntSource(target, Optional.empty());
        } else if (entry.kind == Kind.INCORRECT && !HiroSignItem.releaseMark(target, entry.caster)) return;
        PlayerEffectProtection.removeNow(target, ModEffects.control(entry.kind));
        if (target instanceof Mob mob && (entry.kind == Kind.TAUNT || entry.kind == Kind.INCORRECT)) {
            if (mob.getTarget() != null && entry.caster.equals(mob.getTarget().getUUID())) mob.setTarget(null);
            var brain = mob.getBrain();
            if (brain.checkMemory(MemoryModuleType.ATTACK_TARGET, MemoryStatus.VALUE_PRESENT)
                    && brain.getMemory(MemoryModuleType.ATTACK_TARGET).filter(t -> entry.caster.equals(t.getUUID())).isPresent())
                brain.eraseMemory(MemoryModuleType.ATTACK_TARGET);
            if (brain.checkMemory(MemoryModuleType.ANGRY_AT, MemoryStatus.VALUE_PRESENT)
                    && brain.getMemory(MemoryModuleType.ANGRY_AT).filter(entry.caster::equals).isPresent())
                brain.eraseMemory(MemoryModuleType.ANGRY_AT);
        }
    }
}
