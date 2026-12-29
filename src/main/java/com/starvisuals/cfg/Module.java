package com.starvisuals.cfg;

import java.util.ArrayList;
import java.util.List;

public final class Module {
    public final String id, name, desc;
    public final Category cat;
    public boolean enabled;
    public boolean alwaysOn;
    public final List<Setting> settings = new ArrayList<>();

    // позиция для HUD-модулей (может быть null)
    public Setting.Mode anchor;
    public Setting.Num ox, oy, scale;

    // состояние меню
    public boolean expanded;
    public float tAnim, eAnim;

    public Module(String id, String name, String desc, Category cat) {
        this.id = id; this.name = name; this.desc = desc; this.cat = cat;
    }

    public boolean on() { return enabled; }
    public Module enabled(boolean b) { this.enabled = b; this.tAnim = b ? 1f : 0f; return this; }
    public Module always() { this.alwaysOn = true; this.enabled = true; this.tAnim = 1f; return this; }

    private <T extends Setting> T add(T s) { settings.add(s); return s; }

    public Setting.Bool bool(String id, String name, boolean def) { return add(new Setting.Bool(id, name, def)); }
    public Setting.Num num(String id, String name, double min, double max, double step, double def) { return add(new Setting.Num(id, name, min, max, step, def)); }
    public Setting.Mode mode(String id, String name, int def, String... opts) { return add(new Setting.Mode(id, name, def, opts)); }
    public Setting.Color color(String id, String name, int def) { return add(new Setting.Color(id, name, def)); }

    public Module hudPos(int anchorIdx, int x, int y) {
        anchor = mode("anchor", "Угол экрана", anchorIdx, "Лево-верх", "Право-верх", "Лево-низ", "Право-низ");
        ox = num("ox", "Отступ X", 0, 600, 1, x);
        oy = num("oy", "Отступ Y", 0, 400, 1, y);
        scale = num("scale", "Размер", 0.5, 2.5, 0.05, 1.0);
        return this;
    }

    public void reset() { for (Setting s : settings) s.reset(); }
}
