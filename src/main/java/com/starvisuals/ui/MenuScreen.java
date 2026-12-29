package com.starvisuals.ui;

import com.starvisuals.StarVisuals;
import com.starvisuals.cfg.Category;
import com.starvisuals.cfg.Config;
import com.starvisuals.cfg.Module;
import com.starvisuals.cfg.Mods;
import com.starvisuals.cfg.Setting;
import com.starvisuals.cfg.Theme;
import com.starvisuals.util.Col;
import com.starvisuals.util.Gfx;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

/**
 * Меню Star Visuals. Рисуется целиком вручную (без виджетов Minecraft):
 * плавное появление, анимированные переключатели, ползунки, выбор цвета HSV+альфа.
 * Рендерится только пока меню открыто — на FPS в игре не влияет.
 */
public class MenuScreen extends Screen {
    private static final Identifier AVATAR = Identifier.of(StarVisuals.ID, "textures/gui/avatar.png");

    private static final float W = 620f, H = 372f, SIDE = 156f, VY = 48f;
    private static final float CX = SIDE + 10f, CW = W - SIDE - 26f;

    private static final int K_CAT = 0, K_EXPAND = 1, K_TOGGLE = 2, K_BOOL = 3, K_SLIDER = 4,
            K_MODE = 5, K_COLTOG = 6, K_COLBAR = 7, K_RESET = 8;

    private static Category lastCat = Category.COMBAT;

    private Category cat = lastCat;
    private float anim, scroll, scrollT, contentH, fdt, lx, ly, mox, moy, msc = 1f;
    private boolean closing;
    private long last = System.nanoTime();

    private record Key(Object o, int t) {}

    private static final class Hit {
        final float x, y, w, h;
        final int kind, i;
        final Object o;
        final boolean clip;

        Hit(float x, float y, float w, float h, int kind, Object o, int i, boolean clip) {
            this.x = x; this.y = y; this.w = w; this.h = h; this.kind = kind; this.o = o; this.i = i; this.clip = clip;
        }

        boolean in(float px, float py) { return px >= x && px < x + w && py >= y && py < y + h; }
    }

    private final Map<Key, Float> anims = new HashMap<>();
    private final List<Hit> hits = new ArrayList<>();
    private Hit drag;

    public MenuScreen() { super(Text.literal("Star Visuals")); }

    @Override public boolean shouldPause() { return false; }
    @Override public boolean shouldCloseOnEsc() { return false; }
    @Override public void close() { closing = true; }
    @Override public void removed() { Config.save(); }
    @Override public void renderBackground(DrawContext c, int mx, int my, float d) { /* свой фон */ }

    // ───────────── анимации ─────────────

    private float an(Object o, int t, float target, boolean snapFirst) {
        Key k = new Key(o, t);
        Float c = anims.get(k);
        float cur = c == null ? (snapFirst ? target : 0f) : c;
        cur += (target - cur) * Math.min(1f, fdt * 14f * Mods.UI_SPEED.f());
        anims.put(k, cur);
        return cur;
    }

    private boolean over(float x, float y, float w, float h) { return lx >= x && lx < x + w && ly >= y && ly < y + h; }
    private boolean overV(float x, float y, float w, float h) { return over(x, y, w, h) && ly >= VY && ly <= H - 10; }

    // ───────────── рендер ─────────────

    @Override
    public void render(DrawContext ctx, int mx, int my, float delta) {
        long now = System.nanoTime();
        fdt = Math.min(0.1f, (now - last) / 1e9f);
        last = now;
        float k = Math.min(1f, fdt * 11f * Mods.UI_SPEED.f());
        anim += ((closing ? 0f : 1f) - anim) * k;
        if (closing && anim < 0.04f) {
            Config.save();
            if (client != null) client.setScreen(null);
            return;
        }
        float al = Math.max(0f, Math.min(1f, anim));

        ctx.fill(0, 0, width, height, Col.a(0xFF000000, Mods.UI_DIM.f() * al));

        float fit = Math.min((width - 8f) / W, (height - 8f) / H);
        msc = Math.min(Mods.UI_SCALE.f(), fit) * (0.92f + 0.08f * al);
        mox = width / 2f - W * msc / 2f;
        moy = height / 2f - H * msc / 2f + (1f - al) * 12f;
        lx = (mx - mox) / msc;
        ly = (my - moy) / msc;

        Gfx.setT(mox, moy, msc);
        try {
            draw(ctx, al, k);
        } finally {
            Gfx.reset();
        }
    }

