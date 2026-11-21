package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.entity.effect.Lightning_Storm_Entity;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Spark_Entity;
import com.github.L_Ender.cataclysm.init.ModParticle;
import com.mojang.logging.LogUtils;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.tools.entity.ThrownTool;
import slimeknights.tconstruct.tools.entity.ToolProjectile;

/** 为匠魂投掷物复刻灾变掣雷巨锤的雷暴命中效果。 */
public class StormEssenceModifier extends Modifier implements ProjectileHitModifierHook {
    /** 中心雷暴使用投掷者攻击力的 100%。 */
    private static final float CENTRAL_DAMAGE_MULTIPLIER = 1.0F;
    /** 周围地面电弧使用投掷者攻击力的 40%。 */
    private static final float ARC_DAMAGE_MULTIPLIER = 0.4F;
    /** 灾变掣雷巨锤原生生成八道环形电弧。 */
    private static final int ARC_COUNT = 8;
    /** 灾变掣雷巨锤原生电弧每隔 45 度发射一道。 */
    private static final float ARC_ANGLE_STEP = 45.0F;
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

    /** 投掷物命中生物时，在命中点生成中心雷暴和环形地面电弧。 */
    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData,
                                         ModifierEntry modifier, Projectile projectile, EntityHitResult hitResult,
                                         LivingEntity shooter, LivingEntity target, boolean targetBlocked) {
        // 记录命中钩子是否已经收到匠魂投掷物事件。
        LOGGER.debug("Storm essence projectile hit hook invoked for entity hit: projectile={}, shooterPresent={}",
                projectile.getId(), shooter != null);
        if (target != null) {
            spawnStorm(projectile, hitResult.getLocation(), shooter);
        }
        return false;
    }

    /** 投掷物命中方块时，在命中点生成中心雷暴和环形地面电弧。 */
    @Override
    public void onProjectileHitBlock(ModifierNBT modifiers, ModDataNBT persistentData,
                                     ModifierEntry modifier, Projectile projectile, BlockHitResult hitResult,
                                     LivingEntity shooter) {
        // 记录方块命中钩子是否已经收到匠魂投掷物事件。
        LOGGER.debug("Storm essence projectile hit hook invoked for block hit: projectile={}, shooterPresent={}",
                projectile.getId(), shooter != null);
        spawnStorm(projectile, hitResult.getLocation(), shooter);
    }

    /** 只为匠魂投掷词条生成灾变原生雷暴实体，避免影响普通弓箭等其他投射物。 */
    private static void spawnStorm(Projectile projectile, Vec3 hitPosition, LivingEntity shooter) {
        if ((!(projectile instanceof ThrownTool) && !(projectile instanceof ToolProjectile))
                || shooter == null || projectile.level().isClientSide) {
            return;
        }

        ServerLevel level = (ServerLevel) projectile.level();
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

        // 使用灾变掣雷巨锤原生的八方向角度和电弧投射参数。
        for (int index = 0; index < ARC_COUNT; index++) {
            double angle = Math.toRadians(index * ARC_ANGLE_STEP);
            Spark_Entity spark = new Spark_Entity(level, shooter);
            spark.setPos(hitPosition.x, hitPosition.y + 0.1D, hitPosition.z);
            spark.setAreaDamage(arcDamage);
            spark.setDamage(arcDamage);
            spark.setAreaRadius(1.0F);
            spark.shoot(Math.cos(angle), 0.125D, Math.sin(angle), 1.0F, 5.0F);
            level.addFreshEntity(spark);
        }

        // 使用灾变掣雷巨锤原生的中心雷暴实体和屏幕震动表现。
        Lightning_Storm_Entity lightning = new Lightning_Storm_Entity(
                level, hitPosition.x, hitPosition.y, hitPosition.z, projectile.getYRot(),
                -9, centralDamage, 0.0F, shooter, 3.0F);
        level.addFreshEntity(lightning);
        ScreenShake_Entity.ScreenShake(level, hitPosition, 25.0F, 0.03F, 0, 20);

        // 将灾变掣雷巨锤命中时的爆裂闪电粒子同步给附近客户端。
        level.sendParticles(ModParticle.LIGHTNING_EXPLODE.get(), hitPosition.x, hitPosition.y,
                hitPosition.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        LOGGER.debug("Storm essence triggered: projectile={}, shooter={}, centralDamage={}, arcDamage={}",
                projectile.getId(), shooter.getId(), centralDamage, arcDamage);
    }
}
