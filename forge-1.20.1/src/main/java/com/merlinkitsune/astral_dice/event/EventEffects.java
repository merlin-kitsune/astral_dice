package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.advancement.ShopGoals;

import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.combat.DamageNumberAggregator;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.damage.MoneyBombSource;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.effect.MoneyBombEffect;
import com.merlinkitsune.astral_dice.effect.ProblemDeliveryEffect;
import com.merlinkitsune.astral_dice.effect.ShopBonanzaEffect;
import com.merlinkitsune.astral_dice.mixin.bridge.MoneyBombDeathAccessor;
import com.merlinkitsune.astral_dice.mixin.bridge.ServerPlayerSpawnProtectionAccessor;
import com.merlinkitsune.astral_dice.shop.ChipShopState;
import com.merlinkitsune.starengine.api.astral.event.AstralEvent;
import com.merlinkitsune.starengine.api.astral.event.AstralEventTrigger;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.RandomCardHandler;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import com.merlinkitsune.astral_dice.item.card.DiceCardLoadout;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

/**
 * 12 个事件的**具体效果**（2026-10-10 用户逐条清单；作用对象由分发器按「64 格 ∪ 团队」或收窄口径给出）。
 *
 * <p>口径与暂缓项（如实登记，待用户补充细节）：
 * <ul>
 *   <li>「攻击力 / 防御力」按本模组口径映射：攻击力 = `Attributes.ATTACK_DAMAGE` 的 ADD_VALUE（与 `NetherStarDiceItem` 同款），
 *       防御力 = {@link DiceCombatModifiers#setDefenseArmorBonus}（1 防御 = 1÷护甲系数 护甲）。</li>
 *   <li>带时长的效果用 {@link EventTimerStore} 登记（覆盖/重置语义）；**属性增益是瞬态修饰符**，
 *       到期由计时器回调移除，**不跨重登持久**。</li>
 *   <li>使用原版状态栏显示事件指示器，商店促销按玩家附件中的截止刻恢复显示。</li>
 * </ul>
 */