    private void draw(DrawContext ctx, float al, float k) {
        hits.clear();
        int acc = Theme.accent();
        float r = Mods.UI_RADIUS.f();

        // панель
        Gfx.rrect(ctx, -1, -1, W + 2, H + 2, r + 1, Col.a(acc, 0.35f * al));
        Gfx.rrect(ctx, 0, 0, W, H, r, Col.a(Theme.bg(), al));
        Gfx.rrect(ctx, 8, 8, SIDE - 8, H - 16, Math.max(2f, r - 2f), Col.a(Theme.side(), al));

        // шапка сайдбара
        float tx = 18f;
        if (Mods.UI_AVATAR.v) {
            Gfx.tex(ctx, AVATAR, 18, 18, 32, 32, Col.a(0xFFFFFFFF, al));
            tx = 58f;
        }
        Gfx.text(ctx, "Star", tx, 21, Col.a(acc, al), 1.2f, false);
        Gfx.text(ctx, "Visuals", tx + Gfx.tw("Star ", 1.2f), 21, Col.a(Theme.text(), al), 1.2f, false);
        Gfx.text(ctx, "v1.0", tx, 34, Col.a(Theme.dim(), al), 0.8f, false);

        // категории
        float cy = 68f;
        for (Category c : Category.values()) {
            boolean sel = c == cat;
            float hv = an(c, 0, overV2(16, cy, SIDE - 24, 26) ? 1f : 0f, false);
            float sv = an(c, 1, sel ? 1f : 0f, true);
            Gfx.rrect(ctx, 16, cy, SIDE - 24, 26, 7, Col.a(acc, (0.10f * hv + 0.28f * sv) * al));
            if (sv > 0.02f) Gfx.rrect(ctx, 16, cy + 6, 3, 14, 1.5f, Col.a(acc, sv * al));
            int tc = Col.lerp(Theme.dim(), Theme.text(), Math.max(hv * 0.7f, sv));
            Gfx.text(ctx, c.title, 30, cy + 9, Col.a(tc, al));
            hits.add(new Hit(16, cy, SIDE - 24, 26, K_CAT, c, 0, false));
            cy += 30f;
        }
        Gfx.text(ctx, "Right Shift — закрыть", 18, H - 34, Col.a(Theme.dim(), al * 0.8f), 0.8f, false);
        Gfx.text(ctx, "Настройки сохраняются сами", 18, H - 24, Col.a(Theme.dim(), al * 0.55f), 0.75f, false);

        // заголовок категории
        Gfx.text(ctx, cat.title, CX + 4, 15, Col.a(Theme.text(), al), 1.4f, false);
        Gfx.text(ctx, "Нажми на модуль, чтобы открыть его настройки", CX + 4, 33, Col.a(Theme.dim(), al * 0.75f), 0.8f, false);

        // модули
        float vh = H - VY - 10f;
        scrollT = Math.max(0f, Math.min(scrollT, Math.max(0f, contentH - vh)));
        scroll += (scrollT - scroll) * Math.min(1f, fdt * 16f);
        float y = VY - scroll + 2f;
        Gfx.clipOn(ctx, CX - 4, VY, CW + 8, vh);
        for (Module m : Mods.byCat(cat)) {
            m.tAnim += ((m.enabled ? 1f : 0f) - m.tAnim) * k;
            m.eAnim += ((m.expanded ? 1f : 0f) - m.eAnim) * k;
            float inner = settingsH(m);
            float h = 36f + inner * m.eAnim;
            if (y + h > VY - 4f && y < VY + vh + 4f) drawModule(ctx, m, y, h, al, k);
            y += h + 6f;
        }
        Gfx.clipOff(ctx);
        contentH = y - (VY - scroll + 2f);

        // скроллбар
        if (contentH > vh + 1f) {
            float th = Math.max(24f, vh * vh / contentH);
            float ty = VY + (scroll / (contentH - vh)) * (vh - th);
            Gfx.rrect(ctx, W - 13, VY, 3, vh, 1.5f, Col.a(0xFFFFFFFF, 0.06f * al));
            Gfx.rrect(ctx, W - 13, ty, 3, th, 1.5f, Col.a(acc, 0.8f * al));
        }
    }

