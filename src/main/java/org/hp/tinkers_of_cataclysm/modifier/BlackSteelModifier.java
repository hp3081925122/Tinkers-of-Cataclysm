package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.client.particle.Options.RingParticleOptions;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity;
import com.github.L_Ender.cataclysm.init.ModParticle;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.ranged.ProjectileHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.entity.ThrownTool;
import slimeknights.tconstruct.tools.entity.ToolProjectile;

import java.util.List;

/** 为黑钢部件复刻殆灭战锤蓄力终结效果。 */
public class BlackSteelModifier extends Modifier implements MeleeHitModifierHook, ProjectileHitModifierHook {
    /** 每级黑钢词条提供玩家攻击力百分之三十的额外范围伤害。 */
    private static final float DAMAGE_PER_LEVEL = 0.30F;
    /** 远程投射物触发时，额外伤害减半。 */
    private static final float RANGED_DAMAGE_MULTIPLIER = 0.50F;
    /** 终结效果的范围，保持与殆灭战锤原生效果一致。 */
    private static final double EFFECT_RADIUS = 6.0D;
    /** 防止一次跳劈命中多个目标时重复生成终结效果。 */
    private static final String LAST_MELEE_TRIGGER_KEY = "tinkers_of_cataclysm_black_steel_last_melee_trigger";
    private static final String LAST_LASER_TRIGGER_KEY = "tinkers_of_cataclysm_black_steel_last_laser_trigger";
    private static final long LASER_COOLDOWN_TICKS = 10L;

    /** 将词条接入匠魂近战命中和投射物命中钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
        hookBuilder.addHook(this, ModifierHooks.PROJECTILE_HIT);
    }

    /** 跳劈命中后触发一次殆灭战锤终结效果。 */
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                              float damage) {
        LivingEntity attacker = context.getAttacker();
        if (attacker.level().isClientSide || !context.isCritical() || alreadyTriggeredThisTick(attacker)) {
            return;
        }

        int finalLevel = modifier.getLevel() + getBlackSteelArmorLevel(attacker);
        triggerFinalEffect(attacker, attacker.position(), finalLevel, false);
    }

    /** 投射物命中生物时触发一次减半伤害的殆灭战锤终结效果。 */
    @Override
    public boolean onProjectileHitEntity(ModifierNBT modifiers, ModDataNBT persistentData,
                                         ModifierEntry modifier, Projectile projectile, EntityHitResult hitResult,
                                         LivingEntity shooter, LivingEntity target, boolean targetBlocked) {
        triggerProjectileEffect(projectile, hitResult.getLocation(), shooter, modifier.getLevel());
        return false;
    }

    /** 投射物命中方块时触发一次减半伤害的殆灭战锤终结效果。 */
    @Override
    public void onProjectileHitBlock(ModifierNBT modifiers, ModDataNBT persistentData,
                                     ModifierEntry modifier, Projectile projectile, BlockHitResult hitResult,
                                     LivingEntity shooter) {
        triggerProjectileEffect(projectile, hitResult.getLocation(), shooter, modifier.getLevel());
    }

    /** 校验投射物类型并在命中点生成终结效果。 */
    private static void triggerProjectileEffect(Projectile projectile, Vec3 hitPosition,
                                                LivingEntity shooter, int weaponLevel) {
        boolean isLaser = projectile instanceof Laser_Beam_Entity;
        if (!(projectile instanceof AbstractArrow) && !(projectile instanceof ThrownTool)
                && !(projectile instanceof ToolProjectile) && !isLaser) {
            return;
        }
        if (shooter == null || projectile.level().isClientSide) {
            return;
        }
        if (isLaser) {
            long gameTime = shooter.level().getGameTime();
            long lastLaser = shooter.getPersistentData().getLong(LAST_LASER_TRIGGER_KEY);
            if (gameTime >= lastLaser && gameTime - lastLaser < LASER_COOLDOWN_TICKS) {
                return;
            }
            shooter.getPersistentData().putLong(LAST_LASER_TRIGGER_KEY, gameTime);
        }

        int finalLevel = weaponLevel + getBlackSteelArmorLevel(shooter);
        triggerFinalEffect(shooter, hitPosition, finalLevel, true);
    }

    /** 生成殆灭战锤的终结音效、环形粒子、屏幕震动和范围伤害。 */
    private static void triggerFinalEffect(LivingEntity attacker, Vec3 center,
                                           int finalLevel, boolean ranged) {
        if (finalLevel <= 0 || attacker.level().isClientSide) {
            return;
        }

        Level level = attacker.level();
        float damage = (float) (attacker.getAttributeValue(Attributes.ATTACK_DAMAGE)
                * DAMAGE_PER_LEVEL * finalLevel * (ranged ? RANGED_DAMAGE_MULTIPLIER : 1.0F));

        // 播放殆灭战锤终结时使用的原生爆炸音效并同步屏幕震动。
        level.playSound(null, center.x, center.y, center.z, SoundEvents.GENERIC_EXPLODE,
                SoundSource.PLAYERS, 1.5F, 0.8F + attacker.getRandom().nextFloat() * 0.4F);
        ScreenShake_Entity.ScreenShake(level, center, 30.0F, 0.1F, 0, 30);

        // 通过服务端同步灾变原生环形粒子，复刻殆灭战锤的落地视觉效果。
        if (level instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            serverLevel.sendParticles(new RingParticleOptions(0.0F, (float) Math.PI / 2.0F,
                    30, 86, 236, 204, 1.0F, 85.0F, false, 0), center.x, center.y + 0.03D,
                    center.z, 1, 0.0D, 0.0D, 0.0D, 0.0D);
        }

        // 伤害命中点周围六格内除攻击者外的所有生物，范围规则与灾变原生效果一致。
        AABB area = new AABB(center, center).inflate(EFFECT_RADIUS);
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class, area,
                target -> target != attacker && target.isAlive());
        for (LivingEntity target : targets) {
            int previousInvulnerableTime = target.invulnerableTime;
            target.invulnerableTime = 0;
            target.hurt(level.damageSources().mobAttack(attacker), damage);
            target.invulnerableTime = previousInvulnerableTime;
        }
    }

    /** 统计攻击者四个盔甲槽中的黑钢词条等级。 */
    private static int getBlackSteelArmorLevel(LivingEntity entity) {
        int totalLevel = 0;
        totalLevel += getBlackSteelLevel(entity.getItemBySlot(EquipmentSlot.HEAD));
        totalLevel += getBlackSteelLevel(entity.getItemBySlot(EquipmentSlot.CHEST));
        totalLevel += getBlackSteelLevel(entity.getItemBySlot(EquipmentSlot.LEGS));
        totalLevel += getBlackSteelLevel(entity.getItemBySlot(EquipmentSlot.FEET));
        return totalLevel;
    }

    /** 读取一件匠魂盔甲上的黑钢词条等级。 */
    private static int getBlackSteelLevel(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return 0;
        }
        return ToolStack.from(stack).getModifierLevel(Tinkers_of_cataclysm.BLACK_STEEL_MODIFIER);
    }

    /** 记录本刻已触发的跳劈，避免同一次范围攻击重复生成效果。 */
    private static boolean alreadyTriggeredThisTick(LivingEntity attacker) {
        long gameTime = attacker.level().getGameTime();
        long lastTrigger = attacker.getPersistentData().getLong(LAST_MELEE_TRIGGER_KEY);
        if (lastTrigger == gameTime) {
            return true;
        }
        attacker.getPersistentData().putLong(LAST_MELEE_TRIGGER_KEY, gameTime);
        return false;
    }
}
