package com.starvisuals;

import com.mojang.blaze3d.systems.RenderSystem;
import com.starvisuals.cfg.Mods;
import com.starvisuals.util.Col;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.ShaderProgramKeys;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.shape.VoxelShape;
import org.joml.Matrix4f;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Мировые эффекты (дуги, кольца, круги прыжка, подсветка блока).
 * Оптимизация: все эффекты кадра рисуются ОДНИМ draw-call, лимит MAX штук, пустой кадр = ранний выход.
 */
public final class Effects {
    private Effects() {}

    private static final int MAX = 64;
    private static final List<Fx> LIST = new ArrayList<>();
    private static boolean wasGround = true;

    private static final class Fx {
        boolean ring;
        double x, y, z;
        long born, life;
        float size;
        int c1, c2;
        // плоскость дуги: направления u, v
        float ux, uy, uz, vx, vy, vz;
        float a0, sweep;
        boolean glow;
        float rise;
    }

    // ───────────── создание ─────────────

    public static void spawnHit(LivingEntity e) {
        ThreadLocalRandom r = ThreadLocalRandom.current();
        long now = System.currentTimeMillis();
        long life = (long) Mods.HITFX_TIME.v;
        float size = Mods.HITFX_SIZE.f();
        int c1 = Mods.HITFX_C1.argb, c2 = Mods.HITFX_C2.argb;
        if (Mods.HITFX_RAIN.v) {
            float hue = (now % 3000L) / 3000f;
            c1 = Col.hsv(hue, 0.7f, 1f, 1f);
            c2 = Col.hsv(hue + 0.2f, 0.8f, 1f, 1f);
        }
        float w = Math.max(0.6f, e.getWidth());
        int arcs = Mods.HITFX_ARCS.i();
        for (int i = 0; i < arcs; i++) {
            Fx f = new Fx();
            f.ring = false;
            f.x = e.getX(); f.y = e.getY() + e.getHeight() * 0.55; f.z = e.getZ();
            f.born = now + i * 40L; f.life = life;
            f.size = (w * 0.5f + 0.55f) * size * (0.85f + r.nextFloat() * 0.3f);
            f.c1 = c1; f.c2 = c2; f.glow = Mods.HITFX_GLOW.v;
            double yaw = r.nextDouble() * Math.PI * 2, tilt = (r.nextDouble() - 0.5) * 2.0;
            f.ux = (float) Math.cos(yaw); f.uy = 0f; f.uz = (float) Math.sin(yaw);
            f.vx = (float) (Math.sin(tilt) * -Math.sin(yaw)); f.vy = (float) Math.cos(tilt); f.vz = (float) (Math.sin(tilt) * Math.cos(yaw));
            f.a0 = (float) (-1.0 - r.nextDouble() * 1.2);
            f.sweep = (float) ((1.5 + r.nextDouble() * 1.0) * (r.nextBoolean() ? 1 : -1));
            add(f);
        }
        if (Mods.HITFX_RING.v) {
            Fx f = new Fx();
            f.ring = true;
            f.x = e.getX(); f.y = e.getY() + 0.05; f.z = e.getZ();
            f.born = now; f.life = life;
            f.size = (w * 0.5f + 0.35f) * size;
            f.c1 = c1; f.c2 = c2; f.glow = Mods.HITFX_GLOW.v;
            f.rise = Math.min(1.4f, e.getHeight() * 0.6f);
            add(f);
        }
    }

    private static void spawnJump(double x, double y, double z) {
        long now = System.currentTimeMillis();
        int c1 = Mods.JUMP_C1.argb, c2 = Mods.JUMP_C2.argb;
        if (Mods.JUMP_RAIN.v) {
            float hue = (now % 3000L) / 3000f;
            c1 = Col.hsv(hue, 0.7f, 1f, 1f);
            c2 = Col.hsv(hue + 0.2f, 0.8f, 1f, 1f);
        }
        int n = Mods.JUMP_RINGS.i();
        for (int i = 0; i < n; i++) {
            Fx f = new Fx();
            f.ring = true;
            f.x = x; f.y = y + 0.03; f.z = z;
            f.born = now + i * 90L; f.life = (long) Mods.JUMP_TIME.v;
            f.size = Mods.JUMP_SIZE.f() * (1f - i * 0.25f);
            f.c1 = c1; f.c2 = c2; f.glow = true; f.rise = 0f;
            add(f);
        }
    }

