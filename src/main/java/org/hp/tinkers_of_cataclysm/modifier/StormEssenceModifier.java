package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.entity.effect.Boltstrike_Entity;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.init.ModParticle;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;

import java.util.HashSet;
import java.util.Set;

/** 为匠魂投掷物复刻灾变掣雷巨锤的雷暴命中效果。 */
public class StormEssenceModifier extends Modifier implements ProjectileHitModifierHook {
    /** 中心雷暴使用投掷者攻击力的 100%。 */
    private static final float CENTRAL_DAMAGE_MULTIPLIER = 1.0F;
    /** 周围八个伤害区域使用投掷者攻击力的 40%。 */
    private static final float ARC_DAMAGE_MULTIPLIER = 0.4F;
    /** 命中点周围生成八个范围伤害区域。 */
    private static final int ARC_COUNT = 8;
    /** 八个范围伤害区域均匀分布在命中点周围。 */
    private static final float ARC_ANGLE_STEP = 45.0F;
    /** 范围伤害区域距离命中点的方块距离。 */
    private static final double ARC_DISTANCE = 3.0D;
    /** 范围伤害区域的半径。 */
    private static final double ARC_RADIUS = 1.0D;
    /** 多重投掷共用的雷暴触发冷却，时长为 1 秒。 */
    private static final int COOLDOWN_TICKS = 20;
    /** 保存在投掷者上的雷暴触发冷却键。 */
    private static final String COOLDOWN_KEY = "tinkers_of_cataclysm_storm_essence_cooldown";
    /** 输出风暴词条调用链的低频调试信息。 */
    private static final Logger LOGGER = LogUtils.getLogger();

    /** 将词条加入匠魂投射物命中钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT);
    }

    /** 投掷物命中生物时，在命中点触发中心雷暴和周围范围伤害。 */
    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData,
                                         ModifierEntry modifier, Projectile projectile, EntityHitResult hitResult,
                                         LivingEntity shooter, LivingEntity target) {
        // 记录命中钩子是否已经收到匠魂投掷物事件。
        LOGGER.debug("Storm essence projectile hit hook invoked for entity hit: projectile={}, shooterPresent={}",
                projectile.getId(), shooter != null);
        if (target != null) {
            spawnStorm(projectile, hitResult.getLocation(), shooter);
        }
        return false;
    }

    /** 投掷物命中方块时，在命中点触发中心雷暴和周围范围伤害。 */
    @Override
    public boolean onProjectileHitBlock(ModifierNBT modifiers, NamespacedNBT persistentData,
                                     ModifierEntry modifier, Projectile projectile, BlockHitResult hitResult,
                                     LivingEntity shooter) {
        // 记录方块命中钩子是否已经收到匠魂投掷物事件。
        LOGGER.debug("Storm essence projectile hit hook invoked for block hit: projectile={}, shooterPresent={}",
                projectile.getId(), shooter != null);
        spawnStorm(projectile, hitResult.getLocation(), shooter);
        return false;
    }

    /** 只为匠魂投掷词条生成雷暴和范围伤害，避免影响普通弓箭等其他投射物。 */
    private static void spawnStorm(Projectile projectile, Vec3 hitPosition, LivingEntity shooter) {
        if (shooter == null || projectile.getLevel().isClientSide) {
            return;
        }

        ServerLevel level = (ServerLevel) projectile.getLevel();
        long gameTime = level.getGameTime();
        long cooldownUntil = shooter.getPersistentData().getLong(COOLDOWN_KEY);
        if (gameTime < cooldownUntil) {
            // 多重投掷只保留第一个命中产生的雷暴。
            LOGGER.debug("Storm essence skipped by cooldown: shooter={}, remainingTicks={}",
                    shooter.getId(), cooldownUntil - gameTime);
            return;
        }
        shooter.getPersistentData().putLong(COOLDOWN_KEY, gameTime + COOLDOWN_TICKS);

        float attackDamage = (float) shooter.getAttributeValue(Attributes.ATTACK_DAMAGE);
        float centralDamage = attackDamage * CENTRAL_DAMAGE_MULTIPLIER;
        float arcDamage = attackDamage * ARC_DAMAGE_MULTIPLIER;

        // 1.19.2 使用灾变原生落雷实体承载中心雷暴伤害和视觉表现。
        Boltstrike_Entity lightning = new Boltstrike_Entity(
                level, hitPosition.x, hitPosition.y, hitPosition.z, projectile.getYRot(),
                -9, centralDamage, shooter);
        level.addFreshEntity(lightning);
        ScreenShake_Entity.ScreenShake(level, hitPosition, 25.0F, 0.03F, 0, 20);

        // 目标版本没有 Spark_Entity，因此用八个范围伤害点保留电弧的伤害覆盖范围。
        Set<LivingEntity> damagedEntities = new HashSet<>();
        DamageSource damageSource = DamageSource.mobAttack(shooter);
        for (int index = 0; index < ARC_COUNT; index++) {
            double angle = Math.toRadians(index * ARC_ANGLE_STEP);
            double arcX = hitPosition.x + Math.cos(angle) * ARC_DISTANCE;
            double arcZ = hitPosition.z + Math.sin(angle) * ARC_DISTANCE;
            AABB damageBox = new AABB(
                    arcX - ARC_RADIUS, hitPosition.y - ARC_RADIUS, arcZ - ARC_RADIUS,
                    arcX + ARC_RADIUS, hitPosition.y + ARC_RADIUS, arcZ + ARC_RADIUS);
            for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, damageBox,
                    entity -> entity != shooter && entity.isAlive())) {
                if (damagedEntities.add(target)) {
                    target.hurt(damageSource, arcDamage);
                }
            }
            level.sendParticles(ModParticle.SHOCK_WAVE.get(), arcX, hitPosition.y + 0.1D, arcZ,
                    1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        // 将灾变 1.19.2 的冲击波粒子同步给附近客户端。
        level.sendParticles(ModParticle.SHOCK_WAVE.get(), hitPosition.x, hitPosition.y,
                hitPosition.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        LOGGER.debug("Storm essence triggered: projectile={}, shooter={}, centralDamage={}, arcDamage={}",
                projectile.getId(), shooter.getId(), centralDamage, arcDamage);
    }
}
