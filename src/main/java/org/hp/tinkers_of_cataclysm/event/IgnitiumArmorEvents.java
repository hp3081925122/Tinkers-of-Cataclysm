package org.hp.tinkers_of_cataclysm.event;

import com.github.L_Ender.cataclysm.init.ModEffect;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.material.Fluids;
import net.minecraftforge.event.entity.living.LivingDamageEvent;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/**
 * 将灾变腾炎头盔、护腿和靴子的事件型效果接入匠魂词条。
 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class IgnitiumArmorEvents {
    // 使用灾变同版本攻击施加炽热烙印的持续时间和等级。
    private static final int HELMET_BRAND_DURATION = 60;
    private static final float HELMET_BRAND_CHANCE = 0.1F;

    private IgnitiumArmorEvents() {
    }

    // 复用匠魂工具数据读取部件上的静态词条等级。
    private static int getModifierLevel(ItemStack stack, slimeknights.tconstruct.library.modifiers.ModifierId modifierId) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return 0;
        }
        return ToolStack.from(stack).getModifierLevel(modifierId);
    }

    // 在目标版本没有 Lionfish 的站立流体事件，因此在生物刻更新中锁定腾炎靴子的熔岩漂浮高度。
    @SubscribeEvent
    public static void onLivingTick(net.minecraftforge.event.entity.living.LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        ItemStack boots = entity.getItemBySlot(EquipmentSlot.FEET);
        if (getModifierLevel(boots, Tinkers_of_cataclysm.IGNITIUM_BOOTS_MODIFIER) > 0
                && !entity.isShiftKeyDown()
                && entity.isInLava()) {
            entity.setDeltaMovement(entity.getDeltaMovement().x, 0.0D, entity.getDeltaMovement().z);
            entity.setOnGround(true);
        }
    }

    // 复刻灾变腾炎护腿受到攻击时的炽热反击效果。
    @SubscribeEvent
    public static void onLivingDamage(LivingDamageEvent event) {
        LivingEntity wearer = event.getEntity();
        ItemStack leggings = wearer.getItemBySlot(EquipmentSlot.LEGS);
        if (getModifierLevel(leggings, Tinkers_of_cataclysm.IGNITIUM_LEGGINGS_MODIFIER) <= 0
                || !(event.getSource().getEntity() instanceof LivingEntity attacker)
                || attacker == wearer
                || wearer.getRandom().nextFloat() >= 0.5F) {
            return;
        }

        MobEffectInstance current = attacker.getEffect(ModEffect.EFFECTBLAZING_BRAND.get());
        int amplifier = 1;
        if (current != null) {
            amplifier += current.getAmplifier();
            attacker.removeEffect(ModEffect.EFFECTBLAZING_BRAND.get());
        } else {
            amplifier--;
        }
        amplifier = Mth.clamp(amplifier, 0, 4);
        attacker.addEffect(new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND.get(), 100, amplifier, false, false, true));
        if (!attacker.isOnFire()) {
            attacker.setSecondsOnFire(5);
        }
    }

    // 处理穿戴腾炎头盔的攻击者，命中时有概率给目标施加炽热烙印。
    @SubscribeEvent
    public static void onHelmetAttack(LivingHurtEvent event) {
        if (event.getEntity().getLevel().isClientSide
                || !(event.getSource().getEntity() instanceof LivingEntity attacker)
                || attacker == event.getEntity()) {
            return;
        }

        ItemStack helmet = attacker.getItemBySlot(EquipmentSlot.HEAD);
        if (getModifierLevel(helmet, Tinkers_of_cataclysm.IGNITIUM_HELMET_MODIFIER) <= 0
                || attacker.getRandom().nextFloat() >= HELMET_BRAND_CHANCE) {
            return;
        }

        event.getEntity().addEffect(new MobEffectInstance(ModEffect.EFFECTBLAZING_BRAND.get(), HELMET_BRAND_DURATION, 0));
    }
}
