package com.abel.aov.entity;

import com.abel.aov.AovSkillConfig;
import com.abel.aov.damage.DamageCalculator;
import com.abel.aov.damage.DamageType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import software.bernie.geckolib.animatable.GeoAnimatable;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.UUID;

public class MuradRingEntity extends Entity implements GeoAnimatable {

    private static final RawAnimation IDLE_ANIM = RawAnimation.begin().thenLoop("effect_skill_2");
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int ticksAlive = 0;
    private UUID ownerUUID;
    private final Set<UUID> hitEntities = new HashSet<>();

    public MuradRingEntity(EntityType<? extends Entity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
    }

    public MuradRingEntity(Level level, double x, double y, double z, UUID ownerUUID) {
        super(ModEntities.MURAD_RING.get(), level);
        this.setPos(x, y, z);
        this.ownerUUID = ownerUUID;
        this.noPhysics = true;
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        ticksAlive++;

        int lifetime = AovSkillConfig.CONFIG.muradSkill2RingLifetimeTicks.get();
        if (ticksAlive >= lifetime) {
            this.discard();
            return;
        }

        // Start damaging mobs from tick 10 onward
        int freezeTicks = AovSkillConfig.CONFIG.muradSkill2FreezeTicks.get();
        if (ticksAlive < freezeTicks) return;

        double radius = AovSkillConfig.CONFIG.muradSkill2Radius.get();
        float damage = AovSkillConfig.CONFIG.muradSkill2Damage.get().floatValue();

        AABB box = this.getBoundingBox().inflate(radius);
        List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                LivingEntity.class, box,
                e -> !(e instanceof ServerPlayer) && e.isAlive() && !hitEntities.contains(e.getUUID()));

        ServerPlayer owner = ownerUUID != null
                ? serverLevel.getServer().getPlayerList().getPlayer(ownerUUID)
                : null;

        for (LivingEntity mob : targets) {
            if (owner != null) {
                float finalDamage = DamageCalculator.calculate(owner, mob, damage, DamageType.PHYSICAL);
                mob.hurt(owner.damageSources().playerAttack(owner), finalDamage);
            } else {
                mob.hurt(this.level().damageSources().generic(), damage);
            }
            mob.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 100, 3, false, false));
            hitEntities.add(mob.getUUID());
        }
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {}

    @Override
    protected void readAdditionalSaveData(CompoundTag tag) {
        ticksAlive = tag.getInt("TicksAlive");
        if (tag.hasUUID("OwnerUUID")) ownerUUID = tag.getUUID("OwnerUUID");
    }

    @Override
    protected void addAdditionalSaveData(CompoundTag tag) {
        tag.putInt("TicksAlive", ticksAlive);
        if (ownerUUID != null) tag.putUUID("OwnerUUID", ownerUUID);
    }

    // ── GeoAnimatable ────────────────────────────────────────────────────────

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar registrar) {
        registrar.add(new AnimationController<>(this, "controller", 0,
                state -> state.setAndContinue(IDLE_ANIM)));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public double getTick(Object o) {
        return ((Entity) o).tickCount;
    }
}
