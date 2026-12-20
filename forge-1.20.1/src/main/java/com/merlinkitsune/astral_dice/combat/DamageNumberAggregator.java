package com.merlinkitsune.astral_dice.combat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Map;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.network.ModNetwork;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.EventPriority;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

/**
 * 按同一 tick 的目标、收件人和显示组聚合正数的伤害。
 * 各种伤害来源优先使用调用方登记的组别，骰战与额外武器伤害默认使用攻击组，
 * 效果牌、筹码魔法和技能伤害默认使用法伤显示组。
 * 显式标记通过目标和 DamageSource 的实例身份关联本次伤害。
 */
@Mod.EventBusSubscriber(modid = AstralDiceMod.MODID)
public class DamageNumberAggregator {

    /** 攻击力 / 伤害加成类(红)。 */
    public static final int ATTACK_COLOR = 0xFF5555;
    /** 法伤 / 技能伤害类(绿)。 */
    public static final int SPELL_COLOR = 0x7CFC00;

    /** 跳数字的两个组别。颜色即客户端的分槽键(见 {@code client/DamageNumberStore})。 */
    public enum Group {
        ATTACK(ATTACK_COLOR),
        SPELL(SPELL_COLOR);

        private final int color;

        Group(int color) {
            this.color = color;
        }

        public int color() {
            return color;
        }
    }

    /** (entityId, DamageSource 实例身份) → 该次伤害应归入的组别。 */
    private static final Map<Long, Group> TAGS = new HashMap<>();
    /** (entityId, 组别, 收件人, 维度) → 本 tick 的累计值；同一目标同一组别按收件人分槽累计。 */
    private static final Map<PendingKey, Accumulator> PENDING = new HashMap<>();

    private record PendingKey(int entityId, int groupOrdinal, int recipientId, Level level) {
    }

    private DamageNumberAggregator() {
    }

    /**
     * 在调用 {@code hurt(...)} **之前**声明「接下来这一次伤害归入哪个组别」。
     *
     * @param target 受击者
     * @param source **即将**传给 {@code hurt} 的那个伤害源实例(必须同一实例,见类头)
     * @param group  组别
     */
    public static void tag(LivingEntity target, DamageSource source, Group group) {
        if (target == null || source == null || group == null) return;
        if (target.level().isClientSide()) return;
        TAGS.put(tagKey(target.getId(), source), group);
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.isCanceled()) return;
        LivingEntity target = event.getEntity();
        if (target.level().isClientSide()) return;
        record(target, event.getSource(), event.getAmount());
    }

    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        flush();
    }

    /** 取本次伤害的组别并累计。{@code finalDamage} = 本 tick 该次伤害实际扣掉的生命值。 */
    private static void record(LivingEntity target, DamageSource source, float finalDamage) {
        if (finalDamage <= 0.0f) return;
        Group group = classify(target, source);
        if (group == null) return;

        if (!(target.level() instanceof ServerLevel hitLevel)) return;
        ServerPlayer recipient = resolveRecipient(target, source, hitLevel);
        if (recipient == null) return;
        PendingKey pkey = new PendingKey(target.getId(), group.ordinal(), recipient.getId(), hitLevel);
        Accumulator acc = PENDING.get(pkey);
        if (acc == null) {
            // 世界坐标在**首次累计时**冻结:客户端据此锚定,数字不再跟随目标跳动。
            Vec3 anchor = target.getEyePosition().add(0.0, -0.5, 0.0);
            acc = new Accumulator(target, recipient, group, hitLevel, anchor.x, anchor.y, anchor.z);
            PENDING.put(pkey, acc);
        }
        acc.total += finalDamage;
    }

    /** 组别判定:显式标记优先,其次按伤害类型回落,都不命中则返回 {@code null}(不显示)。 */
    private static Group classify(LivingEntity target, DamageSource source) {
        Group tagged = TAGS.remove(tagKey(target.getId(), source));
        if (tagged != null) return tagged;

        // 回落只认「本模组自定义、且由玩家造成」的伤害类型;原版类型一律不显示。
        boolean byPlayer = source.getEntity() instanceof Player && source.getEntity() != target;
        if (!byPlayer) return null;
        if (source.is(ModDamageTypes.COUNTER_DAMAGE) || source.is(ModDamageTypes.DICE_DAMAGE) || source.is(ModDamageTypes.EXTRA_DAMAGE)) {
            return Group.ATTACK;
        }
        if (ModDamageTypes.isMagicDamage(source) || ModDamageTypes.isSkillDamage(source)) {
            return Group.SPELL;
        }
        return null;
    }

    /**
     * 收件人 = 造成伤害的玩家本人（2026-10-08 裁决：跳数字不再广播）。
     * <p>顺序：causing - direct - 受击者本人（生物打玩家时至少当事人可见）。
     */
    private static ServerPlayer resolveRecipient(LivingEntity target, DamageSource source, ServerLevel hitLevel) {
        Player p = playerOf(source);
        if (p instanceof ServerPlayer sp && sp.level() == hitLevel) {
            // Event penalties can hit players outside the source player's tracked area.
            if (!(target instanceof ServerPlayer victim) || sp == victim
                    || !source.is(ModDamageTypes.UNREDUCIBLE_DAMAGE)
                    || hitLevel.getChunkSource().chunkMap.getPlayers(victim.chunkPosition(), false).contains(sp)) {
                return sp;
            }
        }
        if (target instanceof ServerPlayer victim) return victim;
        return null;
    }

    /** 伤害源里的玩家：causing 优先，其次 direct（diceDamage 型只有 direct）。 */
    private static Player playerOf(DamageSource source) {
        if (source.getEntity() instanceof Player causing) return causing;
        if (source.getDirectEntity() instanceof Player direct) return direct;
        return null;
    }

    /** 每 server tick 末尾结算:每 (目标, 组别) 每个收件人各一条包,取整后为该类型的总值。 */
    private static void flush() {
        TAGS.clear();
        if (PENDING.isEmpty()) return;
        var snapshot = new ArrayList<Accumulator>(PENDING.values());
        PENDING.clear();
        for (Accumulator acc : snapshot) {
            int total = Math.round(acc.total);
            // Coordinates refer to the dimension at the time of the hit.
            if (total <= 0 || acc.recipient.level() != acc.hitLevel) continue;
            ModNetwork.DamageNumberMessage.send(acc.recipient, acc.target, total, acc.group.color(), acc.x, acc.y, acc.z);
        }
    }

    private static long tagKey(int entityId, DamageSource source) {
        return ((long) entityId << 32) | (System.identityHashCode(source) & 0xFFFFFFFFL);
    }

    private static final class Accumulator {
        final LivingEntity target;
        final ServerPlayer recipient;
        final Group group;
        final Level hitLevel;
        final double x;
        final double y;
        final double z;
        float total;

        Accumulator(LivingEntity target, ServerPlayer recipient, Group group, Level hitLevel,
                    double x, double y, double z) {
            this.target = target;
            this.recipient = recipient;
            this.group = group;
            this.hitLevel = hitLevel;
            this.x = x;
            this.y = y;
            this.z = z;
        }
    }
}
