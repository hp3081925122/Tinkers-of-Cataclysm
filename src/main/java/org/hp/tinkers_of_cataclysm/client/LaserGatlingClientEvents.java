package org.hp.tinkers_of_cataclysm.client;

import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RegisterClientReloadListenersEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;

@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class LaserGatlingClientEvents {
    private LaserGatlingClientEvents() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            LaserGatlingRuntimeTextures.initialize();
            TidalClawsRuntimeTextures.initialize();
            TheIncineratorRuntimeTextures.initialize();
        });
    }

    @SubscribeEvent
    public static void onRegisterReloadListeners(RegisterClientReloadListenersEvent event) {
        event.registerReloadListener((ResourceManagerReloadListener) LaserGatlingRuntimeTextures::reload);
        event.registerReloadListener((ResourceManagerReloadListener) TidalClawsRuntimeTextures::reload);
        event.registerReloadListener((ResourceManagerReloadListener) TheIncineratorRuntimeTextures::reload);
    }
}
