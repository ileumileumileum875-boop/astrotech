package com.astrotech.client;

import com.astrotech.item.AstroSuitItem;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import software.bernie.geckolib.cache.object.GeoBone;
import software.bernie.geckolib.renderer.GeoArmorRenderer;

public class AstroSuitRenderer extends GeoArmorRenderer<AstroSuitItem> {
    public AstroSuitRenderer() {
        super(new AstroSuitModel());
    }

    @Override
    public RenderType getRenderType(AstroSuitItem animatable, ResourceLocation texture,
                                    MultiBufferSource bufferSource, float partialTick) {
        // Use entityTranslucent so semi-transparent orange plasma energy renders with real alpha transparency!
        return RenderType.entityTranslucent(texture);
    }

    @Override
    public void renderRecursively(PoseStack poseStack, AstroSuitItem animatable, GeoBone bone, RenderType renderType,
                                  MultiBufferSource bufferSource, VertexConsumer buffer, boolean isReRender,
                                  float partialTick, int packedLight, int packedOverlay,
                                  float red, float green, float blue, float alpha) {
        String name = bone.getName();
        Entity entity = this.getCurrentEntity();
        if (entity == null) {
            entity = Minecraft.getInstance().player;
        }
        boolean accelMode = false;
        if (entity instanceof Player player) {
            accelMode = player.getPersistentData().getBoolean("astrotech_boost");
        }

        float ticks = (System.currentTimeMillis() % 1000000L) / 50.0F;

        boolean isSpinner = false;
        float angleRad = 0.0F;
        float outAlpha = alpha;
        int outLight = packedLight;

        if ("front_core_spinner".equals(name)) {
            isSpinner = true;
            float speed = accelMode ? 1.45F : 0.42F;
            angleRad = (ticks * speed) % ((float) (Math.PI * 2.0));
            outLight = 15728880;
        } else if ("back_orange_energy".equals(name)) {
            // Orange plasma energy inside the wheel rotates & glows with translucency!
            isSpinner = true;
            float speed = accelMode ? 1.35F : 0.36F;
            angleRad = -((ticks * speed) % ((float) (Math.PI * 2.0)));
            outAlpha = 0.72F;
            outLight = 15728880;
        } else if ("back_energy_lines".equals(name)) {
            // Radial & concentric grid lines inside the orange energy rotate too!
            isSpinner = true;
            float speed = accelMode ? 1.85F : 0.52F;
            angleRad = (ticks * speed) % ((float) (Math.PI * 2.0));
            outLight = 15728880;
        }

        if (isSpinner) {
            poseStack.pushPose();
            float px = bone.getPivotX() / 16.0F;
            float py = bone.getPivotY() / 16.0F;
            float pz = bone.getPivotZ() / 16.0F;
            poseStack.translate(px, py, pz);
            poseStack.mulPose(Axis.ZP.rotation(angleRad));
            poseStack.translate(-px, -py, -pz);

            // Re-fetch translucent VertexConsumer to ensure alpha blending is active
            RenderType translucentType = RenderType.entityTranslucent(this.getTextureLocation(animatable));
            VertexConsumer translucentBuffer = bufferSource.getBuffer(translucentType);

            super.renderRecursively(poseStack, animatable, bone, translucentType, bufferSource, translucentBuffer, isReRender,
                    partialTick, outLight, packedOverlay, red, green, blue, outAlpha);
            poseStack.popPose();
        } else {
            super.renderRecursively(poseStack, animatable, bone, renderType, bufferSource, buffer, isReRender,
                    partialTick, packedLight, packedOverlay, red, green, blue, alpha);
        }
    }
}
