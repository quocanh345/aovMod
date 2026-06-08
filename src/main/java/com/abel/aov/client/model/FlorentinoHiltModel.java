package com.abel.aov.client.model;

import com.abel.aov.AovMod;
import com.abel.aov.item.FlorentinoHiltItem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FlorentinoHiltModel extends GeoModel<FlorentinoHiltItem>  {

    @Override
    public ResourceLocation getModelResource(FlorentinoHiltItem animatable) {
        // Trỏ đúng đến file .geo.json trong thư mục geo/
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "geo/florentino_hilt.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(FlorentinoHiltItem animatable) {
        // Trỏ đúng đến file texture
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "textures/item/florentino_sword.png");
    }

    @Override
    public RenderType getRenderType(FlorentinoHiltItem animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public ResourceLocation getAnimationResource(FlorentinoHiltItem animatable) {
        return null;
    }
}