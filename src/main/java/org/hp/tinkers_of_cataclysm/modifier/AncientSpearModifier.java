package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.entity.projectile.Sandstorm_Projectile;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

public class AncientSpearModifier extends NoLevelsModifier
        implements GeneralInteractionModifierHook, MeleeHitModifierHook {
    private static final float SANDSTORM_DAMAGE = 6.0F;
    private static final long COOLDOWN_TICKS = 10L;
    private static final String COOLDOWN_KEY = "tinkers_of_cataclysm_ancient_spear_last_trigger";

    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.GENERAL_INTERACT, ModifierHooks.MELEE_HIT);
    }

    @Override
    public InteractionResult onToolUse(IToolStackView tool, ModifierEntry modifier, Player player,
                                      InteractionHand hand, InteractionSource source) {
        if (source != InteractionSource.LEFT_CLICK || hand != InteractionHand.MAIN_HAND || tool.isBroken()) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide) {
            return InteractionResult.CONSUME;
        }
        fireSandstorm(player);
        return InteractionResult.CONSUME;
    }

    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                              float damage) {
        if (context.getAttacker() instanceof Player player && !player.level().isClientSide && !tool.isBroken()) {
            fireSandstorm(player);
        }
    }

    public static boolean hasModifier(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return false;
        }
        ToolStack tool = ToolStack.from(stack);
        return !tool.isBroken() && tool.getModifierLevel(Tinkers_of_cataclysm.ANCIENT_SPEAR_MODIFIER) > 0;
    }

    public static void fireSandstorm(Player player) {
        Level level = player.level();
        if (level.isClientSide || !hasModifier(player.getMainHandItem())) {
            return;
        }
        long gameTime = level.getGameTime();
        long lastTrigger = player.getPersistentData().getLong(COOLDOWN_KEY);
        if (gameTime >= lastTrigger && gameTime - lastTrigger < COOLDOWN_TICKS) {
            return;
        }
        player.getPersistentData().putLong(COOLDOWN_KEY, gameTime);

        float yawRadians = player.getYRot() * Mth.DEG_TO_RAD;
        float pitchRadians = player.getXRot() * Mth.DEG_TO_RAD;
        double directionX = -Mth.sin(yawRadians) * Mth.cos(pitchRadians);
        double directionY = -Mth.sin(pitchRadians);
        double directionZ = Mth.cos(yawRadians) * Mth.cos(pitchRadians);
        double horizontalX = -Mth.sin(yawRadians);
        double horizontalZ = Mth.cos(yawRadians);

        Sandstorm_Projectile sandstorm = new Sandstorm_Projectile(
                player, directionX, directionY, directionZ, level, SANDSTORM_DAMAGE);
        sandstorm.setState(1);
        sandstorm.setPos(player.getX() + horizontalX, player.getEyeY() - 0.5D,
                player.getZ() + horizontalZ);
        level.addFreshEntity(sandstorm);
    }
}
