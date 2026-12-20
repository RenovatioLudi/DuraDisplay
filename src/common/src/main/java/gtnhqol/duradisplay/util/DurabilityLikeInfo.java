package gtnhqol.duradisplay.util;

public final class DurabilityLikeInfo {

    public double current;
    public double max;

    public DurabilityLikeInfo(double current, double max) {
        this.current = current;
        this.max = max;
    }

    public static final DurabilityLikeInfo EMPTY = new DurabilityLikeInfo(0, 0);

    // Reused on the render thread to avoid per-slot allocations every frame
    private static final DurabilityLikeInfo REUSE = new DurabilityLikeInfo(0, 0);

    public static DurabilityLikeInfo of(double current, double max) {
        REUSE.current = current;
        REUSE.max = max;
        return REUSE;
    }

    public boolean isFull() {
        return current != 0 && current == max;
    }

    public boolean isEmpty() {
        return current == 0 && max != 0;
    }

    public boolean isNaN() {
        return (current == 0 && max == 0) || max <= 0 || Double.isNaN(current) || Double.isNaN(max);
    }

    public double percent() {
        return current / max;
    }
}
