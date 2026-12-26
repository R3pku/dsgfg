package pl.menu;

import java.util.Arrays;

/** Dressing Room (port of skin.h). */
final class SkinRoom {
    private static final int[][] LOOKS = {
        {0x33241f, 0xc68e6a, 0xe4610c, 0xa8430a, 0x1c1c1f, 0xe4e4e4},
        {0x1d1b26, 0x8d5a3c, 0x7b4bb3, 0x7fe0d0, 0xa8996c, 0xc23b3b},
        {0x2f7fd0, 0xf1c7a3, 0xf2cc3a, 0x2b2f3a, 0x26375c, 0xe9e9e9},
        {0xe0629a, 0xb97a57, 0xeceff1, 0xc8313c, 0x25252b, 0x5a5f6b}};
    // part, x, y, z, w, h, d
    private static final int[][] BOX = {{0, -4, 0, -4, 8, 8, 8}, {1, -4, 8, -2, 8, 12, 4}, {2, -8, 8, -2, 4, 12, 4},
        {2, 4, 8, -2, 4, 12, 4}, {3, -4, 20, -2, 4, 12, 4}, {3, 0, 20, -2, 4, 12, 4}};
    private static final int MW = 420, MH = 450;

    private final int[] chars = new int[4];
    int nchars = 1, cur = 0, stab = 0;
    boolean info, turned;
    float yaw = -0.45f;
    private final float[] zb = new float[MW * 2 * MH * 2];
    private final int[] cb = new int[MW * 2 * MH * 2];

    void open() { stab = 0; info = false; yaw = -0.45f; turned = false; }
    boolean visible(int a) { return stab == 0 && !(a == 2 && (cur >= nchars || nchars >= 4)); }
    boolean canDrag() { return stab == 0 && cur < nchars; }

    // face: 0 front, 1 back, 2 left, 3 right, 4 top, 5 bottom
    private static int texel(int look, int part, int face, int u, int v, int th) {
        int[] k = LOOKS[look];
        int hair = k[0], skin = k[1], top = k[2], trim = k[3], legs = k[4], shoes = k[5], c;
        if (part == 0) {
            c = skin;
            if (face == 4 || face == 1) c = hair;
            else if (face == 2 || face == 3) { if (v < 3 || (v < 6 && (face == 2 ? u < 4 : u > 3))) c = hair; }
            else if (face == 0) {
                if (v < 2 || (v == 2 && (u < 3 || u == 7))) c = hair;
                if (v == 1 && look == 0) c = 0xe8eaec;
                if (v == 4 && (u == 1 || u == 6)) c = 0xffffff;
                if (v == 4 && (u == 2 || u == 5)) c = 0x23303a;
                if (v == 6 && u >= 3 && u <= 4) c = 0x7a3f38;
            }
        } else if (part == 1) {
            c = v == th - 1 ? legs : top;
            if (face == 0) {
                if (v == 0 && u >= 2 && u <= 5) c = trim;
                if ((u == 3 || u == 4) && v > 0 && v < 4 && (u == 3) == ((v & 1) == 1)) c = trim;
                if (v >= 7 && v <= 9 && u >= 2 && u <= 5) c = Canvas.mix(top, 0, 45);
            }
            if (v == 5) c = trim;
        } else if (part == 2) {
            c = v < 8 ? top : skin;
            if (v == 7) c = trim;
            if (face == 4) c = top;
            if (face == 5) c = skin;
        } else {
            c = v < th - 3 ? legs : shoes;
            if (v == th - 1) c = Canvas.mix(shoes, 0, 90);
            if (face == 4) c = legs;
            if (face == 5) c = Canvas.mix(shoes, 0, 90);
        }
        if ((u * 7 + v * 13 + face * 5) % 11 == 0) c = Canvas.mix(c, 0, 18);
        return c;
    }

