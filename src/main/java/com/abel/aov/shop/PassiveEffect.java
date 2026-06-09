package com.abel.aov.shop;

public enum PassiveEffect {
    NONE,
    EXECUTE,           // +50% damage khi target < 50% HP
    CRIT_COMBO,        // +25% crit rate, +40% crit damage
    LIFESTEAL_LOW_HP,  // lifesteal 50% khi HP < 50%
    ARMOR_PEN,         // bỏ qua 30% giáp (đã qua StatModifier)
    SENTINEL,          // debuff attacker khi bị hit
    UNDYING,          // bất tử 4 giây khi chết, CD 90s
    THORNS,           // Armor of agony — phản 15% damage vật lý
    ICY_CLOAK,        // Icy cloak — làm chậm khi ra chiêu
    EMPOWERED_ATTACK, // Complex sword — đòn tiếp theo x2 sau chiêu
    ACTIVE_SHIELD,    // Sword shield — giảm 40% damage 4s, keybind riêng
    LEGENDARY_AURA,   // Legendary shield — giảm atk speed địch lân cận
    MURAMASA,         // Muramasa — +35% xuyên giáp (qua StatModifier)
// Storm Twin Blades không cần passive — chỉ stats
}