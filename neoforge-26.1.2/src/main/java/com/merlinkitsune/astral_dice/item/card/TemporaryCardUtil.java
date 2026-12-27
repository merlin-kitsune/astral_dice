package com.merlinkitsune.astral_dice.item.card;

import com.merlinkitsune.astral_dice.apiimpl.ActorAuthority;
import com.merlinkitsune.astral_dice.screen.CardInventoryMenu;
import com.merlinkitsune.astral_dice.combat.RadiusTargets;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.effect.NardisPrivilegeEffect;
import com.merlinkitsune.astral_dice.item.chip.VitaminPillChipItem;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.target.PlayerLikeTargets;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.theillusivec4.curios.api.CuriosApi;

import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import java.util.function.Predicate;

/**
 * 临时牌绑定获得者。物品组件记录临时性，装配到骰子后由 {@link AppliedStone#temporary()} 保存标记。
 * 技能结束时清理物品栏、菜单和装配数据。丢弃与容器写入共享临时牌判据。
 * 发牌走通用发放入口，使获得卡牌的联动照常结算。
 */
public final class TemporaryCardUtil {
    private static final Logger LOGGER = LoggerFactory.getLogger(TemporaryCardUtil.class);

    /** 女王特权的固定发放张数 = {@value #GRANT_BATTLE_COUNT} 战斗牌 + {@value #GRANT_EFFECT_COUNT} 效果牌 */
    public static final int GRANT_COUNT = 3;

    /**
     * 其中**先**发放的战斗牌张数(2026-09-27 用户裁决①)。
     * 池 = {@link RandomCardHandler.CardCategory#BATTLE}(攻击牌 + 防御牌**混合池**,
     * 两张各自独立随机 ⇒ 允许两张都是攻击或都是防御)。
     */
    public static final int GRANT_BATTLE_COUNT = 2;

    /** 战斗牌之后发放的效果牌张数(池 = {@link RandomCardHandler.CardCategory#EFFECT}) */
    public static final int GRANT_EFFECT_COUNT = 1;

    /** 主动技能的最低可用格数门槛(**3**;2026-09-27 用户二次裁决,由当日更早的 2 回调)。
     *  取值与「每次释放固定发 2 张战斗牌 + 1 张效果牌」对齐 ⇒ 门槛通过时空槽必然够发满一整套,
     *  {@link #grantRandom} 的「少发、绝不落地」截断在正常情况下不可达(它只是安全网)。
     *  ⚠️ 沿革:当日经三轮裁决 —— ① 初始 3;② 曾**放宽为 2**,理由是「卡牌可堆叠
     *  ({@code stacksTo(16)})⇒ 同 id 临时牌会并进一格,2 格也收得下 3 张」;③ 该放宽仅短暂生效,
     *  数小时后**回调为 3**(卡牌堆叠一度被取消,上述理由失效);
     *  随后卡牌堆叠**已恢复**({@code stacksTo(16)},见 ModItems),理由重新成立,
     *  但用户裁决**维持 3** —— 因为 3 才能保证任何随机结果下都发满一整套,语义更稳。
     *  改动本常量**必须同步**三线 × 三语的 {@code msg.astral_dice.nardis_inventory_full} 文案。 */
    public static final int MIN_FREE_SLOTS_TO_CAST = 3;

    /** 临时牌同时持有的**上限**(2026-09-27 用户裁决⑦:叠加补给下必须设上限 —— 否则只要在冷却好了
     *  就再放一次,而每次释放都会把有效期重置为 3:00 ⇒ 临时牌永不过期、每 180 秒净增 3 张,无上界)。
     *
     *  <p>两个作用点(缺一不可):
     *  <ol>
     *    <li>**拒绝释放**:{@code NardisSignItem#handleUse} 第 0 步读 {@link #countTemporaryTotal(Player)},
     *        {@code >= MAX_TEMPORARY_CARDS} 即 actionbar 提示 + {@code fail}(**零消耗**);</li>
     *    <li>**发放夹取**:{@link #grantNardisPrivilege(Player)} 按
     *        {@code budget = MAX_TEMPORARY_CARDS − 当前张数} 夹取本轮发放张数
     *        ⇒ 总数**永不超过**本值(即使并发/异常路径绕过第 1 条也不会溢出)。</li>
     *  </ol> */
    public static final int MAX_TEMPORARY_CARDS = 9;

    private TemporaryCardUtil() {
    }

    //  标记读写

    /** 该物品栈是否为临时牌(唯一的物品侧判据;光效/丢弃/容器拦截全部走这里) */
    public static boolean isTemporary(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return false;
        return Boolean.TRUE.equals(stack.get(ModDataComponents.TEMPORARY_CARD.get()));
    }

    /** 打上临时牌标记(幂等) */
    public static void mark(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        stack.set(ModDataComponents.TEMPORARY_CARD.get(), Boolean.TRUE);
    }

    /** 去掉临时牌标记(幂等) */
    public static void unmark(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return;
        stack.remove(ModDataComponents.TEMPORARY_CARD.get());
    }

    /**
     * 「到期刻」缺省值(= 不设限)。
     *
     * <p>旧存档里已经存在的临时牌没有这个戳 ⇒ 按"不设限"处理 —— 它们仍受全部**既有**收口约束
     * (非法位置立即销毁 / 玩家死亡 / 效果结束 ⇒ 整体清空),只是不额外走"到点自毁"。
     * 这是刻意的向后兼容取舍:不给老牌凭空定一个过去时刻,否则重登即被清。
     */
    public static final long NO_EXPIRY = 0L;

