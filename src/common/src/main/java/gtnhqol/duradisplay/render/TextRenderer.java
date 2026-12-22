package gtnhqol.duradisplay.render;

import net.minecraft.client.gui.Font;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
import org.jetbrains.annotations.Nullable;

public final class TextRenderer extends OverlayRenderer {

    @Nullable
    private String value;
    private int color;
    private int position;

    private static final TextRenderer REUSE = new TextRenderer(null, 0, 2);

    public TextRenderer(@Nullable String value, int color, int numpadPosition) {
        this.value = value;
        this.color = color;
        this.position = numpadPosition;
    }

    public static TextRenderer of(@Nullable String value, int color, int numpadPosition) {
        REUSE.value = value;
        REUSE.color = color;
        REUSE.position = numpadPosition;
        return REUSE;
    }

    private int getX(int xPosition, int stringWidth) {
        return switch (position) {
            case 1, 4, 7 -> (xPosition * 2) + 2;
            case 3, 6, 9 -> (xPosition + 20) * 2 - stringWidth - 10;
            default -> (xPosition + 8) * 2 + 1 + stringWidth / 2 - stringWidth;
        };
    }

    private int getY(int yPosition) {
        return switch (position) {
            case 7, 8, 9 -> (yPosition * 2) + 2;
            case 4, 5, 6 -> (yPosition * 2) + 11;
            default -> (yPosition * 2) + 22;
        };
    }

    //#if <=1.21.1
    @Override
    public void render(GuiGraphics graphics, Font font, int xPosition, int yPosition) {
        if (value == null || value.isEmpty()) return;
        int argb = 0xFF000000 | (color & 0xFFFFFF);
        int stringWidth = font.width(value);
        int x = getX(xPosition, stringWidth);
        int y = getY(yPosition);

        var pose = graphics.pose();
        pose.pushPose();
        pose.translate(0.0F, 0.0F, 200.0F);
        pose.scale(0.5F, 0.5F, 1.0F);

        if (!SmoothText.draw(graphics, font, value, x, y, argb)) {
            graphics.drawString(font, value, x + 1, y, 0xFF000000, false);
            graphics.drawString(font, value, x - 1, y, 0xFF000000, false);
            graphics.drawString(font, value, x, y + 1, 0xFF000000, false);
            graphics.drawString(font, value, x, y - 1, 0xFF000000, false);

            pose.translate(0.0F, 0.0F, 1.0F);
            graphics.drawString(font, value, x, y, argb, false);
        }

        pose.popPose();
    }
    //#else
    @Override
    public void render(GuiGraphicsExtractor graphics, Font font, int xPosition, int yPosition) {
        if (value == null || value.isEmpty()) return;
        int argb = 0xFF000000 | (color & 0xFFFFFF);
        int stringWidth = font.width(value);
        int x = getX(xPosition, stringWidth);
        int y = getY(yPosition);

        var pose = graphics.pose();
        pose.pushMatrix();
        pose.scale(0.5F, 0.5F);

        if (!SmoothText.draw(graphics, font, value, x, y, argb)) {
            graphics.text(font, value, x + 1, y, 0xFF000000, false);
            graphics.text(font, value, x - 1, y, 0xFF000000, false);
            graphics.text(font, value, x, y + 1, 0xFF000000, false);
            graphics.text(font, value, x, y - 1, 0xFF000000, false);

            graphics.text(font, value, x, y, argb, false);
        }

        pose.popMatrix();
    }
    //#endif
}
