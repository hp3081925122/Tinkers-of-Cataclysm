package org.hp.tinkers_of_cataclysm.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.event.RenderLivingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.hp.tinkers_of_cataclysm.item.TheIncineratorItem;
import org.joml.Matrix3f;
import org.joml.Matrix4f;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE, value = Dist.CLIENT)
public final class TheIncineratorRenderEvents {
    private static final ResourceLocation FLAME_SIGIL =
            ResourceLocation.fromNamespaceAndPath("cataclysm", "textures/entity/flame_strike_sigil.png");
    private static final ResourceLocation SOUL_FLAME_SIGIL =
            ResourceLocation.fromNamespaceAndPath("cataclysm", "textures/entity/soul_flame_strike_sigil.png");

    private TheIncineratorRenderEvents() {
    }

    @SubscribeEvent
    public static void onPreRenderLiving(RenderLivingEvent.Pre<?, ?> event) {
        LivingEntity entity = event.getEntity();
        if (!entity.isUsingItem()) {
            return;
        }
        ItemStack useStack = entity.getUseItem();
        if (!(useStack.getItem() instanceof TheIncineratorItem) || TheIncineratorItem.hasActiveModifier(useStack)) {
            return;
        }

        ToolStack tool = ToolStack.from(useStack);
        int requiredTicks = Math.max(1, TheIncineratorItem.getRequiredChargeTicks(tool));
        int ticksUsing = entity.getTicksUsingItem();
        float normalizedProgress = Mth.clamp((ticksUsing * 60.0F) / requiredTicks, 1.0F, 60.0F);
        float ageWithDelta = entity.tickCount + event.getPartialTick();
        ResourceLocation sigilTexture = TheIncineratorItem.hasSoulResonance(tool) ? SOUL_FLAME_SIGIL : FLAME_SIGIL;

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();
        VertexConsumer consumer = ItemRenderer.getFoilBufferDirect(
                event.getMultiBufferSource(), RenderType.entityTranslucentEmissive(sigilTexture), false, true);
        poseStack.translate(0.0D, 0.001D, 0.0D);
        float scale = normalizedProgress * 0.05F;
        poseStack.scale(scale, scale, scale);
        poseStack.mulPose(Axis.YP.rotationDegrees(90.0F + ageWithDelta));

        PoseStack.Pose pose = poseStack.last();
        Matrix4f poseMatrix = pose.pose();
        Matrix3f normalMatrix = pose.normal();
        drawSigilVertex(poseMatrix, normalMatrix, consumer, -1.0F, -1.0F, 0.0F, 0.0F);
        drawSigilVertex(poseMatrix, normalMatrix, consumer, -1.0F, 1.0F, 0.0F, 1.0F);
        drawSigilVertex(poseMatrix, normalMatrix, consumer, 1.0F, 1.0F, 1.0F, 1.0F);
        drawSigilVertex(poseMatrix, normalMatrix, consumer, 1.0F, -1.0F, 1.0F, 0.0F);
        poseStack.popPose();
    }

    private static void drawSigilVertex(Matrix4f poseMatrix, Matrix3f normalMatrix, VertexConsumer consumer,
                                        float x, float z, float u, float v) {
        consumer.vertex(poseMatrix, x, 0.0F, z)
                .color(255, 255, 255, 255)
                .uv(u, v)
                .overlayCoords(OverlayTexture.NO_OVERLAY)
                .uv2(240)
                .normal(normalMatrix, 1.0F, 1.0F, 0.0F)
                .endVertex();
    }
}
