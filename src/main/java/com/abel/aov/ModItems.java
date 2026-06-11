package com.abel.aov;

import com.abel.aov.item.FlorentinoBladeItem;
import com.abel.aov.item.FlorentinoHiltItem;
import com.abel.aov.item.FlorentinoSphreItem;
import com.abel.aov.item.FlorentinoSwordItem;
import com.abel.aov.item.MuradSwordItem;
import com.abel.aov.item.armor.FlorentinoArmorItem;
import com.abel.aov.item.armor.MuradArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {

    // Tạo DeferredRegister cho items [citation:1]
    public static final DeferredRegister.Items ITEMS =
            DeferredRegister.createItems(AovMod.MODID);

    // Đăng ký thanh kiếm - DÙNG LAMBDA để truyền tham số [citation:1]
    public static final DeferredItem<FlorentinoSwordItem> FLORENTINO_SWORD =
            ITEMS.register("florentino_sword", FlorentinoSwordItem::new);

    //chuôi kiếm
    public static final DeferredItem<FlorentinoHiltItem> FLORENTINO_HILT =
            ITEMS.register("florentino_hilt", FlorentinoHiltItem::new);

    //lưỡi kiếm
    public static final DeferredItem<FlorentinoBladeItem> FLORENTINO_BLADE =
            ITEMS.register("florentino_blade", FlorentinoBladeItem::new);
    // khối cầu flo
    public static final DeferredItem<FlorentinoSphreItem> FLORENTINO_SPHRE =
            ITEMS.register("florentino_sphre", FlorentinoSphreItem::new);

    public static final DeferredItem<FlorentinoArmorItem> FLORENTINO_HELMET =
            ITEMS.register("florentino_helmet",
                    () -> new FlorentinoArmorItem(ArmorItem.Type.HELMET));

    public static final DeferredItem<FlorentinoArmorItem> FLORENTINO_CHESTPLATE =
            ITEMS.register("florentino_chestplate",
                    () -> new FlorentinoArmorItem(ArmorItem.Type.CHESTPLATE));

    public static final DeferredItem<FlorentinoArmorItem> FLORENTINO_LEGGINGS =
            ITEMS.register("florentino_leggings",
                    () -> new FlorentinoArmorItem(ArmorItem.Type.LEGGINGS));

    public static final DeferredItem<FlorentinoArmorItem> FLORENTINO_BOOTS =
            ITEMS.register("florentino_boots",
                    () -> new FlorentinoArmorItem(ArmorItem.Type.BOOTS));

    // ── Murad ─────────────────────────────────────────────────────────────────

    public static final DeferredItem<MuradSwordItem> MURAD_SWORD =
            ITEMS.register("murad_sword", MuradSwordItem::new);

    public static final DeferredItem<MuradArmorItem> MURAD_HELMET =
            ITEMS.register("murad_helmet",
                    () -> new MuradArmorItem(ArmorItem.Type.HELMET));

    public static final DeferredItem<MuradArmorItem> MURAD_CHESTPLATE =
            ITEMS.register("murad_chestplate",
                    () -> new MuradArmorItem(ArmorItem.Type.CHESTPLATE));

    public static final DeferredItem<MuradArmorItem> MURAD_LEGGINGS =
            ITEMS.register("murad_leggings",
                    () -> new MuradArmorItem(ArmorItem.Type.LEGGINGS));

    public static final DeferredItem<MuradArmorItem> MURAD_BOOTS =
            ITEMS.register("murad_boots",
                    () -> new MuradArmorItem(ArmorItem.Type.BOOTS));
}