    private static void add(Fx f) {
        if (LIST.size() >= MAX) LIST.remove(0);
        LIST.add(f);
    }

    // ───────────── тик ─────────────

    public static void tick(MinecraftClient mc) {
        ClientPlayerEntity p = mc.player;
        if (p == null) { LIST.clear(); return; }
        boolean g = p.isOnGround();
        if (Mods.JUMP.on() && wasGround && !g && p.getVelocity().y > 0.2 && !p.isTouchingWater()) {
            spawnJump(p.getX(), p.getY(), p.getZ());
        }
        wasGround = g;
        if (!LIST.isEmpty()) {
            long now = System.currentTimeMillis();
            LIST.removeIf(f -> now - f.born > f.life);
        }
    }

    // ───────────── рендер ─────────────

    public static void render(WorldRenderContext ctx) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.world == null || mc.player == null) return;

        BlockPos blockPos = null;
        Box box = null;
        if (Mods.BLOCK.on() && mc.crosshairTarget instanceof BlockHitResult bhr && bhr.getType() == HitResult.Type.BLOCK) {
            blockPos = bhr.getBlockPos();
            VoxelShape shape = mc.world.getBlockState(blockPos).getOutlineShape(mc.world, blockPos);
            if (!shape.isEmpty()) box = shape.getBoundingBox().offset(blockPos).expand(0.002);
        }
        if (LIST.isEmpty() && box == null) return;

        MatrixStack ms = ctx.matrixStack();
        if (ms == null) return;
        Vec3d cam = ctx.camera().getPos();
        Matrix4f m = ms.peek().getPositionMatrix();
        long now = System.currentTimeMillis();

        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.depthMask(false);
        RenderSystem.setShader(ShaderProgramKeys.POSITION_COLOR);

        BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.QUADS, VertexFormats.POSITION_COLOR);

        for (Fx f : LIST) {
            long age = now - f.born;
            if (age < 0 || age > f.life) continue;
            float p = age / (float) f.life;
            if (f.ring) ring(b, m, cam, f, p); else slash(b, m, cam, f, p);
        }
        if (box != null) blockBox(b, m, cam, box, now);

        BuiltBuffer built = b.endNullable();
        if (built != null) BufferRenderer.drawWithGlobalProgram(built);

        RenderSystem.depthMask(true);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static void v(BufferBuilder b, Matrix4f m, Vec3d cam, double x, double y, double z, int c) {
        b.vertex(m, (float) (x - cam.x), (float) (y - cam.y), (float) (z - cam.z)).color(c);
    }

    private static float pingpong(float t) { return t < 0.5f ? t * 2f : 2f - t * 2f; }

    private static void ring(BufferBuilder b, Matrix4f m, Vec3d cam, Fx f, float p) {
        float ease = 1f - (1f - p) * (1f - p);
        float r = f.size * (0.45f + 0.95f * ease);
        float alpha = (float) Math.pow(1f - p, 1.3);
        double y = f.y + f.rise * ease;
        ringPass(b, m, cam, f, y, r, 0.05f * f.size + 0.02f, alpha);
        if (f.glow) ringPass(b, m, cam, f, y, r, 0.16f * f.size + 0.04f, alpha * 0.22f);
    }

    private static void ringPass(BufferBuilder b, Matrix4f m, Vec3d cam, Fx f, double y, float r, float w, float alpha) {
        int seg = 32;
        for (int i = 0; i < seg; i++) {
            double a0 = i * Math.PI * 2 / seg, a1 = (i + 1) * Math.PI * 2 / seg;
            int cA = Col.a(Col.lerp(f.c1, f.c2, pingpong(i / (float) seg)), alpha);
            int cB = Col.a(Col.lerp(f.c1, f.c2, pingpong((i + 1) / (float) seg)), alpha);
            float ri = Math.max(0.01f, r - w), ro = r + w;
            v(b, m, cam, f.x + Math.cos(a0) * ri, y, f.z + Math.sin(a0) * ri, cA);
            v(b, m, cam, f.x + Math.cos(a0) * ro, y, f.z + Math.sin(a0) * ro, cA);
            v(b, m, cam, f.x + Math.cos(a1) * ro, y, f.z + Math.sin(a1) * ro, cB);
            v(b, m, cam, f.x + Math.cos(a1) * ri, y, f.z + Math.sin(a1) * ri, cB);
        }
    }

    private static void slash(BufferBuilder b, Matrix4f m, Vec3d cam, Fx f, float p) {
        float head = Math.min(1f, p * 1.8f);
        float fade = 1f - (float) Math.pow(p, 1.5);
        float maxW = 0.10f * f.size * (1f - 0.4f * p);
        slashPass(b, m, cam, f, head, fade, maxW, 1f);
        if (f.glow) slashPass(b, m, cam, f, head, fade * 0.25f, maxW * 2.4f, 1f);
    }

    private static void slashPass(BufferBuilder b, Matrix4f m, Vec3d cam, Fx f, float head, float fade, float maxW, float unused) {
        int n = 20;
        for (int i = 0; i < n; i++) {
            float t0 = i / (float) n;
            if (t0 > head) break;
            float t1 = Math.min((i + 1) / (float) n, head);
            float al0 = Math.max(0f, Math.min(1f, 1f - (head - t0) * 1.6f)) * fade;
            float al1 = Math.max(0f, Math.min(1f, 1f - (head - t1) * 1.6f)) * fade;
            float th0 = maxW * (float) Math.pow(Math.sin(Math.PI * t0), 0.6);
            float th1 = maxW * (float) Math.pow(Math.sin(Math.PI * t1), 0.6);
            double ang0 = f.a0 + f.sweep * t0, ang1 = f.a0 + f.sweep * t1;
            double c0 = Math.cos(ang0), s0 = Math.sin(ang0), c1 = Math.cos(ang1), s1 = Math.sin(ang1);
            double d0x = f.ux * c0 + f.vx * s0, d0y = f.uy * c0 + f.vy * s0, d0z = f.uz * c0 + f.vz * s0;
            double d1x = f.ux * c1 + f.vx * s1, d1y = f.uy * c1 + f.vy * s1, d1z = f.uz * c1 + f.vz * s1;
            int colA = Col.a(Col.lerp(f.c1, f.c2, t0), al0);
            int colB = Col.a(Col.lerp(f.c1, f.c2, t1), al1);
            double ro0 = f.size + th0, ri0 = f.size - th0, ro1 = f.size + th1, ri1 = f.size - th1;
            v(b, m, cam, f.x + d0x * ri0, f.y + d0y * ri0, f.z + d0z * ri0, colA);
            v(b, m, cam, f.x + d0x * ro0, f.y + d0y * ro0, f.z + d0z * ro0, colA);
            v(b, m, cam, f.x + d1x * ro1, f.y + d1y * ro1, f.z + d1z * ro1, colB);
            v(b, m, cam, f.x + d1x * ri1, f.y + d1y * ri1, f.z + d1z * ri1, colB);
        }
    }

    private static void blockBox(BufferBuilder b, Matrix4f m, Vec3d cam, Box bx, long now) {
        int col = Mods.BLOCK_RAIN.v ? Col.rainbow(0.8f, 0f, ((Mods.BLOCK_COL.argb >>> 24) & 255) / 255f) : Mods.BLOCK_COL.argb;
        if (Mods.BLOCK_PULSE.v) col = Col.a(col, 0.65f + 0.35f * (float) Math.sin(now / 280.0));
        double x1 = bx.minX, y1 = bx.minY, z1 = bx.minZ, x2 = bx.maxX, y2 = bx.maxY, z2 = bx.maxZ;
        // низ / верх
        v(b, m, cam, x1, y1, z1, col); v(b, m, cam, x2, y1, z1, col); v(b, m, cam, x2, y1, z2, col); v(b, m, cam, x1, y1, z2, col);
        v(b, m, cam, x1, y2, z1, col); v(b, m, cam, x1, y2, z2, col); v(b, m, cam, x2, y2, z2, col); v(b, m, cam, x2, y2, z1, col);
        // север / юг
        v(b, m, cam, x1, y1, z1, col); v(b, m, cam, x1, y2, z1, col); v(b, m, cam, x2, y2, z1, col); v(b, m, cam, x2, y1, z1, col);
        v(b, m, cam, x1, y1, z2, col); v(b, m, cam, x2, y1, z2, col); v(b, m, cam, x2, y2, z2, col); v(b, m, cam, x1, y2, z2, col);
        // запад / восток
        v(b, m, cam, x1, y1, z1, col); v(b, m, cam, x1, y1, z2, col); v(b, m, cam, x1, y2, z2, col); v(b, m, cam, x1, y2, z1, col);
        v(b, m, cam, x2, y1, z1, col); v(b, m, cam, x2, y2, z1, col); v(b, m, cam, x2, y2, z2, col); v(b, m, cam, x2, y1, z2, col);
    }
}
