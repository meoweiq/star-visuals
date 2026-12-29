package com.starvisuals.cfg;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.starvisuals.util.Col;

public abstract class Setting {
    public final String id, name;

    protected Setting(String id, String name) {
        this.id = id;
        this.name = name;
    }

    public abstract JsonElement save();
    public abstract void load(JsonElement e);
    public abstract void reset();

    public static final class Bool extends Setting {
        public boolean v;
        private final boolean def;

        public Bool(String id, String name, boolean def) { super(id, name); this.v = def; this.def = def; }
        public boolean get() { return v; }
        @Override public JsonElement save() { return new JsonPrimitive(v); }
        @Override public void load(JsonElement e) { v = e.getAsBoolean(); }
        @Override public void reset() { v = def; }
    }

    public static final class Num extends Setting {
        public double v;
        public final double min, max, step;
        public String suffix = "";
        private final double def;

        public Num(String id, String name, double min, double max, double step, double def) {
            super(id, name);
            this.min = min; this.max = max; this.step = step; this.def = def; this.v = def;
        }

        public float f() { return (float) v; }
        public int i() { return (int) Math.round(v); }

        public void set(double x) {
            x = Math.max(min, Math.min(max, x));
            if (step > 0) x = Math.round((x - min) / step) * step + min;
            v = Math.max(min, Math.min(max, Math.round(x * 10000.0) / 10000.0));
        }

        public Num suffix(String s) { this.suffix = s; return this; }
        @Override public JsonElement save() { return new JsonPrimitive(v); }
        @Override public void load(JsonElement e) { set(e.getAsDouble()); }
        @Override public void reset() { v = def; }
    }

    public static final class Mode extends Setting {
        public final String[] opts;
        public int idx;
        private final int def;

        public Mode(String id, String name, int def, String... opts) {
            super(id, name);
            this.opts = opts; this.idx = def; this.def = def;
        }

        public String get() { return opts[idx]; }
        @Override public JsonElement save() { return new JsonPrimitive(idx); }
        @Override public void load(JsonElement e) { int i = e.getAsInt(); if (i >= 0 && i < opts.length) idx = i; }
        @Override public void reset() { idx = def; }
    }

    public static final class Color extends Setting {
        public int argb;
        public float h, s, b, a;
        public boolean open;
        public float openAnim;
        private final int def;

        public Color(String id, String name, int def) { super(id, name); this.def = def; set(def); }

        public void set(int c) {
            argb = c;
            float[] x = Col.toHsv(c);
            h = x[0]; s = x[1]; b = x[2]; a = x[3];
        }

        /** Пересобрать argb из h/s/b/a (после правки ползунков). */
        public void apply() { argb = Col.hsv(h, s, b, a); }

        @Override public JsonElement save() { return new JsonPrimitive(argb); }
        @Override public void load(JsonElement e) { set(e.getAsInt()); }
        @Override public void reset() { set(def); }
    }
}
