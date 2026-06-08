package com.abel.aov.client.renderer;

import com.abel.aov.client.model.FlorentinoBladeModel;
import com.abel.aov.item.FlorentinoBladeItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class FlorentinoBladeRenderer extends GeoItemRenderer<FlorentinoBladeItem> {
    public FlorentinoBladeRenderer() {
        super(new FlorentinoBladeModel());
    }
}