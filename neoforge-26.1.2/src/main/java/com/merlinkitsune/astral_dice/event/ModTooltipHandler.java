package com.merlinkitsune.astral_dice.event;

import com.merlinkitsune.astral_dice.item.sign.HiroSignItem;
import com.merlinkitsune.astral_dice.item.sign.LukaRide;
import com.merlinkitsune.astral_dice.item.sign.LukaSkill;
import com.merlinkitsune.astral_dice.item.sign.EmaSignItem;

import com.merlinkitsune.astral_dice.effect.WeaknessRevealEffect;
import com.merlinkitsune.astral_dice.item.sign.SignEquipCheck;
import com.merlinkitsune.astral_dice.combat.DamageCardFxScheduler;
import com.merlinkitsune.astral_dice.combat.LivingPageImpact;
import com.merlinkitsune.astral_dice.item.card.LivingPageItem;
import com.merlinkitsune.astral_dice.combat.OrbitalBombardmentManager;
import com.merlinkitsune.astral_dice.effect.HannaFloatEffect;
import com.merlinkitsune.astral_dice.entity.RepulsionEntity;
import com.merlinkitsune.astral_dice.entity.SykeTentacleEntity;
import com.merlinkitsune.astral_dice.item.RenShieldManager;
import com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil;
import com.merlinkitsune.astral_dice.item.sign.AlSignItem;
import com.merlinkitsune.astral_dice.item.sign.AlanaSignItem;
import com.merlinkitsune.astral_dice.item.sign.AmeSignItem;
import com.merlinkitsune.astral_dice.item.sign.AiSignText;
import com.merlinkitsune.astral_dice.item.sign.DragonSkill;
import com.merlinkitsune.astral_dice.item.sign.MamushiSignItem;
import com.merlinkitsune.astral_dice.item.sign.MimiSignItem;
import com.merlinkitsune.astral_dice.item.sign.PandamanSignItem;
import com.merlinkitsune.astral_dice.item.sign.PandamanSkill;
import com.merlinkitsune.astral_dice.item.sign.SherrySignItem;
import com.merlinkitsune.astral_dice.item.sign.SignSkillUpgrade;
import com.merlinkitsune.astral_dice.item.sign.TeruSignItem;
import com.merlinkitsune.astral_dice.shop.AddonChipRegistry;
import com.merlinkitsune.astral_dice.shop.CardShopCatalog;
import com.merlinkitsune.starengine.api.astral.chip.ChipEquipScope;
import com.merlinkitsune.astral_dice.item.sign.SignLevelUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignPotentialUpgrade;
import com.merlinkitsune.astral_dice.item.sign.SignTooltip;
import com.merlinkitsune.starengine.api.astral.AstralDiceApi;
import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.component.AppliedStone;
import com.merlinkitsune.astral_dice.component.AstralGameplayConstants;
import com.merlinkitsune.starengine.component.GameplayConstants;
import com.merlinkitsune.astral_dice.component.ModAttachments;
import com.merlinkitsune.astral_dice.component.ModDataComponents;
import com.merlinkitsune.astral_dice.component.WeaponEnhancement;
import com.merlinkitsune.astral_dice.network.DamageNumberPayload;
import com.merlinkitsune.astral_dice.effect.ModEffects;
import com.merlinkitsune.astral_dice.item.sign.BaseSignItem;
import com.merlinkitsune.astral_dice.item.sign.BonnieSignItem;
import com.merlinkitsune.starengine.item.BossEntityUtil;
import com.merlinkitsune.astral_dice.item.ChargeManager;
import com.merlinkitsune.astral_dice.item.CurioSlotUtil;
import com.merlinkitsune.astral_dice.item.dice.DiceCurioItem;
import com.merlinkitsune.astral_dice.item.card.ExclusiveCardUtil;
import com.merlinkitsune.astral_dice.item.sign.HaiqingSignItem;
import com.merlinkitsune.astral_dice.item.HealingManager;
import com.merlinkitsune.astral_dice.item.InvestigationEventUtil;
import com.merlinkitsune.astral_dice.item.MarkManager;
import com.merlinkitsune.astral_dice.item.StarLightManager;
import com.merlinkitsune.astral_dice.item.sign.MisakiSkill;
import com.merlinkitsune.astral_dice.item.sign.MisakiSignItem;
import com.merlinkitsune.astral_dice.item.sign.SouriSignManager;
import com.merlinkitsune.astral_dice.item.sign.Z3000SignItem;
import com.merlinkitsune.astral_dice.item.ModItems;
import com.merlinkitsune.astral_dice.item.RepulsionItem;
import com.merlinkitsune.astral_dice.item.card.ExclusiveCardUtil;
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
import com.merlinkitsune.astral_dice.client.SignAttributeTooltip;
import com.merlinkitsune.astral_dice.combat.CardRegistry;
import com.merlinkitsune.astral_dice.item.dice.DiceLoadoutAccess;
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

/**
 * 物品 tooltip 统一染色规则（权威副本；可读版见 docs/tooltip-color-rules.md）。
 *
 * <p>基调：普通文本用灰 {@code §7}；行级 {@code withStyle(...)} 可为整行指定语义底色（标题金、负面行红、
 * 骰子词条各行语义色），与行内规则并行、互不覆盖。颜色即语义 —— 黄只出现在数值上，蓝只出现在时间上。
 *
 * <p><b>规则 0（回落码 = 本行底色码）</b>：行内高亮值结束后，必须用「本行底色」的色码回落，禁止用
 * {@code §r}。tooltip 每一行都经 {@code Tooltip.splitTooltip -> Font.split(component, 170)} 渲染，其
 * defaultStyle 传的是 {@code Style.EMPTY}（{@code Font.java:328} → {@code StringSplitter.java:259} →
 * {@code StringDecomposer.java:114}），因此 {@code §r} 复位为「无颜色 = 白」、{@code §7} 复位为灰，两者都
 * 不等于本行底色。底色码：灰 {@code §7}、金 {@code §6}、粉 {@code §d}、青 {@code §b}、蓝 {@code §9}、
 * 红 {@code §c}、绿 {@code §a}、深绿 {@code §2}、黄 {@code §e}、白 {@code §f}（如金底 {@code 冷却 §95:00§6）}、
 * 粉底 {@code 瞬移到 §e16§d 格内}）。值串末尾无后续文本的回落码不影响显示，保持原样即可。
 *
 * <p><b>规则 1</b>：增益用绿色 {@code §a}，代价用红色 {@code §c}，符号、数值与百分号同色。普通数值仍用黄色 {@code §e}。
 * 区间分隔符和公式里的加减号沿用原色。
 *
 * <p><b>规则 2（无名称的限时增益）</b>：说明获得的加成，再写持续时间。满 10 秒用 {@code M:SS}，
 * 不足 10 秒用本地化的秒数。时间用 {@code §9}，兑换比例等非时间数值沿用规则 1。
 *
 * <p><b>规则 3（有名称的状态效果）</b>：{@code §9效果名 (M:SS)§7}，名称和时长整段蓝色。
 * 瞬时效果、无固定时限的状态以及只引用效果名时，只给效果名着色。
 *
 * <p><b>规则 4（含 {@code %} 的文案必须走 {@code tt(...)}）</b>：{@code Component.translatable} 会经
 * {@code TranslatableContents.decomposeTemplate}（{@code TranslatableContents.java:124-171}）把 {@code %%}
 * 拆成独立的无样式 {@code TEXT_PERCENT} 片段，落在高亮区内的 {@code %} 会掉成行底色（灰）；
 * {@link #translationString(String, Object...)} 先用 {@code String.format} 把 {@code %%} 收成 {@code %}，
 * 再整体放进 {@code Component.literal}，颜色才不会丢。故凡 lang 值内含 {@code %%} 的行必须用
 * {@code tt(...)}，不得直接用 {@code Component.translatable(...)}。
 *
 * <p><b>规则 5（标点与留空）</b>：专有名直接书写。正文中的数量用阿拉伯数字，数值和相邻汉字之间留空格。
 * 时长后缀使用半角括号，括号前留一个空格
 * （{@code 攻击力 §a+2§7 (§92:00§7)}、{@code 缓慢 II (0:30)}），禁止 {@code （§92:00§7）} 与
 * {@code (§92:00§7)}；自然语言夹注仍用本语言全角括号（{@code （每人一次）}）；罗马数字等级与中日文名之间留
 * 空格（{@code 缓慢 II} / {@code 移動速度上昇 II}）；续行符号 {@code §7- } 由 {@link #addSignLines} 渲染，
 * lang 值里不得自带 {@code -} 或 {@code •}，也不要用行首两空格做缩进。
 * <p><b>例外（优先级：例外 &gt; 规则 3 &gt; 规则 2 &gt; 规则 1）</b>：
 * <ol>
 *   <li>警示行保持红色，行内数值仍按规则 1 染色；有名称的状态（包括负面状态）按规则 3 染蓝；</li>
 *   <li>行级 {@code withStyle(...)} 语义色不作为改写对象，行内数值/时间照常着色；</li>
 *   <li>行内回落码一律按规则 0 处理（{@code §r} / {@code §7} 都不是「恢复本行底色」）；仅值串末尾、
 *       后面没有任何文本（含 {@code \n} 之后的文本）的回落码不做规范化；</li>
 *   <li>{@code §f} 用于立牌的按键提示行；按键名使用独立黄色组件。立牌状态行的剩余时间沿用整行红色；</li>
 *   <li>列表序号（{@code 1.}）与标签序号（{@code 第一诅咒} / {@code Curse 1} / {@code T4}）不染色；</li>
 *   <li>连接词性质的 {@code +}（如 {@code §a+3§7 + §9黑暗 (0:03)§7} 中间那个）保持灰色。</li>
 * </ol>
 *
 * <p>自检（全部退出码 0 才算通过）：{@code python tools/check_lang_sync.py}（语言 / 手册一致性）、
 * {@code python tools/verify_tooltip_format.py}（规则 5 标点与留空）、
 * {@code python -B scripts/audit/tooltip_color_audit.py --root .}（规则 0–4 染色）。
 */
@EventBusSubscriber(modid = com.merlinkitsune.astral_dice.AstralDiceMod.MODID)
public class ModTooltipHandler {
    // 主动技能标题(金色,含技能名;技能名取自 lang 键,禁止硬编码中文)
    private static void addSignActiveTitle(List<Component> tooltip, String skillKey) {
        tooltip.add(tt("tooltip.astral_dice.sign.active_title", translationString(skillKey))
                .withStyle(ChatFormatting.GOLD));
    }

    // 被动技能标题(金色,含技能名;技能名取自 lang 键)
    private static void addSignPassiveTitle(List<Component> tooltip, String skillKey) {
        tooltip.add(Component.empty());
        tooltip.add(tt("tooltip.astral_dice.sign.passive_title", translationString(skillKey))
                .withStyle(ChatFormatting.GOLD));
    }

    // 备注区多行内容(紫色;无列表符号;无缩进;行内 § 码可覆盖,时间保持黄色)
    // 行内原有的 §7 会重置为灰色,这里统一替换为 §d,使未单独着色的文本保持备注区粉色。
    private static void addSignNoteLines(List<Component> tooltip, String langKey, Object... args) {
        String text = translationString(langKey, args);
        for (String line : text.split("\n")) {
            if (line.isBlank()) continue;
            tooltip.add(Component.literal("§d" + line.trim().replace("§7", "§d")));
        }
    }

