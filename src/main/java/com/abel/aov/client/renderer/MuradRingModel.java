package com.abel.aov.client.renderer;

import com.abel.aov.AovMod;
import com.abel.aov.entity.MuradRingEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MuradRingModel extends GeoModel<MuradRingEntity> {

    @Override
    public ResourceLocation getModelResource(MuradRingEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "geo/murad_ring.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MuradRingEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "textures/entity/murad_ring.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MuradRingEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "animations/murad_ring.animation.json");
    }

    @Override
    public RenderType getRenderType(MuradRingEntity entity, ResourceLocation texture) {
        return RenderType.entityTranslucentCull(texture);
    }
}
