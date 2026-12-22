package gtnhqol.duradisplay.smoketest;

import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.blaze3d.platform.Window;
import gtnhqol.duradisplay.config.DuraDisplayConfig;
import gtnhqol.duradisplay.overlay.OverlayDurabilityLike;
import gtnhqol.duradisplay.util.ColorType;
import gtnhqol.duradisplay.util.DurabilityFormatter;
import java.io.IOException;
import java.io.PrintWriter;
import java.io.StringWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayDeque;
import java.util.Deque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.InventoryScreen;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * DuraDisplay smoke test driver. Built into its own dev-only jar.
 */
public final class DuraDisplaySmoke {

    private static final Logger LOG = LoggerFactory.getLogger("DURADISPLAY-SMOKE");
    private static final String WORLD = "duratest";

    /** Pixel counts per shot: slots[0..8][green, yellow, red, white] and inv[green, yellow, red]. */
    private record ShotStats(int[][] slots, int[] inv, int[][] pixels, int[] slotOrigin, double scale, int invPink) {
    }

    private final Deque<String> queue = new ArrayDeque<>();
    private final Path dir = Path.of("duradisplay-smoketest").toAbsolutePath();
    private final Path out = dir.resolve("out.log");
    private final Map<String, ShotStats> stats = new HashMap<>();
    private int waitTicks, menuTicks, errors, passes, fails;
    private boolean started, waitingForWorld;
    private volatile boolean shotPending;
    private String section = "";

    public DuraDisplaySmoke() {
        try {
            Files.createDirectories(dir.resolve("shots"));
            Files.writeString(out, "");
            Path script = dir.resolve("script.txt");
            if (Files.exists(script)) queue.addAll(Files.readAllLines(script));
        } catch (IOException e) {
            throw new RuntimeException("DuraDisplay smoke test: cannot set up " + dir, e);
        }
        report("driver loaded");
    }

    public void tick() {
        Minecraft mc = Minecraft.getInstance();
        if (!started) {
            if (!SmokeVersion.menuUp(mc)) {
                menuTicks = 0;
                return;
            }
            if (++menuTicks < 40) return;
            started = true;
            report("READY title screen");
        }
        if (waitingForWorld) {
            if (mc.player == null || mc.level == null || SmokeVersion.screen(mc) != null) return;
            waitingForWorld = false;
            waitTicks = 60;
            report("IN_WORLD " + WORLD);
            return;
        }
        if (shotPending) return;
        if (waitTicks > 0) {
            waitTicks--;
            return;
        }
        while (!queue.isEmpty()) {
            String line = queue.poll().strip();
            if (line.isEmpty() || line.startsWith("#")) continue;
            try {
                run(mc, line);
            } catch (Throwable t) {
                errors++;
                StringWriter sw = new StringWriter();
                t.printStackTrace(new PrintWriter(sw));
                report("ERROR in '" + line + "': " + sw);
            }
            break;
        }
    }

