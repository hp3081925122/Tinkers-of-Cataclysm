package org.hp.tinkers_of_cataclysm.item;

import com.github.L_Ender.cataclysm.config.CMCommonConfig;
import com.github.L_Ender.cataclysm.entity.effect.Flame_Strike_Entity;
import com.github.L_Ender.cataclysm.entity.effect.ScreenShake_Entity;
import com.github.L_Ender.cataclysm.init.ModSounds;
import com.google.common.collect.ImmutableMultimap;
import com.google.common.collect.Multimap;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.VoxelShape;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ForgeMod;
import net.minecraftforge.common.ToolActions;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.hp.tinkers_of_cataclysm.client.TheIncineratorClientExtension;
import org.jetbrains.annotations.Nullable;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.item.ModifiableItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;

import java.text.DecimalFormat;
import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

public class TheIncineratorItem extends ModifiableItem {
    public static final UUID ENTITY_REACH_UUID = UUID.fromString("9d5a61e8-41b3-4f28-9c61-72e50a42c914");
    public static final double BONUS_ENTITY_REACH = 2.0D;
    public static final int BASE_CHARGE_TICKS = 60;
    public static final int STRIKE_COUNT = 10;
    public static final float BASE_FLAME_STRIKE_DAMAGE = 6.0F;
    public static final float FLAME_STRIKE_HP_DAMAGE = 2.0F;
    public static final float SOUL_RESONANCE_DAMAGE_MULTIPLIER = 1.2F;

    private static final DecimalFormat STAT_FORMAT = new DecimalFormat("0.##");

    public TheIncineratorItem(Properties properties, ToolDefinition toolDefinition) {
        super(properties, toolDefinition);
    }

    @Override
    public Multimap<Attribute, AttributeModifier> getAttributeModifiers(IToolStackView tool, EquipmentSlot slot) {
        Multimap<Attribute, AttributeModifier> base = super.getAttributeModifiers(tool, slot);
        if (slot == EquipmentSlot.MAINHAND && !tool.isBroken()) {
            ImmutableMultimap.Builder<Attribute, AttributeModifier> builder = ImmutableMultimap.builder();
            builder.putAll(base);
            builder.put(ForgeMod.ENTITY_REACH.get(), new AttributeModifier(
                    ENTITY_REACH_UUID, "Incinerator entity reach", BONUS_ENTITY_REACH, AttributeModifier.Operation.ADDITION));
            return builder.build();
        }
        return base;
    }

