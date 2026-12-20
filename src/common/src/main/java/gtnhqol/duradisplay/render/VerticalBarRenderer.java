package gtnhqol.duradisplay.render;

import net.minecraft.client.gui.Font;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif

public final class VerticalBarRenderer extends OverlayRenderer {

    private static final int SMOOTH_SCALE = 16;
    private static final int MAX_HEIGHT_SCALED = 13 * SMOOTH_SCALE;

    private int color;
    private double durabilityPercent;
    private boolean smoothBar;
    private int offset;
    private boolean showBackground;

    private static final VerticalBarRenderer REUSE = new VerticalBarRenderer(0, 0, false, 0, false);

    public VerticalBarRenderer(int color, double durabilityPercent, boolean smoothBar, int offset,
            boolean showBackground) {
        this.color = color;
        this.durabilityPercent = durabilityPercent;
        this.smoothBar = smoothBar;
        this.offset = offset;
        this.showBackground = showBackground;
    }

    public static VerticalBarRenderer of(int color, double durabilityPercent, boolean smoothBar, int offset,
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
        double height = smoothBar ? clamped * 13.0 : Math.round(clamped * 13.0);
        int bx = xPosition + offset;
        int by = yPosition + 2;
        int argb = 0xFF000000 | (color & 0xFFFFFF);

        if (showBackground) {
            int k = (int) Math.round(clamped * 255.0);
            int bgInner = 0xFF000000 | (((255 - k) / 4) << 16) | 0x3F00;
            graphics.fill(RenderType.guiOverlay(), bx, by, bx + 2, by + 13, 0xFF000000);
            graphics.fill(RenderType.guiOverlay(), bx, by + 1, bx + 1, by + 13, bgInner);
        }

        if (height > 0.0) {
            if (smoothBar) {
                int h = (int) Math.round(height * SMOOTH_SCALE);
                if (h > 0) {
                    var pose = graphics.pose();
                    pose.pushPose();
                    pose.translate(bx, by, 0.0F);
                    pose.scale(1.0F / SMOOTH_SCALE, 1.0F / SMOOTH_SCALE, 1.0F);
                    graphics.fill(RenderType.guiOverlay(), 0, MAX_HEIGHT_SCALED - h, SMOOTH_SCALE,
                            MAX_HEIGHT_SCALED, argb);
                    pose.popPose();
                }
            } else {
                int h = (int) Math.round(height);
                if (h > 0) {
                    graphics.fill(RenderType.guiOverlay(), bx, by + 13 - h, bx + 1, by + 13, argb);
                }
            }
        }
    }
    //#else
    @Override
    public void render(GuiGraphicsExtractor graphics, Font font, int xPosition, int yPosition) {
        double clamped = Math.max(0.0, Math.min(1.0, durabilityPercent));
        double height = smoothBar ? clamped * 13.0 : Math.round(clamped * 13.0);
        int bx = xPosition + offset;
        int by = yPosition + 2;
        int argb = 0xFF000000 | (color & 0xFFFFFF);

        if (showBackground) {
            int k = (int) Math.round(clamped * 255.0);
            int bgInner = 0xFF000000 | (((255 - k) / 4) << 16) | 0x3F00;
            graphics.fill(bx, by, bx + 2, by + 13, 0xFF000000);
            graphics.fill(bx, by + 1, bx + 1, by + 13, bgInner);
        }

        if (height > 0.0) {
            if (smoothBar) {
                int h = (int) Math.round(height * SMOOTH_SCALE);
                if (h > 0) {
                    var pose = graphics.pose();
                    pose.pushMatrix();
                    pose.translate(bx, by);
                    pose.scale(1.0F / SMOOTH_SCALE, 1.0F / SMOOTH_SCALE);
                    graphics.fill(0, MAX_HEIGHT_SCALED - h, SMOOTH_SCALE, MAX_HEIGHT_SCALED, argb);
                    pose.popMatrix();
                }
            } else {
                int h = (int) Math.round(height);
                if (h > 0) {
                    graphics.fill(bx, by + 13 - h, bx + 1, by + 13, argb);
                }
            }
        }
    }
    //#endif
}
