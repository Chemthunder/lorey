package xyz.chemthunder.lorey.common;

import com.mojang.serialization.Codec;
import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.entity.event.v1.ServerPlayerEvents;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayNetworking;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.resources.Identifier;
import net.minecraft.world.phys.Vec3;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import xyz.chemthunder.lorey.common.command.LoreyCommand;
import xyz.chemthunder.lorey.common.network.serverbound.SetHoldingPayload;
import xyz.chemthunder.lorey.common.network.serverbound.SetRightClickDownPayload;
import xyz.chemthunder.lorey.common.util.Roach;

/**
 * @author Chemthunder
 */
public class Lorey implements ModInitializer {
	public static final String MOD_ID = "lorey";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	public static final AttachmentType<Roach> ROACH = AttachmentRegistry.create(
			id("roach_data"),
			builder -> builder
					.persistent(Roach.CODEC)
					.syncWith(Roach.STREAM_CODEC, AttachmentSyncPredicate.all())
					.copyOnDeath()
	);

	public static final AttachmentType<Boolean> RIGHT_CLICK_DOWN = AttachmentRegistry.create(
			id("right_click_down"),
			builder -> builder
					.persistent(Codec.BOOL)
					.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
	);

	public static final AttachmentType<Boolean> IS_HOLDING = AttachmentRegistry.create(
			id("is_holding"),
			builder -> builder
					.persistent(Codec.BOOL)
					.syncWith(ByteBufCodecs.BOOL, AttachmentSyncPredicate.all())
	);

	public static final AttachmentType<Vec3> CLIMB_POS = AttachmentRegistry.create(
			id("climb_pos"),
			builder -> builder
					.persistent(Vec3.CODEC)
					.syncWith(Vec3.STREAM_CODEC, AttachmentSyncPredicate.all())
	);

	public void onInitialize() {
		PayloadTypeRegistry.playC2S().register(SetRightClickDownPayload.TYPE, SetRightClickDownPayload.CODEC);
		PayloadTypeRegistry.playC2S().register(SetHoldingPayload.TYPE, SetHoldingPayload.CODEC);

		ServerPlayNetworking.registerGlobalReceiver(SetRightClickDownPayload.TYPE, new SetRightClickDownPayload.Receiver());
		ServerPlayNetworking.registerGlobalReceiver(SetHoldingPayload.TYPE, new SetHoldingPayload.Receiver());

		CommandRegistrationCallback.EVENT.register(LoreyCommand::load);

		ServerPlayerEvents.JOIN.register(player -> {
			player.setAttached(RIGHT_CLICK_DOWN, false);
			player.setAttached(IS_HOLDING, false);
		});

		LOGGER.info("roaching it");
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
