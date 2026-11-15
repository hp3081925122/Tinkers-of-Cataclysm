package org.hp.tinkers_of_cataclysm.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.materials.definition.MaterialId;
import slimeknights.tconstruct.library.materials.definition.MaterialVariantId;
import slimeknights.tconstruct.library.tools.part.IMaterialItem;

public final class IncineratorBladeRenderer extends BlockEntityWithoutLevelRenderer {
    public static final IncineratorBladeRenderer INSTANCE = new IncineratorBladeRenderer();

    private static final MaterialId IGNITIUM_MATERIAL =
            new MaterialId(Tinkers_of_cataclysm.MODID, "ignitium");
    private static final float BLADE_CENTER_OFFSET_Y = 1.57375F;

    private final TheIncineratorPartModel bladeModel =
            new TheIncineratorPartModel(TheIncineratorPartModel.Part.BLADE_ONLY);

    private IncineratorBladeRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        MaterialVariantId material = IMaterialItem.getMaterialFromStack(stack);
        boolean foil = stack.hasFoil();
        boolean soulResonance = IGNITIUM_MATERIAL.equals(material.getId());

        int color = MaterialRenderInfoLoader.INSTANCE.getRenderInfo(material)
                .map(MaterialRenderInfo::vertexColor)
                .orElse(0xFFFFFF);
        float red = ((color >>> 16) & 0xFF) / 255.0F;
        float green = ((color >>> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(1.0F, -1.0F, -1.0F);
        poseStack.translate(0.0F, BLADE_CENTER_OFFSET_Y, 0.0F);

        this.bladeModel.setupAnim(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

        ResourceLocation tintableTexture = TheIncineratorRuntimeTextures.getTintableTexture();
        VertexConsumer tintBuffer = ItemRenderer.getFoilBufferDirect(
                bufferSource, RenderType.entityCutoutNoCull(tintableTexture), false, foil);
        this.bladeModel.renderToBuffer(poseStack, tintBuffer, packedLight, packedOverlay, red, green, blue, 1.0F);

        if (TheIncineratorRuntimeTextures.isReady()) {
            VertexConsumer accentBuffer = ItemRenderer.getFoilBufferDirect(
                    bufferSource,
                    RenderType.entityCutoutNoCull(TheIncineratorRuntimeTextures.getAccentTexture(soulResonance)),
                    false,
                    foil);
            this.bladeModel.renderToBuffer(poseStack, accentBuffer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

            VertexConsumer glowBuffer = ItemRenderer.getFoilBufferDirect(
                    bufferSource, RenderType.eyes(TheIncineratorRuntimeTextures.getGlowTexture()), false, foil);
            if (soulResonance) {
                this.bladeModel.renderToBuffer(poseStack, glowBuffer, LightTexture.FULL_BRIGHT, packedOverlay, 0.45F, 0.92F, 1.0F, 1.0F);
            } else {
                this.bladeModel.renderToBuffer(poseStack, glowBuffer, LightTexture.FULL_BRIGHT, packedOverlay, 1.0F, 0.72F, 0.35F, 1.0F);
            }
        }

        poseStack.popPose();
    }
}
