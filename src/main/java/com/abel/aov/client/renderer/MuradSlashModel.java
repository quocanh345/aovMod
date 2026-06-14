package com.abel.aov.client.renderer;

import com.abel.aov.AovMod;
import com.abel.aov.entity.MuradSlashEntity;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class MuradSlashModel extends GeoModel<MuradSlashEntity> {

    @Override
    public ResourceLocation getModelResource(MuradSlashEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "geo/murad_slash.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(MuradSlashEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "textures/entity/murad_slash.png");
    }

    @Override
    public ResourceLocation getAnimationResource(MuradSlashEntity entity) {
        return ResourceLocation.fromNamespaceAndPath(AovMod.MODID, "animations/murad_slash.animation.json");
    }

    @Override
    public RenderType getRenderType(MuradSlashEntity entity, ResourceLocation texture) {
        return RenderType.entityTranslucentCull(texture);
    }
}
