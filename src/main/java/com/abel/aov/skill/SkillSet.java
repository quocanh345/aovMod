package com.abel.aov.skill;

import net.minecraft.server.level.ServerPlayer;

public interface SkillSet {
    void useSkill1(ServerPlayer player);
    void useSkill2(ServerPlayer player, boolean isMoving);
    void useSkill3(ServerPlayer player);
}