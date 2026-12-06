package com.astrotech.client;

import com.astrotech.item.AstroSuitItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class AstroSuitRenderer extends GeoArmorRenderer<AstroSuitItem> {
    public AstroSuitRenderer() {
        super(new AstroSuitModel());
    }
}
