package com.abel.aov.shop;

import com.abel.aov.AovMod;
import com.abel.aov.stat.StatModifier;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModShopItems {

    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(AovMod.MODID);

    // ── Damage items ──────────────────────────────────────────────────────────
    public static final DeferredItem<ShopItem> IRON_DAGGER =
            ITEMS.register("iron_dagger", () -> new ShopItem(
                    "Iron Dagger",
                    new StatModifier().physicalDamage(15)
            ));

    public static final DeferredItem<ShopItem> MAGIC_STAFF =
            ITEMS.register("magic_staff", () -> new ShopItem(
                    "Magic Staff",
                    new StatModifier().magicDamage(20)
            ));

    // ── Defense items ─────────────────────────────────────────────────────────
    public static final DeferredItem<ShopItem> IRON_SHIELD =
            ITEMS.register("iron_shield", () -> new ShopItem(
                    "Iron Shield",
                    new StatModifier().armor(15).magicResist(10)
            ));

    // ── Crit items ────────────────────────────────────────────────────────────
    public static final DeferredItem<ShopItem> CRIT_EDGE =
            ITEMS.register("crit_edge", () -> new ShopItem(
                    "Crit Edge",
                    new StatModifier().critRate(0.15).critDamage(0.25)
            ));

    // ── Lifesteal items ───────────────────────────────────────────────────────
    public static final DeferredItem<ShopItem> VAMPIRIC_BLADE =
            ITEMS.register("vampiric_blade", () -> new ShopItem(
                    "Vampiric Blade",
                    new StatModifier().physicalDamage(10).lifesteal(0.1)
            ));

    // ── Utility items ─────────────────────────────────────────────────────────
    public static final DeferredItem<ShopItem> SWIFT_BOOTS_ITEM =
            ITEMS.register("swift_boots_item", () -> new ShopItem(
                    "Swift Boots",
                    new StatModifier().movementSpeed(0.05).cooldownReduction(0.05)
            ));
}