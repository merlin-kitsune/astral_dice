package com.merlinkitsune.astral_dice.item.sign;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.entity.InkShadowPortalEntity;
import com.merlinkitsune.astral_dice.event.PlayerEffectProtection;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.starengine.event.ModEffectRemoval;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.protocol.game.ClientboundSetCarriedItemPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;

import java.util.ArrayList;
import java.util.List;
import java.util.StringJoiner;
import java.util.UUID;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/**
 * 小猎手立牌「暗影之门 / 双生之影」的服务端状态机（1.20.1 等价实现）。
 *
 * <p>所有状态存放在玩家附件（仅服务端、不参与同步）：pending 起始门 uuid / 维度 / 窗口截止刻、
 * 放置窗口内被强制锁定的快捷栏槽位、被动层数与「主人名下存活门对」的到期刻列表。
 *
 * <p>生命周期：
 * <ol>
 *   <li>首门：生成 PENDING 传送门实体 + 写 pending + 加移速 + 锁快捷栏；</li>
 *   <li>终点门：取起始门实体 → 双向 {@code activate} 配对（含跨维度坐标）→ 清 pending / 移速 / 槽位锁；</li>
 *   <li>窗口超时 / 死亡 / 登出：销毁起始门并清空全部临时状态（{@link #voidPortal}）。</li>
 * </ol>
 *
 * <p><b>1.20.1 平台差异</b>：{@code ADD_VALUE → ADDITION}、{@code ADD_MULTIPLIED_TOTAL → MULTIPLY_TOTAL}、
 * 修饰符 UUID 由 {@link SignAttributeUtil} 按 key 派生；{@code ModEffects.INKSHADOW_STACK} 是
 * {@code RegistryObject} ⇒ 引用处 {@code .get()}。
 */
public final class InkShadowSignManager {

    public static final String SIGN_ID = InkShadowSignItem.SIGN_ID;

    private InkShadowSignManager() {
    }

    //  放置

    /** 放置窗口的截止刻（未进入窗口时为 0）。 */
    public static long pendingDeadline(Player player) {
        return pendingDeadline((LivingEntity) player);
    }

    public static long pendingDeadline(LivingEntity holder) {
        return holder == null ? 0L : ModAttachments.getInkShadowPendingDeadline(holder);
    }

    public static int pendingRemainingTicks(LivingEntity holder) {
        if (holder == null || ModAttachments.getInkShadowPendingUuid(holder).isEmpty()) return 0;
        long remaining = ModAttachments.getInkShadowPendingDeadline(holder) - holder.level().getGameTime();
        return remaining <= 0L ? 0 : (int) Math.min(Integer.MAX_VALUE, remaining);
    }

    /** 只读校验当前 pending 起点门是否可完成配对（不强制加载卸载区块）。 */
    public static boolean canPlaceEndPortal(LivingEntity holder) {
        if (holder == null || !hasPending(holder) || !(holder.level() instanceof ServerLevel sl)) return false;
        MinecraftServer server = sl.getServer();
        if (server == null) return false;
        String uuid = ModAttachments.getInkShadowPendingUuid(holder);
        if (uuid.isEmpty()) return false;
        ServerLevel pendingLevel = dimensionLevel(server, ModAttachments.getInkShadowPendingDim(holder));
        if (pendingLevel == null) return false;
        UUID id;
        try {
            id = UUID.fromString(uuid);
        } catch (IllegalArgumentException e) {
            return false;
        }
        if (pendingLevel.getEntity(id) instanceof InkShadowPortalEntity found && !found.isRemoved()) {
            return true;
        }
        long packed = ModAttachments.getInkShadowPendingPos(holder);
        if (packed == Long.MIN_VALUE) return false;
        BlockPos pendingPos = BlockPos.of(packed);
        return !pendingLevel.hasChunk(pendingPos.getX() >> 4, pendingPos.getZ() >> 4);
    }

