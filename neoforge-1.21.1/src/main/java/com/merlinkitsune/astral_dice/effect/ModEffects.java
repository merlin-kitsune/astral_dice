package com.merlinkitsune.astral_dice.effect;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.effect.MobEffectCategory;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Collection;

public class ModEffects {
    public static final DeferredRegister<MobEffect> EFFECTS =
            DeferredRegister.create(Registries.MOB_EFFECT, AstralDiceMod.MODID);

    public static final DeferredHolder<MobEffect, MobEffect> KING_POWER =
            EFFECTS.register("king_power", KingPowerEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> BERSERK =
            EFFECTS.register("berserk", BerserkEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> UNWAVERING =
            EFFECTS.register("unwavering", UnwaveringEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> RALLY =
            EFFECTS.register("rally", RallyEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> HIRO_START_OVER =
            EFFECTS.register("hiro_start_over", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xB34258) {});

    public static final DeferredHolder<MobEffect, MobEffect> HIRO_INCORRECT =
            EFFECTS.register("hiro_incorrect", HiroIncorrectEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> HIRO_STEALTH =
            EFFECTS.register("hiro_stealth", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0x7F8392) {});

    public static final DeferredHolder<MobEffect, MobEffect> LUKA_UNSTOPPABLE =
            EFFECTS.register("luka_unstoppable", () -> new MobEffect(MobEffectCategory.BENEFICIAL, 0xFF7518) {});

    public static final DeferredHolder<MobEffect, MobEffect> DEEPSEEK_ORDER =
            EFFECTS.register("deepseek_order", () -> new AiSignEffect(MobEffectCategory.BENEFICIAL, 0x47B9EF));

    public static final DeferredHolder<MobEffect, MobEffect> CLAUDE_RESTRICTION =
            EFFECTS.register("claude_restriction", () -> new AiSignEffect(MobEffectCategory.HARMFUL, 0xFFB935));

    public static final DeferredHolder<MobEffect, MobEffect> CLAUDE_PERMIT =
            EFFECTS.register("claude_permit", () -> new AiSignEffect(MobEffectCategory.BENEFICIAL, 0xF39561));

    public static final DeferredHolder<MobEffect, MobEffect> GPT_SCALES =
            EFFECTS.register("gpt_scales", () -> new AiSignEffect(MobEffectCategory.BENEFICIAL, 0x32DDB8));

    public static final DeferredHolder<MobEffect, MobEffect> GEMINI_TWINS =
            EFFECTS.register("gemini_twins", () -> new AiSignEffect(MobEffectCategory.BENEFICIAL, 0x74A0FF));

    public static final DeferredHolder<MobEffect, MobEffect> CLAUDE_BAN =
            EFFECTS.register("claude_ban", ClaudeBanEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> EMA_BATTLE_GIFT =
            EFFECTS.register("ema_battle_gift", () -> new EmaGiftEffect(true));

    public static final DeferredHolder<MobEffect, MobEffect> EMA_SWIFT_GIFT =
            EFFECTS.register("ema_swift_gift", () -> new EmaGiftEffect(false));

    public static final DeferredHolder<MobEffect, MobEffect> MARKED =
            EFFECTS.register("marked", MarkedEffect::new);

    // 立牌状态指示器。
    public static final DeferredHolder<MobEffect, MobEffect> JILL_MIXED =
            EFFECTS.register("jill_mixed", com.merlinkitsune.astral_dice.effect.JillMixedEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> DOROTHY_WARMTH =
            EFFECTS.register("dorothy_warmth", com.merlinkitsune.astral_dice.effect.DorothyWarmthEffect::new);

    // 交际花(多萝西主动给队友的攻击力增益):固定 1:00,与主动窗口解耦
    public static final DeferredHolder<MobEffect, MobEffect> DOROTHY_SOCIALITE =
            EFFECTS.register("dorothy_socialite", com.merlinkitsune.astral_dice.effect.DorothySocialiteEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> ALANA_IRON_MAIDEN =
            EFFECTS.register("alana_iron_maiden", com.merlinkitsune.astral_dice.effect.AlanaIronMaidenEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> DEEPSEEK_FISHING =
            EFFECTS.register("deepseek_fishing", com.merlinkitsune.astral_dice.effect.DeepseekFishingEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> DICE_BLESSING =
            EFFECTS.register("dice_blessing", DiceBlessingEffect::new);

    // 石中剑-精良：圣剑守护（攻击力 +2 / 受到伤害 -2）
    public static final DeferredHolder<MobEffect, MobEffect> HOLY_SWORD_GUARD =
            EFFECTS.register("holy_sword_guard", com.merlinkitsune.astral_dice.effect.HolySwordGuardEffect::new);

    // 完美的树枝：超强精力（amplifier + 1 = 层数，最多 10 层）
    public static final DeferredHolder<MobEffect, MobEffect> SUPER_ENERGY =
            EFFECTS.register("super_energy", com.merlinkitsune.astral_dice.effect.SuperEnergyEffect::new);

    // 爆发(护法立牌 misaki 主动):持续 60 秒
    public static final DeferredHolder<MobEffect, MobEffect> MISAKI_BURST =
            EFFECTS.register("misaki_burst", MisakiBurstEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> LIVING_PAGE =
            EFFECTS.register("living_page", LivingPageEffect::new);

    // 清扫(扫地机立牌 jasmine 主动):迅捷+护甲惩罚,持续 1 分钟
    public static final DeferredHolder<MobEffect, MobEffect> JASMINE_SWEEP =
            EFFECTS.register("jasmine_sweep", JasmineSweepEffect::new);

    // 虚弱印记:目标受到的任意伤害 +10%(占星师立牌主动施加)
    public static final DeferredHolder<MobEffect, MobEffect> WEAK_MARK =
            EFFECTS.register("weak_mark", WeakMarkEffect::new);

    // 命运的指引:对带有虚弱印记的目标额外 +20% 伤害(持续 5:00)
    public static final DeferredHolder<MobEffect, MobEffect> FATE_GUIDANCE =
            EFFECTS.register("fate_guidance", FateGuidanceEffect::new);

    // 汲取(吸血鬼立牌 papara 主动):攻击与受伤时按骰神赐福最终伤害/受到伤害的一半恢复生命
    public static final DeferredHolder<MobEffect, MobEffect> PAPARA_BITE =
            EFFECTS.register("papara_bite", PaparaBiteEffect::new);

    // 调查目标持续至死亡或被移除。
    public static final DeferredHolder<MobEffect, MobEffect> UNDERCOVER_INVESTIGATION =
            EFFECTS.register("undercover_investigation", UndercoverInvestigationEffect::new);

    // 隐匿调查指示器的 amplifier 为 0..3，实际增益由隐匿效果提供。
    public static final DeferredHolder<MobEffect, MobEffect> INVESTIGATION_BONUS =
            EFFECTS.register("investigation_bonus", InvestigationBonusEffect::new);

    // 隐匿(秘密侦探立牌「隐匿调查」，I / II / III 三级):刚获得时阻止敌对生物索敌，攻击任意其他目标后解除防索敌但增益保留至到期。
    // 图标为 images/隐匿.png（32×32，assets/astral_dice/textures/mob_effect/concealment.png）。
    public static final DeferredHolder<MobEffect, MobEffect> CONCEALMENT =
            EFFECTS.register("concealment", ConcealmentEffect::new);

    // 治愈:显示当前治愈点数(等级=层数,时长=距下次结算);由史莱姆立牌等维护
    public static final DeferredHolder<MobEffect, MobEffect> HEALING =
            EFFECTS.register("healing", HealingEffect::new);

    // 美工刀-初级状态:装备且满血时显示(加成生效中)
    public static final DeferredHolder<MobEffect, MobEffect> CUTTER_READY =
            EFFECTS.register("cutter_ready", () -> new CutterReadyEffect(0xE0E0E0));

    // 美工刀状态(R7 合并初级/锋利为单一图标,等级表示触发数量):装备且满血时显示
    public static final DeferredHolder<MobEffect, MobEffect> CUTTER_BLADE_READY =
            EFFECTS.register("cutter_blade_ready", () -> new CutterReadyEffect(0x4FC3F7));

    // 全力攻击状态(R8):佩戴骰子、处于骰神赐福且装备全力攻击卡时显示
    public static final DeferredHolder<MobEffect, MobEffect> FULL_POWER_ATTACK =
            EFFECTS.register("full_power_attack", () -> new ChipReadyEffect(0xFF7043));

    // 手电筒-强光状态:佩戴筹码、处于骰神赐福状态且星光 ≥ 4(确有加伤)时显示(加成生效中)
    public static final DeferredHolder<MobEffect, MobEffect> FLASHLIGHT_READY =
            EFFECTS.register("flashlight_ready", () -> new FlashlightReadyEffect(0xFFE082));

    // ── 伤害增加型筹码的「就位 / 生效中」指示器──
    // 口径：只要加成**可生效**就常驻显示，时长一律无限（不走倒计时）；
    //       显示条件由 PlayerTickEvents#updateChipBonusIndicators 每 tick 维护；
    //       图标 = images/<筹码名>.png 的逐字节副本（与既有状态图标同规格）。
    // 磨刀石：低血（≤50%）时攻击 +4 / 受伤 -2 生效中
    public static final DeferredHolder<MobEffect, MobEffect> WHETSTONE_READY =
            EFFECTS.register("whetstone_ready", () -> new ChipReadyEffect(0xCFD8DC));

    // 肾上腺素-一般：低血（≤50%）时攻防 +3 生效中
    public static final DeferredHolder<MobEffect, MobEffect> ADRENALINE_READY =
            EFFECTS.register("adrenaline_ready", () -> new ChipReadyEffect(0xA5D6A7));

    // 肾上腺素-高效：低血（≤50%）时攻防 +8 生效中
    public static final DeferredHolder<MobEffect, MobEffect> ADRENALINE_HIGH_READY =
            EFFECTS.register("adrenaline_high_ready", () -> new ChipReadyEffect(0x69F0AE));

    // 诅咒之剑：已累计攻击力加成（>0）时显示
    public static final DeferredHolder<MobEffect, MobEffect> CURSED_SWORD_READY =
            EFFECTS.register("cursed_sword_ready", () -> new ChipReadyEffect(0xB39DDB));

    // 电流剑：充能 ≥ 4（攻击力 +1 生效）时显示
    public static final DeferredHolder<MobEffect, MobEffect> ELECTRIC_SWORD_READY =
            EFFECTS.register("electric_sword_ready", () -> new ChipReadyEffect(0xFFF176));

    // ── 保命冷却指示器 ──
    // 保命触发后显示装备名称与冷却倒计时，由 PlayerTickEvents#updateProtectionCooldownIndicators 维护。

    // 安全气囊：致命伤害无效化触发后 1:00 冷却
    public static final DeferredHolder<MobEffect, MobEffect> AIRBAG_GUARD_CD =
            EFFECTS.register("airbag_guard_cd", () -> new ChipReadyEffect(0xFFB74D));

    // 末影骰子：保命传送触发后 5:00 冷却
    public static final DeferredHolder<MobEffect, MobEffect> ENDER_DICE_GUARD_CD =
            EFFECTS.register("ender_dice_guard_cd", () -> new ChipReadyEffect(0x80559D));

    // 立牌冷却：仅在佩戴立牌且处于主动技能冷却时显示，时长跟随当前立牌剩余冷却，摘牌即消失
    public static final DeferredHolder<MobEffect, MobEffect> SIGN_COOLDOWN =
            EFFECTS.register("sign_cooldown", () -> new MobEffect(MobEffectCategory.NEUTRAL, 0x8EA3B0) {});

    // 对怪激光的旧状态注册
    public static final DeferredHolder<MobEffect, MobEffect> MONSTER_LASER =
            EFFECTS.register("monster_laser", () -> new RangedBoostEffect(0xFF3D3D));

    // 对怪板砖的旧状态注册
    public static final DeferredHolder<MobEffect, MobEffect> MONSTER_BRICK =
            EFFECTS.register("monster_brick", () -> new RangedBoostEffect(0x8B4513));

    // 轨道炮的旧状态注册
    public static final DeferredHolder<MobEffect, MobEffect> ORBITAL_STRIKE =
            EFFECTS.register("orbital_strike", () -> new RangedBoostEffect(0x7B68EE));

    // 定向爆破的旧状态注册
    public static final DeferredHolder<MobEffect, MobEffect> DIRECTIONAL_BLAST =
            EFFECTS.register("directional_blast", () -> new RangedBoostEffect(0xFF8C00));

    // 魔法秘典:出牌计数(等级 = 当前第几张效果牌)
    public static final DeferredHolder<MobEffect, MobEffect> MAGIC_TOME_COUNT =
            EFFECTS.register("magic_tome_count", () -> new CounterEffect(0x7B68EE));

    // 战斗爽(大当家立牌 fen 主动):攻击力 +3,持续 1:00
    public static final DeferredHolder<MobEffect, MobEffect> FEN_FRENZY =
            EFFECTS.register("fen_frenzy", () -> new FenFrenzyEffect(0xFF4500));
    public static final DeferredHolder<MobEffect, MobEffect> FEN_SWIFTNESS =
            EFFECTS.register("fen_swiftness", StandSwiftnessEffect::new);
    public static final DeferredHolder<MobEffect, MobEffect> JILL_SWIFTNESS =
            EFFECTS.register("jill_swiftness", StandSwiftnessEffect::new);

    // 青之诅咒:护甲值 -20%(向下取整),盔甲韧性 -50%;暂未配置触发条件
    public static final DeferredHolder<MobEffect, MobEffect> BLUE_CURSE =
            EFFECTS.register("blue_curse", BlueCurseEffect::new);

    // 骇客立牌主动"远程侵入":攻击力加成(数值由附件提供)
    public static final DeferredHolder<MobEffect, MobEffect> NANCY_LU_HACK =
            EFFECTS.register("nancy_lu_hack", NancyLuHackEffect::new);

    // 复仇之戟:负面/诅咒效果触发攻击/防御加成时显示的标记效果(图标=复仇之戟自身图标)
    public static final DeferredHolder<MobEffect, MobEffect> REVENGE_HALBERD =
            EFFECTS.register("revenge_halberd", RevengeHalberdEffect::new);

    // 充能层数为 amplifier + 1，效果牌冷却上限由 ChargeManager 计算。
    public static final DeferredHolder<MobEffect, MobEffect> CHARGE =
            EFFECTS.register("charge", ChargeEffect::new);


    // 赋能(资源):层数 = amplifier+1;每消耗 1 层充能获得 1 层(原初核心筹码);
    // 每层攻击/防御 +1,每 0:30 减少 1 层(层数为 1 时直接归 0)
    public static final DeferredHolder<MobEffect, MobEffect> EMPOWER =
            EFFECTS.register("empower", EmpowerEffect::new);


    // 精密技巧沿用既有注册名以兼容存档。
    public static final DeferredHolder<MobEffect, MobEffect> WEAKNESS_REVEAL =
            EFFECTS.register("weakness_reveal", WeaknessRevealEffect::new);

    // 枪匠主动施加破绽，施加者命中时移除。
    public static final DeferredHolder<MobEffect, MobEffect> MOSES_BROKEN =
            EFFECTS.register("moses_broken", MosesBrokenEffect::new);

    // 嘲讽(肉弹战车立牌 pandaman 主动):目标只能攻击对其施加嘲讽的玩家
    public static final DeferredHolder<MobEffect, MobEffect> PANDAMAN_TAUNT =
            EFFECTS.register("pandaman_taunt", PandamanTauntEffect::new);

    // 鼠鼠护盾(游戏大师立牌 ren):3 黄心(6 点吸收)+ 抗性提升;黄心被打空即清空。
    // 本效果同时是「是否持有护盾」的唯一真值(客户端球形渲染以原生效果同步为条件源),
    // 并在 1.21.1 侧自带 MAX_ABSORPTION 修饰器(该版本 setAbsorptionAmount 会被属性钳制)。
    public static final DeferredHolder<MobEffect, MobEffect> REN_SHIELD =
            EFFECTS.register("ren_shield", RenShieldEffect::new);

    /** 「反击」:持续 10 秒的反击状态(由 CounterStateManager 管理;图标 = images/反击.png) */
    public static final DeferredHolder<MobEffect, MobEffect> REN_COUNTER =
            EFFECTS.register("ren_counter", RenCounterEffect::new);

    public static net.minecraft.core.Holder<MobEffect> control(com.merlinkitsune.astral_dice.item.sign.SignControls.Kind kind) {
        return switch (kind) {
            case SLOW -> net.minecraft.world.effect.MobEffects.MOVEMENT_SLOWDOWN;
            case TAUNT -> tauntEffect();
            case BROKEN -> MOSES_BROKEN;
            case INCORRECT -> HIRO_INCORRECT;
            case BAN -> CLAUDE_BAN;
            case RESTRICT -> CLAUDE_RESTRICTION;
        };
    }

    public static net.minecraft.core.Holder<MobEffect> precisionEffect() {
        return WEAKNESS_REVEAL;
    }

    public static boolean hasDiceBlessing(net.minecraft.world.entity.player.Player player) {
        return player.hasEffect(DICE_BLESSING);
    }

    public static net.minecraft.core.Holder<MobEffect> counterEffect() {
        return REN_COUNTER;
    }

    public static net.minecraft.core.Holder<MobEffect> tauntEffect() {
        return PANDAMAN_TAUNT;
    }

    /**
     * 「白泽赐福」(风水师立牌 zhao 主动):常驻时长的状态载体,持续到**下一次**骰神赐福结束才移除
     * (由玩家级 tick 的下降沿状态机判定)。无属性修饰符、无粒子;溢出治疗转化的攻击力另存玩家附件
     * ({@code ModAttachments#ZHAO_OVERFLOW_BONUS},余数在 {@code #ZHAO_OVERFLOW_REMAINDER})。
     * 图标 = {@code images/风水师立牌.png}(实装路径 {@code textures/mob_effect/zhao_blessing.png})。
     */
    public static final DeferredHolder<MobEffect, MobEffect> ZHAO_BLESSING =
            EFFECTS.register("zhao_blessing", ZhaoBlessingEffect::new);

    /**
     * 「厄运」(符卡-祸的层数镜像效果):层数 == 持有者当前符卡-祸张数(主物品栏口径);张数归 0 即移除。
     * 图标 = {@code images/厄运.png}(实装路径 {@code textures/mob_effect/misfortune.png})。
     */
    public static final DeferredHolder<MobEffect, MobEffect> MISFORTUNE =
            EFFECTS.register("misfortune", MisfortuneEffect::new);

    /**
     * 「降神」(教主立牌 teru 主动):施加在**被指定目标**身上的状态载体,持续到**该目标的下一次骰神赐福结束**
     * 才移除(由玩家级 tick 的下降沿状态机判定,见 {@code TeruSignItem#tick})。无属性修饰符;
     * 给施法者的 50% 攻防加成与狐光攻击基数另存目标侧附件。
     * 图标 = {@code images/教主立牌.png}(实装路径 {@code textures/mob_effect/teru_descent.png})。
     */
    public static final DeferredHolder<MobEffect, MobEffect> TERU_DESCENT =
            EFFECTS.register("teru_descent", TeruDescentEffect::new);

    /**
     * 「狐光」(教主立牌 teru 的资源层数镜像):层数 == 施法者附件 {@code TERU_HUGUANG_LAYERS}(上限 20);
     * 层数归 0 即移除。增层带两条防刷守卫(拾取不计层 + 装备按历史水位去重),见 {@code TeruSignItem}。
     * 图标 = {@code images/狐光.png}(实装路径 {@code textures/mob_effect/teru_huguang.png})。
     */
    public static final DeferredHolder<MobEffect, MobEffect> TERU_HUGUANG =
            EFFECTS.register("teru_huguang", HuguangEffect::new);

    /**
     * 「女王特权」(绿洲女王立牌 nardis 主动):**有限时长 3:00(3600 tick)** 的状态载体。
     * 它同时是「临时牌是否仍在有效期」的**唯一真值**(玩家级 tick 自检:有临时牌但无本效果 ⇒ 清空),
     * 并直接充当 HUD 计时器与图标(`showIcon=true`,图标 = 立牌贴图,见 {@link NardisPrivilegeEffect})。
     */
    public static final DeferredHolder<MobEffect, MobEffect> NARDIS_PRIVILEGE =
            EFFECTS.register("nardis_privilege", NardisPrivilegeEffect::new);

    /**
     * 「真龙形态」(蛟龙立牌 mamushi 的**锁存态**可见载体):{@code 佩戴立牌 && 觉醒 >= 8} 时常驻显示
     * (图标 = 立牌贴图),由 {@code MamushiSignItem#onCurioTick} 每 tick {@link MamushiDragonEffect#refresh}
     * 续期、条件不再成立时 {@link MamushiDragonEffect#remove} 移除。
     *
     * <p>时长 = {@link MobEffectInstance#INFINITE_DURATION}(原版真·无限时长,常驻),**不参与** {@code EffectTimerGuard} 的计时守卫
     * (守卫本身按 {@code INFINITE_THRESHOLD} 跳过无限时长效果,故无需任何登记;口径同 zhao 赐福 / teru 降神)。
     */
    public static final DeferredHolder<MobEffect, MobEffect> MAMUSHI_DRAGON =
            EFFECTS.register("mamushi_dragon", MamushiDragonEffect::new);

    /**
     * 「破防」(蛟龙立牌 mamushi 的专属战斗牌「龙之咆哮」命中时施加):护甲 {@code -8}
     * (1 防御 = 1÷护甲系数 护甲 ⇒ 怪物减 3.2 / 玩家减 2.4 点防御),时长 {@code 1200}(1:00);重复命中只刷新时长、不叠层(D8)。
     *
     * <p>属性修饰器见 {@link DragonRoarBreakEffect}(与「岿然不动」{@code +8} 的正值版取负,同源写法)。
     */
    public static final DeferredHolder<MobEffect, MobEffect> DRAGON_ROAR_BREAK =
            EFFECTS.register("dragon_roar_break", DragonRoarBreakEffect::new);

    /**
     * 本模组已注册的全部效果的**只读**视图(调试命令 {@code /astralparty cleareffect} 用)。
     *
     * <p>直接派生自 {@link #EFFECTS} 的注册条目视图——NeoForge 的 {@code getEntries()} 返回
     * {@code Collections.unmodifiableSet(entries.keySet())} 的**活视图**,故新增效果会自动纳入,
     * 不存在「忘记往清单里补一个」的漂移风险;同时**不改变任何既有注册语义**
     * (不新增、不重排、不延迟任何注册调用)。
     */
    // 推理时间(怪力侦探立牌 sherry 专属资源):层数真值在附件(带 copyOnDeath,死亡不清),
    // 本效果只做 HUD 镜像(层数 = amplifier + 1,图标 = 立牌同图)。
    public static final DeferredHolder<MobEffect, MobEffect> SHERRY_REASONING =
            EFFECTS.register("sherry_reasoning", SherryReasoningEffect::new);

    // 人偶制作(人偶师立牌 hanna 专属资源):层数真值在附件(不跨死亡),本效果只做 HUD 镜像
    // (层数 = amplifier + 1,上限 HannaSignItem.MAX_CRAFT = 7;图标 images/人偶制作.png)。
    public static final DeferredHolder<MobEffect, MobEffect> HANNA_DOLL_CRAFT =
            EFFECTS.register("hanna_doll_craft", HannaDollCraftEffect::new);

    // 人偶完成(人偶师立牌 hanna):「人偶制作」满 7 层后**归零转换**而来的常驻状态(用户 2026-09-21 裁决);
    // 无限时长、不登记 EffectTimerGuard(照 teru 狐光 / mamushi 真龙形态的口径);图标 images/人偶完成.png。
    public static final DeferredHolder<MobEffect, MobEffect> HANNA_DOLL_COMPLETE =
            EFFECTS.register("hanna_doll_complete", HannaDollCompleteEffect::new);

    // 魔女漂浮(人偶师立牌 hanna 主动):有限时长 1:00 = 1200 tick,移速 +20%(ADD_MULTIPLIED_TOTAL);
    // 掉落免疫 / 近战闪避 / 禁用末影珍珠三条语义在 HannaSignItem 的事件里;
    // 图标与立牌本体同图(textures/mob_effect/hanna_float.png 逐字节复制)。
    public static final DeferredHolder<MobEffect, MobEffect> HANNA_FLOAT =
            EFFECTS.register("hanna_float", HannaFloatEffect::new);

    /**
     * 「精准打击」(机械师立牌 megas 的轨道轰炸层数真值效果):每层使该目标受到的轨道轰炸伤害 +1,
     * 永久持续直到目标死亡(时长 MobEffectInstance.INFINITE_DURATION,由原版实体生命周期保证移除);
     * 层数 = amplifier + 1 = 该目标被轨道轰炸命中的次数。作用对象为 LivingEntity(怪物)。
     * 图标 = {@code images/精准打击.png}(实装路径 {@code textures/mob_effect/precision_strike.png})。
     */
    public static final DeferredHolder<MobEffect, MobEffect> PRECISION_STRIKE =
            EFFECTS.register("precision_strike", PrecisionStrikeEffect::new);

    /**
     * 「书页射程」(调查员立牌 rin 主动追加的状态;2026-10-03 用户裁决):持有期间**活体书页的目标选择
     * 距离 +50%**,有限时长 2:00({@link RinPageRangeEffect#DURATION_TICKS})。无属性修饰符、无粒子;
     * 加成唯一读取点 = {@code target/SelectorRangeModifiers}(与探天卫星筹码的常驻 +50% 相加,上限 64 格)。
     * 图标 = {@code textures/mob_effect/rin_page_range.png} = {@code images/调查员立牌.png}
     * ({@code textures/item/rin_sign.png} 同一张)**逐字节复制**(复用调查员本身图标,不自创)。
     */
    public static final DeferredHolder<MobEffect, MobEffect> RIN_PAGE_RANGE =
            EFFECTS.register("rin_page_range", RinPageRangeEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> RED_HEAT_WARNING =
            EFFECTS.register("red_heat_warning", RedHeatWarningEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> STORM_APPROACHING =
            EFFECTS.register("storm_approaching", StormApproachingEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> PROBLEM_DELIVERY =
            EFFECTS.register("problem_delivery", ProblemDeliveryEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> SHOP_BONANZA =
            EFFECTS.register("shop_bonanza", ShopBonanzaEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> MONEY_BOMB =
            EFFECTS.register("money_bomb", MoneyBombEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> RECURRENCE =
            EFFECTS.register("recurrence", RecurrenceEffect::new);


    // ── 超天酱立牌(kangel)+ 地雷女立牌(ame)（2026-10-16 冻结规格）──────────────────────

    /**
     * 「粉丝」(超天酱立牌 kangel 被动「小天使请安」):施加在**目标**身上的无限时长**标记**效果
     * (2026-10-17 起**只**承担这一种语义;佩戴者的计数指示器已拆到
     * {@link #KANGEL_FAN_INDICATOR})。
     *
     * <p>本效果不提供任何属性修饰符、不产生周期反噬;「该目标攻击佩戴者时伤害 −1」的判定落在
     * {@code event/ChipDamageHandler} 的固定点数减法段(读效果是否仍在**攻击者**身上 ——
     * 这是「是否粉丝」的唯一真值)。粉丝计数真值在附件 {@code ModAttachments#KANGEL_FAN_COUNT}
     * (上限 10、跨死亡保留、卸下清零)。
     * <b>无限时长</b>({@code MobEffectInstance.INFINITE_DURATION} ⇒ 目标死亡自然消失,不登记计时守卫)。
     * HARMFUL 配色(裁决 #5);图标 = {@code images/粉丝.png} 加金色描边的视觉变体
     * ({@code tools/gen_kangel_fan_indicator_texture.py} 生成;金色描边用来区分「目标标记」与佩戴者指示器)。
     */
    public static final DeferredHolder<MobEffect, MobEffect> KANGEL_FAN =
            EFFECTS.register("kangel_fan", KangelFanEffect::new);

    /**
     * 「粉丝数」(超天酱立牌 kangel 佩戴者的**计数指示器**;2026-10-17 由 {@link #KANGEL_FAN} 拆出):
     * {@code amplifier = 粉丝数 − 1}(**等级 = 粉丝数**)、无限时长、无属性修饰符、无粒子。
     *
     * <p>**不参与任何战斗判据** —— 只对佩戴者自己的 HUD 生效。拆 id 原因:两个超天酱互殴时,
     * 攻击方的指示器曾被 {@code hasEffect(kangel_fan)} 当成「她是粉丝」⇒ 误判 −1;
     * 被标记成粉丝的超天酱也会被自己的计数镜像清掉标记。施加点在
     * {@code item/sign/KangelSignItem}({@link KangelFanIndicatorEffect#mirrorCount})。
     * BENEFICIAL 配色;图标 = {@code images/粉丝.png} 原版逐字节复制(金色描边版归目标标记
     * {@link #KANGEL_FAN};本图标由 {@code tools/gen_kangel_fan_indicator_texture.py} 复制)。
     */
    public static final DeferredHolder<MobEffect, MobEffect> KANGEL_FAN_INDICATOR =
            EFFECTS.register("kangel_fan_indicator", KangelFanIndicatorEffect::new);

    /**
     * 「爱」(地雷女立牌 ame 被动「无法承受的爱」):**层数镜像效果**(层数 = {@code amplifier + 1});
     * 真值在附件 {@code ModAttachments#AME_LOVE_LAYERS}(上限 {@code AME_LOVE_CAP} 默认 4、最高 32);
     * 每层:骰战攻击力 +1、防御力 −1(最低 0)、爱 &gt; 4 时最大生命 + (爱 − 4)。
     * <b>无限时长、不走衰减链</b>(与「推理时间」{@link SherryReasoningEffect} 的唯一差异:
     * 本资源只有「受击 +1」「主动自然到期 −4」两条明写路径,无「随时间掉层」语义)。
     * BENEFICIAL 配色(裁决 #5);图标 = {@code images/爱.png}。
     */
    public static final DeferredHolder<MobEffect, MobEffect> AME_LOVE =
            EFFECTS.register("ame_love", AmeLoveEffect::new);

    /**
     * 「感情过量摄入」(地雷女立牌 ame 主动):**有限时长 1:00(1200 tick)**,移速 +20%
     * ({@code ADD_MULTIPLIED_TOTAL},固定值、非按层;裁决 #1);**到期结算(爱 −4、上限 +1,最高 32)**
     * 仅由 {@code MobEffectEvent.Expired}(自然到期)触发,奶/命令清除不派发该事件 ⇒ 不结算。
     * 图标 = 立牌本体图({@code textures/mob_effect/ame_overdose.png},逐字节复制,照 hanna_float 先例)。
     */
    public static final DeferredHolder<MobEffect, MobEffect> AME_OVERDOSE =
            EFFECTS.register("ame_overdose", AmeOverdoseEffect::new);

    /**
     * 「能量突击」(怪力乱神立牌 lingling 主动,§5):**有限时长 1:00(1200 tick)**,标记型效果。
     * **本效果不带任何原版属性修饰符** —— 攻击力(ADD_VALUE + 有效充能层)与移速
     * (ADD_MULTIPLIED_TOTAL + 有效充能/100)由 {@code LinglingSignManager#refreshActiveModifiers}
     * 每 10~20t 用固定 id 的 AttributeModifier 实时写到玩家属性上,故 buff 结束 / 卸下必须由
     * 同一条链把 modifier 摘干净。图标与语言 = T2 资源批次。
     */
    public static final DeferredHolder<MobEffect, MobEffect> LINGLING_SURGE =
            EFFECTS.register("lingling_surge", LinglingSurgeEffect::new);


    // ── 魔渊幼体立牌──
    /** 渊蚀印记：负面、最多 20 层、每层使目标受到魔渊幼体 / 魔渊触须的伤害 +1。 */
    public static final DeferredHolder<MobEffect, MobEffect> ABYSS_MARK =
            EFFECTS.register("abyss_mark", com.merlinkitsune.astral_dice.effect.AbyssMarkEffect::new);

    // ── 金鲤立牌（souri，2026-11-09）──
    /** 金鳞：层数镜像效果（真值在附件 SOURI_GOLD_SCALES；最多 4 层）。 */
    public static final DeferredHolder<MobEffect, MobEffect> SOURI_GOLD_SCALE =
            EFFECTS.register("souri_gold_scale", com.merlinkitsune.astral_dice.effect.SouriGoldScaleEffect::new);

    /** 金鲤化龙：金鳞满 4 层后的锁存态标记（攻击加成由实时谓词按层数求和）。 */
    public static final DeferredHolder<MobEffect, MobEffect> SOURI_DRAGON =
            EFFECTS.register("souri_dragon", com.merlinkitsune.astral_dice.effect.SouriDragonEffect::new);

    /** 葫芦饮：攻击力 +3、1:00（一次只能持有一个）。 */
    public static final DeferredHolder<MobEffect, MobEffect> GOURD_DRINK =
            EFFECTS.register("gourd_drink", com.merlinkitsune.astral_dice.effect.GourdDrinkEffect::new);

    /** 仙酿：攻击力 +4、2:00，拾取当刻迅捷 II 2:00 + 回复 6 点生命值（一次只能持有一个）。 */
    public static final DeferredHolder<MobEffect, MobEffect> IMMORTAL_BREW =
            EFFECTS.register("immortal_brew", com.merlinkitsune.astral_dice.effect.ImmortalBrewEffect::new);

    // ── 小猎手立牌（inkshadow，2026-11-10 验收改版）──
    /** 双生之影：被动层数的 HUD 指示器（层数真值在附件，图标 = 立牌贴图）。 */
    public static final DeferredHolder<MobEffect, MobEffect> INKSHADOW_STACK =
            EFFECTS.register("inkshadow_stack", com.merlinkitsune.astral_dice.effect.InkShadowStackEffect::new);

    public static final DeferredHolder<MobEffect, MobEffect> INKSHADOW_PLACING =
            EFFECTS.register("inkshadow_placing", InkShadowPlacingEffect::new);

    public static final Collection<DeferredHolder<MobEffect, ? extends MobEffect>> ALL = EFFECTS.getEntries();
}
