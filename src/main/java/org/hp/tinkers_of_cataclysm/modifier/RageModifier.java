package org.hp.tinkers_of_cataclysm.modifier;

import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeDamageModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InventoryTickModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;

/** 为灾变材料顶端部件提供怒气叠层和攻击力加成。 */
public class RageModifier extends Modifier implements MeleeDamageModifierHook, MeleeHitModifierHook,
        InventoryTickModifierHook {
    /** 怒气最多叠加十层。 */
    private static final int MAX_RAGE_STACKS = 10;
    /** 怒气每六十刻减少一层。 */
    private static final int RAGE_DECAY_TICKS = 60;
    /** 存储怒气层数的匠魂数据键。 */
    private static final ResourceLocation RAGE_STACKS = new ResourceLocation(Tinkers_of_cataclysm.MODID, "rage_stacks");
    /** 存储怒气衰减计时的匠魂数据键。 */
    private static final ResourceLocation RAGE_DECAY_TIMER = new ResourceLocation(Tinkers_of_cataclysm.MODID, "rage_decay_timer");

    /** 将怒气加入匠魂近战伤害、命中和物品 tick 钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_DAMAGE, ModifierHooks.MELEE_HIT,
                ModifierHooks.INVENTORY_TICK);
    }

    /** 按当前怒气以及本次攻击即将获得的怒气计算攻击力倍率。 */
    @Override
    public float getMeleeDamage(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                                float baseDamage, float damage) {
        int rageStacks = Math.min(MAX_RAGE_STACKS, getRageStacks(tool) + 1);
        float bonusMultiplier = 1.0F + rageStacks * modifier.getLevel() * 0.01F;
        return damage * bonusMultiplier;
    }

    /** 成功命中后增加一层怒气，最多保留十层。 */
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                              float damage) {
        if (!context.getAttacker().getLevel().isClientSide) {
            ModDataNBT data = tool.getPersistentData();
            data.putInt(RAGE_STACKS, Math.min(MAX_RAGE_STACKS, getRageStacks(tool) + 1));
        }
    }

    /** 每刻推进怒气衰减计时，并在三秒后减少一层。 */
    @Override
    public void onInventoryTick(IToolStackView tool, ModifierEntry modifier, Level level, LivingEntity entity,
                                int itemSlot, boolean isSelected, boolean isCorrectSlot, ItemStack stack) {
        if (level.isClientSide) {
            return;
        }

        ModDataNBT data = tool.getPersistentData();
        int rageStacks = getRageStacks(tool);
        if (rageStacks <= 0) {
            data.remove(RAGE_STACKS);
            data.remove(RAGE_DECAY_TIMER);
            return;
        }

        int decayTimer = Math.max(0, data.getInt(RAGE_DECAY_TIMER)) + 1;
        if (decayTimer >= RAGE_DECAY_TICKS) {
            rageStacks--;
            decayTimer = 0;
        }

        if (rageStacks <= 0) {
            data.remove(RAGE_STACKS);
            data.remove(RAGE_DECAY_TIMER);
        } else {
            data.putInt(RAGE_STACKS, Math.min(MAX_RAGE_STACKS, rageStacks));
            data.putInt(RAGE_DECAY_TIMER, decayTimer);
        }
    }

    /** 读取并限制工具上的怒气层数。 */
    private static int getRageStacks(IToolStackView tool) {
        return Math.max(0, Math.min(MAX_RAGE_STACKS, tool.getPersistentData().getInt(RAGE_STACKS)));
    }
}
