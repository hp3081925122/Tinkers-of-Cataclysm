package org.hp.tinkers_of_cataclysm.entity;

import com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.entity.ProjectileWithPower;

public class GatlingLaserBeamEntity extends Laser_Beam_Entity implements ProjectileWithPower {
    private float power;
    private float powerScale = 1.0F;

    public GatlingLaserBeamEntity(LivingEntity shooter, Vec3 direction, Level level, float power, float powerScale) {
        super(shooter, direction, level, Math.max(0.5F, power * powerScale));
        this.power = power;
        this.powerScale = powerScale > 0.0F ? powerScale : 1.0F;
    }

    @Override
    public float getPower() {
        return this.power;
    }

    @Override
    public void setPower(float power) {
        this.power = power;
        this.setDamage(Math.max(0.0F, power * this.powerScale));
    }

    @Override
    public float getDamage() {
        return super.getDamage();
    }

    @Override
    public void addAdditionalSaveData(CompoundTag compound) {
        super.addAdditionalSaveData(compound);
        compound.putFloat("tic_power", this.power);
        compound.putFloat("tic_power_scale", this.powerScale);
    }

    @Override
    public void readAdditionalSaveData(CompoundTag compound) {
        super.readAdditionalSaveData(compound);
        if (compound.contains("tic_power_scale", 5)) {
            float loadedScale = compound.getFloat("tic_power_scale");
            this.powerScale = loadedScale > 0.0F ? loadedScale : 1.0F;
        }
        if (compound.contains("tic_power", 5)) {
            this.power = compound.getFloat("tic_power");
        } else {
            this.power = this.getDamage() / this.powerScale;
        }
    }
}
