package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.item.sign.EmaSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import com.merlinkitsune.astral_dice.combat.DiceCombatEvents;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import com.merlinkitsune.starengine.api.target.TargetType;
import com.merlinkitsune.starengine.combat.PartyRelations;
import com.merlinkitsune.astral_dice.network.ChatNotices;

/** 对主目标单独结算，再扩散至其附近的使用者和同队玩家。 */
public class LuxuryFeastCardItem extends BaseEffectCardItem {
    /** 恢复比例 */
    public static final float HEAL_RATIO = 0.3f;
    /** 治疗扩散半径(格) */
    public static final double RANGE = 6.0;
    /** 目标选择器动作 id(skill 名与动作注册键共用) */
    public static final String ACTION_ID = "luxury_feast";

    /**
     * 锁定范围（格）：「奢华大餐」的初始射程。
     *
     * <p>该值同时决定客户端准星的射线长度、半径高亮圆与服务端确认允许的最大距离（距离一律
     * 按三维计算，含垂直高度差）。声明值上限 32 格；玩家侧加成（探天卫星筹码 / 书页射程）经
     * {@code target/SelectorRangeModifiers} 统一生效。半径契约见 AGENTS.md 第 15 条。
     * <p>注意：与本类 {@code RANGE}（治疗效果扩散半径 6 格）不是同一个概念。
     */
    public static final double LOCK_RANGE = 16.0D;

    static {
        // 目标 = 非敌对生物(敌对生物不可选) ∪ 自身;允许对自身使用(旧方案的「右键-自身使用」)
        registerSelectorAction(ACTION_ID, TargetType.NON_HOSTILE, true, LOCK_RANGE);
    }

    public LuxuryFeastCardItem(Properties properties) {
        super(properties);
    }
    @Override
    protected String cardTypeId() {
        return "luxury_feast";
    }

    @Override
    public String selectorActionId() {
        return ACTION_ID;
    }

    @Override
    protected boolean isHealingCard() {
        return true;
    }

    @Override
    protected void applyEffect(Level level, Player user, LivingEntity applyTo, ItemStack stack) {
        int amount = Math.max(1, (int) (user.getMaxHealth() * HEAL_RATIO));
        // 主目标也可能是生物，须在玩家范围查询之前单独结算。
        if (applyFeast(user, applyTo, amount) && !isUndead(applyTo)) {
            ChatNotices.sendToOther(user, applyTo, "msg.astral_dice.effect_card_received", user.getDisplayName(), stack.getHoverName());
        }
        // 扩散:目标周围 RANGE 格内的友方玩家
        for (Player p : RadiusTargets.find(level, Player.class, applyTo.position(), RANGE, p -> p.isAlive())) {
            if (p == applyTo) continue;                 // 主目标已处理
            if (p.isSpectator() || !PartyRelations.isSameTeam(user, p)) continue;
            if (applyFeast(user, p, amount) && !isUndead(p)) {
                ChatNotices.sendToOther(user, p, "msg.astral_dice.effect_card_received", user.getDisplayName(), stack.getHoverName());
            }
        }
    }

    /**
     * 对单个目标施加「大餐」:常规生物**治疗** {@code amount} 点,**亡灵生物**改为承受等量**魔法伤害**。
     *
     * <p>亡灵受伤而非治疗 = **原版设定**(原版治疗药水对亡灵生效为伤害,见
     * {@code MobEffect.INSTANT_HEALTH} 的 {@code applyEffectTick}),且**与阵营无关** ——
     * 已驯服的亡灵宠物、队伍里的亡灵玩家同样受伤。
     */
    static boolean applyFeast(LivingEntity user, LivingEntity target, int amount) {
        if (target == null || !target.isAlive()) return false;
        if (isUndead(target)) {
            // The actor is credited as the source. Do not classify this spell as a second melee hit.
            DiceCombatEvents.beginAoe();
            try {
                return target.hurtServer((net.minecraft.server.level.ServerLevel) target.level(),
                        ModDamageTypes.cardSpell(target.level(), user instanceof Player ? null : user),
                        amount + SignLevelSixUpgrade.effectCardDamageBonus(user)
                                + com.merlinkitsune.astral_dice.item.sign.DragonSkill.shownBonus(user));
            } finally {
                DiceCombatEvents.endAoe();
            }
        }
        if (user instanceof Player player) {
            com.merlinkitsune.astral_dice.item.sign.Permissions.heal(player, target, amount + EmaSignItem.cardHealingBonus(player, target));
            return true;
        }
        return ActorCards.heal(user, target, amount);
    }

    /** 是否亡灵生物(口径 = 原版 {@code #minecraft:undead}:僵尸 / 骷髅 / 凋灵 / 幻翼 …)。 */
    static boolean isUndead(LivingEntity entity) {
        return entity.getType().builtInRegistryHolder().is(EntityTypeTags.UNDEAD);
    }
}
