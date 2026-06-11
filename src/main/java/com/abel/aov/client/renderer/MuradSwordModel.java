package com.abel.aov.client.renderer;

import com.abel.aov.AovMod;
import com.abel.aov.item.MuradSwordItem;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MuradSwordModel extends GeoModel<MuradSwordItem> {

    @Override
    public ResourceLocation getModelResource(MuradSwordItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "geo/murad_sword.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MuradSwordItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "textures/item/murad_sword.png");
    }

    @Override
    public RenderType getRenderType(MuradSwordItem animatable, ResourceLocation texture) {
        return RenderType.entityCutoutNoCull(texture);
    }

    @Override
    public ResourceLocation getAnimationResource(MuradSwordItem animatable) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "animations/murad_sword.animation.json");
    }
}
