package com.abel.aov.shop;

import com.abel.aov.stat.StatCalculator;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

import java.util.ArrayList;
import java.util.List;

public class PlayerEquipmentData {

    private static final int MAX_SLOTS = 6;
    private static final String NBT_PREFIX = "aov_equip_";

    public static List<ItemStack> getSlots(ServerPlayer player) {
        CompoundTag data = player.getPersistentData();
        List<ItemStack> slots = new ArrayList<>();
        for (int i = 0; i < MAX_SLOTS; i++) {
            String key = NBT_PREFIX + i;
            if (data.contains(key)) {
                ResourceLocation rl = ResourceLocation.tryParse(data.getString(key));
                if (rl != null) {
                    Item item = BuiltInRegistries.ITEM.getOptional(rl).orElse(null);
                    if (item != null && item != net.minecraft.world.item.Items.AIR) {
                        slots.add(new ItemStack(item));
                        continue;
                    }
                }
            }
            slots.add(ItemStack.EMPTY);
        }
        return slots;
    }

    private static void saveSlots(ServerPlayer player, List<ItemStack> slots) {
        CompoundTag data = player.getPersistentData();
        for (int i = 0; i < MAX_SLOTS; i++) {
            String key = NBT_PREFIX + i;
            ItemStack stack = slots.get(i);
            if (stack.isEmpty()) {
                data.remove(key);
            } else {
                data.putString(key, BuiltInRegistries.ITEM.getKey(stack.getItem()).toString());
            }
        }
    }

    public static boolean equip(ServerPlayer player, ItemStack stack) {
        List<ItemStack> slots = getSlots(player);
        for (int i = 0; i < MAX_SLOTS; i++) {
            if (slots.get(i).isEmpty()) {
                slots.set(i, stack.copy());
                saveSlots(player, slots);
                StatCalculator.recalculate(player);
                syncToClient(player);
                return true;
            }
        }
        return false;
    }

    public static ItemStack unequip(ServerPlayer player, int slotIndex) {
        List<ItemStack> slots = getSlots(player);
        if (slotIndex < 0 || slotIndex >= MAX_SLOTS) return ItemStack.EMPTY;
        ItemStack removed = slots.get(slotIndex);
        if (removed.isEmpty()) return ItemStack.EMPTY;
        slots.set(slotIndex, ItemStack.EMPTY);
        saveSlots(player, slots);
        StatCalculator.recalculate(player);
        syncToClient(player);
        return removed;
    }

    public static int usedSlots(ServerPlayer player) {
        return (int) getSlots(player).stream().filter(s -> !s.isEmpty()).count();
    }

    public static void syncToClient(ServerPlayer player) {
        List<String> ids = getSlots(player).stream()
                .map(stack -> stack.isEmpty() ? "" :
                        BuiltInRegistries.ITEM.getKey(stack.getItem()).toString())
                .toList();
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new com.abel.aov.network.SyncEquipmentPacket(ids));
    }
}
