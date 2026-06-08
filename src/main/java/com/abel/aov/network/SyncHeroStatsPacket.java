package com.abel.aov.network;

import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

public record SyncHeroStatsPacket(
        double physicalDamage,
        double magicDamage,
        double armor,
        double magicResist,
        double critRate,
        double critDamage,
        double lifesteal,
        double cooldownReduction,
        double movementSpeed,
        String heroId
) implements CustomPacketPayload {

    public static final Type<SyncHeroStatsPacket> TYPE = new Type<>(
            ResourceLocation.fromNamespaceAndPath("aov", "sync_hero_stats")
    );

    public static final StreamCodec<FriendlyByteBuf, SyncHeroStatsPacket> STREAM_CODEC =
            new StreamCodec<>() {
                @Override
                public SyncHeroStatsPacket decode(FriendlyByteBuf buf) {
                    return new SyncHeroStatsPacket(
                            buf.readDouble(), buf.readDouble(),
                            buf.readDouble(), buf.readDouble(),
                            buf.readDouble(), buf.readDouble(),
                            buf.readDouble(), buf.readDouble(),
                            buf.readDouble(), buf.readUtf()
                    );
                }

                @Override
                public void encode(FriendlyByteBuf buf, SyncHeroStatsPacket packet) {
                    buf.writeDouble(packet.physicalDamage());
                    buf.writeDouble(packet.magicDamage());
                    buf.writeDouble(packet.armor());
                    buf.writeDouble(packet.magicResist());
                    buf.writeDouble(packet.critRate());
                    buf.writeDouble(packet.critDamage());
                    buf.writeDouble(packet.lifesteal());
                    buf.writeDouble(packet.cooldownReduction());
                    buf.writeDouble(packet.movementSpeed());
                    buf.writeUtf(packet.heroId());
                }
            };

    @Override
    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }
}