package org.hp.tinkers_of_cataclysm.modifier;

import com.github.L_Ender.cataclysm.config.CMCommonConfig;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Void_Rune_Entity;
import com.github.L_Ender.cataclysm.init.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.shapes.VoxelShape;
import slimeknights.tconstruct.common.TinkerTags;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.interaction.BlockInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.modifiers.impl.NoLevelsModifier;
import slimeknights.tconstruct.library.module.ModuleHookMap;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import net.minecraft.world.item.context.UseOnContext;

/** 将虚空核心做成可右键召唤灾变虚空符文的匠魂能力强化。 */
public class VoidRuneModifier extends NoLevelsModifier
        implements GeneralInteractionModifierHook, BlockInteractionModifierHook {
    /** 灾变虚空锻锤原生扇形的方向数量。 */
    private static final int FAN_DIRECTION_COUNT = 7;
    /** 灾变虚空锻锤每条方向生成的符文数量。 */
    private static final int RUNES_PER_DIRECTION = 5;
    /** 相邻扇形方向之间的旋转角度，单位为弧度。 */
    private static final float FAN_ROTATION_STEP = 0.3F;
    /** 相邻符文之间的距离。 */
    private static final double RUNE_DISTANCE = 1.75D;
    /** 原生虚空锻锤从玩家附近向下寻找落点的深度。 */
    private static final int RUNE_SEARCH_DEPTH = 3;

    /** 将词条加入匠魂能力强化的空气与方块右键交互钩子。 */
    @Override
    protected void registerHooks(ModuleHookMap.Builder hookBuilder) {
        hookBuilder.addHook(this, ModifierHooks.GENERAL_INTERACT);
        hookBuilder.addHook(this, ModifierHooks.BLOCK_INTERACT);
    }

    /** 右键方块或空气时，以玩家为中心召唤扇形虚空符文。 */
    @Override
    public InteractionResult onToolUse(IToolStackView tool, ModifierEntry modifier, Player player,
                                       InteractionHand hand, InteractionSource source) {
        return triggerRunes(tool, player, source);
    }

    /** 右键方块时在方块交互钩子中触发同一套虚空符文逻辑。 */
    @Override
    public InteractionResult beforeBlockUse(IToolStackView tool, ModifierEntry modifier,
                                             UseOnContext context, InteractionSource source) {
        return triggerRunes(tool, context.getPlayer(), source);
    }

    /** 统一处理空气右键和方块右键，避免两条匠魂交互路径行为不一致。 */
    private static InteractionResult triggerRunes(IToolStackView tool, Player player,
                                                  InteractionSource source) {
        if (source != InteractionSource.RIGHT_CLICK
                || player == null
                || tool.isBroken()
                || !tool.hasTag(TinkerTags.Items.INTERACTABLE_RIGHT)) {
            return InteractionResult.PASS;
        }
        if (player.level().isClientSide) {
            return InteractionResult.CONSUME;
        }
        if (player.getCooldowns().isOnCooldown(tool.getItem())) {
            return InteractionResult.CONSUME;
        }

        ServerLevel level = (ServerLevel) player.level();
        Vec3 lookAngle = player.getLookAngle();
        double topY = player.getY() + 1.0D;
        int minY = Mth.floor(player.getY()) - RUNE_SEARCH_DEPTH;

        // 播放灾变虚空锻锤原生的爆裂音效和屏幕震动。
        level.playSound(null, player.getX(), player.getY(), player.getZ(),
                ModSounds.EXPLOSION.get(), player.getSoundSource(), 1.5F,
                0.8F + player.getRandom().nextFloat() * 0.4F);
        ScreenShake_Entity.ScreenShake(level, player.position(), 30.0F, 0.1F, 0, 30);
        player.getCooldowns().addCooldown(tool.getItem(), CMCommonConfig.VoidForge.cooldown);

        // 按灾变虚空锻锤的七个方向和五段距离生成延迟递增的符文。
        for (int directionIndex = 0; directionIndex < FAN_DIRECTION_COUNT; directionIndex++) {
            float rotationOffset = getRotationOffset(directionIndex);
            Vec3 direction = lookAngle.yRot(rotationOffset);
            float rotation = (float) Math.atan2(direction.z, direction.x);
            for (int runeIndex = 0; runeIndex < RUNES_PER_DIRECTION; runeIndex++) {
                double distance = RUNE_DISTANCE * (runeIndex + 1);
                spawnRune(level,
                        player.getX() + Math.cos(rotation) * distance,
                        topY,
                        player.getZ() + Math.sin(rotation) * distance,
                        minY,
                        rotation,
                        runeIndex,
                        player);
            }
        }
        return InteractionResult.CONSUME;
    }

    /** 按灾变原生顺序取得中心、左右扇形方向的旋转偏移。 */
    private static float getRotationOffset(int directionIndex) {
        return switch (directionIndex) {
            case 0 -> 0.0F;
            case 1 -> FAN_ROTATION_STEP;
            case 2 -> -FAN_ROTATION_STEP;
            case 3 -> FAN_ROTATION_STEP * 2.0F;
            case 4 -> -FAN_ROTATION_STEP * 2.0F;
            case 5 -> FAN_ROTATION_STEP * 3.0F;
            case 6 -> -FAN_ROTATION_STEP * 3.0F;
            default -> 0.0F;
        };
    }

    /** 在目标位置向下寻找支撑面并生成灾变原生虚空符文实体。 */
    private static boolean spawnRune(ServerLevel level, double x, double topY, double z,
                                     int minY, float rotation, int warmup, LivingEntity caster) {
        BlockPos blockPos = BlockPos.containing(x, topY, z);
        double collisionHeight = 0.0D;

        // 复刻灾变虚空锻锤的落点搜索，保证符文贴在可站立的表面上。
        while (blockPos.getY() >= minY) {
            BlockPos below = blockPos.below();
            BlockState belowState = level.getBlockState(below);
            if (!belowState.isFaceSturdy(level, below, Direction.UP)) {
                blockPos = below;
                continue;
            }
            if (!level.isEmptyBlock(blockPos)) {
                VoxelShape shape = level.getBlockState(blockPos).getCollisionShape(level, blockPos);
                if (!shape.isEmpty()) {
                    collisionHeight = shape.max(Direction.Axis.Y);
                }
            }
            Void_Rune_Entity rune = new Void_Rune_Entity(
                    level,
                    x,
                    blockPos.getY() + collisionHeight,
                    z,
                    rotation,
                    warmup,
                    (float) CMCommonConfig.VoidForge.runeDamage,
                    caster);
            return level.addFreshEntity(rune);
        }
        return false;
    }
}
