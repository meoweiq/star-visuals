package com.starvisuals;

import com.starvisuals.cfg.Module;
import com.starvisuals.cfg.Mods;
import com.starvisuals.cfg.Theme;
import com.starvisuals.util.Col;
import com.starvisuals.util.Gfx;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.MathHelper;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

/** Все HUD-плашки. Рисуется только то, что включено. */
public final class Hud {
    private Hud() {}

    private static final Identifier AVATAR = Identifier.of(StarVisuals.ID, "textures/gui/avatar.png");
    private static float hpAnim = -1f;

    public static void render(DrawContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        if (Mods.WM.on()) watermark(ctx, mc);
        if (Mods.POT.on()) potions(ctx, mc);
        if (Mods.KEYS.on()) keys(ctx, mc);
        if (Mods.COORD.on()) coords(ctx, mc);
        if (Mods.TARGET.on()) target(ctx, mc);
    }

    // ── размещение ──
    private static void begin(DrawContext c, Module m, float w, float h) {
        MinecraftClient mc = MinecraftClient.getInstance();
        int sw = mc.getWindow().getScaledWidth(), sh = mc.getWindow().getScaledHeight();
        float sc = m.scale.f();
        int a = m.anchor.idx;
        float x = (a == 1 || a == 3) ? sw - w * sc - m.ox.f() : m.ox.f();
        float y = (a >= 2) ? sh - h * sc - m.oy.f() : m.oy.f();
        MatrixStack ms = c.getMatrices();
        ms.push();
        ms.translate((float) Math.round(x), (float) Math.round(y), 0f);
        ms.scale(sc, sc, 1f);
    }

    private static void end(DrawContext c) { c.getMatrices().pop(); }

    private static void panel(DrawContext c, float w, float h) {
        int acc = Theme.accent();
        Gfx.rrect(c, 0, 0, w, h, 4, Theme.panel());
        Gfx.rrect(c, 0, 3, 2, h - 6, 1, acc);
    }

    // ── ватермарк ──
    private static void watermark(DrawContext c, MinecraftClient mc) {
        List<String> parts = new ArrayList<>();
        if (Mods.WM_FPS.v) parts.add(mc.getCurrentFps() + " FPS");
        if (Mods.WM_PING.v) {
            ClientPlayNetworkHandler h = mc.getNetworkHandler();
            PlayerListEntry e = h == null ? null : h.getPlayerListEntry(mc.player.getUuid());
            parts.add((e == null ? 0 : e.getLatency()) + " ms");
        }
        boolean av = Mods.WM_AVATAR.v;
        float w = 10 + (av ? 17 : 0) + Gfx.tw("Star Visuals", 1f);
        for (String s : parts) w += 12 + Gfx.tw(s, 1f);
        float h = 20;
        begin(c, Mods.WM, w, h);
        panel(c, w, h);
        float x = 7;
        if (av) { Gfx.tex(c, AVATAR, x, 3, 14, 14, 0xFFFFFFFF); x += 17; }
        Gfx.text(c, "Star", x, 6, Theme.accent(), 1f, true);
        Gfx.text(c, "Visuals", x + Gfx.tw("Star ", 1f), 6, Theme.text(), 1f, true);
        x += Gfx.tw("Star Visuals", 1f);
        for (String s : parts) {
            Gfx.fill(c, x + 5, 5, 1, 10, Col.a(Theme.text(), 0.25f));
            Gfx.text(c, s, x + 11, 6, Theme.dim(), 1f, true);
            x += 12 + Gfx.tw(s, 1f);
        }
        end(c);
    }

    // ── зелья ──
    private static String roman(int n) {
        return switch (n) { case 1 -> "I"; case 2 -> "II"; case 3 -> "III"; case 4 -> "IV"; case 5 -> "V"; default -> String.valueOf(n); };
    }

