package gtnhqol.duradisplay.render;

import net.minecraft.client.gui.Font;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif

public abstract class OverlayRenderer {

    //#if <=1.21.1
    public abstract void render(GuiGraphics graphics, Font font, int xPosition, int yPosition);
    //#else
    public abstract void render(GuiGraphicsExtractor graphics, Font font, int xPosition, int yPosition);
    //#endif
}
