package com.abel.aov.item;

import com.abel.aov.client.renderer.FlorentinoHiltRenderer;
import net.minecraft.world.item.Item;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.animatable.client.GeoRenderProvider;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimatableManager;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public class FlorentinoHiltItem extends Item implements GeoItem {
    private final AnimatableInstanceCache cache =
            GeckoLibUtil.createInstanceCache(this);

    public FlorentinoHiltItem() {
        super(new Item.Properties()
                        .fireResistant()
                        .stacksTo(1)
        );
    }

    @Override
    public void createGeoRenderer(Consumer<GeoRenderProvider> consumer) {
        consumer.accept(new GeoRenderProvider() {
            private FlorentinoHiltRenderer renderer;

            @Override
            public FlorentinoHiltRenderer getGeoItemRenderer() {
                if (this.renderer == null)
                    this.renderer = new FlorentinoHiltRenderer();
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
