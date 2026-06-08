package com.abel.aov.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

import java.util.Optional;
import java.util.UUID;

public record LockTargetPacket(Optional<UUID> targetUUID) implements CustomPacketPayload {

    public static final Type<LockTargetPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("aov", "lock_target")
    );

    public static final StreamCodec<FriendlyByteBuf, LockTargetPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public LockTargetPacket decode(FriendlyByteBuf buf) {
                    boolean has = buf.readBoolean();
                    return new LockTargetPacket(has ? Optional.of(buf.readUUID()) : Optional.empty());
                }

                @Override
                public void encode(FriendlyByteBuf buf, LockTargetPacket packet) {
                    buf.writeBoolean(packet.targetUUID().isPresent());
                    packet.targetUUID().ifPresent(buf::writeUUID);
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}