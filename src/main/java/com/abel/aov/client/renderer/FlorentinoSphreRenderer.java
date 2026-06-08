package com.abel.aov.client.renderer;

import com.abel.aov.client.model.FlorentinoSphreModel;
import com.abel.aov.item.FlorentinoSphreItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class FlorentinoSphreRenderer extends GeoItemRenderer<FlorentinoSphreItem> {
    public FlorentinoSphreRenderer() {
        super(new FlorentinoSphreModel());
    }
}