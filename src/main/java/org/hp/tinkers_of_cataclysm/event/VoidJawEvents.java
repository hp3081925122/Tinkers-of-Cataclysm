package org.hp.tinkers_of_cataclysm.event;

import com.github.L_Ender.cataclysm.entity.projectile.Void_Shard_Entity;
import net.minecraft.world.entity.Entity;
import net.minecraftforge.event.entity.living.LivingHurtEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.hp.tinkers_of_cataclysm.modifier.VoidJawModifier;

/** 将虚空之颚箭头生成的虚空尖刺伤害替换为原箭矢伤害比例。 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class VoidJawEvents {
    /** 工具类不允许实例化。 */
    private VoidJawEvents() {
    }

    /** 只调整带有本模组伤害标记的虚空尖刺，保持灾变原生尖刺不变。 */
    @SubscribeEvent
    public static void onLivingHurt(LivingHurtEvent event) {
        Entity directEntity = event.getSource().getDirectEntity();
        if (!(directEntity instanceof Void_Shard_Entity shard)
                || !shard.getPersistentData().contains(VoidJawModifier.SHARD_DAMAGE_KEY)) {
            return;
        }

        // 只修改本模组生成尖刺的伤害，避免改变灾变原有虚空尖刺。
        event.setAmount(shard.getPersistentData().getFloat(VoidJawModifier.SHARD_DAMAGE_KEY));
    }
}
