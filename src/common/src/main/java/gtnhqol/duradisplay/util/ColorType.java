package gtnhqol.duradisplay.util;

import gtnhqol.duradisplay.config.ConfigDurabilityLike;

public enum ColorType {

    RYGDurability {
        @Override
        public int get(double percent, ConfigDurabilityLike config) {
            return hsbToRgb(Math.max(0.0F, (float) percent) / 3.0F, 1.0F, 1.0F);
        }
    },
    Threshold {
        @Override
        public int get(double percent, ConfigDurabilityLike config) {
            double dur = percent * 100.0;
            if (dur <= config.colorThreshold[0]) {
                return config.threeColors[0];
            } else if (dur >= config.colorThreshold[config.colorThreshold.length - 1]) {
                return config.threeColors[1];
            } else {
                return config.threeColors[2];
            }
        }
    },
    Vanilla {
        @Override
        public int get(double percent, ConfigDurabilityLike config) {
            int k = (int) Math.round(percent * 255.0D);
            return ((255 - k) << 16) | (k << 8);
        }
    },
    Single {
        @Override
        public int get(double percent, ConfigDurabilityLike config) {
            return config.color;
        }
    },
    Smooth {
        @Override
        public int get(double percent, ConfigDurabilityLike config) {
            int c0 = config.threeColors[0];
            int c1 = config.threeColors[1];
            int c2 = config.threeColors[2];
            int r = (int) ((c0 >> 16 & 0xFF) * (1.0 - percent) + (c1 >> 16 & 0xFF) * percent);
            int g = (int) ((c0 >> 8 & 0xFF) * (1.0 - percent) + (c1 >> 8 & 0xFF) * percent);
            int b = (int) ((c0 & 0xFF) * (1.0 - percent) + (c1 & 0xFF) * percent);
            int r2 = (int) ((c1 >> 16 & 0xFF) * (1.0 - percent) + (c2 >> 16 & 0xFF) * percent);
            int g2 = (int) ((c1 >> 8 & 0xFF) * (1.0 - percent) + (c2 >> 8 & 0xFF) * percent);
            int b2 = (int) ((c1 & 0xFF) * (1.0 - percent) + (c2 & 0xFF) * percent);
            int r3 = (int) (r * (1.0 - percent) + r2 * percent);
            int g3 = (int) (g * (1.0 - percent) + g2 * percent);
            int b3 = (int) (b * (1.0 - percent) + b2 * percent);
            return (r3 << 16) | (g3 << 8) | b3;
        }
    };

    public abstract int get(double percent, ConfigDurabilityLike config);

    /** Matches java.awt.Color.HSBtoRGB without loading AWT. */
    static int hsbToRgb(float hue, float saturation, float brightness) {
        int r = 0, g = 0, b = 0;
        if (saturation == 0.0F) {
            r = g = b = (int) (brightness * 255.0F + 0.5F);
        } else {
            float h = (hue - (float) Math.floor(hue)) * 6.0F;
            float f = h - (float) Math.floor(h);
            float p = brightness * (1.0F - saturation);
            float q = brightness * (1.0F - saturation * f);
            float t = brightness * (1.0F - (saturation * (1.0F - f)));
            switch ((int) h) {
                case 0 -> {
                    r = (int) (brightness * 255.0F + 0.5F);
                    g = (int) (t * 255.0F + 0.5F);
                    b = (int) (p * 255.0F + 0.5F);
                }
                case 1 -> {
                    r = (int) (q * 255.0F + 0.5F);
                    g = (int) (brightness * 255.0F + 0.5F);
                    b = (int) (p * 255.0F + 0.5F);
                }
                case 2 -> {
                    r = (int) (p * 255.0F + 0.5F);
                    g = (int) (brightness * 255.0F + 0.5F);
                    b = (int) (t * 255.0F + 0.5F);
                }
                case 3 -> {
                    r = (int) (p * 255.0F + 0.5F);
                    g = (int) (q * 255.0F + 0.5F);
                    b = (int) (brightness * 255.0F + 0.5F);
                }
                case 4 -> {
                    r = (int) (t * 255.0F + 0.5F);
                    g = (int) (p * 255.0F + 0.5F);
                    b = (int) (brightness * 255.0F + 0.5F);
                }
                case 5 -> {
                    r = (int) (brightness * 255.0F + 0.5F);
                    g = (int) (p * 255.0F + 0.5F);
                    b = (int) (q * 255.0F + 0.5F);
                }
            }
        }
        return 0xFF000000 | (r << 16) | (g << 8) | b;
    }
}
