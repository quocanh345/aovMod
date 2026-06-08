package com.abel.aov.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class HeroUIScreen extends Screen {

    // Tab index
    private int currentTab = 0;
    private static final String[] TAB_NAMES = {"Stats", "Hero", "Shop"};

    // UI dimensions
    private int guiLeft, guiTop;
    private static final int GUI_WIDTH = 300;
    private static final int GUI_HEIGHT = 200;
    private static final int TAB_WIDTH = 60;
    private static final int TAB_HEIGHT = 20;

    public HeroUIScreen() {
        super(Component.literal("AoV"));
    }

    @Override
    protected void init() {
        super.init();
        guiLeft = (width - GUI_WIDTH) / 2;
        guiTop = (height - GUI_HEIGHT) / 2;
    }

    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
        // Dim background
        renderTransparentBackground(graphics);

        // Main panel background
        graphics.fill(guiLeft, guiTop, guiLeft + GUI_WIDTH, guiTop + GUI_HEIGHT, 0xCC000000);
        graphics.renderOutline(guiLeft, guiTop, GUI_WIDTH, GUI_HEIGHT, 0xFF888888);

        // Render tabs
        renderTabs(graphics, mouseX, mouseY);

        // Render content
        switch (currentTab) {
            case 0 -> renderStatsTab(graphics);
            case 1 -> renderHeroTab(graphics);
            case 2 -> renderShopTab(graphics);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    private void renderTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        for (int i = 0; i < TAB_NAMES.length; i++) {
            int tabX = guiLeft + i * TAB_WIDTH;
            int tabY = guiTop - TAB_HEIGHT;
            boolean selected = currentTab == i;
            boolean hovered = mouseX >= tabX && mouseX <= tabX + TAB_WIDTH
                    && mouseY >= tabY && mouseY <= tabY + TAB_HEIGHT;

            int bgColor = selected ? 0xCC000000 : hovered ? 0xAA333333 : 0xAA111111;
            graphics.fill(tabX, tabY, tabX + TAB_WIDTH, tabY + TAB_HEIGHT, bgColor);
            graphics.renderOutline(tabX, tabY, TAB_WIDTH, TAB_HEIGHT, 0xFF888888);
            graphics.drawCenteredString(font, TAB_NAMES[i],
                    tabX + TAB_WIDTH / 2, tabY + 6,
                    selected ? 0xFFFFD700 : 0xFFAAAAAA);
        }
    }

    // ── Stats Tab ─────────────────────────────────────────────────────────────
    private void renderStatsTab(GuiGraphics graphics) {
        int x = guiLeft + 10;
        int y = guiTop + 10;
        int lineHeight = 16;

        graphics.drawString(font, "§e⚔ Offensive", x, y, 0xFFFFFFFF);
        y += lineHeight;
        graphics.drawString(font, "§f Physical Damage: §a" +
                String.format("%.0f", HeroUIData.physicalDamage), x, y, 0xFFFFFFFF);
        y += lineHeight;
        graphics.drawString(font, "§f Magic Damage: §9" +
                String.format("%.0f", HeroUIData.magicDamage), x, y, 0xFFFFFFFF);
        y += lineHeight;
        graphics.drawString(font, "§f Crit Rate: §e" +
                String.format("%.0f%%", HeroUIData.critRate * 100), x, y, 0xFFFFFFFF);
        y += lineHeight;
        graphics.drawString(font, "§f Crit Damage: §e" +
                String.format("%.0f%%", HeroUIData.critDamage * 100), x, y, 0xFFFFFFFF);
        y += lineHeight;
        graphics.drawString(font, "§f Lifesteal: §c" +
                String.format("%.0f%%", HeroUIData.lifesteal * 100), x, y, 0xFFFFFFFF);

        // Cột phải — Defense
        int x2 = guiLeft + 155;
        int y2 = guiTop + 10;
        graphics.drawString(font, "§b🛡 Defensive", x2, y2, 0xFFFFFFFF);
        y2 += lineHeight;
        graphics.drawString(font, "§f Armor: §7" +
                String.format("%.0f", HeroUIData.armor), x2, y2, 0xFFFFFFFF);
        y2 += lineHeight;
        graphics.drawString(font, "§f Magic Resist: §9" +
                String.format("%.0f", HeroUIData.magicResist), x2, y2, 0xFFFFFFFF);
        y2 += lineHeight;
        graphics.drawString(font, "§f CDR: §a" +
                String.format("%.0f%%", HeroUIData.cooldownReduction * 100), x2, y2, 0xFFFFFFFF);
        y2 += lineHeight;
        graphics.drawString(font, "§f Move Speed: §e+" +
                String.format("%.2f", HeroUIData.movementSpeed), x2, y2, 0xFFFFFFFF);
    }

    // ── Hero Tab ──────────────────────────────────────────────────────────────
    private void renderHeroTab(GuiGraphics graphics) {
        int x = guiLeft + 10;
        int y = guiTop + 10;

        if (HeroUIData.heroId.isEmpty()) {
            graphics.drawCenteredString(font, "§cNo hero active",
                    guiLeft + GUI_WIDTH / 2, guiTop + GUI_HEIGHT / 2 - 4, 0xFFFFFFFF);
            graphics.drawCenteredString(font, "§7Wear a full hero set to activate",
                    guiLeft + GUI_WIDTH / 2, guiTop + GUI_HEIGHT / 2 + 10, 0xFFFFFFFF);
            return;
        }

        graphics.drawString(font, "§6Hero: §e" + HeroUIData.heroId.toUpperCase(), x, y, 0xFFFFFFFF);
        y += 20;
        graphics.drawString(font, "§7Full set bonus active", x, y, 0xFFFFFFFF);
    }

    // ── Shop Tab ──────────────────────────────────────────────────────────────
    private void renderShopTab(GuiGraphics graphics) {
        int x = guiLeft + 10;
        int y = guiTop + 10;
        graphics.drawString(font, "§6Shop", x, y, 0xFFFFFFFF);
        y += 16;
        graphics.drawString(font, "§7Craft items to boost your stats", x, y, 0xFFFFFFFF);
        y += 20;

        // List shop items
        String[][] items = {
                {"Iron Dagger", "§a+15 Physical Damage"},
                {"Magic Staff", "§9+20 Magic Damage"},
                {"Iron Shield", "§7+15 Armor, +10 Magic Resist"},
                {"Crit Edge", "§e+15% Crit Rate, +25% Crit Damage"},
                {"Vampiric Blade", "§c+10 Physical Damage, +10% Lifesteal"},
                {"Swift Boots", "§a+5% Move Speed, +5% CDR"}
        };

        for (String[] item : items) {
            graphics.drawString(font, "§f" + item[0] + " - " + item[1], x, y, 0xFFFFFFFF);
            y += 14;
        }
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Check tab clicks
        for (int i = 0; i < TAB_NAMES.length; i++) {
            int tabX = guiLeft + i * TAB_WIDTH;
            int tabY = guiTop - TAB_HEIGHT;
            if (mouseX >= tabX && mouseX <= tabX + TAB_WIDTH
                    && mouseY >= tabY && mouseY <= tabY + TAB_HEIGHT) {
                currentTab = i;
                return true;
            }
        }
        return super.mouseClicked(mouseX, mouseY, button);
    }

    @Override
    public boolean isPauseScreen() {
        return false; // Không pause game khi mở UI
    }
}