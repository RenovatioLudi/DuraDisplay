package gtnhqol.duradisplay.config;

import gtnhqol.duradisplay.DuraDisplay;
import gtnhqol.duradisplay.overlay.OverlayDurabilityLike;
import gtnhqol.duradisplay.util.ColorType;
import gtnhqol.duradisplay.util.DurabilityFormatter;
import java.util.Arrays;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Properties;
import java.util.function.Consumer;
import java.util.function.Supplier;
import java.util.regex.Pattern;

public class ConfigDurabilityLike {

    private static final Pattern HEX_PATTERN = Pattern.compile("^(?:[0-9a-fA-F]{3}){1,2}$");

    private final String category;
    private final String comment;

    private final boolean defaultEnabled;
    private final OverlayDurabilityLike.Style defaultStyle;
    private final DurabilityFormatter.Format defaultTextFormat;
    private final int defaultNumPadPosition;
    private final boolean defaultShowWhenFull;
    private final boolean defaultShowWhenEmpty;
    private final int defaultColor;
    private final ColorType defaultColorType;
    private final double[] defaultColorThreshold;
    private final int[] defaultThreeColors;
    private final boolean defaultSmoothBar;
    private final int defaultBarOffset;
    private final boolean defaultShowBackground;

    public boolean enabled;
    public OverlayDurabilityLike.Style style;
    public DurabilityFormatter.Format textFormat;
    public int numPadPosition;
    public boolean showWhenFull;
    public boolean showWhenEmpty;
    public int color;
    public ColorType colorType;
    public double[] colorThreshold;
    public int[] threeColors;
    public boolean smoothBar;
    public int barOffset;
    public boolean showBackground;

    public ConfigDurabilityLike(
            String category,
            String comment,
            boolean enabled,
            OverlayDurabilityLike.Style style,
            DurabilityFormatter.Format textFormat,
            int numPadPosition,
            boolean showWhenFull,
            boolean showWhenEmpty,
            int color,
            ColorType colorType,
            double[] colorThreshold,
            int[] threeColors,
            boolean smoothBar,
            int barOffset,
            boolean showBackground) {
        this.category = category;
        this.comment = comment;
        this.defaultEnabled = enabled;
        this.defaultStyle = style;
        this.defaultTextFormat = textFormat;
        this.defaultNumPadPosition = numPadPosition;
        this.defaultShowWhenFull = showWhenFull;
        this.defaultShowWhenEmpty = showWhenEmpty;
        this.defaultColor = color;
        this.defaultColorType = colorType;
        this.defaultColorThreshold = colorThreshold.clone();
        this.defaultThreeColors = threeColors.clone();
        this.defaultSmoothBar = smoothBar;
        this.defaultBarOffset = barOffset;
        this.defaultShowBackground = showBackground;
        resetDefaults();
    }

    public String category() {
        return category;
    }

    public void resetDefaults() {
        this.enabled = defaultEnabled;
        this.style = defaultStyle;
        this.textFormat = defaultTextFormat;
        this.numPadPosition = defaultNumPadPosition;
        this.showWhenFull = defaultShowWhenFull;
        this.showWhenEmpty = defaultShowWhenEmpty;
        this.color = defaultColor;
        this.colorType = defaultColorType;
        this.colorThreshold = defaultColorThreshold.clone();
        this.threeColors = defaultThreeColors.clone();
        this.smoothBar = defaultSmoothBar;
        this.barOffset = defaultBarOffset;
        this.showBackground = defaultShowBackground;
    }

