package gtnhqol.duradisplay.overlay;

import gtnhqol.duradisplay.config.ConfigDurabilityLike;
import gtnhqol.duradisplay.render.OverlayRenderer;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class Overlay {

    public abstract ConfigDurabilityLike config();

    @Nullable
    public abstract OverlayRenderer getRenderer(ItemStack itemStack);
}
