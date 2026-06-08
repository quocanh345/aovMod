package com.abel.aov.shop;

import com.abel.aov.AovMod;
import com.abel.aov.stat.StatModifier;
import net.minecraft.world.item.Items;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.Map;

public class ModShopItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(AovMod.MODID);

    public static final DeferredItem<ShopItem> NANH_FENRIR =
            ITEMS.register("nanh_fenrir", () -> new ShopItem(
                    "Nanh Fenrir",
                    "+50% damage on targets below 50% HP",
                    new StatModifier().physicalDamage(8).cooldownReduction(0.05),
                    Map.of(Items.BLAZE_ROD, 2, Items.NETHERITE_INGOT, 5),
                    30,
                    PassiveEffect.EXECUTE
            ));

    public static final DeferredItem<ShopItem> GOD_SWORD =
            ITEMS.register("god_sword", () -> new ShopItem(
                    "God Sword",
                    "+25% Crit Rate, +40% Crit Damage",
                    new StatModifier().physicalDamage(5),
                    Map.of(Items.IRON_BLOCK, 5),
                    20,
                    PassiveEffect.CRIT_COMBO
            ));

    public static final DeferredItem<ShopItem> THE_DEATH_SCYTHE =
            ITEMS.register("the_death_scythe", () -> new ShopItem(
                    "The Death Scythe",
                    "Undying: Survive fatal damage once. CD: 90s",
                    new StatModifier().physicalDamage(4).attackSpeedBonus(0.15).maxHPBonus(4),
                    Map.of(Items.NETHERITE_INGOT, 2, Items.IRON_INGOT, 3),
                    20,
                    PassiveEffect.UNDYING
            ));

    public static final DeferredItem<ShopItem> LOVING_LONGINUS =
            ITEMS.register("loving_longinus", () -> new ShopItem(
                    "Loving Longinus",
                    "Ignore 30% of target's armor",
                    new StatModifier().physicalDamage(4).cooldownReduction(0.15).maxHPBonus(4)
                            .armorPenetration(0.3),
                    Map.of(Items.IRON_BLOCK, 3, Items.STICK, 5),
                    20,
                    PassiveEffect.NONE
            ));

    public static final DeferredItem<ShopItem> LOST_SHIELD =
            ITEMS.register("lost_shield", () -> new ShopItem(
                    "Lost Shield",
                    "Sentinel: Debuff attackers on hit",
                    new StatModifier().armor(10).maxHPBonus(10),
                    Map.of(Items.SHIELD, 3, Items.DIAMOND_BLOCK, 3),
                    20,
                    PassiveEffect.SENTINEL
            ));

    public static final DeferredItem<ShopItem> DEMON_SWORD =
            ITEMS.register("demon_sword", () -> new ShopItem(
                    "Demon Sword",
                    "Lifesteal doubles when HP below 50%",
                    new StatModifier().physicalDamage(5).lifesteal(0.25).maxHPBonus(4),
                    Map.of(Items.REDSTONE_BLOCK, 10),
                    18,
                    PassiveEffect.LIFESTEAL_LOW_HP
            ));
}