    private void run(Minecraft mc, String line) {
        String[] a = line.split("\\s+");
        Window w = mc.getWindow();
        switch (a[0].toLowerCase(Locale.ROOT)) {
            case "section" -> {
                section = line.substring(8).strip();
                report("== " + section);
            }
            case "world" -> {
                SmokeVersion.openWorld(mc, WORLD);
                waitingForWorld = true;
                report("opening world " + WORLD);
            }
            case "wait" -> waitTicks = Integer.parseInt(a[1]);
            case "selfcheck" -> runSelfChecks();
            case "giveitems" -> giveTestItems(mc);
            case "cmd" -> {
                mc.player.connection.sendCommand(line.substring(4).strip());
                waitTicks = 5;
            }
            case "resetconfig" -> {
                DuraDisplayConfig.resetDefaults();
                report("config reset to GTNH defaults");
            }
            case "style" -> {
                DuraDisplayConfig.durability.style = OverlayDurabilityLike.Style.valueOf(a[1]);
                report("durability.style=" + DuraDisplayConfig.durability.style);
            }
            case "enable" -> {
                DuraDisplayConfig.enable = Boolean.parseBoolean(a[1]);
                report("general.Enable=" + DuraDisplayConfig.enable);
            }
            case "guiscale" -> {
                mc.options.guiScale().set(Integer.parseInt(a[1]));
                SmokeVersion.resizeGui(mc);
                waitTicks = 20;
                report("gui scale " + w.getGuiScale() + " (" + w.getGuiScaledWidth() + "x" + w.getGuiScaledHeight() + ")");
            }
            case "inv" -> {
                SmokeVersion.setScreen(mc, new InventoryScreen(mc.player));
                waitTicks = 15;
                report("opened inventory");
            }
            case "close" -> {
                Screen s = SmokeVersion.screen(mc);
                if (s != null) s.onClose();
                waitTicks = 5;
            }
            case "shot" -> {
                shotPending = true;
                takeShot(mc, a[1]);
                waitTicks = 8;
            }
            case "slotpx" -> {
                String name = a[1];
                int slot = Integer.parseInt(a[2]);
                int ci = colorIndex(a[3]);
                int min = Integer.parseInt(a[4]);
                ShotStats st = stats.get(name);
                int got = st == null ? -1 : st.slots[slot][ci];
                check("shot " + name + " slot " + slot + " " + a[3] + " >= " + min,
                        st != null && got >= min, String.valueOf(got));
            }
            case "slotpxnone" -> {
                String name = a[1];
                int slot = Integer.parseInt(a[2]);
                int ci = colorIndex(a[3]);
                ShotStats st = stats.get(name);
                int got = st == null ? -1 : st.slots[slot][ci];
                check("shot " + name + " slot " + slot + " has no " + a[3] + " (<= 2)",
                        st != null && got <= 2, String.valueOf(got));
            }
            case "invpx" -> {
                String name = a[1];
                int ci = colorIndex(a[2]);
                int min = Integer.parseInt(a[3]);
                ShotStats st = stats.get(name);
                int got = st == null ? -1 : st.inv[ci];
                check("shot " + name + " inventory " + a[2] + " >= " + min,
                        st != null && got >= min, String.valueOf(got));
            }
            case "slotdiff" -> {
                // slotdiff <shotA> <shotB> <slot> <minDifferentPixels>: the two shots must differ in that slot
                int n = slotDiff(a[1], a[2], Integer.parseInt(a[3]));
                int min = Integer.parseInt(a[4]);
                check("slot " + a[3] + " differs between " + a[1] + " and " + a[2] + " (>= " + min + ")", n >= min, String.valueOf(n));
            }
            case "slotsame" -> {
                int n = slotDiff(a[1], a[2], Integer.parseInt(a[3]));
                int max = Integer.parseInt(a[4]);
                check("slot " + a[3] + " same in " + a[1] + " and " + a[2] + " (<= " + max + ")", n >= 0 && n <= max, String.valueOf(n));
            }
            case "slotrgb" -> {
                // slotrgb <shot> <slot> <RRGGBB> <tolerance> <minPixels> [x0 y0 x1 y1 in slot GUI px]
                int n = countRgb(a);
                check("shot " + a[1] + " slot " + a[2] + " has colour " + a[3] + " +-" + a[4] + " >= " + a[5]
                        + (a.length > 9 ? " in box " + a[6] + "," + a[7] + "," + a[8] + "," + a[9] : ""),
                        n >= Integer.parseInt(a[5]), String.valueOf(n));
            }
            case "slotrgbnone" -> {
                int n = countRgb(a);
                check("shot " + a[1] + " slot " + a[2] + " has no colour " + a[3] + " +-" + a[4]
                        + (a.length > 9 ? " in box " + a[6] + "," + a[7] + "," + a[8] + "," + a[9] : "") + " (<= " + a[5] + ")",
                        n >= 0 && n <= Integer.parseInt(a[5]), String.valueOf(n));
            }
            case "invpink" -> {
                // invpink <shot> <min>: pixels of colour FF55FF inside the open inventory's slot area (mod-only colour)
                ShotStats st = stats.get(a[1]);
                int got = st == null ? -1 : st.invPink;
                check("shot " + a[1] + " inventory has FF55FF >= " + a[2], got >= Integer.parseInt(a[2]), String.valueOf(got));
            }
            case "fakecharge" -> {
                // fakecharge on|off: the energy provider reports 50 of 100 for the iron helmet (slot 4) only
                if (a[1].equals("on")) {
                    gtnhqol.duradisplay.DuraDisplay.energyProvider = stack ->
                            stack.is(net.minecraft.world.item.Items.IRON_HELMET)
                                    ? gtnhqol.duradisplay.util.DurabilityLikeInfo.of(50, 100) : null;
                } else {
                    gtnhqol.duradisplay.DuraDisplay.energyProvider = null;
                }
                report("fakecharge " + a[1]);
            }
            case "cfg" -> {
                // cfg <module> <field> <value>: set a public field of DuraDisplayConfig.<module> (enum, boolean, int, hex list)
                try {
                    setConfig(a[1], a[2], a[3]);
                    report("cfg " + a[1] + "." + a[2] + "=" + a[3]);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    errors++;
                    report("ERROR cfg " + line + ": " + e);
                }
            }
            case "parsecfg" -> {
                // parsecfg <module> <key> <value> <field> <expected>: load a properties value through the real parser
                try {
                    String got = parseConfig(a[1], a[2], a[3], a[4]);
                    check("config " + a[1] + "." + a[2] + "=" + a[3] + " -> " + a[4], a[5].equals(got), got);
                } catch (ReflectiveOperationException | RuntimeException e) {
                    errors++;
                    report("ERROR parsecfg " + line + ": " + e);
                }
            }
            case "quit" -> {
                report("QUIT errors=" + errors + " passes=" + passes + " fails=" + fails);
                mc.stop();
            }
            default -> {
                errors++;
                report("ERROR unknown command '" + line + "'");
            }
        }
    }

