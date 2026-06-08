package com.abel.aov.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SkillPacket(int skillId, boolean isMoving) implements CustomPacketPayload {

    public static final Type<SkillPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("aov", "skill_packet")
    );

    public static final StreamCodec<FriendlyByteBuf, SkillPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public SkillPacket decode(FriendlyByteBuf buf) {
                    return new SkillPacket(buf.readVarInt(), buf.readBoolean());
                }

                @Override
                public void encode(FriendlyByteBuf buf, SkillPacket packet) {
                    buf.writeVarInt(packet.skillId());
                    buf.writeBoolean(packet.isMoving());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}