    /**
     * 主动技能键的**前置钩子**（由 {@code ModNetwork.SignActivateMessage#handle} 在
     * {@code BaseSignItem.performSkillForCurio} 之前调用）。
     *
     * <p>窗口内按第二下时 {@code isSignActiveLocked} 会因锁定态把按键拦死，故这里绕过整条
     * {@code performSkill} 直接放终点门：一次主动只结算一次（不重复触发风扇筹码 / 电流核心 /
     * {@code SignActiveTriggeredEvent}）。返回 true 表示本按键已被本立牌消费。
     */
    public static boolean tryPlaceEndFromKey(ServerPlayer player) {
        if (player == null || !hasPending(player)) return false;
        if (!InkShadowSignItem.isEquipped(player)) {
            voidPortal(player);
            return true;
        }
        BlockPos pos = InkShadowSignItem.resolvePlacePos(player);
        if (pos == null) {
            SignActionBar.sendSignActionBarColored(player, ChatFormatting.RED, "msg.astral_dice.inkshadow_no_ground");
            return true;
        }
        placeEndPortal((ServerLevel) player.level(), player, pos, player.level().getGameTime());
        return true;
    }

    /** 一次按键：窗口内 ⇒ 放终点门；否则 ⇒ 放起始门。返回 false 时本次主动不结算（不进冷却）。 */
    public static boolean placePortal(ServerLevel level, ServerPlayer player, BlockPos pos) {
        if (player == null || level == null || pos == null) return false;
        long now = level.getGameTime();
        if (hasPending(player)) {
            return placeEndPortal(level, player, pos, now);
        }
        // 窗口已过期但 tick 还没清掉残留 pending：先销毁旧起始门，本次按新的起始门处理
        if (!ModAttachments.getInkShadowPendingUuid(player).isEmpty()) {
            voidPortal(player);
        }
        return placeStartPortal(level, player, pos, now);
    }

    /** 实体动作阶段 1：放置起始门进入放置窗口。 */
    public static boolean placeStartForEntity(ServerLevel level, LivingEntity holder, BlockPos pos) {
        if (holder == null || level == null || pos == null || hasPending(holder)) return false;
        if (!ModAttachments.getInkShadowPendingUuid(holder).isEmpty()) {
            voidPortal(holder);
        }
        return placeStartPortal(level, holder, pos, level.getGameTime());
    }

    /** 实体动作阶段 2：放置终点门并成对激活。 */
    public static boolean placeEndForEntity(ServerLevel level, LivingEntity holder, BlockPos pos) {
        if (holder == null || level == null || pos == null || !hasPending(holder)) return false;
        return placeEndPortal(level, holder, pos, level.getGameTime());
    }

    private static boolean placeStartPortal(ServerLevel level, LivingEntity holder, BlockPos pos, long now) {
        InkShadowPortalEntity portal = new InkShadowPortalEntity(level, holder.getUUID());
        portal.setPending(now + InkShadowSignItem.WINDOW_TICKS);
        // 实体锚在地块底面（pos.getY()），模型由渲染器的 GROUND_LIFT 抬到正好贴地
        portal.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        portal.setYRot(holder.getYRot());
        if (!level.addFreshEntity(portal)) return false;
        // 放置即钉区块：门如果在别的维度/远处，没有玩家 ticket 它连第一次 tick 都跑不到，
        // 区块一卸载门就丢（2026-11-11 跨维度实机）。交由实体本身记账，到期/同刻作废时统一释放。
        portal.forceOwnChunk();

        ModAttachments.setInkShadowPendingUuid(holder, portal.getUUID().toString());
        ModAttachments.setInkShadowPendingDim(holder, level.dimension().location().toString());
        ModAttachments.setInkShadowPendingDeadline(holder, now + InkShadowSignItem.WINDOW_TICKS);
        ModAttachments.setInkShadowPendingPos(holder, pos.asLong());
        // 放置窗口内锁死快捷栏：切武器走的是 selected 槽位，强行回写即可（背包重排后下一 tick 继续回写）
        ModAttachments.setInkShadowLockedSlot(holder, holder instanceof Player player ? player.getInventory().selected : -1);
        SignAttributeUtil.apply(holder, Attributes.MOVEMENT_SPEED, InkShadowSignItem.SPEED_MODIFIER_KEY,
                InkShadowSignItem.SPEED_AMPLIFIER, AttributeModifier.Operation.MULTIPLY_TOTAL);
        if (SignSkillUpgrade.INKSHADOW_INVISIBILITY.value(
                SignEquipCheck.findActiveSign(holder, ModItems.INKSHADOW_SIGN.get()), 0) > 0) {
            PlayerEffectProtection.apply(holder, new MobEffectInstance(ModEffects.INKSHADOW_PLACING.get(),
                    InkShadowSignItem.WINDOW_TICKS, 0, false, false, false));
        }
        // 本 tick 的唯一 actionbar 由 event/InkShadowSignEvents#onSignActiveTriggered 走公用
        // SignActiveTriggeredEvent 通道发送（此处再发会与默认「主动技能已启动」争同一槽位）
        return true;
    }

