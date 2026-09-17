package org.hp.tinkers_of_cataclysm;

import net.minecraft.world.level.material.Fluid;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.fluids.FluidType;
import net.minecraftforge.fluids.ForgeFlowingFluid;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import slimeknights.mantle.fluid.TextureFluidType;

import java.util.function.Supplier;

/** 注册灾变金属在匠魂熔炼炉中使用的独立熔融流体。 */
public final class MoltenFluids {

    /** 注册熔融流体类型。 */
    public static final DeferredRegister<FluidType> FLUID_TYPES =
            DeferredRegister.create(ForgeRegistries.Keys.FLUID_TYPES, Tinkers_of_cataclysm.MODID);
    /** 注册熔融流体本体。 */
    public static final DeferredRegister<Fluid> FLUIDS =
            DeferredRegister.create(ForgeRegistries.Keys.FLUIDS, Tinkers_of_cataclysm.MODID);

    /** 远古金属熔融流体类型。 */
    public static final RegistryObject<FluidType> MOLTEN_ANCIENT_METAL_TYPE = registerType("molten_ancient_metal");
    /** 黑钢熔融流体类型。 */
    public static final RegistryObject<FluidType> MOLTEN_BLACK_STEEL_TYPE = registerType("molten_black_steel");
    /** 咒魂熔融流体类型。 */
    public static final RegistryObject<FluidType> MOLTEN_CURSIUM_TYPE = registerType("molten_cursium");
    /** 腾炎熔融流体类型。 */
    public static final RegistryObject<FluidType> MOLTEN_IGNITIUM_TYPE = registerType("molten_ignitium");
    /** 凋零合金熔融流体类型。 */
    public static final RegistryObject<FluidType> MOLTEN_WITHERITE_TYPE = registerType("molten_witherite");

    /** 远古金属熔融流体源。 */
    public static RegistryObject<ForgeFlowingFluid> MOLTEN_ANCIENT_METAL;
    /** 远古金属熔融流体流动形态。 */
    public static RegistryObject<ForgeFlowingFluid> FLOWING_MOLTEN_ANCIENT_METAL;
    /** 黑钢熔融流体源。 */
    public static RegistryObject<ForgeFlowingFluid> MOLTEN_BLACK_STEEL;
    /** 黑钢熔融流体流动形态。 */
    public static RegistryObject<ForgeFlowingFluid> FLOWING_MOLTEN_BLACK_STEEL;
    /** 咒魂熔融流体源。 */
    public static RegistryObject<ForgeFlowingFluid> MOLTEN_CURSIUM;
    /** 咒魂熔融流体流动形态。 */
    public static RegistryObject<ForgeFlowingFluid> FLOWING_MOLTEN_CURSIUM;
    /** 腾炎熔融流体源。 */
    public static RegistryObject<ForgeFlowingFluid> MOLTEN_IGNITIUM;
    /** 腾炎熔融流体流动形态。 */
    public static RegistryObject<ForgeFlowingFluid> FLOWING_MOLTEN_IGNITIUM;
    /** 凋零合金熔融流体源。 */
    public static RegistryObject<ForgeFlowingFluid> MOLTEN_WITHERITE;
    /** 凋零合金熔融流体流动形态。 */
    public static RegistryObject<ForgeFlowingFluid> FLOWING_MOLTEN_WITHERITE;

