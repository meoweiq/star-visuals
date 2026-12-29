package com.starvisuals.util;

/** Цветовые утилиты (ARGB). */
public final class Col {
    private Col() {}

    /** Умножает альфу цвета на m (0..1). */
    public static int a(int c, float m) {
        int al = (int) (((c >>> 24) & 255) * Math.max(0f, Math.min(1f, m)));
        return (al << 24) | (c & 0xFFFFFF);
    }

    public static int withA(int c, float a) {
        return ((int) (Math.max(0f, Math.min(1f, a)) * 255f) << 24) | (c & 0xFFFFFF);
    }

    public static int lerp(int c1, int c2, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int a = (int) (((c1 >>> 24) & 255) + (((c2 >>> 24) & 255) - ((c1 >>> 24) & 255)) * t);
        int r = (int) (((c1 >> 16) & 255) + (((c2 >> 16) & 255) - ((c1 >> 16) & 255)) * t);
        int g = (int) (((c1 >> 8) & 255) + (((c2 >> 8) & 255) - ((c1 >> 8) & 255)) * t);
        int b = (int) ((c1 & 255) + ((c2 & 255) - (c1 & 255)) * t);
        return (a << 24) | (r << 16) | (g << 8) | b;
    }

    public static int hsv(float h, float s, float v, float a) {
        h = h - (float) Math.floor(h);
        int i = (int) (h * 6f);
        float f = h * 6f - i;
        float p = v * (1f - s), q = v * (1f - f * s), t = v * (1f - (1f - f) * s);
        float r, g, b;
        switch (i % 6) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return ((int) (Math.max(0f, Math.min(1f, a)) * 255f) << 24)
                | ((int) (r * 255f) << 16) | ((int) (g * 255f) << 8) | (int) (b * 255f);
    }

    /** @return {h, s, v, a} в диапазоне 0..1 */
    public static float[] toHsv(int c) {
        float r = ((c >> 16) & 255) / 255f, g = ((c >> 8) & 255) / 255f, b = (c & 255) / 255f;
        float max = Math.max(r, Math.max(g, b)), min = Math.min(r, Math.min(g, b));
        float d = max - min, h;
        if (d == 0f) h = 0f;
        else if (max == r) h = ((g - b) / d) % 6f;
        else if (max == g) h = (b - r) / d + 2f;
        else h = (r - g) / d + 4f;
        h /= 6f;
        if (h < 0f) h += 1f;
        return new float[]{h, max == 0f ? 0f : d / max, max, ((c >>> 24) & 255) / 255f};
    }

    public static int rainbow(float speed, float offset, float alpha) {
        float t = (System.currentTimeMillis() % 100000L) / 1000f;
        return hsv(t * speed * 0.2f + offset, 0.65f, 1f, alpha);
    }
}
