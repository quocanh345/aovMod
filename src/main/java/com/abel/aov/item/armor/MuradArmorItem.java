package com.abel.aov.item.armor;

import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.SingletonGeoAnimatable;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public class MuradArmorItem extends ArmorItem implements GeoItem {

    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    public MuradArmorItem(Type type) {
        super(MuradArmorMaterial.MURAD,
                type,
                new Item.Properties()
        );
        SingletonGeoAnimatable.registerSyncedAnimatable(this);
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private MuradArmorRenderer renderer;

            @Override
            public <T extends net.minecraft.world.entity.LivingEntity>
            net.minecraft.client.model.HumanoidModel<?> getGeoArmorRenderer(
                    @org.jetbrains.annotations.Nullable T livingEntity,
                    net.minecraft.world.item.ItemStack itemStack,
                    @org.jetbrains.annotations.Nullable net.minecraft.world.entity.EquipmentSlot equipmentSlot,
                    @org.jetbrains.annotations.Nullable net.minecraft.client.model.HumanoidModel<T> original) {
                if (this.renderer == null)
                    this.renderer = new MuradArmorRenderer();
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
}
