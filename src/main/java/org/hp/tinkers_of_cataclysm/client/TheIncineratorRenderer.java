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
import org.hp.tinkers_of_cataclysm.item.TheIncineratorItem;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public final class TheIncineratorRenderer extends BlockEntityWithoutLevelRenderer {
    public static final TheIncineratorRenderer INSTANCE = new TheIncineratorRenderer();

    private final TheIncineratorPartModel bladeModel = new TheIncineratorPartModel(TheIncineratorPartModel.Part.BLADE);
    private final TheIncineratorPartModel plateModel = new TheIncineratorPartModel(TheIncineratorPartModel.Part.PLATE);
    private final TheIncineratorPartModel gripModel = new TheIncineratorPartModel(TheIncineratorPartModel.Part.HANDLE_GRIP);
    private final TheIncineratorPartModel pommelModel = new TheIncineratorPartModel(TheIncineratorPartModel.Part.HANDLE_POMMEL);
    private final TheIncineratorPartModel fullModel = new TheIncineratorPartModel(TheIncineratorPartModel.Part.FULL);

    private TheIncineratorRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        ToolStack tool = ToolStack.from(stack);
        boolean foil = stack.hasFoil();
        boolean soulResonance = TheIncineratorItem.hasSoulResonance(tool);

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(1.0F, -1.0F, -1.0F);

        ResourceLocation tintableTexture = TheIncineratorRuntimeTextures.getTintableTexture();
        VertexConsumer tintBuffer = ItemRenderer.getFoilBufferDirect(
                bufferSource, RenderType.entityCutoutNoCull(tintableTexture), false, foil);

        renderTintedPart(this.bladeModel, tool, 0, poseStack, tintBuffer, packedLight, packedOverlay);
        renderTintedPart(this.plateModel, tool, 1, poseStack, tintBuffer, packedLight, packedOverlay);
        renderTintedPart(this.gripModel, tool, 2, poseStack, tintBuffer, packedLight, packedOverlay);
        renderTintedPart(this.pommelModel, tool, 3, poseStack, tintBuffer, packedLight, packedOverlay);

        if (TheIncineratorRuntimeTextures.isReady()) {
            this.fullModel.setupAnim(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);

            VertexConsumer accentBuffer = ItemRenderer.getFoilBufferDirect(
                    bufferSource,
                    RenderType.entityCutoutNoCull(TheIncineratorRuntimeTextures.getAccentTexture(soulResonance)),
                    false,
                    foil);
            this.fullModel.renderToBuffer(poseStack, accentBuffer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

            VertexConsumer glowBuffer = ItemRenderer.getFoilBufferDirect(
                    bufferSource, RenderType.eyes(TheIncineratorRuntimeTextures.getGlowTexture()), false, foil);
            if (soulResonance) {
                this.fullModel.renderToBuffer(poseStack, glowBuffer, LightTexture.FULL_BRIGHT, packedOverlay, 0.45F, 0.92F, 1.0F, 1.0F);
            } else {
                this.fullModel.renderToBuffer(poseStack, glowBuffer, LightTexture.FULL_BRIGHT, packedOverlay, 1.0F, 0.72F, 0.35F, 1.0F);
            }
        }

        poseStack.popPose();
    }

    private static void renderTintedPart(TheIncineratorPartModel model, ToolStack tool, int materialIndex,
                                         PoseStack poseStack, VertexConsumer consumer,
                                         int packedLight, int packedOverlay) {
        int color = getMaterialColor(tool, materialIndex);
        float red = ((color >>> 16) & 0xFF) / 255.0F;
        float green = ((color >>> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        model.setupAnim(null, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F);
        model.renderToBuffer(poseStack, consumer, packedLight, packedOverlay, red, green, blue, 1.0F);
    }

    private static int getMaterialColor(ToolStack tool, int materialIndex) {
        if (materialIndex < 0 || materialIndex >= tool.getMaterials().size()) {
            return 0xFFFFFF;
        }
        MaterialVariant variant = tool.getMaterials().get(materialIndex);
        return MaterialRenderInfoLoader.INSTANCE.getRenderInfo(variant.getVariant())
                .map(MaterialRenderInfo::vertexColor)
                .orElse(0xFFFFFF);
    }
}
