package com.abel.aov.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.ArrayList;
import java.util.List;

public record SyncEquipmentPacket(List<String> itemIds) implements CustomPacketPayload {

    public static final Type<SyncEquipmentPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("aov", "sync_equipment")
    );

    public static final StreamCodec<FriendlyByteBuf, SyncEquipmentPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public SyncEquipmentPacket decode(FriendlyByteBuf buf) {
                    int size = buf.readVarInt();
                    List<String> ids = new ArrayList<>();
                    for (int i = 0; i < size; i++) ids.add(buf.readUtf());
                    return new SyncEquipmentPacket(ids);
                }

                @Override
                public void encode(FriendlyByteBuf buf, SyncEquipmentPacket packet) {
                    buf.writeVarInt(packet.itemIds().size());
                    packet.itemIds().forEach(buf::writeUtf);
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() { return TYPE; }
}