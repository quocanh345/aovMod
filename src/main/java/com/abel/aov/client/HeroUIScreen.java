package com.abel.aov.client;

import com.abel.aov.network.ShopActionPacket;
import com.abel.aov.shop.ModShopItems;
import com.abel.aov.shop.ShopItem;
import com.abel.aov.stat.StatModifier;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;
import java.util.Map;

public class HeroUIScreen extends Screen {

    // Thu nhỏ 0.9 so với trước (400x260 * 0.9)
    private static final int GUI_W = 360;
    private static final int GUI_H = 234;
    private static final int TAB_W = 72;
    private static final int TAB_H = 18;
    private static final int PAD = 5;
    private static final int LINE = 13;
    private static final String[] TAB_NAMES = {"Stats", "Hero", "Shop"};

    // Shop layout — danh sách chiếm 2/3
    private static final int LIST_W = (int)(GUI_W * 2.0 / 3);
    private static final int DESC_W = GUI_W - LIST_W - PAD;
    private static final int SLOT_SZ = 18;

    // Grid icon
    private static final int ICON_SIZE = 24;
    private static final int ICON_GAP = 6;
    private static final int ICONS_PER_ROW = 4;

    private int gx, gy;
    private int currentTab = 0;
    private ShopItem selectedItem = null;
    private int selectedSlotIndex = -1;
    private boolean selectedFromSlot = false;

    private static final List<ShopItem> SHOP_ITEMS = List.of(
            ModShopItems.NANH_FENRIR.get(),
            ModShopItems.GOD_SWORD.get(),
            ModShopItems.THE_DEATH_SCYTHE.get(),
            ModShopItems.LOVING_LONGINUS.get(),
            ModShopItems.LOST_SHIELD.get(),
            ModShopItems.DEMON_SWORD.get(),
            ModShopItems.ARMOR_OF_AGONY.get(),
            ModShopItems.ICY_CLOAK.get(),
            ModShopItems.COMPLEX_SWORD.get(),
            ModShopItems.SWORD_SHIELD.get(),
            ModShopItems.LEGENDARY_SHIELD.get(),
            ModShopItems.MURAMASA_SWORD.get(),
            ModShopItems.STORM_TWIN_BLADES.get()
    );

    public HeroUIScreen() {
        super(Component.literal("AoV"));
    }

    @Override
    protected void init() {
        gx = (width - GUI_W) / 2;
        gy = (height - GUI_H) / 2;
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float pt) {
        this.renderBackground(g, mx, my, pt);

        g.fill(gx, gy, gx + GUI_W, gy + GUI_H, 0xFF1A1A1A);
        g.renderOutline(gx, gy, GUI_W, GUI_H, 0xFF888888);

        renderTabs(g, mx, my);

        switch (currentTab) {
            case 0 -> renderStats(g);
            case 1 -> renderHero(g);
            case 2 -> renderShopTab(g, mx, my);
        }
    }

    // ── Tabs ──────────────────────────────────────────────────────────────────

    private void renderTabs(GuiGraphics g, int mx, int my) {
        for (int i = 0; i < TAB_NAMES.length; i++) {
            int tx = gx + i * TAB_W;
            int ty = gy - TAB_H;
            boolean sel = currentTab == i;
            boolean hov = mx >= tx && mx <= tx + TAB_W && my >= ty && my <= ty + TAB_H;

            g.fill(tx, ty, tx + TAB_W, ty + TAB_H,
                    sel ? 0xFF2A2A2A : hov ? 0xFF252525 : 0xFF1F1F1F);
            g.renderOutline(tx, ty, TAB_W, TAB_H, sel ? 0xFF888888 : 0xFF555555);
            if (sel) g.fill(tx + 1, ty + TAB_H - 2, tx + TAB_W - 1, ty + TAB_H, 0xFFFFD700);
            g.drawCenteredString(font, TAB_NAMES[i], tx + TAB_W / 2, ty + 5,
                    sel ? 0xFFFFD700 : hov ? 0xFFCCCCCC : 0xFF888888);
        }
    }

    // ── Stats Tab ─────────────────────────────────────────────────────────────

