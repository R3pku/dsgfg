package pl.menu;

/** Software drawing on the 1344x756 design surface (port of the helpers in ui.c). */
class Canvas {
    static final int W = 1344, H = 756;
    final int[] cv = new int[W * H];
    final int[][] img = new int[7][];          // screen backgrounds, 0x00RRGGBB

    static int mix(int a, int b, int t) {
        int r = ((a >> 16 & 255) * (255 - t) + (b >> 16 & 255) * t) / 255;
        int g = ((a >> 8 & 255) * (255 - t) + (b >> 8 & 255) * t) / 255;
        int bl = ((a & 255) * (255 - t) + (b & 255) * t) / 255;
        return r << 16 | g << 8 | bl;
    }
    void fill(int x, int y, int w, int h, int c) {
        for (int j = Math.max(y, 0); j < y + h && j < H; j++)
            for (int i = Math.max(x, 0); i < x + w && i < W; i++) cv[j * W + i] = c;
    }
    void frame(int x, int y, int w, int h, int t, int c) {
        fill(x, y, w, t, c); fill(x, y + h - t, w, t, c); fill(x, y, t, h, c); fill(x + w - t, y, t, h, c);
    }
    int src(int s, int x, int y) { return img[s][y * W + x]; }
    static int lum(int c) { return ((c >> 16 & 255) * 3 + (c >> 8 & 255) * 6 + (c & 255)) / 10; }

    /** Copies the original lettering from a screenshot onto a new background. */
    void label(int s, int sx, int sy, int w, int h, int dx, int dy, int fg) {
        int lb = lum(src(s, sx, sy)), lf = lb < 150 ? 245 : 40;
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) {
            int a = (lum(src(s, sx + i, sy + j)) - lb) * 255 / (lf - lb);
            if (a < 30) continue;
            int p = (dy + j) * W + dx + i;
            cv[p] = mix(cv[p], fg, Math.min(a, 255));
        }
    }

    static String[] glyph(char c) { return c < 128 ? Data.FONT[c] : null; }
    static int glyphW(char c) { return c == ' ' ? 3 : glyph(c) == null ? 0 : glyph(c)[0].length(); }
    static int textW(String s) {
        int w = 0;
        for (char c : s.toCharArray()) w += glyphW(c) * 2 + 2;
        return w > 0 ? w - 2 : 0;
    }
    int text(int x, int y, String s, int c) {
        for (char ch : s.toCharArray()) {
            String[] g = glyph(ch);
            if (g != null) for (int r = 0; r < g.length; r++) for (int i = 0; i < g[r].length(); i++)
                if (g[r].charAt(i) == '#') fill(x + i * 2, y + r * 2, 2, 2, c);
            x += glyphW(ch) * 2 + 2;
        }
        return x;
    }
    /** Centred text with a shadow, for text that now sits on the panorama. */
    void panoText(int cx, int y, String s) {
        int x = cx - textW(s) / 2;
        text(x + 2, y + 2, s, 0x1c1c1e);
        text(x, y, s, 0xffffff);
    }
    void wrap(int x, int y, int maxw, String s, int c) {
        String line = "";
        for (String word : s.split(" +")) {
            String t = line.isEmpty() ? word : line + " " + word;
            if (textW(t) > maxw && !line.isEmpty()) { text(x, y, line, c); y += 27; line = word; } else line = t;
        }
        text(x, y, line, c);
    }

    static float ftextW(String s, float p) {
        int u = 0;
        for (char c : s.toCharArray()) u += glyphW(c) + 1;
        return u > 0 ? (u - 1) * p : 0;
    }
    /** Anti-aliased pixel font at a fractional pixel size. */
    void ftext(float x, float y, String s, float p, int col) {
        for (char ch : s.toCharArray()) {
            String[] g = glyph(ch);
            if (g != null) for (int r = 0; r < g.length; r++) for (int i = 0; i < g[r].length(); i++) {
                if (g[r].charAt(i) != '#') continue;
                float x0 = x + i * p, y0 = y + r * p;
                for (int j = (int) y0; j < y0 + p; j++) for (int k = (int) x0; k < x0 + p; k++) {
                    float cx = Math.min(k + 1, x0 + p) - Math.max(k, x0), cy = Math.min(j + 1, y0 + p) - Math.max(j, y0);
                    if (cx <= 0 || cy <= 0 || k < 0 || k >= W || j < 0 || j >= H) continue;
                    cv[j * W + k] = mix(cv[j * W + k], col, (int) (cx * cy * 255));
                }
            }
            x += (glyphW(ch) + 1) * p;
        }
    }
    /** 12x12 icons; digits pick a palette colour. */
    void sprite(String[] m, int[] pal, int x, int y, int w, int h) {
        for (int j = 0; j < h; j++) for (int i = 0; i < w; i++) {
            char c = m[j * 12 / h].charAt(i * 12 / w);
            if (c != '.') cv[(y + j) * W + x + i] = pal[c - '0'];
        }
    }
}
