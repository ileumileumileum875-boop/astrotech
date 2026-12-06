package com.astrotech.mod.client;

import com.astrotech.mod.AstroTechMod;
import com.astrotech.mod.item.AstroChestplateItem;
import net.minecraft.resources.ResourceLocation;
import software.bernie.geckolib.model.GeoModel;

public class AstroChestplateModel extends GeoModel<AstroChestplateItem> {
    @Override
    public ResourceLocation getModelResource(AstroChestplateItem animatable) {
        return new ResourceLocation(AstroTechMod.MOD_ID, "geo/astro_suit.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(AstroChestplateItem animatable) {
        return new ResourceLocation(AstroTechMod.MOD_ID, "textures/armor/astro_suit.png");
    }

    @Override
    public ResourceLocation getAnimationResource(AstroChestplateItem animatable) {
        return new ResourceLocation(AstroTechMod.MOD_ID, "animations/astro_suit.animation.json");
    }
}
