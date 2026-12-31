package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.item.sign.SignLevelSixUpgrade;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.chip.ElectricGloveChipItem;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.starengine.event.AmethystDiceHandler;
import com.merlinkitsune.astral_dice.item.MarkManager;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.arrow.AbstractArrow;
import net.minecraft.world.entity.projectile.ThrowableProjectile;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import com.merlinkitsune.astral_dice.item.chip.MagicQuiverChipItem;
import com.merlinkitsune.astral_dice.item.chip.PiercingGunChipItem;

/** Applies spell-specific modifiers using the shared source category rules. */
public final class SpellDamageRegistry {

    // === 加成修饰器注册表 ===
    private static final List<SpellDamageModifier> MODIFIERS = new ArrayList<>();

    private SpellDamageRegistry() {
    }

    public static void registerModifier(SpellDamageModifier modifier) {
        MODIFIERS.add(modifier);
    }

    public static List<SpellDamageModifier> modifiers() {
        return List.copyOf(MODIFIERS);
    }

    public static boolean matchesProjectile(Entity direct) {
        return direct instanceof AbstractArrow || direct instanceof ThrowableProjectile;
    }

    /**
     * 立牌「效果牌伤害加成」的**静默安全上限**(2026-09-19 用户要求「增加忍者立牌和调查员立牌的
     * 效果牌伤害加成上限,设置为 120,**不说明不提示**」)。
     *
     * <p>只做**数值夹取**,不新增任何 UI 文案 / actionbar 提示 / tooltip 说明 / lang 键:超过该值后
     * 继续按 {@value #SIGN_DAMAGE_BONUS_CAP} 计入,玩家侧只看到数值不再增长。
     * 覆盖两个来源:忍者立牌 {@code komachi_damage_bonus}(见 {@link #effectCardDamageBonus})与
     * 调查员立牌累计页数 {@code rin_pages}(见 {@link #livingPageBonusPages});
     * 书签筹码的固定加成**不在**此列(用户只点名两个立牌)。
     * ⚠️ tooltip 显示与伤害结算同源(两处都走上面两个方法),故显示值同样是夹取后的值 —— 两处始终一致。
     */
    public static final int SIGN_DAMAGE_BONUS_CAP = 120;

    /** 把**立牌来源**的伤害加成夹到 {@link #SIGN_DAMAGE_BONUS_CAP} 以内(负值按 0;只读、无副作用) */
    public static int cappedSignDamageBonus(int raw) {
        return Math.max(0, Math.min(raw, SIGN_DAMAGE_BONUS_CAP));
    }

    /**
     * 伤害效果牌的统一伤害加成(不含各牌自身基础值):
     * 忍者立牌「效果牌伤害增益」计数(附件 {@code komachi_damage_bonus})
     * + 书签筹码固定 +{@link com.merlinkitsune.astral_dice.item.chip.BookmarkChipItem#DAMAGE_BONUS}(装备时)。
     *
     * <p>伤害计算(本类各修饰器)与 tooltip 显示统一走本方法,保证两处数值一致;
     * 新增"提升伤害效果牌伤害"的筹码/立牌时在本方法内累加,勿散落到各修饰器。
     */
    public static int effectCardDamageBonus(net.minecraft.world.entity.LivingEntity attacker, DamageSource source) {
        return source != null && source.is(ModDamageTypes.CARD_SPELL) ? effectCardDamageBonus(attacker) : 0;
    }

    public static int effectCardDamageBonus(net.minecraft.world.entity.player.Player attacker) {
        return effectCardDamageBonus((net.minecraft.world.entity.LivingEntity) attacker);
    }

    public static int effectCardDamageBonus(net.minecraft.world.entity.LivingEntity attacker) {
        if (attacker == null) return 0;
        // 忍者立牌的伤害增益只在**佩戴立牌**时生效:死亡保留的累计值不因
        // "立牌死亡掉落、尚未重新装备"而继续加成。故此处统一按佩戴判定,勿在别处直接读原值。
        // 超过 {@link #SIGN_DAMAGE_BONUS_CAP} 的部分不生效(静默夹取,2026-09-19)。
        int komachi = cappedSignDamageBonus(
                com.merlinkitsune.astral_dice.item.sign.KomachiSignItem.isEquipped(attacker)
                        ? ModAttachments.getKomachiDamageBonus(attacker) : 0);
        return komachi
                + com.merlinkitsune.astral_dice.item.chip.BookmarkChipItem.damageBonus(attacker)
                + SignLevelSixUpgrade.effectCardDamageBonus(attacker);
    }

