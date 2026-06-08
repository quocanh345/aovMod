package com.abel.aov.item;

import com.abel.aov.client.renderer.FlorentinoBladeRenderer;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public class FlorentinoBladeItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    public FlorentinoBladeItem() {
        super(new Item.Properties()
                .fireResistant()
                .stacksTo(1)
        );
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private FlorentinoBladeRenderer renderer;

            @Override
            public FlorentinoBladeRenderer getGeoItemRenderer() {
                if (this.renderer == null)
                    this.renderer = new FlorentinoBladeRenderer();
                return this.renderer;
            }
        });
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return cache;
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {}
}
