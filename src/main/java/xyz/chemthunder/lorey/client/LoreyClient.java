package xyz.chemthunder.lorey.client;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import xyz.chemthunder.lorey.client.event.HandleClimbEvent;

/**
 * @author Chemthunder
 */
@Environment(EnvType.CLIENT)
public class LoreyClient implements ClientModInitializer {
    public void onInitializeClient() {
        ClientTickEvents.START_CLIENT_TICK.register(new HandleClimbEvent());
    }
}
