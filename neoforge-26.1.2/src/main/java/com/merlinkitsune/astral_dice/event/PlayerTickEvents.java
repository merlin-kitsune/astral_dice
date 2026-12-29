package com.merlinkitsune.astral_dice.event;

import top.theillusivec4.curios.api.event.CurioCanEquipEvent;
import com.merlinkitsune.astral_dice.item.sign.SignDiceState;
import com.merlinkitsune.astral_dice.item.sign.SignActiveTargetLocks;
import com.merlinkitsune.astral_dice.combat.CombatPowerSnapshot;

import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.network.DamageNumberPayload;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.chip.CutterChipItem;
import com.merlinkitsune.astral_dice.item.chip.RecurrenceChipItem;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.chip.AdrenalineChipItem;
import com.merlinkitsune.astral_dice.item.chip.ElectricSwordChipItem;
import com.merlinkitsune.astral_dice.item.chip.AirbagChipItem;
import com.merlinkitsune.astral_dice.item.chip.WhetstoneChipItem;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.BonnieSignItem;
import com.merlinkitsune.starengine.item.BossEntityUtil;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.card.ExclusiveCardUtil;
import com.merlinkitsune.astral_dice.item.sign.HaiqingSignItem;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.InvestigationEventUtil;
import com.merlinkitsune.astral_dice.item.MarkManager;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.item.sign.MisakiSignItem;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.sign.PadmanSignItem;
import com.merlinkitsune.astral_dice.item.sign.JasmineSignItem;
import com.merlinkitsune.astral_dice.item.sign.LuluSignItem;
import net.minecraft.ChatFormatting;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.entity.boss.wither.WitherBoss;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.monster.warden.Warden;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.ProjectileWeaponItem;
import net.minecraft.world.item.AxeItem;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.TridentItem;

import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.AnvilUpdateEvent;
import net.neoforged.neoforge.event.LootTableLoadEvent;
import net.neoforged.neoforge.event.entity.living.LivingChangeTargetEvent;
import net.neoforged.neoforge.event.entity.living.LivingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingDeathEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;
import net.neoforged.neoforge.event.entity.living.MobEffectEvent;
import net.neoforged.neoforge.event.entity.player.ItemTooltipEvent;
import net.neoforged.neoforge.event.entity.ProjectileImpactEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent;
import net.neoforged.neoforge.event.tick.PlayerTickEvent;
import net.neoforged.neoforge.client.network.ClientPacketDistributor;
import top.theillusivec4.curios.api.CuriosApi;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootTable;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.SetItemCountFunction;
import net.minecraft.world.level.storage.loot.predicates.LootItemRandomChanceCondition;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;
import net.minecraft.world.level.storage.loot.providers.number.UniformGenerator;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import com.merlinkitsune.astral_dice.item.chip.StarCoinHammerChipItem;
import com.merlinkitsune.astral_dice.item.chip.BufferShieldChipItem;
import com.merlinkitsune.astral_dice.network.ActionBarPayload;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.client.KeyBindingSetup;
import com.merlinkitsune.astral_dice.combat.DiceCombatContext;
import com.merlinkitsune.astral_dice.damage.ModDamageTypes;
import com.merlinkitsune.astral_dice.item.sign.FenSignItem;
import com.merlinkitsune.astral_dice.item.card.EffectCardPeriod;
import com.merlinkitsune.astral_dice.item.chip.BankCardUnlimitedChipItem;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.chip.CursedSwordChipItem;
import com.merlinkitsune.astral_dice.item.chip.FriendshipBadgeChipItem;
import com.merlinkitsune.astral_dice.item.chip.RevengeHalberdChipItem;
import com.merlinkitsune.astral_dice.item.chip.FlashlightChipItem;
import com.merlinkitsune.astral_dice.item.chip.SatelliteChipItem;
import com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.starengine.event.ModEffectRemoval;

