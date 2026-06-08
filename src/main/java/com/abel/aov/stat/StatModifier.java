package com.abel.aov.stat;

public class StatModifier {

    public double physicalDamage = 0;
    public double magicDamage = 0;
    public double armor = 0;
    public double magicResist = 0;
    public double critRate = 0;
    public double critDamage = 0;
    public double lifesteal = 0;
    public double attackSpeed = 0;
    public double cooldownReduction = 0;
    public double movementSpeed = 0;
    public double maxHPBonus = 0;
    public double attackSpeedBonus = 0;
    public double armorPenetration = 0;

    // Builder pattern cho dễ dùng
    public StatModifier physicalDamage(double v) { this.physicalDamage = v; return this; }
    public StatModifier magicDamage(double v) { this.magicDamage = v; return this; }
    public StatModifier armor(double v) { this.armor = v; return this; }
    public StatModifier magicResist(double v) { this.magicResist = v; return this; }
    public StatModifier critRate(double v) { this.critRate = v; return this; }
    public StatModifier critDamage(double v) { this.critDamage = v; return this; }
    public StatModifier lifesteal(double v) { this.lifesteal = v; return this; }
    public StatModifier cooldownReduction(double v) { this.cooldownReduction = v; return this; }
    public StatModifier movementSpeed(double v) { this.movementSpeed = v; return this; }
    public StatModifier maxHPBonus(double v) { this.maxHPBonus = v; return this; }
    public StatModifier attackSpeedBonus(double v) { this.attackSpeedBonus = v; return this; }
    public StatModifier armorPenetration(double v) { this.armorPenetration = v; return this; }

}