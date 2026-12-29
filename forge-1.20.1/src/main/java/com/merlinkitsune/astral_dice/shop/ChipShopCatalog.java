package com.merlinkitsune.astral_dice.shop;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import com.merlinkitsune.astral_dice.data.ShopData;
import com.merlinkitsune.starengine.api.astral.chip.AddonChipSpec;
import com.merlinkitsune.starengine.api.content.chip.ChipCategory;
import com.merlinkitsune.starengine.api.content.chip.ChipSchool;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;

/**
 * 筹码商店的**静态池与全部冻结常量**（判据正本 = {@code docs/chip-shop-logic-plan.md} §1 / §2）。
 *
 * <p><b>池 = 70 枚</b>：{@code ModItems} 中除 {@code blank_chip}（合成材料，不入池、也不参与「已拥有」判定）
 * 之外的**全部** {@code *_chip} 物品；品质分布 稀有 19 / 史诗 30 / 传奇 21（已与 {@code ModItems} 的
 * {@code AstralRarities} 逐条交叉核对一致）。品质码 1/2/3 的档位口径（rare/epic/legendary）与 {@code ChipShopClientState#qualityFrameIndexOf}
 * 的返回值一致（两者互不调用：品质码由服务端按候选现算、经 DataSlot 同步），**永不出现普通 / 巅峰 / 奇特**（R20）；
 * 2026-10-22 起屏幕恢复绘制品质外框（{@code chipshop_quality_1/2/3} 回到绘制路径；2026-10-21 的「无边框」只针对图标素材本身）。
 *
 * 流派由物品标签决定，目录中的声明用于注册时的元数据。
 * <b>类别</b>（{@link Category}）是商店「上次购买类别加成」用的五分类。两者都必须**每枚恰一类**（G10）。
 *
 * <p><b>常数一律 {@code public static final}，不做配置项</b>：
 * <ul>
 *   <li>品质概率和加权系数由 AstralDiceApi 提供。</li>
 *   <li>{@link #PRICE_INITIAL}/{@link #PRICE_STEP}/{@link #PRICE_MAX} = 10/5/100；
 *       {@link #REFRESH_INITIAL}/{@link #REFRESH_MAX}/{@link #REFRESH_REGEN_TICKS} = 3/5/36000。</li>
 * </ul>
 *
 * <p><b>图标路径一律 ASCII</b>：素材原文件名是中文（{@code ATM机.png}），而 {@code ResourceLocation}
 * 只接受 {@code [a-z0-9/._-]} ⇒ 入库时**按筹码 id 重命名**为
 * {@code assets/astral_dice/textures/gui/chip_shop/chips/<chip_id>.png}，故本类里**没有任何中文字面量**。
 * <p><b>平台差异（forge-1.20.1）</b>：贴图/物品 id 定位用 {@code new ResourceLocation(MODID, path)} —— 与 1.21.1
 * 蓝本的 {@code ResourceLocation.fromNamespaceAndPath(MODID, path)} 语义等价，取的是**本线既有
 * {@code block/CardShopBlock} 一族的写法**。⚠️ 不得写成「1.20.1 没有 fromNamespaceAndPath」——这句话只在 47.4.x 上
 * 成立；自 2026-11-05 用户裁决把本线降到 **Forge 47.1.47**（47.1 线末版）后，该方法在编译期就不可见
 * （它在 47.4.0 才被回填），全仓已统一退回二参构造，47.1 线也**不得**再写二参构造的 @deprecated 注解说明。
 * 其余常量与池表逐字同源（守门按字面校验，见 {@code scripts/verify/verify_chip_shop_ui.py} G9/G10/G11/G17/G18）。
 */
public final class ChipShopCatalog {

    private static final Logger LOGGER = LoggerFactory.getLogger(ChipShopCatalog.class);

    /** 货位数（条带 cell1..cell3） */
    public static final int OFFER_COUNT = 3;


    /** 品质码：稀有 / 史诗 / 传奇（= 品质外框 quality_1/2/3 的序号） */
    public static final int TIER_RARE = 1;
    public static final int TIER_EPIC = 2;
    public static final int TIER_LEGENDARY = 3;

    /** 价格 = min(PRICE_MAX, PRICE_INITIAL + PRICE_STEP × 累计购买次数) */
    public static final int PRICE_INITIAL = 10;
    public static final int PRICE_STEP = 5;
    public static final int PRICE_MAX = 100;

