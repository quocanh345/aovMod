package com.abel.aov.client;

import com.abel.aov.AovMod;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.util.RenderUtil;
import com.zigythebird.playeranimcore.animation.AnimationController.AnimationStateHandler;
import com.zigythebird.playeranimcore.math.Vec3f;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public class AovPlayerAnimController extends PlayerAnimationController {

    // Hardcoded final sword offset/rotation values
    private static final double SWORD_X_PX  =   0.0;
    private static final double SWORD_Y_PX  =   0.0;
    private static final double SWORD_Z_PX  =   0.0;
    private static final float  SWORD_ROT_X =   0.0f;
    private static final float  SWORD_ROT_Y = 180.0f;
    private static final float  SWORD_ROT_Z = 180.0f;

    public AovPlayerAnimController(AbstractClientPlayer player, AnimationStateHandler animationHandler) {
        super(player, animationHandler);
    }

    @Override
    public @Nullable PoseStack getBoneWorldPositionPoseStack(String name, float tickDelta, Vec3 cameraPos) {
        if (!this.activeBones.containsKey(name)) return null;
        PoseStack poseStack = new PoseStack();
        Vec3f pivot = getBonePosition(name);
        Vec3 position = player.getPosition(tickDelta).subtract(cameraPos);
        poseStack.translate(position.x(), position.y(), position.z());
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - Mth.lerp(tickDelta, player.yBodyRotO, player.yBodyRot)));
        poseStack.translate(pivot.x() / 16.0, pivot.y() / 16.0, pivot.z() / 16.0);
        RenderUtil.translateMatrixToBone(poseStack, this.activeBones.get(name));
        return poseStack;
    }

    public @Nullable PoseStack getSwordWorldPositionPoseStack(float tickDelta, Vec3 cameraPos) {
        boolean hasArm   = this.activeBones.containsKey("right_arm");
        boolean hasSword = this.activeBones.containsKey("sword");
        if (!hasArm && !hasSword) return null;

        PoseStack poseStack = new PoseStack();

        if (hasArm) {
            Vec3f pivot = getBonePosition("right_arm");
            Vec3 position = player.getPosition(tickDelta).subtract(cameraPos);
            poseStack.translate(position.x(), position.y(), position.z());
            poseStack.mulPose(Axis.YP.rotationDegrees(180 - Mth.lerp(tickDelta, player.yBodyRotO, player.yBodyRot)));
            poseStack.translate(pivot.x() / 16.0, pivot.y() / 16.0, pivot.z() / 16.0);
            {
                var armBone = this.activeBones.get("right_arm");
                // Vanilla renderer applies scale(-1,-1,1) before model rendering,
                // so PAL bone values are in that coordinate system:
                //   vanilla +X = world +X,  vanilla +Y = world -Y,  vanilla +Z = world -Z
                // Our system (after body rotation only):
                //   our    +X = world -X,   our    +Y = world +Y,   our    +Z = world -Z
                // Conversion: negate posX, posY; keep posZ.
                //             negate rotX, rotY; keep rotZ.
                poseStack.translate(-armBone.getPosX() / 16.0, -armBone.getPosY() / 16.0, armBone.getPosZ() / 16.0);
                poseStack.last().pose().rotateZYX(armBone.getRotZ(), -armBone.getRotY(), -armBone.getRotX());
                poseStack.last().normal().rotateZYX(armBone.getRotZ(), -armBone.getRotY(), -armBone.getRotX());
                poseStack.scale(armBone.getScaleX(), armBone.getScaleY(), armBone.getScaleZ());
            }

            if (hasSword) {
                RenderUtil.translateMatrixToBone(poseStack, this.activeBones.get("sword"));
            } else {
                poseStack.translate(SWORD_X_PX / 16.0, SWORD_Y_PX / 16.0, SWORD_Z_PX / 16.0);
            }
            if (SWORD_ROT_X != 0) poseStack.mulPose(Axis.XP.rotationDegrees(SWORD_ROT_X));
            if (SWORD_ROT_Y != 0) poseStack.mulPose(Axis.YP.rotationDegrees(SWORD_ROT_Y));
            if (SWORD_ROT_Z != 0) poseStack.mulPose(Axis.ZP.rotationDegrees(SWORD_ROT_Z));
        } else {
            Vec3 position = player.getPosition(tickDelta).subtract(cameraPos);
            poseStack.translate(position.x(), position.y(), position.z());
            poseStack.mulPose(Axis.YP.rotationDegrees(180 - Mth.lerp(tickDelta, player.yBodyRotO, player.yBodyRot)));
            RenderUtil.translateMatrixToBone(poseStack, this.activeBones.get("sword"));
        }

        return poseStack;
    }
}