    @Override
    public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isSecondaryUseActive()) {
            return super.onItemUseFirst(stack, context);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Player player = context.getPlayer();
        if (player != null && player.isSecondaryUseActive()) {
            return super.useOn(context);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResult interactLivingEntity(ItemStack stack, Player player, LivingEntity target, InteractionHand hand) {
        if (player.isSecondaryUseActive()) {
            return super.interactLivingEntity(stack, player, target, hand);
        }
        return InteractionResult.PASS;
    }

    @Override
    public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        ToolStack tool = ToolStack.from(stack);
        if (tool.isBroken()) {
            return InteractionResultHolder.fail(stack);
        }

        if (hand == InteractionHand.MAIN_HAND) {
            ItemStack offhand = player.getOffhandItem();
            if (!offhand.isEmpty()
                    && offhand.canPerformAction(ToolActions.SHIELD_BLOCK)
                    && !player.getCooldowns().isOnCooldown(offhand.getItem())) {
                return InteractionResultHolder.pass(stack);
            }
        }

        if (player.isSecondaryUseActive()) {
            InteractionResultHolder<ItemStack> modifierResult = super.use(level, player, hand);
            if (modifierResult.getResult().consumesAction()) {
                return modifierResult;
            }
        }

        if (player.getCooldowns().isOnCooldown(this)) {
            return InteractionResultHolder.fail(stack);
        }

        GeneralInteractionModifierHook.finishUsing(tool);
        player.startUsingItem(hand);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        if (hasActiveModifier(stack)) {
            return super.getUseDuration(stack);
        }
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        if (hasActiveModifier(stack)) {
            return super.getUseAnimation(stack);
        }
        return UseAnim.BOW;
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int count) {
        if (hasActiveModifier(stack)) {
            super.onUseTick(level, living, stack, count);
            return;
        }
        ToolStack tool = ToolStack.from(stack);
        if (tool.isBroken()) {
            living.stopUsingItem();
            return;
        }
        int elapsed = getUseDuration(stack) - count;
        if (elapsed == getRequiredChargeTicks(tool)) {
            living.playSound(ModSounds.FLAME_BURST.get(), 1.0F, hasSoulResonance(tool) ? 1.15F : 1.0F);
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (hasActiveModifier(stack)) {
            super.releaseUsing(stack, level, living, timeLeft);
            return;
        }
        if (!(living instanceof Player player)) {
            return;
        }
        ToolStack tool = ToolStack.from(stack);
        if (tool.isBroken()) {
            return;
        }

        int elapsed = getUseDuration(stack) - timeLeft;
        if (elapsed < getRequiredChargeTicks(tool)) {
            return;
        }

        float strikeDamage = computeFlameStrikeDamage(tool, player);
        boolean soul = hasSoulResonance(tool);
        double headY = player.getY() + 1.0D;
        int standingOnY = Mth.floor(player.getY()) - 2;
        float yawRadians = (float) Math.toRadians(90.0F + player.getYRot());
        boolean hasSucceeded = false;

        for (int index = 0; index < STRIKE_COUNT; index++) {
            double distance = 2.25D * (index + 1);
            int wait = (int) (1.5F * index);
            if (spawnFlameStrike(
                    player.getX() + Mth.cos(yawRadians) * distance,
                    player.getZ() + Mth.sin(yawRadians) * distance,
                    standingOnY, headY, yawRadians, 40, wait, wait,
                    level, 1.0F, strikeDamage, FLAME_STRIKE_HP_DAMAGE, soul, player)) {
                hasSucceeded = true;
            }
        }

        if (hasSucceeded) {
            if (!level.isClientSide) {
                player.getCooldowns().addCooldown(this, CMCommonConfig.Incinerator.cooldown);
                if (!player.getAbilities().instabuild) {
                    InteractionHand hand = player.getOffhandItem() == stack
                            ? InteractionHand.OFF_HAND
                            : InteractionHand.MAIN_HAND;
                    ToolDamageUtil.damageAnimated(tool, 2, player, hand);
                }
            }
            ScreenShake_Entity.ScreenShake(level, player.position(), 30.0F, 0.15F, 0, 30);
            player.playSound(ModSounds.SWORD_STOMP.get(), 1.0F, 1.0F);
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (hasActiveModifier(stack)) {
            return super.finishUsingItem(stack, level, living);
        }
        return stack;
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        if (hasActiveModifier(stack)) {
            super.onStopUsing(stack, entity, count);
        }
    }

    @Override
    public List<Component> getStatInformation(IToolStackView tool, @Nullable Player player, List<Component> tooltips,
                                              TooltipKey key, TooltipFlag tooltipFlag) {
        tooltips = super.getStatInformation(tool, player, tooltips, key, tooltipFlag);
        float strikeDamage = computeFlameStrikeDamage(tool, player);
        float chargeSeconds = getRequiredChargeTicks(tool) / 20.0F;
        tooltips.add(Component.translatable(
                "item.tinkers_of_cataclysm.the_incinerator.stat.flame_damage",
                STAT_FORMAT.format(strikeDamage),
                STAT_FORMAT.format(FLAME_STRIKE_HP_DAMAGE)).withStyle(ChatFormatting.GRAY));
        tooltips.add(Component.translatable(
                "item.tinkers_of_cataclysm.the_incinerator.stat.charge_time",
                STAT_FORMAT.format(chargeSeconds)).withStyle(ChatFormatting.GRAY));
        if (hasSoulResonance(tool)) {
            tooltips.add(Component.translatable(
                    "item.tinkers_of_cataclysm.the_incinerator.stat.soul_resonance")
                    .withStyle(ChatFormatting.AQUA));
        }
        return tooltips;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.tinkers_of_cataclysm.the_incinerator.description")
                .withStyle(ChatFormatting.DARK_GREEN));
        if (hasSoulResonance(ToolStack.from(stack))) {
            tooltip.add(Component.translatable("item.tinkers_of_cataclysm.the_incinerator.soul_hint")
                    .withStyle(ChatFormatting.AQUA));
        } else {
            tooltip.add(Component.translatable("item.tinkers_of_cataclysm.the_incinerator.loot_warning")
                    .withStyle(ChatFormatting.GOLD));
        }
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ClientInitializer.register(consumer);
    }

    public static int getSoulResonanceLevel(IToolStackView tool) {
        return tool.getModifierLevel(Tinkers_of_cataclysm.INCINERATOR_MODIFIER);
    }

    public static boolean hasSoulResonance(IToolStackView tool) {
        return getSoulResonanceLevel(tool) > 0;
    }

    public static int getRequiredChargeTicks(IToolStackView tool) {
        int level = getSoulResonanceLevel(tool);
        if (level <= 0) {
            return BASE_CHARGE_TICKS;
        }
        return Math.max(30, BASE_CHARGE_TICKS - 20 * level);
    }

    public static float computeFlameStrikeDamage(IToolStackView tool, @Nullable LivingEntity living) {
        float toolAttack = living != null
                ? ConditionalStatModifierHook.getModifiedStat(tool, living, ToolStats.ATTACK_DAMAGE)
                : tool.getStats().get(ToolStats.ATTACK_DAMAGE);
        float totalAttackDamage = 1.0F + Math.max(0.0F, toolAttack);
        float baseline = (float) Math.max(1.0D, CMCommonConfig.Incinerator.attackDamage);
        float scaled = Math.max(1.0F, totalAttackDamage * (BASE_FLAME_STRIKE_DAMAGE / baseline));
        return hasSoulResonance(tool) ? scaled * SOUL_RESONANCE_DAMAGE_MULTIPLIER : scaled;
    }

    public static boolean hasActiveModifier(ItemStack stack) {
        return GeneralInteractionModifierHook.getActiveModifier(ToolStack.from(stack)) != ModifierEntry.EMPTY;
    }

    private static boolean spawnFlameStrike(double x, double z, double minY, double maxY, float rotation,
                                            int duration, int wait, int delay, Level level, float radius,
                                            float damage, float hpDamage, boolean soul, @Nullable LivingEntity owner) {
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
        if (!level.isClientSide) {
            Flame_Strike_Entity strike = new Flame_Strike_Entity(
                    level, x, blockPos.getY() + collisionHeight, z,
                    rotation, duration, wait, delay, radius, damage, hpDamage, soul, owner);
            level.addFreshEntity(strike);
        }
        return true;
    }

    private static final class ClientInitializer {
        private static void register(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(TheIncineratorClientExtension.INSTANCE);
        }
    }
}