    private void renderStats(GuiGraphics g) {
        int x1 = gx + PAD * 2;
        int x2 = gx + GUI_W / 2 + PAD;
        int y = gy + PAD * 2;

        g.drawString(font, "§e⚔ Offensive", x1, y, 0xFFFFFFFF); y += LINE;
        g.drawString(font, "Phys Dmg:  §a" + fmt(HeroUIData.physicalDamage), x1, y, 0xFFCCCCCC); y += LINE;
        g.drawString(font, "Magic Dmg: §9" + fmt(HeroUIData.magicDamage),    x1, y, 0xFFCCCCCC); y += LINE;
        g.drawString(font, "Crit Rate: §e" + fmtP(HeroUIData.critRate),      x1, y, 0xFFCCCCCC); y += LINE;
        g.drawString(font, "Crit Dmg:  §e" + fmtP(HeroUIData.critDamage),    x1, y, 0xFFCCCCCC); y += LINE;
        g.drawString(font, "Lifesteal: §c" + fmtP(HeroUIData.lifesteal),     x1, y, 0xFFCCCCCC);

        y = gy + PAD * 2;
        g.drawString(font, "§b🛡 Defensive", x2, y, 0xFFFFFFFF); y += LINE;
        g.drawString(font, "Armor:     §7" + fmt(HeroUIData.armor),              x2, y, 0xFFCCCCCC); y += LINE;
        g.drawString(font, "Mag Res:   §9" + fmt(HeroUIData.magicResist),        x2, y, 0xFFCCCCCC); y += LINE;
        g.drawString(font, "CDR:       §a" + fmtP(HeroUIData.cooldownReduction), x2, y, 0xFFCCCCCC); y += LINE;
        g.drawString(font, "Mov Spd:   §e+" + String.format("%.2f", HeroUIData.movementSpeed), x2, y, 0xFFCCCCCC);
    }

    // ── Hero Tab ──────────────────────────────────────────────────────────────

    private void renderHero(GuiGraphics g) {
        int cx = gx + GUI_W / 2;
        int cy = gy + GUI_H / 2;
        if (HeroUIData.heroId == null || HeroUIData.heroId.isEmpty()) {
            g.drawCenteredString(font, "§cNo hero active", cx, cy - 8, 0xFFFFFFFF);
            g.drawCenteredString(font, "§7Wear a full hero set to activate", cx, cy + 8, 0xFFAAAAAA);
        } else {
            g.drawCenteredString(font, "§6Hero: §e" + HeroUIData.heroId.toUpperCase(), cx, cy - 8, 0xFFFFFFFF);
            g.drawCenteredString(font, "§aFull set active", cx, cy + 8, 0xFFFFFFFF);
        }
    }

    // ── Shop Tab ──────────────────────────────────────────────────────────────

