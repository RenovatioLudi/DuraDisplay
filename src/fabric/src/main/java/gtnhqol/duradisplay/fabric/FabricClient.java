package gtnhqol.duradisplay.fabric;

import gtnhqol.duradisplay.DuraDisplay;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import java.lang.reflect.Field;
import java.lang.reflect.Method;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

/** Fabric client entrypoint. */
public final class FabricClient implements ClientModInitializer {

    @Override
    public void onInitializeClient() {
        DuraDisplay.init(FabricLoader.getInstance().getConfigDir());
        initEnergyProvider();
    }

    private static void initEnergyProvider() {
        try {
            Class<?> storageCls = Class.forName("team.reborn.energy.api.EnergyStorage");
            Field itemField = storageCls.getField("ITEM");
            Object itemLookup = itemField.get(null);
            Class<?> ctxCls = Class.forName("net.fabricmc.fabric.api.transfer.v1.context.ContainerItemContext");
            Method withConstant = ctxCls.getMethod("withConstant", ItemStack.class);
            Method findMethod = itemLookup.getClass().getMethod("find", ItemStack.class, Object.class);
            Method getAmount = storageCls.getMethod("getAmount");
            Method getCapacity = storageCls.getMethod("getCapacity");

            DuraDisplay.energyProvider = stack -> queryEnergy(itemLookup, withConstant, findMethod,
                    getAmount, getCapacity, stack);
        } catch (Throwable ignored) {
            // Team Reborn Energy API is optional
        }
    }

    @Nullable
    private static DurabilityLikeInfo queryEnergy(Object lookup, Method withConstant, Method find,
            Method getAmount, Method getCapacity, ItemStack stack) {
        try {
            Object ctx = withConstant.invoke(null, stack);
            Object storage = find.invoke(lookup, stack, ctx);
            if (storage == null) return null;
            long max = ((Number) getCapacity.invoke(storage)).longValue();
            if (max <= 0) return null;
            long current = ((Number) getAmount.invoke(storage)).longValue();
            return DurabilityLikeInfo.of(current, max);
        } catch (Throwable ignored) {
            return null;
        }
    }
}
