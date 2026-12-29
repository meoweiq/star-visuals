package com.starvisuals.util;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Identifier;

/**
 * Рисование 2D. Все координаты логические; меню задаёт смещение и масштаб через setT,
 * поэтому scissor и текст работают одинаково на любых версиях (без зависимости от матриц).
 */
public final class Gfx {
    private Gfx() {}

    private static float ox = 0f, oy = 0f, s = 1f;

    public static void setT(float x, float y, float scale) { ox = x; oy = y; s = scale; }
    public static void reset() { ox = 0f; oy = 0f; s = 1f; }

    private static int X(float x) { return Math.round(ox + x * s); }
    private static int Y(float y) { return Math.round(oy + y * s); }

    public static void fill(DrawContext c, float x, float y, float w, float h, int col) {
        if ((col >>> 24) == 0) return;
        c.fill(X(x), Y(y), X(x + w), Y(y + h), col);
    }

    /** Скруглённый прямоугольник. */
    public static void rrect(DrawContext c, float x, float y, float w, float h, float r, int col) {
        if ((col >>> 24) == 0) return;
        int x1 = X(x), y1 = Y(y), x2 = X(x + w), y2 = Y(y + h);
        int rr = Math.round(r * s);
        int ww = x2 - x1, hh = y2 - y1;
        if (rr <= 0 || ww <= 0 || hh <= 0) { c.fill(x1, y1, x2, y2, col); return; }
        rr = Math.min(rr, Math.min(ww, hh) / 2);
        c.fill(x1 + rr, y1, x2 - rr, y2, col);
        for (int i = 0; i < rr; i++) {
            double dx = rr - i - 0.5;
            int inset = rr - (int) Math.round(Math.sqrt(rr * rr - dx * dx));
            c.fill(x1 + i, y1 + inset, x1 + i + 1, y2 - inset, col);
            c.fill(x2 - 1 - i, y1 + inset, x2 - i, y2 - inset, col);
        }
    }

    /** Горизонтальный градиент сегментами. */
    public static void hgrad(DrawContext c, float x, float y, float w, float h, int c1, int c2, int seg) {
        float sw = w / seg;
        for (int i = 0; i < seg; i++) {
            int col = Col.lerp(c1, c2, (i + 0.5f) / seg);
            fill(c, x + i * sw, y, sw + 0.6f, h, col);
        }
    }

    public static void text(DrawContext c, String str, float x, float y, int col, float sc, boolean shadow) {
        if ((col >>> 24) < 8) return;
        TextRenderer tr = MinecraftClient.getInstance().textRenderer;
        float f = sc * s;
        MatrixStack m = c.getMatrices();
        m.push();
        m.translate((float) Math.round(ox + x * s), (float) Math.round(oy + y * s), 0f);
        m.scale(f, f, 1f);
        c.drawText(tr, str, 0, 0, col, shadow);
        m.pop();
    }

    public static void text(DrawContext c, String str, float x, float y, int col) { text(c, str, x, y, col, 1f, false); }

    public static float tw(String str, float sc) { return MinecraftClient.getInstance().textRenderer.getWidth(str) * sc; }

    public static void tex(DrawContext c, Identifier id, float x, float y, float w, float h, int col) {
        int pw = Math.round(w * s), ph = Math.round(h * s);
        c.drawTexture(RenderLayer::getGuiTextured, id, X(x), Y(y), 0f, 0f, pw, ph, pw, ph, col);
    }

    public static void clipOn(DrawContext c, float x, float y, float w, float h) {
        c.enableScissor(X(x), Y(y), X(x + w), Y(y + h));
    }

    public static void clipOff(DrawContext c) { c.disableScissor(); }
}
