package com.starvisuals.mixin;

import com.starvisuals.cfg.Mods;
import com.starvisuals.util.FlatFlag;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.BlockItem;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Физика предметов: лежат на земле, не крутятся и не парят. */
@Mixin(ItemEntityRenderer.class)
public abstract class ItemEntityRendererMixin {

    @Inject(method = "updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V",
            at = @At("RETURN"), require = 0)
    private void star$update(ItemEntity entity, ItemEntityRenderState state, float tickDelta, CallbackInfo ci) {
        FlatFlag f = (FlatFlag) state;
        if (!Mods.PHYS.on()) { f.star$setFlat(false, 0f); return; }
        if (Mods.PHYS_NOSPIN.v) { state.age = 0f; state.uniqueOffset = 0f; }
        boolean flat = Mods.PHYS_FLAT.v && !(entity.getStack().getItem() instanceof BlockItem);
        float yaw = ((entity.getId() * 37) % 360) * (float) Math.PI / 180f;
        f.star$setFlat(flat, yaw);
    }

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("HEAD"), require = 0)
    private void star$head(ItemEntityRenderState state, MatrixStack m, VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        m.push();
        FlatFlag f = (FlatFlag) state;
        if (f.star$isFlat()) {
            m.translate(0f, 0.05f + Mods.PHYS_Y.f(), 0f);
            m.multiply(RotationAxis.POSITIVE_Y.rotation(f.star$getYaw()));
            m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(-90f));
            m.translate(0f, -0.225f, 0f);
        }
    }

    @Inject(method = "render(Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V",
            at = @At("RETURN"), require = 0)
    private void star$end(ItemEntityRenderState state, MatrixStack m, VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        m.pop();
    }
}
