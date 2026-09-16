package org.hp.tinkers_of_cataclysm.event;

import net.minecraft.world.item.ItemStack;
import net.minecraftforge.event.entity.EntityJoinLevelEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.slf4j.Logger;
import com.mojang.logging.LogUtils;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.tools.entity.ThrownTool;

/** 修复匠魂投掷工具实体没有携带工具词条的问题。 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class ThrownToolEvents {
    /** 输出投掷工具词条同步的低频调试信息。 */
    private static final Logger LOGGER = LogUtils.getLogger();

    /** 工具类不允许实例化。 */
    private ThrownToolEvents() {
    }

    /** 在匠魂投掷工具加入世界时补齐实体词条能力。 */
    @SubscribeEvent
    public static void onEntityJoinLevel(EntityJoinLevelEvent event) {
        if (event.getLevel().isClientSide() || !(event.getEntity() instanceof ThrownTool thrownTool)) {
            return;
        }

        ItemStack displayTool = thrownTool.getDisplayTool();
        if (displayTool.isEmpty() || !(displayTool.getItem() instanceof IModifiable)
                || !ToolStack.isInitialized(displayTool)) {
            return;
        }

        // 匠魂原生箭矢路径已经写入能力，避免对已经同步过的投掷物重复添加词条。
        if (!EntityModifierCapability.getOrEmpty(thrownTool).getModifiers().isEmpty()) {
            return;
        }

        ModifierNBT modifiers = ToolStack.from(displayTool).getModifiers();
        if (modifiers.getModifiers().isEmpty()) {
            return;
        }

        // 将投掷工具本身的全部词条交给匠魂命中事件处理。
        EntityModifierCapability.getCapability(thrownTool).addModifiers(modifiers);
        LOGGER.debug("Attached {} TConstruct modifiers to ThrownTool entity {}",
                modifiers.getModifiers().size(), thrownTool.getId());
    }
}
