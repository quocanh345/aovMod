package com.abel.aov.item.armor;

import com.abel.aov.AovMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FlorentinoArmorModel extends GeoModel<FlorentinoArmorItem> {

    @Override
    public ResourceLocation getModelResource(FlorentinoArmorItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID,
                "geo/florentino_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(FlorentinoArmorItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID,
                "textures/armor/florentino_armor.png");
    }

    @Override
    public ResourceLocation getAnimationResource(FlorentinoArmorItem animatable) {
        return null;
    }
}