    private void runSelfChecks() {
        check("default enable=true", DuraDisplayConfig.enable, String.valueOf(DuraDisplayConfig.enable));
        check("durability defaults",
                DuraDisplayConfig.durability.style == OverlayDurabilityLike.Style.Text
                        && DuraDisplayConfig.durability.textFormat == DurabilityFormatter.Format.PERCENT
                        && DuraDisplayConfig.durability.numPadPosition == 2
                        && !DuraDisplayConfig.durability.showWhenFull
                        && DuraDisplayConfig.durability.showWhenEmpty
                        && DuraDisplayConfig.durability.colorType == ColorType.RYGDurability,
                DuraDisplayConfig.durability.style + "/" + DuraDisplayConfig.durability.textFormat);
        check("charge defaults",
                DuraDisplayConfig.charge.numPadPosition == 8
                        && DuraDisplayConfig.charge.showWhenFull
                        && DuraDisplayConfig.charge.colorType == ColorType.Smooth,
                DuraDisplayConfig.charge.numPadPosition + "/" + DuraDisplayConfig.charge.colorType);
        check("gadgets defaults",
                DuraDisplayConfig.gadgets.textFormat == DurabilityFormatter.Format.REMAINING
                        && DuraDisplayConfig.gadgets.showWhenFull
                        && DuraDisplayConfig.gadgets.color == 0xFFFFFF
                        && DuraDisplayConfig.gadgets.colorType == ColorType.Single,
                DuraDisplayConfig.gadgets.textFormat + "/" + Integer.toHexString(DuraDisplayConfig.gadgets.color));
        check("container defaults",
                DuraDisplayConfig.container.textFormat == DurabilityFormatter.Format.CONTAINER
                        && !DuraDisplayConfig.container.showWhenFull
                        && !DuraDisplayConfig.showFullness,
                DuraDisplayConfig.container.textFormat + "/" + DuraDisplayConfig.showFullness);

        // Formatter parity checks
        check("PERCENT floors 99.9% -> 99%",
                "99%".equals(DurabilityFormatter.format(999, 1000, DurabilityFormatter.Format.PERCENT)),
                DurabilityFormatter.format(999, 1000, DurabilityFormatter.Format.PERCENT));
        check("REMAINING shortenNumber 1500 -> 1.5k",
                "1.5k".equals(DurabilityFormatter.format(1500, 2000, DurabilityFormatter.Format.REMAINING)),
                DurabilityFormatter.format(1500, 2000, DurabilityFormatter.Format.REMAINING));
        check("CONTAINER 56/64",
                "56/64".equals(DurabilityFormatter.format(56, 64, DurabilityFormatter.Format.CONTAINER)),
                DurabilityFormatter.format(56, 64, DurabilityFormatter.Format.CONTAINER));
        check("CONTAINER max>=100 current>=1000 -> *",
                "*".equals(DurabilityFormatter.format(1000, 1200, DurabilityFormatter.Format.CONTAINER)),
                DurabilityFormatter.format(1000, 1200, DurabilityFormatter.Format.CONTAINER));

        // ColorType parity checks
        int ryg50 = ColorType.RYGDurability.get(0.5, DuraDisplayConfig.durability) & 0xFFFFFF;
        check("RYGDurability 50% == yellow 0xFFFF00", ryg50 == 0xFFFF00, String.format("%06x", ryg50));
        int ryg0 = ColorType.RYGDurability.get(0.0, DuraDisplayConfig.durability) & 0xFFFFFF;
        check("RYGDurability 0% == red 0xFF0000", ryg0 == 0xFF0000, String.format("%06x", ryg0));
        int ryg100 = ColorType.RYGDurability.get(1.0, DuraDisplayConfig.durability) & 0xFFFFFF;
        check("RYGDurability 100% == green 0x00FF00", ryg100 == 0x00FF00, String.format("%06x", ryg100));
        int smooth0 = ColorType.Smooth.get(0.0, DuraDisplayConfig.charge) & 0xFFFFFF;
        int smooth100 = ColorType.Smooth.get(1.0, DuraDisplayConfig.charge) & 0xFFFFFF;
        check("Smooth charge endpoints", smooth0 == 0xFFB9AA && smooth100 == 0x55FFFF,
                String.format("%06x/%06x", smooth0, smooth100));
    }

