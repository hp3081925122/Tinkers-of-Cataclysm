package org.hp.tinkers_of_cataclysm.modifier;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import slimeknights.tconstruct.library.modifiers.Modifier;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.combat.MeleeHitModifierHook;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.context.ToolAttackContext;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** 为泪宝石近战升级提供装饰性雷霆攻击效果。 */
public class LacrimaModifier extends Modifier implements MeleeHitModifierHook {
    /** 将词条加入匠魂近战命中钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.MELEE_HIT);
    }

    /** 成功近战命中后召唤装饰性雷霆，并手动造成公式伤害。 */
    @Override
    public void afterMeleeHit(IToolStackView tool, ModifierEntry modifier, ToolAttackContext context,
                              float damage) {
        LivingEntity attacker = context.getAttacker();
        // 词条效果只在服务端结算，避免客户端重复生成雷霆和伤害。
        if (attacker.level().isClientSide) {
            return;
        }

        LivingEntity target = context.getLivingTarget();
        // 只对仍然存在的生物目标触发额外效果。
        if (target == null || target.isRemoved()) {
            return;
        }

        Level level = attacker.level();
        // 在目标位置创建原版雷霆实体，保留雷霆的视觉和音效表现。
        LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(level);
        if (lightning == null) {
            return;
        }

        // 将雷霆设置为仅显示，避免原版雷霆引燃方块和处理掉落物。
        lightning.setPos(target.getX(), target.getY(), target.getZ());
        lightning.setVisualOnly(true);
        level.addFreshEntity(lightning);

        float thunderDamage = 3.0F
                + (float) (attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) * 0.2D);
        int previousInvulnerableTime = target.invulnerableTime;
        target.invulnerableTime = 0;
        target.hurt(target.damageSources().lightningBolt(), thunderDamage);
        target.invulnerableTime = previousInvulnerableTime;
    }
}
