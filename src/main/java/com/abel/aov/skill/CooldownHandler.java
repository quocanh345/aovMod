package com.abel.aov.skill;

import com.abel.aov.AovSkillConfig;

public class CooldownHandler {

    public static int skill1Cooldown() {
        return AovSkillConfig.CONFIG.skill1Cooldown.get();
    }

    public static int skill2Cooldown() {
        return AovSkillConfig.CONFIG.skill2Cooldown.get();
    }

    public static int skill1ReduceBySkill2() {
        return AovSkillConfig.CONFIG.skill1ReduceBySkill2Ticks.get();
    }

    public static int skill3Cooldown() {
        return AovSkillConfig.CONFIG.skill3Cooldown.get();
    }
}