package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.advancement.Attempt;
import com.merlinkitsune.astral_dice.advancement.TrialGoals;
import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.effect.ClaudeBanEffect;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.combat.SherryThrowManager;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.SherryReasoningEffect;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import java.util.Set;
import java.util.WeakHashMap;
import com.merlinkitsune.starengine.combat.PartyRelations;

/** 怪力侦探使用独立的目标记录，按首次命中累计推理时间。 */
@EventBusSubscriber(modid = AstralDiceMod.MODID)
public class SherrySignItem extends BaseSignItem {

    /** 立牌注册 id(锁定态/调试用) */
    public static final String SIGN_ID = AstralDiceMod.MODID + ":sherry_sign";

    /** 「推理时间」基础上限 */
    public static final int MAX_REASONING = 4;
    public static final int THROW_BONUS_THRESHOLD = 4;
    /** 限制每名玩家的目标记录数量，防止长时间游戏后记录无限增长。 */
    public static final int MAX_TRACKED_TARGETS = 256;
    /** 主动投掷范围(格) */
    public static final double THROW_RADIUS = 12.0D;

    static {
        com.merlinkitsune.starengine.target.TargetSelectionRegistry.register(
                new com.merlinkitsune.starengine.target.TargetSelectionAction() {
                    @Override
                    public String id() {
                        return com.merlinkitsune.astral_dice.target.GroundTargetActions.SHERRY_ACTION;
                    }

                    @Override
                    public com.merlinkitsune.starengine.api.target.TargetType targetType() {
                        return com.merlinkitsune.starengine.api.target.TargetType.ENEMY_OR_RIVAL;
                    }

                    @Override
                    public double radius() {
                        return AIM_MAX_DISTANCE;
                    }

                    @Override
                    public void apply(net.minecraft.server.level.ServerPlayer player, LivingEntity target) {
                        // 地面选点技能走 confirmGroundThrow，此处仅占位满足注册契约。
                    }
                });
    }

    @Override
    protected String selectorActionId() {
        return com.merlinkitsune.astral_dice.target.GroundTargetActions.SHERRY_ACTION;
    }

    /** 供客户端 3D 定位标与服务端共用：沿玩家视线解析 1–6 格内合法落点。 */
    public static Vec3 resolveAimGround(LivingEntity caster) {
        if (caster == null) return null;
        return resolveAlongDirection(caster, caster.getLookAngle(), true);
    }

    /** 两段式地面选点确认（R2）：校验落点并投掷施法者周围 12 格内可见敌对目标。 */
    public static boolean confirmGroundThrow(ServerPlayer player, Vec3 requestedAim) {
        if (player == null || requestedAim == null || player.level().isClientSide() || !isEquipped(player)) return false;
        Level level = player.level();
        Vec3 checked = groundBelow(level, player, requestedAim.x, requestedAim.z);
        if (checked == null) {
            sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.sherry_bad_ground");
            return false;
        }
        double distXZ = Math.hypot(checked.x - player.getX(), checked.z - player.getZ());
        if (distXZ > AIM_MAX_DISTANCE + 0.75D) {
            sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.sherry_bad_ground");
            return false;
        }
        List<LivingEntity> targets = findThrowTargets(player);
        if (targets.isEmpty()) {
            sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.sherry_no_target");
            return false;
        }
        int thrown = castThrowTo(player, targets, checked);
        if (thrown <= 0) {
            sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.sherry_no_target");
            return false;
        }
        recordActiveCooldown(player, SIGN_ID);
        com.merlinkitsune.astral_dice.item.chip.CurrentCoreChipItem.onActiveSkillUsed(player);
        sendSignActionBar(player, "msg.astral_dice.sherry_throw", thrown);
        return true;
    }
    /** 向内搜索落点的最小距离，单位为格。 */
    public static final double AIM_MIN_DISTANCE = 1.0D;
    /** 最大投掷距离，准星未命中地面时也使用此距离。 */
    public static final double AIM_MAX_DISTANCE = 6.0D;
    /** 遇到障碍时向玩家方向回退的步长。 */
    public static final double DROP_STEP = 1.0D;
    /** 落点上方所需的净空高度，单位为格。 */
    public static final double DROP_CLEARANCE = 3.0D;