    public void load(Properties p) {
        String c = category;
        enabled = getBool(p, c + ".Enable", defaultEnabled);
        style = getEnum(p, c + ".Style", defaultStyle);
        showWhenFull = getBool(p, c + ".ShowWhenFull", defaultShowWhenFull);
        showWhenEmpty = getBool(p, c + ".ShowWhenEmpty", defaultShowWhenEmpty);

        numPadPosition = clamp(getInt(p, c + ".StyleConfig.Text.Position", defaultNumPadPosition), 1, 9);
        textFormat = getEnum(p, c + ".StyleConfig.Text.TextFormat", defaultTextFormat);

        smoothBar = getBool(p, c + ".StyleConfig.Bars.SmoothBar", defaultSmoothBar);
        barOffset = clamp(getInt(p, c + ".StyleConfig.Bars.BarOffset", defaultBarOffset), 0, 16);
        showBackground = getBool(p, c + ".StyleConfig.Bars.ShowBackground", defaultShowBackground);

        colorType = getEnum(p, c + ".Color.ColorType", defaultColorType);
        colorThreshold = getThresholds(p, c + ".Color.ColorThresholds", defaultColorThreshold);
        color = getHex(p, c + ".Color.Color", defaultColor);
        threeColors = getThreeHex(p, c + ".Color.ThreeColors", defaultThreeColors);
    }

    /** This module's screen, with the values of each level in the alphabetical order Forge 1.7.10 lists them in. */
    Category screen(Option... extra) {
        String c = category;
        List<Option> options = new ArrayList<>();
        options.add(bool("Enable", defaultEnabled, "Enable " + c + " module", () -> enabled, v -> enabled = v));
        options.addAll(Arrays.asList(extra));
        options.add(bool("ShowWhenEmpty", defaultShowWhenEmpty, "Show " + c + " percentage when empty",
                () -> showWhenEmpty, v -> showWhenEmpty = v));
        options.add(bool("ShowWhenFull", defaultShowWhenFull, "Show " + c + " percentage when item is undamaged/full",
                () -> showWhenFull, v -> showWhenFull = v));
        options.add(choice("Style", defaultStyle, "Style of the Overlay, can be Text, Bar, or VerticalBar",
                () -> style, v -> style = v));

        Category text = new Category("text", null, List.of(), List.of(
                whole("Position", defaultNumPadPosition, 1, 9,
                        "Location in item where the " + c + " percentage will be (numpad style)",
                        () -> numPadPosition, v -> numPadPosition = v),
                choice("TextFormat", defaultTextFormat, "Format of the text", () -> textFormat,
                        v -> textFormat = v)));
        Category bars = new Category("bars", null, List.of(), List.of(
                whole("BarOffset", defaultBarOffset, 0, 16, "Offset the bar by this amount", () -> barOffset,
                        v -> barOffset = v),
                bool("ShowBackground", defaultShowBackground, "Show bar background", () -> showBackground,
                        v -> showBackground = v),
                bool("SmoothBar", defaultSmoothBar, "Smooth the bar length", () -> smoothBar, v -> smoothBar = v)));
        Category colors = new Category("color", null, List.of(), List.of(
                new Option("Color", Option.Type.HEX, formatHex(defaultColor), 0, 0, null,
                        "Color of the Overlay (hex code, no prefix) [default: " + formatHex(defaultColor) + "]",
                        () -> formatHex(color), v -> color = parseHex((String) v)),
                new Option("ColorThresholds", Option.Type.NUMBERS, numbers(defaultColorThreshold), 0, 100, null,
                        "List of numbers in ascending order from 0-100 that set the thresholds for durability color "
                                + "mapping. Colors are the list of colors in ThreeColors\n"
                                + "By default from Red -> Yellow -> Green by default",
                        () -> numbers(colorThreshold), v -> colorThreshold = ((List<?>) v).stream()
                                .mapToDouble(n -> Double.parseDouble(n.toString().trim())).sorted().toArray()),
                choice("ColorType", defaultColorType,
                        "ColorType of the Overlay, can be RYGDurability, Threshold, Vanilla, Single, Smooth",
                        () -> colorType, v -> colorType = v),
                new Option("ThreeColors", Option.Type.HEXES, hexes(defaultThreeColors), 0, 0, null,
                        "Colors used in Threshold/Smooth color mode (hex code, no prefix)", () -> hexes(threeColors),
                        v -> threeColors = ((List<?>) v).stream().mapToInt(h -> parseHex(h.toString())).toArray())));

        return new Category(c, comment,
                List.of(new Category("styleconfig", null, List.of(text, bars), List.of()), colors), options);
    }

