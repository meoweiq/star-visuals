package com.starvisuals.mixin;

import com.starvisuals.cfg.Mods;
import net.minecraft.client.gui.hud.InGameOverlayRenderer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(InGameOverlayRenderer.class)
public abstract class InGameOverlayRendererMixin {

    @Inject(method = "renderFireOverlay(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("HEAD"), require = 0)
    private static void star$fireHead(MatrixStack matrices, VertexConsumerProvider vcp, CallbackInfo ci) {
        matrices.push();
        if (!Mods.FIRE.on()) return;
        // скрытие = уезжаем за экран (без cancel, чтобы push/pop всегда были парными)
        matrices.translate(0f, Mods.FIRE_HIDE.v ? -10f : -Mods.FIRE_LOWER.f(), 0f);
    }

    @Inject(method = "renderFireOverlay(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;)V",
            at = @At("RETURN"), require = 0)
    private static void star$fireEnd(MatrixStack matrices, VertexConsumerProvider vcp, CallbackInfo ci) {
        matrices.pop();
    }
}
