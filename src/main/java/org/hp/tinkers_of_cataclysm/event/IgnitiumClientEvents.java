package org.hp.tinkers_of_cataclysm.event;

import net.minecraft.client.renderer.FogRenderer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.FogType;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.ViewportEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/**
 * 实现腾炎头盔进入岩浆后的清晰视野。
 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class IgnitiumClientEvents {
    // 这是对原版岩浆雾的视距放宽，不改变岩浆本身的流体和屏幕覆盖层。
    private static final float LAVA_VISION_NEAR = -8.0F;
    private static final float LAVA_VISION_FAR = 32.0F;

    private IgnitiumClientEvents() {
    }

    // 仅在视角处于岩浆且头盔部件拥有腾炎头盔词条时放宽雾效。
    @SubscribeEvent
    public static void onRenderFog(ViewportEvent.RenderFog event) {
        if (event.getMode() != FogRenderer.FogMode.FOG_TERRAIN
                || event.getType() != FogType.LAVA
                || !(event.getCamera().getEntity() instanceof LivingEntity living)) {
            return;
        }

        ItemStack helmet = living.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.isEmpty()
                || !(helmet.getItem() instanceof IModifiable)
                || ToolStack.from(helmet).getModifierLevel(Tinkers_of_cataclysm.IGNITIUM_HELMET_MODIFIER) <= 0) {
            return;
        }

        event.setNearPlaneDistance(LAVA_VISION_NEAR);
        event.setFarPlaneDistance(LAVA_VISION_FAR);
    }
}
