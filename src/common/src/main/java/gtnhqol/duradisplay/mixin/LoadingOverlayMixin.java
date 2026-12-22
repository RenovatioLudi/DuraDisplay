package gtnhqol.duradisplay.mixin;

import gtnhqol.duradisplay.render.SmoothText;
import net.minecraft.client.gui.screens.LoadingOverlay;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Every resource reload shows a LoadingOverlay, and a reload can change the font. */
@Mixin(LoadingOverlay.class)
public abstract class LoadingOverlayMixin {

    @Inject(method = "<init>", at = @At("TAIL"))
    private void duradisplay$forgetFont(CallbackInfo ci) {
        SmoothText.forget();
    }
}
