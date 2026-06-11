package com.abel.aov.client;

import com.zigythebird.playeranim.api.PlayerAnimationAccess;
import com.zigythebird.playeranim.api.PlayerAnimationFactory;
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

    // ── Murad animations ─────────────────────────────────────────────────────
    // Tên phải khớp với key trong murad_animations.json
    public static final ResourceLocation MURAD_IDLE =
            ResourceLocation.fromNamespaceAndPath("aov", "murad_idle");
    public static final ResourceLocation MURAD_RUN =
            ResourceLocation.fromNamespaceAndPath("aov", "murad_run");
    public static final ResourceLocation MURAD_ATTACK =
            ResourceLocation.fromNamespaceAndPath("aov", "murad_attack");
    public static final ResourceLocation MURAD_SKILL1_1 =
            ResourceLocation.fromNamespaceAndPath("aov", "skill1_1");
    public static final ResourceLocation MURAD_SKILL1_2 =
            ResourceLocation.fromNamespaceAndPath("aov", "skill1_2");

    public static void registerFactory() {
        PlayerAnimationFactory.ANIMATION_DATA_FACTORY.registerFactory(
                LAYER_ID,
                1500,
                player -> new AovPlayerAnimController(
                        player,
                        (controller, state, animSetter) -> PlayState.STOP
                )
        );
    }

    public static void play(AbstractClientPlayer player, ResourceLocation animId) {
        var layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
        if (!(layer instanceof AovPlayerAnimController controller)) return;
        controller.triggerAnimation(animId);
    }

    public static void stop(AbstractClientPlayer player) {
        var layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
        if (!(layer instanceof AovPlayerAnimController controller)) return;
        controller.stop();
    }

    @org.jetbrains.annotations.Nullable
    public static AovPlayerAnimController getController(AbstractClientPlayer player) {
        var layer = PlayerAnimationAccess.getPlayerAnimationLayer(player, LAYER_ID);
        return layer instanceof AovPlayerAnimController c ? c : null;
    }
}