    // 效果牌(卡牌)tooltip 多行文本:lang 值内嵌 "\n" 时逐行拆分添加(基础色灰)。
    // ⚠️ **为什么必须拆**:原版仅在「需要折行」时才走 Font.split —— ClientHooks#gatherTooltipComponentsFromElements
    // (Forge 侧 ForgeHooksClient)的 needsWrap 分支;不需要折行时直接把**整个 Component** 交给
    // ClientTextTooltip,而它 getHeight() 恒为 10、renderText 走 Font#drawInBatch
    // ⇒ 组件里的 LF 没有字形,会被渲染成**方块占位符**(且是否出现取决于屏幕宽度/鼠标位置,看着像伪随机)。
    // 故凡 lang 值含 LF 的键都必须在此拆行添加。同型 helper:addChipLines / addSignLines。
    private static void addCardLines(List<Component> tooltip, String langKey, Object... args) {
        String text = translationString(langKey, args);
        for (String line : text.split("\n")) {
            tooltip.add(line.isEmpty() ? Component.empty()
                    : Component.literal(line).withStyle(ChatFormatting.GRAY));
        }
    }

    // 读取 lang key 的多行描述,逐行添加(前缀灰色;行内 § 码着色重点)
    // 约定:lang 中每行以 "\n" 分隔;以两个空格开头的行视为子项(带 "- " 符号),其余为普通项(无符号)。
    // 渲染:无缩进;子项加 "§7- " 前缀。
    private static void addSignLines(List<Component> tooltip, String langKey, Object... args) {
        String text = translationString(langKey, args);
        for (String line : text.split("\n")) {
            if (line.isBlank()) continue;
            if (line.startsWith("  ")) {
                // 子项:带符号(前缀灰色,行内 § 码覆盖)
                tooltip.add(Component.literal("§7- " + line.trim()));
            } else {
                // 普通项:无符号
                tooltip.add(Component.literal("§7" + line));
            }
        }
    }

    // 立牌自身计数器(金色数值,其余灰色)
    private static void addSignCounter(List<Component> tooltip, String langKey, Object... args) {
        tooltip.add(Component.empty());
        tooltip.add(tt(langKey, args).withStyle(ChatFormatting.GRAY));
    }

    /**
     * 立牌计数器（**不带**前置空行）。
     * 骇客立牌(nancy_lu)的「攻击力/防御力」计数器要**紧贴被动描述**，
     * 不留空行；其余立牌仍走 {@link #addSignCounter}（自带前置空行）。
     */
    private static void addSignCounterInline(List<Component> tooltip, String langKey, Object... args) {
        tooltip.add(tt(langKey, args).withStyle(ChatFormatting.GRAY));
    }

    // 筹码 tooltip 多行文本:lang 值内嵌 "\n" 时逐行拆分添加,避免换行符被渲染成占位方块。
    // 空白行保留为空行;行内 § 码着色保留;基础色按 style 参数。
    private static void addChipLines(List<Component> tooltip, String langKey, ChatFormatting style,
                                     Object... args) {
        String text = translationString(langKey, args);
        for (String line : text.split("\n")) {
            if (line.isEmpty()) {
                tooltip.add(Component.empty());
            } else {
                tooltip.add(Component.literal(line).withStyle(style));
            }
        }
    }

    // 治愈类 tooltip 统一显示当前治愈点/上限
    private static void addHealingPointsCounter(List<Component> tooltip, Player p) {
        if (p == null) return;
        addSignCounter(tooltip, "tooltip.astral_dice.healing_points",
                HealingManager.getPoints(p), HealingManager.getCap(p));
    }

    // 充能类筹码 tooltip 统一显示当前充能/上限(5 个充能筹码全部调用)
    private static void addChargeCounter(List<Component> tooltip, Player p) {
        if (p == null) return;
        addSignCounter(tooltip, "tooltip.astral_dice.chip.charge",
                ChargeManager.getStacks(p), AstralGameplayConstants.CHARGE_MAX_STACKS);
    }

    // 翻译文本修正:将 %% 转义为普通 % 后放入 Component.literal,
    // 避免 Minecraft 将 %% 拆成无样式片段导致 % 号丢失颜色。
    // 另外把“非法 %”就地安全化:lang 里漏写转义的字面 %(如 "§e50%§7")会让 String.format 抛
    // UnknownFormatConversionException,而 tooltip 事件链上无人接这个异常 ⇒ **客户端直接崩溃**
    // (2026-09-21 教主立牌 `tooltip.astral_dice.sign.teru_active` 实例,见 crash-2026-09-21_15.12.05)。
    // 这里先把所有不构成合法转换的 % 转义成 %%,任何文案笔误或第三方资源包改坏 lang 都只会显示成
    // 字面 %(与 tools/check_lang_sync.py 的“应写 %%”口径一致),不再崩游戏。
    private static String translationString(String key, Object... args) {
        String raw = net.minecraft.locale.Language.getInstance().getOrDefault(key, key);
        return String.format(escapeStrayPercents(raw), args);
    }

    // 合法转换 = %[sdbfxoeg] 或 %<数字>$[sdbfxoeg](与 tools/check_lang_sync.py 的白名单**逐字一致**)。
    // ⚠️ 这是**刻意收窄**的集合:本仓语料只用 %s(少数 %d),故不支持 Java Formatter 的完整语法 ——
    //    `%-5s` / `%02d` / `%.2f` / `%S` / `%n` / `%tY` 等合法写法会被当成字面 % 转义(渲染成原文而非格式化)。
    //    要引入这类写法,必须**同时**扩这里的 VALID_PERCENT 与 tools/check_lang_sync.py 的扫描口径,
    //    否则闸门会把它判为「未转义字面百分号」。
    private static final java.util.regex.Pattern VALID_PERCENT =
            java.util.regex.Pattern.compile("%(?:%|\\d+\\$[sdbfxoeg]|[sdbfxoeg])");

