# 筹码商店默认目录与结算

## 默认筹码池

三线的 `ChipShopCatalog` 默认提供 81 项，图标对应 `images/shop/unbord_chips` 中的 32 × 32 素材。类别用于抽取权重。流派列的“泛用”表示不占流派名额，其中高阶许可另由 `exclusive_chips` 决定。表格按注册顺序供 `scripts/verify/verify_chip_shop_ui.py` 逐行校验。

| 物品 ID | 名称 | 图标 | 品质 | 流派 | 类别 |
| --- | --- | --- | --- | --- | --- |
| `atm_chip` | ATM机 | `ATM机.png` | 稀有 | 星光 | 经济 |
| `bank_card_high_chip` | 银行卡-余额多 | `银行卡-余额多.png` | 史诗 | 星光 | 经济 |
| `bank_card_low_chip` | 银行卡-余额少 | `银行卡-余额少.png` | 稀有 | 星光 | 经济 |
| `bank_card_unlimited_chip` | 银行卡-用不完 | `银行卡-用不完.png` | 传奇 | 星光 | 经济 |
| `eight_sided_dice_chip` | 八面骰 | `八面骰.png` | 稀有 | 星光 | 经济 |
| `extra_battery_chip` | 额外电池 | `额外电池.png` | 史诗 | 泛用 | 辅助 |
| `flashlight_burst_chip` | 手电筒-爆闪 | `手电筒-爆闪.png` | 传奇 | 星光 | 攻击力 |
| `flashlight_chip` | 手电筒-强光 | `手电筒-强光.png` | 史诗 | 星光 | 攻击力 |
| `fortune_stick_chip` | 财运签 | `财运签.png` | 史诗 | 星光 | 攻击力 |
| `golden_shooting_star_chip` | 金色飞星 | `金色飞星.png` | 传奇 | 星光 | 攻击力 |
| `purple_shooting_star_chip` | 紫色飞星 | `紫色飞星.png` | 史诗 | 星光 | 攻击力 |
| `star_coin_hammer_chip` | 星币锤 | `星币锤.png` | 传奇 | 星光 | 攻击力 |
| `abyss_reagent_chip` | 深渊试剂 | `试剂-深渊.png` | 史诗 | 治愈 | 治疗 |
| `big_bowl_stew_chip` | 大碗炖肉 | `大碗炖肉.png` | 传奇 | 治愈 | 治疗 |
| `buffer_shield_chip` | 缓冲盾牌 | `缓冲盾牌.png` | 稀有 | 治愈 | 治疗 |
| `candy_chip` | 可口糖果 | `可口糖果.png` | 史诗 | 治愈 | 治疗 |
| `cutter_blade_chip` | 美工刀-锋利 | `美工刀-锋利.png` | 传奇 | 治愈 | 攻击力 |
| `cutter_chip` | 美工刀-初级 | `美工刀-初级.png` | 史诗 | 治愈 | 攻击力 |
| `friendship_badge_chip` | 友情徽章 | `友情徽章.png` | 史诗 | 治愈 | 治疗 |
| `medkit_complete_chip` | 医疗箱-完备治疗 | `医疗箱-完备治疗.png` | 传奇 | 治愈 | 治疗 |
| `medkit_emergency_chip` | 医疗箱-紧急治疗 | `医疗箱-紧急治疗.png` | 稀有 | 治愈 | 治疗 |
| `vitamin_pill_chip` | 维生素药丸 | `维生素药丸.png` | 史诗 | 治愈 | 治疗 |
| `eagle_scope_chip` | 鹰眼瞄具 | `鹰眼瞄具.png` | 传奇 | 标记 | 攻击力 |
| `hand_fan_big_chip` | 手持风扇-大 | `手持风扇-大.png` | 史诗 | 标记 | 辅助 |
| `hand_fan_small_chip` | 手持风扇-小 | `手持风扇-小.png` | 稀有 | 标记 | 辅助 |
| `magic_quiver_chip` | 魔法箭袋 | `魔法箭袋.png` | 史诗 | 标记 | 辅助 |
| `marker_sprayer_chip` | 标记喷罐 | `标记喷罐.png` | 稀有 | 标记 | 辅助 |
| `ninja_star_chip` | 忍术飞镖 | `忍术飞镖.png` | 传奇 | 标记 | 攻击力 |
| `scope_chip` | 普通瞄具 | `普通瞄具.png` | 史诗 | 标记 | 攻击力 |
| `sensor_chip` | 感测装置 | `感测装置.png` | 稀有 | 标记 | 辅助 |
| `target_chip` | 标靶 | `标靶.png` | 稀有 | 标记 | 攻击力 |
| `advanced_peripherals_chip` | 高级外设 | `高级外设.png` | 史诗 | 充能 | 攻击力 |
| `airbag_chip` | 安全气囊 | `安全气囊.png` | 史诗 | 充能 | 辅助 |
| `current_core_chip` | 电流核心 | `电流核心.png` | 史诗 | 充能 | 强化 |
| `electric_glove_chip` | 电击手套 | `电击手套.png` | 史诗 | 充能 | 攻击力 |
| `electric_sword_chip` | 电流剑 | `电流剑.png` | 稀有 | 充能 | 攻击力 |
| `energy_recycler_chip` | 能量回收器 | `能量回收.png` | 稀有 | 充能 | 强化 |
| `infinite_grid_chip` | 无线输电杆 | `无线电网.png` | 史诗 | 充能 | 强化 |
| `perpetual_motion_chip` | 永动机 | `永动机.png` | 传奇 | 充能 | 强化 |
| `primordial_core_chip` | 原初核心 | `原初核心.png` | 传奇 | 充能 | 强化 |
| `railgun_chip` | 电磁炮 | `电磁炮.png` | 传奇 | 充能 | 攻击力 |
| `warp_engine_chip` | 跃迁引擎 | `跃迁引擎.png` | 稀有 | 充能 | 强化 |
| `adrenaline_high_chip` | 肾上腺素-高效 | `肾上腺素-高效.png` | 传奇 | 泛用 | 攻击力 |
| `adrenaline_low_chip` | 肾上腺素-一般 | `肾上腺素-一般.png` | 史诗 | 泛用 | 攻击力 |
| `big_backpack_chip` | 大背包 | `大背包.png` | 史诗 | 泛用 | 强化 |
| `bookmark_chip` | 书签 | `书签.png` | 稀有 | 泛用 | 攻击力 |
| `boxing_gloves_high_chip` | 拳击手套-高级 | `拳击手套-高级.png` | 传奇 | 泛用 | 攻击力 |
| `boxing_gloves_low_chip` | 拳击手套-初级 | `拳击手套-初级.png` | 稀有 | 泛用 | 攻击力 |
| `boxing_gloves_medium_chip` | 拳击手套-中级 | `拳击手套-中级.png` | 史诗 | 泛用 | 攻击力 |
| `cursed_sword_chip` | 诅咒之剑 | `诅咒之剑.png` | 稀有 | 泛用 | 攻击力 |
| `magic_tome_chip` | 魔法秘典 | `魔法秘典.png` | 史诗 | 泛用 | 辅助 |
| `member_recommendation_chip` | 会员推荐信 | `会员推荐信.png` | 稀有 | 泛用 | 经济 |
| `moto_helmet_high_chip` | 摩托头盔-高级 | `摩托头盔-高级.png` | 传奇 | 泛用 | 强化 |
| `moto_helmet_low_chip` | 摩托头盔-一般 | `摩托头盔-一般.png` | 稀有 | 泛用 | 强化 |
| `moto_helmet_medium_chip` | 摩托头盔-中级 | `摩托头盔-中级.png` | 史诗 | 泛用 | 强化 |
| `perfect_branch_chip` | 完美的树枝 | `完美树枝.png` | 传奇 | 泛用 | 强化 |
| `piercing_gun_chip` | 贯穿之铳 | `贯穿之铳.png` | 传奇 | 泛用 | 攻击力 |
| `piggy_bank_chip` | 小猪存钱罐 | `小猪存钱罐.png` | 稀有 | 泛用 | 经济 |
| `recurrence_chip` | 循环往复 | `循环往复.png` | 稀有 | 泛用 | 经济 |
| `revenge_halberd_chip` | 复仇之戟 | `复仇之戟.png` | 史诗 | 泛用 | 攻击力 |
| `sandwich_high_chip` | 夹心饼干-美味 | `夹心饼干-美味.png` | 传奇 | 泛用 | 强化 |
| `sandwich_low_chip` | 夹心饼干-一般 | `夹心饼干-一般.png` | 稀有 | 泛用 | 强化 |
| `sandwich_medium_chip` | 夹心饼干-可口 | `夹心饼干-可口.png` | 史诗 | 泛用 | 强化 |
| `satellite_chip` | 探天卫星 | `探天卫星.png` | 传奇 | 泛用 | 辅助 |
| `smart_watch_chip` | 智能手表 | `智能手表.png` | 史诗 | 泛用 | 辅助 |
| `speed_skates_high_chip` | 速度轮滑-高级 | `速度轮滑-高级.png` | 传奇 | 泛用 | 强化 |
| `speed_skates_low_chip` | 速度轮滑-初级 | `速度轮滑-初级.png` | 稀有 | 泛用 | 强化 |
| `speed_skates_medium_chip` | 速度轮滑-中级 | `速度轮滑-中级.png` | 史诗 | 泛用 | 强化 |
| `sword_in_stone_epic_chip` | 石中剑-精良 | `石中剑-精良.png` | 史诗 | 泛用 | 攻击力 |
| `sword_in_stone_legendary_chip` | 石中剑-传说 | `石中剑-传说.png` | 传奇 | 泛用 | 攻击力 |
| `elegant_feather_chip` | 优雅之羽 | `优雅之羽.png` | 稀有 | 泛用 | 攻击力 |
| `tea_cake_chip` | 佐茶蛋糕 | `佐茶蛋糕.png` | 稀有 | 泛用 | 攻击力 |
| `little_snake_plush_chip` | 小蛇玩偶 | `小蛇玩偶.png` | 史诗 | 泛用 | 强化 |
| `little_carp_plush_chip` | 小鲤鱼玩偶 | `小鲤鱼玩偶.png` | 史诗 | 泛用 | 攻击力 |
| `surging_tide_charm_chip` | 惊涛御守 | `惊涛御守.png` | 稀有 | 泛用 | 辅助 |
| `psychedelic_seafood_soup_chip` | 迷幻海鲜汤 | `迷幻海鲜汤.png` | 稀有 | 泛用 | 强化 |
| `ancient_staff_chip` | 古老法杖 | `古老法杖.png` | 史诗 | 泛用 | 辅助 |
| `sword_shield_pendant_chip` | 剑盾挂坠 | `剑盾挂坠.png` | 史诗 | 泛用 | 强化 |
| `fine_sword_shield_chip` | 精品剑盾 | `精品剑盾.png` | 传奇 | 泛用 | 攻击力 |
| `dessert_flag_chip` | 甜点旗帜 | `甜点旗帜.png` | 传奇 | 泛用 | 辅助 |
| `whetstone_chip` | 磨刀石 | `磨刀石.png` | 史诗 | 泛用 | 攻击力 |

