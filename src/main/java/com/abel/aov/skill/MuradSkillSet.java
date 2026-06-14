package com.abel.aov.skill;

import net.minecraft.server.level.ServerPlayer;

public class MuradSkillSet implements SkillSet {

    public static final MuradSkillSet INSTANCE = new MuradSkillSet();

    @Override
    public void useSkill1(ServerPlayer player) {
        MuradSkillHandler.useSkill1(player);
    }

    @Override
    public void useSkill2(ServerPlayer player, boolean isMoving) {
        MuradSkillHandler.useSkill2(player);
    }

    @Override
    public void useSkill3(ServerPlayer player) {
        MuradSkillHandler.useSkill3(player);
    }
}
