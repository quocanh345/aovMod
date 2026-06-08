package com.abel.aov.skill;

import java.util.HashMap;
import java.util.Map;

public class SkillSetRegistry {

    private static final Map<String, SkillSet> SKILL_SETS = new HashMap<>();

    public static void registerAll() {
        register("florentino", FlorentinoSkillSet.INSTANCE);
        // Thêm hero khác ở đây
    }

    public static void register(String heroId, SkillSet skillSet) {
        SKILL_SETS.put(heroId, skillSet);
    }

    public static SkillSet get(String heroId) {
        return SKILL_SETS.get(heroId);
    }
}