package com.abel.aov.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncSkillDataPacket(
        int cd1, int cd2, int cd3,
        int superEnhancedTicks,
        int superEnhancedMax,
        boolean isEnhanced,
        boolean isSuperEnhanced,
        int muradStackCount,
        boolean muradSkill3Unlocked,
        int muradWindowTicks,
        int muradWindowMax,
        int muradUnlockTicks
) implements CustomPacketPayload {

    public static final Type<SyncSkillDataPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("aov", "sync_skill_data")
    );

    public static final StreamCodec<FriendlyByteBuf, SyncSkillDataPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public SyncSkillDataPacket decode(FriendlyByteBuf buf) {
                    return new SyncSkillDataPacket(
                            buf.readVarInt(), buf.readVarInt(), buf.readVarInt(),
                            buf.readVarInt(), buf.readVarInt(),
                            buf.readBoolean(), buf.readBoolean(),
                            buf.readVarInt(), buf.readBoolean(),
                            buf.readVarInt(), buf.readVarInt(),
                            buf.readVarInt()
                    );
                }

                @Override
                public void encode(FriendlyByteBuf buf, SyncSkillDataPacket packet) {
                    buf.writeVarInt(packet.cd1());
                    buf.writeVarInt(packet.cd2());
                    buf.writeVarInt(packet.cd3());
                    buf.writeVarInt(packet.superEnhancedTicks());
                    buf.writeVarInt(packet.superEnhancedMax());
                    buf.writeBoolean(packet.isEnhanced());
                    buf.writeBoolean(packet.isSuperEnhanced());
                    buf.writeVarInt(packet.muradStackCount());
                    buf.writeBoolean(packet.muradSkill3Unlocked());
                    buf.writeVarInt(packet.muradWindowTicks());
                    buf.writeVarInt(packet.muradWindowMax());
                    buf.writeVarInt(packet.muradUnlockTicks());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}
