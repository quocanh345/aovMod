package com.abel.aov.shop;

import com.abel.aov.stat.StatModifier;
import com.abel.aov.stat.StatProvider;
import net.minecraft.world.item.Item;

public class ShopItem extends Item implements StatProvider {

    private final StatModifier modifier;
    private final String itemName;

    public ShopItem(String itemName, StatModifier modifier) {
        super(new Item.Properties());
        this.itemName = itemName;
        this.modifier = modifier;
    }

    @Override
    public StatModifier getStatModifier() {
        return modifier;
    }
}