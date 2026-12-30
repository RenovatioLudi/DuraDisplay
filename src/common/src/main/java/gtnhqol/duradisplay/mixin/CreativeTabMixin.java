package gtnhqol.duradisplay.mixin;

import net.minecraft.client.gui.screens.inventory.CreativeModeInventoryScreen;
import org.spongepowered.asm.mixin.Mixin;
//#if <=1.21.1
import gtnhqol.duradisplay.render.DurabilityRenderer;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
//#endif

/**
 * The icons on the creative inventory's tabs keep vanilla's bar, as in the original. From 26.1 the game draws them
 * without decorations, so there is nothing to do there.
 */
@Mixin(CreativeModeInventoryScreen.class)
public abstract class CreativeTabMixin {

    //#if <=1.21.1
    @Inject(method = "renderTabButton", at = @At("HEAD"))
    private void duradisplay$tabStart(CallbackInfo ci) {
        DurabilityRenderer.execute = false;
    }

    @Inject(method = "renderTabButton", at = @At("RETURN"))
    private void duradisplay$tabEnd(CallbackInfo ci) {
        DurabilityRenderer.execute = true;
    }
    //#endif
}