    /** 多目标落点的最小间距。关闭 AI 后原版仍会推开碰撞箱重叠的生物。 */
    public static final double DROP_SPACING = 1.1D;
    /** 在最宽目标的碰撞箱外预留的间距。 */
    public static final double DROP_SPACING_MARGIN = 0.3D;
    /** 以 {@link #DROP_SPACING} 为步长搜索的最大圈数。 */
    public static final int DROP_MAX_RING = 3;
    /** 向后搜索的最大偏移，避免投到玩家身后。 */
    public static final int DROP_MAX_BACK = 1;
    /** 面前 {@value #AIM_MIN_DISTANCE}–{@value #AIM_MAX_DISTANCE} 格内**均无可落地面**时 {@link #castThrow} 的返回值 */
    public static final int THROW_BAD_GROUND = -1;
    /** 落地基础伤害 */
    public static final int THROW_BASE_DAMAGE = 2;
    /** 「推理时间」满层时的额外伤害 */
    public static final int THROW_BONUS_DAMAGE = 5;
    /** 「侦探出击」计层所需的目标最大生命值门槛 */
    public static final float HIGH_HEALTH_THRESHOLD = 20.0F;
    /** 人偶师立牌注册 id(尚未落地 ⇒ 用字符串匹配,见类 javadoc) */
    public static final String HANNA_SIGN_ID = AstralDiceMod.MODID + ":hanna_sign";
    private static final Set<LivingEntity> ACTIVE_COMPANION_SHERRY = Collections.newSetFromMap(new WeakHashMap<>());

