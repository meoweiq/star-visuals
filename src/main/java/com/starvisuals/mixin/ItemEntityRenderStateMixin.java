package com.starvisuals.mixin;

import com.starvisuals.util.FlatFlag;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin(ItemEntityRenderState.class)
public abstract class ItemEntityRenderStateMixin implements FlatFlag {
    @Unique private boolean star$flat;
    @Unique private float star$yaw;

    @Override public boolean star$isFlat() { return star$flat; }
    @Override public float star$getYaw() { return star$yaw; }
    @Override public void star$setFlat(boolean flat, float yaw) { this.star$flat = flat; this.star$yaw = yaw; }
}