    private void giveTestItems(Minecraft mc) {
        MinecraftServer server = mc.getSingleplayerServer();
        if (server == null) {
            check("integrated server available", false, "null");
            return;
        }
        server.execute(() -> {
            ServerPlayer player = server.getPlayerList().getPlayers().isEmpty()
                    ? null : server.getPlayerList().getPlayers().get(0);
            if (player == null) return;

            player.getInventory().clearContent();

            // Hotbar slots 0..8
            ItemStack pick90 = new ItemStack(Items.DIAMOND_PICKAXE);
            pick90.setDamageValue(156); // 1405/1561 = 90%
            player.getInventory().setItem(0, pick90);

            ItemStack sword50 = new ItemStack(Items.DIAMOND_SWORD);
            sword50.setDamageValue(780); // 781/1561 = 50%
            player.getInventory().setItem(1, sword50);

            ItemStack chest10 = new ItemStack(Items.IRON_CHESTPLATE);
            chest10.setDamageValue(216); // 24/240 = 10%
            player.getInventory().setItem(2, chest10);

            ItemStack axe1 = new ItemStack(Items.DIAMOND_AXE);
            axe1.setDamageValue(1545); // 16/1561 = 1%
            player.getInventory().setItem(3, axe1);

            // Slot 4: undamaged iron helmet (hidden with ShowWhenFull=false)
            player.getInventory().setItem(4, new ItemStack(Items.IRON_HELMET));

            // Slot 5: unbreakable iron axe (hidden because !isDamageableItem)
            ItemStack unbreakable = new ItemStack(Items.IRON_AXE);
            SmokeVersion.makeUnbreakable(unbreakable);
            player.getInventory().setItem(5, unbreakable);

            // Slot 6: undamaged flint & steel -> gadget shows "64" in white
            player.getInventory().setItem(6, new ItemStack(Items.FLINT_AND_STEEL));

            // Slot 7: half-used flint & steel -> gadget shows "32" in white
            ItemStack flint32 = new ItemStack(Items.FLINT_AND_STEEL);
            flint32.setDamageValue(32);
            player.getInventory().setItem(7, flint32);

            // Slot 8: bundle with 8 sticks -> remaining 56/64 (87.5%, green)
            player.getInventory().setItem(8, SmokeVersion.makeBundleWithSticks(8));

            // Main inventory slots 9..11 for InventoryScreen visibility
            ItemStack invPick = new ItemStack(Items.IRON_PICKAXE);
            invPick.setDamageValue(25); // 90%
            player.getInventory().setItem(9, invPick);

            ItemStack invSword = new ItemStack(Items.IRON_SWORD);
            invSword.setDamageValue(125); // 50%
            player.getInventory().setItem(10, invSword);

            ItemStack invShovel = new ItemStack(Items.IRON_SHOVEL);
            invShovel.setDamageValue(225); // 10%
            player.getInventory().setItem(11, invShovel);

            // Equipped armor at varying durability levels
            ItemStack helm = new ItemStack(Items.IRON_HELMET);
            helm.setDamageValue(17); // ~89%
            player.setItemSlot(EquipmentSlot.HEAD, helm);

            ItemStack chest = new ItemStack(Items.IRON_CHESTPLATE);
            chest.setDamageValue(120); // 50%
            player.setItemSlot(EquipmentSlot.CHEST, chest);

            ItemStack legs = new ItemStack(Items.IRON_LEGGINGS);
            legs.setDamageValue(202); // 10%
            player.setItemSlot(EquipmentSlot.LEGS, legs);

            ItemStack boots = new ItemStack(Items.IRON_BOOTS);
            boots.setDamageValue(190); // ~2%
            player.setItemSlot(EquipmentSlot.FEET, boots);

            player.inventoryMenu.broadcastChanges();
        });
        check("populated test inventory items", true, "9 hotbar + 3 inv + 4 armor");
    }

