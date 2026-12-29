package com.starvisuals.cfg;

import com.starvisuals.util.Col;

/** Цвета интерфейса, берутся из настроек «Оформление меню». */
public final class Theme {
    private Theme() {}

    public static int accent() {
        return Mods.UI_RAIN.v ? Col.rainbow(Mods.UI_RSPD.f(), 0f, 1f) : Mods.UI_ACCENT.argb | 0xFF000000;
    }

    public static int bg() { return Mods.UI_BG.argb; }
    public static int side() { return Mods.UI_SIDE.argb; }
    public static int card() { return Mods.UI_CARD.argb; }
    public static int text() { return Mods.UI_TEXT.argb | 0xFF000000; }
    public static int dim() { return Col.lerp(text() | 0xFF000000, 0xFF6E6E82, 0.62f); }

    /** Фон плашек HUD. */
    public static int panel() { return Col.withA(bg(), 0.72f); }
}
