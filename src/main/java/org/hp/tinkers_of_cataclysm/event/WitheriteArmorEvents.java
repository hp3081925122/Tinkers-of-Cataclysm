package org.hp.tinkers_of_cataclysm.event;

import com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Wither_Homing_Missile_Entity;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.Tag;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

import java.util.List;

/** 实现凋零合金盔甲的目标标记和先驱者导弹、激光攻击。 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class WitheriteArmorEvents {
    /** 先驱者火力每两秒检查一次目标。 */
    private static final int FIRE_INTERVAL_TICKS = 40;
    /** 先驱者火力的目标搜索半径。 */
    private static final double SEARCH_RANGE = 32.0D;
    /** 每个凋零合金盔甲词条等级提供玩家攻击力百分之三十的伤害。 */
    private static final float DAMAGE_PER_LEVEL = 0.30F;
    /** 导弹与激光的四等分随机选择中，第一份用于导弹。 */
    private static final int MISSILE_ROLL_BOUND = 4;
    /** 存放实体标记拥有者 UUID 的持久化数据键。 */
    private static final String MARKS_KEY = "tinkers_of_cataclysm_witherite_marks";

    /** 工具类不允许实例化。 */
    private WitheriteArmorEvents() {
    }

    /** 玩家实际受到生物伤害或实际伤害生物时，为对应目标记录凋零合金标记。 */
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        if (event.getEntity().level().isClientSide || event.getAmount() <= 0.0F) {
            return;
        }

        LivingEntity damaged = event.getEntity();
        DamageSource source = event.getSource();
        if (source.getEntity() instanceof ServerPlayer attacker
                && attacker != damaged
                && getWitheriteArmorLevel(attacker) > 0) {
            markTarget(damaged, attacker);
        }

        if (damaged instanceof ServerPlayer wearer
                && source.getEntity() instanceof LivingEntity attacker
                && attacker != wearer
                && getWitheriteArmorLevel(wearer) > 0) {
            markTarget(attacker, wearer);
        }
    }

    /** 服务端每四十刻检查所有穿戴者，并向范围内标记敌人发射先驱者武器。 */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        MinecraftServer server = event.getServer();
        for (ServerPlayer player : server.getPlayerList().getPlayers()) {
            if (player.tickCount % FIRE_INTERVAL_TICKS != 0) {
                continue;
            }

            int armorLevel = getWitheriteArmorLevel(player);
            if (armorLevel > 0) {
                fireAtMarkedEnemies(player, armorLevel);
            }
        }
    }

    /** 统计玩家四个护甲槽中凋零合金盔甲词条的总等级。 */
    private static int getWitheriteArmorLevel(ServerPlayer player) {
        int totalLevel = 0;
        totalLevel += getModifierLevel(player.getItemBySlot(EquipmentSlot.HEAD));
        totalLevel += getModifierLevel(player.getItemBySlot(EquipmentSlot.CHEST));
        totalLevel += getModifierLevel(player.getItemBySlot(EquipmentSlot.LEGS));
        totalLevel += getModifierLevel(player.getItemBySlot(EquipmentSlot.FEET));
        return totalLevel;
    }

    /** 读取单件匠魂盔甲上的凋零合金词条等级。 */
    private static int getModifierLevel(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return 0;
        }
        return ToolStack.from(stack).getModifierLevel(Tinkers_of_cataclysm.WITHERITE_ARMOR_MODIFIER);
    }

    /** 将玩家 UUID 写入目标实体的标记列表，支持多个玩家同时标记同一实体。 */
    private static void markTarget(LivingEntity target, ServerPlayer owner) {
        if (target == owner || target.level().isClientSide) {
            return;
        }

        CompoundTag marks = target.getPersistentData().getCompound(MARKS_KEY);
        marks.putBoolean(owner.getUUID().toString(), true);
        target.getPersistentData().put(MARKS_KEY, marks);
    }

    /** 找出范围内仍被当前玩家标记且不是友军的生物，并按比例发射武器。 */
    private static void fireAtMarkedEnemies(ServerPlayer player, int armorLevel) {
        ServerLevel level = player.serverLevel();
        String ownerKey = player.getUUID().toString();
        List<LivingEntity> targets = level.getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(SEARCH_RANGE), target -> target != player
                        && target.isAlive()
                        && !player.isAlliedTo(target)
                        && hasMark(target, ownerKey));
        float damage = (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE)
                * DAMAGE_PER_LEVEL * armorLevel);

        for (LivingEntity target : targets) {
            Vec3 direction = target.getEyePosition().subtract(player.getEyePosition());
            if (direction.lengthSqr() < Mth.square(0.001D)) {
                continue;
            }

            if (player.getRandom().nextInt(MISSILE_ROLL_BOUND) == 0) {
                spawnMissile(level, player, target, direction, damage);
            } else {
                spawnLaser(level, player, direction, damage);
            }
        }
    }

    /** 检查目标是否存在当前玩家的持久化标记。 */
    private static boolean hasMark(LivingEntity target, String ownerKey) {
        CompoundTag marks = target.getPersistentData().getCompound(MARKS_KEY);
        return marks.contains(ownerKey, Tag.TAG_BYTE) && marks.getBoolean(ownerKey);
    }

    /** 生成追踪目标的先驱者导弹。 */
    private static void spawnMissile(ServerLevel level, ServerPlayer player, LivingEntity target,
                                     Vec3 direction, float damage) {
        Wither_Homing_Missile_Entity missile = new Wither_Homing_Missile_Entity(
                player, direction, level, damage, target);
        missile.setPosRaw(player.getX(), player.getEyeY(), player.getZ());
        level.addFreshEntity(missile);
    }

    /** 生成沿目标方向飞行的先驱者激光。 */
    private static void spawnLaser(ServerLevel level, ServerPlayer player, Vec3 direction, float damage) {
        Laser_Beam_Entity laser = new Laser_Beam_Entity(player, direction, level, damage);
        laser.setYRot((float) (Mth.atan2(direction.z, direction.x) * Mth.RAD_TO_DEG) - 90.0F);
        laser.setXRot((float) (-Mth.atan2(direction.y,
                Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * Mth.RAD_TO_DEG));
        laser.setPosRaw(player.getX(), player.getEyeY(), player.getZ());
        level.addFreshEntity(laser);
    }
}