    /**
     * 刷新次数：初值 / 普通发放上限 / 历史恢复周期（36000 ticks = 30:00）。
     *
     * <p>⚠️ {@code REFRESH_REGEN_TICKS} 自 2026-10-24 起是**存档 / 冻结测试兼容常量**：时间驱动的自动恢复
     * （原服务端 tick 恢复器）已按用户裁决删除，产品内**没有任何自动恢复消费者**；
     * 旧存档的 {@code regen_anchor} 与冻结测试资产仍按此周期读写。
     * 立牌升级奖励直接累加到余额，可超过 {@link #REFRESH_MAX}。
     */
    public static final int REFRESH_INITIAL = 3;
    public static final int REFRESH_MAX = 5;
    public static final int REFRESH_REGEN_TICKS = 36000;

    /** 筹码图标的贴图目录（相对 {@code assets/astral_dice/}） */
    public static final String ICON_DIR = "textures/gui/chip_shop/chips/";

    /** 流派 */
    public enum School {
        /** 星光 */
        STARLIGHT,
        /** 治愈 */
        HEALING,
        /** 标记 */
        MARK,
        /** 充能 */
        CHARGE,
        /** 泛用 */
        GENERIC;

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Optional<School> byKey(String key) {
            if (key == null) {
                return Optional.empty();
            }
            for (School value : values()) {
                if (value.key().equals(key)) {
                    return Optional.of(value);
                }
            }
            return Optional.empty();
        }
    }

    /** 类别（商店「上次购买类别」加成用；每枚筹码恰一类） */
    public enum Category {
        /** 攻击力 */
        ATTACK,
        /** 强化 */
        REINFORCE,
        /** 辅助 */
        SUPPORT,
        /** 治疗 */
        HEAL,
        /** 经济 */
        ECONOMY;

        public String key() {
            return name().toLowerCase(Locale.ROOT);
        }

        public static Optional<Category> byKey(String key) {
            if (key == null) {
                return Optional.empty();
            }
            for (Category value : values()) {
                if (value.key().equals(key)) {
                    return Optional.of(value);
                }
            }
            return Optional.empty();
        }
    }

    /** 池内一枚筹码：id（内置为物品路径，附属为 {@code namespace:path}）、品质码、流派、类别 */
    public record Entry(String id, int tier, School school, Category category) {

        public String namespace() {
            int colon = id.indexOf(':');
            return colon > 0 ? id.substring(0, colon) : AstralDiceMod.MODID;
        }

        public String path() {
            int colon = id.indexOf(':');
            return colon > 0 ? id.substring(colon + 1) : id;
        }

        public ResourceLocation itemId() {
            return new ResourceLocation(namespace(), path());
        }

        /** 物品（注册表缺失时退化为 {@code minecraft:air}，不抛异常 —— 便于旧存档 / 裁剪线安全降级） */
        public Item item() {
            return BuiltInRegistries.ITEM.getOptional(itemId()).orElse(Items.AIR);
        }

        public ItemStack stack() {
            return new ItemStack(item());
        }

        /** 图标贴图路径（相对对应命名空间 {@code assets/<ns>/}，一律 ASCII） */
        public String iconPath() {
            AddonChipSpec spec = AddonChipRegistry.findById(id).orElse(null);
            if (spec != null) {
                String tex = spec.shopIconTexture();
                int colon = tex.indexOf(':');
                return colon > 0 ? tex.substring(colon + 1) : tex;
            }
            return ICON_DIR + path() + ".png";
        }

        /** 图标 ResourceLocation（客户端 blit 用；支持附属自定义命名空间路径） */
        public ResourceLocation iconLocation() {
            AddonChipSpec spec = AddonChipRegistry.findById(id).orElse(null);
            if (spec != null) {
                String tex = spec.shopIconTexture();
                String normalized = tex.indexOf(':') > 0 ? tex : namespace() + ":" + tex;
                ResourceLocation parsed = ResourceLocation.tryParse(normalized);
                if (parsed != null) {
                    return parsed;
                }
            }
            return new ResourceLocation(namespace(), ICON_DIR + path() + ".png");
        }
    }

