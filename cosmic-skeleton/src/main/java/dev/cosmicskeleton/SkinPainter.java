package dev.cosmicskeleton;

import com.mojang.blaze3d.platform.NativeImage;

/** Desenha a skin 64x64 do esqueleto cósmico, quadro a quadro. */
public final class SkinPainter {
    private static final int NONE = 0, VOID = 1, BONE = 2, SKULL = 3, SOCKET = 4,
            PUPIL_L = 5, PUPIL_R = 6, TOOTH = 7, HOOD = 8, ROBE = 9, TRIM = 10;

    private static final float[] STOPS = {0.00f, 0.25f, 0.45f, 0.62f, 0.78f, 0.92f, 1.00f};
    private static final int[] COLORS = {0x080418, 0x1E0C5A, 0x501EAA, 0xBE32C8, 0x3CA0FF, 0x96F0FF, 0xFFFFFF};

    private final byte[] mask = new byte[64 * 64];

    // ---------------------------------------------------------------- máscara

    private void rect(int kind, int x, int y, int w, int h) {
        for (int j = y; j < y + h; j++)
            for (int i = x; i < x + w; i++)
                if (i >= 0 && i < 64 && j >= 0 && j < 64) mask[j * 64 + i] = (byte) kind;
    }

    public void rebuild(boolean slim, boolean hood, boolean robe) {
        java.util.Arrays.fill(mask, (byte) NONE);
        int aw = slim ? 3 : 4;

        // Crânio
        rect(SKULL, 8, 0, 16, 8);
        rect(SKULL, 0, 8, 32, 8);
        rect(SOCKET, 9, 11, 2, 2);
        rect(SOCKET, 13, 11, 2, 2);
        rect(PUPIL_L, 10, 12, 1, 1);
        rect(PUPIL_R, 13, 12, 1, 1);
        rect(SOCKET, 11, 13, 2, 1);
        for (int i = 0; i < 6; i++) rect(i % 2 == 1 ? TOOTH : SOCKET, 9 + i, 14, 1, 1);

        // Tronco: coluna, costelas e pelve
        rect(VOID, 16, 20, 24, 12);
        rect(VOID, 20, 16, 16, 4);
        rect(BONE, 21, 16, 6, 4);
        rect(BONE, 29, 16, 6, 4);
        for (int ox : new int[]{20, 32}) {
            rect(BONE, ox + 3, 20, 2, 12);
            for (int ry : new int[]{21, 24, 27}) rect(BONE, ox + 1, ry, 6, 2);
            rect(BONE, ox + 1, 30, 6, 2);
        }
        for (int sx : new int[]{16, 28})
            for (int ry : new int[]{21, 24, 27}) rect(BONE, sx + 1, ry, 2, 2);

        // Membros
        limb(0, 16, 4);    // perna direita
        limb(16, 48, 4);   // perna esquerda
        limb(40, 16, aw);  // braço direito
        limb(32, 48, aw);  // braço esquerdo

        // Capuz (camada externa da cabeça)
        if (hood) {
            rect(HOOD, 40, 0, 8, 8);
            rect(HOOD, 32, 8, 8, 8);
            rect(HOOD, 48, 8, 16, 8);
            rect(HOOD, 40, 8, 8, 2);
            rect(HOOD, 40, 10, 1, 6);
            rect(HOOD, 47, 10, 1, 6);
            rect(TRIM, 41, 10, 6, 1);
        }

        // Manto + ombreiras (camada externa do corpo)
        if (robe) {
            rect(ROBE, 20, 32, 8, 4);
            rect(ROBE, 16, 36, 4, 12);
            rect(ROBE, 20, 36, 8, 12);
            rect(ROBE, 28, 36, 4, 12);
            rect(ROBE, 32, 36, 8, 12);
            rect(TRIM, 16, 47, 4, 1);
            rect(TRIM, 20, 47, 8, 1);
            rect(TRIM, 28, 47, 4, 1);
            rect(TRIM, 32, 47, 8, 1);
            rect(TRIM, 23, 36, 2, 12);
            pauldron(40, 32, aw);
            pauldron(48, 48, aw);
        }
    }

