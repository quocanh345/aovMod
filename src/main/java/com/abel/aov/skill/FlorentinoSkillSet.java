package com.abel.aov.skill;

import net.minecraft.server.level.ServerPlayer;

public class FlorentinoSkillSet implements SkillSet {

    public static final FlorentinoSkillSet INSTANCE = new FlorentinoSkillSet();

    @Override
    public void useSkill1(ServerPlayer player) {
        SkillHandler.useSkill1(player);
    }

    @Override
    public void useSkill2(ServerPlayer player, boolean isMoving) {
        SkillHandler.useSkill2(player, isMoving);
    }

    @Override
    public void useSkill3(ServerPlayer player) {
        SkillHandler.useSkill3(player);
    }
}