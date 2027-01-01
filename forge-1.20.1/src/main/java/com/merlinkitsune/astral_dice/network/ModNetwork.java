package com.merlinkitsune.astral_dice.network;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.AttachedDataKey;
import com.merlinkitsune.astral_dice.component.ClientAstralData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.network.NetworkEvent;
import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.PacketDistributor;
import net.minecraftforge.network.simple.SimpleChannel;

import java.util.List;
import java.util.UUID;
import java.util.function.Supplier;
import net.minecraft.world.entity.LivingEntity;

/**
 * 1.20.1 Forge 网络层:SimpleChannel 承载 1.21 分支的 4 个载荷
 * (伤害数字/动作栏/立牌主动/卡牌栏打开)+ 附件同步消息。
 * 静态发送助手对应 1.21 的 PacketDistributor.sendTo* 调用面。
 */
public final class ModNetwork {
    /**
     * 版本互通门槛(见 AGENTS.md):通道协议版本号 = mod_version 的 major.minor(自动派生,禁止硬编码)。
     * FML 登录握手会交换本通道版本号并由两端各自的谓词校验,不匹配即拒绝连接;
     * 同二号位的 1.2.x ↔ 1.2.y 互通号相同,照常放行。
     */
    private static final String PROTOCOL_VERSION = VersionGate.interopVersion();
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new net.minecraft.resources.ResourceLocation(AstralDiceMod.MODID, "main"),
            () -> PROTOCOL_VERSION, VersionGate::accepts, VersionGate::accepts);

    private static final String SELECTOR_ELIGIBILITY_VERSION = "1";
    private static final SimpleChannel SELECTOR_ELIGIBILITY = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(AstralDiceMod.MODID, "target_select_eligibility"),
            () -> SELECTOR_ELIGIBILITY_VERSION,
            NetworkRegistry.acceptMissingOr(SELECTOR_ELIGIBILITY_VERSION::equals),
            NetworkRegistry.acceptMissingOr(SELECTOR_ELIGIBILITY_VERSION::equals));

    public static boolean supportsSelectorEligibility(ServerPlayer player) {
        return player.connection != null && SELECTOR_ELIGIBILITY.isRemotePresent(player.connection.connection);
    }

    public static void sendSelectorEligibility(ServerPlayer player, int token, int[] entityIds) {
        SELECTOR_ELIGIBILITY.send(PacketDistributor.PLAYER.with(() -> player),
                new TargetSelectEligibilityMessage(token, entityIds));
    }

    private ModNetwork() {
    }

    /** 在 FMLCommonSetupEvent.enqueueWork 中调用。 */
    public static void register() {
        com.merlinkitsune.astral_dice.party.PartyWire.register();
        com.merlinkitsune.astral_dice.research.ProjectWire.register();
        int id = 0;
        CHANNEL.registerMessage(id++, DamageNumberMessage.class,
                DamageNumberMessage::encode, DamageNumberMessage::decode, DamageNumberMessage::handle);
        CHANNEL.registerMessage(id++, ActionBarMessage.class,
                ActionBarMessage::encode, ActionBarMessage::decode, ActionBarMessage::handle);
        CHANNEL.registerMessage(id++, SignActivateMessage.class,
                SignActivateMessage::encode, SignActivateMessage::decode, SignActivateMessage::handle);
        CHANNEL.registerMessage(id++, OpenCardInventoryMessage.class,
                OpenCardInventoryMessage::encode, OpenCardInventoryMessage::decode, OpenCardInventoryMessage::handle);
        CHANNEL.registerMessage(id++, AttachmentSyncMessage.class,
                AttachmentSyncMessage::encode, AttachmentSyncMessage::decode, AttachmentSyncMessage::handle);
        CHANNEL.registerMessage(id++, TargetSelectStartMessage.class,
                TargetSelectStartMessage::encode, TargetSelectStartMessage::decode, TargetSelectStartMessage::handle);
        CHANNEL.registerMessage(id++, TargetSelectConfirmMessage.class,
                TargetSelectConfirmMessage::encode, TargetSelectConfirmMessage::decode, TargetSelectConfirmMessage::handle);
        CHANNEL.registerMessage(id++, TargetSelectCancelMessage.class,
                TargetSelectCancelMessage::encode, TargetSelectCancelMessage::decode, TargetSelectCancelMessage::handle);
        CHANNEL.registerMessage(id++, EnderDieTotemMessage.class,
                EnderDieTotemMessage::encode, EnderDieTotemMessage::decode, EnderDieTotemMessage::handle);
        CHANNEL.registerMessage(id++, StarCoinWalletMessage.class,
                StarCoinWalletMessage::encode, StarCoinWalletMessage::decode, StarCoinWalletMessage::handle);
        CHANNEL.registerMessage(id++, StarCoinBalanceMessage.class,
                StarCoinBalanceMessage::encode, StarCoinBalanceMessage::decode, StarCoinBalanceMessage::handle);
        CHANNEL.registerMessage(id++, RenShieldStateMessage.class,
                RenShieldStateMessage::encode, RenShieldStateMessage::decode, RenShieldStateMessage::handle);
        // 卡牌商店(1.20.1 移植):id 12 = S→C 候选名单、id 13 = C→S 确认转账。
        // 两条一律**追加在末尾**,不得插进既有 payload 的顺序里(顺序即协议,改序会让旧客户端错包)。
        CHANNEL.registerMessage(id++, CardShopTransferListMessage.class,
                CardShopTransferListMessage::encode, CardShopTransferListMessage::decode, CardShopTransferListMessage::handle);
        CHANNEL.registerMessage(id++, CardShopTransferMessage.class,
                CardShopTransferMessage::encode, CardShopTransferMessage::decode, CardShopTransferMessage::handle);
        // 拖拽购买(1.20.1 移植):id 14 = C→S「货架索引 + 目标物品格索引」。
        // 同样**只能追加在末尾**:顺序即协议,插队会让旧客户端错包。
        CHANNEL.registerMessage(id++, CardShopBuyMessage.class,
                CardShopBuyMessage::encode, CardShopBuyMessage::decode, CardShopBuyMessage::handle);
        // 拒绝信号(1.20.1 移植):id 15 = S→C「本次请求被拒 + 原因」。
        // **只能追加在末尾**:顺序即协议,插队会让旧客户端错包。
        CHANNEL.registerMessage(id++, CardShopDenyMessage.class,
                CardShopDenyMessage::encode, CardShopDenyMessage::decode, CardShopDenyMessage::handle);
        // 事件效果卡（S2C，2026-10-10）：与 1.21.1 的 EventCardPayload 同语义；**追加在末尾**（顺序即协议）。
        CHANNEL.registerMessage(id++, EventCardMessage.class,
                EventCardMessage::encode, EventCardMessage::decode, EventCardMessage::handle);
        // 大侦探立牌主动技能「事件选择界面」(2026-10-11 移植):id 17 = S→C 打开界面(含 2 选项)、
        // id 18 = C→S 确认选项、id 19 = S→C 关闭界面、id 20 = S→C 倒计时同步。
        // 四条一律**追加在末尾**,不得插进既有 payload 的顺序里(顺序即协议,改序会让旧客户端错包)。
        CHANNEL.registerMessage(id++, EventChoiceStartMessage.class,
                EventChoiceStartMessage::encode, EventChoiceStartMessage::decode, EventChoiceStartMessage::handle);
        CHANNEL.registerMessage(id++, EventChoiceConfirmMessage.class,
                EventChoiceConfirmMessage::encode, EventChoiceConfirmMessage::decode, EventChoiceConfirmMessage::handle);
        CHANNEL.registerMessage(id++, EventChoiceCloseMessage.class,
                EventChoiceCloseMessage::encode, EventChoiceCloseMessage::decode, EventChoiceCloseMessage::handle);
        CHANNEL.registerMessage(id++, EventChoiceTickMessage.class,
                EventChoiceTickMessage::encode, EventChoiceTickMessage::decode, EventChoiceTickMessage::handle);
        // 筹码商店(1.20.1 移植):id 21 = C→S 购买第 N 个候选、id 22 = C→S 刷新候选、id 23 = S→C 拒绝信号。
        // 三条一律**追加在末尾**,不得插进既有 payload 的顺序里(顺序即协议,改序会让旧客户端错包)。
        CHANNEL.registerMessage(id++, ChipShopBuyPayload.class,
                ChipShopBuyPayload::encode, ChipShopBuyPayload::decode, ChipShopBuyPayload::handle);
        CHANNEL.registerMessage(id++, ChipShopRefreshPayload.class,
                ChipShopRefreshPayload::encode, ChipShopRefreshPayload::decode, ChipShopRefreshPayload::handle);
        CHANNEL.registerMessage(id++, ChipShopDenyPayload.class,
                ChipShopDenyPayload::encode, ChipShopDenyPayload::decode, ChipShopDenyPayload::handle);
        // 通用选卡界面:id 24 = C→S 确认(只带会话 token)、id 25 = S→C token 作用域关闭。
        // 同样**只能追加在末尾**:顺序即协议,插队会让旧客户端错包。
        CHANNEL.registerMessage(id++, CardChoiceConfirmMessage.class,
                CardChoiceConfirmMessage::encode, CardChoiceConfirmMessage::decode, CardChoiceConfirmMessage::handle);
        CHANNEL.registerMessage(id++, CardChoiceCloseMessage.class,
                CardChoiceCloseMessage::encode, CardChoiceCloseMessage::decode, CardChoiceCloseMessage::handle);
        // **只能追加在末尾**：顺序即协议，插队会让旧客户端错包。
        CHANNEL.registerMessage(id++, AttackFxPayload.class,
                AttackFxPayload::encode, AttackFxPayload::decode, AttackFxPayload::handle);
        // 事件选择界面取消（2026-10-29 用户裁决 D2）：id 27 = C→S 只带会话 token（ESC 关闭即取消）。
        // **只能追加在末尾**：顺序即协议，插队会让旧客户端错包。
        CHANNEL.registerMessage(id++, EventChoiceCancelMessage.class,
                EventChoiceCancelMessage::encode, EventChoiceCancelMessage::decode, EventChoiceCancelMessage::handle);
        // 选择器会话服务端强拆（2026-10-29 用户裁决 D5 复核补，P3-1）：id 28 = S→C 只带会话 token，
        // 客户端 token 匹配才退出选择模式。**只能追加在末尾**：顺序即协议，插队会让旧客户端错包。
        CHANNEL.registerMessage(id++, TargetSelectCloseMessage.class,
                TargetSelectCloseMessage::encode, TargetSelectCloseMessage::decode, TargetSelectCloseMessage::handle);
        // id 29 仍接收旧服务端在主通道发送的目标资格名单；新服务端只在协商成功的可选通道发送。
        CHANNEL.registerMessage(id++, TargetSelectEligibilityMessage.class,
                TargetSelectEligibilityMessage::encode, TargetSelectEligibilityMessage::decode,
                TargetSelectEligibilityMessage::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        SELECTOR_ELIGIBILITY.registerMessage(0, TargetSelectEligibilityMessage.class,
                TargetSelectEligibilityMessage::encode, TargetSelectEligibilityMessage::decode,
                TargetSelectEligibilityMessage::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, TargetSelectGroundConfirmMessage.class,
                TargetSelectGroundConfirmMessage::encode, TargetSelectGroundConfirmMessage::decode,
                TargetSelectGroundConfirmMessage::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
        // 列表目标选择器（严格追加在末尾，保持既有消息 id 顺序）
        CHANNEL.registerMessage(id++, ListTargetOpenMessage.class,
                ListTargetOpenMessage::encode, ListTargetOpenMessage::decode,
                ListTargetOpenMessage::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ListTargetCloseMessage.class,
                ListTargetCloseMessage::encode, ListTargetCloseMessage::decode,
                ListTargetCloseMessage::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, ListTargetConfirmMessage.class,
                ListTargetConfirmMessage::encode, ListTargetConfirmMessage::decode,
                ListTargetConfirmMessage::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
        CHANNEL.registerMessage(id++, ListTargetActionMessage.class,
                ListTargetActionMessage::encode, ListTargetActionMessage::decode,
                ListTargetActionMessage::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
        // 卡牌商店随从星光兑换（严格追加在末尾，保持既有消息 id 顺序）
        CHANNEL.registerMessage(id++, CardShopCompanionQuoteMessage.class,
                CardShopCompanionQuoteMessage::encode, CardShopCompanionQuoteMessage::decode,
                CardShopCompanionQuoteMessage::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_CLIENT));
        CHANNEL.registerMessage(id++, CardShopCompanionConfirmMessage.class,
                CardShopCompanionConfirmMessage::encode, CardShopCompanionConfirmMessage::decode,
                CardShopCompanionConfirmMessage::handle,
                java.util.Optional.of(net.minecraftforge.network.NetworkDirection.PLAY_TO_SERVER));
    }

    // === 发送助手(对应 1.21 PacketDistributor 静态方法) ===

    public static void sendToPlayer(ServerPlayer player, Object message) {
        CHANNEL.send(PacketDistributor.PLAYER.with(() -> player), message);
    }

    public static void sendToPlayersTrackingEntity(Entity entity, Object message) {
        CHANNEL.send(PacketDistributor.TRACKING_ENTITY.with(() -> entity), message);
    }

    /**
     * 全服广播(含所有维度)。
     *
     * <p>鼠鼠护盾可见性用它而不是追踪范围:entityId 在**全服**唯一,列表落在别的维度不会命中
     * 任何已加载玩家 ⇒ 无需按维度/追踪范围裁剪;而按追踪范围裁剪反而会在「登录时目标在视野外」
     * 漏发。详见 {@code combat.RenShieldVisibility} 类头。
     */
    public static void sendToAllPlayers(Object message) {
        CHANNEL.send(PacketDistributor.ALL.noArg(), message);
    }

    public static void sendToServer(Object message) {
        CHANNEL.sendToServer(message);
    }

    // === 附件同步 ===

    /** 单键同步(AttachedDataKey.set 服务端写入后调用)。 */
    public static <T> void syncAttachment(ServerPlayer player, AttachedDataKey<T> key, net.minecraft.nbt.Tag tag) {
        CompoundTag payload = new CompoundTag();
        if (tag == null) {
            // 服务端已移除该键(set 中编码失败走 store.remove):必须下发**显式默认值**,
            // 否则客户端缓存里仍是旧值(与全量快照 syncSnapshot 同一口径)。
            tag = key.defaultRawTag();
        }
        if (tag != null) {
            payload.put(key.name(), tag);
        }
        sendToPlayer(player, new AttachmentSyncMessage(payload));
    }

    /**
     * synced 键全量快照(登录/重生/切维度)。
     *
     * <p>服务端缺失的键**必须下发显式默认值**:客户端缓存是静态字段(不随客户端玩家实体重建),
     * 只发"存在的键"会让上一会话/上一个世界的残留值继续生效(tooltip 显示上一局计数,而服务端已归零)。
     */
    public static void syncSnapshot(ServerPlayer player, List<AttachedDataKey<?>> keys) {
        CompoundTag payload = new CompoundTag();
        for (AttachedDataKey<?> key : keys) {
            net.minecraft.nbt.Tag tag = key.readRawTag(player);
            if (tag == null) {
                tag = key.defaultRawTag();
            }
            if (tag != null) {
                payload.put(key.name(), tag);
            }
        }
        sendToPlayer(player, new AttachmentSyncMessage(payload));
    }

    /** 客户端收到同步包:合并进本地缓存。 */
    public static class AttachmentSyncMessage {
        private final CompoundTag payload;

        public AttachmentSyncMessage(CompoundTag payload) {
            this.payload = payload;
        }

        public static void encode(AttachmentSyncMessage msg, FriendlyByteBuf buf) {
            buf.writeNbt(msg.payload);
        }

        public static AttachmentSyncMessage decode(FriendlyByteBuf buf) {
            CompoundTag tag = buf.readNbt();
            return new AttachmentSyncMessage(tag != null ? tag : new CompoundTag());
        }

        public static void handle(AttachmentSyncMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                for (String key : msg.payload.getAllKeys()) {
                    ClientAstralData.put(key, msg.payload.get(key));
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // === 伤害数字(S→C) ===

    /**
     * 跳数字(S→C)。
     *
     * <p>2026-09-26 起新增 <b>冻结坐标</b>({@code x/y/z}):由服务端
     * {@code combat/DamageNumberAggregator} 在命中那一刻取好,客户端不再自行读实体坐标 ——
     * ① 满足「数字不跟随目标跳动」;② 聚合包在 tick 末尾才发,击杀那一下目标可能已被客户端移除,
     * 若靠客户端取实体就会整条丢数字。
     *
     * <p>⚠️ 与 neo 两线的 {@code network/DamageNumberPayload}(record + StreamCodec)**不可互抄**,
     * 本线走 SimpleChannel 的 encode/decode。color 低 24 位为 RGB，第 24 位标识单组。
     */
    public static class DamageNumberMessage {
        private final int entityId;
        private final int bonusDamage;
        private final int color;
        private final float x;
        private final float y;
        private final float z;

        public DamageNumberMessage(int entityId, int bonusDamage, int color, float x, float y, float z) {
            this.entityId = entityId;
            this.bonusDamage = bonusDamage;
            this.color = color;
            this.x = x;
            this.y = y;
            this.z = z;
        }

        public static void encode(DamageNumberMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.entityId);
            buf.writeVarInt(msg.bonusDamage);
            buf.writeInt(msg.color);
            buf.writeFloat(msg.x);
            buf.writeFloat(msg.y);
            buf.writeFloat(msg.z);
        }

        public static DamageNumberMessage decode(FriendlyByteBuf buf) {
            return new DamageNumberMessage(buf.readVarInt(), buf.readVarInt(), buf.readInt(),
                    buf.readFloat(), buf.readFloat(), buf.readFloat());
        }

        public static void handle(DamageNumberMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    com.merlinkitsune.astral_dice.client.DamageNumberStore.add(
                            msg.entityId, msg.bonusDamage, msg.color, msg.x, msg.y, msg.z));
            ctx.get().setPacketHandled(true);
        }

        /**
         * 向攻击玩家或登记随从的同维度在线主人发送跳数字。全部跳数字发送统一走本方法。
         *
         * <p>⚠️ 唯一调用方是 {@code combat/DamageNumberAggregator} —— 各伤害点不再各自发包,
         * 否则仍会在客户端互相覆盖(见该类的类头)。
         */
        public static void send(ServerPlayer recipient, LivingEntity target, int damage, int color, double x, double y, double z) {
            if (recipient == null || target == null) return;
            if (target.level().isClientSide()) return;
            var packet = new DamageNumberMessage(target.getId(), damage, color, (float) x, (float) y, (float) z);
            sendToPlayer(recipient, packet);
        }
    }


    // === 动作栏消息(S→C) ===

    public static class ActionBarMessage {
        private final Component message;
        private final int durationTicks;

        public ActionBarMessage(Component message, int durationTicks) {
            this.message = message;
            this.durationTicks = durationTicks;
        }

        public static void encode(ActionBarMessage msg, FriendlyByteBuf buf) {
            buf.writeComponent(msg.message);
            buf.writeVarInt(msg.durationTicks);
        }

        public static ActionBarMessage decode(FriendlyByteBuf buf) {
            return new ActionBarMessage(buf.readComponent(), buf.readVarInt());
        }

        public static void handle(ActionBarMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    com.merlinkitsune.astral_dice.client.ModClientEvents.showActionBar(msg.message, msg.durationTicks));
            ctx.get().setPacketHandled(true);
        }
    }

    // === 立牌主动技能(C→S) ===

    public static class SignActivateMessage {
        public static void encode(SignActivateMessage msg, FriendlyByteBuf buf) {
        }

        public static SignActivateMessage decode(FriendlyByteBuf buf) {
            return new SignActivateMessage();
        }

        public static void handle(SignActivateMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                var player = ctx.get().getSender();
                if (player != null) {
                    // 小猎手立牌(inkshadow):第二次按键是「放终点门」而不是再次发动主动技能。
                    // 起始门放下后 pending 非空 ⇒ isGateEffectActive=true ⇒ 既有锁定机
                    // (SignActiveLockMachine.isSignActiveLocked) 会让 performSkillForCurio 提前返回,
                    // 因此这里先走专用钩子;它只在「已装备 inkshadow 且放置窗口未消费」时返回 true。
                    if (com.merlinkitsune.astral_dice.item.sign.InkShadowSignManager.tryPlaceEndFromKey(player)) {
                        return;
                    }
                    com.merlinkitsune.astral_dice.item.sign.BaseSignItem.performSkillForCurio(player);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // === 打开卡牌栏(C→S) ===

    public static class OpenCardInventoryMessage {
        public static void encode(OpenCardInventoryMessage msg, FriendlyByteBuf buf) {
        }

        public static OpenCardInventoryMessage decode(FriendlyByteBuf buf) {
            return new OpenCardInventoryMessage();
        }

        public static void handle(OpenCardInventoryMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer serverPlayer = ctx.get().getSender();
                if (serverPlayer != null) {
                    com.merlinkitsune.astral_dice.screen.ModMenuTypes.openCardInventory(serverPlayer);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // === 目标选择器(S→C 会话开始 / C→S 确认 / C→S 取消) ===

    /** 服务端下发目标选择会话开始(S→C):由 TargetSelectionManager.start 调用,客户端进入选择模式。 */
    /** Server-authoritative non-player candidates for an active selector. */
    public record TargetSelectEligibilityMessage(int token, int[] entityIds) {
        private static void encode(TargetSelectEligibilityMessage message, FriendlyByteBuf buffer) {
            buffer.writeVarInt(message.token());
            buffer.writeVarIntArray(message.entityIds());
        }

        private static TargetSelectEligibilityMessage decode(FriendlyByteBuf buffer) {
            return new TargetSelectEligibilityMessage(buffer.readVarInt(), buffer.readVarIntArray());
        }

        private static void handle(TargetSelectEligibilityMessage message, Supplier<NetworkEvent.Context> supplier) {
            NetworkEvent.Context context = supplier.get();
            context.enqueueWork(() -> com.merlinkitsune.astral_dice.client.TargetSelectionClient
                    .updateEligibleTargets(message.token(), message.entityIds()));
            context.setPacketHandled(true);
        }
    }

    public static class TargetSelectStartMessage {
        private final int token;
        private final int targetType;
        private final double radius;
        private final int durationTicks;
        private final String actionId;
        /**
         * 本次会话是否允许对自身使用(消费方接口
         * com.merlinkitsune.starengine.target.SelfTargetable#allowSelf() 的取值;
         * 当前 {@code ren_privilege} 与三张可自用效果牌动作（express_delivery / luxury_feast / berserk）为 true，其余动作 false)。
         */
        private final boolean allowSelf;
        /**
         * 本会话是否由「主手手持物品」驱动且**没有倒计时**（消费方接口
         * com.merlinkitsune.starengine.target.HoldToSelect 的取值，当前 = 四张效果牌动作
         * express_delivery / luxury_feast / you_have_i_have / berserk）。
         *
         * <p>为真时 {@code durationTicks} 恒为 0：客户端不显示「（剩余 N 秒）」、提示口径改为
         * 「移出手持退出选择」，并在物品离开主手时自行退出选择模式。
         */
        private final boolean holdToSelect;

        public TargetSelectStartMessage(int token, int targetType, double radius, int durationTicks, String actionId,
                                        boolean allowSelf, boolean holdToSelect) {
            this.token = token;
            this.targetType = targetType;
            this.radius = radius;
            this.durationTicks = durationTicks;
            this.actionId = actionId;
            this.allowSelf = allowSelf;
            this.holdToSelect = holdToSelect;
        }

        public static void encode(TargetSelectStartMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.token);
            buf.writeVarInt(msg.targetType);
            buf.writeDouble(msg.radius);
            buf.writeVarInt(msg.durationTicks);
            buf.writeUtf(msg.actionId);
            buf.writeBoolean(msg.allowSelf);
            buf.writeBoolean(msg.holdToSelect);
        }

        public static TargetSelectStartMessage decode(FriendlyByteBuf buf) {
            return new TargetSelectStartMessage(buf.readVarInt(), buf.readVarInt(), buf.readDouble(),
                    buf.readVarInt(), buf.readUtf(), buf.readBoolean(), buf.readBoolean());
        }

        public static void handle(TargetSelectStartMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    com.merlinkitsune.astral_dice.client.TargetSelectionClient.start(
                            msg.token, msg.targetType, msg.radius, msg.durationTicks, msg.actionId, msg.allowSelf,
                            msg.holdToSelect));
            ctx.get().setPacketHandled(true);
        }
    }

    /** 客户端确认地面 3D 定位标选点（R2，C→S）。 */
    public static class TargetSelectGroundConfirmMessage {
        private final int token;
        private final double x, y, z;
        private final int blockX, blockY, blockZ, faceOrdinal;

        public TargetSelectGroundConfirmMessage(int token, double x, double y, double z,
                                                int blockX, int blockY, int blockZ, int faceOrdinal) {
            this.token = token;
            this.x = x;
            this.y = y;
            this.z = z;
            this.blockX = blockX;
            this.blockY = blockY;
            this.blockZ = blockZ;
            this.faceOrdinal = faceOrdinal;
        }

        public static void encode(TargetSelectGroundConfirmMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.token);
            buf.writeDouble(msg.x);
            buf.writeDouble(msg.y);
            buf.writeDouble(msg.z);
            buf.writeVarInt(msg.blockX);
            buf.writeVarInt(msg.blockY);
            buf.writeVarInt(msg.blockZ);
            buf.writeByte(msg.faceOrdinal);
        }

        public static TargetSelectGroundConfirmMessage decode(FriendlyByteBuf buf) {
            return new TargetSelectGroundConfirmMessage(
                    buf.readVarInt(),
                    buf.readDouble(), buf.readDouble(), buf.readDouble(),
                    buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                    buf.readByte());
        }

        public static void handle(TargetSelectGroundConfirmMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer serverPlayer = ctx.get().getSender();
                if (serverPlayer != null) {
                    com.merlinkitsune.astral_dice.target.TargetSelectionManager.confirmGround(
                            serverPlayer,
                            msg.token,
                            new net.minecraft.world.phys.Vec3(msg.x, msg.y, msg.z),
                            new net.minecraft.core.BlockPos(msg.blockX, msg.blockY, msg.blockZ),
                            net.minecraft.core.Direction.from3DDataValue(msg.faceOrdinal));
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** 客户端确认目标(C→S):由 TargetSelectionClient.confirm 发送,服务端 TargetSelectionManager.confirm 权威校验。 */
    public static class TargetSelectConfirmMessage {
        private final int token;
        private final int targetId;

        public TargetSelectConfirmMessage(int token, int targetId) {
            this.token = token;
            this.targetId = targetId;
        }

        public static void encode(TargetSelectConfirmMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.token);
            buf.writeVarInt(msg.targetId);
        }

        public static TargetSelectConfirmMessage decode(FriendlyByteBuf buf) {
            return new TargetSelectConfirmMessage(buf.readVarInt(), buf.readVarInt());
        }

        public static void handle(TargetSelectConfirmMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer serverPlayer = ctx.get().getSender();
                if (serverPlayer != null) {
                    com.merlinkitsune.astral_dice.target.TargetSelectionManager.confirm(
                            serverPlayer, msg.token, msg.targetId);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** 客户端取消选择(C→S):由 TargetSelectionClient.cancel 发送,服务端立即清除会话。 */
    public static class TargetSelectCancelMessage {
        private final int token;

        public TargetSelectCancelMessage(int token) {
            this.token = token;
        }

        public static void encode(TargetSelectCancelMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.token);
        }

        public static TargetSelectCancelMessage decode(FriendlyByteBuf buf) {
            return new TargetSelectCancelMessage(buf.readVarInt());
        }

        public static void handle(TargetSelectCancelMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer serverPlayer = ctx.get().getSender();
                if (serverPlayer != null) {
                    com.merlinkitsune.astral_dice.target.TargetSelectionManager.cancel(serverPlayer, msg.token);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * 服务端单方面关闭选择会话(S→C,2026-10-29 D5 复核补)。
     *
     * <p>用途：{@code TargetSelectionManager.cancel(ServerPlayer, String)} 强拆会话(事件动画起锁)时通知
     * 客户端立刻退出选择模式 —— 否则客户端仍处于选择态，继续吞鼠标/左键确认。客户端按 token 匹配才退出
     * (会话已被新一次 start 覆盖时，旧包不得误关新会话)。
     */
    public static class TargetSelectCloseMessage {
        private final int token;

        public TargetSelectCloseMessage(int token) {
            this.token = token;
        }

        public static void encode(TargetSelectCloseMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.token);
        }

        public static TargetSelectCloseMessage decode(FriendlyByteBuf buf) {
            return new TargetSelectCloseMessage(buf.readVarInt());
        }

        public static void handle(TargetSelectCloseMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    com.merlinkitsune.astral_dice.client.TargetSelectionClient.closeFromServer(msg.token));
            ctx.get().setPacketHandled(true);
        }
    }

    // === 末影骰子不死图腾动画(S→C) ===

    public static class EnderDieTotemMessage {
        private final int entityId;

        public EnderDieTotemMessage(int entityId) {
            this.entityId = entityId;
        }

        public static void encode(EnderDieTotemMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.entityId);
        }

        public static EnderDieTotemMessage decode(FriendlyByteBuf buf) {
            return new EnderDieTotemMessage(buf.readVarInt());
        }

        public static void handle(EnderDieTotemMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    com.merlinkitsune.astral_dice.client.EnderDieTotemAnimator.play(msg.entityId));
            ctx.get().setPacketHandled(true);
        }

        /** 向目标及所有追踪客户端广播图腾动画(含目标本人) */
        public static void send(LivingEntity target) {
            if (target.level().isClientSide()) return;
            var packet = new EnderDieTotemMessage(target.getId());
            sendToPlayersTrackingEntity(target, packet);
            if (target instanceof ServerPlayer serverTarget) {
                sendToPlayer(serverTarget, packet);
            }
        }
    }

    // === 星币钱包按钮点击(C→S) ===

    /**
     * 客户端只表达「点了哪个按钮」,不带任何数量/金额 —— 存多少、能取多少由服务端按真实
     * 物品栏与账本决定(见 economy/StarCoinWalletActions)。序数越界时服务端静默丢弃。
     */
    public static class StarCoinWalletMessage {
        private final int action;

        public StarCoinWalletMessage(int action) {
            this.action = action;
        }

        public static void encode(StarCoinWalletMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.action);
        }

        public static StarCoinWalletMessage decode(FriendlyByteBuf buf) {
            return new StarCoinWalletMessage(buf.readVarInt());
        }

        public static void handle(StarCoinWalletMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer player = ctx.get().getSender();
                if (player != null) {
                    com.merlinkitsune.astral_dice.economy.StarCoinWalletActions.execute(
                            player,
                            com.merlinkitsune.astral_dice.economy.StarCoinWalletActions.Action.byOrdinal(msg.action));
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // === 钱包余额(S→C) ===

    /**
     * 只承载**一个显示用数字**(余额条):客户端拿它渲染,不参与任何判定。
     * 每玩家最多每秒一次、且只在值变化时发送(见 economy/StarCoinBalanceSync)。
     */
    public static class StarCoinBalanceMessage {
        private final long balance;

        public StarCoinBalanceMessage(long balance) {
            this.balance = balance;
        }

        public static void encode(StarCoinBalanceMessage msg, FriendlyByteBuf buf) {
            buf.writeVarLong(msg.balance);
        }

        public static StarCoinBalanceMessage decode(FriendlyByteBuf buf) {
            return new StarCoinBalanceMessage(buf.readVarLong());
        }

        public static void handle(StarCoinBalanceMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    com.merlinkitsune.starengine.economy.StarCoinWalletState.setBalance(msg.balance));
            ctx.get().setPacketHandled(true);
        }
    }

    // === 鼠鼠护盾可见性(S→C) ===

    /**
     * 鼠鼠护盾「他人可见」状态的**全量**列表(entityId)。
     *
     * <p>⚠️ 原版**不同步** mob effect 给「本人 + 自己乘客」以外的玩家 —— 全 jar 构造
     * {@code ClientboundUpdateMobEffectPacket} 只有 4 处,全部只发本人或乘客;
     * {@code ServerEntity} 内不含效果同步代码;原版为「他人可见」单开的发光轮廓与效果粒子
     * 两条通道都走 {@code SynchedEntityData}。⇒ 他人客户端 {@code entity.hasEffect(REN_SHIELD)}
     * **恒为 false**,护盾球曾只在持有者自己(第三人称)可见(2026-09-23 用户实测)。
     * 本消息是该状态的唯一跨客户端来源。
     *
     * <p>全量语义(而非增量):天然幂等、天然覆盖「清除」(不在列表即失效)、且登录时整体刷新
     * 掉跨服务器 entityId 撞号的残留。
     */
    public static class RenShieldStateMessage {
        private final int[] shieldedEntityIds;

        public RenShieldStateMessage(int[] shieldedEntityIds) {
            this.shieldedEntityIds = shieldedEntityIds;
        }

        public static void encode(RenShieldStateMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.shieldedEntityIds.length);
            for (int id : msg.shieldedEntityIds) {
                buf.writeVarInt(id);
            }
        }

        public static RenShieldStateMessage decode(FriendlyByteBuf buf) {
            int count = buf.readVarInt();
            if (count < 0 || count > com.merlinkitsune.astral_dice.combat.RenShieldVisibility.MAX_ENTRIES) {
                throw new io.netty.handler.codec.DecoderException(
                        "ren_shield_state: 非法的实体数量 " + count);
            }
            int[] ids = new int[count];
            for (int i = 0; i < count; i++) {
                ids[i] = buf.readVarInt();
            }
            return new RenShieldStateMessage(ids);
        }

        public static void handle(RenShieldStateMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                java.util.List<Integer> ids = new java.util.ArrayList<>(msg.shieldedEntityIds.length);
                for (int id : msg.shieldedEntityIds) {
                    ids.add(id);
                }
                com.merlinkitsune.astral_dice.combat.RenShieldVisibility.replaceAll(ids);
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // === 卡牌商店(S→C 候选名单 / C→S 确认转账) ===

    /** 发送除本人之外的在线玩家名单，队友排在前面。 */
    public static class CardShopTransferListMessage {
        public record Entry(UUID id, String name, long balance, boolean teammate) {
        }

        private final List<Entry> entries;

        public CardShopTransferListMessage(List<Entry> entries) {
            this.entries = List.copyOf(entries);
        }

        public static void encode(CardShopTransferListMessage msg, FriendlyByteBuf buf) {
            buf.writeCollection(msg.entries, (buf1, entry) -> {
                buf1.writeUUID(entry.id());
                buf1.writeUtf(entry.name());
                buf1.writeVarLong(entry.balance());
                buf1.writeBoolean(entry.teammate());
            });
        }

        public static CardShopTransferListMessage decode(FriendlyByteBuf buf) {
            return new CardShopTransferListMessage(buf.readList(
                    buf1 -> new Entry(buf1.readUUID(), buf1.readUtf(), buf1.readVarLong(), buf1.readBoolean())));
        }

        public static void handle(CardShopTransferListMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                // 只在接收侧为客户端时落静态态(本包只会由服务端发给单个玩家)
                if (ctx.get().getDirection().getReceptionSide().isClient()) {
                    com.merlinkitsune.astral_dice.client.CardShopClientState.setTransferCandidates(msg.entries);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /** 将指定在线玩家的 UUID 和金额提交给当前卡牌商店菜单。 */
    public static class CardShopTransferMessage {
        private final int containerId;
        private final UUID targetId;
        private final int amount;

        public CardShopTransferMessage(int containerId, UUID targetId, int amount) {
            this.containerId = containerId;
            this.targetId = targetId;
            this.amount = amount;
        }

        public static void encode(CardShopTransferMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.containerId);
            buf.writeUUID(msg.targetId);
            buf.writeVarInt(msg.amount);
        }

        public static CardShopTransferMessage decode(FriendlyByteBuf buf) {
            return new CardShopTransferMessage(buf.readVarInt(), buf.readUUID(), buf.readVarInt());
        }

        public static void handle(CardShopTransferMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer serverPlayer = ctx.get().getSender();
                if (serverPlayer != null
                        && serverPlayer.containerMenu instanceof com.merlinkitsune.astral_dice.shop.CardShopMenu menu
                        && menu.containerId == msg.containerId) {
                    menu.handleTransfer(serverPlayer, msg.targetId, msg.amount);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    /**
     * C→S:「拖拽购买」(2026-10-08 v4;对应 1.21.1 的独立载荷 {@code network/CardShopBuyPayload})。
     *
     * <p>玩家把货架第 {@code shelfIndex} 格的卡面拖到**玩家物品栏第 {@code targetSlot} 格**并松手时发送。
     * {@code targetSlot} 用**物品栏索引**口径(0..8 = 快捷栏、9..35 = 主物品栏),服务端经
     * {@code shop/CardShopMenu#playerSlotOffset(int)} 换算成菜单槽序号。
     *
     * <p>{@code targetSlot == -1}(双击快速移入):由服务端**先并入同类未满栈、再**挑第一个空格。
     *
     * <p>本包只承载「哪一格拖到哪一格」;价格、限购、目标格占用、余额与扣款一律由服务端
     * {@code shop/CardShopMenu#handleBuy} 现算并二次校验(**忽略客户端任何数值**)。
     */
    public static class CardShopBuyMessage {
        private final int shelfIndex;
        private final int targetSlot;

        public CardShopBuyMessage(int shelfIndex, int targetSlot) {
            this.shelfIndex = shelfIndex;
            this.targetSlot = targetSlot;
        }

        public static void encode(CardShopBuyMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.shelfIndex);
            buf.writeVarInt(msg.targetSlot);
        }

        public static CardShopBuyMessage decode(FriendlyByteBuf buf) {
            return new CardShopBuyMessage(buf.readVarInt(), buf.readVarInt());
        }

        public static void handle(CardShopBuyMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer serverPlayer = ctx.get().getSender();
                if (serverPlayer != null
                        && serverPlayer.containerMenu instanceof com.merlinkitsune.astral_dice.shop.CardShopMenu menu) {
                    menu.handleBuy(serverPlayer, msg.shelfIndex, msg.targetSlot);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
    /**
     * S→C:「请求被拒」信号(对应 1.21.1 的 {@code network/CardShopDenyPayload})。
     *
     * <p>只承载一个原因码({@code CardShopMenu.DENY_NO_COIN} / {@code DENY_INVENTORY_FULL}),
     * 客户端收到后起 30t 倒计时,把钱包数字红白闪 3 次(服务端权威触发)。
     */
    public static class CardShopDenyMessage {
        private final int reason;

        public CardShopDenyMessage(int reason) {
            this.reason = reason;
        }

        public static void encode(CardShopDenyMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.reason);
        }

        public static CardShopDenyMessage decode(FriendlyByteBuf buf) {
            return new CardShopDenyMessage(buf.readVarInt());
        }

        public static void handle(CardShopDenyMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() ->
                    com.merlinkitsune.astral_dice.client.CardShopClientState.notifyDeny(msg.reason));
            ctx.get().setPacketHandled(true);
        }
    }

    // === 列表目标选择器（S→C 打开/刷新 / S→C 关闭 / C→S 确认 / C→S 刷新或取消） ===

    public static class ListTargetOpenMessage {
        private static final int MAX_ENTRIES = com.merlinkitsune.astral_dice.target.ListTargetEntry.LIMIT;
        private final int token;
        private final String actionId;
        private final boolean teammatesOnly;
        private final boolean refresh;
        private final List<com.merlinkitsune.astral_dice.target.ListTargetEntry> entries;

        public ListTargetOpenMessage(int token, String actionId, boolean teammatesOnly, boolean refresh,
                                     List<com.merlinkitsune.astral_dice.target.ListTargetEntry> entries) {
            this.token = token;
            this.actionId = actionId;
            this.teammatesOnly = teammatesOnly;
            this.refresh = refresh;
            this.entries = List.copyOf(entries);
        }

        public static void encode(ListTargetOpenMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.token);
            buf.writeUtf(msg.actionId);
            buf.writeBoolean(msg.teammatesOnly);
            buf.writeBoolean(msg.refresh);
            buf.writeVarInt(msg.entries.size());
            for (var entry : msg.entries) {
                buf.writeUUID(entry.id());
                buf.writeUtf(entry.wireName());
                buf.writeVarInt(entry.health());
                buf.writeVarInt(entry.maxHealth());
                buf.writeBoolean(entry.teammate());
            }
        }

        public static ListTargetOpenMessage decode(FriendlyByteBuf buf) {
            int token = buf.readVarInt();
            String actionId = buf.readUtf();
            boolean teammatesOnly = buf.readBoolean();
            boolean refresh = buf.readBoolean();
            int count = buf.readVarInt();
            if (count < 0 || count > MAX_ENTRIES) {
                throw new io.netty.handler.codec.DecoderException("list_target_open: invalid entry count " + count);
            }
            List<com.merlinkitsune.astral_dice.target.ListTargetEntry> entries = new java.util.ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                entries.add(com.merlinkitsune.astral_dice.target.ListTargetEntry.decode(
                        buf.readUUID(), buf.readUtf(), buf.readVarInt(), buf.readVarInt(), buf.readBoolean()));
            }
            return new ListTargetOpenMessage(token, actionId, teammatesOnly, refresh, entries);
        }

        public static void handle(ListTargetOpenMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
                    com.merlinkitsune.astral_dice.client.ListTargetClientHandler.openOrUpdate(
                            msg.token, msg.actionId, msg.teammatesOnly, msg.refresh, msg.entries);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static class ListTargetCloseMessage {
        private final int token;

        public ListTargetCloseMessage(int token) {
            this.token = token;
        }

        public static void encode(ListTargetCloseMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.token);
        }

        public static ListTargetCloseMessage decode(FriendlyByteBuf buf) {
            return new ListTargetCloseMessage(buf.readVarInt());
        }

        public static void handle(ListTargetCloseMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                if (net.minecraftforge.fml.loading.FMLEnvironment.dist == net.minecraftforge.api.distmarker.Dist.CLIENT) {
                    com.merlinkitsune.astral_dice.client.ListTargetClientHandler.closeIfToken(msg.token);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static class ListTargetConfirmMessage {
        private final int token;
        private final UUID targetId;

        public ListTargetConfirmMessage(int token, UUID targetId) {
            this.token = token;
            this.targetId = targetId;
        }

        public static void encode(ListTargetConfirmMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.token);
            buf.writeUUID(msg.targetId);
        }

        public static ListTargetConfirmMessage decode(FriendlyByteBuf buf) {
            return new ListTargetConfirmMessage(buf.readVarInt(), buf.readUUID());
        }

        public static void handle(ListTargetConfirmMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer serverPlayer = ctx.get().getSender();
                if (serverPlayer != null) {
                    com.merlinkitsune.astral_dice.target.ListTargetSelectionManager.confirm(
                            serverPlayer, msg.token, msg.targetId);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static class ListTargetActionMessage {
        public static final int ACTION_REFRESH = 0;
        public static final int ACTION_CANCEL = 1;
        private final int token;
        private final int action;

        public ListTargetActionMessage(int token, int action) {
            this.token = token;
            this.action = action;
        }

        public static void encode(ListTargetActionMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.token);
            buf.writeVarInt(msg.action);
        }

        public static ListTargetActionMessage decode(FriendlyByteBuf buf) {
            return new ListTargetActionMessage(buf.readVarInt(), buf.readVarInt());
        }

        public static void handle(ListTargetActionMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer serverPlayer = ctx.get().getSender();
                if (serverPlayer == null) {
                    return;
                }
                if (msg.action == ACTION_REFRESH) {
                    com.merlinkitsune.astral_dice.target.ListTargetSelectionManager.refresh(serverPlayer, msg.token);
                } else if (msg.action == ACTION_CANCEL) {
                    com.merlinkitsune.astral_dice.target.ListTargetSelectionManager.cancel(serverPlayer, msg.token);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    // === 卡牌商店随从星光兑换（S→C 预览报价 / C→S 确认） ===

    public static class CardShopCompanionQuoteMessage {
        public record Entry(UUID id, String name, boolean owner, int balance, int debit, int remaining) {
        }

        private final int containerId;
        private final long quoteId;
        private final int baseCoins;
        private final int bonusCoins;
        private final List<Entry> entries;

        public CardShopCompanionQuoteMessage(int containerId, long quoteId, int baseCoins, int bonusCoins,
                                             List<Entry> entries) {
            this.containerId = containerId;
            this.quoteId = quoteId;
            this.baseCoins = baseCoins;
            this.bonusCoins = bonusCoins;
            this.entries = List.copyOf(entries);
        }

        public int containerId() { return containerId; }
        public long quoteId() { return quoteId; }
        public int baseCoins() { return baseCoins; }
        public int bonusCoins() { return bonusCoins; }
        public List<Entry> entries() { return entries; }

        public static void encode(CardShopCompanionQuoteMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.containerId);
            buf.writeVarLong(msg.quoteId);
            buf.writeVarInt(msg.baseCoins);
            buf.writeVarInt(msg.bonusCoins);
            buf.writeCollection(msg.entries, (b, entry) -> {
                b.writeUUID(entry.id());
                b.writeUtf(entry.name());
                b.writeBoolean(entry.owner());
                b.writeVarInt(entry.balance());
                b.writeVarInt(entry.debit());
                b.writeVarInt(entry.remaining());
            });
        }

        public static CardShopCompanionQuoteMessage decode(FriendlyByteBuf buf) {
            int containerId = buf.readVarInt();
            long quoteId = buf.readVarLong();
            int baseCoins = buf.readVarInt();
            int bonusCoins = buf.readVarInt();
            List<Entry> entries = buf.readList(b -> new Entry(
                    b.readUUID(), b.readUtf(), b.readBoolean(), b.readVarInt(), b.readVarInt(), b.readVarInt()));
            return new CardShopCompanionQuoteMessage(containerId, quoteId, baseCoins, bonusCoins, entries);
        }

        public static void handle(CardShopCompanionQuoteMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                if (ctx.get().getDirection().getReceptionSide().isClient()) {
                    com.merlinkitsune.astral_dice.client.CardShopClientState.setCompanionQuote(msg);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }

    public static class CardShopCompanionConfirmMessage {
        public static final int MAX_SELECTED_COMPANIONS = 256;
        private final int containerId;
        private final long quoteId;
        private final List<UUID> selectedCompanionIds;

        public CardShopCompanionConfirmMessage(int containerId, long quoteId, List<UUID> selectedCompanionIds) {
            this.containerId = containerId;
            this.quoteId = quoteId;
            this.selectedCompanionIds = List.copyOf(selectedCompanionIds);
        }

        public static void encode(CardShopCompanionConfirmMessage msg, FriendlyByteBuf buf) {
            buf.writeVarInt(msg.containerId);
            buf.writeVarLong(msg.quoteId);
            buf.writeCollection(msg.selectedCompanionIds, FriendlyByteBuf::writeUUID);
        }

        public static CardShopCompanionConfirmMessage decode(FriendlyByteBuf buf) {
            int containerId = buf.readVarInt();
            long quoteId = buf.readVarLong();
            int count = buf.readVarInt();
            if (count < 0 || count > MAX_SELECTED_COMPANIONS) {
                throw new io.netty.handler.codec.DecoderException(
                        "card_shop_companion_confirm: invalid selection count " + count);
            }
            List<UUID> selectedIds = new java.util.ArrayList<>(count);
            for (int i = 0; i < count; i++) {
                selectedIds.add(buf.readUUID());
            }
            return new CardShopCompanionConfirmMessage(containerId, quoteId, selectedIds);
        }

        public static void handle(CardShopCompanionConfirmMessage msg, Supplier<NetworkEvent.Context> ctx) {
            ctx.get().enqueueWork(() -> {
                ServerPlayer serverPlayer = ctx.get().getSender();
                if (serverPlayer != null
                        && serverPlayer.containerMenu instanceof com.merlinkitsune.astral_dice.shop.CardShopMenu menu
                        && menu.containerId == msg.containerId) {
                    menu.handleConfirmCompanionExchange(serverPlayer, msg.quoteId, msg.selectedCompanionIds);
                }
            });
            ctx.get().setPacketHandled(true);
        }
    }
}
