package com.abel.aov.client.renderer;

import com.abel.aov.item.MuradSwordItem;
import software.bernie.geckolib.renderer.GeoItemRenderer;

public class MuradSwordRenderer extends GeoItemRenderer<MuradSwordItem> {
    public MuradSwordRenderer() {
        super(new MuradSwordModel());
    }
}