    private void renderShopTab(GuiGraphics g, int mx, int my) {
        int listH = GUI_H - SLOT_SZ - 14;
        int descX = gx + LIST_W + PAD;

        // List panel (2/3 chiều rộng)
        g.fill(gx + PAD, gy + PAD, gx + LIST_W, gy + listH, 0xFF111122);
        g.renderOutline(gx + PAD, gy + PAD, LIST_W - PAD, listH - PAD, 0xFF444466);
        g.drawString(font, "§6Items", gx + PAD * 2, gy + PAD + 3, 0xFFFFFFFF);

        // Grid icon
        int gridStartX = gx + PAD * 2;
        int gridStartY = gy + PAD + 16;

        for (int i = 0; i < SHOP_ITEMS.size(); i++) {
            ShopItem item = SHOP_ITEMS.get(i);
            int col = i % ICONS_PER_ROW;
            int row = i / ICONS_PER_ROW;
            int ix = gridStartX + col * (ICON_SIZE + ICON_GAP);
            int iy = gridStartY + row * (ICON_SIZE + ICON_GAP);

            boolean sel = selectedItem == item && !selectedFromSlot;
            boolean hov = mx >= ix - 2 && mx <= ix + ICON_SIZE + 2
                    && my >= iy - 2 && my <= iy + ICON_SIZE + 2;

            // Highlight
            if (sel)
                g.fill(ix - 2, iy - 2, ix + ICON_SIZE + 2, iy + ICON_SIZE + 2, 0xFF334433);
            else if (hov)
                g.fill(ix - 2, iy - 2, ix + ICON_SIZE + 2, iy + ICON_SIZE + 2, 0xFF2A2A2A);

            // Border slot
            g.renderOutline(ix - 2, iy - 2, ICON_SIZE + 4, ICON_SIZE + 4,
                    sel ? 0xFF88CC88 : 0xFF555555);

            // Render icon item
            g.renderItem(new ItemStack(item), ix + (ICON_SIZE - 16) / 2, iy + (ICON_SIZE - 16) / 2);
        }

        // Slot panel
        int slotPanelY = gy + listH + 2;
        int slotPanelH = GUI_H - listH - PAD * 2 - 2;
        g.fill(gx + PAD, slotPanelY, gx + LIST_W, slotPanelY + slotPanelH, 0xFF112211);
        g.renderOutline(gx + PAD, slotPanelY, LIST_W - PAD, slotPanelH, 0xFF446644);
        g.drawString(font, "§bSlots", gx + PAD * 2, slotPanelY + 3, 0xFFFFFFFF);

        int slotY = slotPanelY + 14;
        for (int i = 0; i < 6; i++) {
            int sx = gx + PAD + 2 + i * (SLOT_SZ + 4);
            boolean slotSel = selectedFromSlot && selectedSlotIndex == i;
            boolean slotHov = mx >= sx && mx <= sx + SLOT_SZ
                    && my >= slotY && my <= slotY + SLOT_SZ;
            g.fill(sx, slotY, sx + SLOT_SZ, slotY + SLOT_SZ, 0xFF0A0A0A);
            g.renderOutline(sx, slotY, SLOT_SZ, SLOT_SZ,
                    slotSel ? 0xFFFFD700 : slotHov ? 0xFFAAAAAA : 0xFF555555);

            // Hiện icon nếu có đồ
            if (i < HeroUIData.equippedItemIds.size()) {
                String itemId = HeroUIData.equippedItemIds.get(i);
                if (!itemId.isEmpty()) {
                    net.minecraft.world.item.Item item =
                            net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                                    net.minecraft.resources.ResourceLocation.parse(itemId));
                    g.renderItem(new net.minecraft.world.item.ItemStack(item),
                            sx + (SLOT_SZ - 16) / 2, slotY + (SLOT_SZ - 16) / 2);
                } else {
                    // Slot trống — hiện số
                    g.drawCenteredString(font, String.valueOf(i + 1),
                            sx + SLOT_SZ / 2, slotY + 5, 0xFF444444);
                }
            }
        }
        // Description panel (1/3 còn lại, chữ nhỏ)
        g.fill(descX, gy + PAD, descX + DESC_W, gy + GUI_H - PAD, 0xFF111111);
        g.renderOutline(descX, gy + PAD, DESC_W, GUI_H - PAD * 2, 0xFF444444);

        if (selectedItem == null) {
            g.drawCenteredString(font, "§7Select",
                    descX + DESC_W / 2, gy + GUI_H / 2 - 4, 0xFF888888);
            return;
        }

        int dy = gy + PAD + 4;

        // Tên item
        // Wrap tên nếu dài
        g.drawWordWrap(font,
                Component.literal("§e" + selectedItem.getDisplayName()),
                descX + 3, dy, DESC_W - 6, 0xFFFFFFFF);
        dy += LINE + 2;

        // Mô tả ngắn
        g.drawWordWrap(font,
                Component.literal("§7" + selectedItem.getItemDescription()),
                descX + 3, dy, DESC_W - 6, 0xFF999999);
        dy += LINE * 2;

