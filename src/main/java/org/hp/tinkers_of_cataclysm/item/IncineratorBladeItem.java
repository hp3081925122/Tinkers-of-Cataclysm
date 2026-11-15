package org.hp.tinkers_of_cataclysm.item;

import net.minecraft.world.item.Item;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.hp.tinkers_of_cataclysm.client.IncineratorBladeClientExtension;
import slimeknights.tconstruct.library.materials.stats.MaterialStatsId;
import slimeknights.tconstruct.library.tools.part.ToolPartItem;

import java.util.function.Consumer;

public class IncineratorBladeItem extends ToolPartItem {
    public IncineratorBladeItem(Item.Properties properties, MaterialStatsId id) {
        super(properties, id);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ClientInitializer.register(consumer);
    }

    private static final class ClientInitializer {
        private static void register(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(IncineratorBladeClientExtension.INSTANCE);
        }
    }
}
