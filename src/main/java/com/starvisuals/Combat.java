package com.starvisuals;

import com.starvisuals.cfg.Mods;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.sound.SoundEvent;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.world.World;

import java.util.ArrayDeque;
import java.util.concurrent.ThreadLocalRandom;

/** Реакция на удары: эффекты, частицы, звук, цель для Target HUD, CPS. */
public final class Combat {
    private Combat() {}

    public static LivingEntity lastTarget;
    public static long lastHitMs;

    private static final ArrayDeque<Long> CLICKS = new ArrayDeque<>();
    private static boolean wasAttackDown;

    public static int cps() {
        long now = System.currentTimeMillis();
        while (!CLICKS.isEmpty() && now - CLICKS.peekFirst() > 1000L) CLICKS.pollFirst();
        return CLICKS.size();
    }

    public static void tick(MinecraftClient mc) {
        if (mc.options == null) return;
        boolean down = mc.options.attackKey.isPressed();
        if (down && !wasAttackDown) CLICKS.addLast(System.currentTimeMillis());
        wasAttackDown = down;
    }

    public static ActionResult onAttack(PlayerEntity player, World world, Hand hand, Entity entity, EntityHitResult hit) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!world.isClient || player != mc.player || !(entity instanceof LivingEntity target)) return ActionResult.PASS;
        if (!target.isAlive() || player.isSpectator()) return ActionResult.PASS;

        lastTarget = target;
        lastHitMs = System.currentTimeMillis();

        boolean strong = player.getAttackCooldownProgress(0.5f) >= 0.9f;

        if (Mods.HITFX.on() && (!Mods.HITFX_FULL.v || strong)) Effects.spawnHit(target);

        if (Mods.HITPART.on()) {
            ParticleEffect p = switch (Mods.HITPART_TYPE.idx) {
                case 1 -> ParticleTypes.ENCHANTED_HIT;
                case 2 -> ParticleTypes.HEART;
                case 3 -> ParticleTypes.END_ROD;
                default -> ParticleTypes.CRIT;
            };
            ThreadLocalRandom r = ThreadLocalRandom.current();
            int n = Mods.HITPART_AMT.i();
            for (int i = 0; i < n; i++) {
                world.addParticle(p,
                        target.getX() + (r.nextDouble() - 0.5) * target.getWidth(),
                        target.getY() + r.nextDouble() * target.getHeight(),
                        target.getZ() + (r.nextDouble() - 0.5) * target.getWidth(),
                        (r.nextDouble() - 0.5) * 0.4, r.nextDouble() * 0.3, (r.nextDouble() - 0.5) * 0.4);
            }
        }

        if (Mods.HITSND.on() && Mods.HITSND_VOL.v > 0.001) {
            SoundEvent se = switch (Mods.HITSND_TYPE.idx) {
                case 1 -> SoundEvents.BLOCK_AMETHYST_BLOCK_CHIME;
                case 2 -> SoundEvents.ENTITY_PLAYER_ATTACK_CRIT;
                case 3 -> SoundEvents.ENTITY_ARROW_HIT_PLAYER;
                default -> SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP;
            };
            mc.getSoundManager().play(PositionedSoundInstance.master(se, Mods.HITSND_PITCH.f(), Mods.HITSND_VOL.f()));
        }
        return ActionResult.PASS;
    }
}
