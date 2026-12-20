package gtnhqol.duradisplay;

import com.mojang.logging.LogUtils;
import gtnhqol.duradisplay.config.DuraDisplayConfig;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import java.nio.file.Path;
import java.util.function.Function;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

public final class DuraDisplay {

    public static final String MODID = "duradisplay";
    public static final Logger LOGGER = LogUtils.getLogger();

    /** Loader-provided energy lookup (Forge/NeoForge capabilities or Fabric Energy API). */
    @Nullable
    public static Function<ItemStack, DurabilityLikeInfo> energyProvider;

    private DuraDisplay() {
    }

    public static void init(Path configDir) {
        DuraDisplayConfig.load(configDir);
        LOGGER.info("DuraDisplay initialized (enable={})", DuraDisplayConfig.enable);
    }
}
