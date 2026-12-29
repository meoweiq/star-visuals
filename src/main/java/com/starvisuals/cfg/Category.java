package com.starvisuals.cfg;

public enum Category {
    COMBAT("Бой"),
    WORLD("Мир"),
    HUD("Экран"),
    ITEMS("Предметы"),
    INTERFACE("Интерфейс");

    public final String title;

    Category(String title) { this.title = title; }
}
