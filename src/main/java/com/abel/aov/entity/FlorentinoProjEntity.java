package com.abel.aov.entity;

import com.abel.aov.AovSkillConfig;
import com.abel.aov.skill.LockTargetData;
import com.abel.aov.skill.SkillHandler;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.projectile.Projectile;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

public class FlorentinoProjEntity extends Projectile {

    private Vec3 startPos;

    public FlorentinoProjEntity(EntityType<? extends Projectile> type, Level level) {
        super(type, level);
    }

    public FlorentinoProjEntity(LivingEntity shooter, Level level) {
        super(ModEntities.FLORENTINO_PROJ.get(), level);
        this.setOwner(shooter);
        this.setPos(shooter.getX(), shooter.getEyeY() - 0.1, shooter.getZ());
        this.startPos = this.position();
        this.setNoGravity(true);
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;

        // Kiểm tra vượt tầm
        if (startPos != null &&
                this.position().distanceTo(startPos) >=
                        AovSkillConfig.CONFIG.skill1ProjRange.get()) {
            this.discard();
            return;
        }

        // Kiểm tra va chạm
        HitResult hit = ProjectileUtil.getHitResultOnMoveVector(this, this::canHitEntity);
        if (hit.getType() != HitResult.Type.MISS) {
            this.onHit(hit);
        }

        // Di chuyển
        Vec3 velocity = this.getDeltaMovement();
        this.setPos(
                this.getX() + velocity.x,
                this.getY() + velocity.y,
                this.getZ() + velocity.z
        );
    }

    @Override
    protected void onHitEntity(EntityHitResult result) {
        if (this.level().isClientSide) return;
        if (!(result.getEntity() instanceof LivingEntity target)) return;
        if (!(this.getOwner() instanceof net.minecraft.server.level.ServerPlayer shooter)) return;

        // Auto lock target bị trúng proj
        LockTargetData.setTarget(shooter, target.getUUID());

        // Damage từ config
        target.hurt(
                this.damageSources().mobProjectile(this, shooter),
                AovSkillConfig.CONFIG.skill1HitDamage.get().floatValue()
        );

        // Stun
        int stunTicks = AovSkillConfig.CONFIG.skill1StunTicks.get();
        target.addEffect(new MobEffectInstance(
                MobEffects.MOVEMENT_SLOWDOWN, stunTicks, 255));
        target.addEffect(new MobEffectInstance(
                MobEffects.JUMP, stunTicks, 128));

        if (target instanceof Mob mob) {
            mob.getNavigation().stop();
        }

        // Spawn 3 orb
        SkillHandler.spawnOrbs(target, shooter);

        this.discard();
    }

    @Override
    protected void defineSynchedData(
            net.minecraft.network.syncher.SynchedEntityData.Builder builder) {}

    @Override
    protected boolean canHitEntity(net.minecraft.world.entity.Entity entity) {
        return entity != this.getOwner() && entity instanceof LivingEntity;
    }
}