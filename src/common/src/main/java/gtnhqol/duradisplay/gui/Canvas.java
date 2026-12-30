package gtnhqol.duradisplay.gui;

import java.util.List;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.network.chat.Component;
import net.minecraft.util.FormattedCharSequence;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#elif <26.4
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.GuiPipeline;
import com.mojang.blaze3d.platform.cursor.CursorTypes;
//#endif

/** The few drawing calls the settings screens use, whatever the game calls them. */
final class Canvas {

    //#if <=1.21.1
    private final GuiGraphics graphics;

    Canvas(GuiGraphics graphics) {
        this.graphics = graphics;
    }
    //#else
    private final GuiGraphicsExtractor graphics;

    Canvas(GuiGraphicsExtractor graphics) {
        this.graphics = graphics;
    }
    //#endif

    void text(Font font, String text, int x, int y, int rgb) {
        //#if <=1.21.1
        graphics.drawString(font, text, x, y, 0xFF000000 | rgb);
        //#else
        graphics.text(font, text, x, y, 0xFF000000 | rgb);
        //#endif
    }

    /** A button symbol; 1.7.10 drew these without a shadow. */
    void glyph(Font font, Component glyph, int x, int y, int rgb) {
        // at GUI scale 1 only some dots of these half size symbols show; this hair of a shift picks the ones 1.7.10 did
        //#if <=1.21.1
        graphics.pose().pushPose();
        graphics.pose().translate(-0.01f, 0.01f, 0);
        graphics.drawString(font, glyph, x, y, 0xFF000000 | rgb, false);
        graphics.pose().popPose();
        //#else
        graphics.pose().pushMatrix();
        graphics.pose().translate(-0.01f, 0.01f);
        graphics.text(font, glyph, x, y, 0xFF000000 | rgb, false);
        graphics.pose().popMatrix();
        //#endif
    }

    void centered(Font font, String text, int x, int y, int rgb) {
        text(font, text, x - font.width(text) / 2, y, rgb);
    }

    /** A symbol drawn twice as big; x and y are the top left corner on the screen. */
    void big(Font font, Component text, int x, int y, int rgb) {
        //#if <=1.21.1
        graphics.pose().pushPose();
        graphics.pose().translate(x, y, 0);
        graphics.pose().scale(2, 2, 1);
        glyph(font, text, 0, 0, rgb);
        graphics.pose().popPose();
        //#else
        graphics.pose().pushMatrix();
        graphics.pose().translate((float) x, (float) y);
        graphics.pose().scale(2, 2);
        glyph(font, text, 0, 0, rgb);
        graphics.pose().popMatrix();
        //#endif
    }

    void fill(int left, int top, int right, int bottom, int argb) {
        graphics.fill(left, top, right, bottom, argb);
    }

    void gradient(int left, int top, int right, int bottom, int topColor, int bottomColor) {
        graphics.fillGradient(left, top, right, bottom, topColor, bottomColor);
    }

    void clip(int left, int top, int right, int bottom) {
        graphics.enableScissor(left, top, right, bottom);
    }

    void unclip() {
        graphics.disableScissor();
    }

    /** Dirt tiles of 32 pixels, darkened to the given grey, as the old list and menu backgrounds were. */
    void dirt(int left, int top, int right, int bottom, int grey, int scroll) {
        var texture = Ids.of("minecraft", "textures/block/dirt.png");
        clip(left, top, right, bottom);
        //#if <=1.21.1
        graphics.setColor(grey / 255f, grey / 255f, grey / 255f, 1);
        //#endif
        for (int y = top - Math.floorMod(top + scroll, 32); y < bottom; y += 32) {
            for (int x = left - Math.floorMod(left, 32); x < right; x += 32) {
                //#if <=1.21.1
                graphics.blit(texture, x, y, 0, 0, 32, 32, 32, 32);
                //#elif <26.4
                graphics.blit(RenderPipelines.GUI_TEXTURED, texture, x, y, 0, 0, 32, 32, 32, 32,
                        0xFF000000 | grey << 16 | grey << 8 | grey);
                //#else
                graphics.blit(GuiPipeline.TEXTURED, texture, x, y, 0, 0, 32, 32, 32, 32,
                        0xFF000000 | grey << 16 | grey << 8 | grey);
                //#endif
            }
        }
        //#if <=1.21.1
        graphics.setColor(1, 1, 1, 1);
        //#endif
        unclip();
    }

    /** Draws a clickable widget in its disabled look, as Forge 1.7.10 drew its checkbox. */
    void darkWidget(AbstractWidget widget) {
        widget.active = false;
        widget(widget, -1, -1, 0);
        widget.active = true;
        //#if >=26.4
        // here the widget reads the real mouse, and asked for the "not allowed" cursor while it was dark
        if (widget.isHovered()) {
            graphics.requestCursor(CursorTypes.POINTING_HAND);
        }
        //#endif
    }

    void widget(AbstractWidget widget, int mouseX, int mouseY, float partialTick) {
        //#if <=1.21.1
        widget.render(graphics, mouseX, mouseY, partialTick);
        //#elif <26.4
        widget.extractRenderState(graphics, mouseX, mouseY, partialTick);
        //#else
        widget.extractRenderState(graphics);
        //#endif
    }

    void tooltip(Font font, List<FormattedCharSequence> lines, int x, int y) {
        //#if <=1.21.1
        graphics.renderTooltip(font, lines, x, y);
        //#else
        graphics.setTooltipForNextFrame(font, lines, x, y);
        //#endif
    }
}