    public SherrySignItem(Properties properties) {
        super(properties);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  「推理时间」层数(真值 = 附件;效果只是镜像)
    // ══════════════════════════════════════════════════════════════════════════

    /** 此立牌的「推理时间」层数上限。 */
    public static int maxReasoning(ItemStack stand) {
        return SignSkillUpgrade.SHERRY_REASONING_CAP.value(stand, MAX_REASONING);
    }

    public static int maxReasoning(Player holder) {
        return maxReasoning((LivingEntity) holder);
    }

    public static int maxReasoning(LivingEntity holder) {
        return holder != null && CurioSlotUtil.hasAnyCurioMatching(holder, stack -> maxReasoning(stack) > MAX_REASONING)
                ? SignSkillUpgrade.SHERRY_REASONING_CAP.upgradedValue() : MAX_REASONING;
    }

    private static int minimumReasoning(LivingEntity holder, int value) {
        return value < EmaSignItem.SHERRY_MINIMUM_LAYERS
                && SignEquipCheck.isEquipped(holder, ModItems.SHERRY_SIGN.get()) && EmaSignItem.hasTeammate(holder)
                ? EmaSignItem.SHERRY_MINIMUM_LAYERS : 0;
    }

    public static int getLayers(Player holder) {
        return getLayers((LivingEntity) holder);
    }

    public static int getLayers(LivingEntity holder) {
        if (holder == null) return 0;
        int layers = ModAttachments.getSherryReasoningLayers(holder);
        int capped = layers <= MAX_REASONING ? layers : Math.min(layers, maxReasoning(holder));
        return Math.max(minimumReasoning(holder, capped), capped);
    }

    /** 直接写入层数(夹逼到 0..MAX;同时刷新 HUD 镜像) */
    public static void setLayers(Player holder, int value) {
        setLayers((LivingEntity) holder, value);
    }

    public static void setLayers(LivingEntity holder, int value) {
        if (holder == null || holder.level().isClientSide()) return;
        int clamped = Math.max(0, Math.min(maxReasoning(holder), value));
        ModAttachments.setSherryReasoningLayers(holder, clamped);
        int effective = Math.max(minimumReasoning(holder, clamped), clamped);
        SherryReasoningEffect.mirror(holder, effective, effective > clamped);
    }

    /** 层数增减(夹逼;同时刷新 HUD 镜像) */
    public static void addLayers(Player holder, int amount) {
        addLayers((LivingEntity) holder, amount);
    }

    public static void addLayers(LivingEntity holder, int amount) {
        if (holder == null || amount == 0) return;
        setLayers(holder, ModAttachments.getSherryReasoningLayers(holder) + amount);
    }

    /** 实体是否佩戴怪力侦探立牌 */
    public static boolean isEquipped(Player player) {
        return isEquipped((LivingEntity) player);
    }

    public static boolean isEquipped(LivingEntity holder) {
        return SignEquipCheck.isEquipped(holder, ModItems.SHERRY_SIGN.get());
    }

    public static void trackCompanion(LivingEntity holder) {
        if (holder != null && !(holder instanceof Player) && !holder.level().isClientSide()) {
            ACTIVE_COMPANION_SHERRY.add(holder);
        }
    }

    public static void untrackCompanion(LivingEntity holder) {
        if (holder != null) {
            ACTIVE_COMPANION_SHERRY.remove(holder);
        }
    }

    @Override
    public void onEquip(top.theillusivec4.curios.api.SlotContext slotContext, ItemStack prevStack, ItemStack stack) {
        super.onEquip(slotContext, prevStack, stack);
        LivingEntity holder = slotContext.entity();
        if (holder != null && !(holder instanceof Player) && !holder.level().isClientSide()
                && "stand".equals(slotContext.identifier()) && !slotContext.cosmetic()) {
            trackCompanion(holder);
        }
    }

    @Override
    protected void onCurioTick(top.theillusivec4.curios.api.SlotContext slotContext, ItemStack stack) {
        LivingEntity holder = slotContext.entity();
        if (holder == null || holder.level().isClientSide()) return;
        if (!(holder instanceof Player)) {
            trackCompanion(holder);
        }
        if (holder instanceof Player player && EmaSignItem.beginTeammateEquip(player)) {
            addLayers(player, EmaSignItem.SHERRY_INITIAL_LAYERS);
            TrialGoals.equip(player);
        }
        // 层数镜像每 tick 校正(死亡重生后附件仍在而效果实例已丢 ⇒ 靠这里重建)
        int storedLayers = ModAttachments.getSherryReasoningLayers(holder);
        int layers = Math.min(storedLayers, maxReasoning(stack));
        if (layers != storedLayers) ModAttachments.setSherryReasoningLayers(holder, layers);
        if (layers < EmaSignItem.SHERRY_MINIMUM_LAYERS && holder.tickCount % 20 != 0) return;
        int effective = Math.max(layers, minimumReasoning(holder, layers));
        SherryReasoningEffect.mirror(holder, effective, effective > layers);
    }

    /**
     * 卸下立牌:「推理时间」层数、**已推理目标记录**与显示效果一起清空
     * (记录与层数**同寿命** —— 层数归零后重新累计,新目标重新计算)。
     */
    @Override
    protected void clearSignData(Player player, ItemStack stack) {
        EmaSignItem.endTeammateEquip(player);
        super.clearSignData(player, stack);
        ModAttachments.setSherryReasoningLayers(player, 0);
        clearReasonedTargets(player);
        SherryReasoningEffect.clear(player);
    }

    @Override
    public void clearEntitySignData(LivingEntity holder, ItemStack stack) {
        super.clearEntitySignData(holder, stack);
        untrackCompanion(holder);
        ModAttachments.setSherryReasoningLayers(holder, 0);
        clearReasonedTargets(holder);
        SherryReasoningEffect.clear(holder);
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  主动「怪力投掷」
    // ══════════════════════════════════════════════════════════════════════════

    @Override
    protected InteractionResultHolder<ItemStack> handleUse(Level level, Player player, ItemStack stack) {
        if (level.isClientSide) {
            return InteractionResultHolder.success(stack);
        }
        int thrown = castThrow(player);
        if (thrown == THROW_BAD_GROUND) {
            // 面前 1–6 格内均无可落地面(被方块阻挡) ⇒ 提示 + 拒绝使用主动(返回 FAIL = 不进冷却、不消耗)
            sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.sherry_bad_ground");
            return InteractionResultHolder.fail(stack);
        }
        if (thrown <= 0) {
            sendSignActionBarColored(player, net.minecraft.ChatFormatting.RED, "msg.astral_dice.sherry_no_target");
            return InteractionResultHolder.fail(stack);
        }
        sendSignActionBar(player, "msg.astral_dice.sherry_throw", thrown);
        return InteractionResultHolder.success(stack);
    }

    static List<LivingEntity> findThrowTargets(LivingEntity caster) {
        List<LivingEntity> targets = new ArrayList<>();
        for (LivingEntity candidate : RadiusTargets.find(caster.level(), LivingEntity.class, caster.position(), THROW_RADIUS,
                e -> e != caster && e.isAlive())) {
            if (!PartyRelations.isHostileTo(caster, candidate)) continue;
            if (!(caster instanceof Player)
                    && !com.merlinkitsune.astral_dice.apiimpl.ActorTargets.mayDamage(caster, candidate)) continue;
            // 隔墙不拉:只投掷视线可达的目标(与「从墙后把怪拉出来」互斥)
            if (ClaudeBanEffect.banned(candidate) || !caster.hasLineOfSight(candidate)) continue;
            targets.add(candidate);
        }
        return targets;
    }

    public static int previewThrow(LivingEntity caster) {
        if (caster == null || caster.level().isClientSide() || !isEquipped(caster)) return 0;
        List<LivingEntity> targets = findThrowTargets(caster);
        if (targets.isEmpty()) return 0;
        return resolveThrowDestination(caster, targets) == null ? THROW_BAD_GROUND : targets.size();
    }

    /**
     * 投掷范围内可见的敌对目标。以准星落点为中心，从近到远搜索互不重叠的落脚点。
     *
     * @return 投掷数量。无目标返回 0，前方无可用落点返回 {@link #THROW_BAD_GROUND}。
     */
    public static int castThrow(Player player) {
        return castThrow((LivingEntity) player);
    }

    public static int castThrow(LivingEntity caster) {
        if (caster == null || caster.level().isClientSide() || !isEquipped(caster)) return 0;
        Level level = caster.level();
        List<LivingEntity> targets = findThrowTargets(caster);
        if (targets.isEmpty()) return 0;

        // 落点:准星指向的地面/水面(1–6 格)优先,否则退到面前 6 格并被掩体逐格向内逼退;
        // 面前 1–6 格内全部不可落 ⇒ 拒绝施放(零消耗)
        Vec3 aim = resolveThrowDestination(caster, targets);
        if (aim == null) return THROW_BAD_GROUND;
        return castThrowTo(caster, targets, aim);
    }

    private static int castThrowTo(LivingEntity caster, List<LivingEntity> targets, Vec3 aim) {
        var throwsTo = landings(caster, targets, aim, false);
        launch(caster, throwsTo);
        return throwsTo.size();
    }

    record Throw(LivingEntity target, Vec3 dest) {}

    static List<Throw> specified(LivingEntity caster, net.minecraft.core.BlockPos block, List<LivingEntity> targets) {
        Vec3 center = Vec3.atCenterOf(block);
        Vec3 aim = groundBelow(caster.level(), caster, center.x, center.z);
        if (aim == null || !net.minecraft.core.BlockPos.containing(aim.x, aim.y - 0.051D, aim.z).equals(block))
            return List.of();
        targets.sort(java.util.Comparator.comparing(LivingEntity::getUUID));
        return landings(caster, targets, aim, true);
    }

    static void launch(LivingEntity caster, List<Throw> throwsTo) {
        boolean maxed = getLayers(caster) >= THROW_BONUS_THRESHOLD;
        var trial = caster instanceof Player player ? TrialGoals.startThrow(player, maxed) : null;
        int bonus = maxed ? THROW_BONUS_DAMAGE : 0;
        int throwDamage = SignSkillUpgrade.SHERRY_THROW_DAMAGE.value(caster, THROW_BASE_DAMAGE) + bonus;

        for (Throw t : throwsTo) SherryThrowManager.schedule(t.target(), t.dest(), caster, throwDamage, trial);
    }

    private static List<Throw> landings(LivingEntity caster, List<LivingEntity> targets, Vec3 aim, boolean strict) {
        Level level = caster.level();
        List<Throw> result = new ArrayList<>();
        // 水平视线方向(去掉俯仰,仅用于多点散布的垂直向量)
        // A selected block fixes the scatter grid independently of small caster movements.
        Vec3 look = strict ? new Vec3(0, 0, 1) : caster instanceof Player ? caster.getLookAngle() : aim.subtract(caster.position());
        Vec3 flat = new Vec3(look.x, 0.0D, look.z);
        if (flat.lengthSqr() < 1.0E-4D) {
            Vec3 fallbackLook = caster.getLookAngle();
            flat = new Vec3(fallbackLook.x, 0.0D, fallbackLook.z);
        }
        if (flat.lengthSqr() < 1.0E-4D) {
            flat = new Vec3(0.0D, 0.0D, 1.0D);
        }
        flat = flat.normalize();
        // 与视线垂直的水平向量,用于多点散布
        Vec3 side = new Vec3(-flat.z, 0.0D, flat.x);

        double spacing = DROP_SPACING;
        for (LivingEntity candidate : targets) {
            spacing = Math.max(spacing, (double) candidate.getBbWidth() + DROP_SPACING_MARGIN);
        }
        List<int[]> cells = scatterCells();
        int cursor = 0;
        for (LivingEntity target : targets) {
            Vec3 dest = null;
            while (cursor < cells.size()) {
                int[] cell = cells.get(cursor++);
                double x = aim.x + side.x * cell[0] * spacing + flat.x * cell[1] * spacing;
                double z = aim.z + side.z * cell[0] * spacing + flat.z * cell[1] * spacing;
                if (strict && !level.hasChunkAt(net.minecraft.core.BlockPos.containing(x, aim.y, z))) continue;
                dest = groundBelow(level, caster, x, z);
                if (strict && dest != null) {
                    var pos = net.minecraft.core.BlockPos.containing(dest);
                    var owner = com.merlinkitsune.astral_dice.apiimpl.ActorAuthority.owner(caster);
                    var floor = net.minecraft.core.BlockPos.containing(dest.x, dest.y - 0.051D, dest.z);
                    if (owner == null || !level.isInWorldBounds(floor) || !level.isInWorldBounds(pos)
                            || !level.getWorldBorder().isWithinBounds(pos)
                            || !level.mayInteract(owner, floor) || !level.mayInteract(owner, pos)
                            || !level.noCollision(target, target.getBoundingBox().move(dest.subtract(target.position()))))
                        dest = null;
                }
                if (dest != null) break;
                if (strict && result.isEmpty()) return List.of();
            }
            if (strict && (dest == null || result.isEmpty() && !dest.equals(aim))) return List.of();
            // Only the original free-aim throw can fall back to a shared center.
            result.add(new Throw(target, dest != null ? dest : aim));
        }
        return List.copyOf(result);
    }

    private static Vec3 resolveThrowDestination(LivingEntity caster, List<LivingEntity> targets) {
        Vec3 dest = resolveAlongDirection(caster, caster.getLookAngle(), true);
        if (dest != null || caster instanceof Player || targets == null || targets.isEmpty()) {
            return dest;
        }
        LivingEntity nearest = null;
        double bestDist = Double.MAX_VALUE;
        for (LivingEntity candidate : targets) {
            double d = candidate.distanceToSqr(caster);
            if (d < bestDist) {
                bestDist = d;
                nearest = candidate;
            }
        }
        if (nearest == null) return null;
        return resolveAlongDirection(caster, nearest.position().subtract(caster.position()), false);
    }

    private static Vec3 resolveAlongDirection(LivingEntity caster, Vec3 rawDir, boolean clipLookRay) {
        Level level = caster.level();
        Vec3 eye = caster.getEyePosition();
        Vec3 feet = caster.position();

        // 水平前方(去掉俯仰;垂直俯视导致水平分量退化时用 +Z 兜底,与 castThrow 的多点散布同款)
        Vec3 flat = new Vec3(rawDir.x, 0.0D, rawDir.z);
        if (flat.lengthSqr() < 1.0E-4D) {
            flat = new Vec3(0.0D, 0.0D, 1.0D);
        }
        flat = flat.normalize();

        // ① 准星射线(含俯仰,最长 6 格):命中地面/水面且距离落在 [1,6] ⇒ 基准距离取该处
        double base = AIM_MAX_DISTANCE;
        if (clipLookRay) {
            Vec3 end = eye.add(rawDir.scale(AIM_MAX_DISTANCE));
            net.minecraft.world.phys.BlockHitResult hit = level.clip(new net.minecraft.world.level.ClipContext(
                    eye, end, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                    net.minecraft.world.level.ClipContext.Fluid.ANY, caster));
            if (hit.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK) {
                double dist = hit.getLocation().distanceTo(feet);
                if (dist >= AIM_MIN_DISTANCE && dist <= AIM_MAX_DISTANCE) {
                    base = dist;
                }
            }
        }

        // ②③④ 自基准距离向内逐格靠近,取第一个可落地面;全部失败 ⇒ null(拒绝施放)
        for (double d = base; ; d -= DROP_STEP) {
            double probe = Math.max(d, AIM_MIN_DISTANCE);
            Vec3 dest = groundBelow(level, caster, feet.x + flat.x * probe, feet.z + flat.z * probe);
            if (dest != null) return dest;
            if (probe <= AIM_MIN_DISTANCE + 1.0E-6D) return null;
        }
    }

    private static Vec3 groundBelow(Level level, LivingEntity caster, double x, double z) {
        double feetY = caster.getY();
        net.minecraft.world.phys.BlockHitResult down = level.clip(new net.minecraft.world.level.ClipContext(
                new Vec3(x, feetY + 1.0D, z), new Vec3(x, feetY - 8.0D, z),
                net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.ANY, caster));
        if (down.getType() != net.minecraft.world.phys.HitResult.Type.BLOCK) return null;
        double surfaceY = down.getLocation().y;
        // 面高上限:高于施法者脚底 1 格 ⇒ 该列是墙/高台(被方块阻挡),向内回退
        if (surfaceY > feetY + 1.0D) return null;
        // 净空:落点之上 DROP_CLEARANCE 格内无碰撞(被高方块盖住 ⇒ 不合格)
        if (!level.noCollision(caster, new net.minecraft.world.phys.AABB(
                x - 0.3D, surfaceY, z - 0.3D, x + 0.3D, surfaceY + DROP_CLEARANCE, z + 0.3D))) {
            return null;
        }
        Vec3 dest = new Vec3(x, surfaceY + 0.05D, z);
        // 掩体:自眼睛到落点的路径不得被方块挡住(命中点明显早于落点 ⇒ 其间有遮挡物)
        net.minecraft.world.phys.BlockHitResult los = level.clip(new net.minecraft.world.level.ClipContext(
                caster.getEyePosition(), dest, net.minecraft.world.level.ClipContext.Block.COLLIDER,
                net.minecraft.world.level.ClipContext.Fluid.NONE, caster));
        if (los.getType() == net.minecraft.world.phys.HitResult.Type.BLOCK
                && los.getLocation().distanceToSqr(dest) > 0.25D) {
            return null;
        }
        return dest;
    }

    /**
     * 多目标落点的**候选格点**（按到中心 {@code (0,0)} 的距离升序）。
     *
     * <p>坐标含义:{@code [0]} = 沿 {@code side}（与视线垂直的水平方向）的格数,
     * {@code [1]} = 沿 {@code flat}（视线水平方向）的格数 —— 实际落点 = 落点中心 + 两者 × 间距。
     * **含中心点 {@code (0,0)}**（第一个目标落在 {@link #resolveThrowDestination} 解析出的落点本身）。
     *
     * <p>前向/侧向 ±{@link #DROP_MAX_RING} 圈、后向 {1+DROP_MAX_BACK} 格 ⇒
     * 共 {@code (2*DROP_MAX_RING+1) * (DROP_MAX_RING+1+DROP_MAX_BACK)} 个候选,
     * 足够容纳 {@code 1 + 8 + 16 + ...} 个互不重叠的落点。
     */
    private static List<int[]> scatterCells() {
        List<int[]> cells = new ArrayList<>();
        for (int u = -DROP_MAX_RING; u <= DROP_MAX_RING; u++) {
            for (int v = -DROP_MAX_BACK; v <= DROP_MAX_RING; v++) {
                cells.add(new int[] {u, v});
            }
        }
        cells.sort(java.util.Comparator.comparingDouble((int[] c) -> Math.hypot(c[0], c[1])));
        return cells;
    }

    // ══════════════════════════════════════════════════════════════════════════
    //  被动「侦探出击」/「挚友守护」
    // ══════════════════════════════════════════════════════════════════════════

    /**
     * 攻击命中 ≥{@value #HIGH_HEALTH_THRESHOLD} 血敌对目标,**且该目标是新的** ⇒ +1 层。
     * 由 {@link #onAttackHostile} 在本模组的伤害前事件里分发(只认玩家近战/直接攻击)。
     *
     * <p>⚠️ **去重是硬要求**:旧实现**每攻击一下**就 +1 层,与
     * 「每攻击一个**新**目标获得一层(每个目标只能获得一层)」不符;已登记的目标直接跳过。
     */
    public static void onAttackedHighHealthHostile(Player attacker, net.minecraft.world.entity.LivingEntity target) {
        onAttackedHighHealthHostile((LivingEntity) attacker, target);
    }

    public static void onAttackedHighHealthHostile(LivingEntity attacker, net.minecraft.world.entity.LivingEntity target) {
        if (attacker == null || target == null) return;
        if (attacker.level().isClientSide()) return;
        if (!isEquipped(attacker)) return;
        if (getLayers(attacker) >= maxReasoning(attacker)) return;
        if (!markReasonedTarget(attacker, target)) return;
        addLayers(attacker, 1);
        if (attacker instanceof Player player) {
            Attempt.current(player, "reasoning").targets.add(target.getUUID());
        }
    }

    // ══════════════════════════════════════════════════════════════════════
    //  「已推理目标」记录(「每个目标只提供 1 层」的唯一判据)
    // ══════════════════════════════════════════════════════════════════════

    private static boolean markReasonedTarget(LivingEntity holder, net.minecraft.world.entity.LivingEntity target) {
        String uuid = target.getUUID().toString();
        List<String> granted = readReasonedTargets(holder);
        if (granted.contains(uuid)) return false;
        granted.add(uuid);
        while (granted.size() > MAX_TRACKED_TARGETS) {
            granted.remove(0);
        }
        ModAttachments.setSherryReasoningTargets(holder, String.join(",", granted));
        return true;
    }

    /** 清空「已推理目标」记录(卸下立牌时,与层数同寿命) */
    public static void clearReasonedTargets(Player player) {
        clearReasonedTargets((LivingEntity) player);
    }

    public static void clearReasonedTargets(LivingEntity holder) {
        if (holder == null) return;
        ModAttachments.setSherryReasoningTargets(holder, "");
    }

    private static List<String> readReasonedTargets(LivingEntity holder) {
        String raw = ModAttachments.getSherryReasoningTargets(holder);
        if (raw == null || raw.isEmpty()) return new ArrayList<>();
        return new ArrayList<>(Arrays.asList(raw.split(",")));
    }

    /**
     * 「挚友守护」:佩戴人偶师立牌的 {@code victim} 若与某个佩戴怪力侦探立牌的友方**同队**,则其受到的伤害 −1。
     *
     * @return 应当扣减的固定点数(0 = 不适用)
     */
    public static float guardianReductionFor(Player victim) {
        return guardianReductionFor((LivingEntity) victim);
    }

    public static float guardianReductionFor(LivingEntity victim) {
        if (victim == null || victim.level().isClientSide()) return 0.0F;
        if (!SignEquipCheck.isEquipped(victim, ModItems.HANNA_SIGN.get())) return 0.0F;
        for (Player ally : com.merlinkitsune.astral_dice.combat.TeamTargets.collectTeamPlayers(victim)) {
            if (ally != victim && ally.isAlive() && isEquipped(ally)) {
                return 1.0F;
            }
        }
        if (victim.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            var server = serverLevel.getServer();
            Iterator<LivingEntity> it = ACTIVE_COMPANION_SHERRY.iterator();
            while (it.hasNext()) {
                LivingEntity ally = it.next();
                if (ally == null || ally.isRemoved()
                        || !(ally.level() instanceof net.minecraft.server.level.ServerLevel allyLevel)
                        || allyLevel.getServer() != server) {
                    it.remove();
                    continue;
                }
                if (ally == victim || ally instanceof Player || !ally.isAlive()) continue;
                if (!isEquipped(ally)) {
                    it.remove();
                    continue;
                }
                if (PartyRelations.isSameTeam(victim, ally)) {
                    return 1.0F;
                }
            }
        }
        return 0.0F;
    }

    @SubscribeEvent(priority = EventPriority.NORMAL)
    public static void onAttackHostile(LivingDamageEvent.Pre event) {
        LivingEntity victim = event.getEntity();
        if (victim.level().isClientSide()) return;
        if (victim.getMaxHealth() < HIGH_HEALTH_THRESHOLD) return;
        if (!(event.getSource().getDirectEntity() instanceof LivingEntity attacker)) return;
        if (!isEquipped(attacker)) return;
        if (!PartyRelations.isHostileTo(attacker, victim)) return;
        onAttackedHighHealthHostile(attacker, victim);
    }

    @Override
    protected boolean activateForEntity(net.minecraft.world.entity.LivingEntity owner) {
        int thrown = castThrow(owner);
        if (thrown <= 0) return false;
        return SignEntitySkills.ok("sherry", owner, thrown);
    }
}