## 抽取与结算

- 商店按玩家保存 3 个候选。服务端读取同一份公开权重设置，先按骰子星级和池内可用品质抽档，再按类别、流派等因素选取具体筹码。附属可通过 StarEngine 调整设置。
- 抽取排除已拥有和未获许可的筹码。每页最多两种流派，已装备两种时不得生成第三种。手动刷新消耗次数。修复原有页面时保留有效槽位，补不满可留空。换骰不提供免费重抽。
- 初始价格 10 星币，付费购买每次增加 5，基础价最高 100。兑换券先于钱包结算，不涨价，不消耗大甩卖折扣。大甩卖下次付费购买优惠 5，最低价 5。
- 初始 3 次刷新，普通恢复上限 5 次。空白筹码按普通规则补充并清除购买冷却。立牌升级、循环往复及大甩卖等额外奖励可超出普通上限。潜能激发不重复发放 LV6 奖励。

参见[研究许可](features/chip-research.md)和[界面约定](chip-shop-ui-spec.md)。

本地有源图时校验原图，编码不同则使用 ImageMagick 逐像素比较 RGBA。仅对 Git 未收录的 13 张源图，干净检出时使用已比对的成品 SHA-256。改图后需核对三线成品并更新 `LOCAL_ICON_HASHES`。其余缺图仍然报错。
