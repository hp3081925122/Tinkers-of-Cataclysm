package org.hp.tinkers_of_cataclysm;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.DeferredRegister;
import net.minecraftforge.registries.ForgeRegistries;
import net.minecraftforge.registries.RegistryObject;
import org.hp.tinkers_of_cataclysm.item.LaserGatlingItem;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.stats.LimbMaterialStats;

public final class GatlingItems {
    public static final ToolDefinition LASER_GATLING_DEFINITION = ToolDefinition.create(
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "laser_gatling"));

    public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(
            ForgeRegistries.ITEMS, Tinkers_of_cataclysm.MODID);

    public static final RegistryObject<ToolPartItem> GATLING_BARREL = ITEMS.register(
            "gatling_barrel",
            () -> new ToolPartItem(new Item.Properties(), LimbMaterialStats.ID));

    public static final RegistryObject<ToolPartItem> ENERGY_RECEIVER = ITEMS.register(
            "energy_receiver",
            () -> new ToolPartItem(new Item.Properties(), LimbMaterialStats.ID));

    public static final RegistryObject<LaserGatlingItem> LASER_GATLING = ITEMS.register(
            "laser_gatling",
            () -> new LaserGatlingItem(new Item.Properties().stacksTo(1), LASER_GATLING_DEFINITION));

    public static final RegistryObject<Item> GATLING_BARREL_CAST = ITEMS.register(
            "gatling_barrel_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GATLING_BARREL_SAND_CAST = ITEMS.register(
            "gatling_barrel_sand_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> GATLING_BARREL_RED_SAND_CAST = ITEMS.register(
            "gatling_barrel_red_sand_cast", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ENERGY_RECEIVER_CAST = ITEMS.register(
            "energy_receiver_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ENERGY_RECEIVER_SAND_CAST = ITEMS.register(
            "energy_receiver_sand_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ENERGY_RECEIVER_RED_SAND_CAST = ITEMS.register(
            "energy_receiver_red_sand_cast", () -> new Item(new Item.Properties()));

    private GatlingItems() {
    }

    public static void register(IEventBus modEventBus) {
        ITEMS.register(modEventBus);
        modEventBus.addListener(GatlingItems::addCreativeTabItems);
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == TinkerTools.tabTools.get()) {
            ToolBuildHandler.addVariants(event::accept, LASER_GATLING.get(), "");
            return;
        }
        if (event.getTab() == TinkerSmeltery.tabSmeltery.get()) {
            event.accept(GATLING_BARREL_CAST.get());
            event.accept(GATLING_BARREL_SAND_CAST.get());
            event.accept(GATLING_BARREL_RED_SAND_CAST.get());
            event.accept(ENERGY_RECEIVER_CAST.get());
            event.accept(ENERGY_RECEIVER_SAND_CAST.get());
            event.accept(ENERGY_RECEIVER_RED_SAND_CAST.get());
            return;
        }
        if (event.getTab() == TinkerToolParts.tabToolParts.get()) {
            GATLING_BARREL.get().addVariants(event::accept, "");
            ENERGY_RECEIVER.get().addVariants(event::accept, "");
        }
    }
}
