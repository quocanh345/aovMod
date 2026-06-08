package com.abel.aov.client.model;

import com.abel.aov.AovMod;
import com.abel.aov.item.FlorentinoSphreItem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class FlorentinoSphreModel extends GeoModel<FlorentinoSphreItem>  {

    @Override
    public ResourceLocation getModelResource(FlorentinoSphreItem animatable) {
        // Trỏ đúng đến file .geo.json trong thư mục geo/
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "geo/florentino_sphre.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(FlorentinoSphreItem animatable) {
        // Trỏ đúng đến file texture
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "textures/item/florentino_sword.png");
    }

    @Override
    public RenderType getRenderType(FlorentinoSphreItem animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public ResourceLocation getAnimationResource(FlorentinoSphreItem animatable) {
        return null;
    }
}