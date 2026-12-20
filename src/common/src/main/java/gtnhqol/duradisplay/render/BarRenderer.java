package gtnhqol.duradisplay.render;

import net.minecraft.client.gui.Font;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif

public final class BarRenderer extends OverlayRenderer {

    private static final int SMOOTH_SCALE = 16;

    private int color;
    private double durabilityPercent;
    private boolean smoothBar;
    private int offset;
    private boolean showBackground;

    private static final BarRenderer REUSE = new BarRenderer(0, 0, false, 0, false);

    public BarRenderer(int color, double durabilityPercent, boolean smoothBar, int offset, boolean showBackground) {
        this.color = color;
        this.durabilityPercent = durabilityPercent;
        this.smoothBar = smoothBar;
        this.offset = offset;
        this.showBackground = showBackground;
    }

    public static BarRenderer of(int color, double durabilityPercent, boolean smoothBar, int offset,
            boolean showBackground) {
        REUSE.color = color;
        REUSE.durabilityPercent = durabilityPercent;
        REUSE.smoothBar = smoothBar;
        REUSE.offset = offset;
        REUSE.showBackground = showBackground;
        return REUSE;
    }

    //#if <=1.21.1
    @Override
    public void render(GuiGraphics graphics, Font font, int xPosition, int yPosition) {
        double clamped = Math.max(0.0, Math.min(1.0, durabilityPercent));
        double length = smoothBar ? clamped * 13.0 : Math.round(clamped * 13.0);
        int bx = xPosition + 2;
        int by = yPosition + 14 - offset;
        int argb = 0xFF000000 | (color & 0xFFFFFF);

        if (showBackground) {
            int k = (int) Math.round(clamped * 255.0);
            int bgInner = 0xFF000000 | (((255 - k) / 4) << 16) | 0x3F00;
            graphics.fill(RenderType.guiOverlay(), bx, by, bx + 13, by + 2, 0xFF000000);
            graphics.fill(RenderType.guiOverlay(), bx, by, bx + 12, by + 1, bgInner);
        }

        if (length > 0.0) {
            if (smoothBar) {
                int w = (int) Math.round(length * SMOOTH_SCALE);
                if (w > 0) {
                    var pose = graphics.pose();
                    pose.pushPose();
                    pose.translate(bx, by, 0.0F);
                    pose.scale(1.0F / SMOOTH_SCALE, 1.0F / SMOOTH_SCALE, 1.0F);
                    graphics.fill(RenderType.guiOverlay(), 0, 0, w, SMOOTH_SCALE, argb);
                    pose.popPose();
                }
            } else {
                int w = (int) Math.round(length);
                if (w > 0) {
                    graphics.fill(RenderType.guiOverlay(), bx, by, bx + w, by + 1, argb);
                }
            }
        }
    }
    //#else
    @Override
    public void render(GuiGraphicsExtractor graphics, Font font, int xPosition, int yPosition) {
        double clamped = Math.max(0.0, Math.min(1.0, durabilityPercent));
        double length = smoothBar ? clamped * 13.0 : Math.round(clamped * 13.0);
        int bx = xPosition + 2;
        int by = yPosition + 14 - offset;
        int argb = 0xFF000000 | (color & 0xFFFFFF);

        if (showBackground) {
            int k = (int) Math.round(clamped * 255.0);
            int bgInner = 0xFF000000 | (((255 - k) / 4) << 16) | 0x3F00;
            graphics.fill(bx, by, bx + 13, by + 2, 0xFF000000);
            graphics.fill(bx, by, bx + 12, by + 1, bgInner);
        }

        if (length > 0.0) {
            if (smoothBar) {
                int w = (int) Math.round(length * SMOOTH_SCALE);
                if (w > 0) {
                    var pose = graphics.pose();
                    pose.pushMatrix();
                    pose.translate(bx, by);
                    pose.scale(1.0F / SMOOTH_SCALE, 1.0F / SMOOTH_SCALE);
                    graphics.fill(0, 0, w, SMOOTH_SCALE, argb);
                    pose.popMatrix();
                }
            } else {
                int w = (int) Math.round(length);
                if (w > 0) {
                    graphics.fill(bx, by, bx + w, by + 1, argb);
                }
            }
        }
    }
    //#endif
}
