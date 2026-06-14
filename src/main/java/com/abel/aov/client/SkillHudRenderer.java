package com.abel.aov.client;

import com.abel.aov.item.FlorentinoSwordItem;
import com.abel.aov.item.MuradSwordItem;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.neoforge.client.event.RenderGuiLayerEvent;

public class SkillHudRenderer {

    // Florentino icons
    private static final ResourceLocation ICON_FL_1 =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/hud/skill1.png");
    private static final ResourceLocation ICON_FL_2 =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/hud/skill2.png");
    private static final ResourceLocation ICON_FL_3 =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/hud/skill3.png");

    // Murad icons
    private static final ResourceLocation ICON_MU_1 =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/hud/murad_skill1.png");
    private static final ResourceLocation ICON_MU_2 =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/hud/murad_skill2.png");
    private static final ResourceLocation ICON_MU_3 =
            ResourceLocation.fromNamespaceAndPath("aov", "textures/hud/murad_skill3.png");

    private static final int ICON_SIZE    = 26;
    private static final int PADDING      = 4;
    private static final int BOTTOM_OFFSET = 32;
    // Default unlock window max (120 ticks = 6s); used for arc progress scaling
    private static final int MURAD_UNLOCK_MAX = 120;

    public static void onRenderHud(RenderGuiLayerEvent.Post event) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null) return;

        var heldItem = mc.player.getMainHandItem().getItem();
        boolean isMurad      = heldItem instanceof MuradSwordItem;
        boolean isFlorentino = heldItem instanceof FlorentinoSwordItem;
        if (!isMurad && !isFlorentino) return;

        GuiGraphics g = event.getGuiGraphics();
        int screenHeight = mc.getWindow().getGuiScaledHeight();

        int baseX = 10;
        int baseY = screenHeight - BOTTOM_OFFSET - ICON_SIZE;

        ResourceLocation icon1 = isMurad ? ICON_MU_1 : ICON_FL_1;
        ResourceLocation icon2 = isMurad ? ICON_MU_2 : ICON_FL_2;
        ResourceLocation icon3 = isMurad ? ICON_MU_3 : ICON_FL_3;

        int x1 = baseX;
        int x2 = baseX + ICON_SIZE + PADDING;
        int x3 = baseX + (ICON_SIZE + PADDING) * 2;

        // Skill 3 is locked when Murad's stack unlock window is not open
        boolean skill3Locked = isMurad && !SkillHudData.muradSkill3Unlocked;

        renderSkillIcon(g, mc, icon1, x1, baseY, SkillHudData.cd1, "Q", false);
        renderSkillIcon(g, mc, icon2, x2, baseY, SkillHudData.cd2, "E", false);
        renderSkillIcon(g, mc, icon3, x3, baseY, SkillHudData.cd3, "R", skill3Locked);

        if (isMurad) {
            // Arc timer around skill1 — shows remaining window for next press
            if (SkillHudData.muradWindowTicks > 0 && SkillHudData.muradWindowMax > 0) {
                float progress = (float) SkillHudData.muradWindowTicks / SkillHudData.muradWindowMax;
                renderWindowArc(g, x1, baseY, progress, 0xFFFFCC00);
            }

            // Arc timer around skill3 — shows remaining unlock window duration
            if (SkillHudData.muradUnlockTicks > 0) {
                float unlockProgress = Math.min(1f, (float) SkillHudData.muradUnlockTicks / MURAD_UNLOCK_MAX);
                renderWindowArc(g, x3, baseY, unlockProgress, 0xFF00DDFF);
            }

            // Stack pips below skill3 icon
            renderMuradStacks(g, x3, baseY);
        }

        if (SkillHudData.superEnhancedTicks > 0) {
            renderSuperEnhancedBar(g, mc.getWindow().getGuiScaledWidth(), screenHeight);
        }
    }

    // ── Skill icon ───────────────────────────────────────────────────────────

    private static void renderSkillIcon(GuiGraphics g, Minecraft mc,
                                        ResourceLocation icon, int x, int y,
                                        int cooldownTicks, String keyLabel, boolean locked) {
        g.fill(x - 1, y - 1, x + ICON_SIZE + 1, y + ICON_SIZE + 1, 0x88000000);
        g.blit(icon, x, y, 0, 0, ICON_SIZE, ICON_SIZE, ICON_SIZE, ICON_SIZE);

        if (cooldownTicks > 0) {
            g.fill(x, y, x + ICON_SIZE, y + ICON_SIZE, 0xAA000000);
            int seconds = (cooldownTicks + 19) / 20;
            String cdText = String.valueOf(seconds);
            int textWidth = mc.font.width(cdText);
            g.drawString(mc.font, cdText,
                    x + ICON_SIZE / 2 - textWidth / 2,
                    y + ICON_SIZE / 2 - 4,
                    0xFFFFFF, true);
        } else if (locked) {
            // Gray overlay when skill is locked by stack system (no cooldown, just unavailable)
            g.fill(x, y, x + ICON_SIZE, y + ICON_SIZE, 0xAA555555);
        }

        g.drawString(mc.font, keyLabel,
                x + ICON_SIZE - mc.font.width(keyLabel) - 2,
                y + ICON_SIZE - 10,
                (cooldownTicks > 0 || locked) ? 0x888888 : 0xFFFF00, true);
    }

    // ── Window arc timer ─────────────────────────────────────────────────────
    // Draws a 2px border arc clockwise from top-left, shrinking as window expires

    private static void renderWindowArc(GuiGraphics g, int x, int y, float progress, int color) {
        if (progress <= 0) return;
        int sz    = ICON_SIZE;
        int total = sz * 4;
        int filled = (int) (total * Math.min(1f, progress));

        for (int i = 0; i < filled; i++) {
            int px, py;
            if (i < sz) {               // top: left → right
                px = x + i;     py = y - 1;
            } else if (i < sz * 2) {    // right: top → bottom
                px = x + sz;    py = y + (i - sz);
            } else if (i < sz * 3) {    // bottom: right → left
                px = x + sz - (i - sz * 2); py = y + sz;
            } else {                    // left: bottom → top
                px = x - 1;    py = y + sz - (i - sz * 3);
            }
            g.fill(px, py, px + 1, py + 2, color);
        }
    }

    // ── Stack pips ───────────────────────────────────────────────────────────
    // 4 small pips below skill3 icon

    private static void renderMuradStacks(GuiGraphics g, int skill3X, int baseY) {
        int pipW = 6, pipH = 4, gap = 2;
        int totalW = 4 * pipW + 3 * gap;
        int startX = skill3X + (ICON_SIZE - totalW) / 2;
        int pipY = baseY + ICON_SIZE + 3;

        int stacks  = SkillHudData.muradStackCount;
        boolean unlocked = SkillHudData.muradSkill3Unlocked;

        for (int i = 0; i < 4; i++) {
            int px = startX + i * (pipW + gap);
            int color;
            if (unlocked) {
                color = 0xFF00DDFF; // cyan when skill3 unlock window active
            } else if (i < stacks) {
                color = 0xFFFFDD00; // gold when filled
            } else {
                color = 0xFF2A2A2A; // dark empty
            }
            g.fill(px, pipY, px + pipW, pipY + pipH, color);
            g.renderOutline(px, pipY, pipW, pipH, 0xFF555555);
        }
    }

    // ── Super enhanced bar ───────────────────────────────────────────────────

    private static void renderSuperEnhancedBar(GuiGraphics g, int screenWidth, int screenHeight) {
        int barWidth = 100;
        int barHeight = 4;
        int barX = screenWidth / 2 - barWidth / 2;
        int barY = screenHeight - 22 - barHeight;

        g.fill(barX, barY, barX + barWidth, barY + barHeight, 0x88000000);
        float percent = (float) SkillHudData.superEnhancedTicks /
                Math.max(1, SkillHudData.superEnhancedMax);
        int filledWidth = (int)(barWidth * percent);
        g.fill(barX, barY, barX + filledWidth, barY + barHeight, 0xFF9B30FF);
        g.renderOutline(barX - 1, barY - 1, barWidth + 2, barHeight + 2, 0xFF444444);
    }
}
