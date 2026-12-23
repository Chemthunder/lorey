package xyz.chemthunder.lorey.client.event;

import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;
import xyz.chemthunder.lorey.common.Lorey;
import xyz.chemthunder.lorey.common.network.serverbound.SetHoldingPayload;

/**
 * @author Chemthunder
 */
@Environment(EnvType.CLIENT)
public class HandleClimbEvent implements ClientTickEvents.StartTick {
    public static @Nullable Vec3 climbPos = null;

    public void onStartTick(Minecraft client) {
        LocalPlayer localPlayer = client.player;
        if (localPlayer == null) return;

        ClientLevel localLevel = client.level;
        if (localLevel == null) return;

        if (localPlayer.hasAttached(Lorey.ROACH)) {
            boolean using = localPlayer.getAttachedOrElse(Lorey.RIGHT_CLICK_DOWN, false);

            if (localPlayer.getMainHandItem().isEmpty()) {
                if (using) {
                    if (climbPos == null) {
                        HitResult hitResult = localPlayer.pick(4.67, 0.0F, true);

                        if (hitResult instanceof BlockHitResult blockHitResult) {
                            if (!localLevel.getBlockState(blockHitResult.getBlockPos()).isAir()) {
                                climbPos = blockHitResult.getLocation();

                                client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.HORSE_BREATHE, 0.09F));

                                ClientPlayNetworking.send(new SetHoldingPayload(true, climbPos));
                            }
                        }
                    } else {
                        if (climbPos.distanceTo(localPlayer.position()) > 10) {
                            removeGrabPoint(localPlayer);

                            client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOGGED_HURT, 0.09F));
                        }
                    }
                } else {
                    if (climbPos != null) {
                        removeGrabPoint(localPlayer);

                        client.getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.BOGGED_HURT, 0.09F));
                    }
                }
            }

            if (climbPos != null) {
                localLevel.addParticle(
                        new DustParticleOptions(0xFFff0000, 2.0F),
                        climbPos.x,
                        climbPos.y,
                        climbPos.z,
                        0,
                        0,
                        0
                );
            }
        }
    }

    private void removeGrabPoint(LocalPlayer localPlayer) {
        ClientPlayNetworking.send(new SetHoldingPayload(false, climbPos));
        localPlayer.addDeltaMovement(new Vec3(0, 1, 0));
        climbPos = null;
    }
}

