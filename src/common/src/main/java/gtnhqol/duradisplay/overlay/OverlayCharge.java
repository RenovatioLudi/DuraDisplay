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

    private static boolean gtChecked;
    @Nullable
    private static Method gtGetElectricItem;
    @Nullable
    private static Method gtGetCharge;
    @Nullable
    private static Method gtGetMaxCharge;

    public OverlayCharge() {
        super(DuraDisplayConfig.charge);
    }

    @Override
    protected DurabilityLikeInfo getDurabilityLikeInfo(ItemStack stack) {
        // GregTech's own EU first, as GTNH reads it: a converted FE view of the same item would be a second-hand number
        DurabilityLikeInfo gt = readGtCharge(stack);
        if (gt != null) return gt;
        if (DuraDisplay.energyProvider != null) {
            DurabilityLikeInfo info = DuraDisplay.energyProvider.apply(stack);
            if (info != null && !info.isNaN()) {
                return info;
            }
        }
        DurabilityLikeInfo ae2 = readAe2Power(stack);
        return ae2 != null ? ae2 : DurabilityLikeInfo.EMPTY;
    }

    /** EU of a GregTech CEu electric item, looked up by reflection so the mod runs without it. */
    @Nullable
    private static DurabilityLikeInfo readGtCharge(ItemStack stack) {
        if (!gtChecked) {
            gtChecked = true;
            try {
                gtGetElectricItem = Class.forName("com.gregtechceu.gtceu.api.capability.GTCapabilityHelper")
                        .getMethod("getElectricItem", ItemStack.class);
                Class<?> item = Class.forName("com.gregtechceu.gtceu.api.capability.IElectricItem");
                gtGetCharge = item.getMethod("getCharge");
                gtGetMaxCharge = item.getMethod("getMaxCharge");
            } catch (Throwable ignored) {
                gtGetElectricItem = null;
            }
        }
        if (gtGetElectricItem == null || stack.isEmpty()) return null;
        try {
            Object electric = gtGetElectricItem.invoke(null, stack);
            if (electric == null) return null;
            long max = (Long) gtGetMaxCharge.invoke(electric);
            if (max <= 0) return null;
            return DurabilityLikeInfo.of((double) (Long) gtGetCharge.invoke(electric), (double) max);
        } catch (Throwable ignored) {
            return null;
        }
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