    private static boolean placeEndPortal(ServerLevel level, LivingEntity holder, BlockPos pos, long now) {
        InkShadowPortalEntity start = resolvePendingPortal(holder);
        if (start == null || start.isRemoved()) {
            // 起始门所在区块未加载 ⇒ 无法建立双向引用；保留窗口让玩家回到起始门附近重试
            if (holder instanceof Player player) {
                SignActionBar.sendSignActionBarColored(player, ChatFormatting.RED, "msg.astral_dice.inkshadow_no_start");
            }
            return false;
        }
        InkShadowPortalEntity end = new InkShadowPortalEntity(level, holder.getUUID());
        end.setPos(pos.getX() + 0.5D, pos.getY(), pos.getZ() + 0.5D);
        end.setYRot(holder.getYRot());
        if (!level.addFreshEntity(end)) return false;
        end.forceOwnChunk();

        long expireTick = now + InkShadowSignItem.PAIR_LIFETIME_TICKS;
        String startDim = start.level().dimension().location().toString();
        String endDim = level.dimension().location().toString();
        Vec3 startPos = new Vec3(start.getX(), start.getY(), start.getZ());
        Vec3 endPos = new Vec3(end.getX(), end.getY(), end.getZ());
        start.activate(expireTick, end.getUUID(), endDim, endPos);
        end.activate(expireTick, start.getUUID(), startDim, startPos);
        registerLivePair(holder, expireTick);

        clearPending(holder);
        if (holder instanceof Player player) {
            ChatNotices.send(player, "msg.astral_dice.inkshadow_place_end");
        }
        return true;
    }

    /** 窗口/死亡/登出：销毁起始门并清空一切临时状态（幂等）。 */
    public static void voidPortal(Player player) {
        voidPortal((LivingEntity) player);
    }

    public static void voidPortal(LivingEntity holder) {
        if (holder == null) return;
        if (ModAttachments.getInkShadowPendingUuid(holder).isEmpty()
                && ModAttachments.getInkShadowPendingDeadline(holder) == 0L
                && ModAttachments.getInkShadowLockedSlot(holder) < 0
                && !holder.hasEffect(ModEffects.INKSHADOW_PLACING.get())) {
            return;
        }
        InkShadowPortalEntity start = resolvePendingPortal(holder);
        if (start != null && !start.isRemoved()) start.discard();
        clearPending(holder);
    }

    private static void clearPending(LivingEntity holder) {
        ModAttachments.setInkShadowPendingUuid(holder, "");
        ModAttachments.setInkShadowPendingDim(holder, "");
        ModAttachments.setInkShadowPendingDeadline(holder, 0L);
        ModAttachments.setInkShadowPendingPos(holder, Long.MIN_VALUE);
        ModAttachments.setInkShadowLockedSlot(holder, -1);
        SignAttributeUtil.remove(holder, Attributes.MOVEMENT_SPEED, InkShadowSignItem.SPEED_MODIFIER_KEY);
        ModEffectRemoval.remove(holder, ModEffects.INKSHADOW_PLACING.get());
    }

    /** pending 是否仍在 30s 窗口内（判定含截止刻，服务端/客户端同值）。 */
    public static boolean hasPending(Player player) {
        return hasPending((LivingEntity) player);
    }

    public static boolean hasPending(LivingEntity holder) {
        if (holder == null) return false;
        if (ModAttachments.getInkShadowPendingUuid(holder).isEmpty()) return false;
        long deadline = ModAttachments.getInkShadowPendingDeadline(holder);
        return deadline > 0L && holder.level().getGameTime() < deadline;
    }

    private static InkShadowPortalEntity resolvePendingPortal(LivingEntity holder) {
        if (holder == null) return null;
        String uuid = ModAttachments.getInkShadowPendingUuid(holder);
        if (uuid.isEmpty()) return null;
        MinecraftServer server = holder.level() instanceof ServerLevel sl ? sl.getServer() : null;
        if (server == null) return null;
        ServerLevel level = dimensionLevel(server, ModAttachments.getInkShadowPendingDim(holder));
        if (level == null) return null;
        UUID id;
        try {
            id = UUID.fromString(uuid);
        } catch (IllegalArgumentException e) {
            return null;
        }
        InkShadowPortalEntity portal = level.getEntity(id) instanceof InkShadowPortalEntity found ? found : null;
        if (portal != null) return portal;
        // 起点门所在区块可能已卸载(玩家跨维度 / 远走)：按记录的坐标强制加载区块后再解析一次
        long packed = ModAttachments.getInkShadowPendingPos(holder);
        if (packed == Long.MIN_VALUE) return null;
        BlockPos pendingPos = BlockPos.of(packed);
        level.getChunk(pendingPos.getX() >> 4, pendingPos.getZ() >> 4);
        return level.getEntity(id) instanceof InkShadowPortalEntity reloaded ? reloaded : null;
    }

