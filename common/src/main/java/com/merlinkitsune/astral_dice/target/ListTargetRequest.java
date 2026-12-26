package com.merlinkitsune.astral_dice.target;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.function.BooleanSupplier;
import java.util.Objects;
import java.util.function.BiConsumer;
import java.util.function.BiPredicate;
import java.util.function.Consumer;

/**
 * 列表目标选择器的打开请求与回调契约。
 *
 * <p>各立牌 / 卡牌 / 技能只需构造本请求并交给 {@code ListTargetSelectionManager#open}，
 * 即可复用统一的列表选择 UI、搜索/排序/刷新流程与服务端二次校验。
 */
public final class ListTargetRequest {

    private final String actionId;
    private final ListTargetScope scope;
    private final boolean includeSelf;
    private final boolean requiresDice;
    private final boolean gateActiveSkill;
    private final BiPredicate<ServerPlayer, ServerPlayer> extraFilter;
    private final BiConsumer<ServerPlayer, ServerPlayer> onConfirm;
    private final Consumer<ServerPlayer> onCancel;
    private final BiConsumer<ServerPlayer, LivingEntity> maidConfirm;
    private final BiPredicate<ServerPlayer, LivingEntity> maidFilter;

    private ListTargetRequest(Builder builder) {
        this.actionId = Objects.requireNonNull(builder.actionId, "actionId");
        this.scope = Objects.requireNonNull(builder.scope, "scope");
        this.includeSelf = builder.includeSelf;
        this.requiresDice = builder.requiresDice;
        this.gateActiveSkill = builder.gateActiveSkill;
        this.extraFilter = builder.extraFilter;
        this.onConfirm = Objects.requireNonNull(builder.onConfirm, "onConfirm");
        this.onCancel = builder.onCancel;
        this.maidConfirm = builder.maidConfirm;
        this.maidFilter = builder.maidFilter;
    }

    public static ListTargetRequest of(String actionId, ListTargetScope scope,
                                       BiConsumer<ServerPlayer, ServerPlayer> onConfirm) {
        return builder(actionId, scope, onConfirm).build();
    }

    public static Builder builder(String actionId, ListTargetScope scope,
                                  BiConsumer<ServerPlayer, ServerPlayer> onConfirm) {
        return new Builder(actionId, scope, onConfirm);
    }

    /** Existing player-only requests never receive an entity of a different type. */
    public static Builder playersAndMaids(String actionId, ListTargetScope scope,
                                          BiConsumer<ServerPlayer, LivingEntity> confirm) {
        Builder builder = builder(actionId, scope, confirm::accept);
        builder.maidConfirm = confirm;
        return builder;
    }

    boolean includesMaids() {
        return maidConfirm != null;
    }

    boolean accepts(ServerPlayer selector, LivingEntity target) {
        if (target instanceof ServerPlayer player) return extraFilter == null || extraFilter.test(selector, player);
        return includesMaids() && (maidFilter == null || maidFilter.test(selector, target));
    }

    void confirm(ServerPlayer selector, LivingEntity target) {
        if (target instanceof ServerPlayer player) onConfirm.accept(selector, player);
        else maidConfirm.accept(selector, target);
    }

    /** Card choice is a second transaction. Recheck the original recipient before consuming cards. */
    public static BooleanSupplier retain(LivingEntity target) {
        var owner = PartyRelations.companionOwner(target);
        return () -> ActorAuthority.live(target) && PlayerLikeTargets.isPlayerLike(target)
                && (owner == null || (owner.equals(PartyRelations.companionOwner(target))
                && ActorAuthority.owner(target) != null));
    }

    public String actionId() {
        return actionId;
    }

    public ListTargetScope scope() {
        return scope;
    }

    public boolean includeSelf() {
        return includeSelf;
    }

    public boolean requiresDice() {
        return requiresDice;
    }

    public boolean gateActiveSkill() {
        return gateActiveSkill;
    }

    public BiPredicate<ServerPlayer, ServerPlayer> extraFilter() {
        return extraFilter;
    }

    public BiConsumer<ServerPlayer, ServerPlayer> onConfirm() {
        return onConfirm;
    }

    public Consumer<ServerPlayer> onCancel() {
        return onCancel;
    }

    public static final class Builder {
        private final String actionId;
        private final ListTargetScope scope;
        private final BiConsumer<ServerPlayer, ServerPlayer> onConfirm;
        private boolean includeSelf;
        private boolean requiresDice;
        private boolean gateActiveSkill;
        private BiPredicate<ServerPlayer, ServerPlayer> extraFilter;
        private Consumer<ServerPlayer> onCancel;
        private BiConsumer<ServerPlayer, LivingEntity> maidConfirm;
        private BiPredicate<ServerPlayer, LivingEntity> maidFilter;

        private Builder(String actionId, ListTargetScope scope,
                        BiConsumer<ServerPlayer, ServerPlayer> onConfirm) {
            this.actionId = actionId;
            this.scope = scope;
            this.onConfirm = onConfirm;
        }

        public Builder includeSelf(boolean includeSelf) {
            this.includeSelf = includeSelf;
            return this;
        }

        public Builder requiresDice(boolean requiresDice) {
            this.requiresDice = requiresDice;
            return this;
        }

        public Builder gateActiveSkill(boolean gateActiveSkill) {
            this.gateActiveSkill = gateActiveSkill;
            return this;
        }

        public Builder filter(BiPredicate<ServerPlayer, ServerPlayer> extraFilter) {
            if (maidConfirm != null) throw new IllegalStateException("Use filterEntities for maid requests");
            this.extraFilter = extraFilter;
            return this;
        }

        public Builder filterEntities(BiPredicate<ServerPlayer, LivingEntity> filter) {
            this.extraFilter = filter::test;
            this.maidFilter = filter;
            return this;
        }

        public Builder onCancel(Consumer<ServerPlayer> onCancel) {
            this.onCancel = onCancel;
            return this;
        }

        public ListTargetRequest build() {
            return new ListTargetRequest(this);
        }
    }
}
