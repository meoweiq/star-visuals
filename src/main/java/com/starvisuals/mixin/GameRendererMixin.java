package com.starvisuals.mixin;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starvisuals.cfg.Mods;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {

    // Тряска камеры при уроне
    @Inject(method = "tiltViewWhenHurt(Lnet/minecraft/client/util/math/MatrixStack;F)V",
            at = @At("HEAD"), cancellable = true, require = 0)
    private void star$noHurt(MatrixStack matrices, float tickDelta, CallbackInfo ci) {
        if (Mods.NOHURT.on()) ci.cancel();
    }

    // Размер тотема (вариант с DrawContext)
    @Inject(method = "renderFloatingItem(Lnet/minecraft/client/gui/DrawContext;F)V", at = @At("HEAD"), require = 0)
    private void star$totemA(DrawContext ctx, float tickDelta, CallbackInfo ci) {
        MatrixStack ms = ctx.getMatrices();
        ms.push();
        if (Mods.TOTEM.on()) {
            float cx = MinecraftClient.getInstance().getWindow().getScaledWidth() / 2f;
            float cy = MinecraftClient.getInstance().getWindow().getScaledHeight() / 2f;
            float s = Mods.TOTEM_SCALE.f();
            ms.translate(cx, cy, 0f);
            ms.scale(s, s, 1f);
            ms.translate(-cx, -cy, 0f);
        }
    }

    @Inject(method = "renderFloatingItem(Lnet/minecraft/client/gui/DrawContext;F)V", at = @At("RETURN"), require = 0)
    private void star$totemAEnd(DrawContext ctx, float tickDelta, CallbackInfo ci) {
        ctx.getMatrices().pop();
    }

    // Размер тотема (вариант через model-view, если метод без DrawContext)
    @Inject(method = "renderFloatingItem(F)V", at = @At("HEAD"), require = 0)
    private void star$totemB(float tickDelta, CallbackInfo ci) {
        RenderSystem.getModelViewStack().pushMatrix();
        if (Mods.TOTEM.on()) {
            float s = Mods.TOTEM_SCALE.f();
            RenderSystem.getModelViewStack().scale(s, s, 1f);
        }
    }

    @Inject(method = "renderFloatingItem(F)V", at = @At("RETURN"), require = 0)
    private void star$totemBEnd(float tickDelta, CallbackInfo ci) {
        RenderSystem.getModelViewStack().popMatrix();
    }
}
