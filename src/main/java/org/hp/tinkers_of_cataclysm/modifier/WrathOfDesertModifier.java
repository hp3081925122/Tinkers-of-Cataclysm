package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.config.CMCommonConfig;
import com.github.L_Ender.cataclysm.entity.projectile.Cursed_Sandstorm_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileLaunchModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

import java.util.List;
import java.util.Optional;

/** 为远古金属弓把和弓臂复刻灾变沙暴之怒。 */
public class WrathOfDesertModifier extends Modifier implements ProjectileLaunchModifierHook {
    /** 沙暴之怒每次发射固定生成三枚诅咒沙暴弹。 */
    private static final int PROJECTILE_COUNT = 3;
    /** 相邻诅咒沙暴弹的水平偏转角度。 */
    private static final float SPREAD_ANGLE = 15.0F;
    /** 灾变沙暴之怒原生的目标搜索距离。 */
    private static final double TARGET_RANGE = 40.0D;
    /** 灾变沙暴之怒原生的诅咒沙暴弹预备时间。 */
    private static final int SETUP_TICKS = 15;
    private static final String LAST_LASER_TRIGGER_KEY = "tinkers_of_cataclysm_desert_last_laser_trigger";
    private static final long LASER_COOLDOWN_TICKS = 12L;

    /** 将词条加入匠魂弓的投射物发射钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_LAUNCH);
    }

    /** 匠魂弓发射主箭时，生成三枚灾变原生诅咒沙暴弹。 */
    @Override
    public void onProjectileLaunch(IToolStackView tool, ModifierEntry modifier, LivingEntity shooter,
                                   Projectile projectile, AbstractArrow arrow, ModDataNBT persistentData,
                                   boolean primary) {
        if (projectile.level().isClientSide || !primary) {
            return;
        }
        if (projectile instanceof Laser_Beam_Entity) {
            long gameTime = shooter.level().getGameTime();
            long lastLaser = shooter.getPersistentData().getLong(LAST_LASER_TRIGGER_KEY);
            if (gameTime >= lastLaser && gameTime - lastLaser < LASER_COOLDOWN_TICKS) {
                return;
            }
            shooter.getPersistentData().putLong(LAST_LASER_TRIGGER_KEY, gameTime);
        } else if (arrow == null || !tool.hasTag(TinkerTags.Items.BOWS)) {
            return;
        }

        Level level = projectile.level();
        LivingEntity target = findLookTarget(level, shooter);
        if (target != null && target.isAlliedTo(shooter)) {
            target = null;
        }

        float pitchRadians = shooter.getXRot() * Mth.DEG_TO_RAD;
        float damage = (float) CMCommonConfig.WrathOfTheDesert.damage;
        for (int index = 0; index < PROJECTILE_COUNT; index++) {
            int spreadIndex = index - PROJECTILE_COUNT / 2;
            float spreadRadians = (shooter.getYRot() + spreadIndex * SPREAD_ANGLE) * Mth.DEG_TO_RAD;
            double directionX = -Mth.sin(spreadRadians) * Mth.cos(pitchRadians);
            double directionY = -Mth.sin(pitchRadians);
            double directionZ = Mth.cos(spreadRadians) * Mth.cos(pitchRadians);
            double horizontalX = -Mth.sin(spreadRadians);
            double horizontalZ = Mth.cos(spreadRadians);

            // 使用灾变原生实体，保留诅咒沙暴弹的追踪、伤害、粒子和命中效果。
            Cursed_Sandstorm_Entity sandstorm = new Cursed_Sandstorm_Entity(
                    shooter, directionX, directionY, directionZ, level, damage, target);
            sandstorm.setPos(shooter.getX() + horizontalX, shooter.getEyeY() - 0.5D,
                    shooter.getZ() + horizontalZ);
            sandstorm.setUp(SETUP_TICKS);
            level.addFreshEntity(sandstorm);
        }

        // 播放灾变沙暴之怒原生的弓箭发射音效。
        level.playSound(null, shooter.getX(), shooter.getY(), shooter.getZ(),
                SoundEvents.ARROW_SHOOT, shooter.getSoundSource(), 1.0F,
                1.2F + level.getRandom().nextFloat() * 0.4F);
    }

    /** 在施法者面朝的四十格范围内寻找最靠近视线的生物目标。 */
    @Nullable
    private static LivingEntity findLookTarget(Level level, LivingEntity shooter) {
        Vec3 start = shooter.getEyePosition();
        Vec3 look = shooter.getViewVector(1.0F);
        Vec3 end = start.add(look.x * TARGET_RANGE, look.y * TARGET_RANGE, look.z * TARGET_RANGE);
        AABB searchBox = shooter.getBoundingBox()
                .expandTowards(look.x * TARGET_RANGE, look.y * TARGET_RANGE, look.z * TARGET_RANGE)
                .inflate(2.0D);
        List<Entity> entities = level.getEntities(shooter, searchBox);
        LivingEntity closestTarget = null;
        double closestDistance = Double.POSITIVE_INFINITY;
        for (Entity entity : entities) {
            if (!(entity instanceof LivingEntity living)) {
                continue;
            }

            AABB targetBox = living.getBoundingBox().inflate(1.0D);
            Optional<Vec3> hitPosition = targetBox.clip(start, end);
            if (targetBox.contains(start)) {
                if (closestDistance > 0.0D) {
                    closestTarget = living;
                    closestDistance = 0.0D;
                }
            } else if (hitPosition.isPresent()) {
                double distance = start.distanceTo(hitPosition.get());
                if (distance < closestDistance) {
                    closestTarget = living;
                    closestDistance = distance;
                }
            }
        }
        return closestTarget;
    }
}
