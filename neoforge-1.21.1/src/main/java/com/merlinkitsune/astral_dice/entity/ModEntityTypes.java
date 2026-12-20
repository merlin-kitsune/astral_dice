package com.merlinkitsune.astral_dice.entity;

import com.merlinkitsune.astral_dice.AstralDiceMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

/**
 * 实体类型注册（2026-10-17 新牌「路障」引入的首个自有实体；2026-10-18「强化拒止」为第二个）。
 *
 * <p>本仓此前**没有任何自有实体**，因此这里同时确立两条范式：
 * <ul>
 *   <li>注册器本体在这里，由 {@code AstralDiceMod} 构造器 {@code .register(modEventBus)}；</li>
 *   <li>**属性**（{@code MAX_HEALTH = 30} 等）不在注册器里写，而是由
 *       {@link com.merlinkitsune.astral_dice.event.ModEntityEvents} 在
 *       {@code EntityAttributeCreationEvent} 里 {@code put} —— 这是 1.21.1 的唯一入口
 *       （{@code LivingEntity} 已没有 {@code createAttributes()} 抽象方法，
 *       属性表来自 {@code DefaultAttributes}，该事件负责填充它）。</li>
 * </ul>
 *
 * <p>{@code MobCategory.MISC}：路障不参与自然生成，也不需要刷怪管控；
 * {@code sized(1.2F, 1.0F)} 对应 bbmodel 的 20×14 像素板（宽度 1.25 格）；
 * {@code clientTrackingRange(8)} 与仇恨半径同量级，保证 6 格内的怪物与玩家都能收到实体。
 */
public final class ModEntityTypes {

    public static final DeferredRegister<EntityType<?>> ENTITY_TYPES =
            DeferredRegister.create(Registries.ENTITY_TYPE, AstralDiceMod.MODID);

    /** 路障（可见实体部分；隐形碰撞方块见 {@code block/BarricadeBlock}）。 */
    public static final DeferredHolder<EntityType<?>, EntityType<BarricadeEntity>> BARRICADE =
            ENTITY_TYPES.register("barricade", () -> EntityType.Builder
                    .of(BarricadeEntity::new, MobCategory.MISC)
                    .sized(1.2F, 2.0F)
                    .clientTrackingRange(8)
                    .build("barricade"));

    /**
     * 强化拒止（2026-10-18 新效果牌「强化拒止」，属「怪力乱神」立牌；该立牌会在后续添加）。
     *
     * <p>尺寸 {@code sized(1.6F, 2.4F)}：bbmodel 的菱形头对角线约 1.06 格宽、整体高约 2.47 格
     * （模型略高于实体盒，属可见取舍）；{@code clientTrackingRange(10)} 覆盖 8 格吸附半径，
     * 保证半径内的玩家与怪物都能收到实体。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<RepulsionEntity>> REPULSION =
            ENTITY_TYPES.register("repulsion", () -> EntityType.Builder
                    .of(RepulsionEntity::new, MobCategory.MISC)
                    .sized(1.6F, 2.4F)
                    .clientTrackingRange(10)
                    .build("repulsion"));

    /**
     * <p>尺寸 {@code sized(2.6F, 3.0F)} 来自模型实测：底盘（触手最外圈）约 2.45 格宽、通高约 2.96 格，
     * 向上取整并留少量余量，避免命中框比可见模型窄。{@code clientTrackingRange(10)} 与命中框同量级，
     * 保证渲染距离内的客户端都收到该实体 —— 动画在客户端播放，追踪范围偏小会直接看不到。
     *
     * <p>{@code MobCategory.MISC} 与上面两个实体一致：不参与自然生成，也不进刷怪管控。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<SykeTentacleEntity>> SYKE_TENTACLE =
            ENTITY_TYPES.register("sykestentacle", () -> EntityType.Builder
                    .of(SykeTentacleEntity::new, MobCategory.MISC)
                    .sized(2.6F, 3.0F)
                    .clientTrackingRange(10)
                    .build("sykestentacle"));

    /**
     * 尺寸按 bbmodel 实测（约 0.9 格高、0.6 格宽），拾取扫描在实体自己的 tick 内完成。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<SouriDrinkEntity>> SOURI_DRINK =
            ENTITY_TYPES.register("souri_drink", () -> EntityType.Builder
                    .<SouriDrinkEntity>of(SouriDrinkEntity::new, MobCategory.MISC)
                    .sized(0.35F, 0.45F)
                    .clientTrackingRange(10)
                    .build("souri_drink"));

    /**
     * 模型实测约 1.19 × 0.37 × 0.94 格（渲染时整体 ×1.6），碰撞箱取 1.2×1.2 覆盖门面。
     * 穿门判定在实体自己的 tick 内扫描，故 clientTrackingRange 放到 10 保证隔壁玩家也能看到门。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<InkShadowPortalEntity>> INKSHADOW_PORTAL =
            ENTITY_TYPES.register("inkshadow_portal", () -> EntityType.Builder
                    .<InkShadowPortalEntity>of(InkShadowPortalEntity::new, MobCategory.MISC)
                    .sized(1.2F, 1.2F)
                    .clientTrackingRange(10)
                    .build("inkshadow_portal"));

    /**
     * 抓钩（2026-11-13 原型）：只保留拖拽目标的钩头实体。
     * 实体只做「飞行 / 钩住 / 收回」状态机，尺寸取 0.5×0.5（与原实现一致）；
     * {@code clientTrackingRange(10)} 覆盖 12.5 格射程，保证链子与钩子在客户端可见。
     */
    public static final DeferredHolder<EntityType<?>, EntityType<GrapplingHookEntity>> GRAPPLING_HOOK =
            ENTITY_TYPES.register("grappling_hook", () -> EntityType.Builder
                    .<GrapplingHookEntity>of(GrapplingHookEntity::new, MobCategory.MISC)
                    .sized(0.5F, 0.5F)
                    .clientTrackingRange(10)
                    .build("grappling_hook"));

    public static final DeferredHolder<EntityType<?>, EntityType<MotorcycleEntity>> MOTORCYCLE =
            ENTITY_TYPES.register("motorcycle", () -> EntityType.Builder
                    .of(MotorcycleEntity::new, MobCategory.MISC)
                    .sized(1.1F, 1.25F)
                    .clientTrackingRange(10)
                    .updateInterval(1)
                    .build("motorcycle"));

    public static final DeferredHolder<EntityType<?>, EntityType<LittleSlimeEntity>> LITTLE_SLIME =
            ENTITY_TYPES.register("littleslime", () -> EntityType.Builder
                    .of(LittleSlimeEntity::new, MobCategory.MISC)
                    .sized(0.88F, 0.4F)
                    .clientTrackingRange(6)
                    .noSummon()
                    .build("littleslime"));

    private ModEntityTypes() {
    }
}
