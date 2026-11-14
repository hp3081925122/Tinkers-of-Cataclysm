package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.config.CMCommonConfig;
import com.github.L_Ender.cataclysm.entity.effect.Flame_Strike_Entity;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import org.hp.tinkers_of_cataclysm.item.TheIncineratorItem;
import org.jetbrains.annotations.Nullable;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

/** 复刻灾变炎葬蓄力后召唤烈焰轰击的匠魂词条。 */
public class IncineratorModifier extends NoLevelsModifier implements GeneralInteractionModifierHook {
    /** 炎葬的蓄力门槛为 3 秒。 */
    private static final int CHARGE_TICKS = 60;
    /** 炎葬每次释放最多沿面朝方向生成十段烈焰轰击。 */
    private static final int STRIKE_COUNT = 10;

    /** 将词条加入匠魂工具的通用交互钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.GENERAL_INTERACT);
    }

    /** 开始右键蓄力，并阻止匠魂工具继续执行普通右键交互；炎葬本体上作为灵魂蓝火共鸣被动词条，不抢占潜行右键。 */
    @Override
    public InteractionResult onToolUse(IToolStackView tool, ModifierEntry modifier, Player player,
                                      InteractionHand hand, InteractionSource source) {
        if (tool.getItem() instanceof TheIncineratorItem) {
            return InteractionResult.PASS;
        }
        if (source == InteractionSource.RIGHT_CLICK && !tool.isBroken()) {
            GeneralInteractionModifierHook.startUsing(tool, modifier.getId(), player, hand);
            return InteractionResult.CONSUME;
        }
        return InteractionResult.PASS;
    }

    /** 使用原版弓形蓄力动作，并保持足够长的使用时长等待松开。 */
    @Override
    public int getUseDuration(IToolStackView tool, ModifierEntry modifier) {
        return 72000;
    }

    /** 使用弓形动作表现炎葬的蓄力过程。 */
    @Override
    public UseAnim getUseAction(IToolStackView tool, ModifierEntry modifier) {
        return UseAnim.BOW;
    }

    /** 蓄力达到三秒时播放灾变原本的蓄力完成音效。 */
    @Override
    public void onUsingTick(IToolStackView tool, ModifierEntry modifier, LivingEntity entity, int timeLeft) {
        if (!entity.level().isClientSide && getUseDuration(tool, modifier) - timeLeft == CHARGE_TICKS) {
            entity.playSound(ModSounds.FLAME_BURST.get(), 1.0F, 1.0F);
        }
    }

    /** 松开右键后按灾变炎葬的原始逻辑生成烈焰轰击。 */
    @Override
    public void onStoppedUsing(IToolStackView tool, ModifierEntry modifier, LivingEntity entity, int timeLeft) {
        if (!(entity instanceof Player player) || entity.level().isClientSide
                || getUseDuration(tool, modifier) - timeLeft < CHARGE_TICKS) {
            return;
        }

        Level level = entity.level();
        double headY = player.getY() + 1.0D;
        int standingOnY = Mth.floor(player.getY()) - 2;
        float yawRadians = (float) Math.toRadians(90.0F + player.getYRot());
        boolean hasSucceeded = false;
        for (int index = 0; index < STRIKE_COUNT; index++) {
            double distance = 2.25D * (index + 1);
            int wait = (int) (1.5F * index);
            if (spawnFlameStrike(player.getX() + Mth.cos(yawRadians) * distance,
                    player.getZ() + Mth.sin(yawRadians) * distance, standingOnY, headY,
                    yawRadians, 40, wait, wait, level, 1.0F, player)) {
                hasSucceeded = true;
            }
        }

        if (hasSucceeded) {
            player.getCooldowns().addCooldown(player.getUseItem().getItem(), CMCommonConfig.Incinerator.cooldown);
            ScreenShake_Entity.ScreenShake(level, player.position(), 30.0F, 0.15F, 0, 30);
            player.playSound(ModSounds.SWORD_STOMP.get(), 1.0F, 1.0F);
        }
    }

    /** 在目标位置向下寻找支撑面，并生成灾变原生烈焰轰击实体。 */
    private static boolean spawnFlameStrike(double x, double z, double minY, double maxY, float rotation,
                                            int duration, int wait, int delay, Level level, float radius,
                                            @Nullable LivingEntity owner) {
        BlockPos blockPos = BlockPos.containing(x, maxY, z);
        boolean foundSurface = false;
        double collisionHeight = 0.0D;
        do {
            BlockPos below = blockPos.below();
            BlockState belowState = level.getBlockState(below);
            if (!belowState.isFaceSturdy((BlockGetter) level, below, Direction.UP)) {
                continue;
            }
            if (!level.isEmptyBlock(blockPos)) {
                VoxelShape shape = level.getBlockState(blockPos).getCollisionShape(level, blockPos);
                if (!shape.isEmpty()) {
                    collisionHeight = shape.max(Direction.Axis.Y);
                }
            }
            foundSurface = true;
            break;
        } while ((blockPos = blockPos.below()).getY() >= minY);

        if (!foundSurface) {
            return false;
        }
        Entity flameStrike = new Flame_Strike_Entity(level, x, blockPos.getY() + collisionHeight, z,
                rotation, duration, wait, delay, radius, 6.0F, 2.0F, false, owner);
        return level.addFreshEntity(flameStrike);
    }
}
