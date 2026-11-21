package org.hp.tinkers_of_cataclysm.event;

import net.minecraft.world.InteractionHand;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.hp.tinkers_of_cataclysm.modifier.AncientSpearModifier;
import org.hp.tinkers_of_cataclysm.network.AncientSpearSwingPacket;
import org.hp.tinkers_of_cataclysm.network.CursiumNetwork;

@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class AncientSpearClientEvents {
    private AncientSpearClientEvents() {
    }

    @SubscribeEvent
    public static void onLeftClickEmpty(PlayerInteractEvent.LeftClickEmpty event) {
        if (event.getHand() != InteractionHand.MAIN_HAND) {
            return;
        }
        if (AncientSpearModifier.hasModifier(event.getItemStack())) {
            CursiumNetwork.CHANNEL.sendToServer(new AncientSpearSwingPacket());
        }
    }
}
