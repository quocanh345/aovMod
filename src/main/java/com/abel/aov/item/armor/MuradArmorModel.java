package com.abel.aov.item.armor;

import com.abel.aov.AovMod;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MuradArmorModel extends GeoModel<MuradArmorItem> {

    @Override
    public ResourceLocation getModelResource(MuradArmorItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "geo/murad_armor.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MuradArmorItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "textures/armor/murad_armor.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MuradArmorItem animatable) {
        return null;
    }
}
