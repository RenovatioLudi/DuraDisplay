package net.minecraft.util;

/** Test stub copying Minecraft's floor helpers. */
public final class Mth {
    public static int floor(double v) { int i = (int) v; return v < i ? i - 1 : i; }
    public static long lfloor(double v) { long i = (long) v; return v < i ? i - 1L : i; }
}
