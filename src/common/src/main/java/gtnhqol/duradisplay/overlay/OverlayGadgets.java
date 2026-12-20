package gtnhqol.duradisplay.overlay;

import gtnhqol.duradisplay.config.DuraDisplayConfig;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Set;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class OverlayGadgets extends OverlayDurabilityLike {

    // Modern equivalents of GTNH's AllowListUnLocalized (item.flintAndSteel and AE2 cutting knives)
    private static final Set<String> ALLOW_LIST_IDS = Set.of(
            "minecraft:flint_and_steel",
            "ae2:certus_quartz_cutting_knife",
            "ae2:nether_quartz_cutting_knife"
    );

    @Nullable
    private static Set<Item> allowListItems;

    public OverlayGadgets() {
        super(DuraDisplayConfig.gadgets);
    }

    private static Set<Item> allowListItems() {
        if (allowListItems == null) {
            Set<Item> items = Collections.newSetFromMap(new IdentityHashMap<>());
            for (Item item : BuiltInRegistries.ITEM) {
                if (ALLOW_LIST_IDS.contains(BuiltInRegistries.ITEM.getKey(item).toString())) {
                    items.add(item);
                }
            }
            allowListItems = items;
        }
        return allowListItems;
    }

    public static boolean isAllowListed(ItemStack stack) {
        if (!stack.isDamageableItem()) return false;
        return allowListItems().contains(stack.getItem());
    }

    @Override
    protected DurabilityLikeInfo getDurabilityLikeInfo(ItemStack stack) {
        if (!isAllowListed(stack)) return DurabilityLikeInfo.EMPTY;
        double max = stack.getMaxDamage();
        if (max <= 0) return DurabilityLikeInfo.EMPTY;
        double current = max - stack.getDamageValue();
        return DurabilityLikeInfo.of(current, max);
    }
}
