package gtnhqol.duradisplay.render;

import java.io.InputStream;
import java.util.LinkedHashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
//#if <=1.21.1
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.RenderType;
//#else
import net.minecraft.client.gui.GuiGraphicsExtractor;
//#endif
//#if <=1.21.1
import net.minecraft.resources.ResourceLocation;
//#else
import net.minecraft.resources.Identifier;
//#endif
import com.mojang.blaze3d.platform.NativeImage;
import org.jetbrains.annotations.Nullable;

/**
 * Draws the overlay text smoothed as GTNH draws it (see {@link TextRaster}). Where the font's pixels already land
 * exactly on screen pixels, such as GUI scales 2 and 4, smoothing changes nothing and the game's own text drawing is
 * used instead. It is also used for a font this class cannot read: forced Unicode, or a pack with other glyph widths.
 */
public final class SmoothText {

    //#if <=1.20.1
    private static final ResourceLocation FONT = new ResourceLocation("minecraft", "textures/font/ascii.png");
    //#elif <=1.21.1
    private static final ResourceLocation FONT = ResourceLocation.withDefaultNamespace("textures/font/ascii.png");
    //#else
    private static final Identifier FONT = Identifier.withDefaultNamespace("textures/font/ascii.png");
    //#endif

    private record Key(String text, int rgb, double scale, double phaseX, double phaseY) {
    }

    private static final Map<Key, int[]> CACHE = new LinkedHashMap<>(64, 0.75F, true) {
        @Override
        protected boolean removeEldestEntry(Map.Entry<Key, int[]> eldest) {
            return size() > 512;
        }
    };

    @Nullable
    private static TextRaster.Sheet sheet;
    private static boolean loaded;

    private SmoothText() {
    }

    /** Drops the font sheet and everything drawn from it. Called when a resource reload starts. */
    public static void forget() {
        loaded = false;
        sheet = null;
        CACHE.clear();
    }

    /**
     * Draws the outlined string at {@code x, y} of the current pose, or returns false to leave it to the game.
     */
    //#if <=1.21.1
    static boolean draw(GuiGraphics graphics, Font font, String value, int x, int y, int argb) {
        var matrix = graphics.pose().last().pose();
        double sx = matrix.m00();
        double sy = matrix.m11();
        double tx = matrix.m30();
        double ty = matrix.m31();
        boolean turned = matrix.m01() != 0 || matrix.m10() != 0;
    //#else
    static boolean draw(GuiGraphicsExtractor graphics, Font font, String value, int x, int y, int argb) {
        var matrix = graphics.pose();
        double sx = matrix.m00();
        double sy = matrix.m11();
        double tx = matrix.m20();
        double ty = matrix.m21();
        boolean turned = matrix.m01() != 0 || matrix.m10() != 0;
    //#endif
        Minecraft minecraft = Minecraft.getInstance();
        // While resources reload the font may be either the old one or the new one.
        if (reloading(minecraft) || turned || sx <= 0 || Math.abs(sx - sy) > 1.0E-4 || minecraft.options.forceUnicodeFont().get()) {
            return false;
        }

        double guiScale = minecraft.getWindow().getGuiScale();
        double scale = sx * guiScale;
        double originX = (tx + sx * x) * guiScale;
        double originY = (ty + sy * y) * guiScale;
        if (whole(scale) && whole(originX) && whole(originY)) return false;

        TextRaster.Sheet glyphs = sheet(minecraft);
        if (glyphs == null || glyphs.width(value) != font.width(value)) return false;

        double pixelX = Math.floor(originX + 1.0E-3);
        double pixelY = Math.floor(originY + 1.0E-3);
        Key key = new Key(value, argb & 0xFFFFFF, round(scale), round(originX - pixelX), round(originY - pixelY));
        int[] runs = CACHE.computeIfAbsent(key,
                k -> TextRaster.rasterize(glyphs, k.text, k.rgb, k.scale, k.phaseX, k.phaseY));

        // One unit of the pose becomes one screen pixel, starting at the pixel that holds the text's origin.
        float moveX = (float) (x + (pixelX - originX) / scale);
        float moveY = (float) (y + (pixelY - originY) / scale);
        float shrink = (float) (1 / scale);
        var pose = graphics.pose();
        //#if <=1.21.1
        pose.pushPose();
        pose.translate(moveX, moveY, 0.0F);
        pose.scale(shrink, shrink, 1.0F);
        graphics.drawManaged(() -> {
            for (int i = 0; i < runs.length; i += 4) {
                // no depth, like the text it stands in for (see TextRenderer)
                graphics.fill(RenderType.guiOverlay(), runs[i], runs[i + 1], runs[i] + runs[i + 2], runs[i + 1] + 1,
                        runs[i + 3]);
            }
        });
        pose.popPose();
        //#else
        pose.pushMatrix();
        pose.translate(moveX, moveY);
        pose.scale(shrink, shrink);
        // One element for the whole string: a fill per run would make 26.x compare every run with every other.
        TextElement.submit(graphics, runs);
        pose.popMatrix();
        //#endif
        return true;
    }

    private static boolean reloading(Minecraft minecraft) {
        //#if <=26.1.2
        return minecraft.getOverlay() != null;
        //#else
        return minecraft.gui.overlay() != null;
        //#endif
    }

    private static boolean whole(double value) {
        return Math.abs(value - Math.rint(value)) < 1.0E-3;
    }

    private static double round(double value) {
        return Math.round(value * 1024) / 1024.0;
    }

    @Nullable
    private static TextRaster.Sheet sheet(Minecraft minecraft) {
        if (loaded) return sheet;
        loaded = true;
        try (InputStream in = minecraft.getResourceManager().getResourceOrThrow(FONT).open();
                NativeImage image = NativeImage.read(in)) {
            int width = image.getWidth();
            int height = image.getHeight();
            float[] alpha = new float[width * height];
            for (int y = 0; y < height; y++) {
                for (int x = 0; x < width; x++) {
                    //#if <=1.21.1
                    alpha[y * width + x] = (image.getPixelRGBA(x, y) >>> 24) / 255.0F;
                    //#else
                    alpha[y * width + x] = (image.getPixel(x, y) >>> 24) / 255.0F;
                    //#endif
                }
            }
            sheet = new TextRaster.Sheet(alpha, width, height);
        } catch (Exception e) {
            // No readable font sheet: the game's own text drawing takes over.
            sheet = null;
        }
        return sheet;
    }
}
