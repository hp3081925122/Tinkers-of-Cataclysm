package org.hp.tinkers_of_cataclysm.modifier;

import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** 为骸龙之骨顶端部件提供概率缴械效果。 */
public class KoboletonBoneModifier extends NoLevelsModifier implements MeleeHitModifierHook {
    /** 骸龙之骨命中时缴械的概率。 */
    private static final float DISARM_CHANCE = 0.30F;

    /** 将词条加入匠魂近战命中钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    /** 近战命中后按百分之三十概率使目标主手物品掉落。 */
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                              float damage) {
        LivingEntity attacker = context.getAttacker();
        // 词条效果只在服务端结算，避免客户端重复生成掉落物。
        if (attacker.getLevel().isClientSide) {
            return;
        }

        LivingEntity target = context.getLivingTarget();
        // 没有生物目标、目标已经移除或目标没有主手物品时不触发。
        if (target == null || target.isRemoved() || target.getMainHandItem().isEmpty()
                || attacker.getRandom().nextFloat() >= DISARM_CHANCE) {
            return;
        }

        // 先复制主手物品，再清空装备槽，避免掉落物生成后目标仍保留原物品。
        ItemStack dropped = target.getMainHandItem().copy();
        target.setItemSlot(EquipmentSlot.MAINHAND, ItemStack.EMPTY);
        target.spawnAtLocation(dropped, 0.1F);
    }
}
