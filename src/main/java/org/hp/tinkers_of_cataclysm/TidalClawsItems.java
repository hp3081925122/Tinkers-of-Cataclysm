package org.hp.tinkers_of_cataclysm;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import org.hp.tinkers_of_cataclysm.item.TidalClawsItem;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

public final class TidalClawsItems {
    public static final ToolDefinition TIDAL_CLAWS_DEFINITION = ToolDefinition.create(
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "tidal_claws"));

    public static final RegistryObject<ToolPartItem> TIDAL_CLAW = GatlingItems.ITEMS.register(
            "tidal_claw",
            () -> new ToolPartItem(new Item.Properties(), HeadMaterialStats.ID));

    public static final RegistryObject<ToolPartItem> ABYSSAL_GAUNTLET = GatlingItems.ITEMS.register(
            "abyssal_gauntlet",
            () -> new ToolPartItem(new Item.Properties(), HeadMaterialStats.ID));

    public static final RegistryObject<TidalClawsItem> TIDAL_CLAWS = GatlingItems.ITEMS.register(
            "tidal_claws",
            () -> new TidalClawsItem(new Item.Properties().stacksTo(1), TIDAL_CLAWS_DEFINITION));

    public static final RegistryObject<Item> TIDAL_CLAW_CAST = GatlingItems.ITEMS.register(
            "tidal_claw_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TIDAL_CLAW_SAND_CAST = GatlingItems.ITEMS.register(
            "tidal_claw_sand_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> TIDAL_CLAW_RED_SAND_CAST = GatlingItems.ITEMS.register(
            "tidal_claw_red_sand_cast", () -> new Item(new Item.Properties()));

    public static final RegistryObject<Item> ABYSSAL_GAUNTLET_CAST = GatlingItems.ITEMS.register(
            "abyssal_gauntlet_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ABYSSAL_GAUNTLET_SAND_CAST = GatlingItems.ITEMS.register(
            "abyssal_gauntlet_sand_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> ABYSSAL_GAUNTLET_RED_SAND_CAST = GatlingItems.ITEMS.register(
            "abyssal_gauntlet_red_sand_cast", () -> new Item(new Item.Properties()));

    private TidalClawsItems() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(TidalClawsItems::addCreativeTabItems);
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == TinkerTools.tabTools.get()) {
            ToolBuildHandler.addVariants(event::accept, TIDAL_CLAWS.get(), "");
            return;
        }
        if (event.getTab() == TinkerSmeltery.tabSmeltery.get()) {
            event.accept(TIDAL_CLAW_CAST.get());
            event.accept(TIDAL_CLAW_SAND_CAST.get());
            event.accept(TIDAL_CLAW_RED_SAND_CAST.get());
            event.accept(ABYSSAL_GAUNTLET_CAST.get());
            event.accept(ABYSSAL_GAUNTLET_SAND_CAST.get());
            event.accept(ABYSSAL_GAUNTLET_RED_SAND_CAST.get());
            return;
        }
        if (event.getTab() == TinkerToolParts.tabToolParts.get()) {
            TIDAL_CLAW.get().addVariants(event::accept, "");
            ABYSSAL_GAUNTLET.get().addVariants(event::accept, "");
        }
    }
}
