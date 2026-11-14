package org.hp.tinkers_of_cataclysm.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public final class TidalClawsClientExtension implements IClientItemExtensions {
    public static final TidalClawsClientExtension INSTANCE = new TidalClawsClientExtension();

    private TidalClawsClientExtension() {
    }

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return TidalClawsRenderer.INSTANCE;
    }
}
