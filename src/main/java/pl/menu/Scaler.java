package pl.menu;

import java.util.stream.IntStream;

/** Catmull-Rom resize (port of scale.c) that also keeps transparency. */
final class Scaler {
    private static int[][] taps(int sn, int dn, boolean weights) {
        int[][] t = new int[dn][4];
        for (int d = 0; d < dn; d++) {
            double p = (d + 0.5) * sn / dn - 0.5;
            int b = (int) Math.floor(p);
            double f = p - b, f2 = f * f, f3 = f2 * f;
            double[] w = {-0.5 * f3 + f2 - 0.5 * f, 1.5 * f3 - 2.5 * f2 + 1, -1.5 * f3 + 2 * f2 + 0.5 * f, 0.5 * f3 - 0.5 * f2};
            int sum = 0;
            for (int k = 0; k < 4; k++) {
                int wi = (int) Math.round(w[k] * 4096);
                sum += wi;
                t[d][k] = weights ? wi : Math.max(0, Math.min(sn - 1, b - 1 + k));
            }
            if (weights) t[d][1] += 4096 - sum;
        }
        return t;
    }
    private static int clip(int v) { v = (v + 2048) >> 12; return v < 0 ? 0 : Math.min(v, 255); }
    private static int blend(int[] p, int base, int step, int[] i, int[] w) {
        int a = 0, r = 0, g = 0, b = 0;
        for (int k = 0; k < 4; k++) {
            int c = p[base + i[k] * step];
            a += (c >>> 24) * w[k]; r += (c >> 16 & 255) * w[k]; g += (c >> 8 & 255) * w[k]; b += (c & 255) * w[k];
        }
        return clip(a) << 24 | clip(r) << 16 | clip(g) << 8 | clip(b);
    }
    /** Source pixels are either opaque or 0, so they are already premultiplied. */
    static int[] scale(int[] src, int sw, int sh, int dw, int dh) {
        int[][] xi = taps(sw, dw, false), xw = taps(sw, dw, true), yi = taps(sh, dh, false), yw = taps(sh, dh, true);
        int[] mid = new int[dw * sh], dst = new int[dw * dh];
        IntStream.range(0, sh).parallel().forEach(y -> {
            for (int x = 0; x < dw; x++) mid[y * dw + x] = blend(src, y * sw, 1, xi[x], xw[x]);
        });
        IntStream.range(0, dh).parallel().forEach(y -> {
            for (int x = 0; x < dw; x++) {
                int c = blend(mid, x, dw, yi[y], yw[y]), a = c >>> 24;
                if (a > 0 && a < 255) {      // back to straight alpha
                    c = a << 24 | Math.min(255, (c >> 16 & 255) * 255 / a) << 16
                        | Math.min(255, (c >> 8 & 255) * 255 / a) << 8 | Math.min(255, (c & 255) * 255 / a);
                }
                dst[y * dw + x] = c;
            }
        });
        return dst;
    }
}
