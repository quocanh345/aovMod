package com.abel.aov.entity;

import com.abel.aov.AovSkillConfig;
import com.abel.aov.skill.PlayerSkillData;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;

import java.util.List;
import java.util.UUID;

public class FlorentinoOrbEntity extends Entity {

    private int ticksAlive = 0;
    private UUID shooterUUID;

    public FlorentinoOrbEntity(EntityType<? extends Entity> type, Level level) {
        super(type, level);
    }

    public FlorentinoOrbEntity(Level level, double x, double y, double z, UUID shooterUUID) {
        super(ModEntities.FLORENTINO_ORB.get(), level);
        this.setPos(x, y, z);
        this.shooterUUID = shooterUUID;
        this.noPhysics = true;
        this.setGlowingTag(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        ticksAlive++;

        // Particle xoay
        if (this.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            double angle = (ticksAlive * 15) * Math.PI / 180.0;
            double r = 0.5;
            double py = this.getY() + 0.5;

            // Tăng từ 1 → 5 particle mỗi lần
            serverLevel.sendParticles(
                    net.minecraft.core.particles.ParticleTypes.ENCHANT,
                    this.getX() + r * Math.cos(angle), py,
                    this.getZ() + r * Math.sin(angle),
                    5, 0.1, 0.1, 0.1, 0.05  // count=5, offset nhỏ để tạo cụm
            );
            serverLevel.sendParticles(
                    net.minecraft.core.particles.ParticleTypes.ENCHANT,
                    this.getX() - r * Math.cos(angle), py,
                    this.getZ() - r * Math.sin(angle),
                    5, 0.1, 0.1, 0.1, 0.05
            );
        }

        // Hết thời gian
        if (ticksAlive >= AovSkillConfig.CONFIG.orbLifetimeTicks.get()) {
            this.discard();
            return;
        }

        // Kiểm tra player chạm vào
        AABB hitbox = this.getBoundingBox().inflate(0.8);
        List<Player> players = this.level().getEntitiesOfClass(Player.class, hitbox);

        for (Player player : players) {
            if (player instanceof ServerPlayer serverPlayer) {
                if (shooterUUID != null && serverPlayer.getUUID().equals(shooterUUID)) {
                    PlayerSkillData.grantEnhancedState(serverPlayer);

                    // Kéo dài super enhanced nếu đang active
                    if (PlayerSkillData.isSuperEnhanced(serverPlayer)) {
                        PlayerSkillData.extendSuperEnhanced(serverPlayer);
                    }
                    // Reset hoặc giảm CD skill 2 theo config
                    int reduce = AovSkillConfig.CONFIG.skill2CooldownReduceOnOrb.get();
                    if (reduce == 0) {
                        PlayerSkillData.setCooldown(serverPlayer, 2, 0);
                    } else {
                        PlayerSkillData.reduceCooldown(serverPlayer, 2, reduce);
                    }

                    this.discard();
                    return;
                }
            }
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        ticksAlive = tag.getInt("TicksAlive");
        if (tag.hasUUID("ShooterUUID")) {
            shooterUUID = tag.getUUID("ShooterUUID");
        }
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("TicksAlive", ticksAlive);
        if (shooterUUID != null) {
            tag.putUUID("ShooterUUID", shooterUUID);
        }
    }
}