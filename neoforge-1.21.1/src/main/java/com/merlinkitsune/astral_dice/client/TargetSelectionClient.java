package com.merlinkitsune.astral_dice.client;

import com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem;
import com.merlinkitsune.astral_dice.item.sign.AiTargetSignItem;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.network.TargetSelectCancelPayload;
import com.merlinkitsune.astral_dice.network.TargetSelectConfirmPayload;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.starengine.target.SelectorTargets;
import com.merlinkitsune.astral_dice.network.ActionBars;
import com.merlinkitsune.starengine.client.ActionBarManager;
import com.merlinkitsune.astral_dice.target.TargetPromptCategories;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.ChatScreen;
import net.minecraft.client.gui.screens.PauseScreen;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.OwnableEntity;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.InputEvent;
import net.neoforged.neoforge.client.event.ScreenEvent;
import net.neoforged.neoforge.client.settings.KeyModifier;
import net.neoforged.neoforge.network.PacketDistributor;
import org.apache.maven.artifact.versioning.DefaultArtifactVersion;
import org.lwjgl.glfw.GLFW;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.Collection;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import com.merlinkitsune.starengine.combat.PartyRelations;

/**
 * 目标选择器会话与输入。左键确认，右键在允许自选时确认自身，否则取消。潜行加右键取消。
 * 暂停菜单会取消倒计时会话。手持选择会话跟踪主手物品，移出主手后关闭。
 * 中央 HUD 显示命中目标，选择提示和剩余时间显示在物品栏上方。
 */
@EventBusSubscriber(modid = AstralDiceMod.MODID, value = Dist.CLIENT)
public final class TargetSelectionClient {
    private static final Logger LOGGER = LoggerFactory.getLogger(TargetSelectionClient.class);
    // 该版本提供对应的 Companion 和渲染位姿接口。可选适配类只在此条件成立时调用。
    private static final boolean USE_SABLE = ModList.get().getModContainerById("sable")
            .filter(mod -> mod.getModInfo().getVersion().compareTo(new DefaultArtifactVersion("2.0.6")) >= 0)
            .isPresent();

    /** 高亮颜色：友方绿 / 敌对红 / 中立黄 */
    public static final int COLOR_FRIENDLY = 0x55FF55;
    public static final int COLOR_HOSTILE = 0xFF5555;
    public static final int COLOR_NEUTRAL = 0xFFFF55;

    /** actionbar 提示刷新时长（tick）：每 tick 续期 ⇒ 会话期间提示常驻 */
    private static final int ACTIONBAR_TICKS = 40;
    /** 半径内其它可选目标的渲染上限（取最近的若干个） */
    private static final int NEARBY_TARGET_LIMIT = 24;

    private static boolean active;
    private static int token;
    private static int[] eligibleTargetIds = new int[0];
    private static boolean eligibilitySynced;
    private static TargetType targetType = TargetType.LIVING;
    private static double radius = 16.0;
    private static long expireTick;
    private static String actionId = "";
    private static LivingEntity currentTarget;
    /** 准星命中但**不可选**的实体（类型不符 / 超出半径）：1/24 细边 + rejected 提示 */
    private static LivingEntity rejectedTarget;
    /** 半径内其它可选目标（1/128 细边，最多 {@link #NEARBY_TARGET_LIMIT} 个），每 tick 重建 */
    private static final List<LivingEntity> nearbyTargets = new ArrayList<>();
    /** 瞬态 actionbar 提示（优先于默认提示）；到期后恢复默认提示 */
    private static Component transientPrompt;
    private static long transientPromptUntil;
    /**
     * 本次会话是否允许对自身使用（服务端随会话下发；消费方接口
     * {@code target/SelfTargetable#allowSelf()} 的取值；{@code ren_privilege}、三张可自用效果牌（express_delivery / luxury_feast / berserk）与史莱姆立牌 {@code lulu_healing_slime}为 true，其余动作 false）。
     */
    private static boolean allowSelf;
    /**
     * 本会话是否由「主手手持物品」驱动且**没有倒计时**（服务端随会话下发；消费方接口
     * {@code target/HoldToSelect} 的取值，当前 = 四张效果牌动作 express_delivery / luxury_feast /
     * you_have_i_have / berserk）。
     *
     * <p>为真时：① {@link #remainingSeconds()} 不参与提示（不显示「（剩余 N 秒）」）；
     * ② {@link #tick()} 改为校验主手物品是否仍是该动作对应的牌，离开主手即自行退出选择模式；
     * ③ 打开界面（背包等）**不取消**会话（玩家仍握着牌）。
     */
    private static boolean holdToSelect;
    // === R2 地面 3D 全息定位标状态 ===
    private static boolean groundAiming;
    private static Vec3 groundMarkerPos;
    private static net.minecraft.core.BlockPos groundBlockPos;
    private static net.minecraft.core.Direction groundFace = net.minecraft.core.Direction.UP;
    private static boolean groundValid;

    public static String currentActionId() {
        return actionId;
    }

    public static double currentRadius() {
        return radius;
    }

    public static boolean isGroundAiming() {
        return isActive() && groundAiming;
    }

    public static Vec3 groundMarkerPos() {
        return groundMarkerPos;
    }

    public static boolean isGroundValid() {
        return groundValid;
    }

    public static com.merlinkitsune.astral_dice.target.GroundTargetActions.MarkerTone groundMarkerTone() {
        if (!groundValid) return com.merlinkitsune.astral_dice.target.GroundTargetActions.MarkerTone.INVALID;
        return com.merlinkitsune.astral_dice.target.GroundTargetActions.markerTone(actionId);
    }

    private static double raycastRange(Minecraft mc) {
        if (com.merlinkitsune.astral_dice.target.TargetRangeRules.supportsAllyVisualRange(targetType)) {
            double visual = mc.options == null ? 128.0D : mc.options.renderDistance().get() * 16.0D;
            return Math.max(radius, Math.min(com.merlinkitsune.astral_dice.target.TargetRangeRules.ALLY_VISUAL_RANGE, visual));
        }
        return radius;
    }