    /**
     * 活体书页的**有效**累计页数:只在佩戴调查员立牌时计入(2026-09-15 裁决,与
     * {@link #effectCardDamageBonus} 同一口径)。伤害结算与 tooltip 显示统一走本方法,
     * 禁止在别处直接读 {@code rin_pages} 原值来做加成或显示加成。
     *
     * <p>超过 {@link #SIGN_DAMAGE_BONUS_CAP} 的部分不生效(静默夹取,2026-09-19)。
     */
    public static int livingPageBonusPages(net.minecraft.world.entity.player.Player attacker) {
        return livingPageBonusPages((net.minecraft.world.entity.LivingEntity) attacker);
    }

    public static int livingPageBonusPages(net.minecraft.world.entity.LivingEntity attacker) {
        if (attacker == null) return 0;
        return cappedSignDamageBonus(com.merlinkitsune.astral_dice.item.sign.RinSignItem.isEquipped(attacker)
                ? ModAttachments.getRinPages(attacker) : 0);
    }

    /**
     * 「活体书页」命中伤害 = {@link LivingPageImpact#BASE_DAMAGE 基础 2}
     * + {@link #livingPageBonusPages 调查员已用页数}(仅佩戴 rin 立牌时计入)
     * + {@link #effectCardDamageBonus 伤害效果牌统一加成}(忍者立牌 + 书签)。
     *
     * <p><b>伤害结算与 tooltip 显示统一走本方法</b>(与 {@code effectCardDamageBonus} 同一口径):
     * 命中结算见 {@link LivingPageImpact#resolve},tooltip 见 {@code event/ModTooltipHandler}。
     * 页数在**命中结算的最后**才 +1(2026-09-19 用户裁决「先执行伤害,后施加标记,最后使活体书页伤害+1」)
     * ⇒ <b>本值不含本次使用</b>:首张命中 = 2,tooltip 与实际命中数值一致。
     */
    public static int livingPageImpactDamage(net.minecraft.world.entity.LivingEntity attacker, DamageSource source) {
        return LivingPageImpact.BASE_DAMAGE + livingPageBonusPages(attacker) + effectCardDamageBonus(attacker, source);
    }

    public static int livingPageImpactDamage(net.minecraft.world.entity.player.Player attacker) {
        return livingPageImpactDamage((net.minecraft.world.entity.LivingEntity) attacker);
    }

    public static int livingPageImpactDamage(net.minecraft.world.entity.LivingEntity attacker) {
        if (attacker == null) return LivingPageImpact.BASE_DAMAGE;
        return LivingPageImpact.BASE_DAMAGE
                + livingPageBonusPages(attacker) + effectCardDamageBonus(attacker);
    }

