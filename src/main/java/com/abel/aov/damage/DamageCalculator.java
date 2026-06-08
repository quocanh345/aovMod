package com.abel.aov.damage;

import com.abel.aov.stat.HeroStats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;

import java.util.Random;

public class DamageCalculator {

    private static final Random RANDOM = new Random();

    /**
     * Tính damage cuối cùng sau khi áp dụng stat và resist
     *
     * @param attacker  player tấn công
     * @param target    entity bị tấn công
     * @param baseDamage damage gốc trước khi tính stat
     * @param type      loại damage
     * @return damage thực sự gây ra
     */
    public static float calculate(ServerPlayer attacker, LivingEntity target,
                                  float baseDamage, DamageType type) {
        HeroStats stats = HeroStats.get(attacker);

        // Tính crit
        float damage = applyCrit(baseDamage, stats);

        // Tính theo damage type
        damage = switch (type) {
            case PHYSICAL -> applyArmor(damage + (float) stats.totalPhysicalDamage, target);
            case MAGIC -> applyMagicResist(damage + (float) stats.totalMagicDamage, target);
            case TRUE -> damage; // không giảm
            case MIXED -> {
                float half = damage / 2f;
                yield applyArmor(half + (float) stats.totalPhysicalDamage / 2, target)
                        + applyMagicResist(half + (float) stats.totalMagicDamage / 2, target);
            }
        };

        return Math.max(damage, 0);
    }

    /**
     * Áp dụng lifesteal sau khi gây damage
     */
    public static void applyLifesteal(ServerPlayer attacker, float damageDealt) {
        HeroStats stats = HeroStats.get(attacker);
        if (stats.totalLifesteal <= 0) return;
        float healAmount = damageDealt * (float) stats.totalLifesteal;
        attacker.heal(healAmount);
    }

    /**
     * Công thức giảm damage theo Armor
     * effectiveDamage = rawDamage * 100 / (100 + armor)
     */
    private static float applyArmor(float damage, LivingEntity target) {
        double armor = 0;
        // Nếu target là player có HeroStats thì dùng stat của họ
        if (target instanceof ServerPlayer targetPlayer) {
            armor = HeroStats.get(targetPlayer).totalArmor;
        }
        // Cộng thêm vanilla armor
        armor += target.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        return (float) (damage * 100.0 / (100.0 + armor));
    }

    /**
     * Công thức giảm damage theo MagicResist
     */
    private static float applyMagicResist(float damage, LivingEntity target) {
        double magicResist = 0;
        if (target instanceof ServerPlayer targetPlayer) {
            magicResist = HeroStats.get(targetPlayer).totalMagicResist;
        }
        return (float) (damage * 100.0 / (100.0 + magicResist));
    }

    /**
     * Tính crit
     */
    private static float applyCrit(float damage, HeroStats stats) {
        if (stats.totalCritRate <= 0) return damage;
        if (RANDOM.nextDouble() < stats.totalCritRate) {
            return damage * (float) stats.totalCritDamage;
        }
        return damage;
    }
}