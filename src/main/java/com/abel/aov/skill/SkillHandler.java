package com.abel.aov.skill;

import com.abel.aov.AovSkillConfig;
import com.abel.aov.damage.DamageCalculator;
import com.abel.aov.damage.DamageType;
import com.abel.aov.entity.FlorentinoOrbEntity;
import com.abel.aov.entity.FlorentinoProjEntity;
import com.abel.aov.item.FlorentinoSwordItem;
import com.abel.aov.shop.PassiveHandler;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

public class SkillHandler {

    // ── Skill 1 ──────────────────────────────────────────────────────────────

    public static void useSkill1(ServerPlayer player) {
        if (!(player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;
        if (PlayerSkillData.isOnCooldown(player, 1)) return;

        PlayerSkillData.freezePlayer(player);
        DelayedTaskQueue.schedule(10, () -> PlayerSkillData.unfreezePlayer(player));

        FlorentinoProjEntity proj = new FlorentinoProjEntity(player, player.level());
        proj.shootFromRotation(player, player.getXRot(), player.getYRot(), 0f,
                AovSkillConfig.CONFIG.skill1ProjSpeed.get().floatValue(), 0f);
        player.level().addFreshEntity(proj);

        PlayerSkillData.setCooldown(player, 1, AovSkillConfig.CONFIG.skill1Cooldown.get());
        com.abel.aov.shop.PassiveHandler.onSkillUsed(player);
        com.abel.aov.shop.PassiveHandler.applyIcyCloak(player);
    }

    // ── Skill 2 ──────────────────────────────────────────────────────────────

    public static void useSkill2(ServerPlayer player, boolean isMoving) {
        if (!(player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;
        if (PlayerSkillData.isOnCooldown(player, 2)) return;

        LivingEntity target = findNearestTarget(player, AovSkillConfig.CONFIG.skill2Range.get());
        if (target == null) return;

        // Gửi animation về client
        net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                new com.abel.aov.network.PlayAnimationPacket(
                        net.minecraft.resources.ResourceLocation.fromNamespaceAndPath("aov", "skill2")
                )
        );

        // Nhát 1 ngay lập tức
        dealArmorIgnoringDamage(player, target);

        if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            java.util.UUID targetUUID = target.getUUID();

            PlayerSkillData.freezePlayer(player);
            DelayedTaskQueue.schedule(AovSkillConfig.CONFIG.skill2HitIntervalTicks.get(), () -> {
                PlayerSkillData.unfreezePlayer(player);

                // Nhát 2
                net.minecraft.world.entity.Entity found = serverLevel.getEntity(targetUUID);
                if (found instanceof LivingEntity livingTarget
                        && livingTarget.isAlive()
                        && player.isAlive()) {
                    dealArmorIgnoringDamage(player, livingTarget);
                }

                // Dash nếu đang giữ phím
                if (isMoving) {
                    // Tắt collision với entity trong lúc dash
                    player.noPhysics = true;
                    Vec3 look = player.getLookAngle().normalize()
                            .scale(AovSkillConfig.CONFIG.skill2DashDistance.get());
                    player.setDeltaMovement(look.x, 0.1, look.z);
                    player.hurtMarked = true;

                    // Bật lại sau 10 ticks
                    DelayedTaskQueue.schedule(10, () -> player.noPhysics = false);
                }

                // Giảm CD skill 1
                PlayerSkillData.reduceCooldown(player, 1,
                        AovSkillConfig.CONFIG.skill1ReduceBySkill2Ticks.get());
            });
        }

        PlayerSkillData.setCooldown(player, 2, AovSkillConfig.CONFIG.skill2Cooldown.get());
        com.abel.aov.shop.PassiveHandler.onSkillUsed(player);
        com.abel.aov.shop.PassiveHandler.applyIcyCloak(player);
    }

    // ── Skill 3 ──────────────────────────────────────────────────────────────

    public static void useSkill3(ServerPlayer player) {
        if (!(player.getMainHandItem().getItem() instanceof FlorentinoSwordItem)) return;
        if (PlayerSkillData.isOnCooldown(player, 3)) return;

        PlayerSkillData.freezePlayer(player);

        double dashDistance = AovSkillConfig.CONFIG.skill3DashDistance.get();
        double shortDash = AovSkillConfig.CONFIG.skill3DashShortDistance.get();

        Vec3 look = player.getLookAngle();
        Vec3 dashDir = new Vec3(look.x, 0, look.z).normalize();

        DelayedTaskQueue.schedule(6, () -> {
            if (!player.isAlive()) {
                PlayerSkillData.unfreezePlayer(player);
                return;
            }

            if (!(player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel)) return;

            net.minecraft.world.phys.AABB dashBox = player.getBoundingBox()
                    .expandTowards(dashDir.scale(dashDistance)).inflate(0.5);

            java.util.List<LivingEntity> mobs = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, dashBox,
                    e -> e != player && e.isAlive()
            );

            PlayerSkillData.unfreezePlayer(player);

            if (!mobs.isEmpty()) {
                // Va chạm mob
                LivingEntity firstMob = mobs.get(0);
                player.teleportTo(firstMob.getX(), firstMob.getY(), firstMob.getZ());
                PlayerSkillData.grantSuperEnhanced(player);
                spawnOrbs(firstMob, player);

                DelayedTaskQueue.schedule(1, () -> {
                    Vec3 currentLook = player.getLookAngle();
                    Vec3 shortDir = new Vec3(currentLook.x, 0, currentLook.z).normalize();
                    player.setDeltaMovement(shortDir.x * shortDash * 2, 0.05, shortDir.z * shortDash * 2);
                    player.hurtMarked = true;
                });
            } else {
                // Không va chạm — dash thẳng
                player.setDeltaMovement(dashDir.x * dashDistance * 0.5, 0.05, dashDir.z * dashDistance * 0.5);
                player.hurtMarked = true;

                DelayedTaskQueue.schedule(8, () -> {
                    Vec3 currentLook = player.getLookAngle();
                    Vec3 shortDir = new Vec3(currentLook.x, 0, currentLook.z).normalize();
                    player.setDeltaMovement(shortDir.x * shortDash * 2, 0.05, shortDir.z * shortDash * 2);
                    player.hurtMarked = true;
                });
            }
        });

        PlayerSkillData.setCooldown(player, 3, AovSkillConfig.CONFIG.skill3Cooldown.get());
        com.abel.aov.shop.PassiveHandler.onSkillUsed(player);
        com.abel.aov.shop.PassiveHandler.applyIcyCloak(player);
    }

    // ── Enhanced Attack ───────────────────────────────────────────────────────

    public static void triggerEnhancedAttack(ServerPlayer player) {
        LivingEntity target = LockTargetData.getTarget(player)
                .filter(t -> player.distanceTo(t) <= AovSkillConfig.CONFIG.enhancedAttackRange.get())
                .orElse(null);

        if (target == null) return;

        final LivingEntity finalTarget = target;

        DelayedTaskQueue.schedule(1, () -> {
            // Teleport đến chính giữa target
            player.teleportTo(finalTarget.getX(), finalTarget.getY(), finalTarget.getZ());
            player.hurtMarked = true;

            // Tính damage
            float baseDamage = (float) player.getAttributeValue(
                    net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            float finalDamage = DamageCalculator.calculate(
                    player, finalTarget, baseDamage, DamageType.PHYSICAL);
            finalDamage *= AovSkillConfig.CONFIG.enhancedDamageMultiplier.get().floatValue();

            // Gây damage
            finalTarget.hurt(player.damageSources().playerAttack(player), finalDamage);

            // Lifesteal
            float lifesteal = PlayerSkillData.isSuperEnhanced(player)
                    ? AovSkillConfig.CONFIG.skill3SuperLifestealPercent.get().floatValue()
                    : AovSkillConfig.CONFIG.enhancedLifestealPercent.get().floatValue();
            player.heal(player.getMaxHealth() * lifesteal);

            PlayerSkillData.clearEnhancedState(player);
        });
    }

    // ── Orb Spawning ──────────────────────────────────────────────────────────

    public static void spawnOrbs(LivingEntity target, LivingEntity shooter) {
        Level level = target.level();
        double radius = AovSkillConfig.CONFIG.orbRadius.get();

        double baseAngle = Math.atan2(
                shooter.getZ() - target.getZ(),
                shooter.getX() - target.getX()
        );

        for (int i = 0; i < 3; i++) {
            double angleRad = baseAngle + Math.toRadians(i * 120.0);
            double x = target.getX() + radius * Math.cos(angleRad);
            double y = target.getY();
            double z = target.getZ() + radius * Math.sin(angleRad);

            double[] validPos = findValidOrbPosition(level, target, x, y, z, angleRad, radius);
            level.addFreshEntity(new FlorentinoOrbEntity(
                    level, validPos[0], validPos[1], validPos[2], shooter.getUUID()
            ));
        }
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private static LivingEntity findNearestTarget(ServerPlayer player, double range) {
        if (LockTargetData.hasTarget(player)) {
            return LockTargetData.getTarget(player)
                    .filter(t -> player.distanceTo(t) <= range)
                    .orElse(null);
        }
        return player.level().getEntitiesOfClass(
                        LivingEntity.class,
                        player.getBoundingBox().inflate(range),
                        e -> e != player && e.isAlive()
                ).stream()
                .min(java.util.Comparator.comparingDouble(e -> e.distanceTo(player)))
                .orElse(null);
    }

    private static void dealArmorIgnoringDamage(ServerPlayer player, LivingEntity target) {
        float baseDamage = (float) player.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
        float finalDamage = DamageCalculator.calculate(
                player, target, baseDamage, DamageType.TRUE);
        target.hurt(player.damageSources().magic(), finalDamage);
        DamageCalculator.applyLifesteal(player, finalDamage);
    }

    private static double[] findValidOrbPosition(Level level, LivingEntity target,
                                                 double x, double y, double z, double angleRad, double radius) {
        net.minecraft.core.BlockPos pos = net.minecraft.core.BlockPos.containing(x, y, z);

        if (level.getBlockState(pos).isAir() && level.getBlockState(pos.above()).isAir()) {
            return new double[]{x, y, z};
        }

        for (double r = radius - 0.5; r >= 0.3; r -= 0.3) {
            double nx = target.getX() + r * Math.cos(angleRad);
            double nz = target.getZ() + r * Math.sin(angleRad);
            net.minecraft.core.BlockPos np = net.minecraft.core.BlockPos.containing(nx, y, nz);

            if (level.getBlockState(np).isAir() && level.getBlockState(np.above()).isAir()) {
                return new double[]{nx, y, nz};
            }
        }

        return new double[]{
                target.getX() + 0.3 * Math.cos(angleRad),
                target.getY(),
                target.getZ() + 0.3 * Math.sin(angleRad)
        };
    }
}