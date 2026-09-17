package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.entity.AnimationMonster.BossMonsters.The_Leviathan.Abyss_Blast_Portal_Entity;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

/** 为匠魂远程和投掷工具召唤灾变深渊冲击波。 */
public class AbyssBlastModifier extends Modifier implements ProjectileHitModifierHook {
    /** 箭矢冲击波使用原箭矢基础伤害的比例。 */
    private static final float ARROW_DAMAGE_MULTIPLIER = 0.3F;

    /** 将词条加入匠魂投射物命中钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT);
    }

    /** 投射物命中生物时，在命中点生成深渊冲击波。 */
    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, NamespacedNBT persistentData,
                                         ModifierEntry modifier, Projectile projectile, EntityHitResult hitResult,
                                         LivingEntity shooter, LivingEntity target) {
        spawnAbyssBlast(projectile, hitResult.getLocation(), shooter);
        return false;
    }

    /** 投射物命中方块时，在命中点生成深渊冲击波。 */
    @Override
    public boolean onProjectileHitBlock(ModifierNBT modifiers, NamespacedNBT persistentData,
                                     ModifierEntry modifier, Projectile projectile, BlockHitResult hitResult,
                                     LivingEntity shooter) {
        spawnAbyssBlast(projectile, hitResult.getLocation(), shooter);
        return false;
    }

    /** 根据投射物类型计算伤害并生成灾变原生深渊冲击波实体。 */
    private static void spawnAbyssBlast(Projectile projectile, Vec3 hitPosition, LivingEntity shooter) {
        if (shooter == null || !(projectile.getLevel() instanceof ServerLevel level)) {
            return;
        }

        float damage;
        if (projectile instanceof AbstractArrow arrow) {
            damage = (float) (arrow.getBaseDamage() * ARROW_DAMAGE_MULTIPLIER);
        } else {
            damage = (float) shooter.getAttributeValue(Attributes.ATTACK_DAMAGE);
        }

        // 使用灾变原生构造器，让冲击波沿用原版的视觉、音效、范围和施法者判定。
        Abyss_Blast_Portal_Entity portal = new Abyss_Blast_Portal_Entity(
                level,
                hitPosition.x,
                hitPosition.y,
                hitPosition.z,
                projectile.getYRot(),
                0,
                damage,
                0.0F,
                shooter);
        level.addFreshEntity(portal);
    }
}