    private boolean overV2(float x, float y, float w, float h) { return over(x, y, w, h); }

    // ───────────── модуль ─────────────

    private float rowH(Setting s) {
        if (s instanceof Setting.Num) return 32f;
        if (s instanceof Setting.Color c) return 24f + 58f * c.openAnim;
        return 24f;
    }

    private float settingsH(Module m) {
        float h = 8f + 26f;
        for (Setting s : m.settings) h += rowH(s);
        return h;
    }

    private void drawModule(DrawContext ctx, Module m, float y, float h, float al, float k) {
        int acc = Theme.accent();
        float hv = an(m, 0, overV(CX, y, CW, 36) ? 1f : 0f, false);
        int card = Col.lerp(Theme.card(), acc, 0.05f * hv + 0.10f * m.tAnim);
        Gfx.rrect(ctx, CX, y, CW, h, 8, Col.a(card, al));
        if (m.tAnim > 0.02f) Gfx.rrect(ctx, CX, y + 9, 3, 18, 1.5f, Col.a(acc, al * m.tAnim));

        int nameCol = Col.lerp(Theme.dim(), Theme.text(), Math.max(hv * 0.6f, m.tAnim));
        Gfx.text(ctx, m.name, CX + 14, y + 9, Col.a(nameCol, al));
        Gfx.text(ctx, m.desc, CX + 14, y + 21, Col.a(Theme.dim(), al * 0.8f), 0.8f, false);

        float right = CX + CW - 12f;
        hits.add(new Hit(CX, y, CW, 36, K_EXPAND, m, 0, true));
        if (!m.alwaysOn) {
            toggle(ctx, right - 30, y + 11, 30, 14, m.tAnim, al);
            hits.add(new Hit(right - 34, y + 6, 38, 24, K_TOGGLE, m, 0, true));
            right -= 40f;
        }
        if (!m.settings.isEmpty()) {
            Gfx.text(ctx, m.expanded ? "v" : ">", right - 8, y + 14, Col.a(Theme.dim(), al));
        }

        if (m.eAnim > 0.02f) {
            Gfx.clipOn(ctx, CX, y + 36, CW, h - 36);
            float f = al * m.eAnim;
            float sx = CX + 14f, sw = CW - 28f, sy = y + 40f;
            for (Setting s : m.settings) sy += row(ctx, s, sx, sy, sw, f, k);
            String rs = "Сбросить настройки";
            float rw = Gfx.tw(rs, 0.9f);
            boolean rh = overV(sx + sw - rw - 6, sy + 2, rw + 12, 16);
            Gfx.text(ctx, rs, sx + sw - rw, sy + 6, Col.a(rh ? acc : Theme.dim(), f), 0.9f, false);
            hits.add(new Hit(sx + sw - rw - 6, sy + 2, rw + 12, 16, K_RESET, m, 0, true));
            Gfx.clipOff(ctx);
        }
    }

    private void toggle(DrawContext c, float x, float y, float w, float h, float t, float f) {
        Gfx.rrect(c, x, y, w, h, h / 2f, Col.a(Col.lerp(0xFF2E2E42, Theme.accent(), t), f));
        float kx = x + 2f + (w - h) * t;
        Gfx.rrect(c, kx, y + 2, h - 4, h - 4, (h - 4) / 2f, Col.a(0xFFFFFFFF, f));
    }

