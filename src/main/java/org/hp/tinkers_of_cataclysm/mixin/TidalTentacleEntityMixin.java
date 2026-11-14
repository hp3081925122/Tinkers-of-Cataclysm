package org.hp.tinkers_of_cataclysm.mixin;

import com.github.L_Ender.cataclysm.entity.projectile.Tidal_Tentacle_Entity;
import com.github.L_Ender.cataclysm.entity.util.TidalTentacleUtil;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import org.hp.tinkers_of_cataclysm.entity.TentacleDamageAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Tidal_Tentacle_Entity.class)
public abstract class TidalTentacleEntityMixin implements TentacleDamageAccess {
    @Shadow(remap = false)
    @Final
    private static EntityDataAccessor<Float> DAMAGE;

    @Shadow(remap = false)
    public abstract boolean isRetracting();

    @Shadow(remap = false)
    public abstract Entity getCreatorEntity();

    @Shadow(remap = false)
    public abstract Entity getToEntity();

    @Shadow(remap = false)
    public abstract int getFromEntityID();

    @Shadow(remap = false)
    public abstract void setFromEntityID(int id);

    @Shadow(remap = false)
    public abstract void setProgress(float progress);

    @Unique
    private int toc$launchDelayTicks = 0;

    @Unique
    private boolean toc$bypassInitialInvuln = false;

    @Unique
    private boolean toc$dealtInitialHit = false;

    @Override
    public void toc$setTentacleDamage(float damage) {
        ((Entity) (Object) this).getEntityData().set(DAMAGE, damage);
    }

    @Override
    public float toc$getTentacleDamage() {
        return ((Entity) (Object) this).getEntityData().get(DAMAGE);
    }

    @Override
    public void toc$setLaunchDelayTicks(int ticks) {
        this.toc$launchDelayTicks = Math.max(0, ticks);
    }

    @Override
    public void toc$setBypassInitialInvuln(boolean bypass) {
        this.toc$bypassInitialInvuln = bypass;
    }

    @Override
    public boolean toc$shouldBypassInitialInvuln() {
        return this.toc$bypassInitialInvuln;
    }

    @Inject(method = "tick", at = @At("HEAD"), cancellable = true)
    private void toc$handleLaunchDelay(CallbackInfo ci) {
        Entity self = (Entity) (Object) this;
        if (!self.level().isClientSide) {
            if (this.toc$launchDelayTicks > 0) {
                this.toc$launchDelayTicks--;
                Entity creator = this.getCreatorEntity();
                Entity target = this.getToEntity();
                if (!(creator instanceof LivingEntity living) || !living.isAlive() || target == null || !target.isAlive()) {
                    self.discard();
                    ci.cancel();
                    return;
                }
                self.copyPosition(living);
                if (this.toc$launchDelayTicks > 0) {
                    ci.cancel();
                    return;
                }
                this.setFromEntityID(living.getId());
                this.setProgress(0.0F);
                self.tickCount = 1;
                TidalTentacleUtil.setLastTentacle(living, (Tidal_Tentacle_Entity) (Object) this);
            }
        } else if (this.getFromEntityID() == -1) {
            ci.cancel();
        }
    }

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/entity/Entity;hurt(Lnet/minecraft/world/damagesource/DamageSource;F)Z"
            )
    )
    private boolean toc$hurtWithSplitBypass(Entity target, DamageSource source, float amount) {
        if (this.toc$bypassInitialInvuln && !this.toc$dealtInitialHit) {
            this.toc$dealtInitialHit = true;
            target.invulnerableTime = 0;
        }
        return target.hurt(source, amount);
    }

    @Inject(method = "updateLastTendon", at = @At("HEAD"), remap = false)
    private void toc$propagateDamageToChainedTentacle(Tidal_Tentacle_Entity tendon, CallbackInfo ci) {
        if (tendon != null && !this.isRetracting() && tendon instanceof TentacleDamageAccess access) {
            access.toc$setTentacleDamage(this.toc$getTentacleDamage());
            access.toc$setBypassInitialInvuln(this.toc$shouldBypassInitialInvuln());
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void toc$saveTentacleDamage(CompoundTag tag, CallbackInfo ci) {
        tag.putFloat("toc_tentacle_damage", this.toc$getTentacleDamage());
        tag.putInt("toc_launch_delay", this.toc$launchDelayTicks);
        tag.putBoolean("toc_bypass_invuln", this.toc$bypassInitialInvuln);
        tag.putBoolean("toc_dealt_initial_hit", this.toc$dealtInitialHit);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void toc$loadTentacleDamage(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("toc_tentacle_damage", 5)) {
            this.toc$setTentacleDamage(tag.getFloat("toc_tentacle_damage"));
        }
        if (tag.contains("toc_launch_delay", 3)) {
            this.toc$launchDelayTicks = tag.getInt("toc_launch_delay");
        }
        if (tag.contains("toc_bypass_invuln", 1)) {
            this.toc$bypassInitialInvuln = tag.getBoolean("toc_bypass_invuln");
        }
        if (tag.contains("toc_dealt_initial_hit", 1)) {
            this.toc$dealtInitialHit = tag.getBoolean("toc_dealt_initial_hit");
        }
    }
}
