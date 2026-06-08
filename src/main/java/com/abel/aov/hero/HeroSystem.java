package com.abel.aov.hero;

import com.abel.aov.stat.HeroStats;
import com.abel.aov.stat.StatCalculator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class HeroSystem {

    // Hero đang active per player
    private static final Map<UUID, String> activeHeroes = new HashMap<>();

    public static void checkAndActivate(ServerPlayer player) {
        String currentHero = activeHeroes.get(player.getUUID());
        String detectedHero = detectHero(player);

        if (detectedHero == null) {
            // Không mặc full set nào → deactivate
            if (currentHero != null) {
                deactivate(player);
            }
            return;
        }

        if (!detectedHero.equals(currentHero)) {
            // Đổi hero
            if (currentHero != null) deactivate(player);
            activate(player, detectedHero);
        }
    }

    private static String detectHero(ServerPlayer player) {
        for (HeroData hero : HeroRegistry.getAll().values()) {
            if (isWearingFullSet(player, hero)) {
                return hero.heroId;
            }
        }
        return null;
    }

    private static boolean isWearingFullSet(ServerPlayer player, HeroData hero) {
        return matchesItem(player.getItemBySlot(EquipmentSlot.MAINHAND), hero.weaponId)
                && matchesItem(player.getItemBySlot(EquipmentSlot.HEAD), hero.helmetId)
                && matchesItem(player.getItemBySlot(EquipmentSlot.CHEST), hero.chestplateId)
                && matchesItem(player.getItemBySlot(EquipmentSlot.LEGS), hero.leggingsId)
                && matchesItem(player.getItemBySlot(EquipmentSlot.FEET), hero.bootsId);
    }

    private static boolean matchesItem(ItemStack stack, ResourceLocation id) {
        if (stack.isEmpty()) return false;
        ResourceLocation itemId = BuiltInRegistries.ITEM.getKey(stack.getItem());
        return itemId.equals(id);
    }

    private static void activate(ServerPlayer player, String heroId) {
        activeHeroes.put(player.getUUID(), heroId);
        HeroData hero = HeroRegistry.get(heroId);

        // Apply base stats của hero
        HeroStats stats = HeroStats.get(player);
        stats.physicalDamage += hero.baseStats.physicalDamage;
        stats.magicDamage += hero.baseStats.magicDamage;
        stats.armor += hero.baseStats.armor;
        stats.magicResist += hero.baseStats.magicResist;
        stats.critRate += hero.baseStats.critRate;
        stats.critDamage += hero.baseStats.critDamage;
        stats.lifesteal += hero.baseStats.lifesteal;
        stats.cooldownReduction += hero.baseStats.cooldownReduction;
        stats.movementSpeed += hero.baseStats.movementSpeed;

        StatCalculator.recalculate(player);

        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal(
                        "§6[AoV] §fActivated hero: §e" + hero.heroName),
                true
        );
    }

    private static void deactivate(ServerPlayer player) {
        activeHeroes.remove(player.getUUID());
        StatCalculator.recalculate(player);

        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal(
                        "§6[AoV] §fHero deactivated"),
                true
        );
    }

    public static String getActiveHero(ServerPlayer player) {
        return activeHeroes.get(player.getUUID());
    }

    public static boolean hasActiveHero(ServerPlayer player) {
        return activeHeroes.containsKey(player.getUUID());
    }
}