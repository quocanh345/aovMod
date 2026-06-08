package com.abel.aov.hero;

import com.abel.aov.stat.StatModifier;
import net.minecraft.resources.ResourceLocation;

public class HeroData {

    public final String heroId;
    public final String heroName;
    public final StatModifier baseStats; // stat base của hero

    // Item IDs của full set
    public final ResourceLocation weaponId;
    public final ResourceLocation helmetId;
    public final ResourceLocation chestplateId;
    public final ResourceLocation leggingsId;
    public final ResourceLocation bootsId;

    public HeroData(String heroId, String heroName,
                    StatModifier baseStats,
                    ResourceLocation weaponId,
                    ResourceLocation helmetId,
                    ResourceLocation chestplateId,
                    ResourceLocation leggingsId,
                    ResourceLocation bootsId) {
        this.heroId = heroId;
        this.heroName = heroName;
        this.baseStats = baseStats;
        this.weaponId = weaponId;
        this.helmetId = helmetId;
        this.chestplateId = chestplateId;
        this.leggingsId = leggingsId;
        this.bootsId = bootsId;
    }
}