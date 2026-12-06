package com.astrotech.client;

import com.astrotech.AstroTechMod;
import com.astrotech.item.AstroSuitItem;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.constant.DataTickets;
import software.bernie.geckolib.core.animatable.model.CoreGeoBone;
import software.bernie.geckolib.core.animation.AnimationState;
import software.bernie.geckolib.model.GeoModel;

public class AstroSuitModel extends GeoModel<AstroSuitItem> {
    @Override
    public ResourceLocation getModelResource(AstroSuitItem animatable) {
        return new ResourceLocation(AstroTechMod.MODID, "geo/astro_suit.geo.json");
    }

    @Override
    public ResourceLocation getTextureResource(AstroSuitItem animatable) {
        return new ResourceLocation(AstroTechMod.MODID, "textures/armor/astro_suit.png");
    }

    @Override
    public ResourceLocation getAnimationResource(AstroSuitItem animatable) {
        return new ResourceLocation(AstroTechMod.MODID, "animations/astro_suit.animation.json");
    }

    @Override
    public void setCustomAnimations(AstroSuitItem animatable, long instanceId, AnimationState<AstroSuitItem> animationState) {
        super.setCustomAnimations(animatable, instanceId, animationState);

        CoreGeoBone coreBone = this.getAnimationProcessor().getBone("front_core_spinner");
        CoreGeoBone wheelBone = this.getAnimationProcessor().getBone("back_antigrav_wheel");

        Entity entity = animationState.getData(DataTickets.ENTITY);
        boolean boosting = false;
        float time = 0.0F;

        if (entity != null) {
            time = entity.tickCount + animationState.getPartialTick();
            if (entity instanceof Player player) {
                boosting = player.getPersistentData().getBoolean("astrotech_boost");
            }
        } else if (Minecraft.getInstance().player != null) {
            Player p = Minecraft.getInstance().player;
            time = p.tickCount + animationState.getPartialTick();
            boosting = p.getPersistentData().getBoolean("astrotech_boost");
        }

        // Smooth continuous spin; 6x ultra-fast spin when Alt is held
        float speed = boosting ? 0.45F : 0.08F;
        float angle = (time * speed) % ((float) (Math.PI * 2.0));

        if (coreBone != null) {
            coreBone.setRotZ(angle);
        }
        if (wheelBone != null) {
            wheelBone.setRotZ(-angle);
        }
    }
}