    private static String escapeStrayPercents(String text) {
        if (text == null || text.indexOf('%') < 0) {
            return text;
        }
        StringBuilder sb = new StringBuilder(text.length() + 8);
        java.util.regex.Matcher m = VALID_PERCENT.matcher(text);
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c != '%') {
                sb.append(c);
                i++;
                continue;
            }
            m.region(i, text.length());
            if (m.lookingAt()) {
                sb.append(m.group());
                i = m.end();
            } else {
                sb.append("%%");
                i++;
            }
        }
        return sb.toString();
    }

    private static net.minecraft.network.chat.MutableComponent tt(String key, Object... args) {
        return Component.literal(translationString(key, args));
    }

    // 飞星共享冷却提示(红色):紫色飞星 / 金色飞星共用一份冷却(计时器不建效果,只在 tooltip 显示)
    private static void addShootingStarCooldown(List<Component> tooltip, Player p) {
        if (p == null) return;
        long cdEnd = ModAttachments.getShootingStarCooldownEnd(p);
        int remainingTicks = cdEnd > 0 ? (int) (cdEnd - p.level().getGameTime()) : 0;
        if (remainingTicks > 0) {
            tooltip.add(tt("tooltip.astral_dice.chip.shooting_star_cooldown", remainingTicks / 20)
                    .withStyle(ChatFormatting.RED));
        }
    }

    // 秒数 → 立牌 tooltip 时间格式(蓝):§9MM:SS§7(如 60 → §91:00§7)
    private static String formatSignTime(int seconds) {
        return String.format("§9%d:%02d§7", seconds / 60, seconds % 60);
    }

    // 秒数 → 纯 M:SS 文本(不含染色码,由所在组件的样式着色;如 60 → 1:00)
    private static String formatMmSs(int seconds) {
        return String.format(java.util.Locale.ROOT, "%d:%02d", seconds / 60, seconds % 60);
    }

    // 立牌主动技能按键显示名(客户端取实际映射，服务端回退 "J")
    //
    // 取值必须经 client/ClientKeyNames —— 本类双端都会加载,若在这里直接引用
    // KeyBindingSetup.ACTIVATE_SIGN_KEY,该字段的声明类型 net.minecraft.client.KeyMapping
    // 就会进本类的常量池;而 dist 判断是运行期的,挡得住执行、挡不住符号解析
    // (getstatic 的字段类型须在方法被调用时解析,catch 不包住解析)。
    // 收进 client 包后,本类字节码里不再出现任何客户端类型。
    private static String signKeyName() {
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
            return com.merlinkitsune.astral_dice.client.ClientKeyNames.activateSignKey();
        }
        return "J";
    }

    // 卡牌栏按键显示名(客户端取实际映射,服务端/异常回退 "H")
    private static String cardInventoryKeyName() {
        if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT) {
            String name = com.merlinkitsune.astral_dice.client.ClientKeyNames.cardInventoryKeyName();
            if (name != null) {
                return name;
            }
        }
        return "H";
    }

    // 效果牌 tooltip:当前出牌周期出牌数(current/max)
    private static void addEffectCardPlayCountTooltip(List<Component> tooltip, Player p) {
        if (p == null) {
            tooltip.add(tt("tooltip.astral_dice.card.play_count", "?", "?")
                    .withStyle(ChatFormatting.GRAY));
        } else {
            tooltip.add(tt("tooltip.astral_dice.card.play_count",
                            EffectCardPeriod.getPlayCount(p), EffectCardPeriod.getMaxAllowed(p))
                    .withStyle(ChatFormatting.GRAY));
        }
    }

    @SubscribeEvent(priority = net.neoforged.bus.api.EventPriority.LOWEST)
    public static void colorEquippedAttributes(ItemTooltipEvent event) {
        SignedAttributeTooltip.color(event.getItemStack(), event.getToolTip());
    }

    @SubscribeEvent
    public static void onItemTooltip(ItemTooltipEvent event) {
        ItemStack stack = event.getItemStack();
        List<Component> itemTooltip = event.getToolTip();
        // 「青之诅咒」附魔是本模组的内部标记(仅供千咒卷轴计入 1 点诅咒),不对玩家展示
        // ⇒ 抹掉原版自动追加的附魔行(见 HiddenCurseEnchantment#stripFromTooltip)。
        HiddenCurseEnchantment.stripFromTooltip(stack, itemTooltip);
        Player player = event.getEntity() instanceof Player p ? p : null;
        boolean sign = SignLevelUpgrade.isSign(stack);
        List<Component> tooltip = sign ? new ArrayList<>() : itemTooltip;
        if (sign) {
            if (net.neoforged.fml.loading.FMLEnvironment.getDist() == net.neoforged.api.distmarker.Dist.CLIENT
                    && SignAttributeTooltip.isShowingUpgrades()) {
                SignLevelUpgrade.appendTooltip(stack, tooltip);
                AiSignText.appendTokens(stack,
                        (key, args) -> addSignNoteLines(tooltip, key, args),
                        () -> tooltip.add(Component.empty()));
                itemTooltip.addAll(Math.min(1, itemTooltip.size()), tooltip);
                return;
            }
            SignTooltip.appendSummary(stack, tooltip, player,
                    BaseSignItem.isActiveSkillSource(player, stack), signKeyName());
        }
        if (stack.is(ModItems.MAGIC_CORE.get())) {
            tooltip.add(SignPotentialUpgrade.magicCoreUseDescription().withStyle(ChatFormatting.GRAY));
        }
        // 临时牌(绿洲女王 nardis「女王特权」)提示行:置于最前 —— 先说清「这是什么、为什么丢不掉、
        // 放进别的容器会怎样」,再进各物品自己的费用与描述行。判据与全仓其它临时牌逻辑同源,
        // 且**不显示剩余时间**(客户端只同步自己的效果实例,显示时间会在看别人牌时错)。
        if (com.merlinkitsune.astral_dice.item.card.TemporaryCardUtil.isTemporary(stack)) {
            tooltip.add(Component.translatable("tooltip.astral_dice.temporary_card")
                    .withStyle(ChatFormatting.YELLOW));
        }

        // 骰子判据走骰阶注册表（DiceTierRegistry）：附属注册的骰子同样显示费用 / 星级 / 卡牌行。
        // 旧实现硬编码自家 13 件骰子，附属骰子拿不到任何骰子 tooltip，扩展即失效。
        if (AstralDiceApi.hasDiceTier(stack)) {
            WeaponEnhancement enhancement = stack.getOrDefault(ModDataComponents.WEAPON_ENHANCEMENT.get(), null);
            int starLevel = 0;
            int maxCost = 3;
            List<AppliedStone> stones = List.of();
            int usedCost = 0;
            int maxDefenseCost = 3;
            int usedDefenseCost = 0;
            if (enhancement != null) {
                starLevel = enhancement.starLevel();
                maxCost = AstralGameplayConstants.cardCostForStar(enhancement.starLevel());
                stones = enhancement.appliedStones();
                usedCost = enhancement.usedCost();
                maxDefenseCost = AstralGameplayConstants.cardCostForStar(enhancement.starLevel());
                usedDefenseCost = enhancement.usedDefenseCost();
            }
            tooltip.add(Component.empty());
            tooltip.add(Component.empty()
                    .append(tt("tooltip.astral_dice.dice_desc_prefix").withStyle(ChatFormatting.GOLD))
                    .append(tt("tooltip.astral_dice.dice_desc_blessing",
                            formatMmSs(AstralGameplayConstants.DICE_BLESSING_DURATION_SECONDS)).withStyle(ChatFormatting.BLUE))
                    .append(tt("tooltip.astral_dice.dice_desc_middle").withStyle(ChatFormatting.GRAY))
                    .append(Component.literal(cardInventoryKeyName()).withStyle(ChatFormatting.YELLOW))
                    .append(tt("tooltip.astral_dice.dice_desc_suffix").withStyle(ChatFormatting.GRAY)));
            if (starLevel > 0) {
                tooltip.add(tt("tooltip.astral_dice.star_level", starLevel)
                        .withStyle(ChatFormatting.GOLD));
            }
            if (starLevel < 3) {
                int req = switch (starLevel) {
                    case 0 -> 15;
                    case 1 -> 20;
                    case 2 -> 25;
                    default -> -1;
                };
                tooltip.add(tt("tooltip.astral_dice.card.upgrade_hint", starLevel, starLevel + 1, req)
                        .withStyle(ChatFormatting.YELLOW));
            }
            // 下界之星骰子(T4):卡牌栏与费用上限恒为最高档、不随星级变化 → 不显示星级费用行
            if (!stack.is(ModItems.NETHER_STAR_DICE.get())) {
                String cost = usedCost + "/" + maxCost;
                tooltip.add(tt("tooltip.astral_dice.cost", cost)
                        .withStyle(ChatFormatting.GRAY));
                String defCost = usedDefenseCost + "/" + maxDefenseCost;
                tooltip.add(tt("tooltip.astral_dice.defense_cost", defCost)
                        .withStyle(ChatFormatting.GRAY));
            }
            if (!stones.isEmpty()) {
                tooltip.add(tt("tooltip.astral_dice.applied_stones")
                        .withStyle(ChatFormatting.GREEN));
                for (AppliedStone stone : stones) {
                    if ("shadow_strike".equals(stone.type())) {
                        tooltip.add(tt("tooltip.astral_dice.dice_face.shadow_strike", stone.uses())
                                .withStyle(ChatFormatting.GRAY));
                        continue;
                    }
                    if ("meito".equals(stone.type())) {
                        tooltip.add(tt("tooltip.astral_dice.dice_face.meito", stone.uses())
                                .withStyle(ChatFormatting.GRAY));
                        continue;
                    }
                    if ("charge".equals(stone.type())) {
                        tooltip.add(tt("tooltip.astral_dice.dice_face.charge", stone.uses())
                                .withStyle(ChatFormatting.GRAY));
                        continue;
                    }
                    if ("full_power".equals(stone.type())) {
                        tooltip.add(tt("tooltip.astral_dice.dice_face.full_power", stone.uses())
                                .withStyle(ChatFormatting.GRAY));
                        continue;
                    }
                    if ("defense_medium".equals(stone.type())) {
                        tooltip.add(tt("tooltip.astral_dice.dice_face.defense_medium", stone.uses())
                                .withStyle(ChatFormatting.GRAY));
                        continue;
                    }
                    if ("defense_large".equals(stone.type())) {
                        tooltip.add(tt("tooltip.astral_dice.dice_face.defense_large", stone.uses())
                                .withStyle(ChatFormatting.GRAY));
                        continue;
                    }
                    if ("defense_epic".equals(stone.type())) {
                        tooltip.add(tt("tooltip.astral_dice.dice_face.defense_epic", stone.uses())
                                .withStyle(ChatFormatting.GRAY));
                        continue;
                    }
                    if (CardRegistry.DODGE_COUNTER_TYPE.equals(stone.type())) {
                        tooltip.add(tt("tooltip.astral_dice.dice_face.defense_dodge_counter",
                                (int) CardRegistry.DODGE_COUNTER_BONUS, stone.uses()).withStyle(ChatFormatting.GRAY));
                        continue;
                    }
                    String rangeKey = switch (stone.type()) {
                        case "medium", "large", "epic" -> "tooltip.astral_dice.dice_face." + stone.type();
                        default -> null;
                    };
                    if (rangeKey != null) {
                        String range = CardRegistry.minRoll(stone.type()) + "~" + CardRegistry.maxRoll(stone.type());
                        tooltip.add(tt(rangeKey, range, stone.uses())
                                .withStyle(ChatFormatting.GRAY));
                    } else {
                        // 未知类型(理论上不存在):只显示原始 id 与剩余次数,不硬编码中文
                        tooltip.add(Component.literal(" §7- " + stone.type() + " §7[§e" + stone.uses() + "§7]")
                                .withStyle(ChatFormatting.GRAY));
                    }
                }
            }
            if (stack.is(ModItems.EMERALD_DICE.get())) {
                tooltip.add(tt("tooltip.astral_dice.emerald_dice_trade")
                        .withStyle(ChatFormatting.DARK_GREEN));
            }
            if (stack.is(ModItems.OBSIDIAN_DICE.get())) {
                tooltip.add(tt("tooltip.astral_dice.obsidian_dice_defense")
                        .withStyle(ChatFormatting.BLUE));
                tooltip.add(tt("tooltip.astral_dice.obsidian_dice_explosion")
                        .withStyle(ChatFormatting.GOLD));
            }
            if (stack.is(ModItems.WEIRD_DICE.get())) {
                tooltip.add(tt("tooltip.astral_dice.weird_dice_heal")
                        .withStyle(ChatFormatting.GREEN));
                tooltip.add(tt("tooltip.astral_dice.weird_dice_lowroll")
                        .withStyle(ChatFormatting.RED));
            }
            if (stack.is(ModItems.CRIMSON_DICE.get())) {
                tooltip.add(tt("tooltip.astral_dice.crimson_dice_highroll")
                        .withStyle(ChatFormatting.GOLD));
                tooltip.add(tt("tooltip.astral_dice.crimson_dice_roll1")
                        .withStyle(ChatFormatting.RED));
            }
            if (stack.is(ModItems.AMETHYST_DICE.get())) {
                tooltip.add(tt("tooltip.astral_dice.amethyst_dice_proc")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
            }
            if (stack.is(ModItems.ENDER_DICE.get())) {
                tooltip.add(tt("tooltip.astral_dice.ender_dice_totem")
                        .withStyle(ChatFormatting.GOLD));
                tooltip.add(tt("tooltip.astral_dice.ender_dice_teleport")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
                tooltip.add(tt("tooltip.astral_dice.ender_dice_rainwater")
                        .withStyle(ChatFormatting.RED));
            }
            if (stack.is(ModItems.NETHER_STAR_DICE.get())) {
                tooltip.add(tt("tooltip.astral_dice.nether_star_dice_maxcard")
                        .withStyle(ChatFormatting.LIGHT_PURPLE));
                tooltip.add(tt("tooltip.astral_dice.nether_star_dice_starattr")
                        .withStyle(ChatFormatting.GOLD));
            }
            if (stack.is(ModItems.GLASS_DICE.get())) {
                tooltip.add(tt("tooltip.astral_dice.glass_dice_max")
                        .withStyle(ChatFormatting.AQUA));
                tooltip.add(tt("tooltip.astral_dice.glass_dice_death")
                        .withStyle(ChatFormatting.RED));
            }
            if (stack.is(ModItems.NETHERRACK_DICE.get())) {
                tooltip.add(tt("tooltip.astral_dice.netherrack_dice_mining",
                        Math.round(NetherrackDiceHandler.starCoinChance(player) * 100),
                        Math.round(NetherrackDiceHandler.STAR_PLATE_CHANCE * 100))
                        .withStyle(ChatFormatting.GOLD));
                tooltip.add(tt("tooltip.astral_dice.netherrack_dice_piglin")
                        .withStyle(ChatFormatting.GREEN));
            }
        }

        if (stack.is(ModItems.ATTACK_CARD_MEDIUM.get())) {
            // 费用:黄色「本地化标题 + ◆(每 1 费一个符号)」,置于 tooltip 最上方
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("medium", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("medium", player));
            tooltip.add(tt("tooltip.astral_dice.card.attack_medium", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.ATTACK_CARD_LARGE.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("large", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("large", player));
            tooltip.add(tt("tooltip.astral_dice.card.attack_large", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.ATTACK_CARD_EPIC.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("epic", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("epic", player));
            tooltip.add(tt("tooltip.astral_dice.card.attack_epic", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.ATTACK_CARD_SHADOW_STRIKE.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("shadow_strike", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("shadow_strike", player));
            tooltip.add(tt("tooltip.astral_dice.card.shadow_strike", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.ATTACK_CARD_MEITO.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("meito", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("meito", player));
            tooltip.add(tt("tooltip.astral_dice.card.meito", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.ATTACK_CARD_CHARGE.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("charge", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("charge", player));
            tooltip.add(tt("tooltip.astral_dice.card.charge", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.ATTACK_CARD_FULL_POWER.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("full_power", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("full_power", player));
            tooltip.add(tt("tooltip.astral_dice.card.full_power", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        // 蛟龙立牌(mamushi)专属战斗牌:撕咬(费用 2 / 耐久 1 / 定值 +3)与
        // 龙之咆哮(费用 3 / 耐久 5 / 定值 +3;命中施加 缓慢 III 1:00 + 破防 1:00)。
        // 费用行 = 既有战斗牌的既有写法;描述行走规格 §4 冻结键 tooltip.astral_dice.card.bite / .dragon_roar
        // (专属战斗牌说明走独立行 DARK_PURPLE,与效果牌 tooltip.astral_dice.card.exclusive_owner 同款显示)。
        // (末尾沿用同类战斗牌的"| 剩余次数"尾注,耐久数值与卡牌本体一致)。
        if (stack.is(ModItems.ATTACK_CARD_BITE.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("bite", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("bite", player));
            tooltip.add(tt("tooltip.astral_dice.card.bite", uses)
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.astral_dice.card.exclusive_combat_owner")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (stack.is(ModItems.ATTACK_CARD_DRAGON_ROAR.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("dragon_roar", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("dragon_roar", player));
            tooltip.add(tt("tooltip.astral_dice.card.dragon_roar", uses)
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.astral_dice.card.exclusive_combat_owner")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (stack.is(ModItems.DEFENSE_CARD_MEDIUM.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("defense_medium", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("defense_medium", player));
            tooltip.add(tt("tooltip.astral_dice.card.defense_medium", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.DEFENSE_CARD_LARGE.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("defense_large", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("defense_large", player));
            tooltip.add(tt("tooltip.astral_dice.card.defense_large", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.DEFENSE_CARD_EPIC.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost("defense_epic", player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses("defense_epic", player));
            tooltip.add(tt("tooltip.astral_dice.card.defense_epic", uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.DEFENSE_CARD_DODGE_COUNTER.get())) {
            tooltip.add(Component.translatable("tooltip.astral_dice.card_cost").append(Component.literal("◆".repeat(
                            com.merlinkitsune.astral_dice.combat.CardRegistry.cost(CardRegistry.DODGE_COUNTER_TYPE, player))))
                    .withStyle(ChatFormatting.YELLOW));
            int uses = DiceLoadoutAccess.cardUses(stack, CardRegistry.defaultUses(CardRegistry.DODGE_COUNTER_TYPE, player));
            tooltip.add(tt("tooltip.astral_dice.card.defense_dodge_counter", (int) CardRegistry.DODGE_COUNTER_BONUS, uses)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.EFFECT_CARD_KING_POWER.get())) {
            addCardLines(tooltip, "tooltip.astral_dice.card.king_power");
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown", effectCardCooldownSeconds(player)).withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.EFFECT_CARD_BERSERK.get())) {
            // 第一行 = 精简用法(左键对其他玩家 / 右键对自身),第二行 = 效果本身
            tooltip.add(Component.translatable("tooltip.astral_dice.card.berserk")
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("effect.astral_dice.berserk.description")
                    .withStyle(ChatFormatting.GRAY));
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown", effectCardCooldownSeconds(player)).withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.EFFECT_CARD_UNWAVERING.get())) {
            addCardLines(tooltip, "tooltip.astral_dice.card.unwavering");
            tooltip.add(Component.translatable("effect.astral_dice.unwavering.description")
                    .withStyle(ChatFormatting.GRAY));
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown", effectCardCooldownSeconds(player)).withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.EFFECT_CARD_FIGHT_POISON_WITH_POISON.get())) {
            tooltip.add(Component.translatable("effect.astral_dice.fight_poison_with_poison.description")
                    .withStyle(ChatFormatting.GRAY));
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown", effectCardCooldownSeconds(player)).withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.BLANK_SIGN.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.material.blank_sign")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.BLANK_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.material.blank_chip")
                    .withStyle(ChatFormatting.GRAY));
        }
        // 新材料(1.2.0)合成材料 tip
        if (stack.is(ModItems.REGENERATION_REAGENT.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.material.regeneration_reagent")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.CONDUCTIVE_WIRE.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.material.conductive_wire")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.STAR_COIN_DUST.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.material.star_coin_dust")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.MARK_PAINT.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.material.mark_paint")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.PARUNAN_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.parunan.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.parunan_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.parunan.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.parunan_passive",
                    SignSkillUpgrade.PARUNAN_DISCOUNT.value(stack, CardShopCatalog.DEFAULT_DISCOUNT_PERCENT));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.sign.parunan_starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
            }
        }
        if (stack.is(ModItems.JASMINE_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.jasmine.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.jasmine_active");
            int activeAttack = SignSkillUpgrade.JASMINE_ACTIVE_ATTACK.value(stack, 0);
            if (activeAttack > 0) addSignLines(tooltip, "tooltip.astral_dice.sign.jasmine_active.attack", activeAttack);
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.jasmine.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.jasmine_passive",
                    JasmineSignItem.walkThresholdMeters(stack), JasmineSignItem.MAX_BONUS);
            int fullDef = SignSkillUpgrade.JASMINE_FULL_STACK_DEFENSE.value(stack, 0);
            if (fullDef > 0) addSignLines(tooltip, "tooltip.astral_dice.sign.jasmine_passive.full_defense", fullDef);
            int atkBonus = JasmineSignItem.getAttackBonus(stack);
            int defBonus = JasmineSignItem.getTotalDefenseBonus(stack);
            addSignCounter(tooltip, "tooltip.astral_dice.sign.jasmine_bonus", atkBonus, defBonus);
        }
        if (stack.is(ModItems.MISAKI_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.misaki.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.misaki_active",
                    MisakiSkill.ACTIVE_RANGE, MisakiSignItem.activeDamage(stack),
                    MisakiSkill.ACTIVE_ATTACK_BONUS, MisakiSignItem.meitoRequiredAura(stack),
                    MisakiSignItem.meitoExchangeCost(stack));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.misaki.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.misaki_passive");
            if (net.neoforged.fml.ModList.get().isLoaded("enigmaticlegacyplus")) {
                tooltip.add(Component.empty());
                addSignNoteLines(tooltip, "tooltip.astral_dice.sign.misaki_enigmatic");
            }
            int stacks = stack.getOrDefault(ModDataComponents.MISAKI_SIGN_STACKS.get(), 0);
            addSignCounter(tooltip, "tooltip.astral_dice.sign.misaki_stacks", stacks);
        }
        if (stack.is(ModItems.MIMI_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.mimi.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.mimi_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.mimi.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.mimi_passive",
                    SignSkillUpgrade.MIMI_RETURN_COUNT.value(stack, MimiSignItem.RETURNED_CARD_THRESHOLD));
        }
        if (stack.is(ModItems.LULU_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.lulu.active");
            // 主动技能已移除「对范围内玩家/宠物/可骑乘生物瞬间治疗」⇒ 文案只剩一个范围参数
            int healAmplifier = SignSkillUpgrade.LULU_HEAL_AMPLIFIER.value(stack, 0);
            String potency = healAmplifier == 0 ? "" : " " + Component.translatable("potion.potency." + healAmplifier).getString();
            addSignLines(tooltip, "tooltip.astral_dice.sign.lulu_active",
                    AstralGameplayConstants.LULU_ACTIVE_RANGE, potency);
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.lulu.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.lulu_passive");
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.KOMACHI_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.komachi.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.komachi_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.komachi.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.komachi_passive");
            int extraPlays = SignSkillUpgrade.KOMACHI_EXTRA_PLAYS.value(stack, 0);
            if (extraPlays > 0) addSignLines(tooltip, "tooltip.astral_dice.sign.komachi_passive.extra_plays", extraPlays);
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.sign.komachi_effect_count",
                        ModAttachments.getKomachiUseCount(p));
                // 伤害增益只在**佩戴立牌**时生效:死亡保留的值不因"牌不在身上"而显示为加成
                // 并与伤害结算同源做静默上限夹取(2026-09-19,SpellDamageRegistry#SIGN_DAMAGE_BONUS_CAP)
                addSignCounter(tooltip, "tooltip.astral_dice.sign.komachi_damage_bonus",
                        com.merlinkitsune.astral_dice.combat.SpellDamageRegistry.cappedSignDamageBonus(
                                com.merlinkitsune.astral_dice.item.sign.KomachiSignItem.isEquipped(p)
                                        ? ModAttachments.getKomachiDamageBonus(p) : 0));
            }
        }
        if (stack.is(ModItems.FLASHLIGHT_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.flashlight")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
            }
        }
        // 手电筒-爆闪(传奇/星光):文案 + 星光计数(与手电筒-强光同款计数器)
        if (stack.is(ModItems.FLASHLIGHT_BURST_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.flashlight_burst")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
            }
        }
        // 财运签(史诗/星光):文案 + 星光计数
        if (stack.is(ModItems.FORTUNE_STICK_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.fortune_stick")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
            }
        }
        // 深渊试剂(史诗/治愈):文案 + 治愈层数计数
        if (stack.is(ModItems.ABYSS_REAGENT_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.abyss_reagent")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        // 无线输电杆(史诗/充能):文案 + 充能计数(充能类筹码统一追加,无例外)
        if (stack.is(ModItems.INFINITE_GRID_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.infinite_grid")
                    .withStyle(ChatFormatting.GRAY));
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.getItem() instanceof com.merlinkitsune.astral_dice.item.chip.BattleChipItem chip) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, chip.tooltipKey(), ChatFormatting.GRAY, chip.tooltipValues());
        }
        if (stack.is(ModItems.SENSOR_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.sensor")
                    .withStyle(ChatFormatting.GRAY));
        }
        // 紫色飞星 / 金色飞星:功能描述 + 星光层数 + 共享冷却剩余(计时器不建效果,只在 tooltip 显示)
        if (stack.is(ModItems.PURPLE_SHOOTING_STAR_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.purple_shooting_star", ChatFormatting.GRAY);
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
                addShootingStarCooldown(tooltip, p);
            }
        }
        if (stack.is(ModItems.GOLDEN_SHOOTING_STAR_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.golden_shooting_star", ChatFormatting.GRAY);
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
                addShootingStarCooldown(tooltip, p);
            }
        }
        if (stack.is(ModItems.CUTTER_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(tt("tooltip.astral_dice.chip.cutter")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.CUTTER_BLADE_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(tt("tooltip.astral_dice.chip.cutter_blade")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.SCOPE_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.scope")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.EAGLE_SCOPE_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.eagle_scope")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.MEDKIT_EMERGENCY_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.medkit_emergency")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.MEDKIT_COMPLETE_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.medkit_complete")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.VITAMIN_PILL_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.vitamin_pill")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.TARGET_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.target")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.MARKER_SPRAYER_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.marker_sprayer")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.MAGIC_TOME_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.magic_tome")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.magic_tome_count",
                        ModAttachments.getMagicTomeUseCount(p));
            }
        }
        if (stack.is(ModItems.BIG_BACKPACK_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.big_backpack")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.NINJA_STAR_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.ninja_star")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.HAND_FAN_SMALL_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.hand_fan_small")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.HAND_FAN_BIG_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.hand_fan_big",
                            AstralGameplayConstants.HAND_FAN_BIG_RANGE)
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.EIGHT_SIDED_DICE.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.eight_sided_dice",
                            AstralGameplayConstants.STARLIGHT_CAP)
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
            }
        }

        // === 新筹码 tooltip ===
        if (stack.is(ModItems.ATM.get())) {
            tooltip.add(Component.empty());
            tooltip.add(tt("tooltip.astral_dice.chip.atm",
                    com.merlinkitsune.astral_dice.apiimpl.PackParameters.value(player, "chip", "atm_chip", "starlight", 1),
                    com.merlinkitsune.astral_dice.apiimpl.PackParameters.value(player, "chip", "atm_chip", "coins", 2))
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
            }
        }
        if (stack.is(ModItems.BANK_CARD_LOW.get()) || stack.is(ModItems.BANK_CARD_HIGH.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable(stack.is(ModItems.BANK_CARD_LOW.get())
                            ? "tooltip.astral_dice.chip.bank_card_low"
                            : "tooltip.astral_dice.chip.bank_card_high")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
            }
        }
        if (stack.is(ModItems.BANK_CARD_UNLIMITED.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.bank_card_unlimited")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
            }
        }
        if (stack.is(ModItems.BOXING_GLOVES_LOW.get()) || stack.is(ModItems.BOXING_GLOVES_MEDIUM.get())
                || stack.is(ModItems.BOXING_GLOVES_HIGH.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable(stack.is(ModItems.BOXING_GLOVES_LOW.get())
                            ? "tooltip.astral_dice.chip.boxing_gloves_low"
                            : stack.is(ModItems.BOXING_GLOVES_MEDIUM.get())
                            ? "tooltip.astral_dice.chip.boxing_gloves_medium"
                            : "tooltip.astral_dice.chip.boxing_gloves_high")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.SPEED_SKATES_LOW.get()) || stack.is(ModItems.SPEED_SKATES_MEDIUM.get())
                || stack.is(ModItems.SPEED_SKATES_HIGH.get())) {
            tooltip.add(Component.empty());
            // ⚠️ 必须走 tt(...):原版 TranslatableContents 会把 %% 拆成**独立的无样式片段**
            // ⇒ 高亮区内那个 % 会掉成行底色(R4 审计项),故不可用 Component.translatable
            String skatesKey = stack.is(ModItems.SPEED_SKATES_LOW.get())
                    ? "tooltip.astral_dice.chip.speed_skates_low"
                    : stack.is(ModItems.SPEED_SKATES_MEDIUM.get())
                    ? "tooltip.astral_dice.chip.speed_skates_medium"
                    : "tooltip.astral_dice.chip.speed_skates_high";
            tooltip.add(tt(skatesKey).withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.MOTO_HELMET_LOW.get()) || stack.is(ModItems.MOTO_HELMET_MEDIUM.get())
                || stack.is(ModItems.MOTO_HELMET_HIGH.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable(stack.is(ModItems.MOTO_HELMET_LOW.get())
                            ? "tooltip.astral_dice.chip.moto_helmet_low"
                            : stack.is(ModItems.MOTO_HELMET_MEDIUM.get())
                            ? "tooltip.astral_dice.chip.moto_helmet_medium"
                            : "tooltip.astral_dice.chip.moto_helmet_high")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.SANDWICH_LOW.get()) || stack.is(ModItems.SANDWICH_MEDIUM.get())
                || stack.is(ModItems.SANDWICH_HIGH.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, stack.is(ModItems.SANDWICH_LOW.get())
                            ? "tooltip.astral_dice.chip.sandwich_low"
                            : stack.is(ModItems.SANDWICH_MEDIUM.get())
                            ? "tooltip.astral_dice.chip.sandwich_medium"
                            : "tooltip.astral_dice.chip.sandwich_high",
                    ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.ADRENALINE_LOW.get()) || stack.is(ModItems.ADRENALINE_HIGH.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, stack.is(ModItems.ADRENALINE_LOW.get())
                    ? "tooltip.astral_dice.chip.adrenaline_low"
                    : "tooltip.astral_dice.chip.adrenaline_high", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.MAGIC_QUIVER.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.magic_quiver")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.BUFFER_SHIELD.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.buffer_shield")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.STAR_COIN_HAMMER.get())) {
            tooltip.add(Component.empty());
            // 必须走 tt():值内含 "%%",Component.translatable 会经 TranslatableContents.decomposeTemplate
            // 把 "%%" 拆成独立的无样式片段,落在黄色区间里的 % 会掉成行底色(灰)。
            tooltip.add(tt("tooltip.astral_dice.chip.star_coin_hammer")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.starlight",
                        StarLightManager.get(p), StarLightManager.getCap());
            }
        }
        if (stack.is(ModItems.CURSED_SWORD.get())) {
            tooltip.add(Component.empty());
            tooltip.add(tt("tooltip.astral_dice.chip.cursed_sword",
                            AstralGameplayConstants.CURSED_SWORD_CAP)
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.empty());
            tooltip.add(tt("tooltip.astral_dice.chip.cursed_sword_blue_curse")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.chip.cursed_sword_bonus",
                        ModAttachments.getCursedSwordBonus(p));
            }
        }
        if (stack.is(ModItems.REVENGE_HALBERD.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.revenge_halberd", ChatFormatting.GRAY);
            if (event.getEntity() instanceof Player p) {
                tooltip.add(Component.empty());
                addChipLines(tooltip, "tooltip.astral_dice.chip.revenge_halberd_current", ChatFormatting.GRAY,
                        "§a+" + RevengeHalberdChipItem.currentAttackBonus(p) + "§7",
                        "§a+" + RevengeHalberdChipItem.currentDefenseBonus(p) + "§7");
            }
        }
        if (stack.is(ModItems.PIERCING_GUN.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.piercing_gun")
                    .withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.CANDY_CHIP.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.candy")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.FRIENDSHIP_BADGE.get())) {
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.friendship_badge")
                    .withStyle(ChatFormatting.GRAY));
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.BIG_BOWL_STEW_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.big_bowl_stew", ChatFormatting.GRAY);
            if (event.getEntity() instanceof Player p) {
                addHealingPointsCounter(tooltip, p);
            }
        }
        if (stack.is(ModItems.SATELLITE_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.satellite", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.WARP_ENGINE_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.warp_engine", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.ENERGY_RECYCLER.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.energy_recycler", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.ELECTRIC_SWORD.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.electric_sword", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.ADVANCED_PERIPHERALS.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.advanced_peripherals", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.PERPETUAL_MOTION.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.perpetual_motion", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.CURRENT_CORE_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.current_core", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.MEMBER_RECOMMENDATION_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.member_recommendation", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.BOOKMARK_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.bookmark", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.PIGGY_BANK_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.piggy_bank", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.RECURRENCE_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.recurrence", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.SMART_WATCH_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.smart_watch", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.ELECTRIC_GLOVE_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.electric_glove", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.AIRBAG_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.airbag", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.RAILGUN_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.railgun", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.PRIMORDIAL_CORE_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.primordial_core", ChatFormatting.GRAY);
            addChargeCounter(tooltip, event.getEntity() instanceof Player p ? p : null);
        }
        if (stack.is(ModItems.WHETSTONE_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.whetstone", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.EXTRA_BATTERY_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.extra_battery", ChatFormatting.GRAY,
                    com.merlinkitsune.astral_dice.apiimpl.PackParameters.value(player, "chip", "extra_battery_chip", "reductionPercent", 30));
        }
        if (stack.is(ModItems.SWORD_IN_STONE_EPIC_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.sword_in_stone_epic_chip", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.SWORD_IN_STONE_LEGENDARY_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.sword_in_stone_legendary_chip", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.PERFECT_BRANCH_CHIP.get())) {
            tooltip.add(Component.empty());
            addChipLines(tooltip, "tooltip.astral_dice.chip.perfect_branch_chip", ChatFormatting.GRAY);
        }
        if (stack.is(ModItems.PADMAN_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.padman.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.padman_active");
            int speedPercent = SignSkillUpgrade.PADMAN_SPEED_PERCENT.value(stack, 0);
            if (speedPercent > 0) addSignLines(tooltip, "tooltip.astral_dice.sign.padman_active.speed", speedPercent);
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.padman.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.padman_passive",
                    formatSignTime(AstralGameplayConstants.PADMAN_REFRESH_SECONDS));
            int atkBonus = stack.getOrDefault(ModDataComponents.PADMAN_ATK_BONUS.get(), 0);
            int defBonus = stack.getOrDefault(ModDataComponents.PADMAN_DEF_BONUS.get(), 0);
            tooltip.add(Component.empty());
            tooltip.add(Component.translatable("tooltip.astral_dice.sign.padman_bonus",
                    SignTooltip.signed(atkBonus), SignTooltip.signed(defBonus)).withStyle(ChatFormatting.GRAY));
        }
        if (stack.is(ModItems.FANNY_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.fanny.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.fanny_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.fanny.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.fanny_passive",
                    3);
            int teamCoins = SignSkillUpgrade.FANNY_TEAM_EVENT_COINS.value(stack, 0);
            if (teamCoins > 0) addSignLines(tooltip, "tooltip.astral_dice.sign.fanny_passive.team_event", teamCoins);
        }
        if (stack.is(ModItems.RIN_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.rin.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.rin_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.rin.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.rin_passive",
                    LivingPageImpact.BASE_DAMAGE, SignSkillUpgrade.RIN_PAGE_RANGE.value(stack, (int) LivingPageItem.LOCK_RANGE));
            if (event.getEntity() instanceof Player p) {
                int pages = com.merlinkitsune.astral_dice.combat.SpellDamageRegistry.livingPageBonusPages(p);
                addSignCounter(tooltip, "tooltip.astral_dice.sign.rin_bonus", pages);
            }
        }
        if (stack.is(ModItems.LIVING_PAGE.get())) {
            if (event.getEntity() instanceof Player p) {
                tooltip.add(tt("tooltip.astral_dice.card.living_page",
                                com.merlinkitsune.astral_dice.combat.SpellDamageRegistry.livingPageImpactDamage(p) + DragonSkill.shownBonus(p),
                                LivingPageItem.currentRange(p))
                        .withStyle(ChatFormatting.GRAY));
            } else {
                tooltip.add(tt("tooltip.astral_dice.card.living_page", "?", (int) LivingPageItem.LOCK_RANGE)
                        .withStyle(ChatFormatting.GRAY));
            }
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("tooltip.astral_dice.card.exclusive_owner")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (stack.is(ModItems.MONSTER_LASER_CARD.get()) || stack.is(ModItems.MONSTER_BRICK_CARD.get())
                || stack.is(ModItems.ORBITAL_STRIKE_CARD.get()) || stack.is(ModItems.DIRECTIONAL_BLAST_CARD.get())) {
            String tooltipKey = stack.is(ModItems.MONSTER_LASER_CARD.get()) ? "tooltip.astral_dice.card.monster_laser"
                    : stack.is(ModItems.MONSTER_BRICK_CARD.get()) ? "tooltip.astral_dice.card.monster_brick"
                    : stack.is(ModItems.ORBITAL_STRIKE_CARD.get()) ? "tooltip.astral_dice.card.orbital_strike"
                    : "tooltip.astral_dice.card.directional_blast";
            // 伤害数值显示:基础 + 伤害效果牌统一加成(观看者佩戴忍者立牌/书签时显示加成后的数值)
            int baseDamage = stack.is(ModItems.MONSTER_LASER_CARD.get()) ? DamageCardFxScheduler.LASER_DAMAGE
                    : stack.is(ModItems.MONSTER_BRICK_CARD.get()) ? DamageCardFxScheduler.BRICK_DAMAGE
                    : stack.is(ModItems.ORBITAL_STRIKE_CARD.get()) ? DamageCardFxScheduler.ORBITAL_DAMAGE
                    : DamageCardFxScheduler.BLAST_DAMAGE;
            int effectCardBonus = event.getEntity() instanceof Player p
                    ? com.merlinkitsune.astral_dice.combat.SpellDamageRegistry.effectCardDamageBonus(p) + DragonSkill.shownBonus(p) : 0;
            // 组件基础色为灰(普通文本);行内颜色码:数值=黄 §e、时间=蓝 §9
            // ⚠️ 数值必须走 tt(...)（String.format 之后整串包成**一个** literal）—— 否则数值参数会作为
            // 继承父样式的**兄弟组件**出现，行内 §e 只覆盖它前面的文本 ⇒ 数字显示为灰色。
            // （2026-10-04 修复：与「活体书页」同款写法；见 AGENTS「行内数值染色必须走 tt(...)」。）
            tooltip.add(tt(tooltipKey, baseDamage + effectCardBonus)
                    .withStyle(ChatFormatting.GRAY));
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
        }
        // === 新效果牌(治疗/互动) ===
        if (stack.is(ModItems.CHOCOLATE_CAKE.get())) {
            tooltip.add(tt("tooltip.astral_dice.card.chocolate_cake")
                    .withStyle(ChatFormatting.GRAY));
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.HAMBURGER.get())) {
            tooltip.add(tt("tooltip.astral_dice.card.hamburger")
                    .withStyle(ChatFormatting.GRAY));
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
        }
        String utilityCardTooltip = null;
        if (stack.is(ModItems.EFFECT_CARD_DONUT.get())) utilityCardTooltip = "tooltip.astral_dice.card.donut";
        else if (stack.is(ModItems.EFFECT_CARD_RALLY.get())) utilityCardTooltip = "tooltip.astral_dice.card.rally";
        else if (stack.is(ModItems.EFFECT_CARD_ASSAULT_CHALLENGE.get())) utilityCardTooltip = "tooltip.astral_dice.card.assault_challenge";
        if (utilityCardTooltip != null) {
            if (stack.is(ModItems.EFFECT_CARD_DONUT.get())) {
                addCardLines(tooltip, utilityCardTooltip,
                        com.merlinkitsune.astral_dice.apiimpl.PackParameters.value(player, "card", "effect_card_donut", "heal", 6),
                        com.merlinkitsune.astral_dice.apiimpl.PackParameters.value(player, "card", "effect_card_donut", "lowHeal", 10));
            } else addCardLines(tooltip, utilityCardTooltip);
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player)).withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.LUXURY_FEAST.get())) {
            addCardLines(tooltip, "tooltip.astral_dice.card.luxury_feast");
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.YOU_HAVE_I_HAVE.get())) {
            addCardLines(tooltip, "tooltip.astral_dice.card.you_have_i_have");
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.EXPRESS_DELIVERY.get())) {
            addCardLines(tooltip, "tooltip.astral_dice.card.express_delivery");
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.EFFECT_CARD_BARRICADE.get())) {
            // 2026-10-17 路障:三行 = 用法(右键方块面) / 挡路 + 拉仇恨 / 耐久(末行);
            // 行内数值一律 §e(非时间数值着黄,见 AGENTS「tooltip 文案唯一基准」)
            addCardLines(tooltip, "tooltip.astral_dice.card.barricade");
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
        }
        if (stack.is(ModItems.EFFECT_CARD_REPULSION.get())) {
            // 2026-10-18 强化拒止(专属效果牌):五行 = 用法(右键方块面) / 吸附 + 缓慢·虚弱 / 苦力怕不能自爆 / 不拉仇恨·免疫 / 耐久(末行);
            // 行内数值着 §e(非时间数值)、时间着 §9(见 AGENTS「tooltip 文案唯一基准」)
            addCardLines(tooltip, "tooltip.astral_dice.card.repulsion");
            addCardLines(tooltip, "tooltip.astral_dice.card.repulsion_lv3",
                    SignSkillUpgrade.LINGLING_REPULSION_PLAYS.upgradedValue());
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("tooltip.astral_dice.card.exclusive_owner")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (stack.is(ModItems.REPULSION.get())) {
            // 2026-10-25 强化拒止(物品形态):静态说明(三行) + 三份状态(耐久 / 剩余寿命 / 已提供充能)
            // 行内数值着 §e、时间着 §9(见 AGENTS「tooltip 文案唯一基准」)
            addCardLines(tooltip, "tooltip.astral_dice.item.repulsion");
            tooltip.add(Component.translatable("tooltip.astral_dice.item.repulsion_durability",
                            RepulsionItem.getDurability(stack), RepulsionItem.MAX_DURABILITY)
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.astral_dice.item.repulsion_lifetime",
                            formatMmSs((int) ((RepulsionItem.getRemainingTicks(stack) + 19L) / 20L)))
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(Component.translatable("tooltip.astral_dice.item.repulsion_charge",
                            RepulsionItem.getChargeGiven(stack))
                    .withStyle(ChatFormatting.GRAY));
            // 物品 tooltip 要标明所有者（名字在绑定 owner 时一并写入，所有者离线也读得到）
            String ownerName = ExclusiveCardUtil.ownerName(stack);
            tooltip.add(Component.translatable("tooltip.astral_dice.item.repulsion_owner_name",
                                    ownerName.isEmpty()
                                        ? Component.translatable("tooltip.astral_dice.item.repulsion_owner_unknown")
                                        : Component.literal(ownerName))
                     .withStyle(ChatFormatting.DARK_PURPLE));
            tooltip.add(Component.translatable("tooltip.astral_dice.item.repulsion_owner")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (stack.is(ModItems.HAIQING_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.haiqing.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.haiqing_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.haiqing.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.haiqing_passive",
                    SignSkillUpgrade.HAIQING_MARK_COINS.value(stack, HaiqingSignItem.WEAK_MARK_COINS));
        }
        if (stack.is(ModItems.FATE_GUIDANCE_CARD.get())) {
            addCardLines(tooltip, "tooltip.astral_dice.card.fate_guidance_desc");
            tooltip.add(Component.translatable("tooltip.astral_dice.card.fate_saturation")
                    .withStyle(ChatFormatting.GRAY));
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("tooltip.astral_dice.card.exclusive_owner")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (stack.is(ModItems.PAPARA_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.papara.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.papara_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.papara.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.papara_passive",
                    SignSkillUpgrade.PAPARA_POWER.value(stack, 3));
        }
        if (stack.is(ModItems.BONNIE_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.bonnie.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.bonnie_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.bonnie.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.bonnie_passive",
                    SignSkillUpgrade.BONNIE_MARK_DAMAGE.value(stack, 3));
            // 隐匿调查事件说明:置于备注区(紫色,无标题)
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.investigation_desc");
        }
        if (stack.is(ModItems.FEN_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.fen.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.fen_active",
                    SignSkillUpgrade.FEN_ACTIVE_ATTACK.value(stack, 3));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.fen.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.fen_passive");
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.fen_xinyi");
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.sign.fen_recharge",
                        ModAttachments.getFenRecharge(p),
                        com.merlinkitsune.astral_dice.item.sign.FenSignItem.MAX_RECHARGE);
            }
        }
        if (stack.is(ModItems.NANCY_LU_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.nancy_lu.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.nancy_lu_active",
                    formatMmSs(SignSkillUpgrade.NANCY_HIDDEN_TICKS.value(stack, NancyLuSignItem.HIDDEN_DURATION_TICKS) / 20));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.nancy_lu.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.nancy_lu_passive",
                    SignSkillUpgrade.NANCY_PASSIVE_RANGE.value(stack, (int) NancyLuSignItem.PASSIVE_RANGE));
            // 最下方显示本立牌攻击力与防御力加成
            if (event.getEntity() instanceof Player p) {
                addSignCounterInline(tooltip, "tooltip.astral_dice.sign.nancy_lu_bonus",
                        com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem.getAttackBonus(p)
                                + com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem.getActiveAttackBonus(p),
                        com.merlinkitsune.astral_dice.item.sign.NancyLuSignItem.getDefenseBonus(p));
            }
        }
        if (stack.is(ModItems.MOSES_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.moses.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.moses_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.moses.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.moses_passive", WeaknessRevealEffect.maxStacks(stack),
                    WeaknessRevealEffect.attackPerStack(player), WeaknessRevealEffect.MIN_ROLL_PER_STACK,
                    formatMmSs(WeaknessRevealEffect.DURATION_TICKS / 20));
            int dodgeChance = SignSkillUpgrade.MOSES_DODGE_CHANCE.value(stack, 0);
            if (dodgeChance > 0) addSignLines(tooltip, "tooltip.astral_dice.sign.moses_passive.dodge_chance", dodgeChance);
            if (net.neoforged.fml.ModList.get().isLoaded("enigmaticlegacyplus")) {
                tooltip.add(Component.empty());
                addSignNoteLines(tooltip, "tooltip.astral_dice.sign.moses_enigmatic");
            }

            if (BaseSignItem.isActiveSkillSource(player, stack)) {
                addSignCounter(tooltip, "tooltip.astral_dice.sign.moses_weakness_reveal",
                        WeaknessRevealEffect.getStacks(player), WeaknessRevealEffect.maxStacks(stack));
            }
        }
        if (stack.is(ModItems.PANDAMAN_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.pandaman.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.pandaman_active",
                    SignSkillUpgrade.PANDAMAN_TAUNT_RANGE.value(stack, (int) PandamanSignItem.TAUNT_RANGE));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.pandaman.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.pandaman_passive",
                    PandamanSkill.COUNTER_PER_MEAL, (int) PandamanSignItem.FRIENDLY_HEAL, PandamanSkill.MAX_COUNTER_BONUS);
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.sign.pandaman_health_gain",
                        ModAttachments.getPandamanMaxHealthBonus(p));
            }
        }
        if (stack.is(ModItems.REN_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.ren.active");
            int shield = (int) RenShieldManager.SHIELD_ABSORPTION;
            addSignLines(tooltip, "tooltip.astral_dice.sign.ren_active", shield, shield / 2);
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.ren.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.ren_passive",
                    formatMmSs(SignSkillUpgrade.REN_SHIELD_WAIT_TICKS.value(stack, RenShieldManager.PASSIVE_INTERVAL_TICKS) / 20));
        }
        // 风水师立牌(zhao):被动「福祸相倚」+ 第二被动「完美帮手」(与「大当家立牌」联动),主动「白泽赐福」
        if (stack.is(ModItems.ZHAO_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.zhao.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.zhao_active",
                    SignSkillUpgrade.ZHAO_CAST_FU_CARDS.value(stack, 1));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.zhao.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.zhao_passive");
            // 第二被动「完美帮手」:与「大当家立牌」联动,置于备注区(紫色,无标题)
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.zhao_wanmei_bangshou");
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.sign.zhao_cards",
                        com.merlinkitsune.astral_dice.item.card.FuCardItem.countFu(p),
                        com.merlinkitsune.astral_dice.item.card.HuoCardItem.count(p));
            }
        }
        // 教主立牌(teru):被动「狐光」(层数资源 + 两条防刷守卫) + 主动「降神」(只能选其它玩家)
        if (stack.is(ModItems.TERU_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.teru.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.teru_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.teru.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.teru_passive",
                    SignSkillUpgrade.TERU_CAST_LAYERS.value(stack, TeruSignItem.HUGUANG_ON_ACTIVE));
            if (event.getEntity() instanceof Player p) {
                addSignCounter(tooltip, "tooltip.astral_dice.sign.teru_layers",
                        com.merlinkitsune.astral_dice.item.sign.TeruSignItem.getLayers(p),
                        com.merlinkitsune.astral_dice.item.sign.TeruSignItem.MAX_HUGUANG);
            }
        }
        // 绿洲女王立牌(nardis):主动「女王特权」(3:00 随机临时牌;只写冻结键
        // tooltip.astral_dice.sign.nardis_active)+ 被动「威压」(每装备一张攻击牌攻击力 +2、
        // 每装备一张防御牌防御力 +2;键 tooltip.astral_dice.sign.nardis_passive)。
        // 两个键的文案在 lang 里是**静态文案**(无占位符)⇒ addSignLines 不传 args。
        // 怪力侦探立牌(sherry):主动「怪力投掷」(非选择器类;把 12 格内全部敌对目标按抛物线扔到玩家
        // 面前 2 格,**落地之后**才造成 2 点伤害并施加 1 层「标记」,「推理时间」满 5 层 ⇒ 额外 5 点)
        // + 被动「侦探出击」(攻击 ≥20 血敌对目标 +1 层,上限 5,骰神赐福结束后 −1 层,死亡不清)
        // + 被动「挚友守护」(同队装备人偶师立牌的玩家受伤 −1)。
        // 层数计数器读**已同步的效果层数**(客户端 tooltip 不发起 Curios 调用)。
        // 人偶师立牌(hanna):主动「漂浮魔法」(自身获得 魔女漂浮 1:00 —— 移速 +20%、掉落伤害 -100%、
        // 任何近战攻击被闪避、无法使用末影珍珠) + 被动「幻想千金」(战斗骰点 = 6 ⇒ 1 星币;路过 3 格内
        // 友方玩家 ⇒ 该玩家 1 星币 + 自身 1 层「人偶制作」,自身处于魔女漂浮时该玩家改为 3 星币;
        // 「人偶制作」满 7 层 ⇒ 归零转为「人偶完成」,此后路过额外给该玩家 迅捷 II (1:00) + 3 星币;
        // 整体每 1:00 仅触发 1 次) + 第二被动「挚友祝福」(路过装备「怪力侦探」立牌的玩家 ⇒ 该玩家获得
        // 力量 II (1:00) + 抗性提升 (1:00) + 1 层「推理时间」;每 1:00 仅触发 1 次)。
        // 层数计数器读**已同步的效果层数**(客户端 tooltip 不发起 Curios 调用);
        // 键的文案在 lang 里是**静态文案**(无占位符)⇒ addSignLines 不传 args;
        // 计数行走 addSignCounter(hanna_craft_layers 是 "%s/%s" 两参)。
        AiSignText.append(stack, key -> addSignActiveTitle(tooltip, key), key -> addSignPassiveTitle(tooltip, key),
                (key, args) -> addSignLines(tooltip, key, args), (key, args) -> addSignNoteLines(tooltip, key, args),
                () -> tooltip.add(Component.empty()));
        if (stack.is(ModItems.LUKA_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.luka.active");
            int bonus = LukaRide.damageBonus(stack);
            addSignLines(tooltip, "tooltip.astral_dice.sign.luka_active",
                    LukaSkill.ATTACK_MULTIPLIER, bonus == 0 ? "" : " + " + bonus,
                    LukaRide.minimumSeconds(stack), LukaSkill.SECONDS_PER_COST);
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.luka.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.luka_passive", LukaSkill.REDUCTION_PERCENT);
        }
        if (stack.is(ModItems.HIRO_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.hiro.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.hiro_active", (int) HiroSignItem.JUDGMENT_RANGE,
                    HiroSignItem.JUDGMENT_HITS, (int) HiroSignItem.JUDGMENT_DAMAGE);
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.hiro.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.hiro_passive", HiroSignItem.MAX_START_OVER,
                    HiroSignItem.MAX_REVIVAL_BONUS, (int) HiroSignItem.REVIVAL_MARK_RADIUS);
            if (SignSkillUpgrade.HIRO_REVIVAL_STEALTH_TICKS.value(stack, 0) > 0) {
                addSignLines(tooltip, "tooltip.astral_dice.sign_level_three.hiro_sign");
            }
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.hiro.enforcer");
            addSignLines(tooltip, "tooltip.astral_dice.sign.hiro_enforcer", (int) HiroSignItem.INCORRECT_DAMAGE_BONUS);
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.hiro_synergy");
        }
        if (stack.is(ModItems.EMA_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.ema.active");
            String duration = formatMmSs(EmaSignItem.GIFT_DURATION_TICKS / 20);
            addSignLines(tooltip, "tooltip.astral_dice.sign.ema_active", duration,
                    EmaSignItem.BATTLE_ATTACK_BONUS, (int) EmaSignItem.BATTLE_DAMAGE_BONUS,
                    (int) EmaSignItem.GIFT_HEALING, duration, Math.round(100 * EmaSignItem.GIFT_SPEED_BONUS));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.ema.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.ema_passive",
                    EmaSignItem.EFFECT_CARD_THRESHOLD, EmaSignItem.EXTRA_EFFECT_CARD_PLAYS);
            int bonusHealing = SignSkillUpgrade.EMA_CARD_HEALING.value(stack, 0);
            if (bonusHealing > 0) addSignLines(tooltip, "tooltip.astral_dice.sign.ema_passive_upgrade", bonusHealing);
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.ema_synergy", EmaSignItem.SHERRY_INITIAL_LAYERS,
                    EmaSignItem.SHERRY_MINIMUM_LAYERS, EmaSignItem.HANNA_INITIAL_LAYERS, EmaSignItem.HIRO_INITIAL_LAYERS);
        }
        if (stack.is(ModItems.HANNA_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.hanna.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.hanna_active",
                    formatMmSs(SignSkillUpgrade.HANNA_FLOAT_TICKS.value(stack, HannaFloatEffect.DURATION_TICKS) / 20));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.hanna.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.hanna_passive");
            // 第二被动「挚友祝福」:与「怪力侦探立牌」联动,置于备注区(紫色,无标题)
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.hanna_zhishou_zhufu");
            Player hannaViewer = event.getEntity() instanceof Player hp ? hp : null;
            if (hannaViewer != null) {
                int craftLayers = com.merlinkitsune.astral_dice.effect.HannaDollCraftEffect
                        .getStacks(hannaViewer);
                if (craftLayers > 0) {
                    addSignCounter(tooltip, "tooltip.astral_dice.sign.hanna_craft_layers",
                            craftLayers,
                            com.merlinkitsune.astral_dice.item.sign.HannaSignItem.MAX_CRAFT);
                }
            }
        }
        if (stack.is(ModItems.SHERRY_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.sherry.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.sherry_active",
                    SignSkillUpgrade.SHERRY_THROW_DAMAGE.value(stack, SherrySignItem.THROW_BASE_DAMAGE));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.sherry.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.sherry_passive", SherrySignItem.maxReasoning(stack));
            // 第二被动「挚友守护」:与「人偶师立牌」联动,置于备注区(紫色,无标题)
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.sherry_zhishou_shouhu");
            Player sherryViewer = event.getEntity() instanceof Player sp ? sp : null;
            if (sherryViewer != null) {
                int sherryLayers = com.merlinkitsune.astral_dice.effect.SherryReasoningEffect
                        .getStacks(sherryViewer);
                if (sherryLayers > 0) {
                    addSignCounter(tooltip, "tooltip.astral_dice.sign.sherry_layers",
                            sherryLayers,
                            SherrySignItem.maxReasoning(stack));
                }
            }
        }
        // 超天酱立牌(kangel):主动「网络天使」(瞬时,非选择器类:立即获得 min(1 + 粉丝数, 10) 星币;
        // 粉丝数 ≥ 3 ⇒ 生命值恢复全满;粉丝数 ≥ 9 ⇒ 友方玩家各得 3 星币)
        // + 被动「小天使请安」(佩戴者近战命中 / 受敌对攻击 ⇒ 该目标被施加「粉丝」,该目标攻击佩戴者时伤害 -1)
        // + 备注「一心同体」(同队有地雷女时,该地雷女玩家的两条施加入口同样成立)。
        // 计数器读**已同步附件** KANGEL_FAN_COUNT(客户端 tooltip 不发起 Curios 调用);
        if (stack.is(ModItems.KANGEL_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.kangel.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.kangel_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.kangel.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.kangel_passive",
                    SignSkillUpgrade.KANGEL_FAN_REDUCTION.value(stack, 1));
            // 备注「一心同体」:与「地雷女立牌」联动,置于备注区(紫色,无标题)
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.kangel_note",
                    SignSkillUpgrade.KANGEL_FAN_REDUCTION.value(stack, 1));
            Player kangelViewer = event.getEntity() instanceof Player kp ? kp : null;
            if (kangelViewer != null) {
                // 常驻进度计数器(0 也显示「粉丝数：0 / 10」,与 ame 的「爱」计数器口径统一)
                addSignCounter(tooltip, "tooltip.astral_dice.sign.kangel_fans",
                        ModAttachments.getKangelFanCount(kangelViewer),
                        com.merlinkitsune.astral_dice.item.sign.KangelSignItem.MAX_FANS);
            }
        }
        // 地雷女立牌(ame):主动「感情过量摄入」(瞬时:立即恢复 爱层数x2 生命值 + 移速 +20% 持续 1:00;
        // 时间结束后扣除 4 层「爱」并使上限 +1,最高 32)
        // + 被动「无法承受的爱」(初始 6 点防御力;受到伤害获得 1 层「爱」,每 30 秒最多 1 层;
        // 初始上限 4 层,装备时初始 2 层;每层爱攻击力 +1、防御力 -1(最低 0),爱 > 4 时最大生命 +(爱 - 4))
        // + 备注「一心同体」(同队有超天酱时,该超天酱玩家获 6 点防御;她受敌对伤害 ⇒ 队内每个地雷女各 +1 爱)。
        // 计数器读**已同步附件** AME_LOVE_LAYERS / AME_LOVE_CAP。
        if (stack.is(ModItems.AME_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.ame.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.ame_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.ame.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.ame_passive",
                    SignSkillUpgrade.AME_BASE_DEFENSE.value(stack, AmeSignItem.BASE_DEFENSE));
            // 备注「一心同体」:与「超天酱立牌」联动,置于备注区(紫色,无标题)
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.ame_note");
            Player ameViewer = event.getEntity() instanceof Player ap ? ap : null;
            if (ameViewer != null) {
                addSignCounter(tooltip, "tooltip.astral_dice.sign.ame_love_layers",
                        ModAttachments.getAmeLoveLayers(ameViewer),
                        com.merlinkitsune.astral_dice.item.sign.AmeSignItem.getLoveCap(ameViewer));
            }
        }
        if (stack.is(ModItems.NARDIS_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.nardis.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.nardis_active",
                    SignSkillUpgrade.NARDIS_TEMPORARY_CARDS.value(stack, TemporaryCardUtil.MIN_FREE_SLOTS_TO_CAST));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.nardis.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.nardis_passive");
        }
        // 蛟龙立牌(mamushi):主动「连锁反应」(非选择器类;12 格或同维度全体、32 人上限)
        // + 被动「湖沼之王」(给他人发牌按受益人去重计觉醒、单次封顶 3 层、8 层进真龙形态)。
        // 动态计数器照大当家 fen_recharge 的 addSignCounter 写法。
        // 真龙形态标注行只在觉醒达阈值时出现:判据用**已同步**的觉醒层数(客户端 tooltip 不发起 Curios 调用)。
        if (stack.is(ModItems.MAMUSHI_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.mamushi.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.mamushi_active",
                    SignSkillUpgrade.MAMUSHI_MORTAL_RANGE.value(stack, (int) MamushiSignItem.ACTIVE_RANGE));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.mamushi.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.mamushi_passive");
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.mamushi_note");
            if (event.getEntity() instanceof Player p) {
                // 「觉醒」计数器在进入真龙形态后**已失效** ⇒ 不再显示该行,只留「真龙形态」标注。
                // 判据用**已同步**的觉醒层数(客户端 tooltip 不发起 Curios 调用)。
                int mamushiAwaken =
                        com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.getAwakening(p);
                if (mamushiAwaken >= com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.AWAKEN_MAX) {
                    tooltip.add(tt("tooltip.astral_dice.sign.mamushi_dragon_form")
                            .withStyle(ChatFormatting.GOLD));
                } else {
                    addSignCounter(tooltip, "tooltip.astral_dice.sign.mamushi_awaken",
                            mamushiAwaken,
                            com.merlinkitsune.astral_dice.item.sign.MamushiSignItem.AWAKEN_MAX);
                }
            }
        }
        // 金鲤立牌(souri):主动「把酒言欢」放置葫芦饮/仙酿 + 自身金鳞/反击;被动「不醉不归」。
        if (stack.is(ModItems.SOURI_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.souri.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.souri_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.souri.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.souri_passive");
            int counterDamage = SignSkillUpgrade.SOURI_COUNTER_DAMAGE.value(stack, 0);
            if (counterDamage > 0) addSignLines(tooltip, "tooltip.astral_dice.sign.souri_passive.counter_damage", counterDamage);
            Player souriViewer = event.getEntity() instanceof Player sv ? sv : null;
            // 备注区(浅紫、无标题):金鳞 / 金鲤化龙 / 葫芦饮 / 仙酿 的数值口径
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.souri_note");
            // 联动「留给你的」:与备注之间留空行
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.souri_link");
            // 状态行置于最底部、上方留空行:化龙前显示「金鳞」层数,化龙后只显示「金鲤化龙」
            if (souriViewer != null) {
                if (SouriSignManager.hasDragon(souriViewer)) {
                    tooltip.add(Component.empty());
                    tooltip.add(tt("tooltip.astral_dice.sign.souri_dragon_form")
                            .withStyle(ChatFormatting.GOLD));
                } else {
                    addSignCounter(tooltip, "tooltip.astral_dice.sign.souri_gold_scale",
                            SouriSignManager.getGoldScales(souriViewer),
                            SouriSignManager.GOLD_SCALE_MAX);
                }
            }
        }
        // 小猎手立牌(inkshadow,稀有):主动「暗影之门」放两端传送门 + 被动「双生之影」攻击叠加。
        if (stack.is(ModItems.INKSHADOW_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.inkshadow.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.inkshadow_active");
            if (SignSkillUpgrade.INKSHADOW_INVISIBILITY.value(stack, 0) > 0) {
                addSignLines(tooltip, "tooltip.astral_dice.sign.inkshadow_active.invisibility");
            }
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.inkshadow.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.inkshadow_passive");
        }
        // 少主立牌(al,史诗):主动「强者怜悯」(选一名类玩家目标 + 选 1~3 张卡牌送给他,自己扣除,
        // 每张换 2 星币) + 被动「双赢」分两个触发面:①给牌(任何走发牌漏斗的给牌)双方各 +1 星光;
        // ②对目标使用主动技能后双方筹码 -5(下限 5)+ 各一次刷新;另:每 4 层星光 +1 攻/+1 防。
        if (stack.is(ModItems.AL_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.al.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.al_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.al.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.al_passive",
                    SignSkillUpgrade.AL_GIFT_STARLIGHT.value(stack, AlSignItem.STARLIGHT_PER_GIFT), AlSignItem.STARLIGHT_PER_GIFT);
        }
        // 机械师立牌(megas):主动「轨道轰炸」(选择器类——指定 1 个敌对目标 => 立即消耗物品栏全部手牌⇒
        // 以目标为中心 12 格范围轰炸；次数 = min(消耗卡牌数 / 2, 10)、单次基础 2 伤 + 所消耗战斗牌费用总和 ×2)
        // + 被动「物资补充」(手牌 < 6 张时每 1:00 自动获得 1 张随机卡牌)。
        // 本立牌**无玩家级动态计数器**(「精准打击」的层数挂在**怪物**身上,不是玩家)，故只出
        if (stack.is(ModItems.MEGAS_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.megas.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.megas_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.megas.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.megas_passive",
                    SignSkillUpgrade.MEGAS_PRECISION_CARDS.value(stack, OrbitalBombardmentManager.PRECISION_THRESHOLD));
            // 独立变量名(同 hannaViewer / sherryViewer)：1.20.1 是 Java 17，模式变量
            // 作用域比 1.21.1/26.1.2 严格 ⇒ 用共名 `p` 会与外层冲突(实测编译报
            // 「模式类型 Player 是表达式类型 Player 的子类型」)。
            Player megasViewer = event.getEntity() instanceof Player mp ? mp : null;
        }
        // 怪力乱神立牌(lingling):主动「能量突击」(瞬时:立即获得 1 张「强化拒止」+ 施加「能量突击」效果
        // 1:00,期间每 10t 按**有效充能层数**(真实充能 + 吸附目标数,夹上限)刷新攻击力 / 移速修饰符)
        // + 被动「拦截者」(首次装备发 2 张「强化拒止」;拾取 / 购买 / 手持的「路障」⇒「强化拒止」;
        // 「强化拒止」每控制一个新目标提供 1 层额外充能,单座最多 5 层;攻击被吸附目标 +5 伤害,不分归属)
        // + 备注「路障回流」(充能上限 20 层;手持「路障」自动转换、丢出的「强化拒止」落地变回「路障」)。
        // 本立牌**无玩家级动态计数器**(有效层数已在主动动作栏播报,不重复进 tooltip),故只出
        if (stack.is(ModItems.LINGLING_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.lingling.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.lingling_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.lingling.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.lingling_passive",
                    RepulsionEntity.MAX_CHARGE_STACKS);
            int repulsionPlays = SignSkillUpgrade.LINGLING_REPULSION_PLAYS.value(stack, 0);
            if (repulsionPlays > 0) addSignLines(tooltip, "tooltip.astral_dice.sign.lingling_passive.repulsion_plays", repulsionPlays);
            // 备注区(浅紫 §d、无标题、无列表符号):补充口径统一放这里,按 spec §6.6 用 addSignNoteLines
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.lingling_note");
            // 独立变量名(同 megasViewer):避免与其它块的模式变量重名
            Player linglingViewer = event.getEntity() instanceof Player llp ? llp : null;
        }
        // 调酒师立牌(jill):主动「调制人生」(选目标玩家 + 选 3 张卡牌调制,按放置顺序依次对目标施加
        // 效果,随后消耗卡牌并重新获得 3 张随机卡牌) + 被动「改变生活」(三张牌全部同类型 ⇒ 自身与
        // 目标获得 迅捷 II 1:00,否则各得 3 星币)。本立牌**无玩家级动态计数器** ⇒ 只出「按键提示 +
        // 主动技能名/描述 + 被动技能名/描述 + 冷却行」四段。
        if (stack.is(ModItems.JILL_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.jill.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.jill_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.jill.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.jill_passive",
                    formatMmSs(SignSkillUpgrade.JILL_SPEED_TICKS.value(stack, 1_200) / 20));
        }
        // 多萝西立牌(dorothy):主动「真正的我」(传送到目标身边安全落点;1:00 内经过友方玩家使双方
        // +1 攻击力,每 10 秒一次、每人一次;【温暖】满 5 层时消耗全部层数换取「当前防御力」点攻击力
        // 1:00) + 被动「交际花」(每次有效治疗获得【温暖】:默认 +1 层,瞬间治疗 / 生命恢复按效果等级;
        // 每层防御力 +1;路过友方玩家时双方恢复 2 点生命)。【温暖】层数已在效果栏展示,不重复进 tooltip。
        if (stack.is(ModItems.DOROTHY_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.dorothy.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.dorothy_active");
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.dorothy.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.dorothy_passive",
                    SignSkillUpgrade.DOROTHY_PASS_HEAL.value(stack, 2));
        }
        // 修女立牌(alana):主动「铁处女」(持续时间随等级变化) + 被动「鼓起勇气」
        // (每次骰神赐福 +5 攻击力;期间单次受击 >10 点立即移除全部加成;赐福结束始终移除)。
        if (stack.is(ModItems.ALANA_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.alana.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.alana_active",
                    formatMmSs(SignSkillUpgrade.ALANA_ACTIVE_TICKS.value(stack, AlanaSignItem.IRON_MAIDEN_TICKS) / 20));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.alana.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.alana_passive", AlanaSignItem.PASSIVE_DAMAGE_THRESHOLD);
        }
        // 魔渊幼体立牌(sykes,传奇):主动「魔域转化」放魔渊触须 / 被动「触须深渊」渊蚀印记
        if (stack.is(ModItems.SYKES_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.sykes.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.sykes_active",
                    SignSkillUpgrade.SYKES_TENTACLE_TICKS.value(stack, SykeTentacleEntity.ATTACK_INTERVAL_TICKS) / 20,
                    SignSkillUpgrade.SYKES_AGGRO_RADIUS.value(stack, (int) SykeTentacleEntity.AGGRO_RADIUS));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.sykes.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.sykes_passive");
            // 备注区：魔渊触须效果说明（紫色、无列表符号，由 addSignNoteLines 渲染）
            tooltip.add(Component.empty());
            addSignNoteLines(tooltip, "tooltip.astral_dice.sign.sykes_note");
        }
        // 垃圾桶立牌(z3000,稀有):主动「过来把你」拖拽 / 被动「回收利用」冷却与攻击成长
        if (stack.is(ModItems.Z3000_SIGN.get())) {
            addSignActiveTitle(tooltip, "tooltip.astral_dice.sign.z3000.active");
            addSignLines(tooltip, "tooltip.astral_dice.sign.z3000_active",
                    SignSkillUpgrade.Z3000_DRAG_DAMAGE.value(stack, (int) Z3000SignItem.ACTIVE_DAMAGE));
            addSignPassiveTitle(tooltip, "tooltip.astral_dice.sign.z3000.passive");
            addSignLines(tooltip, "tooltip.astral_dice.sign.z3000_passive", Z3000SignItem.COOLDOWN_REDUCTION_PERCENT);
            Player z3000Viewer = event.getEntity() instanceof Player zp ? zp : null;
            if (z3000Viewer != null) {
                addSignCounter(tooltip, "tooltip.astral_dice.sign.z3000_status",
                        Math.min(Z3000SignItem.ATTACK_CAP, ModAttachments.getZ3000AttackStacks(z3000Viewer)), Z3000SignItem.ATTACK_CAP,
                        ModAttachments.getZ3000HealthyKills(z3000Viewer) % 2);
            }
        }
        // 符卡-福 / 符卡-祸(风水师立牌专属效果牌);键名 = 规格 §2.6 冻结值
        // (tooltip.astral_dice.fu_card / tooltip.astral_dice.huo_card)
        if (stack.is(ModItems.FU_CARD.get())) {
            addCardLines(tooltip, "tooltip.astral_dice.fu_card",
                    com.merlinkitsune.astral_dice.item.card.FuCardItem.HEAL_AMOUNT);
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("tooltip.astral_dice.card.exclusive_owner")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        if (stack.is(ModItems.HUO_CARD.get())) {
            tooltip.add(tt("tooltip.astral_dice.huo_card",
                            (int) com.merlinkitsune.astral_dice.item.card.HuoCardItem.hitDamage(player) + DragonSkill.shownBonus(player))
                    .withStyle(ChatFormatting.GRAY));
            tooltip.add(tt("tooltip.astral_dice.huo_card_curse")
                    .withStyle(ChatFormatting.GRAY));
            addEffectCardPlayCountTooltip(tooltip, player);
            tooltip.add(Component.translatable("tooltip.astral_dice.card.effect_cooldown",
                            effectCardCooldownSeconds(player))
                    .withStyle(ChatFormatting.RED));
            tooltip.add(Component.translatable("tooltip.astral_dice.card.exclusive_owner")
                    .withStyle(ChatFormatting.DARK_PURPLE));
        }
        var chipScope = AddonChipRegistry.equipScope(stack);
        if (chipScope == ChipEquipScope.OWNER_ONLY) {
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.equip_scope.owner_only")
                    .withStyle(ChatFormatting.GOLD));
        } else if (chipScope == ChipEquipScope.MAID_ONLY) {
            tooltip.add(Component.translatable("tooltip.astral_dice.chip.equip_scope.maid_only")
                    .withStyle(ChatFormatting.AQUA));
        }
        if (sign) {
            itemTooltip.addAll(Math.min(1, itemTooltip.size()), tooltip);
        }
    }

    /** 冷却中显示剩余秒数，空闲时预览下次出牌的公共冷却。 */
    private static long effectCardCooldownSeconds(Player player) {
        if (player == null) return EffectCardPeriod.COOLDOWN_SECONDS;
        if (EffectCardPeriod.isCooldownActive(player)) {
            return EffectCardPeriod.getRemainingBlockSeconds(player);
        }
        return Math.max(1L, EffectCardPeriod.cooldownTicks(player) / 20L);
    }

}
