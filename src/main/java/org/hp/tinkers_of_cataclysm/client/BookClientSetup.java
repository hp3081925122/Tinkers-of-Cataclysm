package org.hp.tinkers_of_cataclysm.client;

import com.mojang.logging.LogUtils;
import net.minecraft.network.chat.Style;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.event.lifecycle.FMLClientSetupEvent;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.slf4j.Logger;
import slimeknights.mantle.client.book.BookLoader;

@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.MOD, value = Dist.CLIENT)
public final class BookClientSetup {
    private static final Logger LOGGER = LogUtils.getLogger();

    private BookClientSetup() {
    }

    @SubscribeEvent
    public static void onClientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            BookLoader.registerGsonTypeAdapter(Style.class, new Style.Serializer());
            LOGGER.info("[TinkersOfCataclysm] Registered Style.Serializer adapter on Mantle BookLoader");
        });
    }
}
