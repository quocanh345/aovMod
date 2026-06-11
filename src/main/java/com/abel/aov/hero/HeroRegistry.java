package com.abel.aov.hero;

import com.abel.aov.stat.StatModifier;
import net.minecraft.resources.ResourceLocation;

import java.util.HashMap;
import java.util.Map;

public class HeroRegistry {

    private static final Map<String, HeroData> HEROES = new HashMap<>();

    // Đăng ký tất cả hero ở đây
    public static void registerAll() {
        register(new HeroData(
                "florentino",
                "Florentino",
                new StatModifier()
                        .physicalDamage(50)
                        .armor(20)
                        .critRate(0.15)
                        .critDamage(0.3)
                        .lifesteal(0.1)
                        .cooldownReduction(0.1),
                ResourceLocation.fromNamespaceAndPath("aov", "florentino_sword"),
                ResourceLocation.fromNamespaceAndPath("aov", "florentino_helmet"),
                ResourceLocation.fromNamespaceAndPath("aov", "florentino_chestplate"),
                ResourceLocation.fromNamespaceAndPath("aov", "florentino_leggings"),
                ResourceLocation.fromNamespaceAndPath("aov", "florentino_boots")
        ));

        register(new HeroData(
                "murad",
                "Murad",
                new StatModifier()
                        .physicalDamage(30)
                        .armor(10),
                ResourceLocation.fromNamespaceAndPath("aov", "murad_sword"),
                ResourceLocation.fromNamespaceAndPath("aov", "murad_helmet"),
                ResourceLocation.fromNamespaceAndPath("aov", "murad_chestplate"),
                ResourceLocation.fromNamespaceAndPath("aov", "murad_leggings"),
                ResourceLocation.fromNamespaceAndPath("aov", "murad_boots")
        ));
    }

    public static void register(HeroData hero) {
        HEROES.put(hero.heroId, hero);
    }

    public static HeroData get(String heroId) {
        return HEROES.get(heroId);
    }

    public static Map<String, HeroData> getAll() {
        return HEROES;
    }
}