package org.hp.tinkers_of_cataclysm.event;

import com.github.L_Ender.cataclysm.entity.projectile.Laser_Beam_Entity;
import com.github.L_Ender.cataclysm.entity.projectile.Phantom_Arrow_Entity;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.projectile.AbstractArrow;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.server.ServerStoppingEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;
import org.hp.tinkers_of_cataclysm.Tinkers_of_cataclysm;
import slimeknights.tconstruct.library.tools.capability.EntityModifierCapability;
import slimeknights.tconstruct.library.tools.nbt.IToolStackView;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;

/** 处理咒魂弓幽灵箭矢的服务端延迟生成。 */
@Mod.EventBusSubscriber(modid = Tinkers_of_cataclysm.MODID, bus = Mod.EventBusSubscriber.Bus.FORGE)
public final class CursiumBowEvents {
    /** 保存尚未到生成时间的幽灵箭矢，确保原箭提前命中也不会取消后续箭矢。 */
    private static final List<PendingGhostArrow> PENDING_GHOST_ARROWS = new ArrayList<>();

    private CursiumBowEvents() {
    }

    /** 创建一发幽灵箭矢并加入服务端延迟队列。 */
    public static void queueGhostArrow(IToolStackView tool, LivingEntity shooter, Projectile projectile,
                                       AbstractArrow arrow, int delayTicks) {
        queueGhostArrow(tool, shooter, projectile, arrow.getBaseDamage(), delayTicks);
    }

    public static void queueGhostArrow(IToolStackView tool, LivingEntity shooter, Projectile projectile,
                                       double baseDamage, int delayTicks) {
        if (!(projectile.level() instanceof ServerLevel serverLevel)) {
            return;
        }

        Phantom_Arrow_Entity ghostArrow = new Phantom_Arrow_Entity(serverLevel, shooter);
        ghostArrow.setPos(projectile.getX(), projectile.getY(), projectile.getZ());
        ghostArrow.setXRot(projectile.getXRot());
        ghostArrow.setYRot(projectile.getYRot());
        Vec3 movement = projectile.getDeltaMovement();
        if (projectile instanceof Laser_Beam_Entity) {
            movement = movement.lengthSqr() > 1.0E-6D
                    ? movement.normalize().scale(3.0D)
                    : shooter.getViewVector(1.0F).scale(3.0D);
        }
        ghostArrow.setDeltaMovement(movement);
        ghostArrow.setBaseDamage(baseDamage);

        EntityModifierCapability.EntityModifiers modifiers = EntityModifierCapability.getCapability(ghostArrow);
        if (modifiers != null) {
            modifiers.addModifiers(tool.getModifiers());
        }
        PENDING_GHOST_ARROWS.add(new PendingGhostArrow(serverLevel, ghostArrow, Math.max(1, delayTicks)));
    }

    /** 在服务端每刻推进队列，并生成到期的幽灵箭矢。 */
    @SubscribeEvent
    public static void onServerTick(TickEvent.ServerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) {
            return;
        }

        MinecraftServer server = event.getServer();
        Iterator<PendingGhostArrow> iterator = PENDING_GHOST_ARROWS.iterator();
        while (iterator.hasNext()) {
            PendingGhostArrow pending = iterator.next();
            if (pending.level.getServer() != server) {
                continue;
            }

            pending.remainingTicks--;
            if (pending.remainingTicks <= 0) {
                pending.level.addFreshEntity(pending.arrow);
                iterator.remove();
            }
        }
    }

    /** 服务端停止时清理队列，避免保留旧世界和旧实体引用。 */
    @SubscribeEvent
    public static void onServerStopping(ServerStoppingEvent event) {
        PENDING_GHOST_ARROWS.removeIf(pending -> pending.level.getServer() == event.getServer());
    }

    /** 记录一发等待生成的幽灵箭矢及其剩余延迟。 */
    private static final class PendingGhostArrow {
        /** 幽灵箭矢所属的服务端世界。 */
        private final ServerLevel level;
        /** 尚未加入世界的幽灵箭矢实体。 */
        private final Phantom_Arrow_Entity arrow;
        /** 距离生成剩余的服务端刻数。 */
        private int remainingTicks;

        /** 创建一条延迟生成记录。 */
        private PendingGhostArrow(ServerLevel level, Phantom_Arrow_Entity arrow, int remainingTicks) {
            this.level = level;
            this.arrow = arrow;
            this.remainingTicks = remainingTicks;
        }
    }
}
