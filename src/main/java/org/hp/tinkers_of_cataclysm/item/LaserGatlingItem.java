package org.hp.tinkers_of_cataclysm.item;

import com.github.L_Ender.cataclysm.config.CMCommonConfig;
import com.github.L_Ender.cataclysm.init.ModSounds;
import org.hp.tinkers_of_cataclysm.entity.GatlingLaserBeamEntity;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.SlotAccess;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.ClickAction;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ToolActions;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.hp.tinkers_of_cataclysm.client.LaserGatlingClientExtension;
import org.jetbrains.annotations.Nullable;
import org.joml.Quaternionf;
import org.joml.Vector3f;
import slimeknights.mantle.client.TooltipKey;
import slimeknights.tconstruct.library.modifiers.ModifierEntry;
import slimeknights.tconstruct.library.modifiers.ModifierHooks;
import slimeknights.tconstruct.library.modifiers.hook.build.ConditionalStatModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.GeneralInteractionModifierHook;
import slimeknights.tconstruct.library.modifiers.hook.interaction.InteractionSource;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability;
import slimeknights.tconstruct.library.tools.capability.PersistentDataCapability;
import slimeknights.tconstruct.library.tools.definition.ToolDefinition;
import slimeknights.tconstruct.library.tools.helper.ModifierUtil;
import slimeknights.tconstruct.library.tools.helper.ToolDamageUtil;
import slimeknights.tconstruct.library.tools.item.ranged.ModifiableLauncherItem;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;
import slimeknights.tconstruct.library.tools.nbt.ModDataNBT;
import slimeknights.tconstruct.library.tools.nbt.ModifierNBT;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;
import slimeknights.tconstruct.library.tools.stat.ToolStats;
import slimeknights.tconstruct.tools.TinkerModifiers;

import java.text.DecimalFormat;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.Predicate;

public class LaserGatlingItem extends ModifiableLauncherItem {
    public static final int MAX_REDSTONE_CHARGE = 50;
    public static final float BASE_SHOTS_PER_SECOND = 10.0F;
    public static final int BASE_RELOAD_COOLDOWN_TICKS = 20;
    public static final float MULTISHOT_SPREAD_DEGREES = 4.0F;
    public static final ResourceLocation KEY_REDSTONE_CHARGE = ResourceLocation.fromNamespaceAndPath(
            Tinkers_of_cataclysm.MODID, "redstone_charge");
    public static final Predicate<ItemStack> REDSTONE_PREDICATE = stack -> stack.is(Items.REDSTONE);

    private static final String TAG_CHARGED = "Charged";
    private static final DecimalFormat STAT_FORMAT = new DecimalFormat("0.##");

    public LaserGatlingItem(Properties properties, ToolDefinition toolDefinition) {
        super(properties, toolDefinition);
    }

    @Override
    public Predicate<ItemStack> getAllSupportedProjectiles() {
        return REDSTONE_PREDICATE;
    }

    @Override
    public int getDefaultProjectileRange() {
        return 15;
    }

    @Override
    public int getUseDuration(ItemStack stack) {
        return 72000;
    }

    @Override
    public UseAnim getUseAnimation(ItemStack stack) {
        return ModifierUtil.canPerformAction(ToolStack.from(stack), ToolActions.SHIELD_BLOCK)
                ? UseAnim.BLOCK
                : UseAnim.BOW;
    }