    private void takeShot(Minecraft mc, String name) {
        Path file = dir.resolve("shots").resolve(name + ".png");
        try {
            Files.deleteIfExists(file);
        } catch (IOException ignored) {
        }
        Window w = mc.getWindow();
        int guiW = w.getGuiScaledWidth();
        int guiH = w.getGuiScaledHeight();
        double scale = w.getGuiScale();
        SmokeVersion.screenshot(mc, image -> {
            try (image) {
                image.writeToFile(file);
                ShotStats st = analyze(image, guiW, guiH, scale);
                stats.put(name, st);
                StringBuilder sb = new StringBuilder();
                sb.append("SHOT ").append(name).append(' ')
                        .append(image.getWidth()).append('x').append(image.getHeight())
                        .append(" gui=").append((int) scale)
                        .append(" inv[g=").append(st.inv[0])
                        .append(",y=").append(st.inv[1])
                        .append(",r=").append(st.inv[2]).append("]");
                for (int i = 0; i < 9; i++) {
                    sb.append(" s").append(i).append('[')
                            .append(st.slots[i][0]).append(',')
                            .append(st.slots[i][1]).append(',')
                            .append(st.slots[i][2]).append(',')
                            .append(st.slots[i][3]).append(']');
                }
                report(sb.toString());
            } catch (IOException e) {
                errors++;
                report("ERROR screenshot " + file + ": " + e);
            } finally {
                shotPending = false;
            }
        });
    }

