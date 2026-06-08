package com.abel.aov.stat;

import com.abel.aov.shop.PlayerEquipmentData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.EquipmentSlot;

import java.util.ArrayList;
import java.util.List;

public class StatCalculator {

    public static void recalculate(ServerPlayer player) {
        HeroStats stats = HeroStats.get(player);
        stats.reset();

        List<StatModifier> modifiers = collectModifiers(player);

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
            stats.maxHPBonus += mod.maxHPBonus;
            stats.attackSpeedBonus += mod.attackSpeedBonus;
            stats.armorPenetration += mod.armorPenetration;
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
        stats.totalMaxHPBonus = stats.maxHPBonus;
        stats.totalAttackSpeedBonus = Math.min(stats.attackSpeedBonus, 2.0);
        stats.totalArmorPenetration = Math.min(stats.armorPenetration, 0.75);

        // Apply crit combo passive sau khi tính xong base totals
        com.abel.aov.shop.PassiveHandler.applyCritCombo(player);

        // Apply attribute modifiers lên player
        applyToPlayer(player);
    }

    private static List<StatModifier> collectModifiers(ServerPlayer player) {
        List<StatModifier> modifiers = new ArrayList<>();

        // Vanilla equipment
        for (net.minecraft.world.entity.EquipmentSlot slot :
                net.minecraft.world.entity.EquipmentSlot.values()) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.getItem() instanceof StatProvider provider) {
                modifiers.add(provider.getStatModifier());
            }
        }

        // Shop equipment slots
        for (ItemStack stack : PlayerEquipmentData.getSlots(player)) {
            if (!stack.isEmpty() && stack.getItem() instanceof StatProvider provider) {
                modifiers.add(provider.getStatModifier());
            }
        }

        return modifiers;
    }

    // Sau khi recalculate — apply attribute modifiers
    public static void applyToPlayer(ServerPlayer player) {
        HeroStats stats = HeroStats.get(player);

        // Max HP bonus
        var maxHealthAttr = player.getAttribute(
                net.minecraft.world.entity.ai.attributes.Attributes.MAX_HEALTH);
        if (maxHealthAttr != null) {
            maxHealthAttr.removeModifier(
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("aov", "max_hp_bonus"));
            if (stats.totalMaxHPBonus > 0) {
                maxHealthAttr.addTransientModifier(
                        new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("aov", "max_hp_bonus"),
                                stats.totalMaxHPBonus,
                                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_VALUE
                        )
                );
            }
        }

        // Attack speed bonus
        var attackSpeedAttr = player.getAttribute(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_SPEED);
        if (attackSpeedAttr != null) {
            attackSpeedAttr.removeModifier(
                    net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("aov", "attack_speed_bonus"));
            if (stats.totalAttackSpeedBonus > 0) {
                attackSpeedAttr.addTransientModifier(
                        new net.minecraft.world.entity.ai.attributes.AttributeModifier(
                                net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("aov", "attack_speed_bonus"),
                                stats.totalAttackSpeedBonus,
                                net.minecraft.world.entity.ai.attributes.AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL
                        )
                );
            }
        }
    }
}