    private static ServerLevel dimensionLevel(MinecraftServer server, String dimension) {
        if (server == null || dimension == null || dimension.isEmpty()) return null;
        ResourceLocation id = ResourceLocation.tryParse(dimension);
        if (id == null) return null;
        return server.getLevel(ResourceKey.create(Registries.DIMENSION, id));
    }

    //  每 tick（服务端）

    public static void tickPlayer(ServerPlayer player) {
        if (player == null || player.level().isClientSide()) return;
        // 1) 窗口超时：销毁起始门、解除移速与槽位锁
        if (!ModAttachments.getInkShadowPendingUuid(player).isEmpty() && !hasPending(player)) {
            voidPortal(player);
            return;
        }
        // 2) 窗口内强锁快捷栏（玩家可改 selected，但每 tick 回写）；未佩戴 ⇒ 窗口作废
        if (hasPending(player)) {
            if (!InkShadowSignItem.isEquipped(player)) {
                voidPortal(player);
                return;
            }
            int locked = ModAttachments.getInkShadowLockedSlot(player);
            int size = player.getInventory().items.size();
            if (locked >= 0 && locked < size && locked != player.getInventory().selected) {
                player.getInventory().selected = locked;
                // 必须通知客户端，否则 HUD 槽位与真实手持不一致
                player.connection.send(new ClientboundSetCarriedItemPacket(locked));
            }
        }
        // 3) 被动层数到期/离身时撤掉攻击修饰符（幂等）
        refreshStacks(player);
    }