    /** 按筹码流派排列商店的默认候选。 */
    private static final List<Entry> DEFAULT_POOL = List.of(
            e("atm_chip", TIER_RARE, School.STARLIGHT, Category.ECONOMY),
            e("bank_card_high_chip", TIER_EPIC, School.STARLIGHT, Category.ECONOMY),
            e("bank_card_low_chip", TIER_RARE, School.STARLIGHT, Category.ECONOMY),
            e("bank_card_unlimited_chip", TIER_LEGENDARY, School.STARLIGHT, Category.ECONOMY),
            e("eight_sided_dice_chip", TIER_RARE, School.STARLIGHT, Category.ECONOMY),
            e("extra_battery_chip", TIER_EPIC, School.GENERIC, Category.SUPPORT),
            e("flashlight_burst_chip", TIER_LEGENDARY, School.STARLIGHT, Category.ATTACK),
            e("flashlight_chip", TIER_EPIC, School.STARLIGHT, Category.ATTACK),
            e("fortune_stick_chip", TIER_EPIC, School.STARLIGHT, Category.ATTACK),
            e("golden_shooting_star_chip", TIER_LEGENDARY, School.STARLIGHT, Category.ATTACK),
            e("purple_shooting_star_chip", TIER_EPIC, School.STARLIGHT, Category.ATTACK),
            e("star_coin_hammer_chip", TIER_LEGENDARY, School.STARLIGHT, Category.ATTACK),
            e("abyss_reagent_chip", TIER_EPIC, School.HEALING, Category.HEAL),
            e("big_bowl_stew_chip", TIER_LEGENDARY, School.HEALING, Category.HEAL),
            e("buffer_shield_chip", TIER_RARE, School.HEALING, Category.HEAL),
            e("candy_chip", TIER_EPIC, School.HEALING, Category.HEAL),
            e("cutter_blade_chip", TIER_LEGENDARY, School.HEALING, Category.ATTACK),
            e("cutter_chip", TIER_EPIC, School.HEALING, Category.ATTACK),
            e("friendship_badge_chip", TIER_EPIC, School.HEALING, Category.HEAL),
            e("medkit_complete_chip", TIER_LEGENDARY, School.HEALING, Category.HEAL),
            e("medkit_emergency_chip", TIER_RARE, School.HEALING, Category.HEAL),
            e("vitamin_pill_chip", TIER_EPIC, School.HEALING, Category.HEAL),
            e("eagle_scope_chip", TIER_LEGENDARY, School.MARK, Category.ATTACK),
            e("hand_fan_big_chip", TIER_EPIC, School.MARK, Category.SUPPORT),
            e("hand_fan_small_chip", TIER_RARE, School.MARK, Category.SUPPORT),
            e("magic_quiver_chip", TIER_EPIC, School.MARK, Category.SUPPORT),
            e("marker_sprayer_chip", TIER_RARE, School.MARK, Category.SUPPORT),
            e("ninja_star_chip", TIER_LEGENDARY, School.MARK, Category.ATTACK),
            e("scope_chip", TIER_EPIC, School.MARK, Category.ATTACK),
            e("sensor_chip", TIER_RARE, School.MARK, Category.SUPPORT),
            e("target_chip", TIER_RARE, School.MARK, Category.ATTACK),
            e("advanced_peripherals_chip", TIER_EPIC, School.CHARGE, Category.ATTACK),
            e("airbag_chip", TIER_EPIC, School.CHARGE, Category.SUPPORT),
            e("current_core_chip", TIER_EPIC, School.CHARGE, Category.REINFORCE),
            e("electric_glove_chip", TIER_EPIC, School.CHARGE, Category.ATTACK),
            e("electric_sword_chip", TIER_RARE, School.CHARGE, Category.ATTACK),
            e("energy_recycler_chip", TIER_RARE, School.CHARGE, Category.REINFORCE),
            e("infinite_grid_chip", TIER_EPIC, School.CHARGE, Category.REINFORCE),
            e("perpetual_motion_chip", TIER_LEGENDARY, School.CHARGE, Category.REINFORCE),
            e("primordial_core_chip", TIER_LEGENDARY, School.CHARGE, Category.REINFORCE),
            e("railgun_chip", TIER_LEGENDARY, School.CHARGE, Category.ATTACK),
            e("warp_engine_chip", TIER_RARE, School.CHARGE, Category.REINFORCE),
            e("adrenaline_high_chip", TIER_LEGENDARY, School.GENERIC, Category.ATTACK),
            e("adrenaline_low_chip", TIER_EPIC, School.GENERIC, Category.ATTACK),
            e("big_backpack_chip", TIER_EPIC, School.GENERIC, Category.REINFORCE),
            e("bookmark_chip", TIER_RARE, School.GENERIC, Category.ATTACK),
            e("boxing_gloves_high_chip", TIER_LEGENDARY, School.GENERIC, Category.ATTACK),
            e("boxing_gloves_low_chip", TIER_RARE, School.GENERIC, Category.ATTACK),
            e("boxing_gloves_medium_chip", TIER_EPIC, School.GENERIC, Category.ATTACK),
            e("cursed_sword_chip", TIER_RARE, School.GENERIC, Category.ATTACK),
            e("magic_tome_chip", TIER_EPIC, School.GENERIC, Category.SUPPORT),
            e("member_recommendation_chip", TIER_RARE, School.GENERIC, Category.ECONOMY),
            e("moto_helmet_high_chip", TIER_LEGENDARY, School.GENERIC, Category.REINFORCE),
            e("moto_helmet_low_chip", TIER_RARE, School.GENERIC, Category.REINFORCE),
            e("moto_helmet_medium_chip", TIER_EPIC, School.GENERIC, Category.REINFORCE),
            e("perfect_branch_chip", TIER_LEGENDARY, School.GENERIC, Category.REINFORCE),
            e("piercing_gun_chip", TIER_LEGENDARY, School.GENERIC, Category.ATTACK),
            e("piggy_bank_chip", TIER_RARE, School.GENERIC, Category.ECONOMY),
            e("recurrence_chip", TIER_RARE, School.GENERIC, Category.ECONOMY),
            e("revenge_halberd_chip", TIER_EPIC, School.GENERIC, Category.ATTACK),
            e("sandwich_high_chip", TIER_LEGENDARY, School.GENERIC, Category.REINFORCE),
            e("sandwich_low_chip", TIER_RARE, School.GENERIC, Category.REINFORCE),
            e("sandwich_medium_chip", TIER_EPIC, School.GENERIC, Category.REINFORCE),
            e("satellite_chip", TIER_LEGENDARY, School.GENERIC, Category.SUPPORT),
            e("smart_watch_chip", TIER_EPIC, School.GENERIC, Category.SUPPORT),
            e("speed_skates_high_chip", TIER_LEGENDARY, School.GENERIC, Category.REINFORCE),
            e("speed_skates_low_chip", TIER_RARE, School.GENERIC, Category.REINFORCE),
            e("speed_skates_medium_chip", TIER_EPIC, School.GENERIC, Category.REINFORCE),
            e("sword_in_stone_epic_chip", TIER_EPIC, School.GENERIC, Category.ATTACK),
            e("sword_in_stone_legendary_chip", TIER_LEGENDARY, School.GENERIC, Category.ATTACK),
            e("elegant_feather_chip", TIER_RARE, School.GENERIC, Category.ATTACK),
            e("tea_cake_chip", TIER_RARE, School.GENERIC, Category.ATTACK),
            e("little_snake_plush_chip", TIER_EPIC, School.GENERIC, Category.REINFORCE),
            e("little_carp_plush_chip", TIER_EPIC, School.GENERIC, Category.ATTACK),
            e("surging_tide_charm_chip", TIER_RARE, School.GENERIC, Category.SUPPORT),
            e("psychedelic_seafood_soup_chip", TIER_RARE, School.GENERIC, Category.REINFORCE),
            e("ancient_staff_chip", TIER_EPIC, School.GENERIC, Category.SUPPORT),
            e("sword_shield_pendant_chip", TIER_EPIC, School.GENERIC, Category.REINFORCE),
            e("fine_sword_shield_chip", TIER_LEGENDARY, School.GENERIC, Category.ATTACK),
            e("dessert_flag_chip", TIER_LEGENDARY, School.GENERIC, Category.SUPPORT),
            e("whetstone_chip", TIER_EPIC, School.GENERIC, Category.ATTACK)
    );

