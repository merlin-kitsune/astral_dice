package com.merlinkitsune.astral_dice.combat;

import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.screen.CardInventoryMenu;
import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;

/** 服务端为客户端战斗 HUD 计算的攻防下限。 */
public record CombatPowerSnapshot(int attack, int defense) {
    public static final CombatPowerSnapshot UNAVAILABLE = new CombatPowerSnapshot(Integer.MIN_VALUE, Integer.MIN_VALUE);
    public static final Codec<CombatPowerSnapshot> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("attack").forGetter(CombatPowerSnapshot::attack),
            Codec.INT.fieldOf("defense").forGetter(CombatPowerSnapshot::defense)
    ).apply(instance, CombatPowerSnapshot::new));

    public static void tick(ServerPlayer player) {
        if (player.tickCount % 5 == 0 && !(player.containerMenu instanceof CardInventoryMenu)) {
            refresh(player);
        }
    }

    public static void refresh(ServerPlayer player) {
        publish(player, DiceCombatModifiers.attackPowerDisplayOf(player), DiceCombatModifiers.defensePowerDisplayOf(player));
    }

    public static void publish(ServerPlayer player, int attack, int defense) {
        CombatPowerSnapshot snapshot = new CombatPowerSnapshot(attack, defense);
        if (!snapshot.equals(ModAttachments.getCombatPowerSnapshot(player))) {
            ModAttachments.setCombatPowerSnapshot(player, snapshot);
        }
    }

    public static CombatPowerSnapshot forHud(Player player) {
        if (player.containerMenu instanceof CardInventoryMenu menu && menu.hasDisplayStats()) {
            return new CombatPowerSnapshot(menu.getDisplayAttackMin(), menu.getDisplayDefenseMin());
        }
        CombatPowerSnapshot snapshot = ModAttachments.getCombatPowerSnapshot(player);
        if (!snapshot.equals(UNAVAILABLE)) return snapshot;
        return new CombatPowerSnapshot(
                DiceCombatModifiers.attackPowerDisplayOf(player), DiceCombatModifiers.defensePowerDisplayOf(player));
    }
}
