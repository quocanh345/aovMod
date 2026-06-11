package com.abel.aov.item;

import com.abel.aov.AovSkillConfig;
import com.abel.aov.client.renderer.MuradSwordRenderer;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.Tiers;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public class MuradSwordItem extends SwordItem implements GeoItem {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public MuradSwordItem() {
        super(Tiers.DIAMOND,
                new Item.Properties()
                        .fireResistant()
                        .stacksTo(1)
        );
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private MuradSwordRenderer renderer;

            @Override
            public MuradSwordRenderer getGeoItemRenderer() {
                if (this.renderer == null)
                    this.renderer = new MuradSwordRenderer();
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    private ItemAttributeModifiers cachedModifiers = null;

    @Override
    public ItemAttributeModifiers getDefaultAttributeModifiers() {
        if (cachedModifiers == null) {
            cachedModifiers = ItemAttributeModifiers.builder()
                    .add(Attributes.ATTACK_DAMAGE,
                            new AttributeModifier(
                                    ResourceLocation.fromNamespaceAndPath("aov", "murad_damage"),
                                    AovSkillConfig.CONFIG.muradSwordDamageBonus.get(),
                                    AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ATTACK_SPEED,
                            new AttributeModifier(
                                    ResourceLocation.fromNamespaceAndPath("aov", "murad_speed"),
                                    AovSkillConfig.CONFIG.muradSwordAttackSpeed.get(),
                                    AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .add(Attributes.ENTITY_INTERACTION_RANGE,
                            new AttributeModifier(
                                    ResourceLocation.fromNamespaceAndPath("aov", "murad_range"),
                                    AovSkillConfig.CONFIG.muradSwordRange.get(),
                                    AttributeModifier.Operation.ADD_VALUE),
                            EquipmentSlotGroup.MAINHAND)
                    .build();
        }
        return cachedModifiers;
    }
}
