package com.abel.aov.shop;

import com.abel.aov.stat.StatCalculator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.UUID;

public class PlayerEquipmentData {

    private static final Map<UUID, List<ItemStack>> equipmentSlots = new HashMap<>();
    private static final int MAX_SLOTS = 6;

    public static List<ItemStack> getSlots(ServerPlayer player) {
        return equipmentSlots.computeIfAbsent(player.getUUID(), k -> {
            List<ItemStack> slots = new ArrayList<>();
            for (int i = 0; i < MAX_SLOTS; i++) slots.add(ItemStack.EMPTY);
            return slots;
        });
    }

    // Equip item vào slot trống đầu tiên
    public static boolean equip(ServerPlayer player, ItemStack stack) {
        List<ItemStack> slots = getSlots(player);
        for (int i = 0; i < MAX_SLOTS; i++) {
            if (slots.get(i).isEmpty()) {
                slots.set(i, stack.copy());
                StatCalculator.recalculate(player);
                return true;
            }
        }
        return false; // full
    }

    // Tháo item ở slot index
    public static ItemStack unequip(ServerPlayer player, int slotIndex) {
        List<ItemStack> slots = getSlots(player);
        if (slotIndex < 0 || slotIndex >= MAX_SLOTS) return ItemStack.EMPTY;
        ItemStack removed = slots.get(slotIndex);
        slots.set(slotIndex, ItemStack.EMPTY);
        StatCalculator.recalculate(player);
        return removed;
    }

    // Đếm số slot đang dùng
    public static int usedSlots(ServerPlayer player) {
        return (int) getSlots(player).stream()
                .filter(s -> !s.isEmpty()).count();
    }
}