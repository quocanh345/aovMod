package com.abel.aov.event;

import com.abel.aov.AovMod;
import com.abel.aov.damage.DamageCalculator;
import com.abel.aov.damage.DamageType;
import com.abel.aov.hero.HeroSystem;
import com.abel.aov.item.FlorentinoSwordItem;
import com.abel.aov.item.MuradSwordItem;
import com.abel.aov.shop.PassiveHandler;
import com.abel.aov.skill.*;
import com.abel.aov.stat.HeroStats;
import com.abel.aov.stat.StatCalculator;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.LivingEntity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.entity.living.LivingIncomingDamageEvent;
import net.neoforged.neoforge.event.entity.living.LivingKnockBackEvent;

public class AovEventHandler {

    public static void register() {
        NeoForge.EVENT_BUS.register(new AovEventHandler());
    }

    @SubscribeEvent
    public void onPlayerTick(net.neoforged.neoforge.event.tick.PlayerTickEvent.Post event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        PlayerSkillData.tickCooldowns(player);
        PlayerSkillData.tickSuperEnhanced(player);
        MuradSkillData.tick(player);

        // Tick passive cooldowns
        PassiveHandler.tick(player);

        // Miễn knockback từ explosion khi super enhanced
        if (PlayerSkillData.isSuperEnhanced(player)) {
            net.minecraft.world.phys.Vec3 vel = player.getDeltaMovement();
            if (vel.horizontalDistance() > 1.0) {
                player.setDeltaMovement(0, vel.y, 0);
            }
        }

        // Sync skill data về client mỗi 5 ticks
        if (player.tickCount % 5 == 0) {
            String activeHero = com.abel.aov.hero.HeroSystem.getActiveHero(player);
            int cd1, cd2, cd3;
            if ("murad".equals(activeHero)) {
                cd1 = PlayerSkillData.getCooldown(player, 10);
                cd2 = PlayerSkillData.getCooldown(player, 11);
                cd3 = PlayerSkillData.getCooldown(player, 12);
            } else {
                cd1 = PlayerSkillData.getCooldown(player, 1);
                cd2 = PlayerSkillData.getCooldown(player, 2);
                cd3 = PlayerSkillData.getCooldown(player, 3);
            }
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                    new com.abel.aov.network.SyncSkillDataPacket(
                            cd1, cd2, cd3,
                            PlayerSkillData.getSuperEnhancedTicks(player),
                            com.abel.aov.AovSkillConfig.CONFIG.skill3SuperEnhancedDurationTicks.get(),
                            PlayerSkillData.isEnhanced(player),
                            PlayerSkillData.isSuperEnhanced(player)
                    )
            );
        }

        // Freeze logic
        if (PlayerSkillData.isFrozen(player)) {
            net.minecraft.world.phys.Vec3 frozenPos = PlayerSkillData.getFrozenPosition(player);
            if (frozenPos != null) {
                player.setDeltaMovement(0, 0, 0);
                player.teleportTo(frozenPos.x, frozenPos.y, frozenPos.z);
            }
        }

