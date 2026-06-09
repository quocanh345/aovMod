package com.abel.aov.shop;

import com.abel.aov.stat.HeroStats;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

public class PassiveHandler {

    // Cooldown undying per player (ticks)
    private static final Map<UUID, Integer> undyingCooldown = new HashMap<>();
    // Cooldowns
    private static final Map<UUID, Integer> empoweredAttackCooldown = new HashMap<>();
    private static final Map<UUID, Boolean> empoweredAttackReady = new HashMap<>();
    private static final Map<UUID, Integer> activeShieldCooldown = new HashMap<>();
    private static final Map<UUID, Integer> activeShieldTicks = new HashMap<>();

    // Tick
    public static void tick(ServerPlayer player) {
        undyingCooldown.computeIfPresent(player.getUUID(), (k, v) -> v <= 1 ? null : v - 1);
        empoweredAttackCooldown.computeIfPresent(player.getUUID(), (k, v) -> v <= 1 ? null : v - 1);
        activeShieldCooldown.computeIfPresent(player.getUUID(), (k, v) -> v <= 1 ? null : v - 1);
        activeShieldTicks.computeIfPresent(player.getUUID(), (k, v) -> {
            if (v <= 1) {
                // Hết shield — xóa resistance effect
                player.removeEffect(net.minecraft.world.effect.MobEffects.DAMAGE_RESISTANCE);
                return null;
            }
            return v - 1;
        });

        // Legendary aura — áp dụng liên tục mỗi tick
        if (hasPassive(player, PassiveEffect.LEGENDARY_AURA)) {
            applyLegendaryAura(player);
        }
    }

    // THORNS — phản 15% damage vật lý
    public static void applyThorns(ServerPlayer player, LivingEntity attacker, float damage) {
        if (!hasPassive(player, PassiveEffect.THORNS)) return;
        float reflect = damage * 0.15f;
        attacker.hurt(player.damageSources().thorns(player), reflect);
    }

    // ICY CLOAK — làm chậm khi ra chiêu
    public static void applyIcyCloak(ServerPlayer player) {
        if (!hasPassive(player, PassiveEffect.ICY_CLOAK)) return;
        player.level().getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(1.5), // 3x3 = radius 1.5
                e -> e != player && e.isAlive()
        ).forEach(e -> e.addEffect(new MobEffectInstance(
                MobEffects.MOVEMENT_SLOWDOWN, 100, 1, false, true))); // 5s
    }

    // EMPOWERED ATTACK — đòn tiếp theo x2 sau chiêu
    public static void onSkillUsed(ServerPlayer player) {
        if (!hasPassive(player, PassiveEffect.EMPOWERED_ATTACK)) return;
        if (empoweredAttackCooldown.containsKey(player.getUUID())) return;
        empoweredAttackReady.put(player.getUUID(), true);
    }

    public static float applyEmpoweredAttack(ServerPlayer player, float damage) {
        if (!hasPassive(player, PassiveEffect.EMPOWERED_ATTACK)) return damage;
        if (!empoweredAttackReady.getOrDefault(player.getUUID(), false)) return damage;
        empoweredAttackReady.remove(player.getUUID());
        empoweredAttackCooldown.put(player.getUUID(), 80); // 4s = 80 ticks
        return damage * 2.0f;
    }

    // ACTIVE SHIELD — keybind kích hoạt
    public static boolean activateShield(ServerPlayer player) {
        if (!hasPassive(player, PassiveEffect.ACTIVE_SHIELD)) return false;
        if (activeShieldCooldown.containsKey(player.getUUID())) return false;
        // Grant resistance 4 — giảm 40% damage
        player.addEffect(new MobEffectInstance(
                MobEffects.DAMAGE_RESISTANCE, 80, 3, false, true)); // level 3 = 40% reduction
        activeShieldTicks.put(player.getUUID(), 80);
        activeShieldCooldown.put(player.getUUID(), 1800); // 90s
        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal("§bSword Shield activated!"), true);
        return true;
    }

    // LEGENDARY AURA — giảm atk speed địch trong 5 block
    private static void applyLegendaryAura(ServerPlayer player) {
        player.level().getEntitiesOfClass(
                LivingEntity.class,
                player.getBoundingBox().inflate(5.0),
                e -> e != player && e.isAlive()
        ).forEach(e -> e.addEffect(new MobEffectInstance(
                MobEffects.DIG_SLOWDOWN, 40, 1, false, false))); // 2s, reapply mỗi tick
    }

    // Tick cooldown mỗi tick

    // Kiểm tra player có passive nào không
    public static boolean hasPassive(ServerPlayer player, PassiveEffect passive) {
        for (ItemStack stack : PlayerEquipmentData.getSlots(player)) {
            if (!stack.isEmpty() && stack.getItem() instanceof ShopItem shopItem) {
                if (shopItem.getPassive() == passive) return true;
            }
        }
        return false;
    }

    // Apply EXECUTE passive — gọi từ DamageCalculator
    public static float applyExecute(ServerPlayer attacker,
                                     LivingEntity target, float damage) {
        if (!hasPassive(attacker, PassiveEffect.EXECUTE)) return damage;
        if (target.getHealth() < target.getMaxHealth() * 0.5f) {
            return damage * 1.5f;
        }
        return damage;
    }

    // Apply CRIT_COMBO passive — gọi khi recalculate stats
    public static void applyCritCombo(ServerPlayer player) {
        if (!hasPassive(player, PassiveEffect.CRIT_COMBO)) return;
        HeroStats stats = HeroStats.get(player);
        stats.totalCritRate = Math.min(stats.totalCritRate + 0.25, 1.0);
        stats.totalCritDamage += 0.4;
    }

    // Apply LIFESTEAL_LOW_HP — gọi từ DamageCalculator
    public static float getEffectiveLifesteal(ServerPlayer player) {
        HeroStats stats = HeroStats.get(player);
        float base = (float) stats.totalLifesteal;
        if (hasPassive(player, PassiveEffect.LIFESTEAL_LOW_HP)) {
            if (player.getHealth() < player.getMaxHealth() * 0.5f) {
                return Math.max(base, 0.5f);
            }
        }
        return base;
    }

    // Apply UNDYING — gọi từ LivingIncomingDamageEvent
    public static boolean tryUndying(ServerPlayer player, float damage) {
        if (!hasPassive(player, PassiveEffect.UNDYING)) return false;
        if (undyingCooldown.containsKey(player.getUUID())) return false;
        if (player.getHealth() - damage > 0) return false;

        // Trigger undying
        player.setHealth(1.0f);
        player.addEffect(new MobEffectInstance(
                MobEffects.DAMAGE_RESISTANCE, 80, 4, false, true)); // 4s immunity
        undyingCooldown.put(player.getUUID(), 1800); // 90s = 1800 ticks
        player.displayClientMessage(
                net.minecraft.network.chat.Component.literal(
                        "§6☽ Undying activated!"), true);
        return true;
    }

    // Apply SENTINEL — gọi từ onPlayerHurt
    public static void applySentinel(ServerPlayer player, LivingEntity attacker) {
        if (!hasPassive(player, PassiveEffect.SENTINEL)) return;
        attacker.addEffect(new MobEffectInstance(
                MobEffects.MOVEMENT_SLOWDOWN, 60, 1, false, true)); // 3s slow
        attacker.addEffect(new MobEffectInstance(
                MobEffects.DIG_SLOWDOWN, 60, 1, false, true)); // dùng DIG_SLOWDOWN thay attack speed
    }
}