@net.minecraftforge.fml.common.Mod.EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public final class EventEffects {
    private static final Logger LOGGER = LoggerFactory.getLogger(EventEffects.class);

    private static final String ATK_KEY_PREFIX = "event_atk_";

    private EventEffects() {
    }

    // ────────────────────────── 属性增益工具 ──────────────────────────

    /** 施加/覆盖一个瞬态攻击力修饰符；amount <= 0 表示移除。 */
    private static void setAttack(LivingEntity player, String key, double amount) {
        AttributeInstance attr = player.getAttribute(Attributes.ATTACK_DAMAGE);
        if (attr == null) return;
        // ⚠️ 平台差异:1.20.1 的修饰符以 **UUID** 为键(1.21.1 已改为 ResourceLocation)⇒ 由稳定 key 派生 UUID
        java.util.UUID id = modifierId(key);
        AttributeModifier existing = attr.getModifier(id);
        if (amount <= 0) {
            if (existing != null) attr.removeModifier(id);
            return;
        }
        if (existing == null || existing.getAmount() != amount) {
            attr.removeModifier(id);
            attr.addTransientModifier(new AttributeModifier(id, key, amount, AttributeModifier.Operation.ADDITION));
        }
    }

    /** 由稳定 key 派生修饰符 UUID(1.20.1 口径)。 */
    private static java.util.UUID modifierId(String key) {
        return java.util.UUID.nameUUIDFromBytes(("astral_dice:" + key).getBytes(java.nio.charset.StandardCharsets.UTF_8));
    }

    /** 给生物加一个瞬态攻击力/护甲修饰符(敌对生物用;key 需稳定以便到期移除)。 */
    private static void setMobAttribute(LivingEntity mob, String key, net.minecraft.world.entity.ai.attributes.Attribute attribute, double amount) {
        AttributeInstance attr = mob.getAttribute(attribute);
        if (attr == null) return;
        java.util.UUID id = modifierId(key);
        AttributeModifier existing = attr.getModifier(id);
        if (amount <= 0) {
            if (existing != null) attr.removeModifier(id);
            return;
        }
        if (existing == null || existing.getAmount() != amount) {
            attr.removeModifier(id);
            attr.addTransientModifier(new AttributeModifier(id, key, amount, AttributeModifier.Operation.ADDITION));
        }
    }

    // ────────────────────────── 1. 红温警告:攻击力+5,3:00 ──────────────────────────

    static void heat(LivingEntity actor, int ticks) {
        setAttack(actor, ATK_KEY_PREFIX + "red_heat_warning", ticks > 0 ? 5.0D : 0.0D);
        if (ticks > 0) actor.addEffect(new MobEffectInstance(ModEffects.RED_HEAT_WARNING.get(), ticks, 0, false, false, true));
        else PlayerEffectProtection.removeNow(actor, ModEffects.RED_HEAT_WARNING.get());
    }

    static void speed(LivingEntity actor, int ticks) {
        PlayerEffectProtection.apply(actor, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, ticks, 1, false, true));
    }

    static void storm(LivingEntity actor, int ticks) {
        actor.addEffect(new MobEffectInstance(ModEffects.STORM_APPROACHING.get(), ticks, 0, false, false, true));
    }

    static void delivery(LivingEntity actor, int ticks) {
        PlayerEffectProtection.apply(actor, new MobEffectInstance(ModEffects.PROBLEM_DELIVERY.get(), ticks, 0, false, false, true));
        PlayerEffectProtection.apply(actor, new MobEffectInstance(MobEffects.HUNGER, ticks, 0, false, false));
    }

    static void clearDeliveryIndicator(LivingEntity actor) {
        PlayerEffectProtection.removeNow(actor, ModEffects.PROBLEM_DELIVERY.get());
    }

    static boolean deliveryActive(LivingEntity actor) {
        return actor.hasEffect(ModEffects.PROBLEM_DELIVERY.get());
    }

    public static void redHeatWarning(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                      AstralEventTrigger source, int tier) {
        // 指示器：同名图标的自有 MobEffect ⇒ 原版效果 HUD 双端同步显示
        target.addEffect(new MobEffectInstance(com.merlinkitsune.astral_dice.effect.ModEffects.RED_HEAT_WARNING.get(),
                3600, 0, false, false, true));
        setAttack(target, ATK_KEY_PREFIX + "red_heat_warning", 5.0D);
        EventTimerStore.start(target, event.id(), 3600, p -> setAttack(p, ATK_KEY_PREFIX + "red_heat_warning", 0));
    }

    // ────────────────────────── 2. 疾行:迅捷 II (2:00) ──────────────────────────

    public static void swiftStride(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                   AstralEventTrigger source, int tier) {
        PlayerEffectProtection.apply(target, new MobEffectInstance(MobEffects.MOVEMENT_SPEED, 2400, 1, false, true));
        EventTimerStore.start(target, event.id(), 2400, null);
    }

    // ────────────────────────── 3. 雷暴将至:1 张随机卡牌 + 立即刷一波怪 + 范围内敌对生物攻防 +2,2:00（夜间刷怪 ×2） ──────────────

    public static void stormApproaching(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                        AstralEventTrigger source, int tier) {
        target.addEffect(new MobEffectInstance(com.merlinkitsune.astral_dice.effect.ModEffects.STORM_APPROACHING.get(),
                event.defaultDurationTicks(), 0, false, false, true));
        RandomCardHandler.giveCardTo(target, RandomCardHandler.CardCategory.ALL);
        spawnStormWave(level, target);
    }

    private static final Map<LivingEntity, Long> STORM_MOB_BUFF_UNTIL = new HashMap<>();

    /** After spawning the waves, each affected enemy gets one modifier pair across overlapping player areas. */
    private static void applyStormMobBuffs(AstralEvent event, List<? extends LivingEntity> targets) {
        if (targets.isEmpty() || !(targets.get(0).level() instanceof ServerLevel level)) return;
        Set<LivingEntity> mobs = new HashSet<>();
        for (LivingEntity target : targets) {
            if (target.level() instanceof ServerLevel targetLevel) {
                mobs.addAll(RadiusTargets.find(targetLevel, LivingEntity.class,
                        target.position(), event.radius(), mob -> mob instanceof Enemy));
            }
        }
        if (mobs.isEmpty()) return;

        int duration = event.defaultDurationTicks();
        long expiresAt = level.getGameTime() + duration;
        for (LivingEntity mob : mobs) {
            STORM_MOB_BUFF_UNTIL.put(mob, expiresAt);
            setMobAttribute(mob, "event_storm_atk", Attributes.ATTACK_DAMAGE, 2.0D);
            setMobAttribute(mob, "event_storm_def", Attributes.ARMOR, 2 * DiceCombatModifiers.MOB_ARMOR_PER_DEFENSE);
        }
        EventCardService.schedule(level, duration, ignored -> {
            for (LivingEntity mob : mobs) {
                if (STORM_MOB_BUFF_UNTIL.remove(mob, expiresAt)) {
                    setMobAttribute(mob, "event_storm_atk", Attributes.ATTACK_DAMAGE, 0);
                    setMobAttribute(mob, "event_storm_def", Attributes.ARMOR, 0);
                }
            }
        });
        LOGGER.info("AP_EVENT_EFFECT: storm_approaching:mobs={}:nightSpawnX2=hook", mobs.size());
    }

    // ────────────────────────── 3b. 雷暴将至：立即刷一波怪 ──────────────────────────

    /** 一波怪的数量区间（含端点）。 */
    private static final int WAVE_MIN = 5;
    private static final int WAVE_MAX = 7;
    /** 落点环形：距玩家 8–16 格。 */
    private static final double WAVE_RING_MIN = 8.0D;
    private static final double WAVE_RING_MAX = 16.0D;
    /** 同区域判定半径：玩家 32 格内若有其他玩家，该区域只刷一波。 */
    private static final double WAVE_CLUSTER_RADIUS = 32.0D;
    /** 追加女巫的概率。 */
    private static final float WAVE_WITCH_CHANCE = 0.15F;
    /** 单只怪找落点的最大尝试次数。 */
    private static final int WAVE_PLACE_TRIES = 12;

    /** 本次分发（同一 gameTime）内已刷出的波心；跨 tick 自动清空。 */
    private static long waveTick = Long.MIN_VALUE;
    private static final List<WaveOrigin> WAVE_ORIGINS = new ArrayList<>();

    /** 波心：维度 + 坐标。只按坐标聚类会把不同维度里恰好接近的两个玩家判成同一区域（复核 P3，2026-10-23）。 */
    private record WaveOrigin(net.minecraft.resources.ResourceKey<net.minecraft.world.level.Level> dim,
                              net.minecraft.world.phys.Vec3 pos) {
    }

    /**
     * 在玩家附近刷一波敌怪：5–7 只（僵尸 / 骷髅 / 蜘蛛等概率），另按 {@link #WAVE_WITCH_CHANCE} 追加 1 只女巫。
     *
     * <p>去重口径：玩家半径 32 格内若有其他玩家，则该区域只刷一波 ⇒
     * 同一次事件分发里，与已刷波心相距 ≤32 格的玩家直接跳过（多目标事件不会叠出两波）。
     *
     * <p>僵尸与骷髅一律戴头盔：原版 {@code Zombie#aiStep} / {@code AbstractSkeleton#aiStep}
     * 只按 HEAD 槽是否为空决定要不要点燃，戴头盔即不在白天燃烧。
     */
    static void spawnStormWave(ServerLevel level, LivingEntity player) {
        long now = level.getGameTime();
        if (now != waveTick) {
            waveTick = now;
            WAVE_ORIGINS.clear();
        }
        for (WaveOrigin origin : WAVE_ORIGINS) {
            if (!origin.dim().equals(level.dimension())) continue;
            if (origin.pos().distanceToSqr(player.position()) <= WAVE_CLUSTER_RADIUS * WAVE_CLUSTER_RADIUS) {
                LOGGER.info("AP_EVENT_EFFECT: storm_wave_skip:player={}:reason=nearby_wave", player.getName().getString());
                return;
            }
        }
        int want = WAVE_MIN + level.getRandom().nextInt(WAVE_MAX - WAVE_MIN + 1);
        int placed = 0;
        for (int i = 0; i < want; i++) {
            Mob mob = createWaveMob(level);
            if (mob == null) continue;
            if (placeStormMob(level, player, mob)) placed++;
        }
        int witch = 0;
        if (level.getRandom().nextFloat() < WAVE_WITCH_CHANCE) {
            Mob mob = EntityType.WITCH.create(level);
            if (mob != null && placeStormMob(level, player, mob)) witch++;
        }
        // 只有真的刷出怪才算「本区域已有一波」，否则同区第二个玩家还能补刷
        if (placed + witch > 0) WAVE_ORIGINS.add(new WaveOrigin(level.dimension(), player.position()));
        LOGGER.info("AP_EVENT_EFFECT: storm_wave:player={}:want={}:placed={}:witch={}",
                player.getName().getString(), want, placed, witch);
    }

    /** 候选怪：僵尸 / 骷髅 / 蜘蛛（用户裁决 2026-10-23 只允许这三种）。 */
    private static Mob createWaveMob(ServerLevel level) {
        EntityType<? extends Mob> type = switch (level.getRandom().nextInt(3)) {
            case 0 -> EntityType.ZOMBIE;
            case 1 -> EntityType.SKELETON;
            default -> EntityType.SPIDER;
        };
        return type.create(level);
    }

    /**
     * 在玩家 8–16 格环形内找一个合法落点（无碰撞 + 脚下实心 + 生成阻塞检查），
     * 再补 {@code finalizeSpawn}（装备 / 幼年 / 属性等原生初始化）与头盔；全部尝试失败则丢弃并返回 false。
     *
     * <p>纵向优先取玩家所在高度附近（±4 格），找不到才退到该列地表 —— 洞穴 / 下界基地里也能刷在玩家身边。
     */
    private static boolean placeStormMob(ServerLevel level, LivingEntity player, Mob mob) {
        int baseY = net.minecraft.util.Mth.floor(player.getY());
        for (int attempt = 0; attempt < WAVE_PLACE_TRIES; attempt++) {
            double angle = level.getRandom().nextDouble() * (Math.PI * 2.0D);
            double dist = WAVE_RING_MIN + level.getRandom().nextDouble() * (WAVE_RING_MAX - WAVE_RING_MIN);
            double x = player.getX() + Math.cos(angle) * dist;
            double z = player.getZ() + Math.sin(angle) * dist;
            int y = findSpawnY(level, net.minecraft.util.Mth.floor(x), net.minecraft.util.Mth.floor(z), baseY);
            if (y == Integer.MIN_VALUE) continue;
            mob.moveTo(x, y, z, level.getRandom().nextFloat() * 360.0F, 0.0F);
            if (!level.noCollision(mob)) continue;
            if (!mob.checkSpawnObstruction(level)) continue;
            // ⚠️ 必须直接调 Mob#finalizeSpawn：走 EventHooks.finalizeMobSpawn 会重新派发 FinalizeSpawnEvent
            //    ⇒ 命中本类的「夜间刷怪 ×2」钩子，无限翻倍（复制体还会再复制）。
            mob.finalizeSpawn(level, level.getCurrentDifficultyAt(mob.blockPosition()), MobSpawnType.NATURAL, null, null);
            equipStormHelmet(mob);
            if (level.addFreshEntity(mob)) return true;
            break;
        }
        mob.discard();
        return false;
    }

    /** [baseY-4, baseY+4] 由高到低找「本格空气 + 脚下非空气」；该列都不行再退到地表。找不到返回 {@link Integer#MIN_VALUE}。 */
    private static int findSpawnY(ServerLevel level, int x, int z, int baseY) {
        net.minecraft.core.BlockPos.MutableBlockPos pos = new net.minecraft.core.BlockPos.MutableBlockPos();
        for (int y = baseY + 4; y >= baseY - 4; y--) {
            if (y <= level.getMinBuildHeight() || y >= level.getMaxBuildHeight() - 2) continue;
            if (isSpawnFloor(level, pos.set(x, y, z))) return y;
        }
        int surface = level.getHeight(net.minecraft.world.level.levelgen.Heightmap.Types.MOTION_BLOCKING_NO_LEAVES, x, z);
        if (surface <= level.getMinBuildHeight() || surface >= level.getMaxBuildHeight() - 2) return Integer.MIN_VALUE;
        return isSpawnFloor(level, pos.set(x, surface, z)) ? surface : Integer.MIN_VALUE;
    }

    /** 落点判定：本格是空气、脚下不是空气（水面 / 岩浆 / 树叶上方都算不合格的地面由下游 noCollision 再筛）。 */
    private static boolean isSpawnFloor(ServerLevel level, net.minecraft.core.BlockPos pos) {
        if (!level.isEmptyBlock(pos)) return false;
        return !level.isEmptyBlock(pos.below());
    }

    /** 僵尸 / 骷髅戴头盔（随机配装已有头部装备时不覆盖）；头盔不掉落，避免被刷成铁装备农场。 */
    private static void equipStormHelmet(Mob mob) {
        if (!(mob instanceof net.minecraft.world.entity.monster.Zombie)
                && !(mob instanceof net.minecraft.world.entity.monster.AbstractSkeleton)) {
            return;
        }
        EquipmentSlot head = EquipmentSlot.HEAD;
        if (!mob.getItemBySlot(head).isEmpty()) return;
        ItemStack helmet = new ItemStack(Items.IRON_HELMET);
        // ⚠️ 必须标不可破坏：原版 Zombie#aiStep / AbstractSkeleton#aiStep 在日光点燃判定命中时会给头盔扣耐久
        //    （0.04/tick × 均值 0.5 ⇒ 铁头盔 165 耐久约 6.9 分钟直射日光后碎掉、随即点燃）。
        //    1.20.1 的 Unbreakable 仍是 NBT 布尔：ItemStack#isDamageableItem() 遇它为假 ⇒ 不扣耐久且不点燃。
        helmet.getOrCreateTag().putBoolean("Unbreakable", true);
        mob.setItemSlot(head, helmet);
        mob.setDropChance(head, 0.0F);
    }

    // ────────────────────────── 4. 取长补短：血量最低者 +6、最高者 -6（集合层结算） ──────────────────────────

    /**
     * 集合层结算（由 {@link AstralEventDispatcher} 在逐目标施加之后调用）：
     * 取受影响玩家中生命值**最低**者 +6、**最高**者 -6（均以 0 为下限）。
     * 2026-10-27（N4 修复）：伤害走正常结算，替代原来的 setHealth 旁路（见
     * {@link #hurtAsEventCardPenalty}）⇒ 会派发伤害事件、可致死、带触发者归因。
     * 同一人可以同时是最低和最高，按先治疗、后伤害的顺序结算。
     */
    public static void learnFromOthersApply(Player triggerer, List<Player> targets) {
        compareHealth(triggerer, targets);
    }

    private static void compareHealth(LivingEntity triggerer, List<? extends LivingEntity> targets) {
        if (targets.isEmpty()) return;
        LivingEntity lowest = null;
        LivingEntity highest = null;
        List<? extends LivingEntity> group = List.copyOf(targets);
        for (LivingEntity p : group) {
            if (lowest == null || p.getHealth() < lowest.getHealth()) lowest = p;
            if (highest == null || p.getHealth() > highest.getHealth()) highest = p;
        }
        if (lowest == null || highest == null) return;
        // 用户裁决 2026-10-10：**先治疗、1 秒后再伤害**；无论受影响人数（哪怕只有一人也先 +6 再 −6）。
        final LivingEntity healed = lowest;
        final LivingEntity damaged = highest;
        healed.heal(6.0F);
        LOGGER.info("AP_EVENT_EFFECT: learn_from_others:heal={}", healed.getName().getString());
        if (healed.level() instanceof ServerLevel lvl) {
            var beneficiary = GlobalEventService.Origin.capture(damaged);
            var origin = GlobalEventService.Origin.capture(triggerer);
            EventCardService.schedule(lvl, 20, scheduledLevel -> {
                LivingEntity recipient = beneficiary.find(scheduledLevel);
                if (recipient != null && recipient.isAlive()) {
                    hurtAsEventCardPenalty((ServerLevel) recipient.level(), origin.find(scheduledLevel), recipient, 6.0F, "learn_from_others");
                    LOGGER.info("AP_EVENT_EFFECT: learn_from_others:damage={}", recipient.getName().getString());
                }
            });
        }
        LOGGER.info("AP_EVENT_EFFECT: learn_from_others:low={}:high={}", lowest.getName().getString(),
                (group.size() == 1 || lowest == highest ? "-" : highest.getName().getString()));
    }

    /**
     * 分发器后置钩子：按受影响集合结算取长补短、拥挤通道和雷暴将至的怪物加成。
     *
     * @param triggerer 事件触发者，作为惩罚伤害的 causing entity（{@code EventCardService} 的
     *                  延迟回调里仍持调用当下的实体引用；离线也安全，只影响归因）
     */
    public static void afterDispatch(Player triggerer, AstralEvent event, List<Player> targets) {
        afterGlobal(triggerer, event, targets, List.of());
    }

    static void afterGlobal(LivingEntity triggerer, AstralEvent event, List<Player> players, List<LivingEntity> companions) {
        if (!AstralEventIds.LEARN_FROM_OTHERS.equals(event.id()) && !AstralEventIds.CROWDED_PASSAGE.equals(event.id())
                && !AstralEventIds.STORM_APPROACHING.equals(event.id())) return;
        List<LivingEntity> targets = new ArrayList<>(players);
        targets.addAll(companions);
        if (targets.remove(triggerer)) targets.add(0, triggerer);
        if (AstralEventIds.LEARN_FROM_OTHERS.equals(event.id())) {
            compareHealth(triggerer, targets);
        } else if (AstralEventIds.CROWDED_PASSAGE.equals(event.id())) {
            crowdedPassage(targets);
        } else if (AstralEventIds.STORM_APPROACHING.equals(event.id())) {
            applyStormMobBuffs(event, targets);
        }
    }

    // ────────────────────────── 「雷暴将至」夜间刷怪数量 ×2（用户裁决 3；2026-10-23 修复口径） ──────────────────────────

    /**
     * 夜间、且**存在带「雷暴将至」指示器的玩家**时，把敌对生物的**自然刷新**再来一只（数量 ×2）。
     *
     * <p>用平台刷怪收尾事件实现（非 mixin）：1.20.1 = {@code MobSpawnEvent.FinalizeSpawn}。
     *
     * <p>2026-10-23 修复：
     * <ol>
     *   <li>只认 {@link MobSpawnType#NATURAL} —— 刷怪笼 / {@code /summon} / 结构生成 / 袭击波次 /
     *       僵尸增援 / 村民转化一律不翻倍；</li>
     *   <li>已被取消（cancel 或 {@code setSpawnCancelled}）的生成跳过；</li>
     *   <li>复制体补 {@code finalizeSpawn}（否则丢拾取战利品 / 幼年 / 鸡骑士 / 难度装备等初始化）；</li>
     *   <li>落点先做碰撞与生成阻塞校验，候选位都不可用则不刷第二只。</li>
     * </ol>
     */
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onFinalizeSpawn(net.minecraftforge.event.entity.living.MobSpawnEvent.FinalizeSpawn event) {
        if (event.getSpawnType() != MobSpawnType.NATURAL) return;
        if (event.isCanceled() || event.isSpawnCancelled()) return;
        // 1.20.1 的 MobSpawnEvent.FinalizeSpawn#getEntity() 已声明为 Mob ⇒ 直接 instanceof Enemy 判定
        Mob mob = event.getEntity();
        if (!(mob instanceof Enemy)) return;
        if (!(mob.level() instanceof ServerLevel level)) return;
        if (!level.isNight()) return;
        if (!hasStormWatcherNear(level, mob)) return;
        net.minecraft.world.entity.Entity created = mob.getType().create(level);
        if (!(created instanceof Mob copy)) {
            if (created != null) created.discard();
            return;
        }
        if (!placeStormCopy(level, mob, copy)) {
            copy.discard();
            return;
        }
        LOGGER.info("AP_EVENT_EFFECT: storm_night_spawn_x2:type={}", mob.getType());
    }

    /** 在原生成点附近（含原位共 7 个候选）找合法落点，并补 finalizeSpawn 后入世；全部不合法返回 false。 */
    private static boolean placeStormCopy(ServerLevel level, Mob origin, Mob copy) {
        double[][] offsets = {{1.0D, 0.0D}, {-1.0D, 0.0D}, {0.0D, 1.0D}, {0.0D, -1.0D},
                              {1.0D, 1.0D}, {-1.0D, -1.0D}, {0.0D, 0.0D}};
        for (double[] offset : offsets) {
            copy.moveTo(origin.getX() + offset[0], origin.getY(), origin.getZ() + offset[1],
                    origin.getYRot(), origin.getXRot());
            if (!level.noCollision(copy)) continue;
            if (!copy.checkSpawnObstruction(level)) continue;
            // 同上：直接调 Mob#finalizeSpawn，禁止走 EventHooks.finalizeMobSpawn（会递归触发本事件）
            copy.finalizeSpawn(level, level.getCurrentDifficultyAt(copy.blockPosition()), MobSpawnType.NATURAL, null, null);
            if (level.addFreshEntity(copy)) return true;
        }
        return false;
    }

    /** 附近（64 格内）是否有玩家正处于「雷暴将至」状态。 */
    private static boolean hasStormWatcherNear(ServerLevel level, LivingEntity mob) {
        for (Player p : RadiusTargets.find(level, Player.class, mob.position(), 64.0D, e -> true)) {
            if (p.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.STORM_APPROACHING.get())) return true;
        }
        return false;
    }

    // ────────────────────────── 计时器惰性到期(每 10 tick) ──────────────────────────

    /**
     * 服务端玩家 tick:每 10 tick 做一次**惰性到期检测** —— 到期回调(撤销属性增益、解除治疗封锁)在此触发。
     *
     * <p>平台差异:1.20.1 是 {@code TickEvent.PlayerTickEvent}(需判 {@code phase == END}),1.21.1 是 {@code PlayerTickEvent.Post}。
     */
    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onPlayerTick(net.minecraftforge.event.TickEvent.PlayerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        if (!(event.player instanceof ServerPlayer player)) return;
        sweepTimers(player);
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onServerTick(net.minecraftforge.event.TickEvent.ServerTickEvent event) {
        if (event.phase != net.minecraftforge.event.TickEvent.Phase.END) return;
        EventCardService.drain(event.getServer());
    }

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onServerStopped(net.minecraftforge.event.server.ServerStoppedEvent event) {
        EventCardService.clear(event.getServer());
        STORM_MOB_BUFF_UNTIL.keySet().removeIf(mob ->
                mob.level() instanceof ServerLevel level && level.getServer() == event.getServer());
    }

    private static void sweepTimers(ServerPlayer player) {
        if (player.tickCount % 10 != 0) return;
        syncShopBonanzaIndicator(player);
        for (ResourceLocation id : EventTimerStore.activeEventIds(player)) {
            EventTimerStore.remaining(player, id);
        }
    }

    // ────────────────────────── 治疗失效拦截（问题外卖 15s） ──────────────────────────

    @net.minecraftforge.eventbus.api.SubscribeEvent
    public static void onHeal(net.minecraftforge.event.entity.living.LivingHealEvent event) {
        if (isHealBlocked(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    // ────────────────────────── 5. 商店大酬宾:商店出售卡牌 +2,5:00 ──────────────────────────

    public static void shopBonanza(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                   AstralEventTrigger source, int tier) {
        long until = level.getGameTime() + ShopBonanzaEffect.DURATION_TICKS;
        ModAttachments.setShopPromotionUntil(target, until);
        if (target instanceof ServerPlayer player) {
            syncShopBonanzaIndicator(player);
        }
        LOGGER.info("AP_EVENT_EFFECT: shop_bonanza:until={}", until);
    }

    /** 促销期间显示原截止刻，重生或重登后按剩余时间重建图标。 */
    private static void syncShopBonanzaIndicator(ServerPlayer player) {
        if (!player.isAlive()) return;
        long remaining = ModAttachments.getShopPromotionUntil(player) - player.level().getGameTime();
        var effect = ModEffects.SHOP_BONANZA.get();
        MobEffectInstance displayed = player.getEffect(effect);
        if (remaining <= 0L) {
            if (displayed != null) PlayerEffectProtection.removeNow(player, effect);
            return;
        }
        int duration = (int) Math.min(Integer.MAX_VALUE, remaining);
        if (displayed == null || Math.abs((long) displayed.getDuration() - duration) > 1L) {
            if (displayed != null) PlayerEffectProtection.removeNow(player, effect);
            PlayerEffectProtection.apply(player, new MobEffectInstance(effect, duration, 0, false, false, true));
        }
    }

    // ────────────────────────── 6. 手牌抹杀:抹除骰子上的全部卡牌和物品栏里随机一张卡牌 ──────────────────────────

    public static void handErasure(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                   AstralEventTrigger source, int tier) {
        int equippedErased = DiceCardLoadout.eraseAll(TemporaryCardUtil.findEquippedDice(target));
        LOGGER.info("AP_EVENT_EFFECT: hand_erasure:equipped={}:target={}",
                equippedErased, target.getName().getString());
        List<Integer> cardSlots = new ArrayList<>();
        for (int i = 0; i < target.getInventory().getContainerSize(); i++) {
            if (ModItems.isCardItem(target.getInventory().getItem(i))) cardSlots.add(i);
        }
        if (cardSlots.isEmpty()) {
            LOGGER.info("AP_EVENT_EFFECT: hand_erasure:no_card:target={}", target.getName().getString());
            return;
        }
        int slot = cardSlots.get(target.getRandom().nextInt(cardSlots.size()));
        // 用户裁决 2026-10-10：抹杀 = 手牌**直接消失**（不再丢到地上）
        // 一次只抹掉 **1 张**。卡牌可堆叠（CardItem = stacksTo(16)），
        // 旧写法 removeItemNoUpdate(slot) 会把命中槽的**整栈**一次性清空（用户报“丢 1 张却整组消失”）。
        ItemStack stack = target.getInventory().getItem(slot);
        if (stack.isEmpty()) return;
        ItemStack erased = stack.copy();
        stack.shrink(1);
        if (stack.isEmpty()) {
            target.getInventory().setItem(slot, ItemStack.EMPTY);
        } else {
            target.getInventory().setChanged();
        }
        LOGGER.info("AP_EVENT_EFFECT: hand_erasure:erased={}:remaining={}:target={}",
                erased.getItem(), stack.getCount(), target.getName().getString());
    }

    // ────────────────────────── 7. 天崩地裂:立即 4 点伤害 ──────────────────────────

    public static void worldCollapse(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                     AstralEventTrigger source, int tier) {
        worldCollapse(level, (LivingEntity) triggerer, target, event, source, tier);
    }

    static void worldCollapse(ServerLevel level, LivingEntity triggerer, Player target, AstralEvent event,
                                     AstralEventTrigger source, int tier) {
        // N5：4 点惩罚改走带归因的惩罚型类型（与 -8 / 2 点同一口径，见 hurtAsEventCardPenalty）。
        hurtAsEventCardPenalty(level, triggerer, target, 4.0F, "world_collapse");
    }

    // ────────────────────────── 8. 天降之物:1 张随机卡牌 + 3 星币 ──────────────────────────

    public static void giftFromSky(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                   AstralEventTrigger source, int tier) {
        RandomCardHandler.giveCardTo(target, RandomCardHandler.CardCategory.ALL);
        // **直接复用本仓「玩家收入星币」的既有代码路径**，不自造钱包分支。
        // 漏斗链路：ResourceConversion#giveItem → StarCoinCurrency#tryAbsorbIntoWallet
        //   → StarEngineEconomy#deposit（入账）+ StarCoinBalanceSync#notifyChanged（立即推余额）；
        // 「获得即入钱包」关闭 / 账本不可用时，漏斗内部自动回退物品栏（满则掉落）。
        giveCoins(target, 3);
        LOGGER.info("AP_EVENT_EFFECT: gift_from_sky:plus=3:target={}", target.getName().getString());
    }

    /** 金钱炸弹致死时，阻止原版死亡流程复用先前的攻击记录。 */
    @net.minecraftforge.eventbus.api.SubscribeEvent(priority = net.minecraftforge.eventbus.api.EventPriority.LOWEST)
    public static void onMoneyBombDeath(net.minecraftforge.event.entity.living.LivingDeathEvent event) {
        if (event.isCanceled() || !(MoneyBombSource.hitsSelf(event.getSource(), event.getEntity())
                || event.getSource().is(ModDamageTypes.MONEY_BOMB))) return;
        LivingEntity victim = event.getEntity();
        victim.setLastHurtByMob(null);
        MoneyBombDeathAccessor credit = (MoneyBombDeathAccessor) victim;
        credit.astralDice$setLastHurtByPlayer(null);
        credit.astralDice$setLastHurtByPlayerTicks(0);
    }

    public static void moneyBomb(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                 AstralEventTrigger source, int tier) {
        if (target == triggerer && target instanceof ServerPlayer player) {
            MoneyBombEffect.arm(player);
        }
    }

    public static void chipClearance(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                     AstralEventTrigger source, int tier) {
        ShopGoals.clearance(target);
        ChipShopState.store(target, ChipShopState.get(target).withClearanceReward());
    }

    // ────────────────────────── 9. 天使降临:4 点治疗 ──────────────────────────

    public static void angelDescent(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                    AstralEventTrigger source, int tier) {
        target.heal(4.0F);
    }

    // ────────────────────────── 10. 问题外卖:0/5/10 秒各受 2 点伤害，饥饿与治疗封锁 15 秒 ──────────────────────────

    public static void problemDelivery(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                       AstralEventTrigger source, int tier) {
        problemDelivery(level, (LivingEntity) triggerer, target, event, source, tier);
    }

    static void problemDelivery(ServerLevel level, LivingEntity triggerer, Player target, AstralEvent event,
                                       AstralEventTrigger source, int tier) {
        int duration = ProblemDeliveryEffect.DURATION_TICKS;
        var cycle = new ProblemDeliveryCycle(event.id(), target, triggerer, target.level().getGameTime() + duration);
        EventTimerStore.start(target, event.id(), duration, cycle::expire);
        var deliveryEffect = ModEffects.PROBLEM_DELIVERY.get();
        PlayerEffectProtection.apply(target, new MobEffectInstance(deliveryEffect,
                duration, 0, false, false, true));
        PlayerEffectProtection.apply(target, new MobEffectInstance(MobEffects.HUNGER, duration, 0, false, false));
        setHealBlocked(target, true);
        cycle.hit(level, target, triggerer);
        LOGGER.info("AP_EVENT_EFFECT: problem_delivery:healBlocked=true:target={}", target.getName().getString());
    }

    /** 每轮只保留一笔待结算伤害，离线或重登保护期间的延迟也计入原到期刻。 */
    private static final class ProblemDeliveryCycle {
        private final ResourceLocation eventId;
        private final UUID targetId;
        private final GlobalEventService.Origin origin;
        private final long expiresAt;
        private int remainingHits = 5;
        private boolean expired;

        private ProblemDeliveryCycle(ResourceLocation eventId, Player target, LivingEntity triggerer, long expiresAt) {
            this.eventId = eventId;
            this.targetId = target.getUUID();
            this.origin = GlobalEventService.Origin.capture(triggerer);
            this.expiresAt = expiresAt;
        }

        private void expire(Player player) {
            expired = true;
            setHealBlocked(player, false);
        }

        private void hit(ServerLevel level, Player target, LivingEntity triggerer) {
            if (expired || level.getGameTime() >= expiresAt) return;
            if (target == null) {
                schedule(level, 1);
                return;
            }
            if (!target.isAlive() || target.isSpectator() || !target.hasEffect(ModEffects.PROBLEM_DELIVERY.get())
                    || !EventTimerStore.isActive(target, eventId)) return;

            if (target instanceof ServerPlayer player) {
                int protection = ((ServerPlayerSpawnProtectionAccessor) player).astralDice$getSpawnInvulnerableTime();
                if (protection > 0) {
                    schedule(level, protection);
                    return;
                }
            }

            hurtAsEventCardPenalty((ServerLevel) target.level(), triggerer, target, 2.0F, "problem_delivery");
            if (--remainingHits > 0) schedule(level, ProblemDeliveryEffect.DAMAGE_INTERVAL_TICKS);
        }

        private void schedule(ServerLevel level, int delay) {
            if (level.getGameTime() + delay >= expiresAt) return;
            EventCardService.schedule(level, delay, scheduledLevel -> {
                var players = scheduledLevel.getServer().getPlayerList();
                LivingEntity triggerer = origin.find(scheduledLevel);
                hit(scheduledLevel, players.getPlayer(targetId), triggerer);
            });
        }
    }

    // ────────────────────────── 11. 拥挤通道:所有受影响玩家传送到随机一名受影响玩家所在位置 ──────────────────────────

    private static void crowdedPassage(List<? extends LivingEntity> targets) {
        if (targets.isEmpty()) return;
        LivingEntity anchor = targets.get(targets.get(0).getRandom().nextInt(targets.size()));
        if (!(anchor.level() instanceof ServerLevel destination)) return;
        var position = anchor.position();
        LOGGER.info("AP_EVENT_EFFECT: crowded_passage:anchor={}", anchor.getName().getString());
        for (LivingEntity target : targets) {
            if (target == anchor || ClaudeBanEffect.banned(target)) continue;
            if (target instanceof ServerPlayer player && target.level() != destination) {
                player.teleportTo(destination, position.x, position.y, position.z, player.getYRot(), player.getXRot());
            } else if (target.level() != destination) {
                target.teleportTo(destination, position.x, position.y, position.z, java.util.Set.of(),
                        target.getYRot(), target.getXRot());
            } else {
                target.teleportTo(position.x, position.y, position.z);
            }
            LOGGER.info("AP_EVENT_EFFECT: crowded_passage:moved={}", target.getName().getString());
        }
    }

    // ────────────────────────── 12. 战斗爽:1 张「攻击-特大」 ──────────────────────────

    public static void battleFrenzy(ServerLevel level, Player triggerer, Player target, AstralEvent event,
                                    AstralEventTrigger source, int tier) {
        RandomCardHandler.giveFixedCardTo(target, ModItems.ATTACK_CARD_EPIC.get());
    }

    // ────────────────────────── 事件牌惩罚伤害：唯一口径（N4 / N5，2026-10-27） ──────────────────────────

    /**
     * 事件牌「惩罚性扣血」的**唯一出口**。三处点数（6 / 4 / 2）全部走这里 ⇒ 类型与归因不可能漂移。
     *
     * <p><b>为什么是这个伤害类型</b>（{@code astral_dice:unreducible_damage}，数据见
     * {@code data/minecraft/tags/damage_type/*.json}，两线逐字节一致）：
     * <ul>
     *   <li>在 {@code bypasses_armor} / {@code bypasses_enchantments} / {@code bypasses_resistance} 内
     *       ⇒ 护甲值 / 盔甲韧性 / 保护类附魔 / 抗性提升**全部跳过**。事件牌惩罚是「明码标价的点数」，
     *       若被减伤削成 2、4 点就不叫惩罚（旧实现 {@code damageSources().generic} 会被全部削减）；</li>
     *   <li>在 {@code bypasses_cooldown} 内 ⇒ 不受 0.5s（10t）受击无敌帧约束。原版
     *       {@code LivingEntity#hurt} 在 {@code invulnerableTime > 10.0F && !source.is(BYPASSES_COOLDOWN)}
     *       且 {@code amount <= lastHurt} 时**直接 return false** ⇒ 旧实现在战斗中可能整段被吞；</li>
     *   <li>**不**在 {@code bypasses_invulnerability} 内 ⇒ 创造模式 / 重生无敌期照旧免疫（与
     *       {@code astral_dice:card_cost} 同口径；原版 {@code Player#hurt} 的 {@code abilities.invulnerable}
     *       判定独立于此，先于任何减伤）；</li>
     *   <li>走 {@code hurt(...)} 而非 {@code setHealth} ⇒ 派发完整伤害事件链（受伤反馈 / 护盾类保命
     *       钩子 / 死亡 {@code LivingDeathEvent}）。旧实现直接把血量改小，不派发伤害事件、也不调
     *       {@code die()}（原版 {@code die()} 只由 {@code hurt()} 与 {@code handleEntityEvent(3)} 触发）
     *       ⇒ 打到 0 血不死，掉进 {@code tickDeath()} 异常路径。</li>
     * </ul>
     *
     * <p>触发者可参与玩家 PvP 时保留触发者归因。服务器或队伍禁止互伤时由事件归因，
     * 使惩罚能作用于所有已选中的玩家。直接伤害实体为空，避免触发近战结算。
     *
     * <p><b>跳字</b>：显式 {@link com.merlinkitsune.astral_dice.combat.DamageNumberAggregator#tag} 登记为
     * SPELL（绿）—— 该聚合器的类型回落表只认 dice / extra / card_spell / skill 四种，
     * {@code unreducible_damage} 不登记就**不会显示**；这是本入口唯一需要额外补的一步。
     *
     * @param amount 惩罚点数（8 / 4 / 2）
     * @param tag    机器行标记，仅用于日志取证
     * @return {@code hurt(...)} 的返回值（false = 被免疫 / 无敌帧拒绝）
     */
    static boolean hurtAsEventCardPenalty(ServerLevel level, LivingEntity triggerer, LivingEntity target,
                                                  float amount, String tag) {
        if (level == null || target == null || amount <= 0.0F) return false;
        LivingEntity causing = triggerer instanceof Player caster && target instanceof Player player
                ? (player.canHarmPlayer(caster) ? caster : null)
                : com.merlinkitsune.astral_dice.apiimpl.ActorTargets.mayDamage(triggerer, target) ? triggerer : null;
        DamageSource source = ModDamageTypes.unreducibleDamage(level, causing);
        DamageNumberAggregator.tag(target, source, DamageNumberAggregator.Group.SPELL);
        boolean applied = target.hurt(source, amount);
        LOGGER.info("AP_EVENT_PENALTY: tag={}:target={}:causing={}:amount={}:hurt={}",
                tag, target.getName().getString(), causing == null ? "event" : causing.getName().getString(), amount, applied);
        return applied;
    }

    // ────────────────────────── 工具 ──────────────────────────

    /**
     * 发星币：**唯一走全模组中央漏斗** {@link com.merlinkitsune.astral_dice.resource.ResourceConversion#giveItem}
     * （= 既有「玩家收入星币」路径）。
     *
     * <p>漏斗内部：钱包启用且「获得即入钱包」打开 ⇒
     * {@code tryAbsorbIntoWallet} 折算进钱包（{@code StarEngineEconomy#deposit} 入账 +
     * {@code StarCoinBalanceSync#notifyChanged} 立即同步余额），物品栏**不**新增星币物品；
     * 否则回退 {@code getInventory().add}（满则掉落）。禁止各处再直接 {@code getInventory().add}。
     */
    private static void giveCoins(Player player, int count) {
        com.merlinkitsune.astral_dice.resource.ResourceConversion.giveItem(
                player, new ItemStack(ModItems.STAR_COIN.get(), count));
    }

    /** 治疗失效标记(15 秒;由 {@link #onHeal} 拦截)。 */
    private static final java.util.Set<UUID> HEAL_BLOCKED = new java.util.HashSet<>();

    static void setHealBlocked(Player player, boolean blocked) {
        if (blocked) {
            HEAL_BLOCKED.add(player.getUUID());
        } else {
            HEAL_BLOCKED.remove(player.getUUID());
        }
    }

    public static boolean isHealBlocked(LivingEntity target) {
        return target instanceof Player player ? isHealBlocked(player) : CompanionEvents.healBlocked(target);
    }

    public static boolean isHealBlocked(Player player) {
        return HEAL_BLOCKED.contains(player.getUUID());
    }
}
