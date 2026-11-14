package org.hp.tinkers_of_cataclysm.client;

import com.github.L_Ender.cataclysm.client.render.CMItemstackRenderer;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.BlockEntityWithoutLevelRenderer;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.item.ItemStack;
import org.hp.tinkers_of_cataclysm.item.LaserGatlingItem;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfo;
import slimeknights.tconstruct.library.client.materials.MaterialRenderInfoLoader;
import slimeknights.tconstruct.library.materials.definition.MaterialVariant;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public final class LaserGatlingRenderer extends BlockEntityWithoutLevelRenderer {
    public static final LaserGatlingRenderer INSTANCE = new LaserGatlingRenderer();

    private final LaserGatlingPartModel barrelModel = new LaserGatlingPartModel(LaserGatlingPartModel.Part.BARREL);
    private final LaserGatlingPartModel receiverModel = new LaserGatlingPartModel(LaserGatlingPartModel.Part.RECEIVER);
    private final LaserGatlingPartModel gripModel = new LaserGatlingPartModel(LaserGatlingPartModel.Part.GRIP);
    private final LaserGatlingPartModel handleModel = new LaserGatlingPartModel(LaserGatlingPartModel.Part.HANDLE);
    private final LaserGatlingPartModel fullModel = new LaserGatlingPartModel(LaserGatlingPartModel.Part.FULL);

    private LaserGatlingRenderer() {
        super(Minecraft.getInstance().getBlockEntityRenderDispatcher(), Minecraft.getInstance().getEntityModels());
    }

    @Override
    public void renderByItem(ItemStack stack, ItemDisplayContext context, PoseStack poseStack,
                             MultiBufferSource bufferSource, int packedLight, int packedOverlay) {
        Minecraft minecraft = Minecraft.getInstance();
        LocalPlayer player = minecraft.player;
        float partialTick = minecraft.getPartialTick();
        float ageInTicks = player == null
                ? (float) CMItemstackRenderer.ticksExisted
                : (minecraft.isPaused() ? (float) player.tickCount : (float) player.tickCount + partialTick);
        boolean spinning = player != null
                && (LaserGatlingItem.isCharged(stack)
                || (player.isUsingItem() && player.getUseItem() == stack));
        float openAmount = spinning ? ageInTicks : 0.0F;

        ToolStack tool = ToolStack.from(stack);
        boolean foil = stack.hasFoil();

        poseStack.pushPose();
        poseStack.translate(0.5F, 0.5F, 0.5F);
        poseStack.scale(1.0F, -1.0F, -1.0F);

        ResourceLocation tintableTexture = LaserGatlingRuntimeTextures.getTintableTexture();
        VertexConsumer tintBuffer = ItemRenderer.getFoilBufferDirect(
                bufferSource, RenderType.entityCutoutNoCull(tintableTexture), false, foil);

        renderTintedPart(this.barrelModel, tool, 0, openAmount, ageInTicks,
                poseStack, tintBuffer, packedLight, packedOverlay);
        renderTintedPart(this.receiverModel, tool, 1, openAmount, ageInTicks,
                poseStack, tintBuffer, packedLight, packedOverlay);
        renderTintedPart(this.gripModel, tool, 2, openAmount, ageInTicks,
                poseStack, tintBuffer, packedLight, packedOverlay);
        renderTintedPart(this.handleModel, tool, 3, openAmount, ageInTicks,
                poseStack, tintBuffer, packedLight, packedOverlay);

        this.fullModel.setupAnim(null, openAmount, 0.0F, ageInTicks, 0.0F, 0.0F);

        VertexConsumer accentBuffer = ItemRenderer.getFoilBufferDirect(
                bufferSource, RenderType.entityCutoutNoCull(LaserGatlingRuntimeTextures.getRedAccentTexture()), false, foil);
        this.fullModel.renderToBuffer(poseStack, accentBuffer, packedLight, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

        VertexConsumer glowBuffer = ItemRenderer.getFoilBufferDirect(
                bufferSource, RenderType.eyes(LaserGatlingRuntimeTextures.getGlowTexture()), false, foil);
        this.fullModel.renderToBuffer(poseStack, glowBuffer, LightTexture.FULL_BRIGHT, packedOverlay, 1.0F, 1.0F, 1.0F, 1.0F);

        poseStack.popPose();
    }

    private static void renderTintedPart(LaserGatlingPartModel model, ToolStack tool, int materialIndex,
                                         float openAmount, float ageInTicks, PoseStack poseStack,
                                         VertexConsumer consumer, int packedLight, int packedOverlay) {
        int color = getMaterialColor(tool, materialIndex);
        float red = ((color >>> 16) & 0xFF) / 255.0F;
        float green = ((color >>> 8) & 0xFF) / 255.0F;
        float blue = (color & 0xFF) / 255.0F;
        model.setupAnim(null, openAmount, 0.0F, ageInTicks, 0.0F, 0.0F);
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
