package com.astrotech.mod.item;

import com.astrotech.mod.client.AstroChestplateRenderer;
import net.minecraft.client.model.HumanoidModel;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.ArmorMaterial;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraftforge.client.extensions.common.IClientItemExtensions;
import org.jetbrains.annotations.NotNull;
import org.joml.Vector3f;
import software.bernie.geckolib.animatable.GeoItem;
import software.bernie.geckolib.core.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.core.animation.AnimatableManager;
import software.bernie.geckolib.core.animation.AnimationController;
import software.bernie.geckolib.core.animation.RawAnimation;
import software.bernie.geckolib.util.GeckoLibUtil;

import java.util.function.Consumer;

public class AstroChestplateItem extends ArmorItem implements GeoItem {
    private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);

    private static final DustParticleOptions ASTRO_ORANGE_PARTICLE =
            new DustParticleOptions(new Vector3f(1.0f, 0.42f, 0.0f), 1.3f);

    public AstroChestplateItem(ArmorMaterial material, Type type, Properties properties) {
        super(material, type, properties);
    }

    @Override
    public void onArmorTick(ItemStack stack, Level level, Player player) {
        if (!level.isClientSide) {
            if (!player.isCreative() && !player.isSpectator() && !player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                player.onUpdateAbilities();
            }
        }

        if (level.isClientSide && player.getAbilities().flying) {
            double yawRad = Math.toRadians(player.getYRot());
            double backX = player.getX() + Math.sin(yawRad) * 0.45;
            double backZ = player.getZ() - Math.cos(yawRad) * 0.45;

            for (int i = 0; i < 3; i++) {
                double angle = level.random.nextDouble() * Math.PI * 2;
                double radius = 0.35 + level.random.nextDouble() * 0.25;
                double px = backX + Math.cos(angle) * radius;
                double pz = backZ + Math.sin(angle) * radius;
                double py = player.getY() + 1.0 + (level.random.nextDouble() - 0.5) * 0.2;

                level.addParticle(ASTRO_ORANGE_PARTICLE, px, py, pz, 0.0, -0.12, 0.0);
            }
            if (level.random.nextFloat() < 0.35f) {
                level.addParticle(ParticleTypes.FLAME, backX, player.getY() + 0.9, backZ, 0.0, -0.08, 0.0);
            }
        }
    }

    @Override
    public void initializeClient(Consumer<IClientItemExtensions> consumer) {
        consumer.accept(new IClientItemExtensions() {
            private AstroChestplateRenderer renderer;

            @Override
            public @NotNull HumanoidModel<?> getHumanoidArmorModel(
                    LivingEntity livingEntity, ItemStack itemStack,
                    EquipmentSlot equipmentSlot, HumanoidModel<?> original) {
                if (this.renderer == null) {
                    this.renderer = new AstroChestplateRenderer();
                }
                this.renderer.prepForRender(livingEntity, itemStack, equipmentSlot, original);
                return this.renderer;
            }
        });
    }

    @Override
    public void registerControllers(AnimatableManager.ControllerRegistrar controllers) {
        controllers.add(new AnimationController<>(this, "spin_controller", 0, state ->
                state.setAndContinue(RawAnimation.begin().thenLoop("animation.astro_suit.idle_spin"))));
    }

    @Override
    public AnimatableInstanceCache getAnimatableInstanceCache() {
        return this.cache;
    }
}
