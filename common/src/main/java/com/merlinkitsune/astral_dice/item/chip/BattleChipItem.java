package com.merlinkitsune.astral_dice.item.chip;

import com.merlinkitsune.astral_dice.item.sign.GeminiSkill;

import com.merlinkitsune.astral_dice.advancement.Attempt;

import com.merlinkitsune.astral_dice.advancement.Adv;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.platform.AstralDicePlatforms;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import com.merlinkitsune.astral_dice.item.card.CardSettlement;
import com.merlinkitsune.astral_dice.item.CounterStateManager;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.shop.ChipResearch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.function.Supplier;

public final class BattleChipItem extends BaseChipItem {
    public static final int FEATHER_PER_DODGE = 1;
    public static final int FEATHER_CAP = 6;
    public static final int TEA_COUNTER = 2;
    public static final int SNAKE_REDUCTION = 1;
    public static final int SNAKE_ATTACK = 1;
    public static final int CARP_COUNTER = 2;
    public static final int CARP_CHARGES = 1;
    public static final int CHARM_COST = 2;
    public static final int CHARM_CHARGES = 1;
    public static final int CHARM_HEAL = 2;
    public static final int SOUP_LOW_MAX = 3;
    public static final int STAFF_PLAYS = 1;
    public static final int STAFF_RANGE = 4;
    public static final int PENDANT_CHARGES = 1;
    public static final int FINE_ATTACK = 4;
    public static final int EXTRA_SECONDS = 2;
    public static final int EXTRA_DAMAGE = 2;
    public static final int FLAG_CAKES = 1;
    public static final int FLAG_PLAYS = 1;
    public static final int FLAG_CHARGES = 1;

    public BattleChipItem(Properties properties) {
        super(properties);
    }

    public static boolean equipped(Player p, Supplier<? extends Item> chip) {
        return equipped((LivingEntity) p, chip);
    }

    private static boolean chipsEnabled(LivingEntity p) {
        return p instanceof Player || com.merlinkitsune.astral_dice.item.CurioSlotUtil.hasDiceEquipped(p)
                && PlayerLikeTargets.supports(p,
                        PlayerLikeTargets.Capability.CHIPS);
    }

    public static boolean equipped(LivingEntity p, Supplier<? extends Item> chip) {
        if (!chipsEnabled(p)) return false;
        Item item = chip.get();
        return CurioSlotUtil.hasAnyCurioMatching(p, stack -> stack.is(item) && !ChipResearch.locked(p, stack));
    }

    public static int attackBonus(Player p) {
        return attackBonus((LivingEntity) p);
    }

    public static int attackBonus(LivingEntity p) {
        if (!chipsEnabled(p)) return 0;
        int bonus = equipped(p, ModItems.FINE_SWORD_SHIELD_CHIP) ? FINE_ATTACK : 0;
        int feather = ModAttachments.getFeatherAttack(p);
        if (feather > 0 && equipped(p, ModItems.ELEGANT_FEATHER_CHIP)) bonus += Math.min(FEATHER_CAP, feather);
        return bonus + snakeStacks(p) * SNAKE_ATTACK;
    }

    public static double counterBonus(Player p) {
        return counterBonus((LivingEntity) p);
    }

    public static double counterBonus(LivingEntity p) {
        if (!chipsEnabled(p)) return 0;
        double bonus = equipped(p, ModItems.TEA_CAKE_CHIP) ? TEA_COUNTER : 0;
        if (equipped(p, ModItems.LITTLE_CARP_PLUSH_CHIP)) bonus += CARP_COUNTER;
        if (CounterStateManager.isActive(p)) bonus += (double) ModAttachments.getSpentCounterExtras(p) * EXTRA_DAMAGE;
        return bonus;
    }

    public static int snakeStacks(Player p) {
        return snakeStacks((LivingEntity) p);
    }

    public static int snakeStacks(LivingEntity p) {
        return AstralDicePlatforms.get().hasDiceBlessing(p) && equipped(p, ModItems.LITTLE_SNAKE_PLUSH_CHIP)
                ? ModAttachments.getSnakeStacks(p) : 0;
    }

    /** 本次先减伤，确认扣血或扣吸收量后才为后续命中保留层数。 */
    public static float snakeReduction(Player p) {
        return snakeReduction((LivingEntity) p);
    }

