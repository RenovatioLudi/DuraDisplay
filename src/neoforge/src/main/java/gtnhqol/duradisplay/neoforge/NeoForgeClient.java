package gtnhqol.duradisplay.neoforge;

import gtnhqol.duradisplay.DuraDisplay;
import gtnhqol.duradisplay.gui.ConfigScreen;
import gtnhqol.duradisplay.util.DurabilityLikeInfo;
import net.minecraft.world.item.ItemStack;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.loading.FMLPaths;
import net.neoforged.neoforge.capabilities.Capabilities;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;
//#if 1.21.1
import net.neoforged.neoforge.energy.IEnergyStorage;
//#else
import net.neoforged.neoforge.transfer.access.ItemAccess;
import net.neoforged.neoforge.transfer.energy.EnergyHandler;
//#endif
import org.jetbrains.annotations.Nullable;

/** NeoForge client entrypoint. */
@Mod(value = DuraDisplay.MODID, dist = Dist.CLIENT)
public final class NeoForgeClient {

    public NeoForgeClient(ModContainer container) {
        container.registerExtensionPoint(IConfigScreenFactory.class, (mod, parent) -> ConfigScreen.create(parent));
        DuraDisplay.init(FMLPaths.CONFIGDIR.get());
        DuraDisplay.energyProvider = NeoForgeClient::queryEnergy;
    }

    @Nullable
    private static DurabilityLikeInfo queryEnergy(ItemStack stack) {
        //#if 1.21.1
        IEnergyStorage storage = stack.getCapability(Capabilities.EnergyStorage.ITEM);
        if (storage == null) return null;
        int max = storage.getMaxEnergyStored();
        if (max <= 0) return null;
        return DurabilityLikeInfo.of(storage.getEnergyStored(), max);
        //#else
        EnergyHandler handler = ItemAccess.forStack(stack).getCapability(Capabilities.Energy.ITEM);
        if (handler == null) return null;
        long max = handler.getCapacityAsLong();
        if (max <= 0) return null;
        return DurabilityLikeInfo.of(handler.getAmountAsLong(), max);
        //#endif
    }
}
