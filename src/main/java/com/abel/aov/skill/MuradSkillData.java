package com.abel.aov.skill;

import com.abel.aov.AovSkillConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.UUID;

public class MuradSkillData {

    // 0 = idle, 1 = sau lần 1, 2 = sau lần 2
    private static final Map<UUID, Integer> phase = new HashMap<>();
    private static final Map<UUID, Integer> windowTicks = new HashMap<>();
    private static final Map<UUID, Vec3> shadowPos = new HashMap<>();
    private static final Set<UUID> pendingPhase3 = new HashSet<>();

    public static int getPhase(ServerPlayer player) {
        return phase.getOrDefault(player.getUUID(), 0);
    }

    public static Vec3 getShadowPos(ServerPlayer player) {
        return shadowPos.get(player.getUUID());
    }

    public static void setPhase(ServerPlayer player, int p) {
        phase.put(player.getUUID(), p);
    }

    public static void setShadowPos(ServerPlayer player, Vec3 pos) {
        shadowPos.put(player.getUUID(), pos);
    }

    public static int getWindowTicks(ServerPlayer player) {
        return windowTicks.getOrDefault(player.getUUID(), 0);
    }

    public static void setWindow(ServerPlayer player, int ticks) {
        windowTicks.put(player.getUUID(), ticks);
    }

    public static void setPendingPhase3(ServerPlayer player) {
        pendingPhase3.add(player.getUUID());
    }

    public static boolean hasPendingPhase3(ServerPlayer player) {
        return pendingPhase3.contains(player.getUUID());
    }

    public static void clearPendingPhase3(ServerPlayer player) {
        pendingPhase3.remove(player.getUUID());
    }

    public static void reset(ServerPlayer player) {
        phase.put(player.getUUID(), 0);
        windowTicks.remove(player.getUUID());
        shadowPos.remove(player.getUUID());
    }

    // Gọi mỗi tick từ AovEventHandler.onPlayerTick
    public static void tick(ServerPlayer player) {
        int p = getPhase(player);
        if (p == 0) return;

        int w = windowTicks.getOrDefault(player.getUUID(), 0);
        if (w <= 1) {
            // Hết window — reset state + tính cooldown
            reset(player);
            PlayerSkillData.setCooldown(player, 10,
                    AovSkillConfig.CONFIG.muradCooldownTicks.get());
        } else {
            windowTicks.put(player.getUUID(), w - 1);
        }
    }
}
