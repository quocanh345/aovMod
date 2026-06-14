package com.abel.aov.entity;

import com.abel.aov.damage.DamageCalculator;
import com.abel.aov.damage.DamageType;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attributes;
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

public class MuradSlashEntity extends Entity implements GeoAnimatable {

    private static final RawAnimation SLASH_ANIM = RawAnimation.begin().thenPlay("effect_skill_3");

    // Damage hits: tick → multiplier
    private static final int[] HIT_TICKS = {7, 10, 13, 17, 24};
    private static final float[] HIT_MULTIPLIERS = {1.0f, 1.0f, 1.0f, 1.0f, 2.0f};

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private int ticksAlive = 0;
    private UUID ownerUUID;
    // Track mobs hit per wave so same mob can be hit multiple waves
    private final Set<UUID>[] hitPerWave;

    @SuppressWarnings("unchecked")
    public MuradSlashEntity(EntityType<? extends Entity> type, Level level) {
        super(type, level);
        this.noPhysics = true;
        hitPerWave = new Set[HIT_TICKS.length];
        for (int i = 0; i < HIT_TICKS.length; i++) hitPerWave[i] = new HashSet<>();
    }

    @SuppressWarnings("unchecked")
    public MuradSlashEntity(Level level, double x, double y, double z, UUID ownerUUID) {
        super(ModEntities.MURAD_SLASH.get(), level);
        this.setPos(x, y, z);
        this.ownerUUID = ownerUUID;
        this.noPhysics = true;
        hitPerWave = new Set[HIT_TICKS.length];
        for (int i = 0; i < HIT_TICKS.length; i++) hitPerWave[i] = new HashSet<>();
    }

    @Override
    public void tick() {
        super.tick();
        if (this.level().isClientSide) return;
        if (!(this.level() instanceof ServerLevel serverLevel)) return;

        ticksAlive++;

        if (ticksAlive > 80) {
            this.discard();
            return;
        }

        ServerPlayer owner = ownerUUID != null
                ? serverLevel.getServer().getPlayerList().getPlayer(ownerUUID)
                : null;
        if (owner == null) return;

        float baseDamage = (float) owner.getAttributeValue(Attributes.ATTACK_DAMAGE);

        // 11x11 box centered on entity
        double halfSize = 5.5;
        AABB box = new AABB(
                this.getX() - halfSize, this.getY() - 1.0, this.getZ() - halfSize,
                this.getX() + halfSize, this.getY() + 3.0, this.getZ() + halfSize
        );

        for (int wave = 0; wave < HIT_TICKS.length; wave++) {
            if (ticksAlive != HIT_TICKS[wave]) continue;

            float damage = baseDamage * HIT_MULTIPLIERS[wave];
            final int w = wave;

            List<LivingEntity> targets = serverLevel.getEntitiesOfClass(
                    LivingEntity.class, box,
                    e -> e != owner && e.isAlive() && !hitPerWave[w].contains(e.getUUID()));

            for (LivingEntity mob : targets) {
                float finalDamage = DamageCalculator.calculate(owner, mob, damage, DamageType.PHYSICAL);
                mob.hurt(owner.damageSources().playerAttack(owner), finalDamage);
                hitPerWave[wave].add(mob.getUUID());
            }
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
        registrar.add(new AnimationController<>(this, "controller", 0, state ->
                state.setAndContinue(SLASH_ANIM)));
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
