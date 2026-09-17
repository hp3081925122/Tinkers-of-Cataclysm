package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.entity.projectile.Sandstorm_Projectile;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** 为远古金属顶端部件复刻灾变远古之矛的小型沙尘暴。 */
public class AncientSpearModifier extends NoLevelsModifier implements GeneralInteractionModifierHook {
    /** 远古之矛原生小型沙尘暴的伤害。 */
    private static final float SANDSTORM_DAMAGE = 6.0F;

    /** 将词条加入匠魂左键交互钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.GENERAL_INTERACT);
    }

    /** 左键使用主手匠魂工具时，生成灾变原生小型沙尘暴。 */
    @Override
    public InteractionResult onToolUse(IToolStackView tool, ModifierEntry modifier, Player player,
                                      InteractionHand hand, InteractionSource source) {
        if (source != InteractionSource.LEFT_CLICK || hand != InteractionHand.MAIN_HAND || tool.isBroken()) {
            return InteractionResult.PASS;
        }
        if (player.getLevel().isClientSide) {
            return InteractionResult.CONSUME;
        }

        Level level = player.getLevel();
        float yawRadians = player.getYRot() * Mth.DEG_TO_RAD;
        float pitchRadians = player.getXRot() * Mth.DEG_TO_RAD;
        double directionX = -Mth.sin(yawRadians) * Mth.cos(pitchRadians);
        double directionY = -Mth.sin(pitchRadians);
        double directionZ = Mth.cos(yawRadians) * Mth.cos(pitchRadians);
        double horizontalX = -Mth.sin(yawRadians);
        double horizontalZ = Mth.cos(yawRadians);

        // 使用灾变原生构造器，保留小型沙尘暴的飞行、碰撞、粒子和沙漠诅咒效果。
        Sandstorm_Projectile sandstorm = new Sandstorm_Projectile(
                player, directionX, directionY, directionZ, level, SANDSTORM_DAMAGE);
        sandstorm.setState(1);
        sandstorm.setPos(player.getX() + horizontalX, player.getEyeY() - 0.5D,
                player.getZ() + horizontalZ);
        level.addFreshEntity(sandstorm);
        return InteractionResult.CONSUME;
    }
}
