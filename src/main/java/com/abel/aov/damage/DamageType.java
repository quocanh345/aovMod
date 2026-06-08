package com.abel.aov.damage;

public enum DamageType {
    PHYSICAL,  // giảm bởi Armor
    MAGIC,     // giảm bởi MagicResist
    TRUE,      // không giảm bởi gì
    MIXED      // 50% Physical + 50% Magic
}