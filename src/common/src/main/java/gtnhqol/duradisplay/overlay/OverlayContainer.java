package gtnhqol.duradisplay.overlay;

import gtnhqol.duradisplay.config.DuraDisplayConfig;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import net.minecraft.world.item.BundleItem;
import net.minecraft.world.item.ItemStack;

public final class OverlayContainer extends OverlayDurabilityLike {

    private static final int BUNDLE_MAX_WEIGHT = 64;

    public OverlayContainer() {
        super(DuraDisplayConfig.container);
    }

    @Override
    protected DurabilityLikeInfo getDurabilityLikeInfo(ItemStack stack) {
        if (!(stack.getItem() instanceof BundleItem)) {
            return DurabilityLikeInfo.EMPTY;
        }
        int used = Math.round(BundleItem.getFullnessDisplay(stack) * BUNDLE_MAX_WEIGHT);
        int remaining = Math.max(0, BUNDLE_MAX_WEIGHT - used);
        if (DuraDisplayConfig.showFullness) {
            return DurabilityLikeInfo.of(used, BUNDLE_MAX_WEIGHT);
        } else {
            return DurabilityLikeInfo.of(remaining, BUNDLE_MAX_WEIGHT);
        }
    }
}
