package org.hp.tinkers_of_cataclysm.client;

import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;

public final class TheIncineratorClientExtension implements IClientItemExtensions {
    public static final TheIncineratorClientExtension INSTANCE = new TheIncineratorClientExtension();

    private TheIncineratorClientExtension() {
    }

    @Override
    public BlockEntityWithoutLevelRenderer getCustomRenderer() {
        return TheIncineratorRenderer.INSTANCE;
    }
}
