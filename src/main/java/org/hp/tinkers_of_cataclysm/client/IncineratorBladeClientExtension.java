package org.hp.tinkers_of_cataclysm.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public final class IncineratorBladeClientExtension implements IClientItemExtensions {
    public static final IncineratorBladeClientExtension INSTANCE = new IncineratorBladeClientExtension();

    private IncineratorBladeClientExtension() {
    }

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return IncineratorBladeRenderer.INSTANCE;
    }
}