    private void limb(int ox, int oy, int fw) {
        int total = 8 + 2 * fw;
        rect(VOID, ox, oy + 4, total, 12);
        rect(VOID, ox + 4, oy, 2 * fw, 4);
        int[] starts = {ox, ox + 4, ox + 4 + fw, ox + 8 + fw};
        int[] widths = {4, fw, 4, fw};
        for (int i = 0; i < 4; i++) {
            int s = starts[i], w = widths[i];
            int bw = w >= 4 ? 2 : 1;
            rect(BONE, s + 1, oy + 4, bw, 12);
            rect(BONE, s, oy + 8, w, 2); // articulação
        }
        int tw = Math.max(1, fw - 2);
        rect(BONE, ox + 5, oy + 1, tw, 2);
        rect(BONE, ox + 5 + fw, oy + 1, tw, 2);
    }

    private void pauldron(int ox, int oy, int fw) {
        rect(ROBE, ox + 4, oy, 2 * fw, 4);
        int[] starts = {ox, ox + 4, ox + 4 + fw, ox + 8 + fw};
        int[] widths = {4, fw, 4, fw};
        for (int i = 0; i < 4; i++) {
            rect(ROBE, starts[i], oy + 4, widths[i], 4);
            rect(TRIM, starts[i], oy + 7, widths[i], 1);
        }
    }

    // ------------------------------------------------------------------ pintura

    public void paint(NativeImage img, float t, CosmicConfig c) {
        for (int y = 0; y < 64; y++) {
            for (int x = 0; x < 64; x++) {
                int argb = color(mask[y * 64 + x], x, y, t, c);
                int abgr = (argb & 0xFF00FF00) | ((argb >> 16) & 0xFF) | ((argb & 0xFF) << 16);
                img.setPixelABGR(x, y, abgr);
            }
        }
    }

    private int color(int k, int x, int y, float t, CosmicConfig c) {
        switch (k) {
            case NONE:
                return 0;
            case VOID:
                return mix(0xFF060310, cosmic(x, y, t, c.rainbow), 0.07f);
            case BONE:
                return cosmic(x, y, t, c.rainbow);
            case SKULL: {
                int cos = cosmic(x, y, t, c.rainbow);
                if (c.cosmicSkull) return cos;
                float sh = 0.86f + 0.14f * vnoise(x * 0.8f, y * 0.8f, 5);
                int bone = rgb((int) (226 * sh), (int) (220 * sh), (int) (236 * sh));
                return mix(bone, cos, 0.16f + 0.08f * (float) Math.sin(t * 1.5f + x * 0.3f));
            }
            case SOCKET:
                return 0xFF030108;
            case PUPIL_L: {
                float p = 0.65f + 0.35f * (float) Math.sin(t * 4f);
                if (c.rainbow) return scale(hsv(t * 0.2f, 0.9f, 1f), p, 255);
                return rgb((int) (255 * p), (int) (60 * p), (int) (220 * p));
            }
            case PUPIL_R: {
                float p = 0.65f + 0.35f * (float) Math.sin(t * 4f + 1.5f);
                if (c.rainbow) return scale(hsv(t * 0.2f + 0.5f, 0.9f, 1f), p, 255);
                return rgb((int) (80 * p), (int) (240 * p), (int) (255 * p));
            }
            case TOOTH:
                return 0xFFEEE8F6;
            case HOOD:
                return scale(cosmic(x, y, t, c.rainbow), 0.72f, 205);
            case ROBE:
                return scale(cosmic(x, y, t, c.rainbow), 0.55f, 185);
            case TRIM:
                return mix(cosmic(x, y, t, c.rainbow), 0xFFFFFFFF, 0.45f);
            default:
                return 0;
        }
    }