    private static volatile List<Entry> basePool = DEFAULT_POOL;
    private static volatile int lastAddonVersion = -1;
    private static volatile List<Entry> activePool = DEFAULT_POOL;
    private static volatile Map<String, Entry> activeIndex = buildIndex(DEFAULT_POOL);

    private ChipShopCatalog() {
    }

    private static Entry e(String id, int tier, School school, Category category) {
        return new Entry(id, tier, school, category);
    }

    private static String canonicalId(String raw) {
        if (raw == null) {
            return null;
        }
        String prefix = AstralDiceMod.MODID + ":";
        if (raw.startsWith(prefix) && raw.length() > prefix.length()) {
            return raw.substring(prefix.length());
        }
        return raw;
    }

    private static School mapSchool(ChipSchool school) {
        return School.byKey(school.name().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("Unknown chip school: " + school));
    }

    private static Category mapCategory(ChipCategory category) {
        return Category.byKey(category.name().toLowerCase(Locale.ROOT))
                .orElseThrow(() -> new IllegalArgumentException("Unknown chip category: " + category));
    }

    private static Map<String, Entry> buildIndex(List<Entry> pool) {
        Map<String, Entry> map = new LinkedHashMap<>();
        for (Entry entry : pool) {
            map.put(entry.id(), entry);
        }
        return Map.copyOf(map);
    }

