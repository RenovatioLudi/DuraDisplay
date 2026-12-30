package gtnhqol.duradisplay.render;

import gtnhqol.duradisplay.overlay.Overlay;
import gtnhqol.duradisplay.overlay.OverlayCharge;
import gtnhqol.duradisplay.overlay.OverlayContainer;
import gtnhqol.duradisplay.overlay.OverlayDurability;
import gtnhqol.duradisplay.overlay.OverlayDurabilityLike;
import gtnhqol.duradisplay.overlay.OverlayGadgets;
import gtnhqol.duradisplay.overlay.OverlayPotionBrew;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public final class DurabilityRenderer {

    /** Guard matching GTNH's DurabilityRenderer.Execute; set false to fall back to vanilla bars. */
    public static boolean execute = true;

    private static final Overlay[] OVERLAYS = {
            new OverlayCharge(),
            new OverlayContainer(),
            new OverlayDurability(),
            new OverlayGadgets(),
            new OverlayPotionBrew()
    };

    private static final boolean[] PASSES = {false, true};

    private DurabilityRenderer() {
    }

    //#if <=1.21.1
    public static void render(GuiGraphics graphics, @Nullable Font font, ItemStack stack, int xPosition, int yPosition) {
        if (stack == null || stack.isEmpty()) return;
        if (font == null && (font = Minecraft.getInstance().font) == null) return;

        // every bar first, then every text, so text stays readable where two modules share an item
        for (boolean text : PASSES) {
            for (Overlay handler : OVERLAYS) {
                if ((handler.config().style == OverlayDurabilityLike.Style.Text) != text) continue;
                OverlayRenderer overlay = handler.getRenderer(stack);
                if (overlay != null) {
                    overlay.render(graphics, font, xPosition, yPosition);
                }
            }
        }
    }
    //#else
    public static void render(GuiGraphicsExtractor graphics, @Nullable Font font, ItemStack stack, int xPosition,
            int yPosition) {
        if (stack == null || stack.isEmpty()) return;
        if (font == null && (font = Minecraft.getInstance().font) == null) return;

        // every bar first, then every text, so text stays readable where two modules share an item
        for (boolean text : PASSES) {
            for (Overlay handler : OVERLAYS) {
                if ((handler.config().style == OverlayDurabilityLike.Style.Text) != text) continue;
                OverlayRenderer overlay = handler.getRenderer(stack);
                if (overlay != null) {
                    overlay.render(graphics, font, xPosition, yPosition);
                }
            }
        }
    }
    //#endif
}
