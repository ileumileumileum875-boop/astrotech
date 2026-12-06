package com.astrotech.event;

import com.astrotech.AstroTechMod;
import com.astrotech.init.ModItems;
import com.astrotech.init.ModParticles;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.Vec3;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = AstroTechMod.MODID)
public class AstroFlightHandler {

    public static boolean isWearingSuit(Player player) {
        return player.getItemBySlot(EquipmentSlot.CHEST).is(ModItems.ASTRO_CHESTPLATE.get());
    }

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END) return;
        Player player = event.player;
        boolean wearing = isWearingSuit(player);

        if (wearing) {
            // Enable Creative-style smooth slow flight via double-tap Space
            if (!player.getAbilities().mayfly) {
                player.getAbilities().mayfly = true;
                if (!player.level().isClientSide) {
                    player.onUpdateAbilities();
                }
            }
            player.fallDistance = 0.0F;

            boolean boosting = player.getPersistentData().getBoolean("astrotech_boost");

            if (player.getAbilities().flying) {
                if (boosting) {
                    // Alt held: 3x+ speed with sharp staccato warp-step bursts ("딱 딱 끊겨서 날아다니고")
                    applyStaccatoWarpFlight(player);
                    if (!player.level().isClientSide && player.level() instanceof ServerLevel serverLevel) {
                        spawnCustomParticles(serverLevel, player, true);
                    }
                } else {
                    // Normal double-tap Space flight: smooth & gentle custom particles
                    if (!player.level().isClientSide && player.level() instanceof ServerLevel serverLevel) {
                        if (player.tickCount % 3 == 0) {
                            spawnCustomParticles(serverLevel, player, false);
                        }
                    }
                }
            } else if (boosting) {
                // Even when hovering/jumping, holding Alt emits intense core & wheel energy sparks
                if (!player.level().isClientSide && player.level() instanceof ServerLevel serverLevel) {
                    spawnCustomParticles(serverLevel, player, true);
                }
            }
        } else {
            // Cleanly revoke flight when suit is unequipped in Survival/Adventure
            if (!player.isCreative() && !player.isSpectator() && player.getAbilities().mayfly) {
                player.getAbilities().mayfly = false;
                player.getAbilities().flying = false;
                player.getPersistentData().putBoolean("astrotech_boost", false);
                if (!player.level().isClientSide) {
                    player.onUpdateAbilities();
                }
            }
        }
    }

    public static void applyStaccatoWarpFlight(Player player) {
        // Every 4 ticks: sharp high-speed directional burst (~3.5x normal flight speed)
        // Between bursts: hard air-brake deceleration -> creates rhythmic "딱! 딱! 딱!" stepped dash motion
        int cycle = player.tickCount % 4;
        if (cycle == 0) {
            Vec3 look = player.getLookAngle().normalize();
            double verticalAdjust = 0.0;
            if (player.zza < -0.05F) {
                look = look.scale(-0.7);
            }
            Vec3 burstVel = new Vec3(look.x * 1.65, look.y * 1.45 + verticalAdjust, look.z * 1.65);
            player.setDeltaMovement(burstVel);
            player.hurtMarked = true;
        } else {
            Vec3 current = player.getDeltaMovement();
            player.setDeltaMovement(current.scale(0.28));
        }
    }

    private static void spawnCustomParticles(ServerLevel level, Player player, boolean intense) {
        RandomSource rand = player.getRandom();
        Vec3 look = player.getLookAngle();
        Vec3 forward = new Vec3(look.x, 0, look.z).normalize();
        if (forward.lengthSqr() < 1.0E-4) {
            forward = new Vec3(0, 0, 1);
        }
        Vec3 right = new Vec3(-forward.z, 0, forward.x);

        double chestY = player.getY() + 1.15;
        // Front Core position
        Vec3 corePos = new Vec3(player.getX(), chestY, player.getZ()).add(forward.scale(0.45));
        // Back Anti-Gravity Wheel center
        Vec3 backPos = new Vec3(player.getX(), chestY + 0.05, player.getZ()).subtract(forward.scale(0.42));

        int coreCount = intense ? 6 : 1;
        for (int i = 0; i < coreCount; i++) {
            double angle = rand.nextDouble() * Math.PI * 2.0;
            double radius = intense ? 0.28 : 0.14;
            Vec3 offset = right.scale(Math.cos(angle) * radius).add(0, Math.sin(angle) * radius, 0);
            Vec3 p = corePos.add(offset);
            level.sendParticles(ModParticles.ASTRO_SPARK.get(),
                    p.x, p.y, p.z, 1,
                    forward.x * 0.12, (rand.nextDouble() - 0.5) * 0.08, forward.z * 0.12,
                    intense ? 0.08 : 0.02);
        }

        int wheelCount = intense ? 14 : 2;
        for (int i = 0; i < wheelCount; i++) {
            double angle = rand.nextDouble() * Math.PI * 2.0;
            double radius = intense ? (0.45 + rand.nextDouble() * 0.65) : (0.55 + rand.nextDouble() * 0.35);
            Vec3 offset = right.scale(Math.cos(angle) * radius).add(0, Math.sin(angle) * radius, 0);
            Vec3 p = backPos.add(offset);
            level.sendParticles(ModParticles.ASTRO_SPARK.get(),
                    p.x, p.y, p.z, 1,
                    -forward.x * (intense ? 0.25 : 0.05),
                    (rand.nextDouble() - 0.5) * 0.12,
                    -forward.z * (intense ? 0.25 : 0.05),
                    intense ? 0.12 : 0.02);
        }
    }
}
