import gtnhqol.duradisplay.config.ConfigDurabilityLike;
import gtnhqol.duradisplay.util.ColorType;
import gtnhqol.duradisplay.util.DurabilityFormatter;
import gtnhqol.duradisplay.util.DurabilityFormatter.Format;

/** Offline checks of the real ColorType and DurabilityFormatter against GTNH's formulas. No game needed. */
public class UnitTest {
    static int fails = 0, passes = 0;

    static void eq(String name, Object want, Object got) {
        if (java.util.Objects.equals(want, got)) { passes++; }
        else { fails++; System.out.println("FAIL " + name + ": want " + want + " got " + got); }
    }

    static ConfigDurabilityLike cfg(int color, double[] th, int[] three) {
        ConfigDurabilityLike c = new ConfigDurabilityLike();
        c.color = color; c.colorThreshold = th; c.threeColors = three;
        return c;
    }

    static String hex(int v) { return String.format("%06x", v & 0xFFFFFF); }

    public static void main(String[] a) {
        ConfigDurabilityLike d = cfg(0x00FF00, new double[]{30, 70}, new int[]{0xFF0000, 0x55FF00, 0x00FF00});

        // RYGDurability: java.awt.Color.HSBtoRGB is the GTNH oracle.
        for (int pct = 0; pct <= 100; pct += 5) {
            double p = pct / 100.0;
            int want = java.awt.Color.HSBtoRGB(Math.max(0.0F, (float) p) / 3.0F, 1.0F, 1.0F);
            eq("RYG " + pct, hex(want), hex(ColorType.RYGDurability.get(p, d)));
        }
        eq("RYG 0 is red", "ff0000", hex(ColorType.RYGDurability.get(0, d)));
        eq("RYG 50 is yellow", "ffff00", hex(ColorType.RYGDurability.get(0.5, d)));
        eq("RYG 100 is green", "00ff00", hex(ColorType.RYGDurability.get(1, d)));
        eq("RYG negative clamps to red", "ff0000", hex(ColorType.RYGDurability.get(-0.5, d)));

        // Threshold: <= low, >= high, else middle. Boundaries decide the branch order.
        eq("Thr 10", hex(0xFF0000), hex(ColorType.Threshold.get(0.10, d)));
        eq("Thr 30 inclusive low", hex(0xFF0000), hex(ColorType.Threshold.get(0.30, d)));
        eq("Thr 50 middle", hex(0x00FF00), hex(ColorType.Threshold.get(0.50, d)));
        eq("Thr 70 inclusive high", hex(0x55FF00), hex(ColorType.Threshold.get(0.70, d)));
        eq("Thr 90", hex(0x55FF00), hex(ColorType.Threshold.get(0.90, d)));

        // Vanilla: k = round(p*255); (255-k)<<16 | k<<8
        eq("Van 0", "ff0000", hex(ColorType.Vanilla.get(0, d)));
        eq("Van 1", "00ff00", hex(ColorType.Vanilla.get(1, d)));
        eq("Van 0.5", "7f8000", hex(ColorType.Vanilla.get(0.5, d)));
        eq("Van 0.25", "bf4000", hex(ColorType.Vanilla.get(0.25, d)));

        // Single ignores percent.
        ConfigDurabilityLike s = cfg(0xFF55FF, new double[]{30, 70}, new int[]{1, 2, 3});
        eq("Single 0", "ff55ff", hex(ColorType.Single.get(0, s)));
        eq("Single 1", "ff55ff", hex(ColorType.Single.get(1, s)));

        // Smooth: quadratic Bezier with truncation per step.
        ConfigDurabilityLike sm = cfg(0, new double[]{30, 70}, new int[]{0xFFB9AA, 0xBDD6FF, 0x55FFFF});
        for (int pct : new int[]{0, 25, 50, 75, 100}) {
            double p = pct / 100.0;
            int[] c = sm.threeColors;
            int out = 0;
            for (int sh = 16; sh >= 0; sh -= 8) {
                int c0 = c[0] >> sh & 255, c1 = c[1] >> sh & 255, c2 = c[2] >> sh & 255;
                int x = (int) (c0 * (1 - p) + c1 * p);
                int y = (int) (c1 * (1 - p) + c2 * p);
                int z = (int) (x * (1 - p) + y * p);
                out |= z << sh;
            }
            eq("Smooth " + pct, hex(out), hex(ColorType.Smooth.get(p, sm)));
        }
        eq("Smooth 0 is first colour", "ffb9aa", hex(ColorType.Smooth.get(0, sm)));
        eq("Smooth 1 is last colour", "55ffff", hex(ColorType.Smooth.get(1, sm)));

        // Formatter
        eq("pct 99.9", "99%", DurabilityFormatter.format(999, 1000, Format.PERCENT));
        eq("pct full", "100%", DurabilityFormatter.format(10, 10, Format.PERCENT));
        eq("pct zero", "0%", DurabilityFormatter.format(0, 10, Format.PERCENT));
        eq("pct 0/0 null", null, DurabilityFormatter.format(0, 0, Format.PERCENT));
        eq("pct over 100", "150%", DurabilityFormatter.format(15, 10, Format.PERCENT));
        eq("remaining 1500", "1.5k", DurabilityFormatter.format(1500, 2000, Format.REMAINING));
        eq("remaining 2.5m", "2.5m", DurabilityFormatter.format(2_500_000, 3_000_000, Format.REMAINING));
        eq("remaining 3b", "3b", DurabilityFormatter.format(3_000_000_000.0, 4_000_000_000.0, Format.REMAINING));
        eq("remaining 999", "999", DurabilityFormatter.format(999, 1000, Format.REMAINING));
        eq("remaining 12.34", "12.3", DurabilityFormatter.format(12.34, 20, Format.REMAINING));
        eq("used", "250", DurabilityFormatter.format(750, 1000, Format.USED));
        eq("max", "1.5k", DurabilityFormatter.format(10, 1500, Format.MAX));
        eq("fraction", "7/10", DurabilityFormatter.format(7.9, 10.4, Format.FRACTION));
        eq("fraction 0/0 null", null, DurabilityFormatter.format(0, 0, Format.FRACTION));
        eq("container small", "48/64", DurabilityFormatter.format(48, 64, Format.CONTAINER));
        eq("container big", "250", DurabilityFormatter.format(250, 500, Format.CONTAINER));
        eq("container star", "*", DurabilityFormatter.format(1000, 2000, Format.CONTAINER));
        eq("container 999", "999", DurabilityFormatter.format(999, 2000, Format.CONTAINER));

        System.out.println("UNIT passes=" + passes + " fails=" + fails);
        System.exit(fails == 0 ? 0 : 1);
    }
}