    private static void syncAddonPool() {
        int ver = AddonChipRegistry.version();
        if (ver != lastAddonVersion) {
            synchronized (ChipShopCatalog.class) {
                if (ver != lastAddonVersion) {
                    rebuildLocked(basePool, ver);
                }
            }
        }
    }

    private static void rebuildLocked(List<Entry> base, int addonVersion) {
        List<AddonChipSpec> addons = AddonChipRegistry.all();
        if (addons.isEmpty()) {
            activePool = base;
            activeIndex = buildIndex(base);
            lastAddonVersion = addonVersion;
            return;
        }
        List<Entry> merged = new ArrayList<>(base.size() + addons.size());
        Map<String, Entry> index = new LinkedHashMap<>(base.size() + addons.size());
        Set<String> seen = new HashSet<>(base.size() + addons.size());
        for (Entry entry : base) {
            String cid = canonicalId(entry.id());
            if (!seen.add(cid)) {
                LOGGER.warn("[astral_dice] Skipping duplicate chip id in ChipShopCatalog: {}", entry.id());
                continue;
            }
            Entry normalized = cid.equals(entry.id()) ? entry : new Entry(cid, entry.tier(), entry.school(), entry.category());
            merged.add(normalized);
            index.put(cid, normalized);
        }
        for (AddonChipSpec spec : addons) {
            String cid = canonicalId(spec.itemId());
            if (!seen.add(cid)) {
                LOGGER.warn("[astral_dice] Skipping duplicate addon chip id in ChipShopCatalog: {}", spec.itemId());
                continue;
            }
            Entry entry = new Entry(cid, spec.tier(), mapSchool(spec.school()), mapCategory(spec.category()));
            index.put(cid, entry);
            if (spec.weight() > 0) {
                merged.add(entry);
            }
        }
        activePool = List.copyOf(merged);
        activeIndex = Map.copyOf(index);
        lastAddonVersion = addonVersion;
    }

    /** 应用数据包池；空列表或全部非法时恢复内置 81 枚池，并增量合并已注册附属筹码。 */
    public static synchronized void applyData(ShopData data) {
        List<Entry> next = new ArrayList<>();
        if (data != null) {
            for (ShopData.Chip chip : data.chips()) {
                School school = School.byKey(chip.school()).orElse(null);
                Category category = Category.byKey(chip.category()).orElse(null);
                if (school != null && category != null) {
                    next.add(new Entry(canonicalId(chip.id()), chip.tier(), school, category));
                }
            }
        }
        basePool = next.isEmpty() ? DEFAULT_POOL : List.copyOf(next);
        rebuildLocked(basePool, AddonChipRegistry.version());
    }

    /** id → 池内条目（未知 id 返回空，不抛异常；支持 {@code ns:path} 与内置省略前缀写法） */
    public static Optional<Entry> byId(String id) {
        if (id == null || id.isEmpty()) {
            return Optional.empty();
        }
        syncAddonPool();
        return Optional.ofNullable(activeIndex.get(canonicalId(id)));
    }

    /** 物品 → 池内条目（非筹码 / air 返回空） */
    public static Optional<Entry> byItem(Item item) {
        if (item == null || item == Items.AIR) {
            return Optional.empty();
        }
        ResourceLocation id = BuiltInRegistries.ITEM.getKey(item);
        if (id == null) {
            return Optional.empty();
        }
        if (AstralDiceMod.MODID.equals(id.getNamespace())) {
            return byId(id.getPath());
        }
        return byId(id.toString());
    }

    public static Optional<Entry> byStack(ItemStack stack) {
        return stack == null || stack.isEmpty() ? Optional.empty() : byItem(stack.getItem());
    }

    public static Optional<School> schoolOf(ItemStack stack) {
        return byStack(stack).map(entry -> ChipSchoolRules.schoolOf(stack));
    }

    public static Optional<Category> categoryOf(ItemStack stack) {
        return byStack(stack).map(Entry::category);
    }

    /** 价格（裁决 1：三格同价、无任何折扣路径） */
    public static int priceOf(int purchasedCount) {
        int count = Math.max(0, purchasedCount);
        return Math.min(PRICE_MAX, PRICE_INITIAL + PRICE_STEP * count);
    }

    /** 筹码商店候选池。 */
    public static List<Entry> entries() {
        syncAddonPool();
        return activePool;
    }

    /** 按品质码反查档位（1/2/3；异常返回 -1）。 */
    public static int tierOf(Entry entry) {
        return entry == null ? -1 : entry.tier();
    }
}
