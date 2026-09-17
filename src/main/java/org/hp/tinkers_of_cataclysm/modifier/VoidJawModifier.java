package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.entity.projectile.Void_Shard_Entity;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.NamespacedNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;

import java.util.ArrayList;
import java.util.List;

/** 为虚空之颚箭头材料复刻灾变虚空散射箭的命中特效。 */
public class VoidJawModifier extends Modifier implements ProjectileHitModifierHook {
    /** 每枚本模组虚空尖刺保存的伤害键。 */
    public static final String SHARD_DAMAGE_KEY = "tinkers_of_cataclysm_void_jaw_damage";
    /** 灾变虚空散射箭原生生成的虚空尖刺数量。 */
    private static final int SHARD_COUNT = 17;
    /** 灾变虚空散射箭原生尖刺的起始速度缩放。 */
    private static final double SHARD_SPEED = 0.35D;
    /** 虚空尖刺使用原箭矢基础伤害的比例。 */
    private static final double DAMAGE_MULTIPLIER = 0.3D;

    /** 将词条加入匠魂投射物命中钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT);
    }

    /** 箭矢命中生物时，在命中点复刻虚空散射箭效果。 */
    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData,
                                         ModifierEntry modifier, Projectile projectile, EntityHitResult hitResult,
                                         LivingEntity shooter, LivingEntity target) {
        spawnVoidScatter(projectile, hitResult.getLocation(), Direction.UP, hitResult.getEntity(), shooter);
        return false;
    }

    /** 箭矢命中方块时，在命中点复刻虚空散射箭效果。 */
    @Override
    public boolean onProjectileHitBlock(ModifierNBT modifiers, NamespacedNBT persistentData,
                                     ModifierEntry modifier, Projectile projectile, BlockHitResult hitResult,
                                     LivingEntity shooter) {
        spawnVoidScatter(projectile, hitResult.getLocation(), hitResult.getDirection(), null, shooter);
        return false;
    }

    /** 在命中位置生成灾变原生虚空尖刺实体。 */
    private static void spawnVoidScatter(Projectile projectile, Vec3 hitPosition,
                                         Direction direction, Entity ignoredEntity,
                                         LivingEntity shooter) {
        if (!(projectile instanceof AbstractArrow arrow)
                || shooter == null
                || projectile.getLevel().isClientSide) {
            return;
        }

        ServerLevel level = (ServerLevel) projectile.getLevel();
        float shardDamage = (float) (arrow.getBaseDamage() * DAMAGE_MULTIPLIER);

        // 复刻灾变虚空散射箭原生的十七枚尖刺方向和速度。
        for (Vec3 baseVector : createShootVectors(RandomSource.create())) {
            Vec3 vector = transformVector(baseVector.scale(SHARD_SPEED), direction);
            Void_Shard_Entity shard = new Void_Shard_Entity(
                    level,
                    shooter,
                    hitPosition.x + vector.x,
                    hitPosition.y + vector.y + 0.25D,
                    hitPosition.z + vector.z,
                    vector,
                    ignoredEntity);
            // 用实体数据标记本模组生成的尖刺，交给事件替换其单枚伤害。
            shard.getPersistentData().putFloat(SHARD_DAMAGE_KEY, shardDamage);
            level.addFreshEntity(shard);
        }
    }

    /** 复刻灾变虚空散射箭的十七个原生散射方向。 */
    private static List<Vec3> createShootVectors(RandomSource random) {
        List<Vec3> vectors = new ArrayList<>(SHARD_COUNT);
        float factor = (float) ((1.0D + Math.sqrt(5.0D)) / 2.0D);
        float spread = 0.0F;
        double radiusFactor = 0.8D;

        // 按灾变原生算法依次生成每枚虚空尖刺的方向。
        for (int index = 1; index <= SHARD_COUNT; index++) {
            float fraction = index / (float) SHARD_COUNT;
            float polar = (random.nextFloat() - 0.5F) * spread
                    + (float) Math.acos(1.0D - radiusFactor * fraction);
            float azimuth = (random.nextFloat() - 0.5F) * spread
                    + (float) (Math.PI * 2.0D * random.nextFloat() + factor * index);
            double x = Math.sin(polar) * Math.cos(azimuth);
            double y = Math.cos(polar);
            double z = Math.sin(polar) * Math.sin(azimuth);
            Vec3 vector = new Vec3(x, y, z);
            if (index == 1) {
                vector = vector.add(0.0D, 1.0D, 0.0D).scale(0.5D);
            }
            vectors.add(vector);
        }
        return vectors;
    }

    /** 复刻灾变虚空散射箭按命中面的向量旋转。 */
    private static Vec3 transformVector(Vec3 vector, Direction direction) {
        return switch (direction) {
            case DOWN -> vector;
            case UP -> vector.multiply(0.0D, -1.0D, 0.0D);
            case NORTH -> new Vec3(vector.z, vector.x, -vector.y);
            case SOUTH -> new Vec3(vector.z, vector.x, vector.y);
            case WEST -> new Vec3(-vector.y, vector.z, vector.x);
            case EAST -> new Vec3(vector.y, vector.z, vector.x);
        };
    }
}
