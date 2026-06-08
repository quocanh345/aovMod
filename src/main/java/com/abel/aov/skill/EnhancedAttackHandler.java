package com.abel.aov.skill;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;

public class EnhancedAttackHandler {

    private static final double ATTACK_RANGE = 4.0;   // tầm đánh enhanced
    private static final double DASH_DISTANCE = 2.5;  // lướt tiếp sau khi trúng
    private static final float DAMAGE_MULTIPLIER = 2.0f;



    public static boolean tryEnhancedAttack(ServerPlayer player, LivingEntity target) {
        if (!PlayerSkillData.isEnhanced(player)) return false;

        // Kiểm tra tầm 4 block
        if (player.distanceTo(target) > ATTACK_RANGE) return false;

        // Tính base damage của player
        float baseDamage = (float) player.getAttributeValue(
                net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE
        );
        float enhancedDamage = baseDamage * DAMAGE_MULTIPLIER;

        // Gây damage
        target.hurt(
                player.damageSources().playerAttack(player),
                enhancedDamage
        );

        // Hồi máu 10% max HP
        float maxHealth = player.getMaxHealth();
        player.heal(maxHealth * 0.1f);

        // Xử lý dash
        boolean holdingMove = isHoldingMovement(player);
        if (holdingMove) {
            // Lướt tiếp 2.5 block theo hướng nhìn
            dashForward(player, DASH_DISTANCE);
        } else {
            // Dịch chuyển đến tâm target
            teleportToTarget(player, target);
        }

        // Xóa enhanced state sau khi dùng
        PlayerSkillData.clearEnhancedState(player);

        return true;
    }

    public static void dashForward(ServerPlayer player, double distance) {
        Vec3 look = player.getLookAngle().normalize().scale(distance);
        player.setDeltaMovement(look.x, 0.1, look.z);
        player.hurtMarked = true; // sync position về client
    }

    public static void teleportToTarget(ServerPlayer player, LivingEntity target) {
        player.teleportTo(target.getX(), target.getY(), target.getZ());
    }

    // Server không biết client đang giữ phím nào
    // Cần sync từ client — xem ghi chú bên dưới
    public static boolean isHoldingMovement(ServerPlayer player) {
        Vec3 movement = player.getDeltaMovement();
        return movement.horizontalDistance() > 0.05;
    }
}