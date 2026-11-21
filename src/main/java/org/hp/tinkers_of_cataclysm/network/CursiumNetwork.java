package org.hp.tinkers_of_cataclysm.network;

import net.minecraft.resources.ResourceLocation;
import net.minecraftforge.network.NetworkRegistry;
import net.minecraftforge.network.simple.SimpleChannel;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;

/** 注册咒魂盔甲主动技能使用的网络通道。 */
public final class CursiumNetwork {
    /** 网络协议版本。 */
    private static final String PROTOCOL_VERSION = "1";
    /** 咒魂盔甲网络通道。 */
    public static final SimpleChannel CHANNEL = NetworkRegistry.newSimpleChannel(
            new ResourceLocation(Tinkers_of_cataclysm.MODID, "network"),
            () -> PROTOCOL_VERSION,
            PROTOCOL_VERSION::equals,
            PROTOCOL_VERSION::equals);

    private CursiumNetwork() {
    }

    /** 注册咒魂主动技能请求包。 */
    public static void register() {
        CHANNEL.registerMessage(0, CursiumArmorAbilityPacket.class,
                CursiumArmorAbilityPacket::encode,
                CursiumArmorAbilityPacket::decode,
                CursiumArmorAbilityPacket::handle);
        CHANNEL.registerMessage(1, AncientSpearSwingPacket.class,
                AncientSpearSwingPacket::encode,
                AncientSpearSwingPacket::decode,
                AncientSpearSwingPacket::handle);
    }
}
