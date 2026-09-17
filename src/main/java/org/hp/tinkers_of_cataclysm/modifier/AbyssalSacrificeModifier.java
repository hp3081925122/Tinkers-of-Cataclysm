package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.init.ModEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.LivingEntity;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** 为深渊祭品伤害升级提供深渊诅咒效果。 */
public class AbyssalSacrificeModifier extends Modifier implements MeleeHitModifierHook {
    /** 深渊诅咒升级的最高等级。 */
    private static final int MAX_LEVEL = 5;
    /** 每次近战命中赋予深渊诅咒的持续时间。 */
    private static final int CURSE_DURATION_TICKS = 100;

    /** 将词条加入匠魂近战命中钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    /** 每次近战命中按升级等级刷新目标的深渊诅咒。 */
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                              float damage) {
        LivingEntity target = context.getLivingTarget();
        // 词条效果只在服务端结算，避免客户端重复同步药水效果。
        if (context.getAttacker().getLevel().isClientSide || target == null || !target.isAlive()) {
            return;
        }

        // 将匠魂词条等级转换为原版药水效果等级，最高限制为五级。
        int curseLevel = Math.max(1, Math.min(MAX_LEVEL, modifier.getLevel()));
        target.addEffect(new MobEffectInstance(ModEffect.EFFECTABYSSAL_CURSE.get(),
                CURSE_DURATION_TICKS, curseLevel - 1));
    }
}