    public static float snakeReduction(LivingEntity p) {
        if (!AstralDicePlatforms.get().hasDiceBlessing(p) || !equipped(p, ModItems.LITTLE_SNAKE_PLUSH_CHIP)) return 0;
        return (1.0F + ModAttachments.getSnakeStacks(p)) * SNAKE_REDUCTION;
    }

    public static void onDodge(Player p) {
        onDodge((LivingEntity) p);
    }

    public static void onDodge(LivingEntity p) {
        if (!equipped(p, ModItems.ELEGANT_FEATHER_CHIP)) return;
        int current = ModAttachments.getFeatherAttack(p);
        if (current < FEATHER_CAP) ModAttachments.setFeatherAttack(p, Math.min(FEATHER_CAP, current + FEATHER_PER_DODGE));
    }

    public static void onBlessing(Player p) {
        endBlessing(p);
        if (equipped(p, ModItems.DESSERT_FLAG_CHIP)) {
            var cake = new ItemStack(ModItems.CHOCOLATE_CAKE.get(), FLAG_CAKES);
            VitaminPillChipItem.giveCard(p, cake);
            if (cake.isEmpty()) Attempt.begin(p, "cake");
        }
    }

    public static void onActorBlessing(LivingEntity actor) {
        endBlessing(actor);
        if (equipped(actor, ModItems.DESSERT_FLAG_CHIP)) {
            var cake = new ItemStack(ModItems.CHOCOLATE_CAKE.get(), FLAG_CAKES);
            CardSettlement.giveOrDrop(actor, cake);
        }
    }

    public static void endBlessing(Player p) {
        endBlessing((LivingEntity) p);
    }

    public static void endBlessing(LivingEntity p) {
        if (ModAttachments.getSnakeStacks(p) != 0) ModAttachments.setSnakeStacks(p, 0);
    }

    /** POST 在本次反击判定之后，挂坠不会用新发的层数反击当前攻击。 */
    public static void onDamaged(Player p, DamageSource source) {
        onDamaged((LivingEntity) p, source);
    }

    public static void onDamaged(LivingEntity p, DamageSource source) {
        if (!p.isAlive() || !AstralDicePlatforms.get().hasDiceBlessing(p)) return;
        if (equipped(p, ModItems.LITTLE_SNAKE_PLUSH_CHIP)) {
            int stacks = ModAttachments.getSnakeStacks(p);
            if (stacks < Integer.MAX_VALUE) ModAttachments.setSnakeStacks(p, stacks + 1);
        }
        if (source.getEntity() instanceof LivingEntity attacker && attacker != p
                && equipped(p, ModItems.SWORD_SHIELD_PENDANT_CHIP)) {
            if (p instanceof Player owner && !CounterStateManager.ready(owner))
                Attempt.begin(owner, "pendant").target = attacker.getUUID();
            CounterStateManager.grantEntity(p, PENDANT_CHARGES);
        }
    }

    public static void onSkill(Player p) {
        Adv.award(p, "n08");
        onSkill((LivingEntity) p);
    }

    public static void onSkill(LivingEntity actor) {
        if (equipped(actor, ModItems.LITTLE_CARP_PLUSH_CHIP)) {
            CounterStateManager.grantEntity(actor, CARP_CHARGES);
            if (!(actor instanceof Player p)) return;
            var placed = Attempt.find(p, "carp");
            if (placed != null) {
                placed.until = Long.MAX_VALUE;
                placed.ready = true;
            }
        }
    }

    public static void onCardGained(Player p, int count) {
        onCardGained((LivingEntity) p, count);
    }

    public static void onCardGained(LivingEntity actor, int count) {
        if (equipped(actor, ModItems.SURGING_TIDE_CHARM_CHIP)) {
            float before = actor.getHealth();
            actor.heal((float) CHARM_HEAL * count);
            if (!(actor instanceof Player p)) return;
            var charm = Attempt.find(p, "charm");
            if (charm != null && charm.count >= 2) {
                if (p.getHealth() - before >= 2) Adv.award(p, "h62");
                Attempt.take(p, "charm");
            }
        }
    }

    public static void onPlay(Player p, String card) {
        onPlayWithCredit(p, card);
    }

    public static boolean onPlayWithCredit(Player p, String card) {
        return onCommittedPlay(p, "chocolate_cake".equals(card), () -> EffectCardPeriod.grantCycleBonusPlays(p, FLAG_PLAYS));
    }

