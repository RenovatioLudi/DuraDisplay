package gtnhqol.duradisplay.config;

import gtnhqol.duradisplay.DuraDisplay;
import gtnhqol.duradisplay.overlay.OverlayDurabilityLike;
import gtnhqol.duradisplay.util.ColorType;
import gtnhqol.duradisplay.util.DurabilityFormatter;
import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Properties;

/** Settings matching GTNH DuraDisplay, stored in config/duradisplay.properties. */
public final class DuraDisplayConfig {

    public static boolean enable = true;
    public static boolean showFullness = false;

    public static final ConfigDurabilityLike durability = new ConfigDurabilityLike(
            "durability",
            "Durability is the default module that shows durability of items",
            true,
            OverlayDurabilityLike.Style.Text,
            DurabilityFormatter.Format.PERCENT,
            2,
            false,
            true,
            0x00FF00,
            ColorType.RYGDurability,
            new double[] {30, 70},
            new int[] {0xFF0000, 0x55FF00, 0x00FF00},
            true,
            0,
            true);

    public static final ConfigDurabilityLike charge = new ConfigDurabilityLike(
            "charge",
            "Charge is the module that shows charge(Electricity/Power) of items\nGT EU, IC2 EU, RF included",
            true,
            OverlayDurabilityLike.Style.Text,
            DurabilityFormatter.Format.PERCENT,
            8,
            true,
            true,
            0xFF55FF,
            ColorType.Smooth,
            new double[] {30, 70},
            new int[] {0xFFB9AA, 0xBDD6FF, 0x55FFFF},
            true,
            2,
            true);

    public static final ConfigDurabilityLike gadgets = new ConfigDurabilityLike(
            "gadgets",
            "Gadgets are items that show UseCount(remain) as default\n"
                    + "including some items whose maxDurability<100\nand GregTech lighters and Paint Sprayer",
            true,
            OverlayDurabilityLike.Style.Text,
            DurabilityFormatter.Format.REMAINING,
            2,
            true,
            true,
            0xFFFFFF,
            ColorType.Single,
            new double[] {30, 70},
            new int[] {0xFF0000, 0xFFBDC8, 0xFFFFFF},
            true,
            2,
            true);

    public static final ConfigDurabilityLike container = new ConfigDurabilityLike(
            "container",
            "Container shows slots used out of remaining",
            true,
            OverlayDurabilityLike.Style.Text,
            DurabilityFormatter.Format.CONTAINER,
            2,
            false,
            true,
            0x00FF00,
            ColorType.RYGDurability,
            new double[] {30, 70},
            new int[] {0xFF0000, 0x55FF00, 0x00FF00},
            true,
            0,
            true);

    public static final ConfigDurabilityLike potionBrew = new ConfigDurabilityLike(
            "potion_brew",
            "PotionBrew is the module that shows the remaining swigs of potions and brews\n"
                    + "currently Botania brews and Blood Magic AlchemyFlask",
            true,
            OverlayDurabilityLike.Style.Text,
            DurabilityFormatter.Format.REMAINING,
            2,
            true,
            true,
            0xFFFFFF,
            ColorType.Single,
            new double[] {30, 70},
            new int[] {0xFF0000, 0xFFBDC8, 0xFFFFFF},
            true,
            2,
            true);

    private static final ConfigDurabilityLike[] MODULES = {
            durability, charge, gadgets, container, potionBrew
    };

    private static Path configFile;

    private DuraDisplayConfig() {
    }

    public static void load(Path configDir) {
        configFile = configDir.resolve(DuraDisplay.MODID + ".properties");
        reload();
    }

    public static void reload() {
        Properties p = new Properties();
        if (configFile != null && Files.exists(configFile)) {
            try (Reader r = Files.newBufferedReader(configFile)) {
                p.load(r);
            } catch (IOException e) {
                DuraDisplay.LOGGER.warn("Could not read {}", configFile, e);
            }
        }
        enable = ConfigDurabilityLike.getBool(p, "general.Enable", true);
        for (ConfigDurabilityLike module : MODULES) {
            module.load(p);
        }
        showFullness = ConfigDurabilityLike.getBool(p, "container.ShowFullness", false);
        if (configFile != null) {
            save(configFile);
        }
    }

    public static void resetDefaults() {
        enable = true;
        showFullness = false;
        for (ConfigDurabilityLike module : MODULES) {
            module.resetDefaults();
        }
    }

    /** The first settings screen: the categories in the order the original lists them. */
    public static Category screen() {
        Category general = new Category("general", null, List.of(), List.of(ConfigDurabilityLike.bool("Enable", true,
                "Enable/disable the entire mod", () -> enable, v -> enable = v)));
        Option fullness = ConfigDurabilityLike.bool("ShowFullness", false,
                "Makes containers show how many slots are taken on true, how many slots are remaining when false",
                () -> showFullness, v -> showFullness = v);
        return new Category(null, null, List.of(general, charge.screen(), potionBrew.screen(),
                container.screen(fullness), durability.screen(), gadgets.screen()), List.of());
    }

    /** Where the settings live, shortened as the original's screen title is. */
    public static String screenTitle() {
        return "/.minecraft/config/" + DuraDisplay.MODID + ".properties";
    }

    public static void save() {
        if (configFile != null) save(configFile);
    }

    private static void save(Path file) {
        StringBuilder out = new StringBuilder();
        out.append("# DuraDisplay settings\n");
        out.append("# Styles: Text, Bar, VerticalBar\n");
        out.append("# TextFormat: PERCENT, REMAINING, USED, MAX, FRACTION, CONTAINER\n");
        out.append("# ColorType: RYGDurability, Threshold, Vanilla, Single, Smooth\n");
        out.append("# Position: numpad layout 1..9 (1=bottom-left, 2=bottom-center, 8=top-center, 9=top-right)\n\n");
        out.append("# Enable/disable the entire mod\n");
        out.append("general.Enable=").append(enable).append('\n');
        for (ConfigDurabilityLike module : MODULES) {
            module.appendProperties(out);
            if (module == container) {
                out.append("# Makes containers show how many slots are taken on true, how many slots are remaining when false\n");
                out.append("container.ShowFullness=").append(showFullness).append('\n');
            }
        }
        try {
            Files.createDirectories(file.getParent());
            try (Writer w = Files.newBufferedWriter(file)) {
                w.write(out.toString());
            }
        } catch (IOException e) {
            DuraDisplay.LOGGER.warn("Could not write {}", file, e);
        }
    }
}
