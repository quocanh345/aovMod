package com.abel.aov.item.armor;

import com.abel.aov.AovMod;
import com.abel.aov.AovSkillConfig;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.minecraft.core.registries.Registries;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;

public class FlorentinoArmorMaterial {

    public static final DeferredRegister<ArmorMaterial> ARMOR_MATERIALS =
            DeferredRegister.create(Registries.ARMOR_MATERIAL, AovMod.MODID);

    public static final DeferredHolder<ArmorMaterial, ArmorMaterial> FLORENTINO =
            ARMOR_MATERIALS.register("florentino", () -> new ArmorMaterial(
                    new EnumMap<>(Map.of(
                            ArmorItem.Type.HELMET,     3,  // 6 → 3
                            ArmorItem.Type.CHESTPLATE, 8,  // 16 → 8
                            ArmorItem.Type.LEGGINGS,   6,  // 12 → 6
                            ArmorItem.Type.BOOTS,      3   // 6 → 3
                    )),
                    20,                          // enchantability
                    SoundEvents.ARMOR_EQUIP_NETHERITE,
                    () -> Ingredient.EMPTY,
                    List.of(new ArmorMaterial.Layer(
                            net.minecraft.resources.ResourceLocation.fromNamespaceAndPath(
                                    AovMod.MODID, "florentino_armor")
                    )),
                    6.0f,   // toughness x2
                    0.2f    // knockback resistance x2
            ));
}