package org.hp.tinkers_of_cataclysm.event;

import com.github.L_Ender.cataclysm.init.ModEffect;
import com.github.L_Ender.cataclysm.init.ModItems;
import com.github.L_Ender.cataclysm.init.ModParticle;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.entity.living.LivingAttackEvent;
import net.minecraftforge.event.entity.living.LivingDeathEvent;
import net.minecraftforge.event.entity.living.LivingFallEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import org.hp.tinkers_of_cataclysm.network.CursiumArmorAbilityPacket;
import slimeknights.tconstruct.library.tools.item.IModifiable;
import slimeknights.tconstruct.library.tools.nbt.ToolStack;

/** 将灾变咒魂套的四个部位效果接入匠魂盔甲部件。 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CursiumArmorEvents {
    /** 灾变头盔主动技能使用的冷却时长。 */
    private static final int HELMET_COOLDOWN = 200;
    /** 灾变靴子主动技能使用的冷却时长。 */
    private static final int BOOTS_COOLDOWN = 200;
    /** 咒魂头盔主动技能的实体搜索半径。 */
    private static final double HELMET_RANGE = 24.0D;
    /** 咒魂头盔主动技能施加发光的时长。 */
    private static final int GLOWING_DURATION = 160;

    private CursiumArmorEvents() {
    }

    /** 读取匠魂工具栈上的指定部位词条等级。 */
    private static int getModifierLevel(ItemStack stack, slimeknights.tconstruct.library.modifiers.ModifierId modifierId) {
        if (stack.isEmpty() || !(stack.getItem() instanceof IModifiable)) {
            return 0;
        }
        return ToolStack.from(stack).getModifierLevel(modifierId);
    }

    /** 处理客户端发来的咒魂头盔或靴子主动技能请求。 */
    public static void handleAbility(Player player, int type) {
        if (type == CursiumArmorAbilityPacket.HELMET_ABILITY) {
            activateHelmet(player);
        } else if (type == CursiumArmorAbilityPacket.BOOTS_ABILITY) {
            activateBoots(player);
        }
    }

    /** 复刻灾变咒魂头盔的范围发光技能和十秒冷却。 */
    private static void activateHelmet(Player player) {
        if (player.level().isClientSide
                || getModifierLevel(player.getItemBySlot(EquipmentSlot.HEAD), Tinkers_of_cataclysm.CURSIUM_HELMET_MODIFIER) <= 0
                || player.getCooldowns().isOnCooldown(ModItems.CURSIUM_HELMET.get())) {
            return;
        }

        boolean targetFound = false;
        for (LivingEntity target : player.level().getEntitiesOfClass(LivingEntity.class,
                player.getBoundingBox().inflate(HELMET_RANGE), entity -> entity != player)) {
            target.addEffect(new MobEffectInstance(MobEffects.GLOWING, GLOWING_DURATION));
            targetFound = true;
        }

        if (targetFound) {
            player.getCooldowns().addCooldown(ModItems.CURSIUM_HELMET.get(), HELMET_COOLDOWN);
        }
    }

    /** 复刻灾变咒魂靴子的地面后撤技能和十秒冷却。 */
    private static void activateBoots(Player player) {
        if (player.level().isClientSide
                || !player.onGround()
                || getModifierLevel(player.getItemBySlot(EquipmentSlot.FEET), Tinkers_of_cataclysm.CURSIUM_BOOTS_MODIFIER) <= 0
                || player.getCooldowns().isOnCooldown(ModItems.CURSIUM_BOOTS.get())) {
            return;
        }

        float speed = -1.8F;
        float dodgeYaw = (float) Math.toRadians(player.getYRot() + 90.0F);
        double velocityX = speed * Mth.cos(dodgeYaw);
        double velocityZ = speed * Mth.sin(dodgeYaw);
        Vec3 currentVelocity = player.getDeltaMovement();
        player.setDeltaMovement(currentVelocity.x + velocityX, 0.4D, currentVelocity.z + velocityZ);
        player.hasImpulse = true;
        player.hurtMarked = true;
        player.getCooldowns().addCooldown(ModItems.CURSIUM_BOOTS.get(), BOOTS_COOLDOWN);
    }

    /** 复刻灾变咒魂胸甲的死亡复生条件和五秒幽灵形态。 */
    @SubscribeEvent
    public static void onLivingDeath(LivingDeathEvent event) {
        if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && tryCursiumChestplateRebirth(event.getEntity())) {
            event.setCanceled(true);
        }
    }

    /** 在服务端执行咒魂胸甲的复生、无敌、虚弱和视觉反馈。 */
    private static boolean tryCursiumChestplateRebirth(LivingEntity living) {
        ItemStack chestplate = living.getItemBySlot(EquipmentSlot.CHEST);
        Level level = living.level();
        if (!(level instanceof ServerLevel serverLevel)
                || getModifierLevel(chestplate, Tinkers_of_cataclysm.CURSIUM_CHESTPLATE_MODIFIER) <= 0
                || living.hasEffect(ModEffect.EFFECTGHOST_SICKNESS.get())
                || living.hasEffect(ModEffect.EFFECTGHOST_FORM.get())) {
            return false;
        }

        living.setHealth(5.0F);
        serverLevel.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.TOTEM_USE,
                living.getSoundSource(), 1.25F, 1.0F);
        living.addEffect(new MobEffectInstance(MobEffects.DAMAGE_RESISTANCE, 200, 0));
        living.addEffect(new MobEffectInstance(ModEffect.EFFECTGHOST_FORM.get(), 100, 0, false, true, true));
        serverLevel.sendParticles(ModParticle.CURSED_ALGIZ.get(), living.getX(), living.getY() + 3.0D,
                living.getZ(), 1, 0.0D, 0.0D, 0.0D, 0.0D);
        return true;
    }

    /** 复刻灾变咒魂护腿对投射物和普通攻击的两档闪避概率。 */
    @SubscribeEvent
    public static void onLivingAttack(LivingAttackEvent event) {
        LivingEntity wearer = event.getEntity();
        if (getModifierLevel(wearer.getItemBySlot(EquipmentSlot.LEGS), Tinkers_of_cataclysm.CURSIUM_LEGGINGS_MODIFIER) <= 0) {
            return;
        }

        if (event.getSource().is(DamageTypeTags.IS_PROJECTILE)) {
            if (wearer.getRandom().nextFloat() < 0.15F) {
                event.setCanceled(true);
            }
        } else if (!event.getSource().is(DamageTypeTags.BYPASSES_INVULNERABILITY)
                && wearer.getRandom().nextFloat() < 0.08F) {
            event.setCanceled(true);
        }
    }

    /** 复刻灾变咒魂靴子将摔落距离降低到原来的百分之三十。 */
    @SubscribeEvent
    public static void onLivingFall(LivingFallEvent event) {
        if (getModifierLevel(event.getEntity().getItemBySlot(EquipmentSlot.FEET),
                Tinkers_of_cataclysm.CURSIUM_BOOTS_MODIFIER) > 0) {
            event.setDistance(event.getDistance() * 0.3F);
        }
    }
}
