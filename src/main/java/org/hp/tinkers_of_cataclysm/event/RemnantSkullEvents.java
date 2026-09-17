package org.hp.tinkers_of_cataclysm.event;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingChangeTargetEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** 将遗魂粘液头颅的索敌干扰效果接入 Forge 索敌事件。 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class RemnantSkullEvents {
    /** 头颅特性触发概率，原需求未指定数值，当前按百分之五十处理。 */
    private static final float TRIGGER_CHANCE = 0.5F;
    /** 头颅特性的三秒冷却。 */
    private static final long COOLDOWN_TICKS = 60L;
    /** 随机水平移动的速度。 */
    private static final double MOTION_STRENGTH = 0.55D;
    /** 写入佩戴者持久化数据的冷却字段。 */
    private static final String COOLDOWN_KEY = "tinkers_of_cataclysm.remnant_skull_cooldown";

    /** 工具类不允许实例化。 */
    private RemnantSkullEvents() {
    }

    /** 在生物将玩家设为目标时，尝试让索敌生物向随机的非玩家方向移动。 */
    @SubscribeEvent
    public static void onLivingChangeTarget(LivingChangeTargetEvent event) {
        LivingEntity targeter = event.getEntity();
        if (targeter.getLevel().isClientSide || !(event.getNewTarget() instanceof Player player)
                || targeter == player || !hasRemnantSkull(player)) {
            return;
        }

        // 冷却字段保存在佩戴者身上，避免多个生物同时索敌时重复触发。
        CompoundTag persistentData = player.getPersistentData();
        long gameTime = player.getLevel().getGameTime();
        if (persistentData.getLong(COOLDOWN_KEY) > gameTime
                || player.getRandom().nextFloat() >= TRIGGER_CHANCE) {
            return;
        }

        // 生成水平随机方向，并在方向朝向玩家时反转，避免继续直线接近佩戴者。
        Vec3 toPlayer = player.position().subtract(targeter.position());
        double angle = targeter.getRandom().nextDouble() * Math.PI * 2.0D;
        double directionX = Math.cos(angle);
        double directionZ = Math.sin(angle);
        if (directionX * toPlayer.x + directionZ * toPlayer.z > 0.0D) {
            directionX = -directionX;
            directionZ = -directionZ;
        }

        // 保留垂直速度，只替换索敌生物的水平移动方向，并标记为受到外部推动。
        Vec3 currentVelocity = targeter.getDeltaMovement();
        targeter.setDeltaMovement(directionX * MOTION_STRENGTH, currentVelocity.y,
                directionZ * MOTION_STRENGTH);
        targeter.hasImpulse = true;
        persistentData.putLong(COOLDOWN_KEY, gameTime + COOLDOWN_TICKS);
    }

    /** 判断玩家头盔是否包含遗魂粘液头颅特性。 */
    private static boolean hasRemnantSkull(Player player) {
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        return !helmet.isEmpty() && helmet.getItem() instanceof IModifiable
                && ToolStack.from(helmet).getModifierLevel(Tinkers_of_cataclysm.REMNANT_SKULL_MODIFIER) > 0;
    }
}
