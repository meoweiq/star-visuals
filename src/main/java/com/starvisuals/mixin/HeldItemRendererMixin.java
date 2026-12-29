package com.starvisuals.mixin;

import com.starvisuals.cfg.Mods;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.util.Arm;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

/** Размер/положение предмета в руке и «меч боком». */
@Mixin(HeldItemRenderer.class)
public abstract class HeldItemRendererMixin {

    private static final String TARGET = "renderFirstPersonItem(Lnet/minecraft/client/network/AbstractClientPlayerEntity;FFLnet/minecraft/util/Hand;FLnet/minecraft/item/ItemStack;FLnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/VertexConsumerProvider;I)V";

    @Inject(method = TARGET, at = @At("HEAD"), require = 0)
    private void star$head(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                           ItemStack stack, float equip, MatrixStack m, VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        m.push();
        boolean h = Mods.HAND.on();
        boolean sw = Mods.SWORD.on() && Registries.ITEM.getId(stack.getItem()).getPath().endsWith("_sword");
        if (!h && !sw) return;

        Arm arm = hand == Hand.MAIN_HAND ? player.getMainArm() : player.getMainArm().getOpposite();
        float side = arm == Arm.RIGHT ? 1f : -1f;
        float px = 0.56f * side, py = -0.52f, pz = -0.72f;

        m.translate(px, py, pz);
        if (h) {
            m.translate(Mods.HAND_X.f() * side, Mods.HAND_Y.f(), Mods.HAND_Z.f());
            float s = Mods.HAND_SCALE.f();
            m.scale(s, s, s);
        }
        if (sw) {
            float k = Mods.SWORD_SWING.v ? (float) Math.sin(Math.PI * Math.min(1f, swing)) : 1f;
            if (k > 0.001f) {
                m.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(Mods.SWORD_Y.f() * side * k));
                m.multiply(RotationAxis.POSITIVE_X.rotationDegrees(Mods.SWORD_X.f() * k));
                m.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(Mods.SWORD_Z.f() * side * k));
            }
        }
        m.translate(-px, -py, -pz);
    }

    @Inject(method = TARGET, at = @At("RETURN"), require = 0)
    private void star$end(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
                          ItemStack stack, float equip, MatrixStack m, VertexConsumerProvider vcp, int light, CallbackInfo ci) {
        m.pop();
    }
}
