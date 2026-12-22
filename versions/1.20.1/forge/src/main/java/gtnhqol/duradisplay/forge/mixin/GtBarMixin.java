package gtnhqol.duradisplay.forge.mixin;

import gtnhqol.duradisplay.config.DuraDisplayConfig;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Hides the bars GregTech CEu draws under its tools and batteries while the matching overlay is on, as GTNH
 * DuraDisplay turns GregTech's durability and charge bars off (ModSelfDrawnBar).
 */
@Pseudo
@Mixin(targets = "com.gregtechceu.gtceu.client.renderer.item.ToolChargeBarRenderer", remap = false)
public abstract class GtBarMixin {

    @Inject(method = "renderElectricBar", at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void duradisplay$chargeBar(CallbackInfoReturnable<Boolean> cir) {
        if (DuraDisplayConfig.enable && DuraDisplayConfig.charge.enabled) cir.setReturnValue(false);
    }

    @Inject(method = "renderDurabilityBar(Lnet/minecraft/client/gui/GuiGraphics;III)Z",
            at = @At("HEAD"), cancellable = true, remap = false, require = 0)
    private static void duradisplay$toolBar(CallbackInfoReturnable<Boolean> cir) {
        if (DuraDisplayConfig.enable && DuraDisplayConfig.durability.enabled) cir.setReturnValue(false);
    }
}
