package org.hp.tinkers_of_cataclysm.event;

import com.github.L_Ender.cataclysm.init.ModEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.living.LivingEvent;
import net.minecraftforge.event.entity.living.MobEffectEvent;
import net.minecraftforge.eventbus.api.Event;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** 实现远古金属盔甲免疫灾变沙漠诅咒效果。 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class AncientMetalArmorEvents {
    /** 工具类不允许实例化。 */
    private AncientMetalArmorEvents() {
    }

    /** 在沙漠诅咒即将施加时拒绝该效果。 */
    @SubscribeEvent
    public static void onEffectApplicable(MobEffectEvent.Applicable event) {
        MobEffectInstance effect = event.getEffectInstance();
        if (effect.getEffect() == ModEffect.EFFECTCURSE_OF_DESERT.get()
                && hasAncientMetalArmor(event.getEntity())) {
            event.setResult(Event.Result.DENY);
        }
    }

    /** 穿上盔甲前已经存在的沙漠诅咒也会在服务端下一刻被清除。 */
    @SubscribeEvent
    public static void onLivingTick(LivingEvent.LivingTickEvent event) {
        LivingEntity entity = event.getEntity();
        if (!entity.getLevel().isClientSide
                && entity.hasEffect(ModEffect.EFFECTCURSE_OF_DESERT.get())
                && hasAncientMetalArmor(entity)) {
            entity.removeEffect(ModEffect.EFFECTCURSE_OF_DESERT.get());
        }
    }

    /** 检查四个匠魂盔甲槽中是否存在远古金属免疫词条。 */
    private static boolean hasAncientMetalArmor(LivingEntity entity) {
        return getModifierLevel(entity.getItemBySlot(EquipmentSlot.HEAD)) > 0
                || getModifierLevel(entity.getItemBySlot(EquipmentSlot.CHEST)) > 0
                || getModifierLevel(entity.getItemBySlot(EquipmentSlot.LEGS)) > 0
                || getModifierLevel(entity.getItemBySlot(EquipmentSlot.FEET)) > 0;
    }

    /** 读取一件匠魂盔甲上的远古金属免疫词条等级。 */
    private static int getModifierLevel(ItemStack stack) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return 0;
        }
        return ToolStack.from(stack).getModifierLevel(Tinkers_of_cataclysm.ANCIENT_METAL_ARMOR_MODIFIER);
    }
}
