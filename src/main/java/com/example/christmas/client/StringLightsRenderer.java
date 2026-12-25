package com.example.christmas.client;

import com.example.christmas.StringLightsEntity;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.EntityRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;

/** A sagging wire with glowing bulbs that change colour. */
public class StringLightsRenderer extends EntityRenderer<StringLightsEntity> {
    private static final int[] COLORS = {0xFF4646, 0xFFD23C, 0x46AAFF, 0x6EFF6E};

    public StringLightsRenderer(EntityRendererProvider.Context context) {
        super(context);
    }

    @Override
    public void render(StringLightsEntity entity, float yaw, float partialTick, PoseStack pose,
                       MultiBufferSource buffers, int light) {
        Vec3 end = entity.offset();
        double length = end.length();
        if (length < 0.01) {
            return;
        }
        double sag = Math.min(0.7, length * 0.08);
        VertexConsumer out = buffers.getBuffer(RenderType.debugQuads());
        Matrix4f m = pose.last().pose();

        int parts = Math.max(8, (int) (length * 5));
        Vec3 previous = Vec3.ZERO;
        for (int i = 1; i <= parts; i++) {
            Vec3 next = point(end, sag, i / (double) parts);
            segment(out, m, previous, next, new Vec3(0, 0.012, 0));
            Vec3 side = next.subtract(previous).cross(new Vec3(0, 1, 0));
            side = side.lengthSqr() < 1.0E-6 ? new Vec3(1, 0, 0) : side.normalize();
            segment(out, m, previous, next, side.scale(0.012));
            previous = next;
        }

        int phase = entity.tickCount / 10;
        int bulbs = Math.max(2, (int) (length / 0.45));
        for (int i = 0; i < bulbs; i++) {
            Vec3 at = point(end, sag, (i + 0.5) / bulbs).add(0, -0.07, 0);
            int color = COLORS[(i + phase) % COLORS.length];
            cube(out, m, at, 0.045, color, 255);
            if ((i + phase) % 3 != 0) {
                cube(out, m, at, 0.085, color, 70);
            }
        }
    }

    private static Vec3 point(Vec3 end, double sag, double t) {
        return new Vec3(end.x * t, end.y * t - sag * 4 * t * (1 - t), end.z * t);
    }

    private static void segment(VertexConsumer out, Matrix4f m, Vec3 a, Vec3 b, Vec3 w) {
        vertex(out, m, a.add(w), 0x1E3A24, 255);
        vertex(out, m, b.add(w), 0x1E3A24, 255);
        vertex(out, m, b.subtract(w), 0x1E3A24, 255);
        vertex(out, m, a.subtract(w), 0x1E3A24, 255);
    }

    private static void cube(VertexConsumer out, Matrix4f m, Vec3 c, double r, int color, int alpha) {
        int[][] faces = {{0, 1, 3, 2}, {4, 6, 7, 5}, {0, 4, 5, 1}, {2, 3, 7, 6}, {0, 2, 6, 4}, {1, 5, 7, 3}};
        for (int[] face : faces) {
            for (int k : face) {
                vertex(out, m, c.add((k & 4) == 0 ? -r : r, (k & 2) == 0 ? -r : r, (k & 1) == 0 ? -r : r),
                        color, alpha);
            }
        }
    }

    private static void vertex(VertexConsumer out, Matrix4f m, Vec3 p, int color, int alpha) {
        out.vertex(m, (float) p.x, (float) p.y, (float) p.z)
                .color(color >> 16 & 255, color >> 8 & 255, color & 255, alpha)
                .endVertex();
    }

    @Override
    public ResourceLocation getTextureLocation(StringLightsEntity entity) {
        return TextureAtlas.LOCATION_BLOCKS;
    }
}
