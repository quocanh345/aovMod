package com.abel.aov.skill;

import com.abel.aov.AovSkillConfig;
import com.abel.aov.damage.DamageCalculator;
import com.abel.aov.damage.DamageType;
import com.abel.aov.item.MuradSwordItem;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.network.PacketDistributor;

import java.util.List;

public class MuradSkillHandler {

    public static void useSkill1(ServerPlayer player) {
        if (!(player.getMainHandItem().getItem() instanceof MuradSwordItem)) return;
        if (PlayerSkillData.isOnCooldown(player, 10)) return;
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        switch (MuradSkillData.getPhase(player)) {
            case 0 -> doPhase1(player, serverLevel);
            case 1 -> doPhase2(player, serverLevel);
            case 2 -> doPhase3(player, serverLevel);
        }
    }

    // ─── Lần 1: lướt + lưu bóng ─────────────────────────────────────────────

    private static void doPhase1(ServerPlayer player, ServerLevel serverLevel) {
        Vec3 startPos = player.position();

        // Lưu vị trí bóng + spawn SOUL particle
        MuradSkillData.setShadowPos(player, startPos);
        serverLevel.sendParticles(ParticleTypes.SOUL,
                startPos.x, startPos.y + 1.0, startPos.z,
                30, 0.5, 0.5, 0.5, 0.02);

        performDash(player, serverLevel);
        sendAnimation(player, "skill1_1");
        MuradStackData.addStack(player);

        MuradSkillData.setPhase(player, 1);
        MuradSkillData.setWindow(player, AovSkillConfig.CONFIG.muradWindowTicks.get());
    }

    // ─── Lần 2: lướt tiếp, bóng giữ nguyên ──────────────────────────────────

    private static void doPhase2(ServerPlayer player, ServerLevel serverLevel) {
        performDash(player, serverLevel);
        sendAnimation(player, "skill1_2");
        MuradStackData.addStack(player);

        MuradSkillData.setPhase(player, 2);
        MuradSkillData.setWindow(player, AovSkillConfig.CONFIG.muradWindowTicks.get());
    }

    // ─── Lần 3: teleport về bóng, không damage ───────────────────────────────

    // Called from AovEventHandler when pending phase3 fires after freeze ends
    public static void flushPendingPhase3(ServerPlayer player) {
        if (!(player.level() instanceof ServerLevel sl)) return;
        doPhase3(player, sl);
    }

    private static void doPhase3(ServerPlayer player, ServerLevel serverLevel) {
        // If player is still frozen (skill2/skill3 active), queue until freeze lifts
        if (PlayerSkillData.isFrozen(player)) {
            MuradSkillData.setPendingPhase3(player);
            return;
        }
        Vec3 shadow = MuradSkillData.getShadowPos(player);
        if (shadow != null) {
            player.teleportTo(shadow.x, shadow.y, shadow.z);
            player.hurtMarked = true;

            // Spawn thêm particle để báo hiệu teleport
            serverLevel.sendParticles(ParticleTypes.SOUL,
                    shadow.x, shadow.y + 1.0, shadow.z,
                    20, 0.4, 0.4, 0.4, 0.05);
        }

        // Phase 3: no animation — client tick loop resumes idle/run automatically

        MuradSkillData.reset(player);
        PlayerSkillData.setCooldown(player, 10, AovSkillConfig.CONFIG.muradCooldownTicks.get());
    }

    // ─── Dash chung cho lần 1 và lần 2 ──────────────────────────────────────

