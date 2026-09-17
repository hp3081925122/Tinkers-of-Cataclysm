package org.hp.tinkers_of_cataclysm.event;

import com.github.L_Ender.cataclysm.init.ModEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** 将灾变恶兽头盔的低生命值反击效果接入匠魂头盔部件。 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class MonstrousHelmEvents {
    /** 恶兽头盔原生的触发范围。 */
    private static final double TRIGGER_RANGE = 4.0D;
    /** 恶兽头盔原生的触发冷却。 */
    private static final int COOLDOWN_TICKS = 350;
    /** 恶兽效果原生持续时间。 */
    private static final int EFFECT_DURATION = 200;

    /** 工具类不允许实例化。 */
    private MonstrousHelmEvents() {
    }

    /** 在玩家 tick 结束时复刻恶兽头盔的低生命值范围反击效果。 */
    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || event.player.getLevel().isClientSide) {
            return;
        }

        Player player = event.player;
        ItemStack helmet = player.getItemBySlot(EquipmentSlot.HEAD);
        if (helmet.isEmpty() || !(helmet.getItem() instanceof IModifiable)
                || ToolStack.from(helmet).getModifierLevel(Tinkers_of_cataclysm.MONSTROUS_HELM_MODIFIER) <= 0
                || player.getHealth() > player.getMaxHealth() / 2.0F
                || player.getCooldowns().isOnCooldown(helmet.getItem())) {
            return;
        }

        // 使用灾变原版头盔相同的范围，排除玩家自身后处理附近实体。
        for (Entity target : player.getLevel().getEntities(player,
                player.getBoundingBox().inflate(TRIGGER_RANGE))) {
            if (!(target instanceof LivingEntity livingTarget)) {
                continue;
            }

            // 使用灾变原版头盔相同的玩家攻击力一半伤害。
            livingTarget.hurt(net.minecraft.world.damagesource.DamageSource.mobAttack(player),
                    (float) (player.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.5D));

            // 使用灾变原版头盔相同的水平 1.5 倍归一化击退和固定垂直击退。
            double offsetX = target.getX() - player.getX();
            double offsetZ = target.getZ() - player.getZ();
            double distanceSquared = Math.max(offsetX * offsetX + offsetZ * offsetZ, 0.001D);
            double distance = Math.sqrt(distanceSquared);
            livingTarget.push(offsetX / distance * 1.5D, 0.15D, offsetZ / distance * 1.5D);
        }

        // 使用匠魂头盔物品作为本玩家的冷却标识，并复用灾变恶兽原生增益效果。
        player.getCooldowns().addCooldown(helmet.getItem(), COOLDOWN_TICKS);
        player.addEffect(new MobEffectInstance(ModEffect.EFFECTMONSTROUS.get(), EFFECT_DURATION,
                0, false, true));
    }
}
