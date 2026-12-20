package gtnhqol.duradisplay.overlay;

import gtnhqol.duradisplay.config.DuraDisplayConfig;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import net.minecraft.world.item.ItemStack;

public final class OverlayDurability extends OverlayDurabilityLike {

    public OverlayDurability() {
        super(DuraDisplayConfig.durability);
    }

    @Override
    protected DurabilityLikeInfo getDurabilityLikeInfo(ItemStack stack) {
        if (!stack.isDamageableItem()) return DurabilityLikeInfo.EMPTY;
        if (OverlayGadgets.isAllowListed(stack)) return DurabilityLikeInfo.EMPTY;

        double max = stack.getMaxDamage();
        if (max <= 0) return DurabilityLikeInfo.EMPTY;
        double current = max - stack.getDamageValue();
        return DurabilityLikeInfo.of(current, max);
    }
}
