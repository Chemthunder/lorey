package xyz.chemthunder.lorey.mixin;

import net.minecraft.world.entity.player.Player;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import xyz.chemthunder.lorey.common.Lorey;
import xyz.chemthunder.lorey.common.util.Roach;

/**
 * @author Chemthunder
 */
@Mixin(value = Player.class)
public abstract class PlayerMixin {
    @Inject(method = "tick", at = @At(value = "TAIL"))
    private void lorey$pullToTarget(CallbackInfo ci) {
        Player player = (Player) (Object) this;

        if (player.hasAttached(Lorey.ROACH)) {
            Roach.tick(player);
            Roach.tickAttributes(player);
        }
    }
}
