package com.abel.aov.client.model;

import com.abel.aov.AovMod;
import com.abel.aov.item.FlorentinoBladeItem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FlorentinoBladeModel extends GeoModel<FlorentinoBladeItem>  {

    @Override
    public ResourceLocation getModelResource(FlorentinoBladeItem animatable) {
        // Trỏ đúng đến file .geo.json trong thư mục geo/
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "geo/florentino_blade.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(FlorentinoBladeItem animatable) {
        // Trỏ đúng đến file texture
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "textures/item/florentino_sword.png");
    }

    @Override
    public RenderType getRenderType(FlorentinoBladeItem animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public ResourceLocation getAnimationResource(FlorentinoBladeItem animatable) {
        return null;
    }
}