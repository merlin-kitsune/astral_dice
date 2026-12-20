package com.merlinkitsune.astral_dice.advancement;

import com.merlinkitsune.astral_dice.item.sign.AmeSignItem;
import com.merlinkitsune.astral_dice.item.sign.DorothySignItem;
import com.merlinkitsune.astral_dice.item.sign.KangelSignItem;
import com.merlinkitsune.starengine.combat.PartyRelations;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public final class SocialGoals {
    private SocialGoals() {}

    public static void ninth(Player ame, Player kangel, LivingEntity victim) {
        if (AmeSignItem.wearsSign(ame) && Adv.teammates(ame, kangel)) {
            Attempt.begin(kangel, "ninth").source = ame.getUUID();
            Attempt.current(kangel, "ninth").target = victim.getUUID();
        }
    }

    public static void injured(Player kangel, Player ame, LivingEntity attacker, int before) {
        if (AmeSignItem.getLove(ame) <= before || !Adv.teammates(kangel, ame)) return;
        var run = Attempt.begin(ame, "fan");
        run.source = kangel.getUUID();
        run.target = attacker.getUUID();
    }

    public static void reduced(Player ame, Entity attacker) {
        var a = Attempt.find(ame, "fan");
        if (a != null && a.matches(attacker)) {
            var source = Adv.online(ame, a.source);
            if (Adv.teammates(source, ame) && KangelSignItem.wearsSignFor(source)) a.ready = true;
        }
    }

    public static void overdose(Player ame, int love, float healed) {
        Attempt.begin(ame, "love").ready = love >= 4 && healed >= 8;
        var a = Attempt.find(ame, "fan");
        if (a != null && a.ready && healed > 0) Adv.pair(ame, Adv.online(ame, a.source), "h14");
    }

    public static void teleported(Player d, Player jill, int warmth, boolean healed, int converted, boolean social) {
        if (converted <= 0) return;
        if (warmth == 4 && healed) Adv.award(d, "h26");
        if (!social || !Adv.teammates(d, jill)) return;
        var drinks = Attempt.find(d, "warmth");
        if (drinks != null && drinks.matches(jill) && warmth == 5) Adv.pair(d, jill, "h15");
        var mixed = Attempt.find(d, "mixed");
        if (mixed == null || !mixed.matches(jill)) return;
        mixed.ready = true;
        Attempt.begin(jill, "bartender").target = d.getUUID();
    }

    public static void hit(Entity actor, LivingEntity target) {
        if (!(actor instanceof ServerPlayer p)) return;
        var role = Attempt.find(p, "bartender");
        var dorothy = role == null ? p : Adv.online(p, role.target);
        var mixed = Attempt.find(dorothy, "mixed");
        if (mixed == null || !mixed.ready || (role != null && !mixed.matches(p))
                || !PartyRelations.isHostileTo(p, target)) return;
        var jill = Adv.online(p, mixed.target);
        if (!Adv.teammates(jill, dorothy) || !DorothySignItem.mixedActive(dorothy, jill)) return;
        var other = Attempt.find(jill, "bartender");
        if (other == null || !other.matches(dorothy)) return;
        if (role == null) mixed.targets.add(target.getUUID());
        else other.targets.add(target.getUUID());
        if (mixed.targets.contains(target.getUUID()) && other.targets.contains(target.getUUID()))
            Adv.pair(dorothy, jill, "h16");
    }
}
