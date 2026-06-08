package com.abel.aov.client.renderer;

import com.abel.aov.client.model.FlorentinoHiltModel;
import com.abel.aov.item.FlorentinoHiltItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class FlorentinoHiltRenderer extends GeoItemRenderer<FlorentinoHiltItem> {
    public FlorentinoHiltRenderer() {
        super(new FlorentinoHiltModel());
    }
}