package org.hp.tinkers_of_cataclysm.event;

import com.github.L_Ender.cataclysm.init.ModKeybind;
import net.minecraft.client.Minecraft;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.InputEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.hp.tinkers_of_cataclysm.network.CursiumArmorAbilityPacket;
import org.hp.tinkers_of_cataclysm.network.CursiumNetwork;
import slimeknights.tconstruct.library.modifiers.ModifierId;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** 使用灾变原有的 C 键和 V 键触发匠魂咒魂盔甲的主动技能。 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class CursiumClientEvents {
    private CursiumClientEvents() {
    }

    /** 读取客户端当前部位是否拥有指定的咒魂词条。 */
    private static boolean hasModifier(ItemStack stack, ModifierId modifierId) {
        return !stack.isEmpty() && stack.getItem() instanceof IModifiable
                && ToolStack.from(stack).getModifierLevel(modifierId) > 0;
    }

    /** 监听灾变按键并发送由服务端验证的主动技能请求。 */
    @SubscribeEvent
    public static void onKeyInput(InputEvent.Key event) {
        Minecraft minecraft = Minecraft.getInstance();
        if (minecraft.player == null) {
            return;
        }

        ItemStack helmet = minecraft.player.getItemBySlot(EquipmentSlot.HEAD);
        if (hasModifier(helmet, Tinkers_of_cataclysm.CURSIUM_HELMET_MODIFIER)
                && ModKeybind.HELMET_KEY_ABILITY.consumeClick()) {
            CursiumNetwork.CHANNEL.sendToServer(new CursiumArmorAbilityPacket(CursiumArmorAbilityPacket.HELMET_ABILITY));
        }

        ItemStack boots = minecraft.player.getItemBySlot(EquipmentSlot.FEET);
        if (hasModifier(boots, Tinkers_of_cataclysm.CURSIUM_BOOTS_MODIFIER)
                && ModKeybind.BOOTS_KEY_ABILITY.consumeClick()) {
            CursiumNetwork.CHANNEL.sendToServer(new CursiumArmorAbilityPacket(CursiumArmorAbilityPacket.BOOTS_ABILITY));
        }
    }
}
