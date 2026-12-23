package xyz.chemthunder.lorey.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.minecraft.client.Minecraft;
import net.minecraft.client.Options;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import xyz.chemthunder.lorey.common.network.serverbound.SetRightClickDownPayload;

/**
 * @author Chemthunder
 */
@Mixin(value = Minecraft.class)
public abstract class MinecraftMixin {
    @Shadow @Final public Options options;

    @Unique private boolean lorey$rightClickDown = false;

    @WrapOperation(
            method = "handleKeybinds",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/Minecraft;continueAttack(Z)V"
            )
    )
    private void lorey$isUsing(Minecraft instance, boolean bl, Operation<Void> original) {
        boolean rightClick = this.options.keyUse.isDown();

        if (rightClick != this.lorey$rightClickDown) {
            this.lorey$rightClickDown = rightClick;
            ClientPlayNetworking.send(new SetRightClickDownPayload(rightClick));
        }

        original.call(instance, bl);
    }
}
