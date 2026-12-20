package gtnhqol.duradisplay.smoketest;

import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.common.MinecraftForge;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;

@Mod("duradisplay_smoketest")
public final class DuraDisplaySmokeForge {
    public DuraDisplaySmokeForge() {
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        DuraDisplaySmoke core = new DuraDisplaySmoke();
        MinecraftForge.EVENT_BUS.addListener((TickEvent.ClientTickEvent e) -> {
            if (e.phase == TickEvent.Phase.END) core.tick();
        });
    }
}
