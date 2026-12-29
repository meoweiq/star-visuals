package com.starvisuals.util;

/** Дополнительные данные в ItemEntityRenderState (добавляются миксином). */
public interface FlatFlag {
    boolean star$isFlat();
    float star$getYaw();
    void star$setFlat(boolean flat, float yaw);
}