    private static void potions(DrawContext c, MinecraftClient mc) {
        var effects = mc.player.getStatusEffects();
        if (effects.isEmpty()) return;
        List<String> names = new ArrayList<>(), times = new ArrayList<>();
        List<Integer> cols = new ArrayList<>();
        float w = 60;
        for (StatusEffectInstance e : effects) {
            String n = e.getEffectType().value().getName().getString() + " " + roman(e.getAmplifier() + 1);
            String t;
            if (e.isInfinite()) t = "--";
            else { int s = Math.max(0, e.getDuration() / 20); t = String.format(Locale.ROOT, "%d:%02d", s / 60, s % 60); }
            names.add(n); times.add(t);
            cols.add(0xFF000000 | e.getEffectType().value().getColor());
            w = Math.max(w, 22 + Gfx.tw(n, 1f) + (Mods.POT_TIME.v ? 14 + Gfx.tw(t, 1f) : 0));
        }
        float h = 6 + names.size() * 12;
        begin(c, Mods.POT, w, h);
        panel(c, w, h);
        for (int i = 0; i < names.size(); i++) {
            float y = 5 + i * 12;
            Gfx.rrect(c, 8, y + 1, 7, 7, 2, cols.get(i));
            Gfx.text(c, names.get(i), 19, y, Theme.text(), 1f, true);
            if (Mods.POT_TIME.v) Gfx.text(c, times.get(i), w - 7 - Gfx.tw(times.get(i), 1f), y, Theme.dim(), 1f, true);
        }
        end(c);
    }

    // ── клавиши ──
    private static void keyBox(DrawContext c, float x, float y, float w, float h, String label, boolean down) {
        int acc = Theme.accent();
        Gfx.rrect(c, x, y, w, h, 4, down ? Col.a(acc, 0.85f) : Theme.panel());
        Gfx.text(c, label, x + (w - Gfx.tw(label, 1f)) / 2f, y + (h - 8) / 2f, down ? 0xFFFFFFFF : Theme.dim(), 1f, true);
    }

    private static void keys(DrawContext c, MinecraftClient mc) {
        var o = mc.options;
        boolean cps = Mods.KEYS_CPS.v;
        float w = 74, h = 50 + (cps ? 14 : 0);
        begin(c, Mods.KEYS, w, h);
        keyBox(c, 26, 0, 22, 22, "W", o.forwardKey.isPressed());
        keyBox(c, 0, 25, 22, 22, "A", o.leftKey.isPressed());
        keyBox(c, 26, 25, 22, 22, "S", o.backKey.isPressed());
        keyBox(c, 52, 25, 22, 22, "D", o.rightKey.isPressed());
        if (cps) {
            String s = "CPS " + Combat.cps();
            Gfx.text(c, s, (w - Gfx.tw(s, 1f)) / 2f, 52, Theme.dim(), 1f, true);
        }
        end(c);
    }

    // ── координаты ──
    private static void coords(DrawContext c, MinecraftClient mc) {
        String dir = switch (mc.player.getHorizontalFacing()) {
            case NORTH -> "N"; case SOUTH -> "S"; case WEST -> "W"; default -> "E";
        };
        String s = String.format(Locale.ROOT, "XYZ  %.0f  %.0f  %.0f  %s", mc.player.getX(), mc.player.getY(), mc.player.getZ(), dir);
        float w = 14 + Gfx.tw(s, 1f), h = 18;
        begin(c, Mods.COORD, w, h);
        panel(c, w, h);
        Gfx.text(c, s, 8, 5, Theme.text(), 1f, true);
        end(c);
    }

    // ── таргет ──
    private static void target(DrawContext c, MinecraftClient mc) {
        LivingEntity t = null;
        long age = System.currentTimeMillis() - Combat.lastHitMs;
        if (Combat.lastTarget != null && Combat.lastTarget.isAlive() && age < Mods.TARGET_TIME.v * 1000.0) t = Combat.lastTarget;
        if (t == null) { hpAnim = -1f; return; }
        float max = Math.max(1f, t.getMaxHealth());
        float hp = MathHelper.clamp(t.getHealth(), 0f, max);
        hpAnim = hpAnim < 0f ? hp : hpAnim + (hp - hpAnim) * 0.12f;
        String name = t.getName().getString();
        String nums = String.format(Locale.ROOT, "%.1f / %.1f", hp, max);
        float w = Math.max(110, 20 + Gfx.tw(name, 1f));
        float h = Mods.TARGET_HP.v ? 36 : 28;
        begin(c, Mods.TARGET, w, h);
        panel(c, w, h);
        Gfx.text(c, name, 9, 5, Theme.text(), 1f, true);
        if (Mods.TARGET_HP.v) Gfx.text(c, nums, w - 8 - Gfx.tw(nums, 0.8f), 6, Theme.dim(), 0.8f, true);
        float by = h - 11, bw = w - 18;
        Gfx.rrect(c, 9, by, bw, 5, 2, 0xFF2A2A38);
        Gfx.rrect(c, 9, by, Math.max(2f, bw * (hpAnim / max)), 5, 2, Col.lerp(0xFFFF4D6D, Theme.accent(), hpAnim / max));
        end(c);
    }
}
