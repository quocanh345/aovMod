package com.abel.aov.client;

import com.abel.aov.item.FlorentinoSwordItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.neoforged.neoforge.client.event.RenderLevelStageEvent;
import org.joml.Matrix4f;

import java.util.UUID;

public class LockTargetRenderer {

    // Được set từ SyncLockTargetPacket handler
    public static UUID lockedTargetUUID = null;

    public static void onRenderLevel(RenderLevelStageEvent event) {
        if (event.getStage() != RenderLevelStageEvent.Stage.AFTER_ENTITIES) return;

        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null || lockedTargetUUID == null) return;
        if (!(mc.player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;

        // Tìm entity theo UUID trong danh sách render
        LivingEntity target = null;
        for (net.minecraft.world.entity.Entity e : mc.level.entitiesForRendering()) {
            if (e.getUUID().equals(lockedTargetUUID) && e instanceof LivingEntity living) {
                target = living;
                break;
            }
        }
        if (target == null) return;

        PoseStack poseStack = event.getPoseStack();
        poseStack.pushPose();

        net.minecraft.world.phys.Vec3 cam = event.getCamera().getPosition();
        poseStack.translate(
                target.getX() - cam.x,
                target.getY() - cam.y,
                target.getZ() - cam.z
        );

        AABB box = target.getBoundingBox()
                .move(-target.getX(), -target.getY(), -target.getZ())
                .inflate(0.05); // inflate nhỏ để viền không dính vào model

        renderBox(poseStack, box);
        poseStack.popPose();
    }

    private static void renderBox(PoseStack poseStack, AABB box) {
        Minecraft mc = Minecraft.getInstance();
        MultiBufferSource.BufferSource bufferSource = mc.renderBuffers().bufferSource();
        VertexConsumer consumer = bufferSource.getBuffer(RenderType.lines());
        Matrix4f matrix = poseStack.last().pose();

        float minX = (float) box.minX, minY = (float) box.minY, minZ = (float) box.minZ;
        float maxX = (float) box.maxX, maxY = (float) box.maxY, maxZ = (float) box.maxZ;

        // Bottom 4 cạnh
        line(consumer, matrix, poseStack, minX, minY, minZ, maxX, minY, minZ);
        line(consumer, matrix, poseStack, maxX, minY, minZ, maxX, minY, maxZ);
        line(consumer, matrix, poseStack, maxX, minY, maxZ, minX, minY, maxZ);
        line(consumer, matrix, poseStack, minX, minY, maxZ, minX, minY, minZ);
        // Top 4 cạnh
        line(consumer, matrix, poseStack, minX, maxY, minZ, maxX, maxY, minZ);
        line(consumer, matrix, poseStack, maxX, maxY, minZ, maxX, maxY, maxZ);
        line(consumer, matrix, poseStack, maxX, maxY, maxZ, minX, maxY, maxZ);
        line(consumer, matrix, poseStack, minX, maxY, maxZ, minX, maxY, minZ);
        // 4 cạnh dọc
        line(consumer, matrix, poseStack, minX, minY, minZ, minX, maxY, minZ);
        line(consumer, matrix, poseStack, maxX, minY, minZ, maxX, maxY, minZ);
        line(consumer, matrix, poseStack, maxX, minY, maxZ, maxX, maxY, maxZ);
        line(consumer, matrix, poseStack, minX, minY, maxZ, minX, maxY, maxZ);

        bufferSource.endBatch(RenderType.lines());
    }

    private static void line(VertexConsumer consumer, Matrix4f matrix, PoseStack poseStack,
                             float x1, float y1, float z1,
                             float x2, float y2, float z2) {
        consumer.addVertex(matrix, x1, y1, z1)
                .setColor(1f, 0f, 0f, 1f)
                .setNormal(poseStack.last(), x2 - x1, y2 - y1, z2 - z1);
        consumer.addVertex(matrix, x2, y2, z2)
                .setColor(1f, 0f, 0f, 1f)
                .setNormal(poseStack.last(), x2 - x1, y2 - y1, z2 - z1);
    }
}