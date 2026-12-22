package gtnhqol.duradisplay.render;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/**
 * GTNH's text smoothing, worked out per screen pixel. GTNH draws all text through Angelica's
 * {@code fontFilter.fsh}: 16 samples around each pixel, a brightness curve, then normal blending. The values are
 * Angelica's defaults in the pack ({@code fontAAMode=2}, {@code fontAAStrength=6}, {@code fontBrightness=0.6}).
 * The four black outline draws and the coloured draw are folded into one layer here. No Minecraft classes, so
 * {@code tools/unit} can run it.
 */
final class TextRaster {

    /** Sample offsets of aaMode 2, in units of the sample spacing. */
    private static final int[][] SAMPLES = {
            {1, 1}, {-1, -3}, {-3, 2}, {4, -1}, {-5, -2}, {2, 5}, {5, 3}, {3, -5},
            {-2, 6}, {0, -7}, {-4, -6}, {-6, 4}, {-8, 0}, {7, -4}, {6, 7}, {-7, -8}};
    /** fontAAStrength / 120, in screen pixels. */
    private static final double SPACING = 6 / 120.0;
    /** 0.625 * fontBrightness + 0.1875. */
    private static final double BRIGHTNESS = 0.625 * 0.6 + 0.1875;
    private static final double ALPHA_TEST = 0.1;
    /** Offsets of GTNH's outline draws, then the text itself. */
    private static final int[][] PASSES = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}, {0, 0}};

    /** Pixels of the font's {@code ascii.png}, 16 by 16 cells. */
    static final class Sheet {

        private final float[] alpha;
        private final int width;
        private final int cellWidth;
        private final int cellHeight;
        private final int[] advance = new int[128];

        Sheet(float[] alpha, int width, int height) {
            this.alpha = alpha;
            this.width = width;
            this.cellWidth = width / 16;
            this.cellHeight = height / 16;
            for (int c = 33; c < 127; c++) {
                int ink = cellWidth;
                while (ink > 0 && emptyColumn(c, ink - 1)) ink--;
                advance[c] = (int) (0.5F + ink * (8.0F / cellHeight)) + 1;
            }
            advance[' '] = 4;
        }

        private boolean emptyColumn(int c, int x) {
            for (int y = 0; y < cellHeight; y++) {
                if (texel(c, x, y) != 0) return false;
            }
            return true;
        }

        private float texel(int c, int x, int y) {
            return alpha[(c / 16 * cellHeight + y) * width + c % 16 * cellWidth + x];
        }

        /** The string's width in font pixels, or -1 if it has a character outside printable ASCII. */
        int width(String text) {
            int total = 0;
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c < 32 || c > 126) return -1;
                total += advance[c];
            }
            return total;
        }
    }

    private TextRaster() {
    }

    /**
     * Rasterizes the outlined string.
     *
     * @param pixelsPerUnit screen pixels per font pixel (1.5 at GUI scale 3)
     * @param phaseX        fraction of a screen pixel by which the text starts right of a pixel edge, 0 to 1
     * @param phaseY        the same downwards
     * @return runs of equal colour as {x, y, length, argb} quadruples, in screen pixels from the pixel holding the
     *         text's origin
     */
    static int[] rasterize(Sheet sheet, String text, int rgb, double pixelsPerUnit, double phaseX, double phaseY) {
        double f = pixelsPerUnit;
        int stringWidth = sheet.width(text);
        int left = (int) Math.floor(phaseX - f) - 1;
        int top = (int) Math.floor(phaseY - f) - 1;
        int columns = (int) Math.ceil(phaseX + (stringWidth + 1) * f) + 1 - left;
        int rows = (int) Math.ceil(phaseY + 9 * f) + 1 - top;

        double[] through = new double[columns * rows];
        Arrays.fill(through, 1.0);
        // Share of the pixel covered by the text's own colour; the outline passes come first, so they never lower it.
        double[] ink = new double[columns * rows];

        for (int[] pass : PASSES) {
            boolean outline = pass[0] != 0 || pass[1] != 0;
            int glyphX = pass[0];
            for (int i = 0; i < text.length(); i++) {
                char c = text.charAt(i);
                if (c != ' ') {
                    for (int row = 0; row < rows; row++) {
                        for (int column = 0; column < columns; column++) {
                            double a = alpha(sheet, c, left + column + 0.5 - phaseX, top + row + 0.5 - phaseY,
                                    glyphX, pass[1], f);
                            if (a == 0) continue;
                            int p = row * columns + column;
                            through[p] *= 1 - a;
                            if (!outline) ink[p] += (1 - ink[p]) * a;
                        }
                    }
                }
                glyphX += sheet.advance[c];
            }
        }

        List<int[]> runs = new ArrayList<>();
        for (int row = 0; row < rows; row++) {
            int[] run = null;
            for (int column = 0; column < columns; column++) {
                int p = row * columns + column;
                double a = 1 - through[p];
                int argb = 0;
                if (a > 0) {
                    double share = ink[p] / a;
                    argb = (int) Math.round(a * 255) << 24
                            | (int) Math.round((rgb >> 16 & 0xFF) * share) << 16
                            | (int) Math.round((rgb >> 8 & 0xFF) * share) << 8
                            | (int) Math.round((rgb & 0xFF) * share);
                }
                if (argb == 0) {
                    run = null;
                } else if (run != null && run[3] == argb) {
                    run[2]++;
                } else {
                    run = new int[] {left + column, top + row, 1, argb};
                    runs.add(run);
                }
            }
        }
        int[] out = new int[runs.size() * 4];
        for (int i = 0; i < runs.size(); i++) System.arraycopy(runs.get(i), 0, out, i * 4, 4);
        return out;
    }

    /** The shader's alpha for one glyph at one pixel centre, given in screen pixels from the text's origin. */
    private static double alpha(Sheet sheet, char c, double x, double y, int glyphX, int glyphY, double f) {
        // Angelica's glyph quad: advance - 1.01 wide, 8 high, showing 7.99 font pixels of the sheet's row.
        double right = sheet.advance[c] - 1.01;
        double texelsPerUnit = sheet.cellHeight / 8.0;
        double sum = 0;
        for (int[] sample : SAMPLES) {
            double u = (x + SPACING * sample[0]) / f - glyphX;
            double v = (y + SPACING * sample[1]) / f - glyphY;
            if (u < 0 || u > right || v < 0 || v > 8) continue;
            // The 1e-6 settles samples that fall exactly on a texel edge the way GTNH's screenshots mostly do.
            int tx = Math.min(sheet.cellWidth - 1, (int) (u * texelsPerUnit + 1e-6));
            int ty = Math.min(sheet.cellHeight - 1, (int) (v * 7.99 / 8 * texelsPerUnit + 1e-6));
            sum += sheet.texel(c, tx, ty);
        }
        if (sum == 0) return 0;
        double r = sum / SAMPLES.length;
        double a = BRIGHTNESS * r / (BRIGHTNESS * r + (1 - BRIGHTNESS) * (1 - r));
        return a <= ALPHA_TEST ? 0 : a;
    }
}
