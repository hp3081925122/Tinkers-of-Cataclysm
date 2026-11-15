package org.hp.tinkers_of_cataclysm;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraftforge.event.BuildCreativeModeTabContentsEvent;
import net.minecraftforge.eventbus.api.IEventBus;
import net.minecraftforge.registries.RegistryObject;
import org.hp.tinkers_of_cataclysm.item.IncineratorBladeItem;
import org.hp.tinkers_of_cataclysm.item.TheIncineratorItem;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ToolBuildHandler;
import slimeknights.tconstruct.smeltery.TinkerSmeltery;
import slimeknights.tconstruct.tools.TinkerToolParts;
import slimeknights.tconstruct.tools.TinkerTools;
import slimeknights.tconstruct.tools.stats.HeadMaterialStats;

public final class IncineratorItems {
    public static final ToolDefinition THE_INCINERATOR_DEFINITION = ToolDefinition.create(
            ResourceLocation.fromNamespaceAndPath(Tinkers_of_cataclysm.MODID, "the_incinerator"));

    public static final RegistryObject<IncineratorBladeItem> INCINERATOR_BLADE = GatlingItems.ITEMS.register(
            "incinerator_blade",
            () -> new IncineratorBladeItem(new Item.Properties().fireResistant(), HeadMaterialStats.ID));

    public static final RegistryObject<TheIncineratorItem> THE_INCINERATOR = GatlingItems.ITEMS.register(
            "the_incinerator",
            () -> new TheIncineratorItem(new Item.Properties().stacksTo(1).fireResistant(), THE_INCINERATOR_DEFINITION));

    public static final RegistryObject<Item> INCINERATOR_BLADE_CAST = GatlingItems.ITEMS.register(
            "incinerator_blade_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> INCINERATOR_BLADE_SAND_CAST = GatlingItems.ITEMS.register(
            "incinerator_blade_sand_cast", () -> new Item(new Item.Properties()));
    public static final RegistryObject<Item> INCINERATOR_BLADE_RED_SAND_CAST = GatlingItems.ITEMS.register(
            "incinerator_blade_red_sand_cast", () -> new Item(new Item.Properties()));

    private IncineratorItems() {
    }

    public static void register(IEventBus modEventBus) {
        modEventBus.addListener(IncineratorItems::addCreativeTabItems);
    }

    private static void addCreativeTabItems(BuildCreativeModeTabContentsEvent event) {
        if (event.getTab() == TinkerTools.tabTools.get()) {
            ToolBuildHandler.addVariants(event::accept, THE_INCINERATOR.get(), "");
            return;
        }
        if (event.getTab() == TinkerSmeltery.tabSmeltery.get()) {
            event.accept(INCINERATOR_BLADE_CAST.get());
            event.accept(INCINERATOR_BLADE_SAND_CAST.get());
            event.accept(INCINERATOR_BLADE_RED_SAND_CAST.get());
            return;
        }
        if (event.getTab() == TinkerToolParts.tabToolParts.get()) {
            INCINERATOR_BLADE.get().addVariants(event::accept, "");
        }
    }
}
