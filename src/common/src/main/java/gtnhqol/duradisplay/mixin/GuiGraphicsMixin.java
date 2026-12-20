package gtnhqol.duradisplay.mixin;

import gtnhqol.duradisplay.config.DuraDisplayConfig;
import gtnhqol.duradisplay.render.DurabilityRenderer;
import net.minecraft.client.gui.Font;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.spongepowered.asm.mixin.Shadow;
//#endif
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

//#if <=1.21.1
@Mixin(GuiGraphics.class)
public abstract class GuiGraphicsMixin {

    @Redirect(
            method = "renderItemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/world/item/ItemStack;isBarVisible()Z"
            )
    )
    private boolean duradisplay$isBarVisible(ItemStack stack, Font font, ItemStack outerStack,
            int x, int y, @Nullable String count) {
        if (!DurabilityRenderer.execute || !DuraDisplayConfig.enable) {
            return stack.isBarVisible();
        }
        DurabilityRenderer.render((GuiGraphics) (Object) this, font, stack, x, y);
        return false;
    }
}
//#else
@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsMixin {

    @Shadow
    private void itemBar(ItemStack stack, int x, int y) {
    }

    @Redirect(
            method = "itemDecorations(Lnet/minecraft/client/gui/Font;Lnet/minecraft/world/item/ItemStack;IILjava/lang/String;)V",
            at = @At(
                    value = "INVOKE",
                    target = "Lnet/minecraft/client/gui/GuiGraphicsExtractor;itemBar(Lnet/minecraft/world/item/ItemStack;II)V"
            )
    )
    private void duradisplay$itemBar(GuiGraphicsExtractor instance, ItemStack stack, int x, int y,
            Font font, ItemStack outerStack, int outerX, int outerY, @Nullable String count) {
        if (!DurabilityRenderer.execute || !DuraDisplayConfig.enable) {
            this.itemBar(stack, x, y);
            return;
        }
        DurabilityRenderer.render(instance, font, stack, x, y);
    }
}
//#endif
