package com.abel.aov.stat;

import net.minecraft.server.level.ServerPlayer;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HeroStats {

    // ── Storage ───────────────────────────────────────────────────────────────
    private static final Map<UUID, HeroStats> PLAYER_STATS = new HashMap<>();

    public static HeroStats get(ServerPlayer player) {
        return PLAYER_STATS.computeIfAbsent(player.getUUID(), k -> new HeroStats());
    }

    public static void remove(ServerPlayer player) {
        PLAYER_STATS.remove(player.getUUID());
    }

    // ── Base Stats ────────────────────────────────────────────────────────────
    // Damage
    public double physicalDamage = 0;
    public double magicDamage = 0;

    // Defense
    public double armor = 0;
    public double magicResist = 0;

    // Crit
    public double critRate = 0;      // 0.0 - 1.0
    public double critDamage = 1.5;  // default 150%

    // Sustain
    public double lifesteal = 0;     // 0.0 - 1.0

    // Utility
    public double attackSpeed = 0;   // bonus attack speed
    public double cooldownReduction = 0; // 0.0 - 0.4 (max 40%)
    public double movementSpeed = 0;

    // ── Calculated Stats (sau khi apply modifiers) ────────────────────────────
    public double totalPhysicalDamage = 0;
    public double totalMagicDamage = 0;
    public double totalArmor = 0;
    public double totalMagicResist = 0;
    public double totalCritRate = 0;
    public double totalCritDamage = 1.5;
    public double totalLifesteal = 0;
    public double totalCooldownReduction = 0;
    public double totalMovementSpeed = 0;
    // Thêm vào HeroStats
    public double maxHPBonus = 0;
    public double attackSpeedBonus = 0;
    public double armorPenetration = 0; // 0.0 - 1.0

    public double totalMaxHPBonus = 0;
    public double totalAttackSpeedBonus = 0;
    public double totalArmorPenetration = 0;

    // ── Reset ─────────────────────────────────────────────────────────────────
    public void reset() {
        physicalDamage = 0;
        magicDamage = 0;
        armor = 0;
        magicResist = 0;
        critRate = 0;
        critDamage = 1.5;
        lifesteal = 0;
        attackSpeed = 0;
        cooldownReduction = 0;
        movementSpeed = 0;
        maxHPBonus = 0;
        attackSpeedBonus = 0;
        armorPenetration = 0;
    }
}