    // ───────────── строки настроек ─────────────

    private String fmt(Setting.Num n) {
        String t = n.step >= 1 ? Integer.toString(n.i()) : String.format(Locale.ROOT, n.step < 0.05 ? "%.2f" : "%.1f", n.v);
        return t + n.suffix;
    }

    private float row(DrawContext ctx, Setting s, float x, float y, float w, float f, float k) {
        int acc = Theme.accent();
        int txt = Col.a(Theme.text(), f * 0.92f);

        if (s instanceof Setting.Bool b) {
            float t = an(b, 0, b.v ? 1f : 0f, true);
            Gfx.text(ctx, b.name, x, y + 8, txt);
            toggle(ctx, x + w - 26, y + 5, 26, 13, t, f);
            hits.add(new Hit(x, y, w, 24, K_BOOL, b, 0, true));
            return 24f;
        }

        if (s instanceof Setting.Num n) {
            Gfx.text(ctx, n.name, x, y + 3, txt);
            String vs = fmt(n);
            Gfx.text(ctx, vs, x + w - Gfx.tw(vs, 1f), y + 3, Col.a(acc, f));
            float frac = (float) ((n.v - n.min) / (n.max - n.min));
            float d = an(n, 0, frac, true);
            Gfx.rrect(ctx, x, y + 19, w, 4, 2, Col.a(0xFF2A2A38, f));
            Gfx.rrect(ctx, x, y + 19, Math.max(3f, w * d), 4, 2, Col.a(acc, f));
            Gfx.rrect(ctx, x + w * d - 4, y + 16, 8, 10, 4, Col.a(0xFFFFFFFF, f));
            hits.add(new Hit(x, y + 12, w, 18, K_SLIDER, n, 0, true));
            return 32f;
        }

        if (s instanceof Setting.Mode md) {
            Gfx.text(ctx, md.name, x, y + 8, txt);
            String v = md.get();
            float pw = Gfx.tw(v, 1f) + 18f;
            float hv = an(md, 0, overV(x, y, w, 24) ? 1f : 0f, false);
            Gfx.rrect(ctx, x + w - pw, y + 3, pw, 18, 6, Col.a(Col.lerp(0xFF262638, acc, 0.25f * hv), f));
            Gfx.text(ctx, v, x + w - pw + 9, y + 8, txt);
            hits.add(new Hit(x, y, w, 24, K_MODE, md, 0, true));
            return 24f;
        }

        if (s instanceof Setting.Color c) {
            c.openAnim += ((c.open ? 1f : 0f) - c.openAnim) * k;
            Gfx.text(ctx, c.name, x, y + 8, txt);
            Gfx.rrect(ctx, x + w - 34, y + 3, 34, 18, 6, Col.a(0xFFFFFFFF, 0.22f * f));
            Gfx.rrect(ctx, x + w - 33, y + 4, 32, 16, 5, Col.a(0xFF14141C, f));
            Gfx.rrect(ctx, x + w - 33, y + 4, 32, 16, 5, Col.a(c.argb, f));
            hits.add(new Hit(x, y, w, 24, K_COLTOG, c, 0, true));
            if (c.openAnim > 0.02f) {
                float g = f * c.openAnim;
                float by = y + 28f;
                for (int i = 0; i < 4; i++) {
                    float yy = by + i * 14f;
                    Gfx.rrect(ctx, x, yy, w, 8, 3, Col.a(0xFF14141C, g));
                    switch (i) {
                        case 0 -> {
                            int seg = 36;
                            for (int j = 0; j < seg; j++)
                                Gfx.fill(ctx, x + j * (w / seg), yy, w / seg + 0.6f, 8, Col.a(Col.hsv(j / (float) seg, 1f, 1f, 1f), g));
                        }
                        case 1 -> Gfx.hgrad(ctx, x, yy, w, 8, Col.a(Col.hsv(c.h, 0f, c.b, 1f), g), Col.a(Col.hsv(c.h, 1f, c.b, 1f), g), 32);
                        case 2 -> Gfx.hgrad(ctx, x, yy, w, 8, Col.a(0xFF000000, g), Col.a(Col.hsv(c.h, c.s, 1f, 1f), g), 32);
                        default -> Gfx.hgrad(ctx, x, yy, w, 8, Col.a(Col.hsv(c.h, c.s, c.b, 0f), g), Col.a(Col.hsv(c.h, c.s, c.b, 1f), g), 32);
                    }
                    float v = i == 0 ? c.h : i == 1 ? c.s : i == 2 ? c.b : c.a;
                    Gfx.rrect(ctx, x + w * v - 2, yy - 2, 4, 12, 2, Col.a(0xFFFFFFFF, g));
                    if (c.open) hits.add(new Hit(x, yy - 2, w, 12, K_COLBAR, c, i, true));
                }
            }
            return 24f + 58f * c.openAnim;
        }
        return 0f;
    }

