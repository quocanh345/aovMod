package com.abel.aov.shop;

public enum PassiveEffect {
    NONE,
    EXECUTE,           // +50% damage khi target < 50% HP
    CRIT_COMBO,        // +25% crit rate, +40% crit damage
    LIFESTEAL_LOW_HP,  // lifesteal 50% khi HP < 50%
    ARMOR_PEN,         // bỏ qua 30% giáp (đã qua StatModifier)
    SENTINEL,          // debuff attacker khi bị hit
    UNDYING            // bất tử 4 giây khi chết, CD 90s
}