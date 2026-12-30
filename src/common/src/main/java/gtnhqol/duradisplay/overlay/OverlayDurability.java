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
        // Not isDamageableItem(): the original shows an unbreakable tool's damage too.
        if (stack.getMaxDamage() <= 0) return DurabilityLikeInfo.EMPTY;
        if (OverlayGadgets.isAllowListed(stack)) return DurabilityLikeInfo.EMPTY;

        double max = stack.getMaxDamage();
        double current = Math.max(0, max - stack.getDamageValue());
        return DurabilityLikeInfo.of(current, max);
    }
}