        // Stats nhỏ
        StatModifier m = selectedItem.getStatModifier();
        if (m.physicalDamage > 0)    { g.drawString(font, "§a+" +(int)m.physicalDamage+" Phys",   descX+3, dy, 0xFFCCCCCC); dy+=LINE; }
        if (m.magicDamage > 0)       { g.drawString(font, "§9+" +(int)m.magicDamage+" Magic",     descX+3, dy, 0xFFCCCCCC); dy+=LINE; }
        if (m.armor > 0)             { g.drawString(font, "§7+" +(int)m.armor+" Armor",           descX+3, dy, 0xFFCCCCCC); dy+=LINE; }
        if (m.magicResist > 0)       { g.drawString(font, "§9+" +(int)m.magicResist+" MR",        descX+3, dy, 0xFFCCCCCC); dy+=LINE; }
        if (m.critRate > 0)          { g.drawString(font, "§e+"+fmtP(m.critRate)+" Crit",         descX+3, dy, 0xFFCCCCCC); dy+=LINE; }
        if (m.critDamage > 0)        { g.drawString(font, "§e+"+fmtP(m.critDamage)+" CDmg",       descX+3, dy, 0xFFCCCCCC); dy+=LINE; }
        if (m.lifesteal > 0)         { g.drawString(font, "§c+"+fmtP(m.lifesteal)+" LS",          descX+3, dy, 0xFFCCCCCC); dy+=LINE; }
        if (m.cooldownReduction > 0) { g.drawString(font, "§a+"+fmtP(m.cooldownReduction)+" CDR", descX+3, dy, 0xFFCCCCCC); dy+=LINE; }
        if (m.maxHPBonus > 0)        { g.drawString(font, "§c+"+  (int)m.maxHPBonus+" HP",        descX+3, dy, 0xFFCCCCCC); dy+=LINE; }
        if (m.attackSpeedBonus > 0)  { g.drawString(font, "§a+"+fmtP(m.attackSpeedBonus)+" AS",   descX+3, dy, 0xFFCCCCCC); dy+=LINE; }

        dy += 3;
        // Cost
        g.drawString(font, "§6Cost:", descX + 3, dy, 0xFFFFFFFF); dy += LINE;
        for (Map.Entry<net.minecraft.world.item.Item, Integer> e : selectedItem.getCost().entrySet()) {
            g.drawString(font,
                    "§f" + e.getValue() + "x §7" +
                            BuiltInRegistries.ITEM.getKey(e.getKey()).getPath().replace("_", " "),
                    descX + 3, dy, 0xFFCCCCCC);
            dy += LINE;
        }
        g.drawString(font, "§d" + selectedItem.getExpCost() + "lvl",
                descX + 3, dy, 0xFFCCCCCC);
        dy += LINE + 4;

