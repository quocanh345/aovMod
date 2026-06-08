package com.abel.aov.client.renderer;

import com.abel.aov.client.model.FlorentinoSwordModel;
import com.abel.aov.item.FlorentinoSwordItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class FlorentinoSwordRenderer extends GeoItemRenderer<FlorentinoSwordItem> {
    public FlorentinoSwordRenderer() {
        super(new FlorentinoSwordModel());
    }
}