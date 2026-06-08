package com.abel.aov.stat;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.ArrayList;
import java.util.List;

public class StatCalculator {

    public static void recalculate(ServerPlayer player) {
        HeroStats stats = HeroStats.get(player);
        stats.reset();

        // Thu thập modifiers từ tất cả equipment
        List<StatModifier> modifiers = collectModifiers(player);

        // Cộng tất cả modifiers vào stats
        for (StatModifier mod : modifiers) {
            stats.physicalDamage += mod.physicalDamage;
            stats.magicDamage += mod.magicDamage;
            stats.armor += mod.armor;
            stats.magicResist += mod.magicResist;
            stats.critRate += mod.critRate;
            stats.critDamage += mod.critDamage;
            stats.lifesteal += mod.lifesteal;
            stats.cooldownReduction += mod.cooldownReduction;
            stats.movementSpeed += mod.movementSpeed;
        }

        // Giới hạn các chỉ số
        stats.totalCritRate = Math.min(stats.critRate, 1.0);
        stats.totalCritDamage = Math.max(stats.critDamage, 1.5);
        stats.totalCooldownReduction = Math.min(stats.cooldownReduction, 0.4);
        stats.totalLifesteal = Math.min(stats.lifesteal, 0.5);
        stats.totalArmor = Math.max(stats.armor, 0);
        stats.totalMagicResist = Math.max(stats.magicResist, 0);
        stats.totalPhysicalDamage = Math.max(stats.physicalDamage, 0);
        stats.totalMagicDamage = Math.max(stats.magicDamage, 0);
        stats.totalMovementSpeed = stats.movementSpeed;
    }

    private static List<StatModifier> collectModifiers(ServerPlayer player) {
        List<StatModifier> modifiers = new ArrayList<>();

        // Kiểm tra từng slot equipment
        for (EquipmentSlot slot : EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.getItem() instanceof StatProvider provider) {
                modifiers.add(provider.getStatModifier());
            }
        }

        return modifiers;
    }
}