        // Buttons
        int btnW = DESC_W - 6;
        if (!selectedFromSlot) {
            boolean hovBuy = mx >= descX + 3 && mx <= descX + 3 + btnW
                    && my >= dy && my <= dy + 12;
            g.fill(descX + 3, dy, descX + 3 + btnW, dy + 12,
                    hovBuy ? 0xFF226622 : 0xFF164416);
            g.renderOutline(descX + 3, dy, btnW, 12, 0xFF44AA44);
            g.drawCenteredString(font, "§aBuy", descX + 3 + btnW / 2, dy + 2, 0xFFFFFFFF);
        } else {
            int half = (btnW - 2) / 2;
            boolean hovSell = mx >= descX + 3 && mx <= descX + 3 + half
                    && my >= dy && my <= dy + 12;
            g.fill(descX + 3, dy, descX + 3 + half, dy + 12,
                    hovSell ? 0xFF662222 : 0xFF441414);
            g.renderOutline(descX + 3, dy, half, 12, 0xFFAA4444);
            g.drawCenteredString(font, "§cSell", descX + 3 + half / 2, dy + 2, 0xFFFFFFFF);

            boolean hovUneq = mx >= descX + 3 + half + 2 && mx <= descX + 3 + btnW
                    && my >= dy && my <= dy + 12;
            g.fill(descX + 3 + half + 2, dy, descX + 3 + btnW, dy + 12,
                    hovUneq ? 0xFF444444 : 0xFF2A2A2A);
            g.renderOutline(descX + 3 + half + 2, dy, half, 12, 0xFF666666);
            g.drawCenteredString(font, "§7Uneq",
                    descX + 3 + half + 2 + half / 2, dy + 2, 0xFFFFFFFF);
        }
    }

    // ── Mouse Click ───────────────────────────────────────────────────────────

    @Override
    public boolean mouseClicked(double mx, double my, int button) {
        for (int i = 0; i < TAB_NAMES.length; i++) {
            int tx = gx + i * TAB_W;
            int ty = gy - TAB_H;
            if (mx >= tx && mx <= tx + TAB_W && my >= ty && my <= ty + TAB_H) {
                currentTab = i;
                return true;
            }
        }

        if (currentTab == 2) {
            int listH = GUI_H - SLOT_SZ - 14;
            int descX = gx + LIST_W + PAD;

            // Click grid icon
            int gridStartX = gx + PAD * 2;
            int gridStartY = gy + PAD + 16;
            for (int i = 0; i < SHOP_ITEMS.size(); i++) {
                int col = i % ICONS_PER_ROW;
                int row = i / ICONS_PER_ROW;
                int ix = gridStartX + col * (ICON_SIZE + ICON_GAP);
                int iy = gridStartY + row * (ICON_SIZE + ICON_GAP);
                if (mx >= ix - 2 && mx <= ix + ICON_SIZE + 2
                        && my >= iy - 2 && my <= iy + ICON_SIZE + 2) {
                    selectedItem = SHOP_ITEMS.get(i);
                    selectedFromSlot = false;
                    selectedSlotIndex = -1;
                    return true;
                }
            }

            // Click slots
            int slotY = gy + listH + 16;
            for (int i = 0; i < 6; i++) {
                int sx = gx + PAD + 2 + i * (SLOT_SZ + 4);
                if (mx >= sx && mx <= sx + SLOT_SZ && my >= slotY && my <= slotY + SLOT_SZ) {
                    selectedSlotIndex = i;
                    selectedFromSlot = true;
                    // Populate selectedItem from the equipped slot so description + buttons render
                    selectedItem = null;
                    if (i < HeroUIData.equippedItemIds.size()) {
                        String itemId = HeroUIData.equippedItemIds.get(i);
                        if (!itemId.isEmpty()) {
                            net.minecraft.world.item.Item itm =
                                    net.minecraft.core.registries.BuiltInRegistries.ITEM.get(
                                            net.minecraft.resources.ResourceLocation.parse(itemId));
                            if (itm instanceof ShopItem si) selectedItem = si;
                        }
                    }
                    return true;
                }
            }

            // Click buttons
            if (selectedItem != null) {
                int dy = gy + PAD + 4 + LINE + 2 + LINE * 2;
                StatModifier m = selectedItem.getStatModifier();
                if (m.physicalDamage > 0)    dy += LINE;
                if (m.magicDamage > 0)       dy += LINE;
                if (m.armor > 0)             dy += LINE;
                if (m.magicResist > 0)       dy += LINE;
                if (m.critRate > 0)          dy += LINE;
                if (m.critDamage > 0)        dy += LINE;
                if (m.lifesteal > 0)         dy += LINE;
                if (m.cooldownReduction > 0) dy += LINE;
                if (m.maxHPBonus > 0)        dy += LINE;
                if (m.attackSpeedBonus > 0)  dy += LINE;
                dy += 3 + LINE + selectedItem.getCost().size() * LINE + LINE + 4;

                int btnW = DESC_W - 6;
                int half = (btnW - 2) / 2;

                if (!selectedFromSlot) {
                    if (mx >= descX + 3 && mx <= descX + 3 + btnW
                            && my >= dy && my <= dy + 12) {
                        String itemId = BuiltInRegistries.ITEM.getKey(selectedItem).toString();
                        PacketDistributor.sendToServer(
                                new ShopActionPacket("buy", itemId, -1));
                        return true;
                    }
                } else {
                    if (mx >= descX + 3 && mx <= descX + 3 + half
                            && my >= dy && my <= dy + 12) {
                        PacketDistributor.sendToServer(
                                new ShopActionPacket("sell", "", selectedSlotIndex));
                        return true;
                    }
                    if (mx >= descX + 3 + half + 2 && mx <= descX + 3 + btnW
                            && my >= dy && my <= dy + 12) {
                        PacketDistributor.sendToServer(
                                new ShopActionPacket("unequip", "", selectedSlotIndex));
                        return true;
                    }
                }
            }
        }

        return super.mouseClicked(mx, my, button);
    }

    private static String fmt(double v)  { return String.format("%.0f", v); }
    private static String fmtP(double v) { return String.format("%.0f%%", v * 100); }

    @Override
    public boolean isPauseScreen() { return false; }
}