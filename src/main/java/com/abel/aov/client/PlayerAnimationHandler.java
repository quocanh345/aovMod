package com.abel.aov.client;

import com.zigythebird.playeranim.animation.PlayerAnimationController;
import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
import com.zigythebird.playeranimcore.animation.AnimationController.AnimationStateHandler;
import com.zigythebird.playeranimcore.enums.PlayState;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.resources.ResourceLocation;

public class PlayerAnimationHandler {

    public static final ResourceLocation LAYER_ID =
            ResourceLocation.fromNamespaceAndPath("aov", "combat_layer");

    public static final ResourceLocation IDLE =
            ResourceLocation.fromNamespaceAndPath("aov", "idle");
    public static final ResourceLocation RUN =
            ResourceLocation.fromNamespaceAndPath("aov", "run");
    public static final ResourceLocation SKILL1 =
            ResourceLocation.fromNamespaceAndPath("aov", "skill1");
    public static final ResourceLocation SKILL2 =
            ResourceLocation.fromNamespaceAndPath("aov", "skill2");
    public static final ResourceLocation SKILL3 =
            ResourceLocation.fromNamespaceAndPath("aov", "skill3");
    public static final ResourceLocation DASH =
            ResourceLocation.fromNamespaceAndPath("aov", "dash");
    public static final ResourceLocation ENHANCED =
            ResourceLocation.fromNamespaceAndPath("aov", "enhanced");

    public static void registerFactory() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                LAYER_ID,
                1500,
                player -> new PlayerAnimationController(
                        player,
                        (controller, state, animSetter) -> PlayState.STOP
                )
        );
    }

    public static void play(AbstractClientPlayer player, ResourceLocation animId) {
        var layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
        if (!(layer instanceof PlayerAnimationController controller)) return;
        controller.triggerAnimation(animId);
    }

    public static void stop(AbstractClientPlayer player) {
        var layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
        if (!(layer instanceof PlayerAnimationController controller)) return;
        controller.stop();
    }
}