    /** 自毁巡查对**地面掉落物**的扫描半径(格):只扫玩家附近,避免做全维度实体查询 */
    private static final double DROP_SWEEP_RADIUS = 16.0D;

    /** 该栈的到期刻(绝对 gameTime;{@link #NO_EXPIRY} = 不设限) */
    public static long expiryOf(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return NO_EXPIRY;
        Long v = stack.get(ModDataComponents.TEMPORARY_CARD_EXPIRES.get());
        return v == null ? NO_EXPIRY : v;
    }

    /** 是否已过到期刻(无戳 = 不过期) */
    public static boolean isExpired(ItemStack stack, long now) {
        long expiry = expiryOf(stack);
        return expiry > NO_EXPIRY && now >= expiry;
    }

    /** 打上临时牌标记,并把到期刻写成 {@code expiresAt}(绝对 gameTime;{@code <= 0} 时只打标记) */
    public static void mark(ItemStack stack, long expiresAt) {
        if (stack == null || stack.isEmpty()) return;
        mark(stack);
        if (expiresAt > NO_EXPIRY) {
            stack.set(ModDataComponents.TEMPORARY_CARD_EXPIRES.get(), expiresAt);
        }
    }

    /** 打上标记,并把到期刻对齐到「现在 + 效果剩余」(效果不在时按满时长兜底),获得者 = 该实体 */
    public static void mark(LivingEntity holder, ItemStack stack) {
        if (holder == null) return;
        mark(holder, stack, holder.getUUID());
    }

    /**
     * 打上标记,到期刻对齐「现在 + 效果剩余」,并写入**指定**获得者。
     */
    public static void mark(LivingEntity holder, ItemStack stack, UUID owner) {
        if (holder == null || stack == null || stack.isEmpty()) return;
        mark(stack, holder.level().getGameTime() + remainingTicks(holder), owner);
    }

    /** 打上标记,并把到期刻与**获得者**一起写下({@code owner == null} ⇒ 清掉获得者 = 无主牌) */
    public static void mark(ItemStack stack, long expiresAt, UUID owner) {
        if (stack == null || stack.isEmpty()) return;
        mark(stack, expiresAt);
        if (owner != null) {
            stack.set(ModDataComponents.TEMPORARY_CARD_OWNER.get(), owner);
        } else {
            stack.remove(ModDataComponents.TEMPORARY_CARD_OWNER.get());
        }
    }

    /** 该临时牌的获得者 UUID({@code null} = 无主:老存档 / 发放时没写) */
    public static UUID ownerOf(ItemStack stack) {
        if (stack == null || stack.isEmpty()) return null;
        return stack.get(ModDataComponents.TEMPORARY_CARD_OWNER.get());
    }

    /** 获得者 UUID 的字符串形态(空串 = 无主;用于 {@link AppliedStone#owner()} 透传) */
    public static String ownerKeyOf(ItemStack stack) {
        UUID owner = ownerOf(stack);
        return owner == null ? "" : owner.toString();
    }

    /** 这张临时牌是否属于该实体(无主牌不属于任何人) */
    public static boolean isOwnedBy(ItemStack stack, LivingEntity holder) {
        if (holder == null) return false;
        UUID owner = ownerOf(stack);
        return owner != null && owner.equals(holder.getUUID());
    }

    /** 是否处于女王特权有效期内 */
    public static boolean hasPrivilege(LivingEntity holder) {
        return holder != null && holder.hasEffect(ModEffects.NARDIS_PRIVILEGE);
    }

    /** 非玩家实体能否使用/装配该卡牌栈（普通卡恒真；临时卡需本人持有、未过期且女王特权仍在） */
    public static boolean isUsableByActor(LivingEntity actor, ItemStack stack) {
        if (!isTemporary(stack)) return true;
        return actor != null && hasPrivilege(actor) && isOwnedBy(stack, actor)
                && !isExpired(stack, actor.level().getGameTime());
    }

    /** 是否**非法持有**:是临时牌,但不是本实体的(他人发放 / 他人经第三方存储转手 / 老存档无主牌)。 */
    public static boolean isIllegalHold(ItemStack stack, LivingEntity holder) {
        return isTemporary(stack) && !isOwnedBy(stack, holder);
    }

    /** 女王特权的剩余 tick;效果不在时返回满时长({@link NardisPrivilegeEffect#DURATION_TICKS}) */
    private static int remainingTicks(LivingEntity holder) {
        MobEffectInstance fx = holder == null ? null : holder.getEffect(ModEffects.NARDIS_PRIVILEGE);
        return fx != null ? Math.max(1, fx.getDuration()) : NardisPrivilegeEffect.DURATION_TICKS;
    }

