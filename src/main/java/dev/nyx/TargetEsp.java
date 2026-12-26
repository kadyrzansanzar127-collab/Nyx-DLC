package dev.nyx;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

public final class TargetEsp {
    private LivingEntity target;
    private long until;

    public void mark(Entity e) {
        if (e instanceof LivingEntity living) {
            target = living;
            until = System.currentTimeMillis() + 3000;
        }
    }

    public void render(DrawContext ctx, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (!NyxClient.config.enabled || mc.player == null || mc.world == null
                || !mc.options.getPerspective().isFirstPerson()) return;
        if (mc.targetedEntity != null) mark(mc.targetedEntity);
        // Только видимая цель: сквозь стены не подсвечиваем
        if (target == null || !target.isAlive() || target.getEntityWorld() != mc.world || target.isInvisible()
                || System.currentTimeMillis() > until || !mc.player.canSee(target)) return;

        Vec3d base = target.getLerpedPos(counter.getTickProgress(false));
        double h = target.getHeight(), w = target.getWidth();
        double t = System.currentTimeMillis() % 1_000_000L / 1000.0;
        int rgb = NyxClient.config.rgb();
        switch (NyxClient.config.mode) {
            case 0 -> comets(ctx, base, w, h, t, rgb);
            case 1 -> marker(ctx, base.add(0, h * 0.6, 0), t, rgb);
            default -> ring(ctx, base, w, h, t, rgb);
        }
    }

    private void comets(DrawContext ctx, Vec3d base, double w, double h, double t, int rgb) {
        for (int c = 0; c < 3; c++) {
            for (int i = 0; i < 16; i++) {
                double a = t * 3.5 + c * Math.PI * 2 / 3 - i * 0.09;
                Vec3d p = base.add(Math.cos(a) * w, h * 0.55 + Math.sin(a + c * 2) * h * 0.22, Math.sin(a) * w);
                double fade = 1 - i / 16.0;
                glow(ctx, p, 0.11 * fade, rgb, (int) (230 * fade));
            }
        }
    }

    private void marker(DrawContext ctx, Vec3d center, double t, int rgb) {
        int[] c = toScreen(ctx, center);
        int[] up = toScreen(ctx, center.add(0, 0.35, 0));
        if (c == null || up == null) return;
        double radius = Math.max(5, Math.hypot(up[0] - c[0], up[1] - c[1]));
        for (int part = 0; part < 4; part++) {
            for (int i = 0; i <= 10; i++) {
                double a = t * 2 + part * Math.PI / 2 + i * 0.09;
                int x = c[0] + (int) Math.round(Math.cos(a) * radius);
                int y = c[1] + (int) Math.round(Math.sin(a) * radius);
                disc(ctx, x, y, Math.max(1, (int) (radius * 0.13)), 0xE6000000 | rgb);
            }
        }
    }

    private void ring(DrawContext ctx, Vec3d base, double w, double h, double t, int rgb) {
        double wave = Math.sin(t * 2.5);
        double direction = Math.signum(Math.cos(t * 2.5));
        for (int layer = 0; layer < 4; layer++) {
            double y = h * (0.5 + 0.45 * wave) - direction * layer * 0.05;
