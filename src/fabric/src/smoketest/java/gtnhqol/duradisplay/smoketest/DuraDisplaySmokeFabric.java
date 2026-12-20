package gtnhqol.duradisplay.smoketest;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;

public final class DuraDisplaySmokeFabric implements ClientModInitializer {
    @Override
    public void onInitializeClient() {
        DuraDisplaySmoke core = new DuraDisplaySmoke();
        ClientTickEvents.END_CLIENT_TICK.register(mc -> core.tick());
    }
}
