package com.astrotech.mod.client;

import com.astrotech.mod.item.AstroChestplateItem;
import software.bernie.geckolib.renderer.GeoArmorRenderer;
import software.bernie.geckolib.renderer.layer.AutoGlowingGeoLayer;

public class AstroChestplateRenderer extends GeoArmorRenderer<AstroChestplateItem> {
    public AstroChestplateRenderer() {
        super(new AstroChestplateModel());
        this.addRenderLayer(new AutoGlowingGeoLayer<>(this));
    }
}