    public static boolean onCommittedPlay(LivingEntity actor, boolean cake, java.util.function.BooleanSupplier bonus) {
        boolean flag = false, charm = false;
        if (cake && equipped(actor, ModItems.DESSERT_FLAG_CHIP)) {
            boolean granted = bonus.getAsBoolean();
            flag = CounterStateManager.grantAndCheck(actor, FLAG_CHARGES);
            if (granted && flag && actor instanceof Player p && Attempt.find(p, "cake") != null)
                Attempt.current(p, "round").count++;
        }
        if (equipped(actor, ModItems.SURGING_TIDE_CHARM_CHIP)) {
            charm = CounterStateManager.grantAndCheck(actor, CHARM_CHARGES);
            if (charm && actor instanceof Player p) Attempt.current(p, "charm").count++;
            int damage = TideCharm.selfDamage(actor.getHealth());
            if (damage > 0) actor.hurt(ModDamageTypes.tideCharm(actor.level()), damage);
        }
        return flag && charm;
    }

    static final class TideCharm {
        private static final int SAFE_HEALTH = 5;

        static int selfDamage(float health) {
            return health > SAFE_HEALTH ? CHARM_COST : 0;
        }

        static Object[] tooltipValues() {
            return new Object[]{CHARM_CHARGES, SAFE_HEALTH, CHARM_COST, CHARM_HEAL};
        }
    }

    public static int soupFace(int raw) {
        return raw == 0 ? 0 : raw <= SOUP_LOW_MAX ? 1 : 6;
    }

    public static int counterFace(Player p, int raw, int normal) {
        return counterFace((LivingEntity) p, raw, normal);
    }

    public static int counterFace(LivingEntity p, int raw, int normal) {
        return equipped(p, ModItems.PSYCHEDELIC_SEAFOOD_SOUP_CHIP) ? soupFace(raw) : normal;
    }

    @Override
    protected void onActorUnequip(LivingEntity actor, ItemStack stack) {
        if (this == ModItems.ELEGANT_FEATHER_CHIP.get()) ModAttachments.setFeatherAttack(actor, 0);
        if (this == ModItems.LITTLE_SNAKE_PLUSH_CHIP.get()) endBlessing(actor);
    }

    @Override
    protected void onChipUnequip(Player p, ItemStack stack) {
        if (this == ModItems.SURGING_TIDE_CHARM_CHIP.get()) Attempt.take(p, "charm");
        if (this == ModItems.DESSERT_FLAG_CHIP.get()) Attempt.take(p, "cake");
        if (this == ModItems.PSYCHEDELIC_SEAFOOD_SOUP_CHIP.get()) GeminiSkill.interruptSoup(p);
        if (this == ModItems.LITTLE_CARP_PLUSH_CHIP.get()) Attempt.take(p, "carp");
        if (this == ModItems.ELEGANT_FEATHER_CHIP.get()) ModAttachments.setFeatherAttack(p, 0);
        if (this == ModItems.LITTLE_SNAKE_PLUSH_CHIP.get()) endBlessing(p);
    }

    private String id() {
        return BuiltInRegistries.ITEM.getKey(this).getPath();
    }

    public String tooltipKey() {
        return "tooltip.astral_dice.chip." + id().replaceFirst("_chip$", "");
    }

    public Object[] tooltipValues() {
        return switch (id()) {
            case "elegant_feather_chip" -> new Object[]{FEATHER_PER_DODGE, FEATHER_CAP};
            case "tea_cake_chip" -> new Object[]{TEA_COUNTER};
            case "little_snake_plush_chip" -> new Object[]{SNAKE_REDUCTION, SNAKE_ATTACK};
            case "little_carp_plush_chip" -> new Object[]{CARP_COUNTER, CARP_CHARGES};
            case "surging_tide_charm_chip" -> TideCharm.tooltipValues();
            case "psychedelic_seafood_soup_chip" -> new Object[]{SOUP_LOW_MAX, SOUP_LOW_MAX + 1};
            case "ancient_staff_chip" -> new Object[]{STAFF_PLAYS, STAFF_RANGE};
            case "sword_shield_pendant_chip" -> new Object[]{PENDANT_CHARGES};
            case "fine_sword_shield_chip" -> new Object[]{FINE_ATTACK, EXTRA_SECONDS, EXTRA_DAMAGE};
            case "dessert_flag_chip" -> new Object[]{FLAG_CAKES, FLAG_PLAYS, FLAG_CHARGES};
            default -> new Object[0];
        };
    }
}
