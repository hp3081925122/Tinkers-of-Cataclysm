package org.hp.tinkers_of_cataclysm.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.hp.tinkers_of_cataclysm.modifier.AncientSpearModifier;

import java.util.function.Supplier;

public final class AncientSpearSwingPacket {
    public AncientSpearSwingPacket() {
    }

    public static void encode(AncientSpearSwingPacket message, FriendlyByteBuf buffer) {
    }

    public static AncientSpearSwingPacket decode(FriendlyByteBuf buffer) {
        return new AncientSpearSwingPacket();
    }

    public static void handle(AncientSpearSwingPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                AncientSpearModifier.fireSandstorm(player);
            }
        });
        context.setPacketHandled(true);
    }
}