    /** Orthographic software renderer for six cuboids, 2x2 supersampled. */
    private void model(Canvas g, int cx, int topY, int look) {
        float cy = (float) Math.cos(yaw), sy = (float) Math.sin(yaw), cp = (float) Math.cos(0.17f), sp = (float) Math.sin(0.17f), S = 8.3f * 2;
        Arrays.fill(zb, 1e9f);
        for (int[] bx : BOX) for (int f = 0; f < 6; f++) {
            float x0 = bx[1], y0 = bx[2], z0 = bx[3], w = bx[4], h = bx[5], d = bx[6];
            float[] o, U, V;
            int tw, th;
            float light;
            switch (f) {
                case 0 -> { o = new float[]{x0, y0, z0}; U = new float[]{w, 0, 0}; V = new float[]{0, h, 0}; tw = (int) w; th = (int) h; light = 1f; }
                case 1 -> { o = new float[]{x0 + w, y0, z0 + d}; U = new float[]{-w, 0, 0}; V = new float[]{0, h, 0}; tw = (int) w; th = (int) h; light = .7f; }
                case 2 -> { o = new float[]{x0, y0, z0 + d}; U = new float[]{0, 0, -d}; V = new float[]{0, h, 0}; tw = (int) d; th = (int) h; light = .72f; }
                case 3 -> { o = new float[]{x0 + w, y0, z0}; U = new float[]{0, 0, d}; V = new float[]{0, h, 0}; tw = (int) d; th = (int) h; light = .72f; }
                case 4 -> { o = new float[]{x0, y0, z0 + d}; U = new float[]{w, 0, 0}; V = new float[]{0, 0, -d}; tw = (int) w; th = (int) d; light = 1.12f; }
                default -> { o = new float[]{x0, y0 + h, z0}; U = new float[]{w, 0, 0}; V = new float[]{0, 0, d}; tw = (int) w; th = (int) d; light = .55f; }
            }
            float[][] P = new float[3][3], Q = {o, U, V};
            for (int n = 0; n < 3; n++) {
                float[] q = Q[n];
                float qy = q[1] - (n == 0 ? 16 : 0);
                float rx = q[0] * cy - q[2] * sy, rz = q[0] * sy + q[2] * cy;
                P[n][0] = rx * S; P[n][1] = (qy * cp + rz * sp) * S; P[n][2] = rz * cp - qy * sp;
            }
            float ox = P[0][0] + MW, oy = P[0][1] + MH, det = P[1][0] * P[2][1] - P[1][1] * P[2][0];
            if (Math.abs(det) < 1) continue;
            float minx = ox + Math.min(0, P[1][0]) + Math.min(0, P[2][0]), maxx = ox + Math.max(0, P[1][0]) + Math.max(0, P[2][0]);
            float miny = oy + Math.min(0, P[1][1]) + Math.min(0, P[2][1]), maxy = oy + Math.max(0, P[1][1]) + Math.max(0, P[2][1]);
            for (int y = miny < 0 ? 0 : (int) miny; y <= (int) maxy && y < MH * 2; y++)
                for (int x = minx < 0 ? 0 : (int) minx; x <= (int) maxx && x < MW * 2; x++) {
                    float px = x + .5f - ox, py = y + .5f - oy;
                    float u = (px * P[2][1] - py * P[2][0]) / det, v = (py * P[1][0] - px * P[1][1]) / det;
                    if (u < 0 || u >= 1 || v < 0 || v >= 1) continue;
                    float z = P[0][2] + u * P[1][2] + v * P[2][2];
                    int i = y * MW * 2 + x;
                    if (z >= zb[i]) continue;
                    zb[i] = z;
                    int c = texel(look, bx[0], f, (int) (u * tw), (int) (v * th), th);
                    int r = (int) ((c >> 16 & 255) * light), gr = (int) ((c >> 8 & 255) * light), b = (int) ((c & 255) * light);
                    cb[i] = Math.min(r, 255) << 16 | Math.min(gr, 255) << 8 | Math.min(b, 255);
                }
        }
        for (int y = 0; y < MH; y++) for (int x = 0; x < MW; x++) {
            int r = 0, gr = 0, b = 0, n = 0;
            for (int j = 0; j < 2; j++) for (int i = 0; i < 2; i++) {
                int p = (y * 2 + j) * MW * 2 + x * 2 + i;
                if (zb[p] < 1e9f) { r += cb[p] >> 16 & 255; gr += cb[p] >> 8 & 255; b += cb[p] & 255; n++; }
            }
            if (n > 0) g.cv[(topY + y) * Canvas.W + cx - MW / 2 + x] = (r / 4) << 16 | (gr / 4) << 8 | (b / 4);
        }
    }