    /**
     * 把**够得着的**临时牌的到期刻确定性对齐到「现在 + 效果剩余」,返回处理的张数(幂等)。
     *
     * <p><b>为什么需要对齐</b>:到期刻是「发放刻 + 3:00」的绝对时间,而效果时长只在玩家在线时流逝
     * (多人服务器上 `gameTime` 却照走)⇒ 不对齐的话,长时间离线后重登会把仍然有效的牌判成过期。
     * 对齐 = 以**效果实例的剩余时长**为唯一真值重新写戳,与
     * `BaseSignItem#realignLockEndToGateEffect` 是同一手法。
     *
     * <p><b>三个调用点</b>(缺一会出问题):
     * <ol>
     *   <li>发放(`grantRandom` 发牌时已写初值);</li>
     *   <li>**再次释放**(`NardisSignItem#handleUse` 重置效果时长之后)—— 需求「再次释放把有效期重置为
     *       3:00」对**已存在的牌**同样成立,不重写就会让旧牌先于效果到期;</li>
     *   <li>**玩家登录**(`PlayerLifecycleHandler`)—— 抵消离线墙钟漂移。</li>
     * </ol>
     *
     * <p>扫描面 = 当前容器菜单里**允许临时牌**的槽位 + 光标({@link #isPlayerOwnedOrPermissive} 判据);
     * 骰子已装配的牌**不在**此列(它们的临时性在 `AppliedStone` 里、由效果实例直接承载);
     * 非法位置的牌不对齐(交给 {@link #purgeOutOfPlace} 直接销毁)。
     * 只写组件不标脏槽位:该组件不上网,客户端看不到差异,不需要发包。
     */
    public static int realignExpiry(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return 0;
        if (!hasPrivilege(holder)) return 0;        // 无效果 ⇒ 牌马上会被 tick 清掉,不对齐
        long deadline = holder.level().getGameTime() + remainingTicks(holder);
        int touched = 0;
        if (!(holder instanceof Player player)) {
            var handler = PlayerLikeTargets.find(holder);
            Iterable<ItemStack> slots = handler != null ? handler.inventory(holder)
                    : List.of(holder.getMainHandItem(), holder.getOffhandItem());
            for (ItemStack stack : slots) {
                if (isTemporary(stack) && isOwnedBy(stack, holder)) {
                    mark(stack, deadline);
                    touched++;
                }
            }
            if (touched > 0 && handler != null) {
                ActorAuthority.changed(handler, holder);
            }
            return touched;
        }
        try {
            var menu = player.containerMenu;
            if (menu != null) {
                for (Slot slot : menu.slots) {
                    ItemStack stack = slot.getItem();
                    if (!isTemporary(stack) || !isPlayerOwnedOrPermissive(slot)) continue;
                    mark(stack, deadline);
                    touched++;
                }
                ItemStack carried = menu.getCarried();
                if (isTemporary(carried)) {
                    mark(carried, deadline);
                    touched++;
                }
            }
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] 对齐临时牌到期刻失败", t);
        }
        return touched;
    }

    /**
     * **自毁巡查**(2026-09-24 用户裁决「为临时效果牌增加自毁机制」),返回移除张数(幂等)。
     *
     * <h2>为什么需要它(拦截在先、自毁兜底)</h2>
     * 临时牌的语义是「只能存在于玩家物品栏 0..35 / 副手 / 手中 / 本模组卡牌栏 / 骰子已装配」。
     * 槽位面已有两道守卫({@code SlotPlaceGuardMixin} / {@code ContainerMoveGuardMixin})与
     * 1.21.1 的栈级钩子,但**第三方容器的插入路径可以完全绕过槽位校验** ——
     * 最典型的是 AE2 的存储总线(直接写自己的存储实现)与机械动力的物品舱口/仓库(走
     * {@code IItemHandler#insertItem})。已实测:NeoForge 自己的 {@code ItemStackHandler#insertItem}
     * **只**问 {@code isItemValid}(缺省恒真),**不**问 {@code canFitInsideContainerItems}
     * ⇒ 这类容器**无法**用物品钩子拦住(只有 {@code ComponentItemHandler} 会问)。
     * 因此改为:拦不住就**让它自毁** —— 凡在允许位置之外被"看见"一次,立即销毁。
     *
     * <h2>两个巡查面</h2>
     * <ol>
     *   <li><b>当前打开的容器菜单的全部槽位</b>:允许位置({@link #isPlayerOwnedOrPermissive})之外的
     *       临时牌一律销毁 —— 覆盖箱子 / 末影箱 / 潜影盒 / 各类模组界面(玩家一打开就清);
     *       合法位置上的牌则按 {@link #isExpired} 收口(杀掉"存进容器过夜、事后取回"的旧牌);</li>
     *   <li><b>玩家附近({@value #DROP_SWEEP_RADIUS} 格)的地面掉落物</b>:临时牌不得落地 ⇒ 直接
     *       {@code discard}(兜住第三方 {@code player.drop} 与老版本残留)。</li>
     * </ol>
     *
     * <p>⚠️ **明确够不着的场景**:第三方存储内部(AE2 网络里的存储元件 / 未打开的仓库)不会被主动
     * 清空 —— 那里我们既扫不到也不该去扫。后果是它**可能占着对方的一个格子**,但**任何一次取出**
     * (无论落到玩家物品栏、外部槽位还是地面)都会在下一次巡查被销毁 ⇒ "永不消失"不再成立。
     *
     * <p>成本:由调用方每 20 tick 调一次;单次 = 遍历一个菜单的槽位(几十个)+ 一次 AABB 实体查询。
     */
    private static int purgeOutOfPlace(Player player, long now) {
        int removed = 0;
        try {
            var menu = player.containerMenu;
            if (menu != null) {
                for (Slot slot : menu.slots) {
                    if (menu instanceof CardInventoryMenu cards && slot.index < cards.getCardSlots()) continue;
                    if (slot.container == null) continue;         // 无容器槽位无法安全写入,跳过
                    ItemStack stack = slot.getItem();
                    if (!isTemporary(stack)) continue;
                    if (isPlayerOwnedOrPermissive(slot) && !isExpired(stack, now)) continue;
                    removed += stack.getCount();
                    slot.set(ItemStack.EMPTY);                    // Slot#set 内部已 setChanged
                }
                ItemStack carried = menu.getCarried();
                if (isTemporary(carried) && isExpired(carried, now)) {
                    removed += carried.getCount();
                    menu.setCarried(ItemStack.EMPTY);
                }
            }
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] 清理非法位置临时牌失败", t);
        }
        try {
            var level = player.level();
            for (ItemEntity entity : RadiusTargets.find(level, ItemEntity.class, player.position(), DROP_SWEEP_RADIUS, e -> true)) {
                ItemStack stack = entity.getItem();
                if (!isTemporary(stack)) continue;
                removed += stack.getCount();
                entity.discard();
            }
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] 清理地面临时牌失败", t);
        }
        if (removed > 0) {
            LOGGER.debug("[Astral Dice][TemporaryCard] 自毁巡查: player={} removed={}",
                    player.getName().getString(), removed);
        }
        return removed;
    }

    //  物品级覆写判据(普通牌 CardItem 与效果牌 BaseEffectCardItem 共用同一份实现)

    /**
     * 「附魔光效」判据(唯一实现):临时牌常亮,其余原样交回原版判定。
     *
     * <p>牌有**两个根类**:战斗牌 {@link CardItem}(直接 {@code extends Item})与效果牌
     * {@link BaseEffectCardItem}({@code abstract extends Item})—— 两者没有共同父类,
     * 而「接口 default 方法被类方法优先规则压住」⇒ 无法靠接口给 {@code Item#isFoil} 提供默认实现,
     * 只能**每个根类各覆写一次**。覆写体只允许 `return TemporaryCardUtil.glint(stack, super.isFoil(stack));`
     * —— 判据只此一份,不允许在覆写里另写条件(否则会再次出现「普通牌有光效、效果牌没有」的漂移)。
     *
     * @param vanillaGlint 原版判定结果({@code super.isFoil(stack)});原版实现(1.21.1 实测
     *                     {@code Item.java:348} {@code return stack.isEnchanted();})无副作用,
     *                     故允许先行求值
     */
    public static boolean glint(ItemStack stack, boolean vanillaGlint) {
        return isTemporary(stack) || vanillaGlint;
    }

    /**
     * 「能否被收进物品内的容器」判据(唯一实现):临时牌一律拒绝。
     *
     * <p>1.21.1 的容器收下判定有两条路:① 槽位路径走 {@code Slot#mayPlace}(由
     * {@code SlotPlaceGuardMixin} / {@code ContainerMoveGuardMixin} 按 {@link #isPlacementBlocked} 拦);
     * ② **栈级钩子路径**走 {@code IItemStackExtension#canFitInsideContainerItems()} ——
     * 实测 {@code :523-524} → {@code IItemExtension#canFitInsideContainerItems(ItemStack)}
     * {@code :808-809} → **物品类的覆写**。②的调用点有**五处**,全部只看物品类,与槽位无关:
     * <ul>
     *   <li>潜影盒 GUI 槽 {@code ShulkerBoxSlot#mayPlace}(实测 {@code :17}
     *       {@code stack.canFitInsideContainerItems()})—— 它是 {@code Slot#mayPlace} 的**覆写且不调 super**,
     *       槽位 mixin 对它无效;</li>
     *   <li>潜影盒自动化面 {@code ShulkerBoxBlockEntity#canPlaceItemThroughFace}(实测 {@code :238});</li>
     *   <li>收纳袋 {@code BundleItem#overrideStackedOnOther}(实测 {@code :57})与
     *       {@code BundleContents.Mutable#tryInsert}(实测 {@code :144},收纳袋两条插入路径的唯一汇聚点);</li>
     *   <li>NeoForge 组件容器 {@code ComponentItemHandler#isItemValid}(实测 {@code :143})。</li>
     * </ul>
     * ⇒ 这四个入口此前只有 {@link CardItem} 覆写了钩子,效果牌 {@link BaseEffectCardItem} 未覆写
     * ⇒ 临时**效果牌**可从上述路径进入容器并长期留存(永久牌期间不清)。两个根类都覆写后,
     * 全部容器入口与物品类别无关地统一拦在 {@link #isTemporary(ItemStack)} 上。
     *
     * <p>1.20.1 **没有**栈级钩子({@code Item#canFitInsideContainerItems()} 是类型级,实测
     * {@code Item.java:452}),那条线的容器拦截全部由五个 mixin 承担(判据同样是
     * {@link #isTemporary(ItemStack)}),本方法在 1.20.1 不被调用。
     *
     * @param vanillaAllows 原版判定结果({@code super.canFitInsideContainerItems(stack)});
     *                      最终落到 {@code Item#canFitInsideContainerItems()}(实测 {@code :422}
     *                      缺省 {@code return true;})或 {@code BlockItem} 的覆写,均无副作用
     */
    public static boolean fitsInsideContainer(ItemStack stack, boolean vanillaAllows) {
        return !isTemporary(stack) && vanillaAllows;
    }

    //  发放(主动技能与探针共用)

    /**
     * 女王特权主动的发放(2026-09-27 用户裁决①;上限口径见裁决⑦):**先 2 张战斗牌,再 1 张效果牌**
     * (战斗牌优先),返回实际发放张数。
     *
     * <p><b>上限夹取(2026-09-27 用户裁决⑦)</b>:本轮预算
     * {@code budget = MAX_TEMPORARY_CARDS − countTemporaryTotal(player)},实际发放 {@code ≤ budget}
     * ⇒ 与既有临时牌叠加后总数**永不超过 9 张**。例:当前 7 张 ⇒ 最多补 2 张;当前 8 张 ⇒ 最多补 1 张;
     * 当前 ≥ 9 张 ⇒ 一张都不发({@code NardisSignItem#handleUse} 第 0 步已先按同一判据拒绝整次释放)。
     *
     * <p>顺序与"只剩 N 格"的行为(硬约束,两线逐字一致):
     * <ol>
     *   <li>先调 {@link #grantRandom(Player, RandomCardHandler.CardCategory, int)} 发
     *       {@code min(}{@value #GRANT_BATTLE_COUNT}{@code , budget)} 张战斗牌(攻击 + 防御混合池,允许两张同类);</li>
     *   <li>再发 {@code min(}{@value #GRANT_EFFECT_COUNT}{@code , budget − 实际已发战斗牌)} 张效果牌;
     *       ② 的可用格数是**调用时重新统计**的(战斗牌已先占格)⇒ 只剩 1 格时只发 1 张战斗牌、
     *       效果牌因无空格而不发;0 格时一张都不发 —— **绝不落地**。正常情况下这条"少发"路径不可达
     *       ({@code NardisSignItem#handleUse} 第 1 步的安全门已要求空槽 ≥ {@value #MIN_FREE_SLOTS_TO_CAST}),
     *       它只是安全网(2026-09-27 用户裁决⑦第 5 条:保留不删)。</li>
     * </ol>
     *
     * <p>⚠️ 卡牌**可堆叠**({@code stacksTo(16)},见 ModItems —— 2026-09-27 一度取消、同日已恢复)
     * ⇒ 两张战斗牌若随机到**同一张**牌,{@code Inventory#add} 会走合并分支把第二张并进既有堆,
     * 实际占用格数可能少于发放张数(这不影响"发满一整套"的语义)。
     *
     * <p>⚠️ 本方法**不清空**任何既有临时牌(2026-09-27 用户裁决:叠加补给,取消「先清空再发」)。
     */
    public static int grantNardisPrivilege(LivingEntity holder) {
        return grantNardisPrivilege(holder, 0);
    }

    public static int grantNardisPrivilege(LivingEntity holder, int extraBattleCards) {
        if (holder == null || holder.level().isClientSide()) return 0;
        int budget = MAX_TEMPORARY_CARDS - countTemporaryTotal(holder);
        if (budget <= 0) return 0;                    // 已达上限:一张都不发(与 handleUse 的拒绝同一判据)
        int granted = grantRandom(holder, RandomCardHandler.CardCategory.BATTLE,
                Math.min(GRANT_BATTLE_COUNT, budget));
        int effectBudget = Math.min(GRANT_EFFECT_COUNT, Math.max(0, budget - granted));
        granted += grantRandom(holder, RandomCardHandler.CardCategory.EFFECT, effectBudget);
        return granted + grantRandom(holder, RandomCardHandler.CardCategory.BATTLE,
                Math.min(extraBattleCards, budget - granted));
    }

    public static int grantRandom(LivingEntity holder, RandomCardHandler.CardCategory category, int maxCount) {
        if (holder == null || holder.level().isClientSide()) return 0;
        if (maxCount <= 0) return 0;
        int toGrant = Math.min(maxCount, countFreeSlots(holder));
        int granted = 0;
        for (int i = 0; i < toGrant; i++) {
            ItemStack card = RandomCardHandler.randomCard(category);
            if (card.isEmpty()) break;
            // 到期刻初值与获得者 UUID 一起写下(2026-10-27 用户裁决:临时牌只能由获得者持有与使用);
            // 释放流程随后会用 realignExpiry 按效果实际剩余再写一次到期刻(owner 不变)
            mark(card, holder.level().getGameTime()
                    + com.merlinkitsune.astral_dice.effect.NardisPrivilegeEffect.DURATION_TICKS,
                    holder.getUUID());
            if (holder instanceof Player player) {
                VitaminPillChipItem.giveCard(player, card);
                granted++;
            } else if (PlayerLikeTargets.giveCardFrom(null, holder, card)) {
                granted++;
            }
        }
        return granted;
    }

    /** 发放最多 {@code maxCount} 张随机临时牌(池 = {@link RandomCardHandler.CardCategory#ALL}) */
    public static int grantRandom(LivingEntity holder, int maxCount) {
        return grantRandom(holder, RandomCardHandler.CardCategory.ALL, maxCount);
    }

    /** 物品栏可用空槽数;玩家查主物品栏 0..35，注册非玩家生物走 PlayerLikeTargets.freeSlots */
    public static int countFreeSlots(LivingEntity holder) {
        if (holder == null) return 0;
        if (!(holder instanceof Player player)) {
            return PlayerLikeTargets.freeSlots(holder);
        }
        int free = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (stack.isEmpty()) free++;
        }
        return free;
    }

    //  计数(读时现算,不落附件)

    /** 当前实体**身上**带临时标记的卡牌总张数 */
    public static int countTemporary(LivingEntity holder) {
        if (holder == null) return 0;
        if (!(holder instanceof Player player)) {
            var handler = PlayerLikeTargets.find(holder);
            Iterable<ItemStack> slots = handler != null ? handler.inventory(holder)
                    : List.of(holder.getMainHandItem(), holder.getOffhandItem());
            int count = 0;
            for (ItemStack stack : slots) {
                if (isTemporary(stack)) count += stack.getCount();
            }
            return count;
        }
        int count = 0;
        for (ItemStack stack : player.getInventory().getNonEquipmentItems()) {
            if (isTemporary(stack)) count += stack.getCount();
        }
        // 26.1.2 平台差异:副手已并入 EntityEquipment,Inventory#offhand 字段已删 ⇒
        // 改走 Container 索引(Inventory#getItem(int) 在 i >= items.size() 时回落到 EQUIPMENT_SLOT_MAPPING)
        if (isTemporary(player.getInventory().getItem(Inventory.SLOT_OFFHAND))) {
            count += player.getInventory().getItem(Inventory.SLOT_OFFHAND).getCount();
        }
        return count;
    }

    /** 装备中骰子的 {@code weapon_enhancement.appliedStones} 里 {@code temporary()==true} 的卡牌张数 */
    public static int countTemporaryEquipped(LivingEntity holder) {
        if (holder == null) return 0;
        ItemStack dice = findEquippedDice(holder);
        if (dice.isEmpty()) return 0;
        WeaponEnhancement enh = dice.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(),
                WeaponEnhancement.EMPTY);
        int count = 0;
        for (AppliedStone stone : enh.appliedStones()) {
            if (stone != null && stone.temporary()) count++;
        }
        return count;
    }

    /**
     * 当前临时牌**总张数**(上限判据):{@link #countTemporary(LivingEntity)} + {@link #countTemporaryEquipped(LivingEntity)}
     */
    public static int countTemporaryTotal(LivingEntity holder) {
        if (holder == null) return 0;
        return countTemporary(holder) + countTemporaryEquipped(holder);
    }

    /** 玩家当前佩戴的骰子(骰子饰品槽只有 1 个,不存在多骰子) */
    public static ItemStack findEquippedDice(Player player) {
        return findEquippedDice((net.minecraft.world.entity.LivingEntity) player);
    }

    public static ItemStack findEquippedDice(net.minecraft.world.entity.LivingEntity player) {
        if (com.merlinkitsune.astral_dice.item.CompanionEquipment.merged(player))
            return com.merlinkitsune.astral_dice.item.CompanionEquipment.INSTANCE.loadout(player).dice();
        if (player == null) return ItemStack.EMPTY;
        var curios = CuriosApi.getCuriosInventory(player);
        if (curios.isEmpty()) return ItemStack.EMPTY;
        var result = curios.get().findFirstCurio(DiceCurioItem::isDiceItem);
        return result.isPresent() ? result.get().stack() : ItemStack.EMPTY;
    }

    //  容器拦截(两个 mixin 与探针共用的唯一判据)

    /**
     * 放置拦截判据(唯一实现):临时牌 **且** 目标槽不是「玩家自己的槽 / 本模组卡牌栏槽」⇒ 拦截。
     *
     * <p>{@code SlotPlaceGuardMixin}(目标 {@code Slot#mayPlace})与
     * {@code ContainerMoveGuardMixin}(目标 {@code AbstractContainerMenu#moveItemStackTo})都必须调用本方法,
     * **不得**在 mixin 里另写一份判据 —— 探针据此可直接读同一条逻辑。
     *
     * <p>为什么必须两个 mixin:{@code moveItemStackTo} 先尝试「与同类栈合并」,该分支
     * (1.21.1 实测 {@code AbstractContainerMenu.java:637-663})**完全不查 {@code mayPlace}** ⇒ 只改
     * {@code mayPlace} 挡不住「Shift 点击把临时牌并进箱子里的同类栈」。
     */
    public static boolean isPlacementBlocked(ItemStack stack, boolean targetIsPlayerOwnedSlot) {
        return isTemporary(stack) && !targetIsPlayerOwnedSlot;
    }

    /**
     * 该槽是否「临时牌可以进」的槽:玩家自己的物品栏槽,或本模组卡牌栏槽
     * (后者实现 {@link TemporaryCardPermissiveSlot} 标记接口 —— **不要**用
     * {@code instanceof SimpleContainer} 这种过宽判据,那会误放行其它用 {@code SimpleContainer} 的容器)。
     */
    public static boolean isPlayerOwnedOrPermissive(Slot slot) {
        if (slot == null) return false;
        if (slot instanceof TemporaryCardPermissiveSlot) return true;
        return slot.container instanceof net.minecraft.world.entity.player.Inventory;
    }

    /** 槽区间 {@code [startIndex, endIndex)} 是否**全部**为可放临时牌的槽(区间取空/越界时按 startIndex 单点判定) */
    public static boolean isRangePlayerOwnedOrPermissive(List<Slot> slots, int startIndex, int endIndex) {
        if (slots == null) return false;
        int from = Math.max(0, Math.min(startIndex, endIndex));
        int to = Math.min(slots.size(), Math.max(startIndex, endIndex));
        if (to <= from) {
            // 空区间:没有目标槽,不构成"移入其它容器",按放行处理(实际也不会写入任何槽)
            return true;
        }
        for (int i = from; i < to; i++) {
            if (!isPlayerOwnedOrPermissive(slots.get(i))) return false;
        }
        return true;
    }

    //  清理

    /**
     * 清空该玩家的**全部**临时牌(幂等),返回移除的总张数。
     *
     * <p>清理范围(缺一不可):主物品栏 0..35、副手、**骰子
     * {@code weapon_enhancement.appliedStones} 中 {@code temporary()==true} 的项**
     * (过滤后重建 record,并按被移除卡的费用重算 {@code usedCost}/{@code usedDefenseCost},
     * {@code maxCost} 不变;费用口径 = {@code CardRegistry.cost(type, player)},与
     * {@code CardInventoryMenu#saveToDice} 的重算路径同源)。
     *
     * <p>全程 try/catch(Throwable) 只记日志:本方法会被 tick 自检与死亡流程调用,
     * 不允许把异常抛进那些路径。
     */
    public static int purgeAll(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return 0;
        int removed = 0;
        try {
            removed += purgeInventory(holder);
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] 清空物品栏临时牌失败", t);
        }
        try {
            removed += purgeEquipped(holder);
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] 清空骰子装配栏临时牌失败", t);
        }
        if (holder instanceof Player player) {
            try {
                removed += purgeCursor(player);
            } catch (Throwable t) {
                LOGGER.error("[Astral Dice][TemporaryCard] 清空打开的容器/光标临时牌失败", t);
            }
        }
        return removed;
    }

    /** 清理光标上的临时牌，避免关界面时返回物品栏。装配中的牌已由骰子记录清理。 */
    private static int purgeCursor(Player player) {
        var menu = player.containerMenu;
        if (menu == null) return 0;
        ItemStack carried = menu.getCarried();
        if (!isTemporary(carried)) return 0;
        int removed = carried.getCount();
        menu.setCarried(ItemStack.EMPTY);
        return removed;
    }

    // 主物品栏 0..35 + 副手（或注册非玩家生物的可访问栏位）
    private static int purgeInventory(LivingEntity holder) {
        int removed = 0;
        if (!(holder instanceof Player player)) {
            var handler = PlayerLikeTargets.find(holder);
            Iterable<ItemStack> slots = handler != null ? handler.inventory(holder)
                    : List.of(holder.getMainHandItem(), holder.getOffhandItem());
            for (ItemStack stack : slots) {
                if (!isTemporary(stack)) continue;
                removed += stack.getCount();
                stack.setCount(0);
            }
            if (removed > 0 && handler != null) {
                ActorAuthority.changed(handler, holder);
            }
            return removed;
        }
        List<ItemStack> items = player.getInventory().getNonEquipmentItems();
        for (int i = 0; i < items.size(); i++) {
            ItemStack stack = items.get(i);
            if (!isTemporary(stack)) continue;
            removed += stack.getCount();
            player.getInventory().setItem(i, ItemStack.EMPTY);
        }
        // 26.1.2 平台差异:副手字段已删 ⇒ 经 Container 索引读写(SLOT_OFFHAND 落在 EntityEquipment 上)
        ItemStack offhandStack = player.getInventory().getItem(Inventory.SLOT_OFFHAND);
        if (isTemporary(offhandStack)) {
            removed += offhandStack.getCount();
            player.getInventory().setItem(Inventory.SLOT_OFFHAND, ItemStack.EMPTY);
        }
        return removed;
    }

    // 骰子已装配的临时牌:过滤 + 按被移除卡的费用重算 usedCost/usedDefenseCost(maxCost 不变)
    private static int purgeEquipped(LivingEntity holder) {
        return purgeEquippedWhere(holder, stone -> stone.temporary());
    }

    private static int purgeEquippedWhere(LivingEntity holder, Predicate<AppliedStone> match) {
        ItemStack dice = findEquippedDice(holder);
        if (dice.isEmpty()) return 0;
        WeaponEnhancement enh = dice.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(),
                WeaponEnhancement.EMPTY);
        List<AppliedStone> stones = enh.appliedStones();
        if (stones == null || stones.isEmpty()) return 0;
        List<AppliedStone> kept = new ArrayList<>(stones.size());
        int freedAttackCost = 0;
        int freedDefenseCost = 0;
        int removed = 0;
        for (AppliedStone stone : stones) {
            if (stone == null || !match.test(stone)) {
                kept.add(stone);
                continue;
            }
            int cost = CardRegistry.equipmentCost(stone.type(), holder);
            if (CardRegistry.isDefense(stone.type())) {
                freedDefenseCost += cost;
            } else {
                freedAttackCost += cost;
            }
            removed++;
        }
        if (removed <= 0) return 0;
        dice.set(ModDataComponents.WEAPON_ENHANCEMENT.get(), new WeaponEnhancement(
                Math.max(0, enh.usedCost() - freedAttackCost),
                enh.maxCost(),
                Math.max(0, enh.usedDefenseCost() - freedDefenseCost),
                enh.maxDefenseCost(),
                enh.starLevel(),
                kept));
        return removed;
    }

    /** 骰子已装配里的一条记录是否仍属于该实体(非临时牌恒合法;无主 / 他人 ⇒ 非法) */
    public static boolean isLegalStoneOwner(AppliedStone stone, LivingEntity holder) {
        if (stone == null || !stone.temporary()) return true;
        UUID owner = stone.ownerId();
        return owner != null && holder != null && owner.equals(holder.getUUID());
    }

    public static int purgeIllegalEquipped(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return 0;
        try {
            return purgeEquippedWhere(holder, stone -> stone.temporary() && !isLegalStoneOwner(stone, holder));
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] 清空骰子装配栏里非本人临时牌失败", t);
            return 0;
        }
    }

    public static int purgeIllegalHoldings(LivingEntity holder) {
        if (holder == null || holder.level().isClientSide()) return 0;
        int removed = 0;
        if (!(holder instanceof Player player)) {
            long now = holder.level().getGameTime();
            var handler = PlayerLikeTargets.find(holder);
            Iterable<ItemStack> slots = handler != null ? handler.inventory(holder)
                    : List.of(holder.getMainHandItem(), holder.getOffhandItem());
            try {
                for (ItemStack stack : slots) {
                    if (!isIllegalHold(stack, holder) && !(isTemporary(stack) && isExpired(stack, now))) continue;
                    removed += stack.getCount();
                    stack.setCount(0);
                }
                if (removed > 0 && handler != null) {
                    ActorAuthority.changed(handler, holder);
                }
            } catch (Throwable t) {
                LOGGER.error("[Astral Dice][TemporaryCard] 清空非玩家非法临时牌失败", t);
            }
            return removed;
        }
        try {
            List<ItemStack> items = player.getInventory().getNonEquipmentItems();
            for (int i = 0; i < items.size(); i++) {
                ItemStack stack = items.get(i);
                if (!isIllegalHold(stack, player)) continue;
                removed += stack.getCount();
                player.getInventory().setItem(i, ItemStack.EMPTY);
            }
            // 26.1.2 平台差异:Inventory#offhand 字段已删,副手槽并入 EntityEquipment。
            ItemStack offhandStack = player.getInventory().getItem(Inventory.SLOT_OFFHAND);
            if (isIllegalHold(offhandStack, player)) {
                removed += offhandStack.getCount();
                player.getInventory().setItem(Inventory.SLOT_OFFHAND, ItemStack.EMPTY);
            }
            var menu = player.containerMenu;
            if (menu != null) {
                ItemStack carried = menu.getCarried();
                if (isIllegalHold(carried, player)) {
                    removed += carried.getCount();
                    menu.setCarried(ItemStack.EMPTY);
                }
            }
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] 清空非本人持有的临时牌失败", t);
        }
        if (removed > 0) {
            LOGGER.debug("[Astral Dice][TemporaryCard] 清掉非本人临时牌: player={} removed={}",
                    player.getName().getString(), removed);
        }
        return removed;
    }

    /** 非玩家佩戴/更换骰子时立即校验骰子装配栏与随身临时牌（防止他人骰子携带的临时牌残留）。 */
    public static void onEntityDiceEquipped(LivingEntity actor) {
        if (actor == null || actor instanceof Player || actor.level().isClientSide()) return;
        try {
            purgeIllegalEquipped(actor);
            tickEntity(actor);
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] 非玩家佩戴骰子时自检临时牌失败", t);
        }
    }

    /** 非玩家实体级临时牌 tick 自检（由 NardisSignItem / DiceCurioItem 调用） */
    public static void tickEntity(LivingEntity actor) {
        if (actor == null || actor instanceof Player || actor.level().isClientSide()) return;
        try {
            if (actor.tickCount % 20 == 0) {
                purgeIllegalEquipped(actor);
            }
            if (!hasPrivilege(actor)) {
                if (countTemporary(actor) > 0 || countTemporaryEquipped(actor) > 0) {
                    purgeAll(actor);
                }
                return;
            }
            purgeIllegalHoldings(actor);
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] 非玩家临时牌自检失败", t);
        }
    }

    /**
     * 玩家级 tick 自检(**幂等**,由 {@code event/PlayerTickEvents} 在 {@code % 20} 早退**之前**调用)。
     *
     * <p>真值 = 原生效果实例 {@link ModEffects#NARDIS_PRIVILEGE};本方法有**两个**收口条件:
     * <ol>
     *   <li>「玩家身上/骰子里还有临时牌,但该玩家**没有**女王特权效果」⇒ 清空全部临时牌。
     *       效果自然到期、{@code /effect clear} 移除、离线到期后重登、异常残留**都会**走到这一条,
     *       因此不需要在任何其它地方补第二套清理逻辑(死亡路径另有一次显式清理,两者都幂等)。</li>
     *   <li>「牌**不是本人的**(他人发放 / 他人经第三方存储转手 / 老存档无主),但它现在在**本人身上**」
     *       ⇒ 只清这些牌({@link #purgeIllegalHoldings(Player)} / {@link #purgeIllegalEquipped(Player)}),
     *       获得者本人的牌毫发无损(2026-10-27 用户裁决:临时牌只能由获得者持有与使用)。</li>
     * </ol>
     *
     * <p>⚠️ **反向分支已删除**:上一版为配合「冻结(使用中)」态加的
     * 「效果还在、但一张临时牌都没有 ⇒ 立刻移除效果」(连同其"施加当拍"防抖)已全部删除 ——
     * 牌被用光**不再**提前结束效果;效果只由 3:00 自然到期 / 外力移除 / 玩家死亡结束,
     * 届时本方法的第 1 条清空剩余临时牌。
     */
    public static void tick(Player player) {
        if (player == null || player.level().isClientSide()) return;
        try {
            // 自毁巡查(2026-09-24 用户裁决「为临时效果牌增加自毁机制」):临时牌只允许存在于
            // 「玩家物品栏 0..35 / 副手 / 手中 / 本模组卡牌栏 / 骰子已装配」五处 ——
            // 第三方容器(不经槽位校验的插入路径)拦不住,就改成"看见即销毁";另杀过期的旧牌。
            // 成本受控:每 20 tick 一次;下面"无效果 ⇒ 清空"那一条仍需**每 tick** 判定,不动。
            if (player.tickCount % 20 == 0) {
                purgeOutOfPlace(player, player.level().getGameTime());
                // 骰子已装配里的非本人临时牌:装配态不持有物品栈,只能按 AppliedStone#owner 判
                purgeIllegalEquipped(player);
            }
            MobEffectInstance fx = player.getEffect(ModEffects.NARDIS_PRIVILEGE);
            if (fx == null) {
                boolean hasCards = countTemporary(player) > 0 || countTemporaryEquipped(player) > 0;
                if (!hasCards) return;                       // 无效果 + 无牌:无事可做
                int removed = purgeAll(player);
                if (removed > 0) {
                    LOGGER.debug("[Astral Dice][TemporaryCard] 效果已不在,自检清空临时牌: player={} removed={}",
                            player.getName().getString(), removed);
                }
            }
            // 效果还在 ⇒ 只清「非本人持有」的临时牌(他人转手 / 老存档无主牌);
            // 获得者本人的牌一律不动(剩余时长由 EffectTimerGuard 与效果实例本身维持)
            purgeIllegalHoldings(player);
        } catch (Throwable t) {
            LOGGER.error("[Astral Dice][TemporaryCard] tick 自检失败", t);
        }
    }
}
