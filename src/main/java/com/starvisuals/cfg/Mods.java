package com.starvisuals.cfg;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** Реестр всех модулей и их настроек. Порядок полей важен: ALL объявлен первым. */
public final class Mods {
    private Mods() {}

    public static final List<Module> ALL = new ArrayList<>();
    private static final Map<Category, List<Module>> BY_CAT = new EnumMap<>(Category.class);

    private static Module r(Module m) { ALL.add(m); return m; }

    public static List<Module> byCat(Category c) {
        return BY_CAT.computeIfAbsent(c, k -> {
            List<Module> l = new ArrayList<>();
            for (Module m : ALL) if (m.cat == k) l.add(m);
            return l;
        });
    }

    // ───────────── БОЙ ─────────────
    public static final Module HITFX = r(new Module("hitfx", "Эффект удара", "Дуги и кольцо вокруг цели при атаке", Category.COMBAT).enabled(true));
    public static final Setting.Num HITFX_ARCS = HITFX.num("arcs", "Количество дуг", 0, 6, 1, 2);
    public static final Setting.Bool HITFX_RING = HITFX.bool("ring", "Кольцо", true);
    public static final Setting.Num HITFX_SIZE = HITFX.num("size", "Размер", 0.4, 3, 0.05, 1.0);
    public static final Setting.Num HITFX_TIME = HITFX.num("time", "Длительность", 150, 1500, 10, 550).suffix(" мс");
    public static final Setting.Color HITFX_C1 = HITFX.color("c1", "Цвет 1", 0xFFFF4FD8);
    public static final Setting.Color HITFX_C2 = HITFX.color("c2", "Цвет 2", 0xFF8B5CF6);
    public static final Setting.Bool HITFX_RAIN = HITFX.bool("rain", "Радужные цвета", false);
    public static final Setting.Bool HITFX_GLOW = HITFX.bool("glow", "Свечение", true);
    public static final Setting.Bool HITFX_FULL = HITFX.bool("full", "Только сильные удары", false);

    public static final Module HITPART = r(new Module("hitpart", "Частицы удара", "Дополнительные частицы при попадании", Category.COMBAT));
    public static final Setting.Mode HITPART_TYPE = HITPART.mode("type", "Тип", 0, "Крит", "Магический крит", "Сердечки", "Звёздная пыль");
    public static final Setting.Num HITPART_AMT = HITPART.num("amt", "Количество", 1, 40, 1, 10);

    public static final Module HITSND = r(new Module("hitsnd", "Звук удара", "Свой звук при попадании по мобу", Category.COMBAT));
    public static final Setting.Mode HITSND_TYPE = HITSND.mode("type", "Звук", 0, "Опыт", "Аметист", "Крит", "Стрела");
    public static final Setting.Num HITSND_VOL = HITSND.num("vol", "Громкость", 0, 2, 0.05, 1.0);
    public static final Setting.Num HITSND_PITCH = HITSND.num("pitch", "Высота тона", 0.5, 2, 0.05, 1.2);

    public static final Module TARGET = r(new Module("target", "Таргет HUD", "Имя и здоровье цели", Category.COMBAT));
    public static final Setting.Bool TARGET_HP = TARGET.bool("hp", "Показывать числа здоровья", true);
    public static final Setting.Num TARGET_TIME = TARGET.num("time", "Держать после удара", 1, 10, 0.5, 4).suffix(" с");
    static { TARGET.hudPos(1, 12, 90); }

    // ───────────── МИР ─────────────
    public static final Module FOG = r(new Module("fog", "Туман", "Дистанция, цвет и форма тумана", Category.WORLD));
    public static final Setting.Num FOG_START = FOG.num("start", "Начало", 0, 512, 1, 48).suffix(" бл.");
    public static final Setting.Num FOG_END = FOG.num("end", "Конец", 8, 1024, 1, 140).suffix(" бл.");
    public static final Setting.Bool FOG_CUSTOM = FOG.bool("custom", "Свой цвет", true);
    public static final Setting.Color FOG_COLOR = FOG.color("color", "Цвет тумана", 0xFFB48CFF);
    public static final Setting.Mode FOG_SHAPE = FOG.mode("shape", "Форма", 0, "Сфера", "Цилиндр");

    public static final Module JUMP = r(new Module("jump", "Круги прыжка", "Кольца под ногами при прыжке", Category.WORLD));
    public static final Setting.Num JUMP_SIZE = JUMP.num("size", "Размер", 0.5, 3, 0.05, 1.3);
    public static final Setting.Num JUMP_TIME = JUMP.num("time", "Длительность", 200, 1500, 10, 650).suffix(" мс");
    public static final Setting.Num JUMP_RINGS = JUMP.num("rings", "Колец", 1, 3, 1, 2);
    public static final Setting.Color JUMP_C1 = JUMP.color("c1", "Цвет 1", 0xFFFF4FD8);
    public static final Setting.Color JUMP_C2 = JUMP.color("c2", "Цвет 2", 0xFF8B5CF6);
    public static final Setting.Bool JUMP_RAIN = JUMP.bool("rain", "Радужные цвета", false);

    public static final Module BLOCK = r(new Module("block", "Подсветка блока", "Заливка блока, на который смотришь", Category.WORLD));
    public static final Setting.Color BLOCK_COL = BLOCK.color("color", "Цвет", 0x668B5CF6);
    public static final Setting.Bool BLOCK_PULSE = BLOCK.bool("pulse", "Пульсация", true);
    public static final Setting.Bool BLOCK_RAIN = BLOCK.bool("rain", "Радужный цвет", false);

