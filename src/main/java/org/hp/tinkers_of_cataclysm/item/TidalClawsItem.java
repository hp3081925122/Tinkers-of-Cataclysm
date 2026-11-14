package org.hp.tinkers_of_cataclysm.item;

import com.github.L_Ender.cataclysm.capabilities.HookCapability;
import com.github.L_Ender.cataclysm.capabilities.TidalTentacleCapability;
import com.github.L_Ender.cataclysm.config.CMCommonConfig;
import com.github.L_Ender.cataclysm.entity.projectile.Tidal_Hook_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Tidal_Tentacle_Entity;
import com.github.L_Ender.cataclysm.entity.util.TidalTentacleUtil;
import com.github.L_Ender.cataclysm.init.ModCapabilities;
import com.github.L_Ender.cataclysm.init.ModEntities;
import com.github.L_Ender.cataclysm.items.ILeftClick;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import net.minecraftforge.common.ToolActions;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.hp.tinkers_of_cataclysm.client.TidalClawsClientExtension;
import org.hp.tinkers_of_cataclysm.entity.TentacleDamageAccess;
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
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

public class TidalClawsItem extends ModifiableItem implements ILeftClick {
    public static final float BASE_TENTACLE_DAMAGE = 3.0F;
    public static final double HOOK_MAX_RANGE = 30.0D;
    public static final double HOOK_MAX_SPEED = 12.0D;
    public static final double TENTACLE_RANGE = 16.0D;
    public static final int SPLIT_STAGGER_TICKS = 3;

    private static final DecimalFormat STAT_FORMAT = new DecimalFormat("0.##");

    public TidalClawsItem(Properties properties, ToolDefinition toolDefinition) {
        super(properties, toolDefinition);
    }

