package org.hp.tinkers_of_cataclysm.mixin.client;

import com.github.L_Ender.cataclysm.client.render.entity.Tidal_Tentacle_Renderer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.hp.tinkers_of_cataclysm.item.TidalClawsItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin(Tidal_Tentacle_Renderer.class)
public abstract class TidalTentacleRendererMixin {
    @Redirect(
            method = "getPositionOfPriorMob(Lcom/github/L_Ender/cataclysm/entity/projectile/Tidal_Tentacle_Entity;Lnet/minecraft/world/entity/Entity;F)Lnet/minecraft/world/phys/Vec3;",
            remap = false,
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;is(Lnet/minecraft/world/item/Item;)Z",
                    remap = true
            )
    )
    private boolean toc$isMainHandTidalClaws(ItemStack stack, Item vanillaClaws) {
        return stack.is(vanillaClaws) || stack.getItem() instanceof TidalClawsItem;
    }
}
