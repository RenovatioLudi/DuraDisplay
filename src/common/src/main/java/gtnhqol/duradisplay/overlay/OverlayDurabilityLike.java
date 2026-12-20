package gtnhqol.duradisplay.overlay;

import gtnhqol.duradisplay.config.ConfigDurabilityLike;
import gtnhqol.duradisplay.render.BarRenderer;
import gtnhqol.duradisplay.render.OverlayRenderer;
import gtnhqol.duradisplay.render.TextRenderer;
import gtnhqol.duradisplay.render.VerticalBarRenderer;
import gtnhqol.duradisplay.util.DurabilityFormatter;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public abstract class OverlayDurabilityLike extends Overlay {

    public enum Style {
        Text,
        Bar,
        VerticalBar
    }

    protected final ConfigDurabilityLike config;

    protected OverlayDurabilityLike(ConfigDurabilityLike config) {
        this.config = config;
    }

    @Override
    public ConfigDurabilityLike config() {
        return config;
    }

    protected abstract DurabilityLikeInfo getDurabilityLikeInfo(ItemStack itemStack);

    @Override
    @Nullable
    public OverlayRenderer getRenderer(ItemStack itemStack) {
        ConfigDurabilityLike cfg = config();
        if (!cfg.enabled) return null;
        DurabilityLikeInfo info = getDurabilityLikeInfo(itemStack);
        if (info.isNaN()) return null;
        if (!cfg.showWhenEmpty && info.isEmpty()) return null;
        if (!cfg.showWhenFull && info.isFull()) return null;

        double percent = info.percent();
        int color = cfg.colorType.get(percent, cfg);

        return switch (cfg.style) {
            case Bar -> BarRenderer.of(color, percent, cfg.smoothBar, cfg.barOffset, cfg.showBackground);
            case VerticalBar -> VerticalBarRenderer.of(color, percent, cfg.smoothBar, cfg.barOffset,
                    cfg.showBackground);
            default -> {
                String formatted = DurabilityFormatter.format(info.current, info.max, cfg.textFormat);
                yield formatted == null ? null : TextRenderer.of(formatted, color, cfg.numPadPosition);
            }
        };
    }
}
