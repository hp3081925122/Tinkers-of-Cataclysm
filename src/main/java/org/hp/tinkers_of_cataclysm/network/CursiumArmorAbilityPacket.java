package org.hp.tinkers_of_cataclysm.network;

import java.util.function.Supplier;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.server.level.ServerPlayer;
import net.minecraftforge.network.NetworkEvent;
import org.hp.tinkers_of_cataclysm.event.CursiumArmorEvents;

/** 咒魂盔甲主动技能的客户端到服务端请求包。 */
public final class CursiumArmorAbilityPacket {
    /** 咒魂头盔主动技能类型。 */
    public static final int HELMET_ABILITY = 5;
    /** 咒魂靴子主动技能类型。 */
    public static final int BOOTS_ABILITY = 7;

    private final int type;

    /** 创建指定类型的主动技能请求。 */
    public CursiumArmorAbilityPacket(int type) {
        this.type = type;
    }

    /** 将主动技能类型写入网络缓冲区。 */
    public static void encode(CursiumArmorAbilityPacket message, FriendlyByteBuf buffer) {
        buffer.writeInt(message.type);
    }

    /** 从网络缓冲区读取主动技能类型。 */
    public static CursiumArmorAbilityPacket decode(FriendlyByteBuf buffer) {
        return new CursiumArmorAbilityPacket(buffer.readInt());
    }

    /** 在服务端主线程执行技能，并由事件类再次验证装备和词条。 */
    public static void handle(CursiumArmorAbilityPacket message, Supplier<NetworkEvent.Context> contextSupplier) {
        NetworkEvent.Context context = contextSupplier.get();
        context.enqueueWork(() -> {
            ServerPlayer player = context.getSender();
            if (player != null) {
                CursiumArmorEvents.handleAbility(player, message.type);
            }
        });
        context.setPacketHandled(true);
    }
}