    static Option bool(String name, boolean def, String comment, Supplier<Boolean> get, Consumer<Boolean> set) {
        return new Option(name, Option.Type.BOOLEAN, def, 0, 0, null, comment + " [default: " + def + "]",
                get::get, v -> set.accept((Boolean) v));
    }

    private static Option whole(String name, int def, int min, int max, String comment, Supplier<Integer> get,
            Consumer<Integer> set) {
        return new Option(name, Option.Type.INTEGER, Integer.toString(def), min, max, null,
                comment + " [range: " + min + " ~ " + max + ", default: " + def + "]",
                () -> Integer.toString(get.get()),
                v -> set.accept((int) Double.parseDouble(v.toString().trim())));
    }

    private static <T extends Enum<T>> Option choice(String name, T def, String comment, Supplier<T> get,
            Consumer<T> set) {
        List<String> names = Arrays.stream(def.getDeclaringClass().getEnumConstants()).map(Enum::name).toList();
        return new Option(name, Option.Type.CHOICE, def.name(), 0, 0, names,
                comment + " [default: " + def.name() + "]", () -> get.get().name(),
                v -> set.accept(Enum.valueOf(def.getDeclaringClass(), (String) v)));
    }

    private static List<String> numbers(double[] values) {
        return Arrays.stream(values).mapToObj(Double::toString).toList();
    }

    private static List<String> hexes(int[] colors) {
        return Arrays.stream(colors).mapToObj(ConfigDurabilityLike::formatHex).toList();
    }

    public void appendProperties(StringBuilder out) {
        String c = category;
        out.append('\n');
        for (String line : comment.split("\n")) {
            out.append("# ").append(line).append('\n');
        }
        note(out, "Enable " + c + " module");
        out.append(c).append(".Enable=").append(enabled).append('\n');
        note(out, "Style of the Overlay, can be Text, Bar, or VerticalBar");
        out.append(c).append(".Style=").append(style.name()).append('\n');
        note(out, "Show " + c + " percentage when item is undamaged/full");
        out.append(c).append(".ShowWhenFull=").append(showWhenFull).append('\n');
        note(out, "Show " + c + " percentage when empty");
        out.append(c).append(".ShowWhenEmpty=").append(showWhenEmpty).append('\n');
        note(out, "Location in item where the " + c + " percentage will be (numpad style)");
        out.append(c).append(".StyleConfig.Text.Position=").append(numPadPosition).append('\n');
        note(out, "Format of the text");
        out.append(c).append(".StyleConfig.Text.TextFormat=").append(textFormat.name()).append('\n');
        note(out, "Smooth the bar length");
        out.append(c).append(".StyleConfig.Bars.SmoothBar=").append(smoothBar).append('\n');
        note(out, "Offset the bar by this amount");
        out.append(c).append(".StyleConfig.Bars.BarOffset=").append(barOffset).append('\n');
        note(out, "Show bar background");
        out.append(c).append(".StyleConfig.Bars.ShowBackground=").append(showBackground).append('\n');
        note(out, "ColorType of the Overlay, can be RYGDurability, Threshold, Vanilla, Single, Smooth");
        out.append(c).append(".Color.ColorType=").append(colorType.name()).append('\n');
        note(out, "List of numbers in ascending order from 0-100 that set the thresholds for durability color mapping. "
                + "Colors are the list of colors in ThreeColors\nBy default from Red -> Yellow -> Green by default");
        out.append(c).append(".Color.ColorThresholds=")
                .append(colorThreshold[0]).append(',').append(colorThreshold[colorThreshold.length - 1]).append('\n');
        note(out, "Color of the Overlay (hex code, no prefix)");
        out.append(c).append(".Color.Color=").append(formatHex(color)).append('\n');
        note(out, "Colors used in Threshold/Smooth color mode (hex code, no prefix)");
        out.append(c).append(".Color.ThreeColors=")
                .append(formatHex(threeColors[0])).append(',')
                .append(formatHex(threeColors[1])).append(',')
                .append(formatHex(threeColors[2])).append('\n');
    }