    private static void updateGroundAim(LocalPlayer player) {
        currentTarget = null;
        rejectedTarget = null;
        nearbyTargets.clear();
        groundValid = false;
        groundBlockPos = null;
        groundFace = net.minecraft.core.Direction.UP;
        groundMarkerPos = null;

        if (com.merlinkitsune.astral_dice.target.GroundTargetActions.SHERRY_ACTION.equals(actionId)) {
            Vec3 aim = com.merlinkitsune.astral_dice.item.sign.SherrySignItem.resolveAimGround(player);
            if (aim != null) {
                groundValid = true;
                groundMarkerPos = aim;
                groundBlockPos = net.minecraft.core.BlockPos.containing(aim);
            } else {
                HitResult fallback = player.pick(com.merlinkitsune.astral_dice.item.sign.SherrySignItem.AIM_MAX_DISTANCE, 1.0F, false);
                groundMarkerPos = fallback.getLocation();
                groundBlockPos = net.minecraft.core.BlockPos.containing(groundMarkerPos);
            }
            return;
        }

        double pickRange = com.merlinkitsune.astral_dice.target.GroundTargetActions.SYKES_ACTION.equals(actionId)
                ? com.merlinkitsune.astral_dice.item.sign.SykesSignItem.PLACE_RANGE
                : com.merlinkitsune.astral_dice.item.sign.SouriSignItem.PLACE_RANGE;
        HitResult hit = player.pick(pickRange, 1.0F, false);
        if (hit instanceof net.minecraft.world.phys.BlockHitResult blockHit && hit.getType() == HitResult.Type.BLOCK) {
            net.minecraft.core.BlockPos pos = blockHit.getBlockPos().relative(blockHit.getDirection());
            groundBlockPos = pos;
            groundFace = blockHit.getDirection();
            groundMarkerPos = new Vec3(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
            boolean replaceable = player.level().getBlockState(pos).canBeReplaced();
            if (com.merlinkitsune.astral_dice.target.GroundTargetActions.SYKES_ACTION.equals(actionId)) {
                net.minecraft.core.BlockPos below = pos.below();
                boolean sturdy = player.level().getBlockState(below).isFaceSturdy(player.level(), below, net.minecraft.core.Direction.UP);
                double distSq = player.distanceToSqr(groundMarkerPos.x, pos.getY() + 0.5D, groundMarkerPos.z);
                groundValid = replaceable && sturdy && distSq <= pickRange * pickRange;
            } else {
                double distSq = player.distanceToSqr(groundMarkerPos.x, pos.getY() + 0.5D, groundMarkerPos.z);
                groundValid = replaceable && distSq <= pickRange * pickRange + 1.0D;
            }
        } else {
            groundMarkerPos = player.getEyePosition(1.0F).add(player.getViewVector(1.0F).scale(Math.min(pickRange, 6.0D)));
            groundBlockPos = net.minecraft.core.BlockPos.containing(groundMarkerPos);
        }
    }

    private TargetSelectionClient() {
    }

    // === 状态查询（Overlay / Highlighter / KeyBindingSetup 共用） ===

    public static boolean isActive() {
        Minecraft mc = Minecraft.getInstance();
        return active && mc.player != null && mc.level != null;
    }

    public static LivingEntity currentTarget() {
        return currentTarget;
    }

    /** 准星命中但不可选的实体（渲染层用它画 1/24 细边） */
    public static LivingEntity rejectedTarget() {
        return rejectedTarget;
    }

    /** 半径内其它可选目标（渲染层用它画 1/128 细边）；只读视图，按距离由近到远 */
    public static List<LivingEntity> nearbyTargets() {
        return Collections.unmodifiableList(nearbyTargets);
    }

    /**
     * 该实体是否属于当前会话的可见目标集合（命中 / 命中不可选 / 半径内其它）。
     *
     * <p>供 {@link TargetOutlineCapture} 判断要不要替它实测可见外框 —— 只为真正要画框的实体付费。
     */
    public static boolean isTracked(LivingEntity entity) {
        if (entity == null || !isActive()) return false;
        return entity == currentTarget || entity == rejectedTarget || nearbyTargets.contains(entity);
    }

    public static int highlightColor(LivingEntity target) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && isFriendly(mc.player, target)) return COLOR_FRIENDLY;
        if (isHostile(target)) return COLOR_HOSTILE;
        return COLOR_NEUTRAL;
    }

    /**
     * 会话剩余秒数（{@code ceil((expireTick - level.getGameTime()) / 20)}，最小 0）。
     *
     * <p>与超时判据（{@link #tick()} 的 {@code gameTime >= expireTick}）同源：归零即会话超时。
     * 供 actionbar 的「（剩余 N 秒）」与 HUD/测试复用；无世界（未进游戏）时返回 0。
     */
    public static int remainingSeconds() {
        Minecraft mc = Minecraft.getInstance();
        if (mc.level == null || holdToSelect) return 0;
        long remainingTicks = expireTick - mc.level.getGameTime();
        if (remainingTicks <= 0L) return 0;
        return (int) Math.ceil(remainingTicks / 20.0);
    }

    /** 本次会话是否允许对自身使用（服务端下发；ren_privilege 与三张可自用效果牌为 true，其余 false） */
    public static boolean allowSelf() {
        return allowSelf;
    }
    /**
     * 当前会话是否由「主手手持物品」驱动（=「手持即选择」类，无倒计时，物品离开主手即退出）。
     *
     * <p>供 {@code client/KeyBindingSetup} 分流**卡牌栏键**（2026-10-03「按键收口」后仅此一处消费点：
     * 该键只被这类会话放行；主动技能键自 2026-10-05 起**完全不参与**选择器 ⇒ 也不再按本标志分流）。
     */
    public static boolean isHoldToSelect() {
        return holdToSelect;
    }

    /**
     * HUD 类型标签的 lang 键后缀（{@code hostile} / {@code teammate} / {@code pet} /
     * {@code neutral} / {@code player}），键名 = {@code hud.astral_dice.target_select.tag.<后缀>}。
     *
     * <p>保留自己的宠物标签。其他已登记随从按主人当前队伍显示队友、敌对或中立，
     * 与高亮框共用服务端同步的关系。普通生物仍按原版敌对标志显示。
     */
    public static String targetTagKey(LivingEntity entity) {
        Minecraft mc = Minecraft.getInstance();
        Player selector = mc.player;
        // 用户裁决(2026-10-10 Q5):已带「调查目标」标记的目标在选择器里给出专属提示(不加 ActionBar)
        if (entity.hasEffect(com.merlinkitsune.astral_dice.effect.ModEffects.UNDERCOVER_INVESTIGATION)) {
            return "undercover";
        }
        if (entity instanceof Player) {
            if (selector != null && isFriendly(selector, entity)) return "teammate";
            return isHostile(entity) ? "hostile" : "player";
        }
        if (selector != null && entity instanceof OwnableEntity ownable
                && selector.getUUID().equals(ownable.getOwnerUUID())) {
            return "pet";
        }
        if (selector != null && PartyRelations.isSameTeam(selector, entity)) return "teammate";
        return isHostile(entity) ? "hostile" : "neutral";
    }

    public static boolean isHostile(LivingEntity entity) {
        Boolean hostile = PartyRelations.playerHostility(Minecraft.getInstance().player, entity);
        return hostile != null ? hostile : entity instanceof Enemy;
    }

    // 只读服务端同步的关系。实际施放仍由服务端复核。
    public static boolean isFriendly(Player selector, LivingEntity entity) {
        if (PartyRelations.isSameTeam(selector, entity)) return true;
        if (entity instanceof OwnableEntity ownable) {
            return selector.getUUID().equals(ownable.getOwnerUUID());
        }
        return false;
    }

    // === 会话生命周期 ===

    /** 服务端下发选择会话开始（TargetSelectStartPayload 处理器调用，主线程） */
    public static void updateEligibleTargets(int sessionToken, int[] entityIds) {
        if (isActive() && sessionToken == token) {
            eligibleTargetIds = entityIds;
            eligibilitySynced = true;
        }
    }

    private static boolean matchesTarget(Player player, LivingEntity target) {
        if (BaseEffectCardItem.selectorFilter(actionId) != null
                || AiTargetSignItem.supports(actionId)
                || com.merlinkitsune.astral_dice.item.sign.EmaSignItem.ACTION_ID.equals(actionId)
                || com.merlinkitsune.astral_dice.item.sign.MisakiSignItem.ACTION_ID.equals(actionId)) {
            return eligibilitySynced && java.util.Arrays.binarySearch(eligibleTargetIds, target.getId()) >= 0;
        }
        if (eligibilitySynced && (com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem.ACTION_ID.equals(actionId)
                || (targetType == TargetType.PLAYER_OR_REGISTERED && !(target instanceof Player)))) {
            return java.util.Arrays.binarySearch(eligibleTargetIds, target.getId()) >= 0;
        }
        return SelectorTargets.matches(targetType, player, target)
                || com.merlinkitsune.astral_dice.target.PlayerLikeTargets.matchesSelection(targetType, player, target);
    }

    public static void start(int newToken, int targetTypeOrd, double newRadius, int durationTicks, String newActionId,
                             boolean newAllowSelf, boolean newHoldToSelect) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        token = newToken;
        eligibleTargetIds = new int[0];
        eligibilitySynced = false;
        targetType = TargetType.values()[Math.max(0, Math.min(targetTypeOrd, TargetType.values().length - 1))];
        radius = Math.max(1.0, newRadius);
        // 手持即选择类会话没有倒计时(服务端传 durationTicks=0):expireTick 写 Long.MAX_VALUE,
        // 超时判定永不成立,收官一律走「主手物品校验」(见 tick())
        holdToSelect = newHoldToSelect;
        expireTick = newHoldToSelect ? Long.MAX_VALUE : mc.level.getGameTime() + Math.max(1, durationTicks);
        actionId = newActionId;
        groundAiming = com.merlinkitsune.astral_dice.target.GroundTargetActions.isGroundAction(newActionId);
        groundMarkerPos = null;
        groundBlockPos = null;
        groundFace = net.minecraft.core.Direction.UP;
        groundValid = false;
        allowSelf = newAllowSelf;
        active = true;
        currentTarget = null;
        rejectedTarget = null;
        nearbyTargets.clear();
        transientPrompt = null;
        transientPromptUntil = 0;
        // 清除遗留的左键按下状态：选择期间攻击键被接管，避免进入前长按导致持续攻击
        mc.options.keyAttack.setDown(false);
        LOGGER.debug("[Astral Dice][TargetSelectionClient] start token={} type={} radius={} expire={} action={} allowSelf={} hold={}",
                token, targetType, radius, expireTick, actionId, allowSelf, holdToSelect);
        if (groundAiming) {
            updateGroundAim(mc.player);
        }
        refreshActionBarPrompt(mc);
    }

    /**
     * 客户端主循环 tick（由 ClientTickHandler 驱动）：射线目标更新 + actionbar 提示续期 + 收官判定。
     *
     * <p>收官两条口径：① 手持即选择类会话 —— 主手物品不再是该动作对应的效果牌 ⇒ 立即取消
     * （reason=released，无瞬态提示：松手是玩家主动动作）；② 其余会话 —— 选择窗口超时即取消。
     */
    public static void tick() {
        if (!isActive()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player != null && mc.player.isSpectator()) {
            // Server closes this session without applying manual hold-to-select suppression.
            deactivate();
            return;
        }
        if (holdToSelect) {
            if (!holdsCardForAction(mc)) {
                releaseByHeldItem();
                return;
            }
        } else if (mc.level.getGameTime() >= expireTick) {
            LOGGER.debug("[Astral Dice][TargetSelectionClient] cancel (expired) token={}", token);
            cancel("expired");
            return;
        }
        updateRaycastTarget(mc);
        refreshActionBarPrompt(mc);
    }

    /**
     * 手持即选择:物品离开主手 ⇒ **本地**退出选择模式。
     *
     * <p>刻意**不**发取消包 —— 服务端 {@code TargetSelectionManager.tick} 有同源判定
     * （{@code HoldToSelect#stillHeld}）会自行收尾，两条路径抢着关同一会话只会让服务端日志从
     * `reason=released` 变成 `cancel`、并多写一条无意义的抑制闩（`hold suppressed`）。
     * 客户端先退出的窗口内服务端会话仍在，但此时玩家手里已经没有该牌，不可能再发出确认/自用包。
     */
    private static void releaseByHeldItem() {
        LOGGER.debug("[Astral Dice][TargetSelectionClient] cancel (released) token={} action={}", token, actionId);
        deactivate();
    }

    /** 主手是否仍持有本会话动作对应的选择器类效果牌（手持即选择类的收官判据，与服务端同源） */
    private static boolean holdsCardForAction(Minecraft mc) {
        if (mc.player == null) return false;
        return mc.player.getMainHandItem().getItem()
                instanceof com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem card
                && actionId != null && actionId.equals(card.selectorActionId());
    }

    /**
     * 左键 = 确认目标（强力胶式语义的确认键）。
     *
     * <p>无有效目标时**不提交**，只弹 actionbar `no_target` 提示（等价旧实现的「没有可指定的目标」闪烁）。
     */
    public static void confirmByPrimaryClick() {
        if (!isActive()) return;
        if (groundAiming) {
            if (!groundValid || groundMarkerPos == null || groundBlockPos == null) {
                logPrompt("left", "invalid_ground");
                showPrompt(Component.translatable("msg.astral_dice.target_select.ground.invalid",
                        KeyBindingSetup.TARGET_SELECT_CANCEL_KEY.getTranslatedKeyMessage()).withStyle(ChatFormatting.RED));
                return;
            }
            logPrompt("left", "confirm_ground");
            PacketDistributor.sendToServer(new com.merlinkitsune.astral_dice.network.TargetSelectGroundConfirmPayload(
                token, groundMarkerPos.x, groundMarkerPos.y, groundMarkerPos.z,
                groundBlockPos.getX(), groundBlockPos.getY(), groundBlockPos.getZ(),
                groundFace.get3DDataValue()));
            deactivate();
            return;
        }
        if (currentTarget == null) {
            LOGGER.debug("[Astral Dice][TargetSelectionClient] confirm ignored: no valid target (token={})", token);
            logPrompt("left", "no_target");
            showPrompt(Component.translatable("msg.astral_dice.target_select.no_target").withStyle(ChatFormatting.RED));
            return;
        }
        logPrompt("left", "confirm");
        confirm();
    }

    /**
     * 右键（不潜行）：先按「能否对自身使用」分流 ——
     *
     * <ul>
     *   <li>{@link #allowSelf()} 为真 ⇒ 提交对自身的确认包（对自身使用）并退出选择模式；</li>
     *   <li>为假（{@code allowSelf=false} 的动作，即「只能对目标释放」的主动技能）⇒ **收起（取消选择）**
     *       （2026-10-03 用户裁决：右键改为取消而不是只拦截；旧行为只弹 {@code self_unsupported} 提示
     *       并保留会话，该 lang 键自此零引用）。</li>
     * </ul>
     */
    public static void useOnSelfBySecondaryClick() {
        if (!isActive()) return;
        if (allowSelf()) {
            Minecraft mc = Minecraft.getInstance();
            if (mc.player == null) return;
            int selfId = mc.player.getId();
            LOGGER.debug("[Astral Dice][TargetSelectionClient] self-confirm sent token={} target={}(self)",
                    token, selfId);
            PacketDistributor.sendToServer(new TargetSelectConfirmPayload(token, selfId));
            deactivate();
            return;
        }
        // 只能对目标释放 ⇒ 右键 = 收起（走与服务端 cancel 同一条路径:清会话 / 手持类写抑制闩 / 抛「已取消」提示）
        logPrompt("right", "cancel");
        cancel("right");
    }

    /** 确认：向服务端发送确认包并退出选择模式（调用方保证 currentTarget 有效） */
    public static void confirm() {
        if (!isActive() || currentTarget == null) return;
        int targetId = currentTarget.getId();
        LOGGER.debug("[Astral Dice][TargetSelectionClient] confirm sent token={} target={}({})",
                token, targetId, currentTarget.getName().getString());
        PacketDistributor.sendToServer(new TargetSelectConfirmPayload(token, targetId));
        deactivate();
    }

    /**
     * 取消选择（右键+潜行 / ESC 菜单 / 第三方界面打开 / 倒计时走完时调用；主动技能键自 2026-10-05 起不再触发本方法）。
     *
     * <p>2026-09-22（用户要求「增加取消选择和超时的提示文本」）：**所有 reason 都给 actionbar
     * 反馈**，按事件分两键 ——
     * <ul>
     *   <li>{@code expired}（倒计时走完）⇒ {@code msg.astral_dice.target_select.expired}；</li>
     *   <li>其余（{@code right_sneak} / {@code esc} / {@code screen}）⇒
     *       {@code msg.astral_dice.target_select.cancelled}。</li>
     * </ul>
     * 改动前只有 {@code right_sneak/key/esc} 有提示（原 {@code isUserCancel} 判定），
     * 超时与第三方界面两条路径全程无任何反馈；该判定已随本次改动删除。
     */
    public static void cancel(String reason) {
        if (!isActive()) return;
        LOGGER.debug("[Astral Dice][TargetSelectionClient] cancel token={} ({})", token, reason);
        PacketDistributor.sendToServer(new TargetSelectCancelPayload(token));
        deactivate();
        // 2026-09-22（用户要求「增加取消选择和超时的提示文本」）：原先只有 isUserCancel
        // 会给反馈 ⇒ **超时与第三方界面两条路径全程无提示**。现按事件分两键：
        //   `expired` = 倒计时走完；其余（用户主动 / 第三方界面打开）= 被取消。
        // 两键文案对称，便于玩家区分「我到点了」还是「我不要了/被打断」。
        if ("expired".equals(reason)) {
            showPrompt(Component.translatable("msg.astral_dice.target_select.expired").withStyle(ChatFormatting.YELLOW));
        } else {
            showPrompt(Component.translatable("msg.astral_dice.target_select.cancelled").withStyle(ChatFormatting.YELLOW));
        }
    }

    /**
     * 服务端强拆会话 → 客户端退出选择模式（{@code TargetSelectClosePayload} 处理器调用，主线程）。
     *
     * <p>与 {@link #cancel(String)} 的区别：那条是**玩家主动**取消，要回发 C2S 取消包并弹 actionbar；
     * 这里是服务端已经清场（事件动画窗开始等），客户端只需本地退出，**不**回包、不弹提示（提示由
     * 触发方负责，见 {@code EventAnimationLock#notifyBlocked}）。
     *
     * <p>token 不匹配（会话已被新会话顶替 / 早已自然结束）时忽略，避免迟到的关闭包误关新会话。
     */
    public static void forceClose(int sessionToken, String reason) {
        if (!active) return;
        if (token != sessionToken) {
            LOGGER.debug("[Astral Dice][TargetSelectionClient] force-close ignored: token_mismatch current={} closed={} ({})",
                    token, sessionToken, reason);
            return;
        }
        LOGGER.debug("[Astral Dice][TargetSelectionClient] force-close token={} ({})", token, reason);
        deactivate();
    }

    private static void deactivate() {
        active = false;
        currentTarget = null;
        rejectedTarget = null;
        nearbyTargets.clear();
        allowSelf = false;
        holdToSelect = false;
        groundAiming = false;
        groundMarkerPos = null;
        groundBlockPos = null;
        groundValid = false;
        Minecraft mc = Minecraft.getInstance();
        if (mc.options != null) {
            mc.options.keyAttack.setDown(false);
        }
    }

    // === 提示（actionbar） ===

    /**
     * 强化胶式提示：每 tick 续期一次 actionbar（`ActionBarManager.show(component, 40)`）。
     *
     * <p>瞬态提示（无目标左键 / 自用不可用 / 已取消）在 40 tick 窗口期内优先，避免被稳态提示
     * 在同一 tick 内覆盖掉；窗口期过后自动回到稳态提示（{@link #steadyPrompt()}）。
     *
     * <p>注入点说明：`ActionBarManager` 正是服务端 {@code ActionBarPayload} 在客户端侧的落点
     * （见 `network/ModPayloads` 的处理器），故本客户端提示与服务端提示渲染在同一层、同一位置，
     * 不需要为一 tick 一次的本机提示绕一圈服务端网络。
     */
    private static void refreshActionBarPrompt(Minecraft mc) {
        if (mc.level == null) return;
        long now = mc.level.getGameTime();
        Component prompt;
        if (transientPrompt != null && now < transientPromptUntil) {
            prompt = transientPrompt;
        } else {
            transientPrompt = null;
            transientPromptUntil = 0;
            prompt = steadyPrompt();
        }
        ModClientEvents.showActionBar(prompt, ACTIONBAR_TICKS);
    }

    // Keep the actual binding and platform-specific modifier (including macOS).
    // Abbreviate only mouse buttons, so the allowed targets still fit the action bar.
    private static Component promptKey(KeyMapping mapping) {
        var key = mapping.getKey();
        if (key.equals(InputConstants.Type.MOUSE.getOrCreate(GLFW.GLFW_MOUSE_BUTTON_LEFT))) {
            return mapping.getKeyModifier().getCombinedName(key,
                    () -> Component.translatable("msg.astral_dice.target_select.key.left"));
        }
        if (key.equals(InputConstants.Type.MOUSE.getOrCreate(GLFW.GLFW_MOUSE_BUTTON_RIGHT))) {
            return mapping.getKeyModifier().getCombinedName(key,
                    () -> Component.translatable("msg.astral_dice.target_select.key.right"));
        }
        return mapping.getTranslatedKeyMessage();
    }

    /**
     * 稳态提示（2026-09-18 四态口径 + 2026-09-25「手持即选择」两套文案）：主文案随
     * 「准星目标 / 准星命中但不可选 / 未命中（分是否允许自身）」四态着色。
     *
     * <p>退出/取消指引与时间后缀按会话类型分叉：
     * <ul>
     *   <li><b>手持即选择类</b>（{@link #holdToSelect}，四张效果牌）—— 用
     *       {@code msg.astral_dice.target_select.prompt.hold.*} 四键，指引「移出手持即退出选择」，
     *       **不追加剩余时间**（这类会话没有倒计时）；</li>
     *   <li><b>其余</b>（立牌主动）—— 用原四键，指引「下蹲+右键 退出选择」，末尾追加**黄色**
     *       「（剩余 N 秒）」，口径与改动前逐字一致。</li>
     * </ul>
     *
     * <p>四态优先级：① 有有效目标 → 绿 {@code .valid}；② 否则准星命中但不可选 →
     * 红 {@code .rejected}（参数 = 本次会话 {@link TargetType} 对应的有效目标名）；
     * ③ 否则 → 白 {@code .no_target_self}（{@link #allowSelf()} 为真）或
     * {@code .no_target}（为假），参数 = 本次会话的目标类别。
     */
    private static Component steadyPrompt() {
        String base = holdToSelect ? "msg.astral_dice.target_select.prompt.hold" : "msg.astral_dice.target_select.prompt";
        Component confirmKey = promptKey(KeyBindingSetup.TARGET_SELECT_CONFIRM_KEY);
        Component selfKey = promptKey(KeyBindingSetup.TARGET_SELECT_SELF_KEY);
        Component cancelKey = promptKey(KeyBindingSetup.TARGET_SELECT_CANCEL_KEY);
        Component main;
        if (groundAiming) {
            main = (groundValid
                    ? Component.translatable("msg.astral_dice.target_select.ground.valid", confirmKey, cancelKey)
                    : Component.translatable("msg.astral_dice.target_select.ground.invalid", cancelKey))
                    .withStyle(groundValid ? ChatFormatting.GREEN : ChatFormatting.RED);
        } else if (holdToSelect) {
            if (currentTarget != null) {
                main = Component.translatable(base + ".valid", confirmKey)
                        .withStyle(ChatFormatting.GREEN);
            } else if (rejectedTarget != null) {
                main = TargetPromptCategories.rejected(actionId, targetType, null)
                        .withStyle(ChatFormatting.RED);
            } else if (allowSelf()) {
                main = Component.translatable(base + ".no_target_self", TargetPromptCategories.name(actionId, targetType), selfKey)
                        .withStyle(ChatFormatting.WHITE);
            } else {
                main = Component.translatable(base + ".no_target", TargetPromptCategories.name(actionId, targetType))
                        .withStyle(ChatFormatting.WHITE);
            }
        } else {
            if (currentTarget != null) {
                main = Component.translatable(base + ".valid", confirmKey, cancelKey)
                        .withStyle(ChatFormatting.GREEN);
            } else if (rejectedTarget != null) {
                main = TargetPromptCategories.rejected(actionId, targetType, cancelKey)
                        .withStyle(ChatFormatting.RED);
            } else if (allowSelf()) {
                main = Component.translatable(base + ".no_target_self", TargetPromptCategories.name(actionId, targetType), selfKey, cancelKey)
                        .withStyle(ChatFormatting.WHITE);
            } else {
                main = Component.translatable(base + ".no_target", TargetPromptCategories.name(actionId, targetType), cancelKey)
                        .withStyle(ChatFormatting.WHITE);
            }
        }
        if (holdToSelect) {
            // 无倒计时 ⇒ 不拼「（剩余 N 秒）」
            return main;
        }
        Component time = Component.translatable("msg.astral_dice.target_select.time", remainingSeconds())
                .withStyle(ChatFormatting.YELLOW);
        return Component.empty().append(main).append(time);
    }

    /**
     * 显示一条瞬态 actionbar 提示（{@code ACTIONBAR_TICKS} 内不被常驻提示覆盖）。
     *
     * <p>口径裁决（2026-09-18 用户裁决，维持现状）：瞬态提示**刻意不追加剩余时间** ——
     * 「（剩余 N 秒）」只出现在四态常驻提示里（见 {@link #steadyPrompt}）。瞬态是点击反馈，
     * 与常驻倒计时拼在同一条上会出现时间跳变的观感。
     */
    private static void showPrompt(Component prompt) {
        transientPrompt = prompt;
        Minecraft mc = Minecraft.getInstance();
        transientPromptUntil = (mc.level == null ? 0L : mc.level.getGameTime()) + ACTIONBAR_TICKS;
        ModClientEvents.showActionBar(prompt, ACTIONBAR_TICKS);
    }

    /** 四种选中输入的调试输出（供日志/用例断言区分；格式固定，勿改） */
    public static void logPrompt(String key, String action) {
        LOGGER.debug("[Astral Dice][TargetSelectPrompt] key={} action={}", key, action);
    }

    // === 射线目标 ===

    private static void updateRaycastTarget(Minecraft mc) {
        if (!(mc.player instanceof LocalPlayer player)) {
            currentTarget = null;
            rejectedTarget = null;
            nearbyTargets.clear();
            return;
        }
        if (groundAiming) {
            updateGroundAim(player);
            return;
        }
        if (!USE_SABLE) {
            double maxDist = raycastRange(mc);
            Vec3 eye = player.getEyePosition(1.0F);
            Vec3 look = player.getViewVector(1.0F);
            HitResult blockHit = player.pick(maxDist, 1.0F, false);
            Vec3 obstruction = blockHit.getType() == HitResult.Type.MISS ? null : blockHit.getLocation();
            updateAimedTarget(player, TargetSelectionGeometry.Ray.clipped(
                    eye, look, maxDist, obstruction, player.getBoundingBox()), DeltaTracker.ONE, List.of());
        }
        updateNearbyTargets(player);
    }

    static boolean usesSableTargeting() {
        return USE_SABLE;
    }

    static void updateSableRay(Minecraft mc, Camera camera, DeltaTracker deltaTracker) {
        if (USE_SABLE && isActive() && !groundAiming && mc.screen == null && mc.player != null) {
            LocalPlayer player = mc.player;
            updateAimedTarget(player, TargetOutlineCapture.sableFrameRay(player, camera, deltaTracker),
                    deltaTracker, TargetOutlineCapture.renderedEntities());
        }
    }

    static TargetSelectionGeometry.Ray createSableRay(LocalPlayer player, Camera camera, DeltaTracker deltaTracker) {
        // Match GameRenderer's picking time. The local player keeps ticking during a freeze.
        return TargetSelectionSable.ray(player, camera, deltaTracker.getGameTimeDeltaPartialTick(true), raycastRange(Minecraft.getInstance()));
    }

    private static void updateAimedTarget(LocalPlayer player, TargetSelectionGeometry.Ray ray,
                                          DeltaTracker deltaTracker, Collection<LivingEntity> rendered) {
        LivingEntity aimed = pickFrameTarget(player, ray, deltaTracker, rendered);
        LivingEntity newTarget = null;
        LivingEntity newRejected = null;
        if (aimed != null && aimed != player && aimed.isAlive()) {
            if (matchesTarget(player, aimed)
                    && isWithinLogicalRange(player, aimed)) {
                newTarget = aimed;
            } else {
                // 命中但不可选（会话目标类型不符 / 超出半径）：走 1/24 细边；
                // 「对准错误目标」的提示自 2026-09-18 起是**稳态红字**（见 steadyPrompt），
                // 不再在此处抛瞬态 showPrompt —— 否则每 tick 都会与稳态文案来回跳。
                newRejected = aimed;
            }
        }
        if (newTarget != currentTarget) {
            if (newTarget != null) {
                LOGGER.debug("[Astral Dice][TargetSelectionClient] target={}({}) hostile={} friendly={}",
                        newTarget.getId(), newTarget.getName().getString(),
                        isHostile(newTarget), isFriendly(player, newTarget));
            } else {
                LOGGER.debug("[Astral Dice][TargetSelectionClient] target=none");
            }
        }
        // 四态②（红字「对准错误目标」）的可断言读数（2026-09-19 用户裁决「补，仅 DEBUG，三条线对等」）：
        // 此前 rejectedTarget 只赋值、不打日志 ⇒ ②态只能靠人眼判、无法进自动化用例。
        // 与上面的 target 读数同口径：**只在变化时打印**（按前值去重）。
        if (newRejected != rejectedTarget) {
            if (newRejected != null) {
                LOGGER.debug("[Astral Dice][TargetSelectionClient] rejected={}({}) hostile={} friendly={}",
                        newRejected.getId(), newRejected.getName().getString(),
                        isHostile(newRejected), isFriendly(player, newRejected));
            } else {
                LOGGER.debug("[Astral Dice][TargetSelectionClient] rejected=none");
            }
        }
        currentTarget = newTarget;
        rejectedTarget = newRejected;
    }

    /** 准星命中取方块遮挡之前离视点最近的目标外框，外框与描边共用。 */
    private static LivingEntity pickFrameTarget(LocalPlayer player, TargetSelectionGeometry.Ray ray,
                                                 DeltaTracker deltaTracker, Collection<LivingEntity> rendered) {
        Collection<Entity> candidates = player.level().getEntities(player, ray.searchBox());
        if (!rendered.isEmpty()) {
            // Fast-moving entities can render outside the bounds stored in the spatial index.
            candidates = new LinkedHashSet<>(candidates);
            candidates.addAll(rendered);
        }

        LivingEntity best = null;
        double bestDistSq = ray.limitSquared();
        for (Entity entity : candidates) {
            if (!(entity instanceof LivingEntity living) || !canAimAt(player, living)) continue;

            TargetSelectionGeometry.Frame frame = TargetSelectionHighlighter.hitFrame(living, deltaTracker);
            double distSq = frame.hitDistanceSquared(ray.eye(), ray.end());
            if (distSq <= bestDistSq) {
                bestDistSq = distSq;
                best = living;
            }
        }
        return best;
    }

    static boolean shouldCaptureSableOutline(LocalPlayer player, LivingEntity entity) {
        return player != null && canAimAt(player, entity) && isWithinLogicalRange(player, entity);
    }

    private static boolean canAimAt(LocalPlayer player, LivingEntity entity) {
        return entity != player && entity.level() == player.level()
                && entity.isAlive() && !entity.isSpectator() && entity.isPickable();
    }

    private static boolean isWithinLogicalRange(LocalPlayer player, LivingEntity entity) {
        return com.merlinkitsune.astral_dice.target.TargetRangeRules.withinRange(targetType, radius, player, entity);
    }

    /** 半径内其它可选目标（渲染 1/128 细边）：按距离升序取最近 {@link #NEARBY_TARGET_LIMIT} 个 */
    private static void updateNearbyTargets(LocalPlayer player) {
        nearbyTargets.clear();
        double searchRadius = raycastRange(Minecraft.getInstance());
        AABB search = player.getBoundingBox().inflate(searchRadius);
        List<LivingEntity> found = new ArrayList<>();
        for (Entity entity : player.level().getEntities(player, search)) {
            if (!(entity instanceof LivingEntity living) || living == player) continue;
            if (!living.isAlive() || living.isSpectator()) continue;
            // 与瞄准判定同源，放行「类玩家生物」（附属注册面，见 PlayerLikeTargets）
            if (!matchesTarget(player, living)) continue;
            if (!com.merlinkitsune.astral_dice.target.TargetRangeRules.withinRange(targetType, radius, player, living)) continue;
            found.add(living);
        }
        found.sort(Comparator.comparingDouble((LivingEntity living) -> player.distanceToSqr(living)));
        for (int i = 0; i < found.size() && i < NEARBY_TARGET_LIMIT; i++) {
            nearbyTargets.add(found.get(i));
        }
    }

    // === 输入事件（游戏总线，仅客户端） ===

    /**
     * 选择期间接管鼠标（强力胶式按键语义）：
     * 左键 = 释放（确认目标）；右键 = 对自身使用（会话允许时）或收起（只能对目标释放时）；右键 + 潜行 = 收起。
     *
     * <p>用 `InputEvent.MouseButton.Pre` 而非 KeyMapping：选择期间必须**先于原版**截住左键攻击
     * 与右键使用，原版逻辑与其它模组的鼠标绑定都不应生效（事件一律取消）。
     *
     * <p><b>界面打开时必须整体放行</b>（2026-09-25 修复：手持效果牌时 ESC 暂停菜单所有按键点不动）：
     * 本事件在**界面打开时也照常派发** —— {@code MouseHandler#onPress} 里
     * {@code if (ClientHooks.onMouseButtonPre(...)) return;}（1.21.1 反编译源码
     * {@code net/minecraft/client/MouseHandler.java:87}）位于
     * {@code if (this.minecraft.screen == null) … else screen.mouseClicked(...)}（同文件 :90-106）
     * **之前**，且它不看 `screen` 是否为空 ⇒ 取消该事件会让 `onPress` 直接 return，
     * `Screen#mouseClicked` 根本收不到这次点击，暂停菜单 / 背包的按钮自然全部点不动。
     * 「手持即选择」类会话在开界面时**刻意不取消**（见 {@link #onScreenOpening} 的 {@code holdToSelect} 分支），
     * 故手持效果牌按 ESC 时该分支必然被踩中；放行的同时也不能再执行会话动作（左键确认 /
     * 右键自用 / 右键+潜行取消）与 {@link #notifyHeldSelectorBlocked()} 的 actionbar 提示 ——
     * 否则「点一下暂停菜单」会顺手确认一个目标或在菜单里弹提示。
     * 界面关闭后会话状态原样保留、照旧继续（{@code holdToSelect} 的收官判据仍是「物品离开主手」）。
     */
    private static final Set<Integer> SWALLOWED_MOUSE_BUTTONS = new HashSet<>();

    private enum SelectorAction {
        NONE, CONFIRM, SELF, CANCEL
    }

    private static boolean matchesModifier(KeyMapping mapping, InputConstants.Key input) {
        return !mapping.isUnbound() && mapping.getKey().equals(input)
                && mapping.getKeyModifier() != KeyModifier.NONE
                && mapping.getKeyModifier().isActive(null);
    }

    private static boolean matchesPlain(KeyMapping mapping, InputConstants.Key input) {
        return !mapping.isUnbound() && mapping.getKey().equals(input)
                && mapping.getKeyModifier() == KeyModifier.NONE;
    }

    private static boolean matchesBinding(KeyMapping mapping, InputConstants.Key input) {
        return matchesModifier(mapping, input) || matchesPlain(mapping, input);
    }

    private static void suppressCompetingKeyMappings(InputConstants.Key input) {
        Minecraft mc = Minecraft.getInstance();
        if (mc == null || mc.options == null) return;
        for (KeyMapping mapping : mc.options.keyMappings) {
            if (mapping == null || mapping.isUnbound()) continue;
            if (!mapping.getKey().equals(input)) continue;
            mapping.setDown(false);
            while (mapping.consumeClick()) {}
        }
    }

    private static SelectorAction resolveAction(InputConstants.Key input) {
        if (allowSelf() && matchesModifier(KeyBindingSetup.TARGET_SELECT_SELF_KEY, input)) return SelectorAction.SELF;
        if (!holdToSelect && matchesModifier(KeyBindingSetup.TARGET_SELECT_CANCEL_KEY, input)) return SelectorAction.CANCEL;
        if (matchesModifier(KeyBindingSetup.TARGET_SELECT_CONFIRM_KEY, input)) return SelectorAction.CONFIRM;

        if (allowSelf() && matchesPlain(KeyBindingSetup.TARGET_SELECT_SELF_KEY, input)) return SelectorAction.SELF;
        if (!holdToSelect && matchesPlain(KeyBindingSetup.TARGET_SELECT_CANCEL_KEY, input)) return SelectorAction.CANCEL;
        if (matchesPlain(KeyBindingSetup.TARGET_SELECT_CONFIRM_KEY, input)) return SelectorAction.CONFIRM;
        return SelectorAction.NONE;
    }

    private static void confirmSelf() {
        if (!isActive() || !allowSelf()) return;
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;
        int selfId = mc.player.getId();
        LOGGER.debug("[Astral Dice][TargetSelectionClient] self-confirm sent token={} target={}(self)",
                token, selfId);
        PacketDistributor.sendToServer(new TargetSelectConfirmPayload(token, selfId));
        deactivate();
    }

    private static void dispatchAction(SelectorAction action) {
        switch (action) {
            case CONFIRM -> confirmByPrimaryClick();
            case SELF -> confirmSelf();
            case CANCEL -> {
                logPrompt("cancel_binding", "cancel");
                cancel("cancel_binding");
            }
            case NONE -> {}
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseButton(InputEvent.MouseButton.Pre event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) {
            SWALLOWED_MOUSE_BUTTONS.clear();
            return;
        }
        int button = event.getButton();
        if (mc.screen != null) {
            if (event.getAction() == GLFW.GLFW_RELEASE) {
                SWALLOWED_MOUSE_BUTTONS.remove(button);
            }
            return;
        }
        if (event.getAction() == GLFW.GLFW_RELEASE) {
            if (SWALLOWED_MOUSE_BUTTONS.remove(button)) {
                event.setCanceled(true);
            }
            return;
        }
        InputConstants.Key input = InputConstants.Type.MOUSE.getOrCreate(button);
        if (!isActive()) {
            if (event.getAction() == GLFW.GLFW_PRESS
                    && (matchesBinding(KeyBindingSetup.TARGET_SELECT_CONFIRM_KEY, input)
                    || matchesBinding(KeyBindingSetup.TARGET_SELECT_SELF_KEY, input))) {
                notifyHeldSelectorBlocked();
            }
            return;
        }
        if (event.getAction() == GLFW.GLFW_PRESS) {
            SelectorAction action = resolveAction(input);
            if (action != SelectorAction.NONE) {
                SWALLOWED_MOUSE_BUTTONS.add(button);
                dispatchAction(action);
                event.setCanceled(true);
            }
        } else if (SWALLOWED_MOUSE_BUTTONS.contains(button)) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onKeyInput(InputEvent.Key event) {
        if (Minecraft.getInstance().screen != null || !isActive() || event.getAction() != GLFW.GLFW_PRESS) return;
        InputConstants.Key input = InputConstants.getKey(event.getKey(), event.getScanCode());
        SelectorAction action = resolveAction(input);
        if (action == SelectorAction.NONE) return;
        suppressCompetingKeyMappings(input);
        dispatchAction(action);
    }

    /**
     * 手持选择器类效果牌且本轮次数已用尽时的左键提示。
     *
     * <p>文案与判据和自身牌 {@code BaseEffectCardItem#isBlockedOnClient} 完全一致(同一个 lang 键
     * {@code msg.astral_dice.effect_card_burst_full},含剩余秒数),只在本地显示、不发包。
     * 未选中目标时的左键原本完全静默,玩家只会觉得"牌没反应"。
     */
    private static void notifyHeldSelectorBlocked() {
        Minecraft mc = Minecraft.getInstance();
        LocalPlayer player = mc.player;
        if (player == null) return;
        if (!(player.getMainHandItem().getItem()
                instanceof com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem card)
                || card.selectorActionId() == null) {
            return;
        }
        if (!com.merlinkitsune.astral_dice.item.card.EffectCardPeriod.isBlocked(player)) return;
        int seconds = com.merlinkitsune.astral_dice.item.card.EffectCardPeriod.getRemainingBlockSeconds(player);
        ActionBars.localDeny("msg.astral_dice.effect_card_burst_full", seconds);
    }

    /**
     * 选择期间拦截滚轮(防切栏/缩放等) —— **「手持即选择」类会话例外**(2026-09-19 用户报告并裁决)。
     *
     * <p>立牌主动的会话是「按键开局」的:拦滚轮可避免换槽顺手把会话弄没。
     * 但效果牌走的是「手持即选择」——主手拿着牌就自动开会话,此时**滚轮必须可用**:
     * 玩家正是靠滚轮换到别的槽位把牌换下主手来收官(见 {@code target/HoldToSelect#stillHeld}),
     * 拦滚轮等于把牌焊在手上(用户报告:可释放时滚轮不可用)。
     */
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onMouseScroll(InputEvent.MouseScrollingEvent event) {
        if (!isActive()) return;
        if (holdToSelect) return;
        event.setCanceled(true);
    }

    /**
     * 界面打开时的处理。
     *
     * <p>三类口径：
     * <ul>
     *   <li>{@link ChatScreen} 一律豁免 —— 命令聊天是刻意保留的通道（输指令 / 自动化测试注入命令）；</li>
     *   <li><b>手持即选择类会话一律不取消</b>（2026-09-25「手持即选择」）—— 玩家仍握着牌，开背包 /
     *       按 ESC 只是暂时盖住提示，关掉界面后提示照常；收官只由「物品离开主手」触发；</li>
     *   <li>其余会话（立牌主动）—— {@link PauseScreen}（ESC 菜单）即取消（{@code key=esc action=cancel}），
     *       其它界面（背包等）也取消（{@code reason=screen}），口径与改动前逐字一致。</li>
     * </ul>
     */
    @SubscribeEvent
    public static void onScreenOpening(ScreenEvent.Opening event) {
        if (event.getScreen() != null) {
            SWALLOWED_MOUSE_BUTTONS.clear();
        }
        if (!isActive() || event.getScreen() == null) return;
        if (event.getScreen() instanceof ChatScreen) return;
        if (event.getScreen() instanceof PauseScreen) {
            logPrompt("esc", "cancel");
            cancel("esc");
            return;
        }
        if (holdToSelect) return;
        cancel("screen");
    }
}
