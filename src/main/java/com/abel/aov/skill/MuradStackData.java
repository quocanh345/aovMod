package com.abel.aov.skill;

import com.abel.aov.AovSkillConfig;
import net.minecraft.server.level.ServerPlayer;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class MuradStackData {

    private static final Map<UUID, Integer> stacks = new HashMap<>();
    private static final Map<UUID, Integer> idleTimer = new HashMap<>();
    private static final Map<UUID, Integer> unlockWindow = new HashMap<>();

    public static void addStack(ServerPlayer player) {
        UUID id = player.getUUID();
        int required = AovSkillConfig.CONFIG.muradSkill3StacksRequired.get();
        int current = stacks.getOrDefault(id, 0) + 1;
        if (current >= required) {
            stacks.put(id, 0);
            idleTimer.remove(id);
            // Each 4 stacks extends the unlock window — windows stack/refresh
            int addTicks = AovSkillConfig.CONFIG.muradSkill3UnlockTicks.get();
            unlockWindow.put(id, unlockWindow.getOrDefault(id, 0) + addTicks);
        } else {
            stacks.put(id, current);
            idleTimer.put(id, 0);
        }
    }

    public static boolean isSkill3Unlocked(ServerPlayer player) {
        return unlockWindow.getOrDefault(player.getUUID(), 0) > 0;
    }

    public static int getStacks(ServerPlayer player) {
        return stacks.getOrDefault(player.getUUID(), 0);
    }

    public static int getUnlockWindowTicks(ServerPlayer player) {
        return unlockWindow.getOrDefault(player.getUUID(), 0);
    }

    public static void consumeUnlock(ServerPlayer player) {
        UUID id = player.getUUID();
        unlockWindow.remove(id);
        stacks.put(id, 0);
    }

    public static void tick(ServerPlayer player) {
        UUID id = player.getUUID();

        // Tick unlock window (independent of idle timer)
        int unlock = unlockWindow.getOrDefault(id, 0);
        if (unlock > 0) {
            if (unlock <= 1) unlockWindow.remove(id);
            else unlockWindow.put(id, unlock - 1);
        }

        // Tick idle timer — stacks expire if player stops attacking
        int stackCount = stacks.getOrDefault(id, 0);
        if (stackCount <= 0) {
            idleTimer.remove(id);
            return;
        }
        int idle = idleTimer.getOrDefault(id, 0) + 1;
        if (idle >= AovSkillConfig.CONFIG.muradSkill3IdleResetTicks.get()) {
            stacks.remove(id);
            idleTimer.remove(id);
        } else {
            idleTimer.put(id, idle);
        }
    }
}