    /** One {@code #} line above a key for each line of GTNH's comment on it. */
    private static void note(StringBuilder out, String text) {
        for (String line : text.split("\n")) {
            out.append("# ").append(line).append('\n');
        }
    }

    private static String formatHex(int rgb) {
        return String.format(Locale.ROOT, "%06x", rgb & 0xFFFFFF);
    }

    /** As Forge 1.7.10 reads it: anything but true or false keeps the default. */
    static boolean getBool(Properties p, String key, boolean def) {
        String v = p.getProperty(key);
        if (v == null) return def;
        if (v.trim().equalsIgnoreCase("true")) return true;
        return v.trim().equalsIgnoreCase("false") ? false : def;
    }

    private static int getInt(Properties p, String key, int def) {
        String v = p.getProperty(key);
        if (v == null) return def;
        try {
            return Integer.parseInt(v.trim());
        } catch (NumberFormatException e) {
            DuraDisplay.LOGGER.warn("Invalid integer '{}' for {}, using {}", v, key, def);
            return def;
        }
    }

    private static <T extends Enum<T>> T getEnum(Properties p, String key, T def) {
        String raw = p.getProperty(key);
        if (raw == null) return def;
        String trimmed = raw.trim();
        for (T constant : def.getDeclaringClass().getEnumConstants()) {
            if (constant.name().equalsIgnoreCase(trimmed)) {
                return constant;
            }
        }
        DuraDisplay.LOGGER.warn("Invalid value '{}' for {}, falling back to default '{}'", raw, key, def.name());
        return def;
    }

    private static double[] getThresholds(Properties p, String key, double[] def) {
        String raw = p.getProperty(key);
        if (raw == null) return def.clone();
        String[] parts = raw.split(",");
        if (parts.length != 2) {
            DuraDisplay.LOGGER.warn("Expected 2 thresholds for {}, got '{}', using defaults", key, raw);
            return def.clone();
        }
        double[] out = new double[2];
        for (int i = 0; i < 2; i++) {
            try {
                double val = Double.parseDouble(parts[i].trim());
                out[i] = Math.max(0.0, Math.min(100.0, val));
            } catch (NumberFormatException e) {
                DuraDisplay.LOGGER.warn("Invalid threshold '{}' for {}, using defaults", parts[i], key);
                return def.clone();
            }
        }
        Arrays.sort(out);
        return out;
    }

    private static int getHex(Properties p, String key, int def) {
        String raw = p.getProperty(key);
        if (raw == null) return def;
        Integer parsed = parseHex(raw);
        if (parsed == null) {
            DuraDisplay.LOGGER.warn("Invalid hex color '{}' for {}, using {}", raw, key, formatHex(def));
            return def;
        }
        return parsed;
    }

    private static int[] getThreeHex(Properties p, String key, int[] def) {
        String raw = p.getProperty(key);
        if (raw == null) return def.clone();
        String[] parts = raw.split(",");
        if (parts.length != 3) {
            DuraDisplay.LOGGER.warn("Expected 3 hex colors for {}, got '{}', using defaults", key, raw);
            return def.clone();
        }
        int[] out = new int[3];
        for (int i = 0; i < 3; i++) {
            Integer parsed = parseHex(parts[i]);
            if (parsed == null) {
                DuraDisplay.LOGGER.warn("Invalid hex color '{}' for {}, using defaults", parts[i], key);
                return def.clone();
            }
            out[i] = parsed;
        }
        return out;
    }

    private static Integer parseHex(String raw) {
        String s = raw.trim().replace("#", "");
        if (!HEX_PATTERN.matcher(s).matches()) return null;
        try {
            return Integer.parseInt(s, 16);
        } catch (NumberFormatException e) {
            return null;
        }
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }
}
