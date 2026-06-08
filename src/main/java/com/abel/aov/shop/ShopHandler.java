package com.abel.aov.shop;

import com.abel.aov.network.ShopActionPacket;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.Map;

public class ShopHandler {

    public static void handle(ServerPlayer player, ShopActionPacket packet) {
        switch (packet.action()) {
            case "buy" -> handleBuy(player, packet.itemId());
            case "sell" -> handleSell(player, packet.slotIndex());
            case "unequip" -> handleUnequip(player, packet.slotIndex());
        }
    }

    private static void handleBuy(ServerPlayer player, String itemId) {
        Item item = BuiltInRegistries.ITEM.get(
                ResourceLocation.parse(itemId));
        if (!(item instanceof ShopItem shopItem)) return;

        // Kiểm tra đủ nguyên liệu
        if (!hasEnoughMaterials(player, shopItem)) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                            "§cNot enough materials!"), true);
            return;
        }

        // Kiểm tra đủ exp
        if (player.experienceLevel < shopItem.getExpCost()) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                            "§cNot enough experience!"), true);
            return;
        }

        // Kiểm tra còn slot trống
        if (PlayerEquipmentData.usedSlots(player) >= 6) {
            player.displayClientMessage(
                    net.minecraft.network.chat.Component.literal(
                            "§cEquipment slots full!"), true);
            return;
        }

        // Trừ nguyên liệu
        consumeMaterials(player, shopItem);
        player.giveExperienceLevels(-shopItem.getExpCost());

        // Equip
        PlayerEquipmentData.equip(player, new ItemStack(item));
        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal(
                        "§aEquipped: §e" + shopItem.getDisplayName()), true);
    }

    private static void handleSell(ServerPlayer player, int slotIndex) {
        ItemStack removed = PlayerEquipmentData.unequip(player, slotIndex);
        if (removed.isEmpty()) return;
        if (!(removed.getItem() instanceof ShopItem shopItem)) return;

        // Trả lại 1/2 nguyên liệu
        for (Map.Entry<Item, Integer> entry : shopItem.getCost().entrySet()) {
            int refund = Math.max(1, entry.getValue() / 2);
            player.addItem(new ItemStack(entry.getKey(), refund));
        }

        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal(
                        "§aSold: §e" + shopItem.getDisplayName()), true);
    }

    private static void handleUnequip(ServerPlayer player, int slotIndex) {
        ItemStack removed = PlayerEquipmentData.unequip(player, slotIndex);
        if (removed.isEmpty()) return;

        // Trả item về inventory
        player.addItem(removed);
        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal(
                        "§aUnequipped item"), true);
    }

    private static boolean hasEnoughMaterials(ServerPlayer player, ShopItem item) {
        for (Map.Entry<Item, Integer> entry : item.getCost().entrySet()) {
            int count = 0;
            for (ItemStack stack : player.getInventory().items) {
                if (stack.getItem() == entry.getKey()) {
                    count += stack.getCount();
                }
            }
            if (count < entry.getValue()) return false;
        }
        return true;
    }

    private static void consumeMaterials(ServerPlayer player, ShopItem item) {
        for (Map.Entry<Item, Integer> entry : item.getCost().entrySet()) {
            int remaining = entry.getValue();
            for (ItemStack stack : player.getInventory().items) {
                if (stack.getItem() == entry.getKey() && remaining > 0) {
                    int take = Math.min(stack.getCount(), remaining);
                    stack.shrink(take);
                    remaining -= take;
                }
            }
        }
    }
}