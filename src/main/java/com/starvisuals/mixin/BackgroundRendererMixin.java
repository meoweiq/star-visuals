package com.starvisuals.mixin;

import com.starvisuals.cfg.Mods;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.render.BackgroundRenderer;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.Fog;
import net.minecraft.client.render.FogShape;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.effect.StatusEffects;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Туман: дистанция/форма (applyFog) и цвет (getFogColor). */
@Mixin(BackgroundRenderer.class)
public abstract class BackgroundRendererMixin {

    @Inject(method = "applyFog(Lnet/minecraft/client/render/Camera;Lnet/minecraft/client/render/BackgroundRenderer$FogType;Lorg/joml/Vector4f;FZF)Lnet/minecraft/client/render/Fog;",
            at = @At("RETURN"), cancellable = true, require = 0)
    private static void star$fog(Camera camera, BackgroundRenderer.FogType type, Vector4f color, float viewDistance,
                                 boolean thick, float tickDelta, CallbackInfoReturnable<Fog> cir) {
        if (!Mods.FOG.on() || type != BackgroundRenderer.FogType.FOG_TERRAIN) return;
        if (camera.getSubmersionType() != CameraSubmersionType.NONE) return;
        if (camera.getFocusedEntity() instanceof LivingEntity le
                && (le.hasStatusEffect(StatusEffects.BLINDNESS) || le.hasStatusEffect(StatusEffects.DARKNESS))) return;
        Fog o = cir.getReturnValue();
        if (o == null) return;
        float s = Mods.FOG_START.f();
        float e = Math.max(s + 1f, Mods.FOG_END.f());
        FogShape shape = Mods.FOG_SHAPE.idx == 1 ? FogShape.CYLINDER : FogShape.SPHERE;
        cir.setReturnValue(new Fog(s, e, shape, o.red(), o.green(), o.blue(), o.alpha()));
    }

    @Inject(method = "getFogColor", at = @At("RETURN"), cancellable = true, require = 0)
    private static void star$fogColor(CallbackInfoReturnable<Vector4f> cir) {
        if (!Mods.FOG.on() || !Mods.FOG_CUSTOM.v) return;
        int c = Mods.FOG_COLOR.argb;
        cir.setReturnValue(new Vector4f(((c >> 16) & 255) / 255f, ((c >> 8) & 255) / 255f, (c & 255) / 255f, 1f));
    }
}
