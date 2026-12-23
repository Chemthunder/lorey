package xyz.chemthunder.lorey.common.network.serverbound;

import io.netty.buffer.ByteBuf;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import xyz.chemthunder.lorey.common.Lorey;

/**
 * @author Chemthunder
 */
public record SetRightClickDownPayload(boolean bl) implements CustomPacketPayload {
    public static final Type<SetRightClickDownPayload> TYPE = new Type<>(Lorey.id("set_rclick_down"));

    public static final StreamCodec<ByteBuf, SetRightClickDownPayload> CODEC = StreamCodec.composite(
            ByteBufCodecs.BOOL, SetRightClickDownPayload::bl,
            SetRightClickDownPayload::new
    );

    public Type<? extends CustomPacketPayload> type() {
        return TYPE;
    }

    public static class Receiver implements ServerPlayNetworking.PlayPayloadHandler<SetRightClickDownPayload> {
        public void receive(SetRightClickDownPayload payload, ServerPlayNetworking.Context context) {
            ServerPlayer serverPlayer = context.player();
            serverPlayer.setAttached(Lorey.RIGHT_CLICK_DOWN, payload.bl());
        }
    }
}
