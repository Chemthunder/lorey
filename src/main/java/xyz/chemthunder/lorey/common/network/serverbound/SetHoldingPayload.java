package xyz.chemthunder.lorey.common.network.serverbound;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.core.particles.DustParticleOptions;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.phys.Vec3;
import xyz.chemthunder.lorey.common.Lorey;

/**
 * @author Chemthunder
 */
public record SetHoldingPayload(boolean bl, Vec3 climbTarget) implements CustomPacketPayload {
    public static final Type<SetHoldingPayload> TYPE = new Type<>(Lorey.id("set_holding"));

    public static final StreamCodec<ByteBuf, SetHoldingPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SetHoldingPayload::bl,
            Vec3.STREAM_CODEC, SetHoldingPayload::climbTarget,
            SetHoldingPayload::new
    );

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static class Receiver implements ServerPlayNetworking.PlayPayloadHandler<SetHoldingPayload> {
        public void receive(SetHoldingPayload payload, ServerPlayNetworking.Context context) {
            ServerPlayer serverPlayer = context.player();
            serverPlayer.setAttached(Lorey.IS_HOLDING, payload.bl());
            serverPlayer.setAttached(Lorey.CLIMB_POS, payload.climbTarget());

            if (!payload.bl()) {
                serverPlayer.addDeltaMovement(new Vec3(0, 1, 0));

                ServerLevel serverLevel = serverPlayer.level();

                serverLevel.sendParticles(
                        new DustParticleOptions(0xFFff0000, 1.6F),
                        serverPlayer.getX(),
                        serverPlayer.getY() + 0.75,
                        serverPlayer.getZ(),
                        0,
                        0,
                        0,
                        1,
                        1
                );
            }
        }
    }
}