    public static void tickEntity(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide() || holder instanceof Player) return;
        if (!ModAttachments.getInkShadowPendingUuid(holder).isEmpty() && !hasPending(holder)) {
            voidPortal(holder);
            ActorSigns.unlockInkShadow(holder);
        } else if (hasPending(holder) && !InkShadowSignItem.isEquipped(holder)) {
            voidPortal(holder);
            ActorSigns.unlockInkShadow(holder);
        }
        if (holder.tickCount % 20 == 0) {
            refreshStacks(holder);
        }
    }

    //  被动「双生之影」

    /** 门主人 +1 层：层数不再按时间过期，只要主人名下还有存活门对就持续生效（用户 2026-11-10 口径）。 */
    public static void addStack(Player owner) {
        addStack((LivingEntity) owner);
    }

    public static void addStack(LivingEntity owner) {
        if (owner == null || owner.level().isClientSide()) return;
        if (!InkShadowSignItem.isEquipped(owner)) return;
        int stacks = ModAttachments.getInkShadowStacks(owner) + 1;
        ModAttachments.setInkShadowStacks(owner, stacks);
        refreshStacks(owner);
    }

    /** 按附件真值重算攻击加成与 HUD 指示器（幂等；没有存活门对 / 立牌离身 ⇒ 移除修饰符与图标）。 */
    public static void refreshStacks(Player player) {
        refreshStacks((LivingEntity) player);
    }

    public static void refreshStacks(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        long now = holder.level().getGameTime();
        int stacks = ModAttachments.getInkShadowStacks(holder);
        long deadline = livePairDeadline(holder);
        if (stacks <= 0 || deadline <= 0L) {
            // 门对全部到期 ⇒ 层数清零：被动只在「有属于自己的传送门存在」时生效
            ModAttachments.setInkShadowStacks(holder, 0);
            SignAttributeUtil.remove(holder, Attributes.ATTACK_DAMAGE, InkShadowSignItem.ATTACK_MODIFIER_KEY);
            refreshStackHud(holder, 0, 0L, now);
            return;
        }
        if (!InkShadowSignItem.isEquipped(holder)) {
            // 离身只是暂不生效；门对还在，重新装回即恢复当前层数
            SignAttributeUtil.remove(holder, Attributes.ATTACK_DAMAGE, InkShadowSignItem.ATTACK_MODIFIER_KEY);
            refreshStackHud(holder, 0, 0L, now);
            return;
        }
        SignAttributeUtil.apply(holder, Attributes.ATTACK_DAMAGE, InkShadowSignItem.ATTACK_MODIFIER_KEY,
                InkShadowSignItem.STACK_ATTACK_BONUS * stacks, AttributeModifier.Operation.ADDITION);
        refreshStackHud(holder, stacks, deadline, now);
    }

    /** 门对建立：登记到期刻（同一主人可同时存在多对，逐条记录，过期逐条剪掉）。 */
    private static void registerLivePair(LivingEntity owner, long expireTick) {
        List<Long> expiries = parseExpiries(ModAttachments.getInkShadowPairExpiries(owner));
        expiries.add(expireTick);
        writeExpiries(owner, expiries);
    }

    /**
     * 属于该实体的存活门对的最晚到期刻（0 = 一对都没有）。
     * 顺手把已过期的记录剪掉，因此不依赖门实体反过来通知：登出、重启、跨维度都自洽。
     */
    public static long livePairDeadline(Player player) {
        return livePairDeadline((LivingEntity) player);
    }

    public static long livePairDeadline(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return 0L;
        long now = holder.level().getGameTime();
        List<Long> all = parseExpiries(ModAttachments.getInkShadowPairExpiries(holder));
        List<Long> alive = new ArrayList<>();
        long deadline = 0L;
        for (long expiry : all) {
            if (expiry > now) {
                alive.add(expiry);
                if (expiry > deadline) deadline = expiry;
            }
        }
        if (alive.size() != all.size()) writeExpiries(holder, alive);
        return deadline;
    }

    private static List<Long> parseExpiries(String raw) {
        List<Long> expiries = new ArrayList<>();
        if (raw == null || raw.isEmpty()) return expiries;
        for (String part : raw.split(",")) {
            if (part.isEmpty()) continue;
            try {
                long expiry = Long.parseLong(part.trim());
                if (expiry > 0L) expiries.add(expiry);
            } catch (NumberFormatException ignored) {
                // 脏数据直接丢弃
            }
        }
        return expiries;
    }

    private static void writeExpiries(LivingEntity holder, List<Long> expiries) {
        StringJoiner joiner = new StringJoiner(",");
        for (long expiry : expiries) joiner.add(Long.toString(expiry));
        ModAttachments.setInkShadowPairExpiries(holder, joiner.toString());
    }

    /**
     * 被动层数的 HUD 指示器：图标 = 小猎手立牌贴图（{@code textures/mob_effect/inkshadow_stack.png}），
     * amplifier = 层数 - 1，持续时间 = 最晚存活门对的剩余时间；无门对 / 离身 ⇒ 摘掉图标。
     */
    private static void refreshStackHud(LivingEntity holder, int stacks, long expire, long now) {
        boolean present = holder.hasEffect(ModEffects.INKSHADOW_STACK.get());
        int duration = stacks <= 0 || expire <= now ? 0 : (int) Math.max(1L, expire - now);
        if (duration <= 0) {
            if (present) ModEffectRemoval.remove(holder, ModEffects.INKSHADOW_STACK.get());
            return;
        }
        MobEffectInstance current = holder.getEffect(ModEffects.INKSHADOW_STACK.get());
        int amplifier = stacks - 1;
        // 层数不变时只让原效果自然倒计时；差 1 秒以上才重挂，避免每 tick 刷包
        if (current != null && current.getAmplifier() == amplifier && current.getDuration() >= duration - 20) {
            return;
        }
        if (current != null) ModEffectRemoval.remove(holder, ModEffects.INKSHADOW_STACK.get());
        PlayerEffectProtection.apply(holder, new MobEffectInstance(
                ModEffects.INKSHADOW_STACK.get(), duration, amplifier, false, false, true));
    }

    /** 卸下立牌：放置窗口作废 + 被动层数清零（层数是「门主人」身份绑定，离身即失效）。 */
    public static void onUnequip(Player player) {
        onUnequip((LivingEntity) player);
    }

    public static void onUnequip(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return;
        if (!ModAttachments.getInkShadowPendingUuid(holder).isEmpty()) voidPortal(holder);
        if (ModAttachments.getInkShadowStacks(holder) > 0) {
            ModAttachments.setInkShadowStacks(holder, 0);
        }
        SignAttributeUtil.remove(holder, Attributes.ATTACK_DAMAGE, InkShadowSignItem.ATTACK_MODIFIER_KEY);
        refreshStackHud(holder, 0, 0L, holder.level().getGameTime());
    }
}