    /** 延迟注册互相引用的源流体和流动流体，保证所有注册对象先完成赋值。 */
    static {
        // 注册远古金属的源流体和流动流体。
        MOLTEN_ANCIENT_METAL = registerSource("molten_ancient_metal", MOLTEN_ANCIENT_METAL_TYPE,
                () -> MOLTEN_ANCIENT_METAL.get(), () -> FLOWING_MOLTEN_ANCIENT_METAL.get());
        FLOWING_MOLTEN_ANCIENT_METAL = registerFlowing("flowing_molten_ancient_metal", MOLTEN_ANCIENT_METAL_TYPE,
                () -> MOLTEN_ANCIENT_METAL.get(), () -> FLOWING_MOLTEN_ANCIENT_METAL.get());
        // 注册黑钢的源流体和流动流体。
        MOLTEN_BLACK_STEEL = registerSource("molten_black_steel", MOLTEN_BLACK_STEEL_TYPE,
                () -> MOLTEN_BLACK_STEEL.get(), () -> FLOWING_MOLTEN_BLACK_STEEL.get());
        FLOWING_MOLTEN_BLACK_STEEL = registerFlowing("flowing_molten_black_steel", MOLTEN_BLACK_STEEL_TYPE,
                () -> MOLTEN_BLACK_STEEL.get(), () -> FLOWING_MOLTEN_BLACK_STEEL.get());
        // 注册咒魂的源流体和流动流体。
        MOLTEN_CURSIUM = registerSource("molten_cursium", MOLTEN_CURSIUM_TYPE,
                () -> MOLTEN_CURSIUM.get(), () -> FLOWING_MOLTEN_CURSIUM.get());
        FLOWING_MOLTEN_CURSIUM = registerFlowing("flowing_molten_cursium", MOLTEN_CURSIUM_TYPE,
                () -> MOLTEN_CURSIUM.get(), () -> FLOWING_MOLTEN_CURSIUM.get());
        // 注册腾炎的源流体和流动流体。
        MOLTEN_IGNITIUM = registerSource("molten_ignitium", MOLTEN_IGNITIUM_TYPE,
                () -> MOLTEN_IGNITIUM.get(), () -> FLOWING_MOLTEN_IGNITIUM.get());
        FLOWING_MOLTEN_IGNITIUM = registerFlowing("flowing_molten_ignitium", MOLTEN_IGNITIUM_TYPE,
                () -> MOLTEN_IGNITIUM.get(), () -> FLOWING_MOLTEN_IGNITIUM.get());
        // 注册凋零合金的源流体和流动流体。
        MOLTEN_WITHERITE = registerSource("molten_witherite", MOLTEN_WITHERITE_TYPE,
                () -> MOLTEN_WITHERITE.get(), () -> FLOWING_MOLTEN_WITHERITE.get());
        FLOWING_MOLTEN_WITHERITE = registerFlowing("flowing_molten_witherite", MOLTEN_WITHERITE_TYPE,
                () -> MOLTEN_WITHERITE.get(), () -> FLOWING_MOLTEN_WITHERITE.get());
    }

    /** 注册熔融流体类型和流体本体。 */
    public static void register(IEventBus modEventBus) {
        FLUID_TYPES.register(modEventBus);
        FLUIDS.register(modEventBus);
    }

    /** 创建不提供桶和世界方块的熔融流体属性，避免玩家绕过匠魂熔炼炉直接搬运流体。 */
    private static ForgeFlowingFluid.Properties createProperties(
            RegistryObject<FluidType> type,
            Supplier<? extends Fluid> source,
            Supplier<? extends Fluid> flowing) {
        return new ForgeFlowingFluid.Properties(type, source, flowing);
    }

    /** 注册熔融流体源对象。 */
    private static RegistryObject<ForgeFlowingFluid> registerSource(
            String name,
            RegistryObject<FluidType> type,
            Supplier<ForgeFlowingFluid> source,
            Supplier<ForgeFlowingFluid> flowing) {
        return FLUIDS.register(name, () -> new ForgeFlowingFluid.Source(createProperties(
                type, source, flowing)));
    }

    /** 注册熔融流体流动对象。 */
    private static RegistryObject<ForgeFlowingFluid> registerFlowing(
            String name,
            RegistryObject<FluidType> type,
            Supplier<ForgeFlowingFluid> source,
            Supplier<ForgeFlowingFluid> flowing) {
        return FLUIDS.register(name, () -> new ForgeFlowingFluid.Flowing(createProperties(
                type, source, flowing)));
    }

    /** 创建使用 Mantle 流体纹理系统的熔融流体类型。 */
    private static RegistryObject<FluidType> registerType(String name) {
        return FLUID_TYPES.register(name, () -> new TextureFluidType(FluidType.Properties.create()
                .density(2000)
                .viscosity(2000)
                .temperature(1000)
                .lightLevel(10)
                .canPushEntity(false)
                .canSwim(false)
                .canDrown(false)));
    }

    /** 禁止实例化只包含静态注册内容的类。 */
    private MoltenFluids() {
    }
}
