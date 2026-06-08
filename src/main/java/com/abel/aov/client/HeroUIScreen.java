package com.abel.aov.client;

import com.abel.aov.network.ShopActionPacket;
import com.abel.aov.shop.ModShopItems;
import com.abel.aov.shop.ShopItem;
import com.abel.aov.stat.StatModifier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Map;

public class HeroUIScreen extends Screen {

    private int currentTab = 0;
    private static final String[] TAB_NAMES = {"Stats", "Hero", "Shop"};

    private int guiLeft, guiTop;
    private static final int GUI_WIDTH = 420;
    private static final int GUI_HEIGHT = 280;
    private static final int TAB_WIDTH = 90;
    private static final int TAB_HEIGHT = 22;
    private static final int PADDING = 8;
    private static final int LINE_HEIGHT = 18;

    // Shop state
    private ShopItem selectedItem = null;
    private int selectedSlotIndex = -1;
    private boolean selectedFromSlot = false;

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
        // Main panel
        graphics.fill(guiLeft, guiTop,
                guiLeft + GUI_WIDTH, guiTop + GUI_HEIGHT, 0xE0101010);
        graphics.renderOutline(guiLeft, guiTop,
                GUI_WIDTH, GUI_HEIGHT, 0xFF666666);

        // Tabs
        renderTabs(graphics, mouseX, mouseY);

        // Content
        switch (currentTab) {
            case 0 -> renderStatsTab(graphics);
            case 1 -> renderHeroTab(graphics);
            case 2 -> renderShopTab(graphics, mouseX, mouseY);
        }

