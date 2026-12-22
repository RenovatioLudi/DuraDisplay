package gtnhqol.duradisplay.render;

import java.util.HashMap;
import java.util.Map;

/** Offline checks of the text smoothing with a made-up font sheet: 'A' is a 2 by 2 block. */
public class RasterTest {
    static int fails = 0, passes = 0;

    static void eq(String name, Object want, Object got) {
        if (java.util.Objects.equals(want, got)) { passes++; }
        else { fails++; System.out.println("FAIL " + name + ": want " + want + " got " + got); }
    }

    static Map<String, String> pixels(int[] runs) {
        Map<String, String> out = new HashMap<>();
        for (int i = 0; i < runs.length; i += 4) {
            for (int d = 0; d < runs[i + 2]; d++) {
                out.put((runs[i] + d) + "," + runs[i + 1], String.format("%08x", runs[i + 3]));
            }
        }
        return out;
    }

    public static void main(String[] a) {
        float[] alpha = new float[128 * 128];
        for (int y = 32; y < 34; y++) for (int x = 8; x < 10; x++) alpha[y * 128 + x] = 1;
        TextRaster.Sheet sheet = new TextRaster.Sheet(alpha, 128, 128);
        eq("advance is ink plus one", 3, sheet.width("A"));
        eq("space advance", 4, sheet.width(" "));
        eq("non-ASCII is refused", -1, sheet.width("é"));

        // One screen pixel per font pixel: nothing to smooth, so the plain outlined block comes out.
        Map<String, String> one = pixels(TextRaster.rasterize(sheet, "A", 0x00FF00, 1, 0, 0));
        eq("crisp pixel count", 12, one.size());
        eq("crisp text pixels", 4L, one.values().stream().filter("ff00ff00"::equals).count());
        eq("crisp outline pixels", 8L, one.values().stream().filter("ff000000"::equals).count());

        // GUI scale 3: a pixel centred just past the outline's edge gets 8 of 16 samples, alpha 0.5625.
        Map<String, String> three = pixels(TextRaster.rasterize(sheet, "A", 0x00FF00, 1.5, 0, 0));
        eq("inside the text", "ff00ff00", three.get("1,1"));
        eq("half-covered outline edge", "8f000000", three.get("4,1"));
        eq("past the edge", null, three.get("5,1"));

        System.out.println("UNIT passes=" + passes + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
    }
}
