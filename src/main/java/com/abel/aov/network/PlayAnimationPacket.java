package com.abel.aov.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record PlayAnimationPacket(ResourceLocation animationId) implements CustomPacketPayload {

    public static final Type<PlayAnimationPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("aov", "play_animation")
    );

    public static final StreamCodec<FriendlyByteBuf, PlayAnimationPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public PlayAnimationPacket decode(FriendlyByteBuf buf) {
                    return new PlayAnimationPacket(ResourceLocation.parse(buf.readUtf()));
                }

                @Override
                public void encode(FriendlyByteBuf buf, PlayAnimationPacket packet) {
                    buf.writeUtf(packet.animationId().toString());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}