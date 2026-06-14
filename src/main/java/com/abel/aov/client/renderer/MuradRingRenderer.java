package com.abel.aov.client.renderer;

import com.abel.aov.entity.MuradRingEntity;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MuradRingRenderer extends GeoEntityRenderer<MuradRingEntity> {

    public MuradRingRenderer(EntityRendererProvider.Context context) {
        super(context, new MuradRingModel());
    }
}
