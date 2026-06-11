package com.abel.aov.client;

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

/**
 * Custom PAL controller that fixes the 1/16 unit scaling bug in getBoneWorldPositionPoseStack.
 * BONE_POSITIONS are in Blockbench pixel units (1px = 1/16 block); the original PAL method
 * adds them as-is (in blocks), placing bones 16× too far. This override divides by 16.
 */
public class AovPlayerAnimController extends PlayerAnimationController {

    public AovPlayerAnimController(AbstractClientPlayer player, AnimationStateHandler animationHandler) {
        super(player, animationHandler);
    }

    /**
     * Returns a camera-relative PoseStack positioned at the named bone's world location,
     * with body Y-rotation and current animation transforms applied.
     * Returns null if the bone is not actively animated in the current animation.
     */
    @Override
    public @Nullable PoseStack getBoneWorldPositionPoseStack(String name, float tickDelta, Vec3 cameraPos) {
        if (!this.activeBones.containsKey(name)) return null;
        PoseStack poseStack = new PoseStack();
        Vec3f pivot = getBonePosition(name);
        // Divide pivot by 16: BONE_POSITIONS are in pixel units, world coords are in blocks
        Vec3 position = player.getPosition(tickDelta).subtract(cameraPos)
                .add(pivot.x() / 16.0, pivot.y() / 16.0, pivot.z() / 16.0);
        poseStack.translate(position.x(), position.y(), position.z());
        poseStack.mulPose(Axis.YP.rotationDegrees(180 - Mth.lerp(tickDelta, player.yBodyRotO, player.yBodyRot)));
        RenderUtil.translateMatrixToBone(poseStack, this.activeBones.get(name));
        return poseStack;
    }
}
