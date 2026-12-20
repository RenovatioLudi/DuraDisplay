package gtnhqol.duradisplay.util;

import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public final class DurabilityFormatter {

    public enum Format {
        PERCENT,
        REMAINING,
        USED,
        MAX,
        FRACTION,
        CONTAINER,
    }

    private static final DecimalFormat DECIMAL_FORMAT =
            new DecimalFormat("0.#", DecimalFormatSymbols.getInstance(Locale.ROOT));

    private static final String[] PERCENT_CACHE = new String[101];

    static {
        for (int i = 0; i < PERCENT_CACHE.length; i++) {
            PERCENT_CACHE[i] = i + "%";
        }
    }

    private DurabilityFormatter() {
    }

    @Nullable
    public static String format(double current, double max, Format format) {
        return switch (format) {
            case PERCENT -> {
                double percent = current / max * 100.0;
                if (Double.isNaN(percent)) yield null;
                int p = Mth.floor(percent);
                yield (p >= 0 && p < PERCENT_CACHE.length) ? PERCENT_CACHE[p] : p + "%";
            }
            case REMAINING -> shortenNumber(current);
            case USED -> shortenNumber(max - current);
            case MAX -> shortenNumber(max);
            case FRACTION -> {
                double percent = current / max * 100.0;
                yield Double.isNaN(percent) ? null : Mth.lfloor(current) + "/" + Mth.lfloor(max);
            }
            case CONTAINER -> {
                long maxLong = Mth.lfloor(max);
                long currentLong = Mth.lfloor(current);
                if (maxLong >= 100) {
                    if (currentLong >= 1000) yield "*";
                    yield Long.toString(currentLong);
                }
                yield currentLong + "/" + maxLong;
            }
        };
    }

    public static String shortenNumber(double number) {
        if (number >= 1_000_000_000) return DECIMAL_FORMAT.format(number / 1_000_000_000) + "b";
        if (number >= 1_000_000) return DECIMAL_FORMAT.format(number / 1_000_000) + "m";
        if (number >= 1_000) return DECIMAL_FORMAT.format(number / 1_000) + "k";

        long whole = Mth.lfloor(number);
        if (whole == number) return Long.toString(whole);

        return DECIMAL_FORMAT.format(number);
    }
}
