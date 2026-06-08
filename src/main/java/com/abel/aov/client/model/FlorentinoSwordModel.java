package com.abel.aov.client.model;

import com.abel.aov.AovMod;
import com.abel.aov.item.FlorentinoSwordItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;
import net.minecraft.client.renderer.RenderType;

public class FlorentinoSwordModel extends GeoModel<FlorentinoSwordItem>  {

    @Override
    public ResourceLocation getModelResource(FlorentinoSwordItem animatable) {
        // Trỏ đúng đến file .geo.json trong thư mục geo/
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "geo/florentino_sword.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(FlorentinoSwordItem animatable) {
        // Trỏ đúng đến file texture
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "textures/item/florentino_sword.png");
    }

    @Override
    public RenderType getRenderType(FlorentinoSwordItem animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public ResourceLocation getAnimationResource(FlorentinoSwordItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "animations/florentino_sword.animation.json");
    }
}