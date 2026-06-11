package com.abel.aov.item.armor;

import com.abel.aov.AovMod;
import net.minecraft.core.registries.Registries;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class MuradArmorMaterial {

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, AovMod.MODID);

    // Defense values match iron armor: helmet 2, chest 6, legs 5, boots 2
    // toughness 0, KBR 0 — sát thủ không cần tank
    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> MURAD =
            ARMOR_MATERIALS.register("murad", () -> new ArmorMaterial(
                    new EnumMap<>(Map.of(
                            ArmorItem.Type.HELMET,     2,
                            ArmorItem.Type.CHESTPLATE, 6,
                            ArmorItem.Type.LEGGINGS,   5,
                            ArmorItem.Type.BOOTS,      2
                    )),
                    15,
                    SoundEvents.ARMOR_EQUIP_IRON,
                    () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(
                            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                    AovMod.MODID, "murad_armor")
                    )),
                    0.0f,
                    0.0f
            ));
}
