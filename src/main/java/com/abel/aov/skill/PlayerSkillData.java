package com.abel.aov.skill;

import com.abel.aov.AovSkillConfig;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PlayerSkillData {

    // ── Enhanced state ──────────────────────────────
    private static final Map<UUID, Boolean> enhancedState = new HashMap<>();

    private static final Map<UUID, Boolean> nextAttackMoving = new HashMap<>();

    private static final java.util.Set<UUID> frozenPlayers = new java.util.HashSet<>();
    private static final Map<UUID, net.minecraft.world.phys.Vec3> frozenPositions = new HashMap<>();

    public static void setNextAttackMoving(ServerPlayer player, boolean isMoving) {
        nextAttackMoving.put(player.getUUID(), isMoving);
    }

    public static boolean getNextAttackMoving(ServerPlayer player) {
        return nextAttackMoving.getOrDefault(player.getUUID(), false);
    }

    public static void grantEnhancedState(ServerPlayer player) {
        enhancedState.put(player.getUUID(), true);

        player.addEffect(new MobEffectInstance(
                MobEffects.GLOWING,
                200,
                0,
                false,
                false
        ));
    }

    public static boolean isEnhanced(ServerPlayer player) {
        return enhancedState.getOrDefault(player.getUUID(), false);
    }

    public static void clearEnhancedState(ServerPlayer player) {
        enhancedState.remove(player.getUUID());
        // Xóa glowing
        player.removeEffect(net.minecraft.world.effect.MobEffects.GLOWING);
    }

    // ── Super Enhanced state ─────────────────────────
    private static final Map<UUID, Integer> superEnhancedTicks = new HashMap<>();

    public static void grantSuperEnhanced(ServerPlayer player) {
        superEnhancedTicks.put(player.getUUID(),
                AovSkillConfig.CONFIG.skill3SuperEnhancedDurationTicks.get());

        // Xóa tất cả effect bất lợi hiện có
        java.util.List<net.minecraft.core.Holder<net.minecraft.world.effect.MobEffect>> toRemove =
                player.getActiveEffects().stream()
                        .filter(e -> !e.getEffect().value().isBeneficial())
                        .map(e -> e.getEffect())
                        .toList();

        toRemove.forEach(player::removeEffect);
    }

    public static boolean isSuperEnhanced(ServerPlayer player) {
        return superEnhancedTicks.getOrDefault(player.getUUID(), 0) > 0;
    }

    public static void extendSuperEnhanced(ServerPlayer player) {
        if (!isSuperEnhanced(player)) return;
        int current = superEnhancedTicks.getOrDefault(player.getUUID(), 0);
        superEnhancedTicks.put(player.getUUID(),
                current + AovSkillConfig.CONFIG.skill3OrbExtendTicks.get());
    }

    public static void tickSuperEnhanced(ServerPlayer player) {
        if (!isSuperEnhanced(player)) return;
        int current = superEnhancedTicks.get(player.getUUID());
        if (current <= 1) {
            superEnhancedTicks.remove(player.getUUID());
            // Xóa effects khi hết
            player.removeEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
        } else {
            superEnhancedTicks.put(player.getUUID(), current - 1);
        }
    }

    // ── Cooldown ─────────────────────────────────────
    private static final Map<UUID, Map<Integer, Integer>> cooldowns = new HashMap<>();

    public static void setCooldown(ServerPlayer player, int skillId, int ticks) {
        double cdr = Math.min(com.abel.aov.stat.HeroStats.get(player).totalCooldownReduction, 0.4);
        int reduced = (int) Math.round(ticks * (1.0 - cdr));
        cooldowns
                .computeIfAbsent(player.getUUID(), k -> new HashMap<>())
                .put(skillId, Math.max(0, reduced));
    }

    public static int getCooldown(ServerPlayer player, int skillId) {
        Map<Integer, Integer> map = cooldowns.get(player.getUUID());
        if (map == null) return 0;
        return map.getOrDefault(skillId, 0);
    }

    public static boolean isOnCooldown(ServerPlayer player, int skillId) {
        return getCooldown(player, skillId) > 0;
    }

    public static void tickCooldowns(ServerPlayer player) {
        Map<Integer, Integer> map = cooldowns.get(player.getUUID());
        if (map == null) return;
        map.replaceAll((skillId, ticks) -> Math.max(0, ticks - 1));
    }

    public static void reduceCooldown(ServerPlayer player, int skillId, int reduceByTicks) {
        int current = getCooldown(player, skillId);
        setCooldown(player, skillId, Math.max(0, current - reduceByTicks));
    }

    public static boolean isFrozen(ServerPlayer player) {
        return frozenPlayers.contains(player.getUUID());
    }

    public static net.minecraft.world.phys.Vec3 getFrozenPosition(ServerPlayer player) {
        return frozenPositions.get(player.getUUID());
    }

    public static void freezePlayer(ServerPlayer player) {
        if (frozenPlayers.contains(player.getUUID())) return;
        frozenPlayers.add(player.getUUID());
        frozenPositions.put(player.getUUID(), player.position());
    }

    public static void unfreezePlayer(ServerPlayer player) {
        frozenPlayers.remove(player.getUUID());
        frozenPositions.remove(player.getUUID());
    }

    public static int getSuperEnhancedTicks(ServerPlayer player) {
        return superEnhancedTicks.getOrDefault(player.getUUID(), 0);
    }
}