    @Override
    public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker) {
        ToolStack tool = ToolStack.from(stack);
        if (!tool.isBroken()) {
            launchTendonsAt(tool, attacker, target);
        }
        return super.hurtEnemy(stack, target, attacker);
    }

    @Override
    public boolean onLeftClick(ItemStack stack, LivingEntity attacker) {
        if (!(stack.getItem() instanceof TidalClawsItem)) {
            return false;
        }
        ToolStack tool = ToolStack.from(stack);
        if (tool.isBroken()) {
            return false;
        }
        if (attacker instanceof Player player && player.getAttackStrengthScale(0.5F) <= 0.9F) {
            return false;
        }

        Level level = attacker.level();
        Entity target = findTentacleTarget(level, attacker);
        boolean launched = launchTendonsAt(tool, attacker, target);
        if (launched && !level.isClientSide) {
            boolean creative = attacker instanceof Player player && player.getAbilities().instabuild;
            if (!creative) {
                InteractionHand hand = attacker.getMainHandItem() == stack
                        ? InteractionHand.MAIN_HAND
                        : InteractionHand.OFF_HAND;
                ToolDamageUtil.damageAnimated(tool, 1, attacker, hand);
            }
        }
        return launched;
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

        if (player.isSecondaryUseActive()) {
            if (hand == InteractionHand.MAIN_HAND) {
                ItemStack offhand = player.getOffhandItem();
                if (!offhand.isEmpty()
                        && offhand.canPerformAction(ToolActions.SHIELD_BLOCK)
                        && !player.getCooldowns().isOnCooldown(offhand.getItem())) {
                    return InteractionResultHolder.pass(stack);
                }
            }
            InteractionResultHolder<ItemStack> modifierResult = super.use(level, player, hand);
            if (modifierResult.getResult().consumesAction()) {
                return modifierResult;
            }
        }

        GeneralInteractionModifierHook.finishUsing(tool);
        HookCapability.IHookCapability hookCapability = ModCapabilities.getCapability(
                player, ModCapabilities.HOOK_CAPABILITY);
        if (hookCapability != null) {
            if (!level.isClientSide && !hookCapability.hasHook()) {
                Tidal_Hook_Entity hookshot = new Tidal_Hook_Entity(ModEntities.TIDAL_HOOK.get(), player, level);
                hookshot.setProperties(stack, HOOK_MAX_RANGE, HOOK_MAX_SPEED,
                        player.getXRot(), player.getYRot(), 0.0F,
                        1.5F * (float) (HOOK_MAX_SPEED / 10.0D));
                level.addFreshEntity(hookshot);
            }
            player.startUsingItem(hand);
            hookCapability.setHasHook(true);
            return InteractionResultHolder.consume(stack);
        }
        return InteractionResultHolder.pass(stack);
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
        if (ToolStack.from(stack).isBroken()) {
            clearHook(living);
            living.stopUsingItem();
        }
    }

    @Override
    public ItemStack finishUsingItem(ItemStack stack, Level level, LivingEntity living) {
        if (hasActiveModifier(stack)) {
            return super.finishUsingItem(stack, level, living);
        }
        clearHook(living);
        return stack;
    }

    @Override
    public void releaseUsing(ItemStack stack, Level level, LivingEntity living, int timeLeft) {
        if (hasActiveModifier(stack)) {
            super.releaseUsing(stack, level, living, timeLeft);
            return;
        }
        clearHook(living);
    }

    @Override
    public void onStopUsing(ItemStack stack, LivingEntity entity, int count) {
        if (hasActiveModifier(stack)) {
            super.onStopUsing(stack, entity, count);
            return;
        }
        clearHook(entity);
    }

    @Override
    public List<Component> getStatInformation(IToolStackView tool, @Nullable Player player, List<Component> tooltips,
                                              TooltipKey key, TooltipFlag tooltipFlag) {
        tooltips = super.getStatInformation(tool, player, tooltips, key, tooltipFlag);
        float tentacleDamage = computeTentacleDamage(tool, player);
        tooltips.add(Component.translatable(
                "item.tinkers_of_cataclysm.tidal_claws.stat.tentacle_damage",
                STAT_FORMAT.format(tentacleDamage)).withStyle(ChatFormatting.GRAY));
        tooltips.add(Component.translatable(
                "item.tinkers_of_cataclysm.tidal_claws.stat.hook_range",
                STAT_FORMAT.format(HOOK_MAX_RANGE)).withStyle(ChatFormatting.GRAY));
        return tooltips;
    }

    @Override
    public void appendHoverText(ItemStack stack, @Nullable Level level, List<Component> tooltip, TooltipFlag flag) {
        tooltip.add(Component.translatable("item.tinkers_of_cataclysm.tidal_claws.description")
                .withStyle(ChatFormatting.DARK_GREEN));
        super.appendHoverText(stack, level, tooltip, flag);
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        ClientInitializer.register(consumer);
    }

    public static float computeTentacleDamage(IToolStackView tool, @Nullable LivingEntity living) {
        float toolAttack = living != null
                ? ConditionalStatModifierHook.getModifiedStat(tool, living, ToolStats.ATTACK_DAMAGE)
                : tool.getStats().get(ToolStats.ATTACK_DAMAGE);
        float totalAttackDamage = 1.0F + Math.max(0.0F, toolAttack);
        float baseline = (float) Math.max(1.0D, CMCommonConfig.TidalClaws.attackDamage);
        return Math.max(0.5F, totalAttackDamage * (BASE_TENTACLE_DAMAGE / baseline));
    }

    public static boolean launchTendonsAt(IToolStackView tool, LivingEntity attacker, @Nullable Entity target) {
        Level level = attacker.level();
        TidalTentacleCapability.ITentacleCapability capability = ModCapabilities.getCapability(
                attacker, ModCapabilities.TENTACLE_CAPABILITY);
        if (capability == null || !TidalTentacleUtil.canLaunchTentacles(level, attacker)) {
            return false;
        }
        TidalTentacleUtil.retractFarTentacles(level, attacker);
        if (level.isClientSide || target == null) {
            return false;
        }
        float damage = computeTentacleDamage(tool, attacker);
        if (!spawnSingleTentacle(level, attacker, target, damage, 0, false)) {
            return false;
        }

        int splitLevel = Math.max(0, tool.getModifierLevel(Tinkers_of_cataclysm.TIDAL_SPLIT_MODIFIER));
        if (splitLevel > 0) {
            List<Entity> extraTargets = findSecondaryTentacleTargets(level, attacker, target);
            List<Entity> fallbackPool = new ArrayList<>(1 + extraTargets.size());
            fallbackPool.add(target);
            fallbackPool.addAll(extraTargets);

            Map<Integer, Integer> assignedCounts = new HashMap<>();
            assignedCounts.put(target.getId(), 1);

            for (int i = 0; i < splitLevel; i++) {
                Entity chosenTarget = i < extraTargets.size()
                        ? extraTargets.get(i)
                        : fallbackPool.get((i - extraTargets.size()) % fallbackPool.size());
                int prevAssigned = assignedCounts.getOrDefault(chosenTarget.getId(), 0);
                int delayTicks = prevAssigned * SPLIT_STAGGER_TICKS;
                assignedCounts.put(chosenTarget.getId(), prevAssigned + 1);
                spawnSingleTentacle(level, attacker, chosenTarget, damage, delayTicks, true);
            }
        }
        return true;
    }

    private static boolean spawnSingleTentacle(Level level, LivingEntity attacker, Entity target,
                                               float damage, int delayTicks, boolean bypassInitialInvuln) {
        Tidal_Tentacle_Entity tentacle = ModEntities.TIDAL_TENTACLE.get().create(level);
        if (tentacle == null) {
            return false;
        }
        if (tentacle instanceof TentacleDamageAccess access) {
            access.toc$setTentacleDamage(damage);
            access.toc$setLaunchDelayTicks(delayTicks);
            access.toc$setBypassInitialInvuln(bypassInitialInvuln);
        }
        tentacle.copyPosition(attacker);
        tentacle.setCreatorEntityUUID(attacker.getUUID());
        tentacle.setToEntityID(target.getId());
        tentacle.setProgress(0.0F);
        if (delayTicks <= 0) {
            tentacle.setFromEntityID(attacker.getId());
        }
        level.addFreshEntity(tentacle);
        if (delayTicks <= 0) {
            TidalTentacleUtil.setLastTentacle(attacker, tentacle);
        }
        return true;
    }

    private static List<Entity> findSecondaryTentacleTargets(Level level, LivingEntity attacker, Entity primaryTarget) {
        List<Entity> candidates = new ArrayList<>();
        for (LivingEntity candidate : level.getEntitiesOfClass(
                LivingEntity.class, attacker.getBoundingBox().inflate(TENTACLE_RANGE))) {
            if (candidate.getId() == primaryTarget.getId() || !isValidTentacleTarget(attacker, candidate)) {
                continue;
            }
            candidates.add(candidate);
        }
        candidates.sort(Comparator.comparingDouble(attacker::distanceToSqr));
        return candidates;
    }

    @Nullable
    private static Entity findTentacleTarget(Level level, LivingEntity attacker) {
        Vec3 eyePos = attacker.getEyePosition(1.0F);
        Vec3 lookVec = attacker.getLookAngle().scale(TENTACLE_RANGE);
        Vec3 endPos = eyePos.add(lookVec);
        AABB raySearchBox = attacker.getBoundingBox().expandTowards(lookVec).inflate(1.25D);
        EntityHitResult aimedHit = ProjectileUtil.getEntityHitResult(
                level, attacker, eyePos, endPos, raySearchBox,
                candidate -> isValidTentacleTarget(attacker, candidate));
        if (aimedHit != null) {
            return aimedHit.getEntity();
        }

        Entity closestValid = null;
        for (LivingEntity candidate : level.getEntitiesOfClass(
                LivingEntity.class, attacker.getBoundingBox().inflate(TENTACLE_RANGE))) {
            if (!isValidTentacleTarget(attacker, candidate)) {
                continue;
            }
            if (closestValid == null || attacker.distanceTo(candidate) < attacker.distanceTo(closestValid)) {
                closestValid = candidate;
            }
        }
        return closestValid;
    }

    private static boolean isValidTentacleTarget(LivingEntity attacker, Entity candidate) {
        if (candidate.equals(attacker) || !candidate.isAlive()) {
            return false;
        }
        if (attacker.isAlliedTo(candidate) || candidate.isAlliedTo(attacker) || !attacker.hasLineOfSight(candidate)) {
            return false;
        }
        if (candidate instanceof Mob) {
            return true;
        }
        LivingEntity lastHurt = attacker.getLastHurtMob();
        if (lastHurt != null && lastHurt.getUUID().equals(candidate.getUUID())) {
            return true;
        }
        LivingEntity lastHurtBy = attacker.getLastHurtByMob();
        return lastHurtBy != null && lastHurtBy.getUUID().equals(candidate.getUUID());
    }

    private static boolean hasActiveModifier(ItemStack stack) {
        return GeneralInteractionModifierHook.getActiveModifier(ToolStack.from(stack)) != ModifierEntry.EMPTY;
    }

    private static void clearHook(LivingEntity entity) {
        HookCapability.IHookCapability hookCapability = ModCapabilities.getCapability(
                entity, ModCapabilities.HOOK_CAPABILITY);
        if (hookCapability != null) {
            hookCapability.setHasHook(false);
        }
    }

    private static final class ClientInitializer {
        private static void register(Consumer<IClientItemExtensions> consumer) {
            consumer.accept(TidalClawsClientExtension.INSTANCE);
        }
    }
}
