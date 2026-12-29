package com.merlinkitsune.astral_dice.event;


import com.merlinkitsune.astral_dice.shop.ChipShopMenu;
import com.merlinkitsune.starengine.event.EffectTimerGuard;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem;
import com.merlinkitsune.astral_dice.item.sign.SignActiveLockMachine;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.network.DamageNumberPayload;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.BonnieSignItem;
import com.merlinkitsune.starengine.item.BossEntityUtil;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.card.ExclusiveCardUtil;
import com.merlinkitsune.astral_dice.item.sign.HaiqingSignItem;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.ChargeManager;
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
import net.neoforged.fml.ModList;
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
import vazkii.patchouli.common.item.ItemModBook;
import top.theillusivec4.curios.api.type.inventory.ICurioStacksHandler;
import top.theillusivec4.curios.common.inventory.CurioStacksHandler;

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
import com.merlinkitsune.astral_dice.item.chip.SatelliteChipItem;
import com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem;
import com.merlinkitsune.astral_dice.combat.DiceCombatModifiers;
import com.merlinkitsune.starengine.event.ModEffectRemoval;

@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class PlayerLifecycleHandler {
    // 玩家死亡:移除全部治愈(清零点数并结束"治愈"效果)与骰神赐福效果,防止死亡残留
    // 优先级必须为 LOWEST:保命方(末影骰子/安全气囊)在 NORMAL 取消死亡,
    // 本清理必须晚于它们执行,否则同优先级顺序反转时被救回的玩家仍被按死亡清理(玻璃骰销毁、计数清空)
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerDeathClearEffects(LivingDeathEvent event) {
        net.minecraft.world.entity.LivingEntity dying = event.getEntity();
        if (dying == null || dying.level().isClientSide()) return;
        // 不死图腾等取消死亡:不视为死亡,不执行任何清理
        if (event.isCanceled()) return;
        // 上班族立牌:攻防/移动/必六状态写在立牌物品数据组件上,死亡掉落走 Curios handleDrops(不回调 onUnequip),
        // 对玩家与非玩家同伴统一清零,防止掉落物携带 +4/+4、激活移速或必六状态。
        top.theillusivec4.curios.api.CuriosApi.getCuriosInventory(dying).ifPresent(handler -> {
            var padman = handler.findFirstCurio(
                    s -> s.is(com.merlinkitsune.astral_dice.item.ModItems.PADMAN_SIGN.get()));
            if (padman.isPresent()) {
                padman.get().stack().set(
                        com.merlinkitsune.astral_dice.component.ModDataComponents.PADMAN_ATK_BONUS.get(), 0);
                com.merlinkitsune.astral_dice.item.sign.PadmanSignItem.onWearerDeath(dying, padman.get().stack());
            }
        });
        if (!(dying instanceof Player player)) {
            com.merlinkitsune.astral_dice.party.TokenWallet.unequipCompanion(dying);
            TemporaryCardUtil.purgeAll(dying);
            dying.removeEffect(ModEffects.NARDIS_PRIVILEGE);
            com.merlinkitsune.astral_dice.item.sign.LukaRide.cancel(dying);
            com.merlinkitsune.astral_dice.item.sign.SignChoiceSessions.clear(dying.getUUID());
            return;
        }
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            com.merlinkitsune.astral_dice.item.sign.HiroSignItem.captureDeath(serverPlayer);
        }
        SignActiveLockMachine.onPlayerDeath(player);
        // 充能流派:死亡不丢失充能层数,先暂存等待重生恢复
        ChargeManager.preserveOnDeath(player);
        // 调查员/忍者立牌累计加成:死亡暂存(默认 gamerule 下立牌会因死亡掉落被 Curios 判定"已卸下",
        // 其 clearSignData 会在克隆之前清零这两个键,故必须在此先存下——见 DeathPreservedBonuses)
        com.merlinkitsune.astral_dice.component.DeathPreservedBonuses.preserveOnDeath(player);
        // 完美的树枝:死亡暂存「当前层数 - 1」,重生时按剩余层数恢复
        com.merlinkitsune.astral_dice.item.chip.PerfectBranchChipItem.preserveOnDeath(player);
        // 玻璃骰子死亡惩罚:丢失玻璃骰子本体及其已装备的全部卡牌(同时收缩筹码栏)
        DiceCurioItem.removeGlassDiceOnDeath(player);
        HealingManager.clear(player);
        // 计时器守卫:清空效果结束时刻记录,防止死亡后守卫重新施加效果(有真实副作用:阻止已移除的效果被重新施加)
        EffectTimerGuard.clear(player);
        // 附件类"计数器/状态"不再逐项写默认值(2026-09-15 用户裁决「S4-C6 清理无效项」):
        // copyOnDeath 只复制 rin_pages、komachi_damage_bonus 与 guide_book_given(见 component/ModAttachments),其余附件键
        // 在重生后的**新实体**上一律回默认值;而本清单唯一真正生效的"死亡被取消"路径已由上面的
        // isCanceled() 早退挡住 —— 即"把附件设为 0/false/空串"在真实死亡路径上是空操作(写了也没人读)。
        // 故原清单的 23 个附件键逐项清零(外加 EffectCardPeriod.clearRoundBonuses —— 它同样只是写 4 个
        // 附件默认值)全部删除;下面保留下来的调用都带有附件之外的真实副作用(静态暂存表 / 物品数据 /
        // 移除 MobEffect / 阻止效果被重新施加)。
        player.removeEffect(MobEffects.INVISIBILITY);
        // 死亡移除隐匿，保留个人调查进度。
        player.removeEffect(com.merlinkitsune.astral_dice.effect.ModEffects.CONCEALMENT);
        com.merlinkitsune.astral_dice.effect.ConcealmentEffect.clearAggroBroken(player);
        player.removeEffect(ModEffects.NANCY_LU_HACK);
        player.removeEffect(ModEffects.BLUE_CURSE);
        // 效果牌出牌轮状态(出牌数/冷却/一次性加成/可口糖果/探天卫星/活体书页本周期累计)、忍者与
        // 魔法秘典计数器、骰咒倍率同样无需在此清理:它们都是附件且不在 copyOnDeath 集合内。
        // 效果牌伤害加成(忍者立牌 KomachiDamageBonus/调查员立牌 RinPages)死亡保留,不清除
        // 护法立牌:死亡**保留**"剑气"层数——本处不再主动清 MISAKI_SIGN_STACKS;
        // 层数留在立牌物品的数据组件上,卸下立牌时 {@code MisakiSignItem#clearSignData} 的清零语义保留。
        // 扫地机立牌(jasmine)攻/防加成死亡保留(2026-09-30 裁决);上班族立牌(padman)已于上方对所有死亡实体清零。
        player.removeEffect(ModEffects.DICE_BLESSING);
        player.removeEffect(ModEffects.SIGN_COOLDOWN);
        // 风水师立牌「白泽赐福」(规格 §4.6②):与 DICE_BLESSING **同段**清理 —— 这里保住的是
        // 「移除 MobEffect」+「清零有真实读取方的附件」两类真实副作用(其余非 copyOnDeath 键按上文
        // S4-C6 口径不逐项写默认值):
        //   ① 效果实例本身(可见载体,死亡后不该留在尸体上);
        //   ② 溢出治疗转化的攻击力(有真实读取方 = 骰战攻击修饰器;重登/救回等路径下会残留);
        //   ③ 状态机三键(玩家级 tick 每 tick 读取)。
        // 厄运效果同样移除(其真值"持有张数"不在触发死亡时清空,重登时由 tick 重新镜像)。
        com.merlinkitsune.astral_dice.item.sign.ZhaoSignItem.onOwnerDeathCleanup(player);
        // 教主立牌「降神」(规格 §3.6):与 DICE_BLESSING **同段**清理 —— 本人是降神目标 ⇒ 结束降神
        // (移除效果 + 清目标记录 + 清施法者缓存);本人是施法者 ⇒ 派生值清零。
        // ⚠️ 狐光层数与装备水位是 .copyOnDeath() 键,死亡**保留**(需求:层数跨死亡/重登保留)。
        com.merlinkitsune.astral_dice.item.sign.TeruSignItem.onOwnerDeathCleanup(player);
        player.removeEffect(ModEffects.INVESTIGATION_BONUS);
        player.removeEffect(ModEffects.FATE_GUIDANCE);
        player.removeEffect(ModEffects.FEN_FRENZY);
        player.removeEffect(ModEffects.PAPARA_BITE);
        player.removeEffect(ModEffects.MAGIC_TOME_COUNT);
        // 绿洲女王立牌(nardis)「女王特权」:清空全部临时牌(物品栏 + 副手 + 骰子已装配的)。
        // **时序结论(已实测,不必新增订阅)**:
        //   · 本处理器订阅的是 LivingDeathEvent(优先级 LOWEST,只为晚于"保命方"的取消)——
        //     而该事件在 NeoForge 侧于 **`ServerPlayer#die` 的第一行**抛出
        //     (`CommonHooks.onLivingDeath`,实测 `ServerPlayer.java:687`),**远早于**
        //     `dropAllDeathLoot`(实测 `ServerPlayer.java:725`);事件的全部处理器(含 LOWEST)
        //     都在 `onLivingDeath` 返回之前跑完 ⇒ 挂在这里一定**早于掉落**。
        //   · 因此**不需要**再新增一个默认优先级的 LivingDeathEvent 订阅(那只会是同一事件的第二份重复清理)。
        //   · 死亡路径与玩家级 tick 自检都幂等(见 TemporaryCardUtil#purgeAll / #tick),重复调用无副作用。
        TemporaryCardUtil.purgeAll(player);
        // 效果实例本身也一并移除(状态迁移表「死亡 ⇒ 效果移除 + 清空」):宠物模式/规则保留效果时,
        // 只清牌不清效果会留下「HUD 还在倒计时、牌却没了」的不一致状态。
        player.removeEffect(ModEffects.NARDIS_PRIVILEGE);
    }

    // 死亡重生克隆:恢复"死亡保留"的数据(充能层数 + 调查员/忍者累计加成)。
    // 必须最后执行(priority = LOWEST):附件克隆/复制在此之前完成,否则回写会被随之而来的复制覆盖成 0。
    // PlayerRespawnEvent 侧再兜底一次(暂存表项取走即为空操作,幂等)。
    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void onPlayerCloneRestoreDeathPreserved(
            net.neoforged.neoforge.event.entity.player.PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        com.merlinkitsune.astral_dice.item.sign.PadmanSignItem.copySessionOnClone(
                event.getOriginal(), player, event.isWasDeath());
        com.merlinkitsune.astral_dice.item.sign.AmeSignItem.copyEquipInitOnClone(
                event.getOriginal(), player, event.isWasDeath());
        if (!event.isWasDeath()) return;
        ChargeManager.restoreAfterDeath(player);
        com.merlinkitsune.astral_dice.component.DeathPreservedBonuses.restoreAfterDeath(player);
        com.merlinkitsune.astral_dice.item.chip.PerfectBranchChipItem.restoreAfterDeath(player);
    }

    // 玩家退出/重新登录:清除骰神赐福效果(防止退出后重进仍保留战斗状态)
    @SubscribeEvent
    public static void onPlayerLoggedInClearDiceBlessing(
            net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        ModAttachments.setDefenseCardConsumedThisBlessing(player, false);
        // 临时牌到期刻对齐:效果时长只在玩家在线时流逝,而到期刻是绝对 gameTime
        // (多人服务器离线期间照走)⇒ 重登时按效果剩余重写一次,避免把仍然有效的牌判成过期。
        com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.realignExpiry(player);
        // 计时器守卫:清空效果结束时刻记录,避免重登后守卫重新施加旧效果
        EffectTimerGuard.clear(player);
        ModEffectRemoval.remove(player, ModEffects.DICE_BLESSING);
        // 风水师立牌「白泽赐福」(规格 §4.7):与骰神赐福同口径"不跨会话残留" —— 移除效果实例 + 复位
        // active/prev(防止重登被误判为一次赐福结束)+ 回收溢出治疗转化的攻击力(否则无赐福仍吃加成)。
        com.merlinkitsune.astral_dice.item.sign.ZhaoSignItem.onOwnerRelogin(player);
        // 教主立牌「降神」(规格 A2):目标重登 ⇒ 降神不跨会话残留(与白泽赐福同口径);
        // 施法者重登 ⇒ 降神**保留**,就地重建"我 → 目标"指针与攻击加成镜像缓存(目标记录是唯一真值)。
        com.merlinkitsune.astral_dice.item.sign.TeruSignItem.onOwnerRelogin(player);
        // 筹码栏位对账(筹码栏尺寸完全由骰子修饰符给出):重登后必须按当前佩戴的骰子重算一次。
        // 数据包同步由 CuriosChipMigrationMixin 处理，登录与克隆仍需单独对账。
        DiceCurioItem.refreshChipSlotCount(player);
        // 兜底复位（需求）：重生 / 重新进入时**仍未佩戴骰子** ⇒ 强制恢复无筹码栏的初始状态，
        // 并把占位的筹码退回物品栏。与上面那条防御式对账互补（它绝不缩掉占用中的槽位）。
        DiceCurioItem.enforceNoDiceState(player);
        BaseSignItem.refreshUpgradeAttributes(player, CurioSlotUtil.hasDiceEquipped(player));
        HealingManager.resumeOnLogin(player);
        // 星币钱包余额条:登录时客户端缓存不可信(可能是上次会话残值) ⇒ 无条件重发一次
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            com.merlinkitsune.astral_dice.economy.StarCoinBalanceSync.forceResend(serverPlayer);
        }
        // 首次加入世界赠送《恋的规则书》(开关见 common 配置)
        giveGuideBookOnFirstJoin(player);
        if (player instanceof ServerPlayer serverPlayer) {
            com.merlinkitsune.astral_dice.item.sign.HiroSignItem.onRespawn(serverPlayer);
        }
    }

    // 死亡重生后，为仍装备的治愈筹码回填基础层数。
    @SubscribeEvent
    public static void onPlayerRespawn(
            net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerRespawnEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        BaseSignItem.refreshUpgradeAttributes(player, CurioSlotUtil.hasDiceEquipped(player));
        if (!event.isEndConquered()) HealingManager.replenishAfterDeath(player);
        // 充能流派:死亡不丢失充能层数,重生后恢复
        ChargeManager.restoreAfterDeath(player);
        // 调查员/忍者立牌累计加成:重生后再兜底恢复(克隆已恢复过则此处空操作)
        com.merlinkitsune.astral_dice.component.DeathPreservedBonuses.restoreAfterDeath(player);
        com.merlinkitsune.astral_dice.item.chip.PerfectBranchChipItem.restoreAfterDeath(player);
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            com.merlinkitsune.astral_dice.item.sign.HiroSignItem.restoreMark(serverPlayer);
            if (!event.isEndConquered()) com.merlinkitsune.astral_dice.item.sign.HiroSignItem.onRespawn(serverPlayer);
        }
    }

    @SubscribeEvent
    public static void onPlayerChangedDimensionRefreshCombatPower(PlayerEvent.PlayerChangedDimensionEvent event) {
        if (event.getEntity() instanceof ServerPlayer player) {
            // 客户端切换维度时会重建玩家，下一次 tick 刷新需要重发相同的数值。
            ModAttachments.resetCombatPowerSnapshot(player);
        }
    }

    // 复活/换维度克隆:Curios 在 playerClone 里把旧档案交给新实体(保留筹码栏的永久修饰符),
    // 此处再按当前骰子对账一次,覆盖「克隆期间骰子槽瞬时为空」等状态。
    // 立牌玩家级状态迁移(2026-10-19 B2):旧 10 个 sign_* 附件键 → sign_state 复合键。
    // 优先级 HIGHEST:其余登录处理器(白泽赐福 / 降神 / 治愈 / 冷却相关)可能读立牌冷却,
    // 迁移必须在它们之前落盘。幂等由 ModAttachments#migrateSignStateFromLegacy 保证
    // (sign_state 非默认即早退,重复登录不会用旧值覆盖新值)。
    @SubscribeEvent(priority = EventPriority.HIGHEST)
    public static void onPlayerLoggedInMigrateSignState(
            net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        ModAttachments.migrateSignStateFromLegacy(player);
        SignActiveLockMachine.clearLegacyMamushiLock(player);
        ModAttachments.clearLegacySignLockInterruption(player);
        NancyLuSignItem.restoreSavedInvisibility(player);
    }

    // 筹码栏位对账:登录 / 数据包同步 / 复活克隆后按当前佩戴的骰子重算尺寸。
    // 背景:Curios 的 onEquip 第 2 参是 prevStack(普通装备时为空栈),旧实现把它当骰子 ⇒ 目标恒为 0,
    // 「装备即加筹码栏」整条路径是空操作,只能靠 curioTick 每 20 tick 兜底;而尺寸是存档里的修饰符,
    // 一旦漂移(/curios reset 清掉修饰符、同步包丢失、旧存档残值)不会自愈,故必须主动对账。
    @SubscribeEvent
    public static void onPlayerLoggedInRefreshChipSlots(PlayerEvent.PlayerLoggedInEvent event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        DiceCurioItem.refreshChipSlotCount(player);
        // 兜底复位（需求）：重生 / 重新进入时**仍未佩戴骰子** ⇒ 强制恢复无筹码栏的初始状态，
        // 并把占位的筹码退回物品栏。与上面那条防御式对账互补（它绝不缩掉占用中的槽位）。
        DiceCurioItem.enforceNoDiceState(player);
        // 临时牌到期刻对齐:效果时长只在玩家在线时流逝,而到期刻是绝对 gameTime
        // (多人服务器离线期间照走)⇒ 重登时按效果剩余重写一次,避免把仍然有效的牌判成过期。
        com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.realignExpiry(player);
        // 星币钱包余额条:登录时客户端缓存不可信(可能是上次会话残值) ⇒ 无条件重发一次
        if (player instanceof net.minecraft.server.level.ServerPlayer serverPlayer) {
            com.merlinkitsune.astral_dice.economy.StarCoinBalanceSync.forceResend(serverPlayer);
        }
    }

    // 数据包同步(进入世界 / 数据包重载):Curios 自己的处理器在 NORMAL 重建/同步栏位,
    // 这里用 LOWEST 保证晚于它执行,看到的是同步完成后的最终状态。
    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onDatapackSyncRefreshChipSlots(
            net.neoforged.neoforge.event.OnDatapackSyncEvent event) {
        if (event.getPlayer() != null) {
            com.merlinkitsune.astral_dice.research.PackResearch.sync(event.getPlayer());
            DiceCurioItem.refreshChipSlotCount(event.getPlayer());
            return;
        }
        for (ServerPlayer player : event.getPlayerList().getPlayers()) {
            com.merlinkitsune.astral_dice.research.PackResearch.sync(player);
            DiceCurioItem.refreshChipSlotCount(player);
            if (player.containerMenu instanceof ChipShopMenu menu) menu.refreshResearch();
        }
    }

    @SubscribeEvent(priority = EventPriority.LOWEST)
    public static void onPlayerCloneRefreshChipSlots(PlayerEvent.Clone event) {
        if (!(event.getEntity() instanceof Player player)) return;
        if (player.level().isClientSide()) return;
        if (player instanceof ServerPlayer server) com.merlinkitsune.astral_dice.research.PackResearch.sync(server);
        // Curios can copy an empty, base-size-zero chip handler without enabling its updates.
        var chip = CuriosApi.getCuriosInventory(player)
                .flatMap(inventory -> inventory.getStacksHandler("chip")).orElse(null);
        if (chip instanceof CurioStacksHandler handler) {
            handler.setDataLoaded();
        }
        DiceCurioItem.refreshChipSlotCount(player);
        // 兜底复位（需求）：重生 / 重新进入时**仍未佩戴骰子** ⇒ 强制恢复无筹码栏的初始状态，
        // 并把占位的筹码退回物品栏。与上面那条防御式对账互补（它绝不缩掉占用中的槽位）。
        DiceCurioItem.enforceNoDiceState(player);
        if (!event.isWasDeath() && BaseSignItem.refreshUpgradeAttributes(player)) {
            float health = Math.min(event.getOriginal().getHealth(), player.getMaxHealth());
            if (health > player.getHealth()) player.setHealth(health);
        }
    }

    // 首次加入世界:若配置开启且玩家尚未领过,赠送《恋的规则书》(每个玩家在每个世界只发一次)
    private static void giveGuideBookOnFirstJoin(Player player) {
        if (!GameplayConstants.GIVE_GUIDE_BOOK_ON_FIRST_JOIN) return;
        if (ModAttachments.isGuideBookGiven(player)) return;
        if (!ModList.get().isLoaded("patchouli")) return;
        ItemStack book = ItemModBook.forBook(Identifier.fromNamespaceAndPath(AstralDiceMod.MODID, "astral_guide")).create();
        if (!player.getInventory().add(book)) {
            player.drop(book, false);
        }
        ModAttachments.setGuideBookGiven(player, true);
    }

    @SubscribeEvent
    public static void flushPackSettings(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        com.merlinkitsune.astral_dice.apiimpl.PackService.flush(event.getServer());
    }
}