        super.render(graphics, mouseX, mouseY, partialTick);
    }

    // ── Tabs ──────────────────────────────────────────────────────────────────

    private void renderTabs(GuiGraphics graphics, int mouseX, int mouseY) {
        for (int i = 0; i < TAB_NAMES.length; i++) {
            int tabX = guiLeft + i * TAB_WIDTH;
            int tabY = guiTop - TAB_HEIGHT;
            boolean selected = currentTab == i;
            boolean hovered = mouseX >= tabX && mouseX <= tabX + TAB_WIDTH
                    && mouseY >= tabY && mouseY <= tabY + TAB_HEIGHT;

            int bg = selected ? 0xE0101010 : hovered ? 0xAA333333 : 0xAA1A1A1A;
            graphics.fill(tabX, tabY, tabX + TAB_WIDTH, tabY + TAB_HEIGHT, bg);
            graphics.renderOutline(tabX, tabY, TAB_WIDTH, TAB_HEIGHT, 0xFF666666);
            graphics.drawCenteredString(font, TAB_NAMES[i],
                    tabX + TAB_WIDTH / 2, tabY + 7,
                    selected ? 0xFFFFD700 : 0xFFAAAAAA);
        }
    }

    // ── Stats Tab ─────────────────────────────────────────────────────────────

    private void renderStatsTab(GuiGraphics graphics) {
        int x1 = guiLeft + PADDING;
        int x2 = guiLeft + GUI_WIDTH / 2 + PADDING;
        int y = guiTop + PADDING;

        // Left column
        graphics.drawString(font, "§e⚔ Offensive", x1, y, 0xFFFFFFFF);
        y += LINE_HEIGHT;
        graphics.drawString(font, "§7Physical Dmg: §a" +
                String.format("%.0f", HeroUIData.physicalDamage), x1, y, 0xFFFFFFFF);
        y += LINE_HEIGHT;
        graphics.drawString(font, "§7Magic Dmg: §9" +
                String.format("%.0f", HeroUIData.magicDamage), x1, y, 0xFFFFFFFF);
        y += LINE_HEIGHT;
        graphics.drawString(font, "§7Crit Rate: §e" +
                String.format("%.0f%%", HeroUIData.critRate * 100), x1, y, 0xFFFFFFFF);
        y += LINE_HEIGHT;
        graphics.drawString(font, "§7Crit Damage: §e" +
                String.format("%.0f%%", HeroUIData.critDamage * 100), x1, y, 0xFFFFFFFF);
        y += LINE_HEIGHT;
        graphics.drawString(font, "§7Lifesteal: §c" +
                String.format("%.0f%%", HeroUIData.lifesteal * 100), x1, y, 0xFFFFFFFF);

        // Right column
        y = guiTop + PADDING;
        graphics.drawString(font, "§b🛡 Defensive", x2, y, 0xFFFFFFFF);
        y += LINE_HEIGHT;
        graphics.drawString(font, "§7Armor: §7" +
                String.format("%.0f", HeroUIData.armor), x2, y, 0xFFFFFFFF);
        y += LINE_HEIGHT;
        graphics.drawString(font, "§7Magic Resist: §9" +
                String.format("%.0f", HeroUIData.magicResist), x2, y, 0xFFFFFFFF);
        y += LINE_HEIGHT;
        graphics.drawString(font, "§7CDR: §a" +
                String.format("%.0f%%", HeroUIData.cooldownReduction * 100), x2, y, 0xFFFFFFFF);
        y += LINE_HEIGHT;
        graphics.drawString(font, "§7Move Speed: §e+" +
                String.format("%.2f", HeroUIData.movementSpeed), x2, y, 0xFFFFFFFF);
    }

    // ── Hero Tab ──────────────────────────────────────────────────────────────

    private void renderHeroTab(GuiGraphics graphics) {
        int cx = guiLeft + GUI_WIDTH / 2;
        int cy = guiTop + GUI_HEIGHT / 2;

        if (HeroUIData.heroId == null || HeroUIData.heroId.isEmpty()) {
            graphics.drawCenteredString(font, "§cNo hero active", cx, cy - 8, 0xFFFFFFFF);
            graphics.drawCenteredString(font,
                    "§7Wear a full hero set to activate", cx, cy + 8, 0xFFFFFFFF);
        } else {
            graphics.drawCenteredString(font,
                    "§6Hero: §e" + HeroUIData.heroId.toUpperCase(), cx, cy - 8, 0xFFFFFFFF);
            graphics.drawCenteredString(font,
                    "§aFull set bonus active", cx, cy + 8, 0xFFFFFFFF);
        }
    }

    // ── Shop Tab ──────────────────────────────────────────────────────────────

    private static final List<ShopItem> SHOP_ITEMS = List.of(
            ModShopItems.NANH_FENRIR.get(),
            ModShopItems.GOD_SWORD.get(),
            ModShopItems.THE_DEATH_SCYTHE.get(),
            ModShopItems.LOVING_LONGINUS.get(),
            ModShopItems.LOST_SHIELD.get(),
            ModShopItems.DEMON_SWORD.get()
    );

    private static final int LIST_W = 140;
    private static final int SLOT_SIZE = 22;
    private static final int DESC_X_OFFSET = LIST_W + 6;

    private void renderShopTab(GuiGraphics graphics, int mouseX, int mouseY) {
        int px = guiLeft + 2;
        int py = guiTop + 2;
        int listH = GUI_HEIGHT - SLOT_SIZE - 10;
        int descX = px + DESC_X_OFFSET;
        int descW = GUI_WIDTH - DESC_X_OFFSET - 4;

        // ── Item list (top left) ──
        graphics.fill(px, py, px + LIST_W, py + listH, 0x661A1A2E);
        graphics.renderOutline(px, py, LIST_W, listH, 0xFF444466);
        graphics.drawString(font, "§6Items", px + 4, py + 4, 0xFFFFFFFF);

        int iy = py + 16;
        for (ShopItem item : SHOP_ITEMS) {
            boolean sel = selectedItem == item && !selectedFromSlot;
            boolean hov = mouseX >= px + 2 && mouseX <= px + LIST_W - 2
                    && mouseY >= iy && mouseY <= iy + LINE_HEIGHT;
            if (sel) graphics.fill(px + 2, iy, px + LIST_W - 2, iy + LINE_HEIGHT, 0x88224422);
            else if (hov) graphics.fill(px + 2, iy, px + LIST_W - 2, iy + LINE_HEIGHT, 0x44FFFFFF);
            graphics.drawString(font, "§f" + item.getDisplayName(),
                    px + 6, iy + 4, 0xFFFFFFFF);
            iy += LINE_HEIGHT;
        }

        // ── Equipment slots (bottom left) ──
        int slotY = py + listH + 2;
        graphics.fill(px, slotY, px + LIST_W, py + GUI_HEIGHT - 4, 0x661A2E1A);
        graphics.renderOutline(px, slotY, LIST_W, GUI_HEIGHT - listH - 6, 0xFF446644);
        graphics.drawString(font, "§bSlots", px + 4, slotY + 3, 0xFFFFFFFF);

        int slotStartX = px + 4;
        int slotStartY = slotY + 16;
        for (int i = 0; i < 6; i++) {
            int sx = slotStartX + i * (SLOT_SIZE + 3);
            boolean slotSel = selectedFromSlot && selectedSlotIndex == i;
            graphics.fill(sx, slotStartY, sx + SLOT_SIZE, slotStartY + SLOT_SIZE, 0x44000000);
            graphics.renderOutline(sx, slotStartY, SLOT_SIZE, SLOT_SIZE,
                    slotSel ? 0xFFFFD700 : 0xFF666666);
            graphics.drawCenteredString(font, String.valueOf(i + 1),
                    sx + SLOT_SIZE / 2, slotStartY + 7, 0xFF888888);
        }

        // ── Description panel (right) ──
        graphics.fill(descX, py, descX + descW, py + GUI_HEIGHT - 4, 0x661A1A1A);
        graphics.renderOutline(descX, py, descW, GUI_HEIGHT - 6, 0xFF444444);

        if (selectedItem == null) {
            graphics.drawCenteredString(font, "§7Select an item",
                    descX + descW / 2, py + GUI_HEIGHT / 2 - 4, 0xFFAAAAAA);
            return;
        }

        int dy = py + 6;

        // Tên item
        graphics.drawCenteredString(font,
                "§e" + selectedItem.getDisplayName(),
                descX + descW / 2, dy, 0xFFFFFFFF);
        dy += LINE_HEIGHT;

        // Mô tả
        graphics.drawWordWrap(font,
                Component.literal("§7" + selectedItem.getItemDescription()),
                descX + 4, dy, descW - 8, 0xFFAAAAAA);
        dy += LINE_HEIGHT * 2;

        // Stats
        graphics.drawString(font, "§aStats:", descX + 4, dy, 0xFFFFFFFF);
        dy += LINE_HEIGHT;
        StatModifier mod = selectedItem.getStatModifier();
        if (mod.physicalDamage > 0) {
            graphics.drawString(font,
                    "§7+Physical Dmg: §a" + (int)mod.physicalDamage,
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }
        if (mod.magicDamage > 0) {
            graphics.drawString(font,
                    "§7+Magic Dmg: §9" + (int)mod.magicDamage,
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }
        if (mod.armor > 0) {
            graphics.drawString(font,
                    "§7+Armor: §7" + (int)mod.armor,
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }
        if (mod.magicResist > 0) {
            graphics.drawString(font,
                    "§7+Magic Resist: §9" + (int)mod.magicResist,
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }
        if (mod.critRate > 0) {
            graphics.drawString(font,
                    "§7+Crit Rate: §e" + (int)(mod.critRate*100) + "%",
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }
        if (mod.critDamage > 0) {
            graphics.drawString(font,
                    "§7+Crit Dmg: §e" + (int)(mod.critDamage*100) + "%",
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }
        if (mod.lifesteal > 0) {
            graphics.drawString(font,
                    "§7+Lifesteal: §c" + (int)(mod.lifesteal*100) + "%",
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }
        if (mod.cooldownReduction > 0) {
            graphics.drawString(font,
                    "§7+CDR: §a" + (int)(mod.cooldownReduction*100) + "%",
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }
        if (mod.maxHPBonus > 0) {
            graphics.drawString(font,
                    "§7+Max HP: §c+" + (int)mod.maxHPBonus,
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }
        if (mod.attackSpeedBonus > 0) {
            graphics.drawString(font,
                    "§7+Atk Speed: §a+" + (int)(mod.attackSpeedBonus*100) + "%",
                    descX + 6, dy, 0xFFFFFFFF); dy += LINE_HEIGHT;
        }

        dy += 4;

        // Cost
        graphics.drawString(font, "§6Cost:", descX + 4, dy, 0xFFFFFFFF);
        dy += LINE_HEIGHT;
        for (Map.Entry<net.minecraft.world.item.Item, Integer> entry :
                selectedItem.getCost().entrySet()) {
            graphics.drawString(font,
                    "§f" + entry.getValue() + "x §7" +
                            BuiltInRegistries.ITEM.getKey(entry.getKey()).getPath()
                                    .replace("_", " "),
                    descX + 6, dy, 0xFFFFFFFF);
            dy += LINE_HEIGHT;
        }
        graphics.drawString(font,
                "§d" + selectedItem.getExpCost() + " exp levels",
                descX + 6, dy, 0xFFFFFFFF);
        dy += LINE_HEIGHT + 4;

        // Buttons
        int btnW = (descW - 10) / 2;
        if (!selectedFromSlot) {
            // Buy button
            graphics.fill(descX + 4, dy, descX + descW - 4, dy + 16, 0xFF1A5C1A);
            graphics.renderOutline(descX + 4, dy, descW - 8, 16, 0xFF44AA44);
            graphics.drawCenteredString(font, "§aBuy",
                    descX + descW / 2, dy + 4, 0xFFFFFFFF);
        } else {
            // Sell button
            graphics.fill(descX + 4, dy, descX + btnW + 4, dy + 16, 0xFF5C1A1A);
            graphics.renderOutline(descX + 4, dy, btnW, 16, 0xFFAA4444);
            graphics.drawCenteredString(font, "§cSell",
                    descX + btnW / 2 + 4, dy + 4, 0xFFFFFFFF);
            // Unequip button
            graphics.fill(descX + btnW + 6, dy, descX + descW - 4, dy + 16, 0xFF3A3A3A);
            graphics.renderOutline(descX + btnW + 6, dy, btnW - 2, 16, 0xFF666666);
            graphics.drawCenteredString(font, "§7Unequip",
                    descX + btnW + 6 + (btnW - 2) / 2, dy + 4, 0xFFFFFFFF);
        }
    }

    // ── Mouse Click ───────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        // Tab clicks
        for (int i = 0; i < TAB_NAMES.length; i++) {
            int tabX = guiLeft + i * TAB_WIDTH;
            int tabY = guiTop - TAB_HEIGHT;
            if (mouseX >= tabX && mouseX <= tabX + TAB_WIDTH
                    && mouseY >= tabY && mouseY <= tabY + TAB_HEIGHT) {
                currentTab = i;
                return true;
            }
        }

        if (currentTab == 2) return handleShopClick(mouseX, mouseY);
        return super.mouseClicked(mouseX, mouseY, button);
    }

    private boolean handleShopClick(double mouseX, double mouseY) {
        int px = guiLeft + 2;
        int py = guiTop + 2;
        int listH = GUI_HEIGHT - SLOT_SIZE - 10;
        int descX = px + DESC_X_OFFSET;
        int descW = GUI_WIDTH - DESC_X_OFFSET - 4;

        // Click item list
        int iy = py + 16;
        for (ShopItem item : SHOP_ITEMS) {
            if (mouseX >= px + 2 && mouseX <= px + LIST_W - 2
                    && mouseY >= iy && mouseY <= iy + LINE_HEIGHT) {
                selectedItem = item;
                selectedFromSlot = false;
                selectedSlotIndex = -1;
                return true;
            }
            iy += LINE_HEIGHT;
        }

        // Click slot
        int slotStartX = px + 4;
        int slotStartY = py + listH + 18;
        for (int i = 0; i < 6; i++) {
            int sx = slotStartX + i * (SLOT_SIZE + 3);
            if (mouseX >= sx && mouseX <= sx + SLOT_SIZE
                    && mouseY >= slotStartY && mouseY <= slotStartY + SLOT_SIZE) {
                selectedSlotIndex = i;
                selectedFromSlot = true;
                return true;
            }
        }

        // Click buttons
        if (selectedItem != null) {
            int dy = py + GUI_HEIGHT - 24;
            int btnW = (descW - 10) / 2;

            if (!selectedFromSlot) {
                // Buy
                if (mouseX >= descX + 4 && mouseX <= descX + descW - 4
                        && mouseY >= dy && mouseY <= dy + 16) {
                    String itemId = BuiltInRegistries.ITEM
                            .getKey(selectedItem).toString();
                    PacketDistributor.sendToServer(
                            new ShopActionPacket("buy", itemId, -1));
                    return true;
                }
            } else {
                // Sell
                if (mouseX >= descX + 4 && mouseX <= descX + btnW + 4
                        && mouseY >= dy && mouseY <= dy + 16) {
                    PacketDistributor.sendToServer(
                            new ShopActionPacket("sell", "", selectedSlotIndex));
                    return true;
                }
                // Unequip
                if (mouseX >= descX + btnW + 6 && mouseX <= descX + descW - 4
                        && mouseY >= dy && mouseY <= dy + 16) {
                    PacketDistributor.sendToServer(
                            new ShopActionPacket("unequip", "", selectedSlotIndex));
                    return true;
                }
            }
        }
        return false;
    }

    @Override
    public boolean isPauseScreen() { return false; }
}