    public static final Module NOHURT = r(new Module("nohurt", "Без тряски при уроне", "Камера не наклоняется, когда тебя бьют", Category.WORLD));

    // ───────────── ЭКРАН (HUD) ─────────────
    public static final Module WM = r(new Module("watermark", "Ватермарк", "Плашка с названием, FPS и пингом", Category.HUD).enabled(true));
    public static final Setting.Bool WM_AVATAR = WM.bool("avatar", "Аватарка", true);
    public static final Setting.Bool WM_FPS = WM.bool("fps", "FPS", true);
    public static final Setting.Bool WM_PING = WM.bool("ping", "Пинг", true);
    static { WM.hudPos(0, 8, 8); }

    public static final Module POT = r(new Module("potions", "Эффекты зелий", "Список активных эффектов", Category.HUD));
    public static final Setting.Bool POT_TIME = POT.bool("time", "Показывать время", true);
    static { POT.hudPos(0, 8, 40); }

    public static final Module KEYS = r(new Module("keys", "Клавиши", "WASD, мышь и CPS", Category.HUD));
    public static final Setting.Bool KEYS_CPS = KEYS.bool("cps", "Показывать CPS", true);
    static { KEYS.hudPos(2, 8, 8); }

    public static final Module COORD = r(new Module("coords", "Координаты", "XYZ и направление взгляда", Category.HUD));
    static { COORD.hudPos(3, 8, 8); }

    public static final Module FIRE = r(new Module("fire", "Огонь на экране", "Уменьшить или убрать огонь перед глазами", Category.HUD));
    public static final Setting.Bool FIRE_HIDE = FIRE.bool("hide", "Полностью скрыть", false);
    public static final Setting.Num FIRE_LOWER = FIRE.num("lower", "Опустить вниз", 0, 0.8, 0.01, 0.35);

    public static final Module TOTEM = r(new Module("totem", "Маленький тотем", "Размер анимации тотема на экране", Category.HUD));
    public static final Setting.Num TOTEM_SCALE = TOTEM.num("scale", "Размер", 0.1, 1.5, 0.05, 0.5);

    // ───────────── ПРЕДМЕТЫ ─────────────
    public static final Module HAND = r(new Module("hand", "Предмет в руке", "Размер и положение предмета от первого лица", Category.ITEMS));
    public static final Setting.Num HAND_SCALE = HAND.num("scale", "Размер", 0.2, 1.8, 0.01, 1.0);
    public static final Setting.Num HAND_X = HAND.num("x", "Смещение X", -0.6, 0.6, 0.01, 0);
    public static final Setting.Num HAND_Y = HAND.num("y", "Смещение Y", -0.6, 0.6, 0.01, 0);
    public static final Setting.Num HAND_Z = HAND.num("z", "Смещение Z", -0.6, 0.6, 0.01, 0);

    public static final Module SWORD = r(new Module("sword", "Меч боком", "Наклон меча при ударе и в руке", Category.ITEMS));
    public static final Setting.Num SWORD_X = SWORD.num("rx", "Поворот X", -90, 90, 1, 0).suffix("°");
    public static final Setting.Num SWORD_Y = SWORD.num("ry", "Поворот Y", -90, 90, 1, 35).suffix("°");
    public static final Setting.Num SWORD_Z = SWORD.num("rz", "Поворот Z", -90, 90, 1, 25).suffix("°");
    public static final Setting.Bool SWORD_SWING = SWORD.bool("swing", "Только во время удара", false);

    public static final Module PHYS = r(new Module("phys", "Физика предметов", "Предметы лежат на земле, а не крутятся", Category.ITEMS));
    public static final Setting.Bool PHYS_FLAT = PHYS.bool("flat", "Класть плашмя", true);
    public static final Setting.Bool PHYS_NOSPIN = PHYS.bool("nospin", "Без вращения и покачивания", true);
    public static final Setting.Num PHYS_Y = PHYS.num("y", "Высота над землёй", -0.1, 0.3, 0.005, 0.0);

    // ───────────── ИНТЕРФЕЙС ─────────────
    public static final Module UI = r(new Module("ui", "Оформление меню", "Цвета, скругление, скорость анимаций", Category.INTERFACE).always());
    public static final Setting.Color UI_ACCENT = UI.color("accent", "Акцентный цвет", 0xFF8B5CF6);
    public static final Setting.Bool UI_RAIN = UI.bool("rain", "Радужный акцент", false);
    public static final Setting.Num UI_RSPD = UI.num("rspd", "Скорость радуги", 0.2, 5, 0.1, 1.0);
    public static final Setting.Color UI_BG = UI.color("bg", "Фон меню", 0xF2101018);
    public static final Setting.Color UI_SIDE = UI.color("side", "Боковая панель", 0xFF0B0B12);
    public static final Setting.Color UI_CARD = UI.color("card", "Карточки модулей", 0xFF1A1A26);
    public static final Setting.Color UI_TEXT = UI.color("text", "Цвет текста", 0xFFFFFFFF);
    public static final Setting.Num UI_RADIUS = UI.num("radius", "Скругление", 0, 14, 1, 8);
    public static final Setting.Num UI_SCALE = UI.num("scale", "Масштаб меню", 0.6, 1.6, 0.05, 1.0);
    public static final Setting.Num UI_SPEED = UI.num("speed", "Скорость анимаций", 0.3, 3, 0.1, 1.0);
    public static final Setting.Num UI_DIM = UI.num("dim", "Затемнение мира", 0, 0.9, 0.05, 0.35);
    public static final Setting.Bool UI_AVATAR = UI.bool("avatar", "Показывать аватарку", true);
}
