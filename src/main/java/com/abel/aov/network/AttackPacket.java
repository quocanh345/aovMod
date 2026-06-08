package com.abel.aov.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record AttackPacket(boolean isMoving) implements CustomPacketPayload {

    public static final Type<AttackPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("aov", "attack_packet")
    );

    public static final StreamCodec<FriendlyByteBuf, AttackPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public AttackPacket decode(FriendlyByteBuf buf) {
                    return new AttackPacket(buf.readBoolean());
                }

                @Override
                public void encode(FriendlyByteBuf buf, AttackPacket packet) {
                    buf.writeBoolean(packet.isMoving());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}