    private static int cosmic(int x, int y, float t, boolean rainbow) {
        float px = x * 0.21f + t * 0.40f;
        float py = y * 0.21f - t * 0.25f;
        float n = 0.62f * vnoise(px, py, 1) + 0.38f * vnoise(px * 2.3f + 11f, py * 2.3f + 7f, 2);
        n = clamp((n - 0.2f) * 1.5f);

        int base;
        if (rainbow) {
            float hue = n * 0.9f + t * 0.10f + (x + y) * 0.012f;
            base = hsv(hue, 0.80f, 0.55f + 0.45f * n);
        } else {
            base = palette(n);
        }

        float h = hash(x, y, 99);
        if (h > 0.90f) { // estrelas piscando
            float tw = 0.5f + 0.5f * (float) Math.sin(t * 3f + h * 60f);
            if (tw > 0.45f) base = mix(base, 0xFFFFFFFF, tw);
        }
        return base;
    }

    // ----------------------------------------------------------------- utilitários

    private static int palette(float n) {
        for (int i = 0; i < STOPS.length - 1; i++) {
            if (n <= STOPS[i + 1]) {
                float f = (n - STOPS[i]) / (STOPS[i + 1] - STOPS[i]);
                return mix(0xFF000000 | COLORS[i], 0xFF000000 | COLORS[i + 1], f);
            }
        }
        return 0xFF000000 | COLORS[COLORS.length - 1];
    }

    private static float vnoise(float x, float y, int seed) {
        int x0 = (int) Math.floor(x), y0 = (int) Math.floor(y);
        float fx = x - x0, fy = y - y0;
        fx = fx * fx * (3 - 2 * fx);
        fy = fy * fy * (3 - 2 * fy);
        float a = hash(x0, y0, seed), b = hash(x0 + 1, y0, seed);
        float c = hash(x0, y0 + 1, seed), d = hash(x0 + 1, y0 + 1, seed);
        return (a * (1 - fx) + b * fx) * (1 - fy) + (c * (1 - fx) + d * fx) * fy;
    }

    private static float hash(int x, int y, int s) {
        int h = x * 374761393 + y * 668265263 + s * 1274126177;
        h = (h ^ (h >>> 13)) * 1274126177;
        h ^= h >>> 16;
        return (h & 0xFFFFFF) / 16777216f;
    }

    private static float clamp(float v) {
        return v < 0 ? 0 : (v > 1 ? 1 : v);
    }

    private static int rgb(int r, int g, int b) {
        return 0xFF000000 | (clamp255(r) << 16) | (clamp255(g) << 8) | clamp255(b);
    }

    private static int clamp255(int v) {
        return v < 0 ? 0 : (v > 255 ? 255 : v);
    }

    private static int mix(int a, int b, float f) {
        int r = (int) (((a >> 16) & 0xFF) * (1 - f) + ((b >> 16) & 0xFF) * f);
        int g = (int) (((a >> 8) & 0xFF) * (1 - f) + ((b >> 8) & 0xFF) * f);
        int bl = (int) ((a & 0xFF) * (1 - f) + (b & 0xFF) * f);
        return rgb(r, g, bl);
    }

    private static int scale(int c, float f, int alpha) {
        int r = clamp255((int) (((c >> 16) & 0xFF) * f));
        int g = clamp255((int) (((c >> 8) & 0xFF) * f));
        int b = clamp255((int) ((c & 0xFF) * f));
        return (alpha << 24) | (r << 16) | (g << 8) | b;
    }

    private static int hsv(float h, float s, float v) {
        h = h - (float) Math.floor(h);
        float hh = h * 6f;
        int i = (int) hh;
        float f = hh - i;
        float p = v * (1 - s), q = v * (1 - s * f), u = v * (1 - s * (1 - f));
        float r, g, b;
        switch (i % 6) {
            case 0: r = v; g = u; b = p; break;
            case 1: r = q; g = v; b = p; break;
            case 2: r = p; g = v; b = u; break;
            case 3: r = p; g = q; b = v; break;
            case 4: r = u; g = p; b = v; break;
            default: r = v; g = p; b = q; break;
        }
        return rgb((int) (r * 255), (int) (g * 255), (int) (b * 255));
    }
}
