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

    public static final DeferredItem<ShopItem> ARMOR_OF_AGONY =
            ITEMS.register("armor_of_agony", () -> new ShopItem(
                    "Armor of Agony",
                    "Reflect 15% physical damage taken back to attacker.",
                    new StatModifier().armor(12).maxHPBonus(10),
                    Map.of(Items.COBBLESTONE, 20, Items.DIAMOND_CHESTPLATE, 1),
                    20, PassiveEffect.THORNS
            ));

    public static final DeferredItem<ShopItem> ICY_CLOAK =
            ITEMS.register("icy_cloak", () -> new ShopItem(
                    "Icy Cloak",
                    "Using a skill slows nearby enemies for 5 seconds.",
                    new StatModifier().cooldownReduction(0.10).armor(8).maxHPBonus(6),
                    Map.of(Items.DIAMOND_CHESTPLATE, 1, Items.PACKED_ICE, 30),
                    20, PassiveEffect.ICY_CLOAK
            ));

    public static final DeferredItem<ShopItem> COMPLEX_SWORD =
            ITEMS.register("complex_sword", () -> new ShopItem(
                    "Complex Sword",
                    "After using a skill, next basic attack deals double damage. CD: 4s",
                    new StatModifier().physicalDamage(3).attackSpeedBonus(0.15)
                            .cooldownReduction(0.10).maxHPBonus(4),
                    Map.of(Items.DIAMOND_SWORD, 1, Items.DIAMOND_AXE, 1),
                    20, PassiveEffect.EMPOWERED_ATTACK
            ));

    public static final DeferredItem<ShopItem> SWORD_SHIELD =
            ITEMS.register("sword_shield", () -> new ShopItem(
                    "Sword Shield",
                    "Activate: 40% damage reduction for 4s. Usable while CC'd. CD: 90s",
                    new StatModifier().physicalDamage(5).cooldownReduction(0.10).maxHPBonus(4),
                    Map.of(Items.DIAMOND_SWORD, 1, Items.SHIELD, 1),
                    20, PassiveEffect.ACTIVE_SHIELD
            ));

    public static final DeferredItem<ShopItem> LEGENDARY_SHIELD =
            ITEMS.register("legendary_shield", () -> new ShopItem(
                    "Legendary Shield",
                    "Reduces attack speed of nearby enemies by 30%.",
                    new StatModifier().armor(14).cooldownReduction(0.20),
                    Map.of(Items.SHIELD, 3, Items.GOLD_BLOCK, 3),
                    20, PassiveEffect.LEGENDARY_AURA
            ));

    public static final DeferredItem<ShopItem> MURAMASA_SWORD =
            ITEMS.register("muramasa_sword", () -> new ShopItem(
                    "Muramasa Sword",
                    "Unique – Pierce: +35% armor penetration.",
                    new StatModifier().physicalDamage(3).cooldownReduction(0.10)
                            .maxHPBonus(4).armorPenetration(0.35),
                    Map.of(Items.NETHERITE_SWORD, 1, Items.ANVIL, 1),
                    20, PassiveEffect.NONE
            ));

    public static final DeferredItem<ShopItem> STORM_TWIN_BLADES =
            ITEMS.register("storm_twin_blades", () -> new ShopItem(
                    "Storm Twin Blades",
                    "+35% Attack Speed, +25% Crit Rate, +7% Movement Speed.",
                    new StatModifier().attackSpeedBonus(0.35).critRate(0.25).movementSpeed(0.07),
                    Map.of(Items.DIAMOND_SWORD, 2),
                    18, PassiveEffect.NONE
            ));
}