    private static void performDash(ServerPlayer player, ServerLevel serverLevel) {
        Vec3 look = player.getLookAngle();
        Vec3 dashDir = new Vec3(look.x, 0, look.z).normalize();
        double dashDist = AovSkillConfig.CONFIG.muradDashDistance.get();
        double damage = AovSkillConfig.CONFIG.muradSkillDamage.get();
        int stunTicks = AovSkillConfig.CONFIG.muradStunTicks.get();

        // Detect mobs trong vùng dash trước khi di chuyển
        AABB dashBox = player.getBoundingBox()
                .expandTowards(dashDir.scale(dashDist))
                .inflate(0.5);
        List<LivingEntity> mobs = serverLevel.getEntitiesOfClass(
                LivingEntity.class, dashBox,
                e -> e != player && e.isAlive());

        Vec3 startPos = player.position();

        // Áp dụng dash (chỉ trục X/Z)
        player.setDeltaMovement(dashDir.x * dashDist * 0.5, 0.05, dashDir.z * dashDist * 0.5);
        player.hurtMarked = true;

        // Spawn CRIT particle dọc trail
        for (int i = 1; i <= 10; i++) {
            double t = (double) i / 10.0;
            Vec3 pt = startPos.add(dashDir.scale(dashDist * t));
            serverLevel.sendParticles(ParticleTypes.CRIT,
                    pt.x, pt.y + 1.0, pt.z,
                    3, 0.2, 0.2, 0.2, 0.0);
        }

        // Gây damage + choáng mob trên đường lướt
        for (LivingEntity mob : mobs) {
            float finalDamage = DamageCalculator.calculate(player, mob, (float) damage, DamageType.PHYSICAL);
            mob.hurt(player.damageSources().playerAttack(player), finalDamage);
            mob.addEffect(new MobEffectInstance(
                    MobEffects.MOVEMENT_SLOWDOWN,
                    stunTicks, 6, false, false));
        }
    }

    // ─── Skill 2: vòng năng lượng ────────────────────────────────────────────

    public static void useSkill2(ServerPlayer player) {
        if (!(player.getMainHandItem().getItem() instanceof MuradSwordItem)) return;
        if (PlayerSkillData.isOnCooldown(player, 21)) return;
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        int freezeTicks = AovSkillConfig.CONFIG.muradSkill2FreezeTicks.get();

        PlayerSkillData.freezePlayer(player);
        player.setInvulnerable(true);

        serverLevel.addFreshEntity(new com.abel.aov.entity.MuradRingEntity(
                serverLevel,
                player.getX(), player.getY(), player.getZ(),
                player.getUUID()
        ));

        DelayedTaskQueue.schedule(freezeTicks, () -> {
            PlayerSkillData.unfreezePlayer(player);
            player.setInvulnerable(false);
        });

        PlayerSkillData.setCooldown(player, 21, AovSkillConfig.CONFIG.muradSkill2CooldownTicks.get());
    }

    // ─── Skill 3: đại kiếm khí ───────────────────────────────────────────────

    public static void useSkill3(ServerPlayer player) {
        if (!(player.getMainHandItem().getItem() instanceof MuradSwordItem)) return;
        if (!MuradStackData.isSkill3Unlocked(player)) return;
        if (PlayerSkillData.isOnCooldown(player, 22)) return;
        if (!(player.level() instanceof ServerLevel serverLevel)) return;

        // Spawn 5.5 blocks ahead in look direction (horizontal only)
        Vec3 look = player.getLookAngle();
        Vec3 flat = new Vec3(look.x, 0, look.z).normalize();
        Vec3 spawnPos = player.position().add(flat.scale(5.5)).add(0, 1.0, 0);

        serverLevel.addFreshEntity(new com.abel.aov.entity.MuradSlashEntity(
                serverLevel,
                spawnPos.x, spawnPos.y, spawnPos.z,
                player.getUUID()
        ));

        // Freeze + invincible for 2 seconds (40 ticks)
        PlayerSkillData.freezePlayer(player);
        player.setInvulnerable(true);
        DelayedTaskQueue.schedule(40, () -> {
            PlayerSkillData.unfreezePlayer(player);
            player.setInvulnerable(false);
        });

        MuradStackData.consumeUnlock(player);
        PlayerSkillData.setCooldown(player, 22, AovSkillConfig.CONFIG.muradSkill3CooldownTicks.get());
    }

    // ─── Helper gửi animation về client ──────────────────────────────────────

    private static void sendAnimation(ServerPlayer player, String animName) {
        PacketDistributor.sendToPlayer(player,
                new com.abel.aov.network.PlayAnimationPacket(
                        ResourceLocation.fromNamespaceAndPath("aov", animName)));
    }
}
