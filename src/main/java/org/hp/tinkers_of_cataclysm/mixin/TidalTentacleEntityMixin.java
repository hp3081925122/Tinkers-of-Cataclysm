package org.hp.tinkers_of_cataclysm.mixin;

import com.github.L_Ender.cataclysm.entity.projectile.Tidal_Tentacle_Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.world.entity.Entity;
import org.hp.tinkers_of_cataclysm.entity.TentacleDamageAccess;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Tidal_Tentacle_Entity.class)
public abstract class TidalTentacleEntityMixin implements TentacleDamageAccess {
    @Shadow(remap = false)
    @Final
    private static EntityDataAccessor<Float> DAMAGE;

    @Shadow(remap = false)
    public abstract boolean isRetracting();

    @Override
    public void toc$setTentacleDamage(float damage) {
        ((Entity) (Object) this).getEntityData().set(DAMAGE, damage);
    }

    @Override
    public float toc$getTentacleDamage() {
        return ((Entity) (Object) this).getEntityData().get(DAMAGE);
    }

    @Inject(method = "updateLastTendon", at = @At("HEAD"), remap = false)
    private void toc$propagateDamageToChainedTentacle(Tidal_Tentacle_Entity tendon, CallbackInfo ci) {
        if (tendon != null && !this.isRetracting() && tendon instanceof TentacleDamageAccess access) {
            access.toc$setTentacleDamage(this.toc$getTentacleDamage());
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void toc$saveTentacleDamage(CompoundTag tag, CallbackInfo ci) {
        tag.putFloat("toc_tentacle_damage", this.toc$getTentacleDamage());
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void toc$loadTentacleDamage(CompoundTag tag, CallbackInfo ci) {
        if (tag.contains("toc_tentacle_damage", 5)) {
            this.toc$setTentacleDamage(tag.getFloat("toc_tentacle_damage"));
        }
    }
}
