package gtnhqol.duradisplay.smoketest;

import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.client.event.ClientTickEvent;
import net.neoforged.neoforge.common.NeoForge;

@Mod(value = "duradisplay_smoketest", dist = Dist.CLIENT)
public final class DuraDisplaySmokeNeoForge {
    public DuraDisplaySmokeNeoForge() {
        DuraDisplaySmoke core = new DuraDisplaySmoke();
        NeoForge.EVENT_BUS.addListener((ClientTickEvent.Post e) -> core.tick());
    }
}
