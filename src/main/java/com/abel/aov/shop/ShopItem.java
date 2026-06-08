package com.abel.aov.shop;

import com.abel.aov.stat.StatModifier;
import com.abel.aov.stat.StatProvider;
import net.minecraft.world.item.Item;

import java.util.Map;

public class ShopItem extends Item implements StatProvider {

    private final StatModifier modifier;
    private final String displayName;
    private final String itemDescription;
    private final Map<Item, Integer> cost;
    private final int expCost;
    private final PassiveEffect passive;

    public ShopItem(String displayName, String description,
                    StatModifier modifier,
                    Map<Item, Integer> cost, int expCost,
                    PassiveEffect passive) {
        super(new Item.Properties());
        this.displayName = displayName;
        this.itemDescription = description;
        this.modifier = modifier;
        this.cost = cost;
        this.expCost = expCost;
        this.passive = passive;
    }

    @Override
    public StatModifier getStatModifier() { return modifier; }
    public String getDisplayName() { return displayName; }
    public String getItemDescription() { return itemDescription; }
    public Map<Item, Integer> getCost() { return cost; }
    public int getExpCost() { return expCost; }
    public PassiveEffect getPassive() { return passive; }
}