        // Sync hero stats về client mỗi 20 ticks
        if (player.tickCount % 20 == 0) {
            HeroStats stats = HeroStats.get(player);
            String heroId = HeroSystem.getActiveHero(player);
            net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                    new com.abel.aov.network.SyncHeroStatsPacket(
                            stats.totalPhysicalDamage,
                            stats.totalMagicDamage,
                            stats.totalArmor,
                            stats.totalMagicResist,
                            stats.totalCritRate,
                            stats.totalCritDamage,
                            stats.totalLifesteal,
                            stats.totalCooldownReduction,
                            stats.totalMovementSpeed,
                            heroId != null ? heroId : ""
                    )
            );
        }
    }

    @SubscribeEvent
    public void onAttack(LivingIncomingDamageEvent event) {
        try {
            LivingEntity target = event.getEntity();
            if (!(event.getSource().getEntity() instanceof ServerPlayer player)) return;
            if (event.getSource().is(net.minecraft.tags.DamageTypeTags.BYPASSES_ARMOR)) return;

            var item = player.getMainHandItem().getItem();
            boolean holdingFlorentino = item instanceof FlorentinoSwordItem;
            boolean holdingMurad = item instanceof MuradSwordItem;
            if (!holdingFlorentino && !holdingMurad) return;

            // Auto-lock nếu chưa có target
            if (!LockTargetData.hasTarget(player)) {
                LockTargetData.setTarget(player, target.getUUID());
            }

            // Florentino enhanced attack override
            if (holdingFlorentino && PlayerSkillData.isEnhanced(player)) {
                event.setCanceled(true);
                SkillHandler.triggerEnhancedAttack(player);
                return;
            }

            // Đánh thường — áp dụng DamageCalculator
            float baseDamage = (float) player.getAttributeValue(
                    net.minecraft.world.entity.ai.attributes.Attributes.ATTACK_DAMAGE);
            float finalDamage = DamageCalculator.calculate(
                    player, target, baseDamage, DamageType.PHYSICAL);
            finalDamage = PassiveHandler.applyEmpoweredAttack(player, finalDamage);
            event.setAmount(finalDamage);
            DamageCalculator.applyLifesteal(player, finalDamage);

            // Murad attack animation
            if (holdingMurad) {
                net.neoforged.neoforge.network.PacketDistributor.sendToPlayer(player,
                        new com.abel.aov.network.PlayAnimationPacket(
                                net.minecraft.resources.ResourceLocation
                                        .fromNamespaceAndPath("aov", "murad_attack")));
            }

        } catch (Exception e) {
            AovMod.LOGGER.error("onAttack error: ", e);
        }
    }

    @SubscribeEvent
    public void onPlayerHurt(LivingIncomingDamageEvent event) {
        try {
            if (!(event.getEntity() instanceof ServerPlayer player)) return;

            // Undying passive
            if (PassiveHandler.tryUndying(player, event.getAmount())) {
                event.setCanceled(true);
                return;
            }

            // Sentinel passive
            // Trong onPlayerHurt — THORNS
            if (event.getSource().getEntity() instanceof LivingEntity attacker) {
                PassiveHandler.applyThorns(player, attacker, event.getAmount());
                PassiveHandler.applySentinel(player, attacker);
            }

// Trong onAttack — EMPOWERED ATTACK

            // Auto-lock khi bị tấn công
            var item = player.getMainHandItem().getItem();
            if (item instanceof FlorentinoSwordItem || item instanceof MuradSwordItem) {
                if (!LockTargetData.hasTarget(player)) {
                    if (event.getSource().getEntity() instanceof LivingEntity attacker) {
                        LockTargetData.setTarget(player, attacker.getUUID());
                    }
                }
            }

        } catch (Exception e) {
            AovMod.LOGGER.error("onPlayerHurt error: ", e);
        }
    }

    @SubscribeEvent
    public void onKnockback(LivingKnockBackEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;

        if (PlayerSkillData.isSuperEnhanced(player)) {
            event.setCanceled(true);
            return;
        }

        if (event.getEntity().getLastDamageSource() == null) return;
        if (!(event.getEntity().getLastDamageSource().getEntity()
                instanceof ServerPlayer attacker)) return;
        if (attacker.getMainHandItem().getItem() instanceof FlorentinoSwordItem) {
            event.setCanceled(true);
        }
    }

    @SubscribeEvent
    public void onEffectApplicable(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        if (!PlayerSkillData.isSuperEnhanced(player)) return;

        net.minecraft.world.effect.MobEffectInstance instance = event.getEffectInstance();
        if (!instance.getEffect().value().isBeneficial()) {
            event.setResult(net.neoforged.neoforge.event.entity.living.MobEffectEvent.Applicable.Result.DO_NOT_APPLY);
        }
    }

    @SubscribeEvent
    public void onServerTick(net.neoforged.neoforge.event.tick.ServerTickEvent.Post event) {
        try {
            DelayedTaskQueue.tick();
        } catch (Exception e) {
            AovMod.LOGGER.error("onServerTick error: ", e);
        }
    }

    @SubscribeEvent
    public void onMobDeath(net.neoforged.neoforge.event.entity.living.LivingDeathEvent event) {
        try {
            if (!(event.getEntity() instanceof LivingEntity deadMob)) return;
            if (deadMob.level().isClientSide) return;

            deadMob.level().getEntitiesOfClass(
                            net.minecraft.server.level.ServerPlayer.class,
                            deadMob.getBoundingBox().inflate(100)
                    ).stream()
                    .filter(p -> p.getMainHandItem().getItem() instanceof FlorentinoSwordItem
                            || p.getMainHandItem().getItem() instanceof MuradSwordItem)
                    .filter(LockTargetData::hasTarget)
                    .forEach(p -> {
                        LockTargetData.getTargetUUID(p).ifPresent(uuid -> {
                            if (!uuid.equals(deadMob.getUUID())) return;
                            LockTargetData.clearTarget(p);
                            LockTargetData.relockNearest(p);
                        });
                    });
        } catch (Exception e) {
            AovMod.LOGGER.error("onMobDeath error: ", e);
        }
    }

    @SubscribeEvent
    public void onEquipmentChange(net.neoforged.neoforge.event.entity.living.LivingEquipmentChangeEvent event) {
        if (!(event.getEntity() instanceof ServerPlayer player)) return;
        StatCalculator.recalculate(player);
        HeroSystem.checkAndActivate(player);
    }
}