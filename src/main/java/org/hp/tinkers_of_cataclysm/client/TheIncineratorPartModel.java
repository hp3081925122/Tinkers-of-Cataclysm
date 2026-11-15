package org.hp.tinkers_of_cataclysm.client;

import com.github.L_Ender.lionfishapi.client.model.tools.AdvancedEntityModel;
import com.github.L_Ender.lionfishapi.client.model.tools.AdvancedModelBox;
import com.github.L_Ender.lionfishapi.client.model.tools.BasicModelPart;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Entity;

public class TheIncineratorPartModel extends AdvancedEntityModel<Entity> {
    public enum Part {
        BLADE,
        BLADE_ONLY,
        PLATE,
        HANDLE_GRIP,
        HANDLE_POMMEL,
        FULL
    }

    private final AdvancedModelBox root;
    private final AdvancedModelBox blade;
    private final AdvancedModelBox blade2;
    private final AdvancedModelBox bladeMid;
    private final AdvancedModelBox handleCore;
    private final AdvancedModelBox core;
    private final AdvancedModelBox upperGuard;
    private final AdvancedModelBox lowerGuard;

    public TheIncineratorPartModel(Part part) {
        this.texWidth = 128;
        this.texHeight = 128;

        this.root = new AdvancedModelBox(this);
        this.root.setRotationPoint(0.0F, 24.0F, 0.0F);
        if (part == Part.HANDLE_GRIP || part == Part.FULL) {
            this.root.setTextureOffset(0, 54).addBox(-1.5F, -23.0F, -1.5F, 3.0F, 12.0F, 3.0F, 0.0F, false);
        }
        if (part == Part.HANDLE_POMMEL || part == Part.FULL) {
            this.root.setTextureOffset(49, 53).addBox(-2.5F, -11.0F, -2.5F, 5.0F, 2.0F, 5.0F, 0.0F, false);
        }
        if (part == Part.BLADE || part == Part.BLADE_ONLY || part == Part.FULL) {
            this.root.setTextureOffset(0, 0).addBox(0.0F, -66.0F, -6.5F, 0.0F, 40.0F, 13.0F, 0.0F, false);
            this.root.setTextureOffset(27, 0).addBox(-0.5F, -66.0F, -3.5F, 1.0F, 40.0F, 7.0F, 0.0F, false);
        }

        this.blade = new AdvancedModelBox(this);
        this.blade.setRotationPoint(0.0F, -66.0F, 0.0F);
        this.root.addChild(this.blade);
        setRotationAngle(this.blade, -0.7854F, 0.0F, 0.0F);
        if (part == Part.BLADE || part == Part.BLADE_ONLY || part == Part.FULL) {
            this.blade.setTextureOffset(0, 0).addBox(-0.5F, -2.5F, -2.5F, 1.0F, 5.0F, 5.0F, -0.01F, false);
        }

        this.blade2 = new AdvancedModelBox(this);
        this.blade2.setRotationPoint(0.0F, -66.0F, 0.0F);
        this.root.addChild(this.blade2);
        setRotationAngle(this.blade2, -0.7854F, 0.0F, 0.0F);
        if (part == Part.BLADE || part == Part.BLADE_ONLY || part == Part.FULL) {
            this.blade2.setTextureOffset(35, 39).addBox(0.0F, -4.5F, -4.5F, 0.0F, 9.0F, 9.0F, 0.0F, false);
        }

        this.bladeMid = new AdvancedModelBox(this);
        this.bladeMid.setRotationPoint(0.0F, -25.8F, 0.0F);
        this.root.addChild(this.bladeMid);
        setRotationAngle(this.bladeMid, 0.7854F, 0.0F, 0.0F);
        if (part == Part.PLATE || part == Part.FULL) {
            this.bladeMid.setTextureOffset(22, 53).addBox(-1.5F, -2.5F, -2.5F, 3.0F, 5.0F, 5.0F, 0.5F, false);
            this.bladeMid.setTextureOffset(54, 48).addBox(-1.0F, -0.5F, -5.5F, 2.0F, 1.0F, 3.0F, 0.0F, false);
            this.bladeMid.setTextureOffset(27, 48).addBox(-1.0F, 2.5F, -0.5F, 2.0F, 3.0F, 1.0F, 0.0F, false);
        }

        this.handleCore = new AdvancedModelBox(this);
        this.handleCore.setRotationPoint(0.0F, -4.5F, 0.0F);
        this.root.addChild(this.handleCore);
        setRotationAngle(this.handleCore, -0.7854F, 0.0F, 0.0F);
        if (part == Part.HANDLE_POMMEL || part == Part.FULL) {
            this.handleCore.setTextureOffset(45, 35).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, 0.7F, false);
        }

