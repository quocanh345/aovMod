package com.abel.aov.skill;

import com.abel.aov.network.SyncLockTargetPacket;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

public class LockTargetData {

    private static final Map<UUID, UUID> lockedTargets = new HashMap<>();

    public static void setTarget(ServerPlayer player, UUID targetUUID) {
        lockedTargets.put(player.getUUID(), targetUUID);
        PacketDistributor.sendToPlayer(player,
                new SyncLockTargetPacket(Optional.of(targetUUID)));
    }

    public static void clearTarget(ServerPlayer player) {
        lockedTargets.remove(player.getUUID());
        PacketDistributor.sendToPlayer(player,
                new SyncLockTargetPacket(Optional.empty()));
    }

    public static boolean hasTarget(ServerPlayer player) {
        return lockedTargets.containsKey(player.getUUID());
    }

    public static Optional<UUID> getTargetUUID(ServerPlayer player) {
        return Optional.ofNullable(lockedTargets.get(player.getUUID()));
    }

    public static Optional<LivingEntity> getTarget(ServerPlayer player) {
        return getTargetUUID(player).flatMap(uuid -> {
            net.minecraft.world.entity.Entity entity = player.serverLevel().getEntity(uuid);
            if (entity instanceof LivingEntity living && living.isAlive()) {
                // Unlock nếu xa hơn 50 block
                if (player.distanceTo(living) > 50.0) {
                    clearTarget(player);
                    relockNearest(player);
                    return Optional.empty();
                }
                return Optional.of(living);
            }
            // Target chết → relock
            clearTarget(player);
            relockNearest(player);
            return Optional.empty();
        });
    }

    public static void relockNearest(ServerPlayer player) {
        LivingEntity nearest = player.level().getEntitiesOfClass(
                        LivingEntity.class,
                        player.getBoundingBox().inflate(10.0),
                        e -> e != player && e.isAlive()
                                && !(e instanceof ServerPlayer)
                ).stream()
                .min(java.util.Comparator.comparingDouble(e -> e.distanceTo(player)))
                .orElse(null);

        if (nearest != null) {
            setTarget(player, nearest.getUUID());
        }
    }
}