@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class PlayerTickEvents {
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void checkChipResearch(CurioCanEquipEvent event) {
        if (CurioSlotUtil.deniesChipEquip(event.getSlotContext(), event.getStack())) {
            event.setEquipResult(false);
        }
    }

    @SubscribeEvent
    public static void onPlayerTickPre(PlayerTickEvent.Pre event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        CurioSlotUtil.rejectLockedChips(player);
        // 玩家侧效果保护:外部清除后下一 tick 补回(未声明可清除者一律不受外部影响,2026-10-23 裁决)
        PlayerEffectProtection.tick(player);
        EffectTimerGuard.tick(player);
        SignActiveTargetLocks.finishEffectCorrections(player);
        // 立牌主动技能"三态化"(第二批):锁定(生效中)态的玩家级判定——
        // ① 忍者宽限 1:00 内未出任何效果牌 ⇒ 强制重置出牌状态并起冷却;
        // ② 其余立牌门控计时器跑完 ⇒ 必起冷却(无空档);与立牌是否仍在饰品槽无关。
        SignDiceState.reconcile(player, CurioSlotUtil.hasDiceEquipped(player));
        BaseSignItem.tickSignActiveLock(player);
    }

    // 计时器守卫:本模组自定义效果被成功施加时记录结束时刻(有限时长效果;无限时长效果不记录)

    @SubscribeEvent
    public static void onPlayerTick(PlayerTickEvent.Post event) {
        Player player = event.getEntity();
        if (player.level().isClientSide()) return;
        // 总闸门(需求「骰子装备和卸除调整」):未佩戴骰子 ⇒ 立牌与筹码的一切玩法功能都不生效，
        // 但其数值保留在附件/物品数据上。此处拦的是**不经 isEquipped 判定**的几条玩家级状态机
        // (美工刀指示器、复仇之戟/原初核心的护甲折算、各立牌的状态机、治愈与赋能)。
        // 注意:与筹码/立牌无关的系统(临时牌自检、出牌周期、星币同步、效果牌手持选择)不受影响。
        final boolean diceGated = !CurioSlotUtil.hasDiceEquipped(player);
        RecurrenceChipItem.tick(player, !diceGated);
        BaseSignItem.refreshUpgradeAttributes(player, !diceGated);
        // 治愈:每 tick 驱动(内部按 60 秒结算 + 每 tick 刷新效果倒计时)
        if (!diceGated) HealingManager.tick(player);
        // 状态图标的维护**不受 diceGated 短路**,必须每 tick 都跑 ——
        // 否则卸下骰子后这些指示器再没有人负责移除,会留下「功能已关、图标还在」的假象。
        // 口径:三处的判据内部都含「是否佩戴骰子」(筹码侧的 isEquipped 自带该闸门;
        //       美工刀的 hasCutter/hasBlade 由 updateCutterEffect 里的 onDice 补上),
        //       故未佩戴骰子时条件为假 ⇒ 图标被正常移除,而累计数值仍保留在附件/物品数据上。
        updateCutterEffect(player);
        updateFullPowerIndicator(player);
        updateChipBonusIndicators(player);
        updateProtectionCooldownIndicators(player);
        RevengeHalberdChipItem.updateDisplayEffect(player);
        // 复仇之戟:防御力折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值)
        if (!diceGated) RevengeHalberdChipItem.updateArmorBonus(player);
        // 原初核心:赋能层数折算为真实护甲(1 防御力 = 1÷护甲系数 护甲值)
        if (!diceGated) com.merlinkitsune.astral_dice.item.chip.PrimordialCoreChipItem.updateArmorBonus(player);
        // 效果牌「手持即选择」:主手持有选择器类效果牌 ⇒ 自动开启目标选择会话
        // (门槛与按键兜底同源;移出手持的收官在 TargetSelectionManager.tick 侧,reason=released)
        // 26.1.2 平台差异:`ServerPlayer` 在本文件已由 `net.minecraft.server.level` 导入,直接用短名即可。
        if (player instanceof ServerPlayer serverPlayer) {
            com.merlinkitsune.astral_dice.item.card.BaseEffectCardItem.tickHeldSelector(serverPlayer);
        }
        // 星币钱包余额 → 客户端(余额条显示):1 秒节流 + 值变化才发包,覆盖一切改动来源
        // (自身按钮 / 发币漏斗 / 拾取吸收 / 库的 /starcoin / 第三方 API),见 economy/StarCoinBalanceSync
        // ⚠️ 26.1.2 迁移时**漏掉了这一处**:本线原先只有 PlayerLifecycleHandler 的 forceResend
        //    (登录/重生一次),余额条进世界后就再不刷新 —— 存款/取款/拾取后数字长期不跟手
        //    (2026-09-22 用户报「存款数存在延迟,不能实时跟进正确余额」)。
        if (player instanceof ServerPlayer balanceSyncTarget) {
            com.merlinkitsune.astral_dice.economy.StarCoinBalanceSync.tick(balanceSyncTarget);
        }
        // 风水师立牌「白泽赐福」状态机:**每 tick** 做骰神赐福的下降沿检测 + 自检 + 效果续期
        // (不用 MobEffectEvent.Expired:该事件在外力移除/死亡/重连清场时不触发,会漏掉"赐福结束";
        //  下降沿把两条结束路径统一,且不会重复消费跳过计数 —— 见 ZhaoSignItem#tickBlessing)
        com.merlinkitsune.astral_dice.item.sign.ZhaoSignItem.tickBlessing(player);
        // 教主立牌「降神 / 狐光」:**每 tick** 驱动 —— 施法者侧派生加成缓存与护甲折算、目标侧骰神赐福下降沿
        // 状态机、狐光层数镜像为 HUD 效果(见 TeruSignItem#tick)。必须放在 tickCount % 20 早退之前:
        // 下降沿检测一旦漏 tick 就会错过"赐福结束"这一拍。
        com.merlinkitsune.astral_dice.item.sign.TeruSignItem.tick(player);
        // 绿洲女王立牌(nardis)「女王特权」:临时牌自检(**幂等**)——真值 = 原生效果实例;
        // 「身上/骰子里还有临时牌,但玩家已没有 nardis_privilege 效果」⇒ 清空全部临时牌
        // (效果自然到期 / 被 /effect clear / 离线到期后重登 / 异常残留,四条路径都走这一条);
        // 另含自毁巡查(每 20 tick 一次:非白名单槽位 + 附近地面掉落物)。
        // 必须放在 tickCount % 20 早退**之前**:漏 tick 就会让"效果已结束而临时牌还在"多挂一拍。
        TemporaryCardUtil.tick(player);
        // 充能状态图标的可见性:未装备任何**充能类筹码**时隐藏 HUD 图标,
        // 装备回筹码后恢复。前置 hasCharge 早退 ⇒ 没有充能的玩家零开销;showIcon 未变时
        // setIconVisibility 内部直接 return,不会每 tick 重建效果实例。
        // 删除「未装备充能类筹码时隐藏图标」的闸门 —— 只要有充能就显示。
        if (ChargeManager.hasCharge(player)) {
            com.merlinkitsune.astral_dice.effect.ChargeEffect.setIconVisibility(player, true);
        }
        // 人偶师立牌(hanna)「幻想千金」/「挚友祝福」:路过友方玩家的判定。
        // 两条被动各有独立的 1:00 冷却 ⇒ 冷却内只读两个 long 即早退,每 tick 调用安全;
        // 放在 % 20 早退**之前**,避免"擦身而过只停留几拍"被 20 tick 采样漏掉。
        if (!diceGated) com.merlinkitsune.astral_dice.item.sign.HannaSignItem.tickPassing(player);
        // 怪力乱神立牌(lingling)「拦截者」(§4.4 手持转换 / §5 数值刷新):
        // 佩戴时每 10t 一次 LinglingSignManager.tickPassive;失去佩戴时只做「有残留在身上」的清理
        // (零开销:buff 不在 ⇒ 只读判断即退)。
        // ⚠️ 强化拒止给的充能是**真实充能且永久到账**,不再有
        // 「额外充能层」的回收路径 ⇒ 这里只按 buff 判定,不得再回扣任何层数。
        // **不放在 diceGated 里**:骰子被摘掉不会派发任何事件,而清场必须仍然发生。
        if (player.tickCount % 10 == 0) {
            // 强化拒止必须依附「怪力乱神」立牌 ⇒ 每 10t 对账一次持有集合
            //（未佩戴立牌 ⇒ 手里的强化拒止**卡牌**换回等张数路障；物品形态不动，靠使用时的立牌闸门拦）
            com.merlinkitsune.astral_dice.item.sign.LinglingSignManager.reconcileInventory(player);
            if (com.merlinkitsune.astral_dice.item.sign.LinglingSignManager.isEquipped(player)) {
                com.merlinkitsune.astral_dice.item.sign.LinglingSignManager.tickPassive(player);
            } else if (com.merlinkitsune.astral_dice.item.sign.LinglingSignManager.hasSurge(player)) {
                com.merlinkitsune.astral_dice.item.sign.LinglingSignManager.clearAll(player);
            }
        }
        if (player instanceof ServerPlayer serverPlayer) {
            CombatPowerSnapshot.tick(serverPlayer);
        }
        if (player.tickCount % 20 != 0) return;
        // 「历史常驻写法」残留归一:把旧版本写入存档、仍是 Integer.MAX_VALUE
        // 递减产物的本模组常驻效果改写为原版无限时长(-1),使其在界面显示 ∞。
        // 判据与理由见 normalizeLegacyInfiniteDurations 的 javadoc。放在 % 20 早退之后 = 每秒一次。
        normalizeLegacyInfiniteDurations(player);
        // 赋能:每 0:30 减少 1 层(剩余 1 层时直接归 0)
        if (!diceGated) com.merlinkitsune.astral_dice.item.EmpowerManager.tick(player);
        // 效果牌出牌周期计时
        com.merlinkitsune.astral_dice.item.card.EffectCardPeriod.tick(player);
        // 以毒攻毒:中毒结束后给予隐藏图标的生命恢复 II
        com.merlinkitsune.astral_dice.item.card.FightPoisonWithPoisonCardItem.tick(player);
        // 大当家立牌:1 分钟内没有触发骰神赐福 → 养精蓄锐 +1 层
        if (!diceGated) com.merlinkitsune.astral_dice.item.sign.FenSignItem.tick(player);
        // 符卡-祸「厄运」:层数镜像 == 当前持有张数 + 每 2:00 按结算时刻张数的周期伤害
        // (计时器只在首次持有时起算一次,张数增减不改写它 —— 计时器与结算分离)
        com.merlinkitsune.astral_dice.item.card.HuoCardItem.tick(player);

    }

    // 美工刀-初级/锋利状态效果:佩戴对应筹码且生命值 ≥70%时显示效果图标,否则移除
    // 美工刀-初级/锋利状态效果:佩戴对应筹码且生命值 ≥70%时**常驻显示**。
    // 显示与骰神赐福**完全解绑**、时长改为无限 —— 只要自身触发条件成立就一直显示。
    // (其额外加伤仍只在骰战结算内生效:DiceCombatEvents 的赐福门控决定是否真的加伤。)
    private static void updateCutterEffect(Player player) {
        var curios = CuriosApi.getCuriosInventory(player);
        // ⚠️ hasCutter/hasBlade 走的是**直接查 Curios**(不经各筹码的 isEquipped),
        //    因此必须自己带上「是否佩戴骰子」这道总闸门 —— 否则卸下骰子后
        //    美工刀指示器会因为条件恒真而永远摘不掉(本方法现在每 tick 都会执行)。
        final boolean onDice = CurioSlotUtil.hasDiceEquipped(player);
        boolean hasCutter = false;
        boolean hasBlade = false;
        if (curios.isPresent()) {
            hasCutter = onDice && curios.get().findFirstCurio(s -> s.is(ModItems.CUTTER_CHIP.get())).isPresent();
            hasBlade = onDice && curios.get().findFirstCurio(s -> s.is(ModItems.CUTTER_BLADE_CHIP.get())).isPresent();
        }
        boolean cutterActive = CutterChipItem.isActive(player);
        boolean blessed = player.hasEffect(ModEffects.DICE_BLESSING);
        // 效果存在且剩余时长充足时不重复施加,避免每 tick 触发效果更新/同步包
        // 美工刀的**显示**与骰神赐福完全解绑,计时器改为无限 ——
        // 只要自身触发条件(生命值 ≥70%)成立就常驻显示;
        // 其额外加伤仍只在骰战结算内生效(DiceCombatEvents 的赐福门控内)。
        int knifeCount = (hasCutter ? 1 : 0) + (hasBlade ? 1 : 0);
        refreshIndicatorInfinite(player, ModEffects.CUTTER_READY, false, 0);
        refreshIndicatorInfinite(player, ModEffects.CUTTER_BLADE_READY, knifeCount > 0 && cutterActive, Math.max(0, knifeCount - 1));
        // 手电筒-强光:佩戴筹码、处于骰神赐福状态且**确有加伤**(星光/4 ≥ 1)时显示效果图标
        // 伤害增加型筹码的「生效中」指示器**一律无限时长**
        // (可生效即常驻显示),手电筒随之从 5 秒倒计时改为无限。
        refreshIndicatorInfinite(player, ModEffects.FLASHLIGHT_READY,
                FlashlightChipItem.isEquipped(player) && blessed && StarLightManager.get(player) / 4 >= 1);
    }

    /**
     * 伤害增加型筹码的「就位 / 生效中」指示器。
     *
     * <p>口径：**只要加成可生效就常驻显示，时长一律无限**（不走倒计时）；条件消失即移除。
     * 与 {@link #updateCutterEffect} 同一范式，同属 {@code !diceGated} 分支 ——
     * 未佩戴骰子时这些筹码的功能一律不生效，图标随之熄灭。
     *
     * <p>5 枚的判据各自取「加成真的 > 0」那一档，与各自的攻击修饰器同源：
     * 磨刀石/肾上腺素 = 低血阈值；诅咒之剑 = 累计加成 > 0；
     * 电流剑 = 充能 ≥ 4（每 4 点 +1）。
     *
     * <p>**电磁炮的「就位」指示器已删除**（充能 ≥ 6 时不再挂图标），
     * 故本方法由 6 枚降为 5 枚。
     */
    private static void updateChipBonusIndicators(Player player) {
        refreshIndicatorInfinite(player, ModEffects.WHETSTONE_READY,
                WhetstoneChipItem.isEquipped(player) && WhetstoneChipItem.isLowHealth(player));
        refreshIndicatorInfinite(player, ModEffects.ADRENALINE_READY,
                AdrenalineChipItem.hasLowEquipped(player) && AdrenalineChipItem.isLowHp(player));
        refreshIndicatorInfinite(player, ModEffects.ADRENALINE_HIGH_READY,
                AdrenalineChipItem.hasHighEquipped(player) && AdrenalineChipItem.isLowHp(player));
        refreshIndicatorInfinite(player, ModEffects.CURSED_SWORD_READY,
                CursedSwordChipItem.isEquipped(player)
                        && ModAttachments.getCursedSwordBonus(player) > 0);
        refreshIndicatorInfinite(player, ModEffects.ELECTRIC_SWORD_READY,
                ElectricSwordChipItem.isEquipped(player)
                        && ChargeManager.getStacks(player) >= ElectricSwordChipItem.CHARGE_PER_ATTACK);
    }

    /**
     * 显示指示器效果(无限时长版本):需要显示且缺失时施加 ∞;不需要显示且存在时移除。
     *
     * <p>⚠️ **仅供「自身条件型」指示器使用**:这类指示器的存在与否完全由玩家自身状态决定、
     * 与任何计时器无关,故用 ∞ 常驻。当前调用方 = 美工刀-初级/锋利、手电筒-强光、
     * 以及 {@link #updateChipBonusIndicators} 的 5 枚(磨刀石 / 肾上腺素两档 / 诅咒之剑 /
     * 电流剑)。
     *
     * <p>2026-10-01 用户裁决后,**伤害增加型筹码的指示器一律无限时长**(可生效即常驻),
     * 因此原先的「有限时长版」{@code refreshIndicator}(5 秒倒计时)已无调用方,随之删除;
     * 唯一仍需要绑定倒计时的指示器是「治愈」,它走 {@code HealingManager#updateEffect} 自己的计时器。
     */
    private static void updateFullPowerIndicator(Player player) {
        MobEffectInstance blessing = player.getEffect(ModEffects.DICE_BLESSING);
        boolean show = false;
        if (blessing != null && CurioSlotUtil.hasDiceEquipped(player)) {
            var curios = CuriosApi.getCuriosInventory(player);
            if (curios.isPresent()) {
                var die = curios.get().findFirstCurio(com.merlinkitsune.astral_dice.item.dice.DiceCurioItem::isDiceItem);
                if (die.isPresent()) {
                    var enh = com.merlinkitsune.astral_dice.item.dice.DiceLoadoutAccess.enhancement(die.get().stack());
                    show = enh != null && enh.appliedStones().stream()
                            .anyMatch(s -> !s.deferred() && s.uses() > 0 && "full_power".equals(s.type()));
                }
            }
        }
        var effect = ModEffects.FULL_POWER_ATTACK;
        if (show) {
            int targetDur = blessing.isInfiniteDuration() ? MobEffectInstance.INFINITE_DURATION : blessing.getDuration();
            MobEffectInstance current = player.getEffect(effect);
            boolean needRefresh = current == null
                    || (targetDur == MobEffectInstance.INFINITE_DURATION
                    ? !current.isInfiniteDuration()
                    : current.isInfiniteDuration() || Math.abs(current.getDuration() - targetDur) > 2);
            if (needRefresh) {
                player.addEffect(new MobEffectInstance(effect, targetDur, 0, false, true, true));
            }
        } else if (player.hasEffect(effect)) {
            ModEffectRemoval.remove(player, effect);
        }
    }

    private static void refreshIndicatorInfinite(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                                         boolean shouldShow) {
        refreshIndicatorInfinite(player, effect, shouldShow, 0);
    }

    private static void refreshIndicatorInfinite(Player player, net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                                         boolean shouldShow, int amplifier) {
        if (shouldShow) {
            MobEffectInstance current = player.getEffect(effect);
            if (current == null || current.getAmplifier() != amplifier || !current.isInfiniteDuration()) {
                player.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION,
                        amplifier, false, true, true));
            }
        } else if (player.hasEffect(effect)) {
            ModEffectRemoval.remove(player, effect);
        }
    }
    // 原版状态时长与附件的剩余冷却会因 tick 顺序相差一刻。
    private static final int REMAINING_TOLERANCE = 1;

    /**
     * 根据装备和附件上的保命冷却刷新图标，覆盖解除装备、重生和重登。
     */
    private static void updateProtectionCooldownIndicators(Player player) {
        refreshIndicatorRemaining(player, ModEffects.AIRBAG_GUARD_CD,
                AirbagChipItem.isEquipped(player), ModAttachments.getAirbagCooldownEnd(player));
        refreshIndicatorRemaining(player, ModEffects.ENDER_DICE_GUARD_CD,
                EnderDiceHandler.hasEnderDie(player), ModAttachments.getEnderDieTotemCooldownEnd(player));
        var equippedSign = com.merlinkitsune.astral_dice.item.sign.BaseSignItem.equippedSignStack(player);
        boolean signEquipped = equippedSign.getItem() instanceof com.merlinkitsune.astral_dice.item.sign.BaseSignItem
                || com.merlinkitsune.astral_dice.item.sign.AddonSignRegistry.isAddonSign(equippedSign);
        long signCdEnd = com.merlinkitsune.astral_dice.item.sign.BaseSignItem.isSignActiveLocked(player)
                ? 0L : ModAttachments.getSignActiveCooldownEnd(player);
        refreshIndicatorRemaining(player, ModEffects.SIGN_COOLDOWN, signEquipped, signCdEnd);
    }

    private static void refreshIndicatorRemaining(Player player,
                                                  net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect,
                                                  boolean equipped, long endTick) {
        long remaining = endTick - player.level().getGameTime();
        MobEffectInstance current = player.getEffect(effect);
        if (!equipped || remaining <= 0) {
            if (current != null) PlayerEffectProtection.removeNow(player, effect);
            return;
        }

        int duration = (int) Math.min(remaining, (long) Integer.MAX_VALUE - 1);
        if (current == null || Math.abs((long) current.getDuration() - duration) > REMAINING_TOLERANCE
                || current.isVisible() || !current.showIcon()) {
            // 原版同级效果合并时无法缩短时长，须先移除重登后可能残留的旧实例。
            if (current != null) PlayerEffectProtection.removeNow(player, effect);
            player.addEffect(new MobEffectInstance(effect, duration, 0, false, false, true));
        }
    }

    /**
     * 把「历史常驻写法」的残留实例归一为原版无限时长。
     *
     * <p><b>为什么需要这一步</b>:1.3.4 起本模组所有「常驻效果」一律改用原版
     * {@code MobEffectInstance.INFINITE_DURATION}({@code -1}) 表达无限,但那次只改了
     * <b>施加点</b> —— 更早版本写进玩家存档的实例仍是 {@code Integer.MAX_VALUE} 的<b>递减产物</b>
     * (实测存档 {@code astral_dice:charge Duration=2147482289}) ⇒ 物品栏效果面板会显示
     * {@code 29826:08:34} 而不是 {@code ∞}。这些实例不会被任何既有路径修正:
     * <ul>
     *   <li>{@code EffectTimerGuard.record()} 对 {@code >= INFINITE_THRESHOLD} 的值直接
     *       {@code return}(视为永续、不登记) ⇒ 守卫永远不会注意到它;</li>
     *   <li>{@code EffectTimerGuard.tick()} 只遍历**已登记**的有限时长条目,且重施加一律写有限值;</li>
     *   <li>各效果的施加点只在玩家「重新获得 / 消耗 / 切换装备」时才走到,残留可无限期留存。</li>
     * </ul>
     *
     * <p><b>判据刻意只用「超长阈值」而不用效果清单</b>:本模组合法的有限时长最大 24000 tick
     * ({@code RenShieldManager} 的护盾 / 抗性刷新窗口;其余一律 ≤ 3600),
     * 与阈值 {@code Integer.MAX_VALUE / 2}(约 1.07e9)相差
     * 约 4.6 个数量级 ⇒ 不会误伤任何设计上的倒计时;而历史常驻值恰在阈值之上。
     * 双态效果({@code zhao_blessing} / {@code teru_descent} 的「已启动」态 2400 tick)同样
     * 远低于阈值、不受影响。再用「效果必须由本模组注册」把原版 / 第三方效果排除在外。
     *
     * <p><b>快照遍历</b>:{@code getActiveEffects()} 返回活跃效果表的<b>实时视图</b>,
     * 边遍历边移除会抛 {@code ConcurrentModificationException} ⇒ 先复制到
     * {@code ArrayList}(与 {@code FightPoisonWithPoisonCardItem} 的既有做法同源)。
     *
     * <p>只改写**时长**,层数 / 环境粒子 / 可见性 / 图标位原样保留,故不影响任何效果语义。
     */
    private static void normalizeLegacyInfiniteDurations(Player player) {
        for (MobEffectInstance instance :
                new java.util.ArrayList<>(player.getActiveEffects())) {
            if (instance.getDuration() < EffectTimerGuard.INFINITE_THRESHOLD) continue;
            net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect = instance.getEffect();
            if (!isModEffect(effect)) continue;
            int amplifier = instance.getAmplifier();
            boolean ambient = instance.isAmbient();
            boolean visible = instance.isVisible();
            boolean showIcon = instance.showIcon();
            ModEffectRemoval.remove(player, effect);
            player.addEffect(new MobEffectInstance(effect, MobEffectInstance.INFINITE_DURATION,
                    amplifier, ambient, visible, showIcon));
        }
    }

    /** 该效果是否由本模组注册(用于把原版 / 第三方效果排除在时长归一之外)。 */
    private static boolean isModEffect(net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect> effect) {
        for (var holder : ModEffects.ALL) {
            if (holder.value() == effect.value()) return true;
        }
        return false;
    }
}
