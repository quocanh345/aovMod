package com.abel.aov.client.renderer;

import com.abel.aov.entity.FlorentinoProjEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class FlorentinoProjRenderer extends EntityRenderer<FlorentinoProjEntity> {

    private static final ResourceLocation TEXTURE =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/entity/florentino_proj.png");

    public FlorentinoProjRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(FlorentinoProjEntity entity, float entityYaw, float partialTick,
                       PoseStack poseStack, MultiBufferSource bufferSource, int packedLight) {
        poseStack.pushPose();
        poseStack.scale(0.2f, 0.2f, 0.2f);

        PoseStack.Pose pose = poseStack.last();
        Matrix4f matrix = pose.pose();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.entitySolid(TEXTURE));

        renderCube(consumer, matrix, pose, packedLight);

        poseStack.popPose();
        super.render(entity, entityYaw, partialTick, poseStack, bufferSource, packedLight);
    }

    private void renderCube(VertexConsumer consumer, Matrix4f matrix,
                            PoseStack.Pose pose, int packedLight) {
        float s = 0.5f;

        // South
        vertex(consumer, matrix, pose, -s, -s,  s, 0, 1,  0,  0,  1, packedLight);
        vertex(consumer, matrix, pose,  s, -s,  s, 1, 1,  0,  0,  1, packedLight);
        vertex(consumer, matrix, pose,  s,  s,  s, 1, 0,  0,  0,  1, packedLight);
        vertex(consumer, matrix, pose, -s,  s,  s, 0, 0,  0,  0,  1, packedLight);
        // North
        vertex(consumer, matrix, pose,  s, -s, -s, 0, 1,  0,  0, -1, packedLight);
        vertex(consumer, matrix, pose, -s, -s, -s, 1, 1,  0,  0, -1, packedLight);
        vertex(consumer, matrix, pose, -s,  s, -s, 1, 0,  0,  0, -1, packedLight);
        vertex(consumer, matrix, pose,  s,  s, -s, 0, 0,  0,  0, -1, packedLight);
        // Up
        vertex(consumer, matrix, pose, -s,  s,  s, 0, 1,  0,  1,  0, packedLight);
        vertex(consumer, matrix, pose,  s,  s,  s, 1, 1,  0,  1,  0, packedLight);
        vertex(consumer, matrix, pose,  s,  s, -s, 1, 0,  0,  1,  0, packedLight);
        vertex(consumer, matrix, pose, -s,  s, -s, 0, 0,  0,  1,  0, packedLight);
        // Down
        vertex(consumer, matrix, pose, -s, -s, -s, 0, 1,  0, -1,  0, packedLight);
        vertex(consumer, matrix, pose,  s, -s, -s, 1, 1,  0, -1,  0, packedLight);
        vertex(consumer, matrix, pose,  s, -s,  s, 1, 0,  0, -1,  0, packedLight);
        vertex(consumer, matrix, pose, -s, -s,  s, 0, 0,  0, -1,  0, packedLight);
        // East
        vertex(consumer, matrix, pose,  s, -s,  s, 0, 1,  1,  0,  0, packedLight);
        vertex(consumer, matrix, pose,  s, -s, -s, 1, 1,  1,  0,  0, packedLight);
        vertex(consumer, matrix, pose,  s,  s, -s, 1, 0,  1,  0,  0, packedLight);
        vertex(consumer, matrix, pose,  s,  s,  s, 0, 0,  1,  0,  0, packedLight);
        // West
        vertex(consumer, matrix, pose, -s, -s, -s, 0, 1, -1,  0,  0, packedLight);
        vertex(consumer, matrix, pose, -s, -s,  s, 1, 1, -1,  0,  0, packedLight);
        vertex(consumer, matrix, pose, -s,  s,  s, 1, 0, -1,  0,  0, packedLight);
        vertex(consumer, matrix, pose, -s,  s, -s, 0, 0, -1,  0,  0, packedLight);
    }

    private void vertex(VertexConsumer consumer, Matrix4f matrix, PoseStack.Pose pose,
                        float x, float y, float z, float u, float v,
                        float nx, float ny, float nz, int packedLight) {
        consumer.addVertex(matrix, x, y, z)
                .setColor(255, 255, 255, 255)
                .setUv(u, v)
                .setOverlay(OverlayTexture.NO_OVERLAY)
                .setLight(packedLight)
                .setNormal(pose, nx, ny, nz);
    }

    @Override
    public ResourceLocation getTextureLocation(FlorentinoProjEntity entity) {
        return TEXTURE;
    }
}