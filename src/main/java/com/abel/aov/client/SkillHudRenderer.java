package com.abel.aov.client;

import com.abel.aov.AovSkillConfig;
import com.abel.aov.item.FlorentinoSwordItem;
import com.abel.aov.item.MuradSwordItem;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;
import net.neoforged.neoforge.client.gui.VanillaGuiLayers;

public class SkillHudRenderer {

    // Texture cho 3 skill icon — tạo file 64x64 px cho mỗi cái
    private static final ResourceLocation ICON_SKILL1 =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/hud/skill1.png");
    private static final ResourceLocation ICON_SKILL2 =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/hud/skill2.png");
    private static final ResourceLocation ICON_SKILL3 =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/hud/skill3.png");

    private static final int ICON_SIZE = 26;
    private static final int PADDING = 4;
    private static final int BOTTOM_OFFSET = 32; // khoảng cách từ đáy màn hình

    public static void onRenderHud(RenderGuiLayerEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        // Chỉ hiện khi cầm AoV sword
        var heldItem = mc.player.getMainHandItem().getItem();
        if (!(heldItem instanceof FlorentinoSwordItem) && !(heldItem instanceof MuradSwordItem)) return;

        GuiGraphics graphics = event.getGuiGraphics();
        int screenWidth = mc.getWindow().getGuiScaledWidth();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        // Vị trí góc dưới trái
        int baseX = 10;
        int baseY = screenHeight - BOTTOM_OFFSET - ICON_SIZE;

        // Vẽ 3 skill icon + cooldown text
        renderSkillIcon(graphics, mc, ICON_SKILL1, baseX, baseY,
                SkillHudData.cd1, "Q");
        renderSkillIcon(graphics, mc, ICON_SKILL2,
                baseX + ICON_SIZE + PADDING, baseY,
                SkillHudData.cd2, "E");
        renderSkillIcon(graphics, mc, ICON_SKILL3,
                baseX + (ICON_SIZE + PADDING) * 2, baseY,
                SkillHudData.cd3, "R");

        // Thanh super enhanced — sát trên hotbar
        if (SkillHudData.superEnhancedTicks > 0) {
            renderSuperEnhancedBar(graphics, screenWidth, screenHeight);
        }
    }

    private static void renderSkillIcon(GuiGraphics graphics, Minecraft mc,
                                        ResourceLocation icon, int x, int y, int cooldownTicks, String keyLabel) {

        // Vẽ background tối
        graphics.fill(x - 1, y - 1, x + ICON_SIZE + 1, y + ICON_SIZE + 1, 0x88000000);

        // Vẽ icon
        graphics.blit(icon, x, y, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);

        // Overlay tối khi đang cooldown
        if (cooldownTicks > 0) {
            // Tính phần trăm cooldown còn lại
            float progress = 1.0f;
            // Overlay màu đen bán trong suốt
            graphics.fill(x, y, x + ICON_SIZE, y + ICON_SIZE, 0xAA000000);

            // Số giây còn lại
            int seconds = (cooldownTicks + 19) / 20; // round up
            String cdText = String.valueOf(seconds);
            int textWidth = mc.font.width(cdText);
            graphics.drawString(mc.font, cdText,
                    x + ICON_SIZE / 2 - textWidth / 2,
                    y + ICON_SIZE / 2 - 4,
                    0xFFFFFF, true);
        }

        // Key label ở góc dưới phải icon
        graphics.drawString(mc.font, keyLabel,
                x + ICON_SIZE - mc.font.width(keyLabel) - 2,
                y + ICON_SIZE - 10,
                cooldownTicks > 0 ? 0x888888 : 0xFFFF00,
                true);
    }

    private static void renderSuperEnhancedBar(GuiGraphics graphics,
                                               int screenWidth, int screenHeight) {

        int barWidth = 100; // bé hơn, đổi từ 182 → 100
        int barHeight = 4;
        int barX = screenWidth / 2 - barWidth / 2;
        int barY = screenHeight - 22 - barHeight; // sát ngay trên hotbar

        // Background
        graphics.fill(barX, barY, barX + barWidth, barY + barHeight, 0x88000000);

        // Tính phần trăm còn lại
        float percent = (float) SkillHudData.superEnhancedTicks /
                Math.max(1, SkillHudData.superEnhancedMax);
        int filledWidth = (int)(barWidth * percent);

        // Thanh màu tím
        graphics.fill(barX, barY, barX + filledWidth, barY + barHeight, 0xFF9B30FF);

        // Border
        graphics.renderOutline(barX - 1, barY - 1, barWidth + 2, barHeight + 2, 0xFF444444);
    }
}