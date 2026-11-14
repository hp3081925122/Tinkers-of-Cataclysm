package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import org.hp.tinkers_of_cataclysm.event.CursiumBowEvents;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileLaunchModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

/** 为匠魂弓生成灾变幽灵箭矢的咒魂弓词条。 */
public class CursiumBowModifier extends Modifier implements ProjectileLaunchModifierHook {
    /** 相邻幽灵箭矢之间的延迟为三刻。 */
    private static final int GHOST_ARROW_DELAY_TICKS = 3;
    private static final String LAST_LASER_TRIGGER_KEY = "tinkers_of_cataclysm_cursium_last_laser_trigger";
    private static final long LASER_COOLDOWN_TICKS = 6L;

    /** 将词条加入匠魂弓的投射物发射钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_LAUNCH);
    }

    /** 每发匠魂弓箭按词条等级排队生成同数量的幽灵箭矢。 */
    @Override
    public void onProjectileLaunch(IToolStackView tool, ModifierEntry modifier, LivingEntity shooter,
                                   Projectile projectile, AbstractArrow arrow, ModDataNBT persistentData,
                                   boolean primary) {
        if (projectile.level().isClientSide) {
            return;
        }

        if (projectile instanceof Laser_Beam_Entity laser) {
            if (!primary) {
                return;
            }
            long gameTime = shooter.level().getGameTime();
            long lastLaser = shooter.getPersistentData().getLong(LAST_LASER_TRIGGER_KEY);
            if (gameTime >= lastLaser && gameTime - lastLaser < LASER_COOLDOWN_TICKS) {
                return;
            }
            shooter.getPersistentData().putLong(LAST_LASER_TRIGGER_KEY, gameTime);
            double ghostDamage = Math.max(0.5D, laser.getDamage() * 0.5D);
            int ghostArrowCount = modifier.getLevel();
            for (int index = 0; index < ghostArrowCount; index++) {
                int delayTicks = GHOST_ARROW_DELAY_TICKS * (index + 1);
                CursiumBowEvents.queueGhostArrow(tool, shooter, projectile, ghostDamage, delayTicks);
            }
            return;
        }

        if (arrow == null || !tool.hasTag(TinkerTags.Items.BOWS)) {
            return;
        }

        int ghostArrowCount = modifier.getLevel();
        for (int index = 0; index < ghostArrowCount; index++) {
            int delayTicks = GHOST_ARROW_DELAY_TICKS * (index + 1);
            CursiumBowEvents.queueGhostArrow(tool, shooter, projectile, arrow, delayTicks);
        }
    }
}