    private static ShotStats analyze(NativeImage img, int guiW, int guiH, double scale) {
        int imgW = img.getWidth();
        int imgH = img.getHeight();
        int[][] slots = new int[9][4];
        int[][] pixels = new int[9][];
        int[] origin = new int[18];
        int hotbarBaseX = (guiW / 2) - 91 + 3;
        int hotbarBaseY = guiH - 19;

        for (int i = 0; i < 9; i++) {
            int gx = hotbarBaseX + i * 20;
            int gy = hotbarBaseY;
            int x0 = clamp((int) Math.floor(gx * scale), 0, imgW);
            int x1 = clamp((int) Math.ceil((gx + 16) * scale), 0, imgW);
            int y0 = clamp((int) Math.floor((gy + 1) * scale), 0, imgH);
            int y1 = clamp((int) Math.ceil((gy + 16) * scale), 0, imgH);
            int whiteY0 = clamp((int) Math.floor((gy + 10) * scale), 0, imgH);
            int[] px9 = new int[Math.max(0, (x1 - x0) * (y1 - y0))];
            pixels[i] = px9;
            origin[i * 2] = x0;
            origin[i * 2 + 1] = y0;
            int pw = x1 - x0;

            for (int py = y0; py < y1; py++) {
                for (int px = x0; px < x1; px++) {
                    int p = SmokeVersion.argb(img, px, py);
                    px9[(py - y0) * pw + (px - x0)] = p;
                    int r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
                    if (isGreen(r, g, b)) slots[i][0]++;
                    else if (isYellow(r, g, b)) slots[i][1]++;
                    else if (isRed(r, g, b)) slots[i][2]++;
                    else if (py >= whiteY0 && isWhite(r, g, b)) slots[i][3]++;
                }
            }
        }

        int[] inv = new int[3];
        int invPink = 0;
        int leftPos = (guiW - 176) / 2;
        int topPos = (guiH - 166) / 2;
        int ix0 = clamp((int) Math.floor((leftPos + 7) * scale), 0, imgW);
        int ix1 = clamp((int) Math.ceil((leftPos + 169) * scale), 0, imgW);
        int iy0 = clamp((int) Math.floor((topPos + 7) * scale), 0, imgH);
        int iy1 = clamp((int) Math.ceil((topPos + 160) * scale), 0, imgH);
        for (int py = iy0; py < iy1; py++) {
            for (int px = ix0; px < ix1; px++) {
                int p = SmokeVersion.argb(img, px, py);
                int r = (p >> 16) & 255, g = (p >> 8) & 255, b = p & 255;
                if (Math.abs(r - 255) <= 6 && Math.abs(g - 0x55) <= 6 && Math.abs(b - 255) <= 6) invPink++;
                if (isGreen(r, g, b)) inv[0]++;
                else if (isYellow(r, g, b)) inv[1]++;
                else if (isRed(r, g, b)) inv[2]++;
            }
        }
        return new ShotStats(slots, inv, pixels, origin, scale, invPink);
    }

    private static boolean isGreen(int r, int g, int b) {
        return g > 215 && r < 115 && b < 35;
    }

    private static boolean isYellow(int r, int g, int b) {
        return r > 220 && g > 220 && b < 35;
    }

    private static boolean isRed(int r, int g, int b) {
        return r > 220 && g < 90 && b < 35;
    }

    private static boolean isWhite(int r, int g, int b) {
        return r > 240 && g > 240 && b > 240;
    }

    private static int colorIndex(String name) {
        return switch (name.toLowerCase(Locale.ROOT)) {
            case "green" -> 0;
            case "yellow" -> 1;
            case "red" -> 2;
            case "white" -> 3;
            default -> throw new IllegalArgumentException("unknown color " + name);
        };
    }

