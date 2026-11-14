package org.hp.tinkers_of_cataclysm.client;

import com.github.L_Ender.lionfishapi.client.model.tools.AdvancedEntityModel;
import com.github.L_Ender.lionfishapi.client.model.tools.AdvancedModelBox;
import com.github.L_Ender.lionfishapi.client.model.tools.BasicModelPart;
import com.google.common.collect.ImmutableList;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

public class LaserGatlingPartModel extends AdvancedEntityModel<Entity> {
    public enum Part {
        BARREL,
        RECEIVER,
        GRIP,
        HANDLE,
        FULL
    }

    private final AdvancedModelBox root;
    private final AdvancedModelBox coreRoot;
    private final AdvancedModelBox core;
    private final AdvancedModelBox core2;
    private final AdvancedModelBox handle;
    private final AdvancedModelBox gatling;

    public LaserGatlingPartModel(Part part) {
        this.texWidth = 128;
        this.texHeight = 128;

        this.root = new AdvancedModelBox(this);
        this.root.setRotationPoint(0.0F, 24.0F, 0.0F);
        if (part == Part.HANDLE || part == Part.FULL) {
            this.root.setTextureOffset(0, 0).addBox(-2.5F, -9.0F, 6.0F, 5.0F, 9.0F, 5.0F, 0.0F, false);
            this.root.setTextureOffset(41, 30).addBox(-1.0F, -12.0F, 11.0F, 2.0F, 9.0F, 2.0F, 0.0F, false);
            this.root.setTextureOffset(62, 0).addBox(-2.5F, -4.0F, -2.0F, 5.0F, 4.0F, 8.0F, 0.0F, false);
        }
        if (part == Part.RECEIVER || part == Part.FULL) {
            this.root.setTextureOffset(0, 0).addBox(-4.0F, -6.0F, -17.0F, 8.0F, 4.0F, 25.0F, 0.1F, false);
            this.root.setTextureOffset(0, 30).addBox(-4.0F, -10.2F, -17.0F, 8.0F, 4.0F, 24.0F, 0.1F, false);
        }

        this.coreRoot = new AdvancedModelBox(this);
        this.coreRoot.setRotationPoint(-1.5F, 0.0F, 4.0F);
        this.root.addChild(this.coreRoot);
        setRotationAngle(this.coreRoot, 0.0F, 0.0F, 0.7418F);

        this.core = new AdvancedModelBox(this);
        this.core.setRotationPoint(-1.0F, -10.0F, 2.0F);
        this.coreRoot.addChild(this.core);

        this.core2 = new AdvancedModelBox(this);
        this.core2.setRotationPoint(-4.0F, -8.0F, -8.0F);
        this.coreRoot.addChild(this.core2);

        if (part == Part.RECEIVER || part == Part.FULL) {
            this.coreRoot.setTextureOffset(0, 41).addBox(-4.0F, -10.0F, -1.0F, 5.0F, 5.0F, 5.0F, 0.0F, false);
            this.core.setTextureOffset(16, 0).addBox(-1.0F, -2.0F, -1.5F, 2.0F, 2.0F, 2.0F, 0.0F, false);
            this.core.setTextureOffset(0, 21).addBox(-1.0F, -2.0F, -1.5F, 2.0F, 1.0F, 2.0F, 0.1F, false);
            this.core2.setTextureOffset(16, 15).addBox(-1.0F, -4.0F, 8.5F, 2.0F, 1.0F, 2.0F, 0.1F, false);
            this.core2.setTextureOffset(42, 0).addBox(-1.0F, -4.0F, 8.5F, 2.0F, 5.0F, 2.0F, 0.0F, false);
        }

        this.handle = new AdvancedModelBox(this);
        this.handle.setRotationPoint(1.5F, 0.0F, -4.0F);
        this.root.addChild(this.handle);
        setRotationAngle(this.handle, 0.0F, 0.0F, -0.7418F);
        if (part == Part.GRIP || part == Part.FULL) {
            this.handle.setTextureOffset(0, 30).addBox(-1.0F, -10.0F, 7.0F, 5.0F, 5.0F, 5.0F, 0.0F, false);
            this.handle.setTextureOffset(10, 16).addBox(1.5F, -13.0F, 7.0F, 0.0F, 3.0F, 5.0F, 0.0F, false);
            this.handle.setTextureOffset(0, 15).addBox(-0.5F, -13.0F, 7.0F, 2.0F, 0.0F, 5.0F, 0.0F, false);
        }

        this.gatling = new AdvancedModelBox(this);
        this.gatling.setRotationPoint(0.0F, -6.0F, 6.0F);
        this.root.addChild(this.gatling);
        if (part == Part.BARREL || part == Part.FULL) {
            this.gatling.setTextureOffset(0, 59).addBox(-2.0F, -2.0F, -9.0F, 4.0F, 4.0F, 9.0F, 0.0F, false);
            this.gatling.setTextureOffset(48, 49).addBox(-0.5F, -4.0F, -22.0F, 1.0F, 3.0F, 17.0F, 0.0F, false);
            this.gatling.setTextureOffset(42, 0).addBox(-0.5F, 1.0F, -22.0F, 1.0F, 3.0F, 17.0F, 0.0F, false);
            this.gatling.setTextureOffset(41, 30).addBox(1.0F, -0.5F, -22.0F, 3.0F, 1.0F, 17.0F, 0.0F, false);
            this.gatling.setTextureOffset(41, 30).addBox(-4.0F, -0.5F, -22.0F, 3.0F, 1.0F, 17.0F, 0.0F, false);
        }

        this.updateDefaultPose();
    }

    @Override
    public void setupAnim(Entity entity, float openAmount, float switchProgress, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.resetToDefaultPose();
        this.core.rotationPointY += Mth.cos(ageInTicks) + 1.0F;
        this.core2.rotationPointY += Mth.cos(ageInTicks + (float) Math.PI) + 1.0F;
        this.gatling.rotateAngleZ -= openAmount * 0.75F;
        this.root.rotationPointZ += Mth.cos(openAmount * 2.0F) + 1.0F;
    }

    private static void setRotationAngle(AdvancedModelBox box, float x, float y, float z) {
        box.rotateAngleX = x;
        box.rotateAngleY = y;
        box.rotateAngleZ = z;
    }

    @Override
    public Iterable<AdvancedModelBox> getAllParts() {
        return ImmutableList.of(this.root, this.coreRoot, this.handle, this.core, this.core2, this.gatling);
    }

    @Override
    public BasicModelPart root() {
        return this.root;
    }
}