    void draw(Canvas g) {
        final int SC = 4, W = Canvas.W, H = Canvas.H;
        int[] iy = {164, 226, 289, 351};
        int on = g.src(SC, 8, 140), off = g.src(SC, 8, 250);
        if (stab != 0) {
            int[] ry = {131, 195, 257, 319};
            for (int i = 0; i < 4; i++) {
                g.fill(0, ry[i], 83, 64, stab == i ? on : off);
                int bg = g.src(SC, 8, iy[i]);
                for (int y = -22; y < 22; y++) for (int x = 14; x < 68; x++) {
                    int c = g.src(SC, x, iy[i] + y);
                    int d = Math.abs((c >> 16 & 255) - (bg >> 16 & 255)) + Math.abs((c >> 8 & 255) - (bg >> 8 & 255)) + Math.abs((c & 255) - (bg & 255));
                    if (d > 24) g.cv[(iy[i] + y) * W + x] = c;
                }
            }
            g.fill(86, 58, W - 86, H - 58, 0);
            g.panoText(715, 370, "Nothing here yet.");
            return;
        }
        if (!(cur < nchars && nchars < 4)) g.fill(905, 130, 145, 258, 0);
        else g.fill(947, 289, 60, 89, 0x161618);       // legs of the empty-slot figure stay solid
        {
            g.fill(610, 120, 208, 292, 0);
            if (cur < nchars) model(g, 712, 43, chars[cur]);
            else {
                g.fill(652, 150, 122, 240, 0x6a6c6e); g.fill(655, 153, 116, 234, 0x262728);
                g.fill(692, 266, 42, 8, 0xd0d1d4); g.fill(709, 249, 8, 42, 0xd0d1d4);
            }
        }
        if (cur > 0) {
            g.fill(500, 421, 392, 38, g.src(SC, 500, 424));
            String t = cur < nchars ? "Saved Character" : "Empty slot";
            g.text(686 - Canvas.textW(t) / 2, 432, t, 0xf4f6f6);
        }
        if (cur >= nchars) {
            g.fill(458, 470, 350, 40, g.src(SC, 470, 480));
            g.text(633 - Canvas.textW("Add Character") / 2, 483, "Add Character", 0x4c4c4e);
        }
        if (info) {
            String m = "Drag the model to rotate it. Arrows switch slots.";
            g.fill(434, 536, 560, 44, 0x57595b); g.fill(437, 539, 554, 38, 0x222324);
            g.text(714 - Canvas.textW(m) / 2, 551, m, 0xf4f6f6);
        }
    }

    private void add() { if (nchars < 4) { chars[nchars] = nchars; cur = nchars; nchars++; yaw = -0.45f; } }
    private int slots() { return nchars < 4 ? nchars + 1 : nchars; }

    void action(int a) {
        switch (a) {
            case 0 -> { cur = (cur + slots() - 1) % slots(); yaw = -0.45f; turned = false; }
            case 1 -> { cur = (cur + 1) % slots(); yaw = -0.45f; turned = false; }
            case 2 -> add();
            case 3 -> { if (cur >= nchars) add(); else if (cur > 0) chars[cur] = 1 + chars[cur] % 3; }
            case 4 -> {
                if (cur > 0 && cur < nchars) {
                    for (int i = cur; i < nchars - 1; i++) chars[i] = chars[i + 1];
                    nchars--;
                    if (cur >= nchars) cur = nchars - 1;
                }
            }
            case 5 -> info = !info;
            default -> { }
        }
    }
}
