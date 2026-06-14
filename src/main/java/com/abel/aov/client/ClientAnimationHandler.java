package com.abel.aov.client;

import net.minecraft.resources.ResourceLocation;

public class ClientAnimationHandler {
    public static ResourceLocation currentAnimation = null;
    public static int skillAnimationTicksRemaining = 0;
    // Client-side Murad skill1 phase mirror (0=first press, 1=second, 2=third)
    public static int muradSkillPhase = 0;
    // Track animation state per other player so we don't spam triggerAnimation every tick
    public static final java.util.Map<java.util.UUID, ResourceLocation> otherPlayerAnims =
            new java.util.HashMap<>();
}