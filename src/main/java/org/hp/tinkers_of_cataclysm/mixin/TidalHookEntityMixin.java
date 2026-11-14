package org.hp.tinkers_of_cataclysm.mixin;

import com.github.L_Ender.cataclysm.entity.projectile.Tidal_Hook_Entity;
import com.github.L_Ender.cataclysm.init.ModItems;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.hp.tinkers_of_cataclysm.item.TidalClawsItem;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

@Mixin(Tidal_Hook_Entity.class)
public abstract class TidalHookEntityMixin {
    @Shadow(remap = false)
    private boolean isPulling;

    @Shadow(remap = false)
    private ItemStack stack;

    @Unique
    private boolean toc$durabilityConsumed;

    @Redirect(
            method = "tick",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;getItem()Lnet/minecraft/world/item/Item;"
            )
    )
    private Item toc$allowModularTidalClaws(ItemStack heldStack) {
        Item item = heldStack.getItem();
        if (item instanceof TidalClawsItem && !ToolStack.from(heldStack).isBroken()) {
            return ModItems.TIDAL_CLAWS.get();
        }
        return item;
    }

    @Inject(method = "tick", at = @At("TAIL"))
    private void toc$consumeDurabilityOnPullStart(CallbackInfo ci) {
        Tidal_Hook_Entity self = (Tidal_Hook_Entity) (Object) this;
        if (!self.level().isClientSide && this.isPulling && !this.toc$durabilityConsumed && !self.isRemoved()) {
            this.toc$durabilityConsumed = true;
            if (this.stack != null
                    && this.stack.getItem() instanceof TidalClawsItem
                    && self.getOwner() instanceof Player player
                    && !player.getAbilities().instabuild) {
                InteractionHand hand = null;
                if (player.getMainHandItem() == this.stack) {
                    hand = InteractionHand.MAIN_HAND;
                } else if (player.getOffhandItem() == this.stack) {
                    hand = InteractionHand.OFF_HAND;
                }
                if (hand != null) {
                    ToolDamageUtil.damageAnimated(ToolStack.from(this.stack), 1, player, hand);
                }
            }
        }
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void toc$saveDurabilityFlag(CompoundTag tag, CallbackInfo ci) {
        tag.putBoolean("toc_durability_consumed", this.toc$durabilityConsumed);
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void toc$loadDurabilityFlag(CompoundTag tag, CallbackInfo ci) {
        this.toc$durabilityConsumed = tag.getBoolean("toc_durability_consumed");
    }
}