    @Override
    public boolean overrideStackedOnOther(ItemStack held, Slot slot, ClickAction action, Player player) {
        if (super.overrideStackedOnOther(held, slot, action, player)) {
            return true;
        }
        if (action != ClickAction.SECONDARY || !slot.allowModification(player)) {
            return false;
        }
        ItemStack slotStack = slot.getItem();
        if (!slotStack.is(Items.REDSTONE)) {
            return false;
        }
        ToolStack tool = ToolStack.from(held);
        if (getRedstoneCharge(tool) >= MAX_REDSTONE_CHARGE) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            slotStack.shrink(1);
        }
        setRedstoneCharge(tool, MAX_REDSTONE_CHARGE);
        playReloadSound(player);
        return true;
    }

    @Override
    public boolean overrideOtherStackedOnMe(ItemStack slotTool, ItemStack held, Slot slot, ClickAction action,
                                            Player player, SlotAccess access) {
        if (super.overrideOtherStackedOnMe(slotTool, held, slot, action, player, access)) {
            return true;
        }
        if (action != ClickAction.SECONDARY || !slot.allowModification(player) || !held.is(Items.REDSTONE)) {
            return false;
        }
        ToolStack tool = ToolStack.from(slotTool);
        if (getRedstoneCharge(tool) >= MAX_REDSTONE_CHARGE) {
            return false;
        }
        if (!player.getAbilities().instabuild) {
            held.shrink(1);
        }
        setRedstoneCharge(tool, MAX_REDSTONE_CHARGE);
        playReloadSound(player);
        return true;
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
                    && !player.getCooldowns().isOnCooldown(offhand.getItem())
                    && player.isSecondaryUseActive()) {
                return InteractionResultHolder.pass(stack);
            }
        }

        for (ModifierEntry entry : tool.getModifierList()) {
            var result = entry.getHook(ModifierHooks.GENERAL_INTERACT)
                    .onToolUse(tool, entry, player, hand, InteractionSource.RIGHT_CLICK);
            if (result.consumesAction()) {
                return new InteractionResultHolder<>(result, stack);
            }
        }

        if (getRedstoneCharge(tool) <= 0 && !tryReloadFromInventory(tool, player)) {
            if (level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("item.tinkers_of_cataclysm.laser_gatling.no_ammo")
                                .withStyle(ChatFormatting.RED),
                        true);
            } else {
                level.playSound(null, player.getX(), player.getY(), player.getZ(),
                        SoundEvents.DISPENSER_FAIL, SoundSource.PLAYERS, 0.8F, 1.2F);
            }
            return InteractionResultHolder.fail(stack);
        }

        GeneralInteractionModifierHook.startUsing(tool, TinkerModifiers.blocking.getId(), player, hand);
        setCharged(stack, true);
        return InteractionResultHolder.consume(stack);
    }

    @Override
    public void onUseTick(Level level, LivingEntity living, ItemStack stack, int chargeRemaining) {
        super.onUseTick(level, living, stack, chargeRemaining);

        ToolStack tool = ToolStack.from(stack);
        if (tool.isBroken()) {
            setCharged(stack, false);
            living.stopUsingItem();
            return;
        }

        setCharged(stack, true);
        float drawSpeed = Math.max(0.1F, ConditionalStatModifierHook.getModifiedStat(tool, living, ToolStats.DRAW_SPEED));
        float shotsPerSecond = getShotsPerSecond(drawSpeed);
        long elapsedTicks = Math.max(0L, (long) getUseDuration(stack) - chargeRemaining);
        int pulses = getPulsesForTick(elapsedTicks, shotsPerSecond);

        for (int pulse = 0; pulse < pulses; pulse++) {
            int currentCharge = getRedstoneCharge(tool);
            if (currentCharge <= 0) {
                handleAutoReload(level, living, stack, tool, drawSpeed);
                return;
            }

            fireLaserPulse(level, living, tool);

            if (!level.isClientSide) {
                boolean creative = living instanceof Player player && player.getAbilities().instabuild;
                int nextCharge = currentCharge - 1;
                setRedstoneCharge(tool, nextCharge);

                if (!creative && ToolDamageUtil.damageAnimated(tool, 1, living, living.getUsedItemHand())) {
                    setCharged(stack, false);
                    living.stopUsingItem();
                    return;
                }

                if (nextCharge <= 0) {
                    handleAutoReload(level, living, stack, tool, drawSpeed);
                    return;
                }
            }
        }
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        super.releaseUsing(stack, level, living, timeLeft);
        setCharged(stack, false);
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        super.onStopUsing(stack, entity, count);
        setCharged(stack, false);
    }

    @Override
    public void inventoryTick(ItemStack stack, Level level, Entity entity, int itemSlot, boolean isSelected) {
        super.inventoryTick(stack, level, entity, itemSlot, isSelected);
        boolean activelyUsing = entity instanceof LivingEntity living
                && living.isUsingItem()
                && living.getUseItem() == stack;
        if (!activelyUsing && isCharged(stack)) {
            setCharged(stack, false);
        }
    }

    @Override
    public List<Component> getStatInformation(IToolStackView tool, @Nullable Player player, List<Component> tooltips,
                                              TooltipKey key, TooltipFlag tooltipFlag) {
        tooltips = super.getStatInformation(tool, player, tooltips, key, tooltipFlag);
        float laserDamage = computeLaserDamage(tool, player);
        float drawSpeed = player != null
                ? ConditionalStatModifierHook.getModifiedStat(tool, player, ToolStats.DRAW_SPEED)
                : tool.getStats().get(ToolStats.DRAW_SPEED);
        float shotsPerSecond = getShotsPerSecond(Math.max(0.1F, drawSpeed));
        int charge = getRedstoneCharge(tool);

        tooltips.add(Component.translatable(
                "item.tinkers_of_cataclysm.laser_gatling.stat.laser_damage",
                STAT_FORMAT.format(laserDamage)).withStyle(ChatFormatting.GRAY));
        tooltips.add(Component.translatable(
                "item.tinkers_of_cataclysm.laser_gatling.stat.fire_rate",
                STAT_FORMAT.format(shotsPerSecond)).withStyle(ChatFormatting.GRAY));
        tooltips.add(Component.translatable(
                "item.tinkers_of_cataclysm.laser_gatling.stat.redstone_charge",
                charge, MAX_REDSTONE_CHARGE).withStyle(charge > 0 ? ChatFormatting.RED : ChatFormatting.DARK_GRAY));
        return tooltips;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        ToolStack tool = ToolStack.from(stack);
        int charge = getRedstoneCharge(tool);
        tooltip.add(Component.translatable("item.tinkers_of_cataclysm.laser_gatling.description")
                .withStyle(ChatFormatting.DARK_GREEN));
        tooltip.add(Component.translatable(
                "item.tinkers_of_cataclysm.laser_gatling.stat.redstone_charge",
                charge, MAX_REDSTONE_CHARGE).withStyle(charge > 0 ? ChatFormatting.RED : ChatFormatting.DARK_GRAY));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ClientInitializer.register(consumer);
    }

    public static int getRedstoneCharge(IToolStackView tool) {
        return Mth.clamp(tool.getPersistentData().getInt(KEY_REDSTONE_CHARGE), 0, MAX_REDSTONE_CHARGE);
    }

    public static void setRedstoneCharge(IToolStackView tool, int charge) {
        int clamped = Mth.clamp(charge, 0, MAX_REDSTONE_CHARGE);
        if (clamped <= 0) {
            tool.getPersistentData().remove(KEY_REDSTONE_CHARGE);
        } else {
            tool.getPersistentData().putInt(KEY_REDSTONE_CHARGE, clamped);
        }
    }

    public static boolean isCharged(ItemStack stack) {
        CompoundTag tag = stack.getTag();
        return tag != null && tag.getBoolean(TAG_CHARGED);
    }

    public static void setCharged(ItemStack stack, boolean charged) {
        if (charged) {
            stack.getOrCreateTag().putBoolean(TAG_CHARGED, true);
        } else {
            CompoundTag tag = stack.getTag();
            if (tag != null) {
                tag.remove(TAG_CHARGED);
            }
        }
    }

    public static float computeLaserDamage(IToolStackView tool, @Nullable LivingEntity living) {
        float projectileDamage = living != null
                ? ConditionalStatModifierHook.getModifiedStat(tool, living, ToolStats.PROJECTILE_DAMAGE)
                : tool.getStats().get(ToolStats.PROJECTILE_DAMAGE);
        float velocity = living != null
                ? ConditionalStatModifierHook.getModifiedStat(tool, living, ToolStats.VELOCITY)
                : tool.getStats().get(ToolStats.VELOCITY);
        float configScale = (float) (CMCommonConfig.LaserGatling.damage / 7.0D);
        return Math.max(0.5F, projectileDamage * Math.max(0.1F, velocity) * configScale);
    }

    public static float getShotsPerSecond(float drawSpeed) {
        return Math.max(1.0F, BASE_SHOTS_PER_SECOND * drawSpeed);
    }

    private static int getPulsesForTick(long elapsedTicks, float shotsPerSecond) {
        long before = (long) Math.floor(elapsedTicks * (double) shotsPerSecond / 20.0D);
        long after = (long) Math.floor((elapsedTicks + 1L) * (double) shotsPerSecond / 20.0D);
        return Math.max(0, (int) (after - before));
    }

    private void handleAutoReload(Level level, LivingEntity living, ItemStack stack, ToolStack tool, float drawSpeed) {
        setCharged(stack, false);
        if (living instanceof Player player) {
            if (tryReloadFromInventory(tool, player)) {
                int cooldown = Math.max(4, Math.round(BASE_RELOAD_COOLDOWN_TICKS / Math.max(0.25F, drawSpeed)));
                player.getCooldowns().addCooldown(this, cooldown);
                playReloadSound(player);
            } else if (level.isClientSide) {
                player.displayClientMessage(
                        Component.translatable("item.tinkers_of_cataclysm.laser_gatling.no_ammo")
                                .withStyle(ChatFormatting.RED),
                        true);
            }
        }
        living.stopUsingItem();
    }

    private static boolean tryReloadFromInventory(ToolStack tool, Player player) {
        if (player.getAbilities().instabuild) {
            setRedstoneCharge(tool, MAX_REDSTONE_CHARGE);
            return true;
        }
        ItemStack ammo = findRedstoneAmmo(player);
        if (ammo.isEmpty()) {
            return false;
        }
        ammo.shrink(1);
        setRedstoneCharge(tool, MAX_REDSTONE_CHARGE);
        return true;
    }

    private static ItemStack findRedstoneAmmo(Player player) {
        if (REDSTONE_PREDICATE.test(player.getOffhandItem())) {
            return player.getOffhandItem();
        }
        if (REDSTONE_PREDICATE.test(player.getMainHandItem())) {
            return player.getMainHandItem();
        }
        for (int index = 0; index < player.getInventory().getContainerSize(); index++) {
            ItemStack candidate = player.getInventory().getItem(index);
            if (REDSTONE_PREDICATE.test(candidate)) {
                return candidate;
            }
        }
        return ItemStack.EMPTY;
    }

    private static void playReloadSound(Player player) {
        player.level().playSound(null, player.getX(), player.getY(), player.getZ(),
                SoundEvents.RESPAWN_ANCHOR_CHARGE, SoundSource.PLAYERS, 0.45F, 1.5F);
    }

    private static void fireLaserPulse(Level level, LivingEntity living, ToolStack tool) {
        RandomSource random = level.getRandom();
        living.gameEvent(GameEvent.ITEM_INTERACT_START);
        living.playSound(ModSounds.HARBINGER_LASER.get(), 0.2F,
                1.0F + (random.nextFloat() - random.nextFloat()) * 0.2F);

        if (level.isClientSide) {
            return;
        }

        float projectileDamage = Math.max(0.0F,
                ConditionalStatModifierHook.getModifiedStat(tool, living, ToolStats.PROJECTILE_DAMAGE));
        float velocity = ConditionalStatModifierHook.getModifiedStat(tool, living, ToolStats.VELOCITY);
        float configScale = (float) (CMCommonConfig.LaserGatling.damage / 7.0D);
        float powerScale = Math.max(0.1F, velocity) * configScale;
        double acceleration = 0.1D * Mth.clamp(velocity, 0.3F, 3.0F);
        float inaccuracy = ModifierUtil.getInaccuracy(tool, living);
        int multishotLevel = tool.getModifierLevel(TinkerModifiers.multishot.getId());
        int projectileCount = 1 + multishotLevel * 2;
        int primaryIndex = projectileCount / 2;

        Vec3 baseLook = living.getViewVector(1.0F).normalize();
        Vec3 upVector = living.getUpVector(1.0F);
        ModifierNBT modifiers = tool.getModifiers();

        for (int index = 0; index < projectileCount; index++) {
            float angleOffset = (index - (projectileCount - 1) * 0.5F) * MULTISHOT_SPREAD_DEGREES;
            Quaternionf rotation = new Quaternionf().setAngleAxis(
                    angleOffset * Mth.DEG_TO_RAD, upVector.x, upVector.y, upVector.z);
            Vector3f rotated = baseLook.toVector3f().rotate(rotation);
            Vec3 direction = new Vec3(rotated.x(), rotated.y(), rotated.z())
                    .add(random.triangle(0.0D, 0.0172275D * inaccuracy),
                            random.triangle(0.0D, 0.0172275D * inaccuracy),
                            random.triangle(0.0D, 0.0172275D * inaccuracy))
                    .normalize();

            GatlingLaserBeamEntity laser = new GatlingLaserBeamEntity(
                    living, direction, level, projectileDamage, powerScale);
            float yRot = (float) (Mth.atan2(direction.z, direction.x) * (180.0D / Math.PI)) + 90.0F;
            float xRot = (float) (-(Mth.atan2(direction.y,
                    Math.sqrt(direction.x * direction.x + direction.z * direction.z)) * (180.0D / Math.PI)));
            laser.setYRot(yRot);
            laser.setXRot(xRot);
            laser.setPos(living.getX(), living.getY() + living.getEyeHeight() * 0.8D, living.getZ());
            laser.accelerationPower = acceleration;
            laser.setDeltaMovement(direction.scale(acceleration));

            EntityModifierCapability.EntityModifiers entityModifiers = EntityModifierCapability.getCapability(laser);
            if (entityModifiers != null) {
                entityModifiers.addModifiers(modifiers);
            }
            ModDataNBT projectileData = PersistentDataCapability.getOrWarn(laser);
            boolean primary = index == primaryIndex;
            for (ModifierEntry entry : modifiers.getModifiers()) {
                entry.getHook(ModifierHooks.PROJECTILE_LAUNCH)
                        .onProjectileLaunch(tool, entry, living, laser, null, projectileData, primary);
            }

            level.addFreshEntity(laser);
        }
    }

    private static final class ClientInitializer {
        private static void register(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(LaserGatlingClientExtension.INSTANCE);
        }
    }
}
