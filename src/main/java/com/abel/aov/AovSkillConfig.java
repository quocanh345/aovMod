package com.abel.aov;

import net.neoforged.fml.config.ModConfig;
import net.neoforged.neoforge.common.ModConfigSpec;
import org.apache.commons.lang3.tuple.Pair;

public class AovSkillConfig {

    public static final AovSkillConfig CONFIG;
    public static final ModConfigSpec CONFIG_SPEC;

    static {
        Pair<AovSkillConfig, ModConfigSpec> pair =
                new ModConfigSpec.Builder().configure(AovSkillConfig::new);
        CONFIG = pair.getLeft();
        CONFIG_SPEC = pair.getRight();
    }

    // ── Sword attributes ─────────────────────────────
    public final ModConfigSpec.DoubleValue swordDamageBonus;
    public final ModConfigSpec.DoubleValue swordAttackSpeed;
    public final ModConfigSpec.DoubleValue swordRange;

    // ── Skill 1 ──────────────────────────────────────
    public final ModConfigSpec.IntValue skill1Cooldown;
    public final ModConfigSpec.DoubleValue skill1ProjSpeed;
    public final ModConfigSpec.DoubleValue skill1ProjRange;
    public final ModConfigSpec.DoubleValue skill1HitDamage;
    public final ModConfigSpec.IntValue skill1StunTicks;

    // ── Skill 1 — Orb ────────────────────────────────
    public final ModConfigSpec.DoubleValue orbRadius;
    public final ModConfigSpec.IntValue orbLifetimeTicks;

    // ── Enhanced attack ──────────────────────────────
    public final ModConfigSpec.DoubleValue enhancedAttackRange;
    public final ModConfigSpec.DoubleValue enhancedDamageMultiplier;
    public final ModConfigSpec.DoubleValue enhancedLifestealPercent;
    public final ModConfigSpec.DoubleValue enhancedDashDistance;

    // ── Skill 2 ──────────────────────────────────────
    public final ModConfigSpec.IntValue skill2Cooldown;
    public final ModConfigSpec.DoubleValue skill2Range;
    public final ModConfigSpec.IntValue skill2HitCount;
    public final ModConfigSpec.IntValue skill2HitIntervalTicks;
    public final ModConfigSpec.DoubleValue skill2DashDistance;
    public final ModConfigSpec.IntValue skill2CooldownReduceOnOrb;
    public final ModConfigSpec.IntValue skill1ReduceBySkill2Ticks;

    // ── Skill 3 ──────────────────────────────────────
    public final ModConfigSpec.IntValue skill3Cooldown;
    public final ModConfigSpec.DoubleValue skill3DashDistance;
    public final ModConfigSpec.DoubleValue skill3DashShortDistance;
    public final ModConfigSpec.IntValue skill3SuperEnhancedDurationTicks;
    public final ModConfigSpec.IntValue skill3OrbExtendTicks;
    public final ModConfigSpec.DoubleValue skill3SuperLifestealPercent;

    // ── Lock target ──────────────────────────────────
    public final ModConfigSpec.DoubleValue lockTargetRange;

    // ── Murad sword ──────────────────────────────────
    public final ModConfigSpec.DoubleValue muradSwordDamageBonus;
    public final ModConfigSpec.DoubleValue muradSwordAttackSpeed;
    public final ModConfigSpec.DoubleValue muradSwordRange;

    // ── Murad skill 2 ────────────────────────────────
    public final ModConfigSpec.IntValue muradSkill2CooldownTicks;
    public final ModConfigSpec.IntValue muradSkill2FreezeTicks;
    public final ModConfigSpec.DoubleValue muradSkill2Damage;
    public final ModConfigSpec.DoubleValue muradSkill2Radius;
    public final ModConfigSpec.IntValue muradSkill2RingLifetimeTicks;

    // ── Murad skill 3 ────────────────────────────────
    public final ModConfigSpec.IntValue muradSkill3CooldownTicks;
    public final ModConfigSpec.IntValue muradSkill3StacksRequired;
    public final ModConfigSpec.IntValue muradSkill3UnlockTicks;
    public final ModConfigSpec.IntValue muradSkill3IdleResetTicks;

    // ── Murad skill 1 ────────────────────────────────
    public final ModConfigSpec.IntValue muradCooldownTicks;
    public final ModConfigSpec.DoubleValue muradDashDistance;
    public final ModConfigSpec.DoubleValue muradSkillDamage;
    public final ModConfigSpec.IntValue muradStunTicks;
    public final ModConfigSpec.IntValue muradWindowTicks;

    // ── Armor attributes ─────────────────────────────
    public final ModConfigSpec.IntValue helmetDefense;
    public final ModConfigSpec.IntValue chestplateDefense;
    public final ModConfigSpec.IntValue leggingsDefense;
    public final ModConfigSpec.IntValue bootsDefense;
    public final ModConfigSpec.DoubleValue armorToughness;
    public final ModConfigSpec.DoubleValue armorKnockbackResistance;
    public final ModConfigSpec.IntValue armorEnchantability;

