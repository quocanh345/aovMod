package com.abel.aov.damage;

import com.abel.aov.shop.PassiveHandler;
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
        float damage = applyCrit(baseDamage, stats);

        damage = switch (type) {
            case PHYSICAL -> {
                float dmg = damage + (float) stats.totalPhysicalDamage;
                // Armor penetration
                double effectiveArmor = getEffectiveArmor(attacker, target);
                yield (float)(dmg * 100.0 / (100.0 + effectiveArmor));
            }
            case MAGIC -> applyMagicResist(
                    damage + (float) stats.totalMagicDamage, target);
            case TRUE -> damage;
            case MIXED -> {
                float half = damage / 2f;
                yield applyArmor(half + (float) stats.totalPhysicalDamage / 2, target)
                        + applyMagicResist(half + (float) stats.totalMagicDamage / 2, target);
            }
        };

        // Execute passive
        damage = PassiveHandler.applyExecute(attacker, target, damage);

        return Math.max(damage, 0);
    }

    // Armor penetration
    private static double getEffectiveArmor(ServerPlayer attacker, LivingEntity target) {
        HeroStats stats = HeroStats.get(attacker);
        double armor = 0;
        if (target instanceof ServerPlayer tp) {
            armor = HeroStats.get(tp).totalArmor;
        }
        armor += target.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ARMOR);
        // Giảm armor theo penetration
        armor *= (1.0 - stats.totalArmorPenetration);
        return Math.max(armor, 0);
    }

    // Cập nhật applyLifesteal dùng passive lifesteal
    public static void applyLifesteal(ServerPlayer attacker, float damageDealt) {
        float lifesteal = PassiveHandler.getEffectiveLifesteal(attacker);
        if (lifesteal <= 0) return;
        attacker.heal(damageDealt * lifesteal);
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