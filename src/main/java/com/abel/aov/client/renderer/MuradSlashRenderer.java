package com.abel.aov.client.renderer;

import com.abel.aov.entity.MuradSlashEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import software.bernie.geckolib.renderer.GeoEntityRenderer;

public class MuradSlashRenderer extends GeoEntityRenderer<MuradSlashEntity> {

    public MuradSlashRenderer(EntityRendererProvider.Context context) {
        super(context, new MuradSlashModel());
    }

    @Override
    public void render(MuradSlashEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, LightTexture.FULL_BRIGHT);
    }
}