        this.core = new AdvancedModelBox(this);
        this.core.setRotationPoint(0.0F, -4.5F, 0.0F);
        this.root.addChild(this.core);
        if (part == Part.BLADE || part == Part.FULL) {
            this.core.setTextureOffset(44, 24).addBox(-2.5F, -2.5F, -2.5F, 5.0F, 5.0F, 5.0F, 0.0F, false);
        }

        this.upperGuard = new AdvancedModelBox(this);
        this.upperGuard.setRotationPoint(0.0F, -25.5F, 0.9F);
        this.root.addChild(this.upperGuard);
        setRotationAngle(this.upperGuard, -0.1745F, 0.0F, 0.0F);
        if (part == Part.PLATE || part == Part.FULL) {
            this.upperGuard.setTextureOffset(44, 12).addBox(-1.0F, -3.0F, 4.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
            this.upperGuard.setTextureOffset(37, 0).addBox(-1.0F, -1.0F, 0.0F, 2.0F, 2.0F, 4.0F, 0.0F, false);
            this.upperGuard.setTextureOffset(42, 58).addBox(-0.5F, -1.0F, 4.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
            this.upperGuard.setTextureOffset(60, 40).addBox(-0.5F, -2.0F, 3.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
            this.upperGuard.setTextureOffset(56, 12).addBox(-0.5F, -3.0F, 3.0F, 1.0F, 1.0F, 7.0F, 0.0F, false);
            this.upperGuard.setTextureOffset(60, 21).addBox(-0.5F, -6.0F, 6.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
            this.upperGuard.setTextureOffset(13, 54).addBox(-0.5F, -7.0F, 10.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
            this.upperGuard.setTextureOffset(44, 12).addBox(-0.5F, -5.0F, 3.0F, 1.0F, 2.0F, 9.0F, 0.0F, false);
        }

        this.lowerGuard = new AdvancedModelBox(this);
        this.lowerGuard.setRotationPoint(0.0F, -25.5F, -1.9F);
        this.root.addChild(this.lowerGuard);
        setRotationAngle(this.lowerGuard, 0.1745F, 0.0F, 0.0F);
        if (part == Part.PLATE || part == Part.FULL) {
            this.lowerGuard.setTextureOffset(27, 0).addBox(-1.0F, -3.0F, -4.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
            this.lowerGuard.setTextureOffset(14, 0).addBox(-1.0F, -1.0F, -3.0F, 2.0F, 2.0F, 4.0F, 0.0F, false);
            this.lowerGuard.setTextureOffset(14, 7).addBox(-0.5F, -1.0F, -6.0F, 1.0F, 1.0F, 4.0F, 0.0F, false);
            this.lowerGuard.setTextureOffset(33, 58).addBox(-0.5F, -2.0F, -8.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
            this.lowerGuard.setTextureOffset(56, 0).addBox(-0.5F, -3.0F, -9.0F, 1.0F, 1.0F, 7.0F, 0.0F, false);
            this.lowerGuard.setTextureOffset(13, 58).addBox(-0.5F, -6.0F, -11.0F, 1.0F, 1.0F, 6.0F, 0.0F, false);
            this.lowerGuard.setTextureOffset(46, 0).addBox(-0.5F, -7.0F, -11.0F, 1.0F, 1.0F, 2.0F, 0.0F, false);
            this.lowerGuard.setTextureOffset(44, 0).addBox(-0.5F, -5.0F, -11.0F, 1.0F, 2.0F, 9.0F, 0.0F, false);
        }

        this.updateDefaultPose();
    }

    @Override
    public void setupAnim(Entity entity, float limbSwing, float limbSwingAmount, float ageInTicks,
                          float netHeadYaw, float headPitch) {
        this.resetToDefaultPose();
    }

    private static void setRotationAngle(AdvancedModelBox box, float x, float y, float z) {
        box.rotateAngleX = x;
        box.rotateAngleY = y;
        box.rotateAngleZ = z;
    }

    @Override
    public Iterable<AdvancedModelBox> getAllParts() {
        return ImmutableList.of(
                this.root, this.blade, this.blade2, this.bladeMid,
                this.handleCore, this.core, this.upperGuard, this.lowerGuard);
    }

    @Override
    public BasicModelPart root() {
        return this.root;
    }
}
