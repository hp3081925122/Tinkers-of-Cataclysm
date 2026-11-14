package org.hp.tinkers_of_cataclysm.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import slimeknights.tconstruct.library.client.item.ModifiableItemClientExtension;

public final class LaserGatlingClientExtension extends ModifiableItemClientExtension {
    public static final LaserGatlingClientExtension INSTANCE = new LaserGatlingClientExtension();

    private LaserGatlingClientExtension() {
    }

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return LaserGatlingRenderer.INSTANCE;
    }
}
