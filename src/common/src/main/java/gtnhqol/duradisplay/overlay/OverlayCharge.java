package gtnhqol.duradisplay.overlay;

import gtnhqol.duradisplay.DuraDisplay;
import gtnhqol.duradisplay.config.DuraDisplayConfig;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import java.lang.reflect.Method;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class OverlayCharge extends OverlayDurabilityLike {

    private static boolean ae2Checked;
    @Nullable
    private static Class<?> ae2PowerClass;
    @Nullable
    private static Method ae2GetCurrent;
    @Nullable
    private static Method ae2GetMax;

    public OverlayCharge() {
        super(DuraDisplayConfig.charge);
    }

    @Override
    protected DurabilityLikeInfo getDurabilityLikeInfo(ItemStack stack) {
        if (DuraDisplay.energyProvider != null) {
            DurabilityLikeInfo info = DuraDisplay.energyProvider.apply(stack);
            if (info != null && !info.isNaN()) {
                return info;
            }
        }
        DurabilityLikeInfo ae2 = readAe2Power(stack);
        return ae2 != null ? ae2 : DurabilityLikeInfo.EMPTY;
    }

    @Nullable
    private static DurabilityLikeInfo readAe2Power(ItemStack stack) {
        if (!ae2Checked) {
            ae2Checked = true;
            try {
                Class<?> cls = Class.forName("appeng.api.implementations.items.IAEItemPowerStorage");
                ae2GetCurrent = cls.getMethod("getAECurrentPower", ItemStack.class);
                ae2GetMax = cls.getMethod("getAEMaxPower", ItemStack.class);
                ae2PowerClass = cls;
            } catch (Throwable ignored) {
                ae2PowerClass = null;
            }
        }
        if (ae2PowerClass == null || !ae2PowerClass.isInstance(stack.getItem())) {
            return null;
        }
        try {
            double max = ((Number) ae2GetMax.invoke(stack.getItem(), stack)).doubleValue();
            if (max <= 0) return null;
            double current = ((Number) ae2GetCurrent.invoke(stack.getItem(), stack)).doubleValue();
            return DurabilityLikeInfo.of(current, max);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