    private AovSkillConfig(ModConfigSpec.Builder builder) {

        builder.push("sword_attributes");
        swordDamageBonus = builder
                .comment("Bonus attack damage (base player = 1, so 5.0 = 6 total damage)")
                .defineInRange("damage_bonus", 5.0, 0.0, 100.0);
        swordAttackSpeed = builder
                .comment("Attack speed modifier (base 4.0 + this value, -3.2 = 0.8/s)")
                .defineInRange("attack_speed", -3.2, -4.0, 4.0);
        swordRange = builder
                .comment("Normal attack range modifier (base 3.0 + this value)")
                .defineInRange("normal_attack_range", -1.0, -3.0, 10.0);
        builder.pop();

        builder.push("skill_1");
        skill1Cooldown = builder
                .comment("Skill 1 cooldown in ticks (20 ticks = 1 second)")
                .defineInRange("cooldown_ticks", 180, 1, 2400);
        skill1ProjSpeed = builder
                .comment("Projectile speed (blocks per tick)")
                .defineInRange("projectile_speed", 1.5, 0.1, 10.0);
        skill1ProjRange = builder
                .comment("Projectile max range in blocks")
                .defineInRange("projectile_range", 4.0, 1.0, 50.0);
        skill1HitDamage = builder
                .comment("Damage dealt when projectile hits target")
                .defineInRange("hit_damage", 3.0, 0.0, 100.0);
        skill1StunTicks = builder
                .comment("Stun duration in ticks (10 ticks = 0.5 seconds)")
                .defineInRange("stun_ticks", 10, 0, 200);
        builder.pop();

        builder.push("orb");
        orbRadius = builder
                .comment("Radius at which orbs spawn around the hit target")
                .defineInRange("spawn_radius", 2.5, 0.5, 10.0);
        orbLifetimeTicks = builder
                .comment("How long orbs exist in ticks (200 = 10 seconds)")
                .defineInRange("lifetime_ticks", 200, 20, 2400);
        builder.pop();

        builder.push("enhanced_attack");
        enhancedAttackRange = builder
                .comment("Max range for enhanced attack in blocks")
                .defineInRange("range", 4.0, 0.5, 20.0);
        enhancedDamageMultiplier = builder
                .comment("Damage multiplier for enhanced attack (2.0 = double damage)")
                .defineInRange("damage_multiplier", 2.0, 1.0, 10.0);
        enhancedLifestealPercent = builder
                .comment("Lifesteal percentage of max HP on enhanced attack hit (0.1 = 10%)")
                .defineInRange("lifesteal_percent", 0.1, 0.0, 1.0);
        enhancedDashDistance = builder
                .comment("Dash distance after enhanced attack (blocks)")
                .defineInRange("dash_distance", 1.2, 0.0, 20.0);
        builder.pop();

        builder.push("skill_2");
        skill2Cooldown = builder
                .comment("Skill 2 cooldown in ticks (50 = 2.5 seconds)")
                .defineInRange("cooldown_ticks", 50, 1, 2400);
        skill2Range = builder
                .comment("Skill 2 target range in blocks")
                .defineInRange("range", 2.5, 0.5, 20.0);
        skill2HitCount = builder
                .comment("Number of hits in skill 2")
                .defineInRange("hit_count", 2, 1, 10);
        skill2HitIntervalTicks = builder
                .comment("Ticks between each hit in skill 2 (10 = 0.5 seconds)")
                .defineInRange("hit_interval_ticks", 10, 1, 100);
        skill2DashDistance = builder
                .comment("Dash distance after skill 2 (blocks)")
                .defineInRange("dash_distance", 1.0, 0.0, 20.0);
        skill2CooldownReduceOnOrb = builder
                .comment("Skill 2 cooldown reduction when player touches orb (ticks, 0 = reset fully)")
                .defineInRange("cooldown_reduce_on_orb_ticks", 0, 0, 2400);
        skill1ReduceBySkill2Ticks = builder
                .comment("How many ticks skill 2 reduces skill 1 cooldown (36 = 1.8 seconds = 20%)")
                .defineInRange("skill1_reduce_ticks", 36, 0, 2400);
        builder.pop();

        builder.push("lock_target");
        lockTargetRange = builder
                .comment("Max range to lock a target in blocks")
                .defineInRange("range", 10.0, 1.0, 100.0);
        builder.pop();

        builder.push("murad_sword");
        muradSwordDamageBonus = builder
                .comment("Murad sword damage bonus (base 1 + 9 = 10 total)")
                .defineInRange("damage_bonus", 9.0, 0.0, 100.0);
        muradSwordAttackSpeed = builder
                .comment("Murad sword attack speed modifier (base 4.0 + this value)")
                .defineInRange("attack_speed", -2.4, -4.0, 4.0);
        muradSwordRange = builder
                .comment("Murad sword range modifier")
                .defineInRange("normal_attack_range", -1.0, -3.0, 10.0);
        builder.pop();

        builder.push("murad_skill_1");
        muradCooldownTicks = builder
                .comment("Cooldown sau khi hoàn thành 3 lần hoặc hết window (140 = 7 giây)")
                .defineInRange("cooldown_ticks", 140, 1, 2400);
        muradDashDistance = builder
                .comment("Khoảng cách lướt mỗi lần (blocks)")
                .defineInRange("dash_distance", 5.0, 1.0, 20.0);
        muradSkillDamage = builder
                .comment("Damage gây ra cho mob trên đường lướt")
                .defineInRange("damage", 12.0, 0.0, 100.0);
        muradStunTicks = builder
                .comment("Thời gian choáng mob bị trúng (20 = 1 giây)")
                .defineInRange("stun_ticks", 20, 0, 200);
        muradWindowTicks = builder
                .comment("Window giữa các lần kích hoạt (100 = 5 giây)")
                .defineInRange("window_ticks", 100, 1, 600);
        builder.pop();

        builder.push("murad_skill_2");
        muradSkill2CooldownTicks = builder
                .comment("Murad skill 2 cooldown (240 = 12 giây)")
                .defineInRange("cooldown_ticks", 240, 1, 2400);
        muradSkill2FreezeTicks = builder
                .comment("Thời gian freeze + invincibility khi kích hoạt skill 2 (10 = 0.5 giây)")
                .defineInRange("freeze_ticks", 10, 1, 100);
        muradSkill2Damage = builder
                .comment("Damage gây ra cho mỗi mob trong vòng")
                .defineInRange("damage", 10.0, 0.0, 200.0);
        muradSkill2Radius = builder
                .comment("Bán kính của vòng (blocks)")
                .defineInRange("radius", 4.0, 1.0, 20.0);
        muradSkill2RingLifetimeTicks = builder
                .comment("Thời gian tồn tại của vòng (140 = 7 giây)")
                .defineInRange("ring_lifetime_ticks", 140, 20, 1200);
        builder.pop();

        builder.push("murad_skill_3");
        muradSkill3CooldownTicks = builder
                .comment("Murad skill 3 cooldown (240 = 12 giây)")
                .defineInRange("cooldown_ticks", 240, 1, 2400);
        muradSkill3StacksRequired = builder
                .comment("Số stack cần để mở khóa skill 3")
                .defineInRange("stacks_required", 4, 1, 20);
        muradSkill3UnlockTicks = builder
                .comment("Thời gian giữ unlock sau khi đủ stack (120 = 6 giây)")
                .defineInRange("unlock_ticks", 120, 20, 600);
        muradSkill3IdleResetTicks = builder
                .comment("Thời gian idle không tích stack → reset (120 = 6 giây)")
                .defineInRange("idle_reset_ticks", 120, 20, 600);
        builder.pop();

        builder.push("skill_3");
        skill3Cooldown = builder
                .comment("Skill 3 cooldown in ticks (700 = 35 seconds)")
                .defineInRange("cooldown_ticks", 700, 1, 6000);
        skill3DashDistance = builder
                .comment("Skill 3 main dash distance in blocks")
                .defineInRange("dash_distance", 5.0, 1.0, 20.0);
        skill3DashShortDistance = builder
                .comment("Skill 3 short follow-up dash distance in blocks")
                .defineInRange("dash_short_distance", 1.0, 0.1, 10.0);
        skill3SuperEnhancedDurationTicks = builder
                .comment("Super enhanced state duration in ticks (100 = 5 seconds)")
                .defineInRange("super_enhanced_duration_ticks", 100, 20, 2400);
        skill3OrbExtendTicks = builder
                .comment("Ticks added to super enhanced duration when touching an orb (20 = 1 second)")
                .defineInRange("orb_extend_ticks", 20, 0, 200);
        skill3SuperLifestealPercent = builder
                .comment("Lifesteal percent during super enhanced state (0.2 = 20%)")
                .defineInRange("super_lifesteal_percent", 0.2, 0.0, 1.0);
        builder.pop();

        builder.push("armor");
        helmetDefense = builder
                .comment("Helmet defense value")
                .defineInRange("helmet_defense", 4, 0, 20);
        chestplateDefense = builder
                .comment("Chestplate defense value")
                .defineInRange("chestplate_defense", 8, 0, 20);
        leggingsDefense = builder
                .comment("Leggings defense value")
                .defineInRange("leggings_defense", 6, 0, 20);
        bootsDefense = builder
                .comment("Boots defense value")
                .defineInRange("boots_defense", 3, 0, 20);
        armorToughness = builder
                .comment("Armor toughness")
                .defineInRange("toughness", 2.0, 0.0, 20.0);
        armorKnockbackResistance = builder
                .comment("Armor knockback resistance")
                .defineInRange("knockback_resistance", 0.1, 0.0, 1.0);
        armorEnchantability = builder
                .comment("Armor enchantability")
                .defineInRange("enchantability", 20, 0, 100);
        builder.pop();
    }
}