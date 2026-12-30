package dev.starfighter;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;

/**
 * Original arrow-shaped fighter. Units are blocks, +Z is forward, +Y is up.
 * Edit the points and colors here to change the design.
 */
public final class ShipModel {
    private static final int HULL = 0xB8C0CC, WING = 0x3E5C8A, TRIM = 0xE0A030,
            GLASS = 0x40D8E8, ENGINE = 0x2A2E36, GLOW = 0x70F0FF,
            BOOST = 0xFF2010;

    public static void draw(PoseStack.Pose p, VertexConsumer b, boolean boost) {
        // Fuselage: pointed nose, diamond cross-section
        float[] nose = {0, 0, 1.6f}, top = {0, 0.28f, -0.2f}, bottom = {0, -0.2f, -0.2f},
                left = {0.32f, 0, -0.2f}, right = {-0.32f, 0, -0.2f}, tail = {0, 0.04f, -0.9f};
        for (float[] end : new float[][] {nose, tail}) {
            tri(p, b, end, top, left, HULL, 1.0f);
            tri(p, b, end, top, right, HULL, 0.9f);
            tri(p, b, end, bottom, left, HULL, 0.65f);
            tri(p, b, end, bottom, right, HULL, 0.55f);
        }

        // Cockpit window on the nose
        tri(p, b, new float[] {0, 0.17f, 0.85f}, new float[] {0.11f, 0.245f, 0.2f},
                new float[] {-0.11f, 0.245f, 0.2f}, GLASS, 1.0f);

        for (int side : new int[] {1, -1}) {
            // Swept wing with a colored tip
            float[] front = {0.25f * side, 0, 0.35f}, back = {0.25f * side, 0, -0.65f},
                    tipFront = {1.45f * side, 0.08f, -0.65f}, tipBack = {1.45f * side, 0.08f, -0.95f};
            quad(p, b, front, tipFront, tipBack, back, WING, side > 0 ? 1.0f : 0.9f);
            quad(p, b, tipFront, new float[] {1.55f * side, 0.3f, -1.05f},
                    new float[] {1.55f * side, 0.3f, -1.2f}, tipBack, TRIM, 1.0f);

            // Engine and exhaust
            box(p, b, 0.22f * side, 0, -0.75f, 0.11f, 0.11f, 0.28f, ENGINE);
            if (boost) {
                // Red exhaust with a longer flame while a rocket is pushing
                box(p, b, 0.22f * side, 0, -1.07f, 0.09f, 0.09f, 0.04f, BOOST);
                box(p, b, 0.22f * side, 0, -1.33f, 0.05f, 0.05f, 0.22f, BOOST);
            } else {
                box(p, b, 0.22f * side, 0, -1.07f, 0.07f, 0.07f, 0.04f, GLOW);
            }
        }

        // Tail fin
        quad(p, b, new float[] {0, 0.15f, -0.35f}, new float[] {0, 0.65f, -0.95f},
                new float[] {0, 0.65f, -1.1f}, new float[] {0, 0.08f, -0.85f}, TRIM, 0.85f);
    }

    private static void box(PoseStack.Pose p, VertexConsumer b, float x, float y, float z,
            float w, float h, float d, int color) {
        float x0 = x - w, x1 = x + w, y0 = y - h, y1 = y + h, z0 = z - d, z1 = z + d;
        float[] a = {x0, y0, z0}, c = {x1, y0, z0}, e = {x1, y1, z0}, f = {x0, y1, z0};
        float[] g = {x0, y0, z1}, i = {x1, y0, z1}, j = {x1, y1, z1}, k = {x0, y1, z1};
        quad(p, b, a, c, e, f, color, 0.8f);
        quad(p, b, g, i, j, k, color, 0.8f);
        quad(p, b, f, e, j, k, color, 1.0f);
        quad(p, b, a, c, i, g, color, 0.55f);
        quad(p, b, a, f, k, g, color, 0.7f);
        quad(p, b, c, e, j, i, color, 0.7f);
    }

    private static void tri(PoseStack.Pose p, VertexConsumer b, float[] a, float[] c, float[] d,
            int color, float shade) {
        quad(p, b, a, c, d, d, color, shade);
    }

    private static void quad(PoseStack.Pose p, VertexConsumer b, float[] a, float[] c, float[] d,
            float[] e, int color, float shade) {
        int argb = 0xFF000000
                | (int) (((color >> 16) & 255) * shade) << 16
                | (int) (((color >> 8) & 255) * shade) << 8
                | (int) ((color & 255) * shade);
        for (float[] v : new float[][] {a, c, d, e}) {
            b.addVertex(p, v[0], v[1], v[2]).setColor(argb);
        }
    }
}