    private static int clamp(int v, int lo, int hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    private int slotDiff(String an, String bn, int slot) {
        ShotStats x = stats.get(an), y = stats.get(bn);
        if (x == null || y == null || x.pixels[slot].length != y.pixels[slot].length) return -1;
        int n = 0;
        for (int i = 0; i < x.pixels[slot].length; i++) {
            int p = x.pixels[slot][i], q = y.pixels[slot][i];
            // the world behind the hotbar shifts by one level per channel between frames, so only count real changes
            if (Math.abs(((p >> 16) & 255) - ((q >> 16) & 255)) > 8 || Math.abs(((p >> 8) & 255) - ((q >> 8) & 255)) > 8
                    || Math.abs((p & 255) - (q & 255)) > 8) n++;
        }
        return n;
    }

    /** Counts pixels near a colour; box is in slot-local GUI pixels (0..16), default the whole slot. */
    private int countRgb(String[] a) {
        ShotStats st = stats.get(a[1]);
        if (st == null) return -1;
        int slot = Integer.parseInt(a[2]);
        int want = Integer.parseInt(a[3], 16);
        int tol = Integer.parseInt(a[4]);
        int bx0 = 0, by0 = 0, bx1 = 16, by1 = 16;
        if (a.length > 9) {
            bx0 = Integer.parseInt(a[6]); by0 = Integer.parseInt(a[7]);
            bx1 = Integer.parseInt(a[8]); by1 = Integer.parseInt(a[9]);
        }
        int[] px = st.pixels[slot];
        int pw = (int) Math.ceil(16 * st.scale);
        if (pw <= 0 || px.length == 0) return -1;
        int h = px.length / pw;
        int n = 0;
        for (int i = 0; i < px.length; i++) {
            int x = i % pw, y = i / pw;
            double gx = x / st.scale, gy = y / st.scale;
            if (gx < bx0 || gx >= bx1 || gy < by0 || gy >= by1) continue;
            int p = px[i];
            if (Math.abs(((p >> 16) & 255) - ((want >> 16) & 255)) <= tol
                    && Math.abs(((p >> 8) & 255) - ((want >> 8) & 255)) <= tol
                    && Math.abs((p & 255) - (want & 255)) <= tol) n++;
        }
        return n;
    }

    private static Object module(String name) throws ReflectiveOperationException {
        return DuraDisplayConfig.class.getField(name).get(null);
    }

    private static void setConfig(String module, String field, String value) throws ReflectiveOperationException {
        Object m = module.equals("general") ? null : module(module);
        java.lang.reflect.Field f = module.equals("general") ? DuraDisplayConfig.class.getField(field) : m.getClass().getField(field);
        Class<?> t = f.getType();
        Object v;
        if (t == boolean.class) v = Boolean.parseBoolean(value);
        else if (t == int.class) v = Integer.decode(value);
        else if (t == double[].class) v = java.util.Arrays.stream(value.split(",")).mapToDouble(Double::parseDouble).toArray();
        else if (t == int[].class) v = java.util.Arrays.stream(value.split(",")).mapToInt(x -> Integer.parseInt(x, 16)).toArray();
        else if (t.isEnum()) {
            @SuppressWarnings({"unchecked", "rawtypes"})
            Object e = Enum.valueOf((Class) t, value);
            v = e;
        } else throw new IllegalArgumentException("unsupported field type " + t);
        f.set(m, v);
    }

    /** Runs the real properties loader on one key and prints a public field (arrays comma separated, ints as hex when 'hex:'). */
    private static String parseConfig(String module, String key, String value, String field) throws ReflectiveOperationException {
        Object m = module(module);
        java.util.Properties props = new java.util.Properties();
        props.setProperty(module + "." + key, value);
        java.lang.reflect.Method load = m.getClass().getDeclaredMethod("load", java.util.Properties.class);
        load.setAccessible(true);
        load.invoke(m, props);
        Object v = m.getClass().getField(field).get(m);
        if (v instanceof Integer i && field.equals("color")) return Integer.toHexString(i);
        if (v instanceof int[] ia) return java.util.Arrays.stream(ia).mapToObj(Integer::toHexString).collect(java.util.stream.Collectors.joining(","));
        if (v instanceof double[] da) return java.util.Arrays.stream(da).mapToObj(String::valueOf).collect(java.util.stream.Collectors.joining(","));
        return String.valueOf(v);
    }

    private void check(String what, boolean ok, String got) {
        if (ok) passes++;
        else fails++;
        report((ok ? "PASS " : "FAIL ") + section + ": " + what
                + (ok ? "" : "  -> got: " + got)
                + (ok && got != null && !got.isEmpty() ? "  (" + got + ")" : ""));
    }

    private synchronized void report(String msg) {
        LOG.info("[DURADISPLAY-SMOKE] {}", msg);
        try {
            Files.writeString(out, msg + "\n", StandardOpenOption.APPEND);
        } catch (IOException ignored) {
        }
    }
}
