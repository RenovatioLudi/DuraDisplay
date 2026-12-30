package gtnhqol.duradisplay.forge;

import gtnhqol.duradisplay.DuraDisplay;
import gtnhqol.duradisplay.gui.ConfigScreen;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import net.minecraft.world.item.ItemStack;
import net.minecraftforge.api.distmarker.Dist;
import net.minecraftforge.client.ConfigScreenHandler;
import net.minecraftforge.common.capabilities.ForgeCapabilities;
import net.minecraftforge.energy.IEnergyStorage;
import net.minecraftforge.fml.IExtensionPoint;
import net.minecraftforge.fml.ModLoadingContext;
import net.minecraftforge.fml.common.Mod;
import net.minecraftforge.fml.loading.FMLEnvironment;
import net.minecraftforge.fml.loading.FMLPaths;
import net.minecraftforge.network.NetworkConstants;
import org.jetbrains.annotations.Nullable;

/** Forge 1.20.1 entrypoint (client-only). */
@Mod(DuraDisplay.MODID)
public final class ForgeEntry {

    public ForgeEntry() {
        ModLoadingContext.get().registerExtensionPoint(
                IExtensionPoint.DisplayTest.class,
                () -> new IExtensionPoint.DisplayTest(() -> NetworkConstants.IGNORESERVERONLY, (a, b) -> true));
        if (FMLEnvironment.dist != Dist.CLIENT) return;
        Client.init();
    }

    private static final class Client {
        static void init() {
            DuraDisplay.init(FMLPaths.CONFIGDIR.get());
            DuraDisplay.energyProvider = Client::queryEnergy;
            ModLoadingContext.get().registerExtensionPoint(ConfigScreenHandler.ConfigScreenFactory.class,
                    () -> new ConfigScreenHandler.ConfigScreenFactory((mc, parent) -> ConfigScreen.create(parent)));
        }

        @Nullable
        private static DurabilityLikeInfo queryEnergy(ItemStack stack) {
            IEnergyStorage storage = stack.getCapability(ForgeCapabilities.ENERGY).orElse(null);
            if (storage == null) return null;
            int max = storage.getMaxEnergyStored();
            if (max <= 0) return null;
            return DurabilityLikeInfo.of(storage.getEnergyStored(), max);
        }
    }
}
