package org.hp.tinkers_of_cataclysm.client;

import com.github.L_Ender.lionfishapi.client.model.tools.AdvancedEntityModel;
import com.github.L_Ender.lionfishapi.client.model.tools.AdvancedModelBox;
import com.github.L_Ender.lionfishapi.client.model.tools.BasicModelPart;
import com.google.common.collect.ImmutableList;
import net.minecraft.world.entity.Entity;

public class TidalClawsPartModel extends AdvancedEntityModel<Entity> {
    public enum Part {
        CLAW,
        GAUNTLET,
        HANDLE,
        BINDING,
        FULL
    }

    private final AdvancedModelBox root;
    private final AdvancedModelBox handguard;
    private final AdvancedModelBox jaw;
    private final AdvancedModelBox rightJaw;
    private final AdvancedModelBox leftJaw;
    private final AdvancedModelBox upperFin;
    private final AdvancedModelBox lowerFin;

    public TidalClawsPartModel(Part part) {
        this.texWidth = 64;
        this.texHeight = 64;

        this.root = new AdvancedModelBox(this);
        this.root.setRotationPoint(0.0F, 21.0F, 0.0F);
        if (part == Part.GAUNTLET || part == Part.FULL) {
            this.root.setTextureOffset(0, 9).addBox(-3.0F, -3.0F, 0.0F, 6.0F, 6.0F, 3.0F, 0.01F, false);
        }

        this.handguard = new AdvancedModelBox(this);
        this.handguard.setRotationPoint(-3.0F, 0.0F, 1.5F);
        this.root.addChild(this.handguard);
        setRotationAngle(this.handguard, 0.0F, -0.1745F, 0.0F);
        if (part == Part.BINDING || part == Part.FULL) {
            this.handguard.setTextureOffset(13, 13).addBox(-1.0F, -2.0F, 0.0F, 2.0F, 4.0F, 6.0F, 0.0F, false);
        }

        this.jaw = new AdvancedModelBox(this);
        this.jaw.setRotationPoint(0.0F, 3.0F, 0.0F);
        this.root.addChild(this.jaw);

        this.rightJaw = new AdvancedModelBox(this);
        this.rightJaw.setRotationPoint(-1.5F, -3.0F, 0.0F);
        this.jaw.addChild(this.rightJaw);
        setRotationAngle(this.rightJaw, 0.0F, 0.2618F, 0.0F);

        this.leftJaw = new AdvancedModelBox(this);
        this.leftJaw.setRotationPoint(1.95F, -3.0F, 0.4F);
        this.jaw.addChild(this.leftJaw);
        setRotationAngle(this.leftJaw, 0.0F, -0.3491F, 0.0F);

        if (part == Part.CLAW || part == Part.FULL) {
            this.jaw.setTextureOffset(23, 0).addBox(-2.0F, -5.5F, -2.0F, 4.0F, 0.0F, 2.0F, 0.0F, false);
            this.jaw.setTextureOffset(23, 0).addBox(-2.0F, -0.5F, -2.0F, 4.0F, 0.0F, 2.0F, 0.0F, false);

            this.rightJaw.setTextureOffset(11, 24).addBox(-2.0F, -3.0F, -3.0F, 2.0F, 6.0F, 3.0F, 0.0F, false);
            this.rightJaw.setTextureOffset(30, 19).addBox(-2.0F, -2.0F, -4.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
            this.rightJaw.setTextureOffset(24, 9).addBox(0.0F, -3.0F, -3.0F, 2.0F, 6.0F, 3.0F, 0.0F, false);
            this.rightJaw.setTextureOffset(0, 29).addBox(0.0F, -2.0F, -4.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);

            this.leftJaw.setTextureOffset(22, 24).addBox(0.0F, -3.0F, -3.0F, 1.0F, 6.0F, 3.0F, 0.0F, false);
            this.leftJaw.setTextureOffset(31, 3).addBox(0.0F, -2.0F, -4.0F, 1.0F, 4.0F, 1.0F, 0.0F, false);
            this.leftJaw.setTextureOffset(0, 0).addBox(-2.0F, -2.0F, -4.0F, 2.0F, 4.0F, 1.0F, 0.0F, false);
            this.leftJaw.setTextureOffset(0, 19).addBox(-2.0F, -3.0F, -3.0F, 2.0F, 6.0F, 3.0F, 0.0F, false);
        }

        this.upperFin = new AdvancedModelBox(this);
        this.upperFin.setRotationPoint(0.0F, -3.0F, 0.0F);
        this.root.addChild(this.upperFin);
        setRotationAngle(this.upperFin, 0.48F, -0.3054F, 0.0F);
        if (part == Part.HANDLE || part == Part.FULL) {
            this.upperFin.setTextureOffset(0, 0).addBox(-5.0F, 0.0F, 0.0F, 7.0F, 0.0F, 8.0F, 0.0F, false);
        }

        this.lowerFin = new AdvancedModelBox(this);
        this.lowerFin.setRotationPoint(0.0F, 4.0F, 0.0F);
        this.root.addChild(this.lowerFin);
        setRotationAngle(this.lowerFin, -0.48F, -0.3054F, 0.0F);
        if (part == Part.HANDLE || part == Part.FULL) {
            this.lowerFin.setTextureOffset(0, 0).addBox(-5.0F, -1.0F, 0.0F, 7.0F, 0.0F, 8.0F, 0.0F, false);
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
                this.root, this.handguard, this.jaw,
                this.rightJaw, this.leftJaw, this.upperFin, this.lowerFin);
    }

    @Override
    public BasicModelPart root() {
        return this.root;
    }
}
