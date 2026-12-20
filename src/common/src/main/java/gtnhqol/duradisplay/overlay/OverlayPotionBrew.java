package gtnhqol.duradisplay.overlay;

import gtnhqol.duradisplay.config.DuraDisplayConfig;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import net.minecraft.world.item.ItemStack;

/**
 * Retained for config parity with GTNH's potion_brew module. GTNH's 1.7.10 handlers (Botania brews and
 * Blood Magic AlchemyFlask) are not present on these Minecraft versions.
 */
public final class OverlayPotionBrew extends OverlayDurabilityLike {

    public OverlayPotionBrew() {
        super(DuraDisplayConfig.potionBrew);
    }

    @Override
    protected DurabilityLikeInfo getDurabilityLikeInfo(ItemStack stack) {
        return DurabilityLikeInfo.EMPTY;
    }
}