    // ───────────── ввод ─────────────

    private void applyDrag(Hit h, float px) {
        float t = Math.max(0f, Math.min(1f, (px - h.x) / h.w));
        if (h.kind == K_SLIDER) {
            Setting.Num n = (Setting.Num) h.o;
            n.set(n.min + (n.max - n.min) * t);
        } else if (h.kind == K_COLBAR) {
            Setting.Color c = (Setting.Color) h.o;
            switch (h.i) {
                case 0 -> c.h = t;
                case 1 -> c.s = t;
                case 2 -> c.b = t;
                default -> c.a = t;
            }
            c.apply();
        }
    }

    @Override
    public boolean mouseClicked(double mx, double my, int btn) {
        if (closing) return true;
        float px = (float) ((mx - mox) / msc), py = (float) ((my - moy) / msc);
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.clip && (py < VY || py > H - 10f)) continue;
            if (!h.in(px, py)) continue;
            switch (h.kind) {
                case K_CAT -> { cat = (Category) h.o; lastCat = cat; scroll = 0f; scrollT = 0f; contentH = 0f; }
                case K_EXPAND -> { Module m = (Module) h.o; if (!m.settings.isEmpty()) m.expanded = !m.expanded; }
                case K_TOGGLE -> { if (btn == 0) { Module m = (Module) h.o; m.enabled = !m.enabled; } }
                case K_BOOL -> { Setting.Bool b = (Setting.Bool) h.o; b.v = !b.v; }
                case K_SLIDER, K_COLBAR -> { drag = h; applyDrag(h, px); }
                case K_MODE -> {
                    Setting.Mode md = (Setting.Mode) h.o;
                    int n = md.opts.length;
                    md.idx = btn == 1 ? (md.idx - 1 + n) % n : (md.idx + 1) % n;
                }
                case K_COLTOG -> { Setting.Color c = (Setting.Color) h.o; c.open = !c.open; }
                case K_RESET -> ((Module) h.o).reset();
                default -> {}
            }
            return true;
        }
        return true;
    }

    @Override
    public boolean mouseDragged(double mx, double my, int btn, double dx, double dy) {
        if (drag != null) { applyDrag(drag, (float) ((mx - mox) / msc)); return true; }
        return true;
    }

    @Override
    public boolean mouseReleased(double mx, double my, int btn) {
        if (drag != null) { drag = null; Config.save(); }
        return true;
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double hx, double vy) {
        float vh = H - VY - 10f;
        scrollT = Math.max(0f, Math.min(scrollT - (float) vy * 34f, Math.max(0f, contentH - vh)));
        return true;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        if (keyCode == GLFW.GLFW_KEY_ESCAPE || StarVisuals.openKey.matchesKey(keyCode, scanCode)) {
            closing = true;
            return true;
        }
        return true;
    }
}
