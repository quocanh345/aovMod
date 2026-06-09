package com.abel.aov.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.neoforged.neoforge.client.settings.KeyConflictContext;
import org.lwjgl.glfw.GLFW;

public class ModKeybinds {

    public static final KeyMapping SKILL_1 = new KeyMapping(
            "key.aov.skill_1",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_Q,
            "key.categories.aov"
    );

    public static final KeyMapping SKILL_2 = new KeyMapping(
            "key.aov.skill_2",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_E,
            "key.categories.aov"
    );

    public static final KeyMapping SKILL_3 = new KeyMapping(
            "key.aov.skill_3",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_R,
            "key.categories.aov"
    );

    public static final KeyMapping OPEN_UI = new KeyMapping(
            "key.aov.open_ui",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_TAB,
            "key.categories.aov"
    );

    public static final KeyMapping ACTIVE_ITEM = new KeyMapping(
            "key.aov.active_item",
            KeyConflictContext.IN_GAME,
            InputConstants.Type.KEYSYM,
            GLFW.GLFW_KEY_UNKNOWN, // player tự set
            "key.categories.aov"
    );
}