    static {
        // Damage follows the card that was played, including delayed projectiles and area hits.
        registerModifier(new SpellDamageModifier() {
            @Override public boolean isActive(SpellDamageContext ctx) {
                return ModDamageTypes.dragon(ctx.source) != null;
            }
            @Override public double apply(SpellDamageContext ctx, double bonus) {
                return bonus + ModDamageTypes.dragon(ctx.source).bonus();
            }
            @Override public void onHit(SpellDamageContext ctx, double bonus) {
                ModDamageTypes.dragon(ctx.source).onDamage();
            }
        });

        // 忍术飞镖：效果牌命中追加目标标记的层数。
        registerModifier(new SpellDamageModifier() {
            @Override
            public boolean isActive(SpellDamageContext ctx) {
                return ctx.source.is(ModDamageTypes.CARD_SPELL) && ctx.hasCurio(ModItems.NINJA_STAR_CHIP.get())
                        && CurioSlotUtil.hasDiceEquipped(ctx.attacker);
            }

            @Override
            public double apply(SpellDamageContext ctx, double bonus) {
                return bonus + MarkManager.getLevel(ctx.target);
            }
        });
        // 贯穿之铳：效果牌命中追加目标的防御力点数。
        registerModifier(new SpellDamageModifier() {
            @Override
            public boolean isActive(SpellDamageContext ctx) {
                return ctx.source.is(ModDamageTypes.CARD_SPELL) && ctx.hasCurio(ModItems.PIERCING_GUN.get())
                        && CurioSlotUtil.hasDiceEquipped(ctx.attacker);
            }

            @Override
            public double apply(SpellDamageContext ctx, double bonus) {
                return bonus + PiercingGunChipItem.getTargetDefense(ctx.target);
            }
        });
        registerModifier(new SpellDamageModifier() {
            @Override
            public boolean isActive(SpellDamageContext ctx) {
                return ctx.source.is(ModDamageTypes.CARD_SPELL) && ctx.hasCurio(ModItems.MARKER_SPRAYER_CHIP.get())
                        && CurioSlotUtil.hasDiceEquipped(ctx.attacker);
            }

            @Override
            public double apply(SpellDamageContext ctx, double bonus) {
                return bonus;
            }

            @Override
            public void onHit(SpellDamageContext ctx, double bonus) {
                MarkManager.apply(ctx.target);
            }
        });
        registerModifier(new SpellDamageModifier() {
            @Override
            public boolean isActive(SpellDamageContext ctx) {
                return MagicQuiverChipItem.canRefund(ctx);
            }

            @Override
            public double apply(SpellDamageContext ctx, double bonus) {
                return bonus;
            }

            @Override
            public void onHit(SpellDamageContext ctx, double bonus) {
                MagicQuiverChipItem.refundOnHit(ctx);
            }
        });
        registerModifier(new SpellDamageModifier() {
            @Override
            public boolean isActive(SpellDamageContext ctx) {
                return ctx.source.is(ModDamageTypes.CARD_SPELL) && ctx.hasCurio(ModItems.ELECTRIC_GLOVE_CHIP.get());
            }

            @Override
            public double apply(SpellDamageContext ctx, double bonus) {
                return bonus;
            }

            @Override
            public void onHit(SpellDamageContext ctx, double bonus) {
                ElectricGloveChipItem.onEffectCardHit(ctx.attacker, ctx.target);
            }
        });
        // 紫晶骰子:魔法命中时掷战斗骰(1-6)并追加骰点伤害;不触发骰神赐福、不消耗卡牌耐久
        registerModifier(new SpellDamageModifier() {
            @Override
            public boolean isActive(SpellDamageContext ctx) {
                return ctx.hasCurio(ModItems.AMETHYST_DICE.get());
            }

            @Override
            public double apply(SpellDamageContext ctx, double bonus) {
                return bonus + AmethystDiceHandler.rollD6(ctx.attacker);
            }
        });
    }

    // 军火类**弹丸包名**前缀(逐条取自实物 jar 的类继承链)。作为伤害类型之外的兜底:
    // 部分弹丸会复用「通用 / 爆炸」伤害类型,单看伤害类型判不出来。
    private static final List<String> FIREARM_PROJECTILE_PACKAGES = List.of(
            "blusunrize.immersiveengineering.common.entities.",   // IEProjectileEntity(extends AbstractArrow) 全家族
            "com.atsuishio.superbwarfare.entity.projectile.",     // FastThrowableProjectile(extends ThrowableItemProjectile) 全家族
            "me.desht.pneumaticcraft.common.entity.projectile.",  // MicromissileEntity(extends ThrowableProjectile)
            "org.confluence.terra_guns.",                         // BaseBulletEntity(extends Projectile)
            "io.redspace.irons_artifice.entity.");                // Bullet(extends Projectile)

    // 枪械/火炮类远程弹丸判定:
    //   ① 精确伤害类型(上方证据表) → ② 军火弹丸包名 → ③ 关键词兜底(仅覆盖未纳入分析表的其它模组)。
    // ⚠️ ①② 为 2026-10-03 逐模组实物取证所得;③ 保留为**兜底**,不再是唯一判据 ——
    //   它正是「方块前线 `generic`」「沉浸工程 `ieRevolver_*`」两处漏判的成因。
    public static boolean matchesFirearmFallback(DamageSource source) {
        Entity direct = source.getDirectEntity();
        if (direct instanceof net.minecraft.world.entity.projectile.Projectile) {
            String cls = direct.getClass().getName();
            for (String pkg : FIREARM_PROJECTILE_PACKAGES) {
                if (cls.startsWith(pkg)) return true;
            }
        }
        // ③ 兜底:关键词(仅覆盖未纳入分析表的模组)
        String msgId = source.getMsgId().toLowerCase(Locale.ROOT);
        if (msgId.contains("bullet") || msgId.contains("gun") || msgId.contains("firearm")
                || msgId.contains("cannon") || msgId.contains("shell") || msgId.contains("missile")) {
            return true;
        }
        if (direct != null) {
            String name = direct.getClass().getSimpleName().toLowerCase(Locale.ROOT);
            if (name.contains("bullet") || name.contains("shell") || name.contains("cannon") || name.contains("gun")) {
                return true;
            }
        }
        return false;
    }
}
