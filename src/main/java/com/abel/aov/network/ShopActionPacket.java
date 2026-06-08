package com.abel.aov.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record ShopActionPacket(
        String action,    // "buy", "sell", "unequip"
        String itemId,    // resource location của item
        int slotIndex     // slot index (chỉ dùng cho unequip/sell)
) implements CustomPacketPayload {

    public static final Type<ShopActionPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("aov", "shop_action")
    );

    public static final StreamCodec<FriendlyByteBuf, ShopActionPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public ShopActionPacket decode(FriendlyByteBuf buf) {
                    return new ShopActionPacket(
                            buf.readUtf(), buf.readUtf(), buf.readVarInt());
                }

                @Override
                public void encode(FriendlyByteBuf buf, ShopActionPacket packet) {
                    buf.writeUtf(packet.action());
                    buf.writeUtf(packet.itemId());
                    buf.writeVarInt(packet.slotIndex());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}