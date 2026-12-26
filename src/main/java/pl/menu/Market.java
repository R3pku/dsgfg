package pl.menu;

import java.util.ArrayList;
import java.util.List;

/** Marketplace (port of market.h). */
final class Market {
    static final int BACK = 0, LIB = 1, PLUS = 2, SEARCH = 3, MENU = 4, SIDE = 5, CAT = 6, ITEM = 7, LEFT = 8, RIGHT = 9, CLOSE = 10, GET = 11, FAV = 12;
    private static final int NCAT = 4, NITEM = 13, SC = 6, W = Canvas.W, H = Canvas.H;
    private static final float TS = 2.67f;
    private static final String[] CATS = {"Mods", "Resource packs", "Shaders", "Data Packs"};
    private static final String[] ONE = {"Mod", "Pack", "Shader", "Data Pack"};
    private static final String[] FILT = {"Store", "New", "Free", "Premium", "Popular", "Favorites"};
    private static final int[][] SLOT = {{98, 78, 722, 408}, {834, 78, 234, 197}, {1081, 78, 234, 197}, {834, 289, 234, 197}, {1081, 289, 234, 197}};
    private static final int[] ROWX = {172, 440, 708, 976}, SY = {143, 207, 271, 337, 401, 466};

    private int mcat = 2, mfilt = 0, coins = 2740;
    private boolean mlib;
    int mdetail = -1, msy = 0, mrow = 0;
    boolean mflyout;
    private final boolean[] owned = new boolean[NCAT * NITEM], fav = new boolean[NCAT * NITEM];
    String search = "";
    private String note = "";

    void reset() { mcat = 2; mfilt = msy = mrow = 0; mlib = mflyout = false; mdetail = -1; search = ""; note = ""; }

    private static int price(int id) { return id % NITEM % 5 == 3 ? 0 : 160 + ((id * 7) % 9) * 70; }
    private static String name(int id) { return ONE[id / NITEM] + " " + (id % NITEM + 1); }
    private boolean plainView() { return !mlib && mfilt == 0 && search.isEmpty(); }

    private List<Integer> list() {
        List<Integer> out = new ArrayList<>();
        for (int id = 0; id < NCAT * NITEM; id++) {
            int i = id % NITEM;
            if (mlib) { if (!owned[id]) continue; }
            else if (mfilt == 5) { if (!fav[id]) continue; }
            else if (search.isEmpty() && id / NITEM != mcat) continue;
            if (mfilt == 1 && i >= 4) continue;
            if (mfilt == 2 && price(id) != 0) continue;
            if (mfilt == 3 && price(id) == 0) continue;
            if (mfilt == 4 && i % 2 != 0) continue;
            if (!search.isEmpty() && !name(id).toLowerCase().contains(search.toLowerCase())) continue;
            out.add(id);
        }
        return out;
    }
    private int rowMax() { return Math.max(0, list().size() - 5 - 4); }

    private static void add(List<Ui.Wd> l, int x, int y, int w, int h, int what, int arg, int lip) {
        l.add(new Ui.Wd(x, y, w, h, Ui.T_MKT, what << 8 | arg, lip));
    }
    private void body(List<Ui.Wd> l, int x, int y, int w, int h, int what, int arg, int lip) {
        y -= msy;
        if (y < 60) { h -= 60 - y; y = 60; }
        if (y + h > H) h = H - y;
        if (h > 8) add(l, x, y, w, h, what, arg, lip);
    }
    List<Ui.Wd> widgets() {
        List<Ui.Wd> w = new ArrayList<>();
        add(w, 0, 0, 62, 58, BACK, 0, 0);
        if (mdetail >= 0) {
            add(w, 876, 196, 44, 44, CLOSE, 0, 4);
            add(w, 452, 494, 292, 62, GET, 0, 6);
            add(w, 760, 494, 132, 62, FAV, 0, 6);
            return w;
        }
        add(w, 668, 6, 185, 46, LIB, 0, 0);
        add(w, 1012, 8, 42, 43, PLUS, 0, 4);
        w.add(new Ui.Wd(1069, 10, 221, 38, Ui.T_MSEARCH, SEARCH << 8, 0));
        add(w, 1290, 8, 42, 43, SEARCH, 0, 4);
        add(w, 24, 76, 46, 46, MENU, 0, 0);
        for (int i = 0; i < 6; i++) add(w, 10, SY[i], mflyout ? 190 : 40, 38, SIDE, i, 0);
        if (!mflyout) {
            List<Integer> l = list();
            for (int s = 0; s < 5 && s < l.size(); s++) body(w, SLOT[s][0], SLOT[s][1], SLOT[s][2], SLOT[s][3], ITEM, l.get(s), 0);
            int[] bx = {98, 403, 708, 1013};
            for (int i = 0; i < 4; i++) body(w, bx[i], 519, 291, 79, CAT, i, 6);
            body(w, 98, 654, 63, 180, LEFT, 0, 0);
            body(w, 1249, 654, 64, 180, RIGHT, 0, 0);
            for (int k = 0; k < 4 && 5 + mrow + k < l.size(); k++) body(w, ROWX[k], 654, 256, 180, ITEM, l.get(5 + mrow + k), 0);
        }
        return w;
    }

    private void itemText(Canvas g, Ui.Wd hover, int x, int y, int h, int id, int line) {
        boolean hot = hover != null && (hover.arg() >> 8) == ITEM && (hover.arg() & 255) == id && mdetail < 0;
        if (!hot && plainView()) return;
        String p = owned[id] ? "Owned" : price(id) == 0 ? "Free" : "" + price(id);
        int ty = line != 0 ? y + line + 16 : y + h - 62;
        g.ftext(x + 14, ty, name(id), 2, 0xf4f6f6);
        g.ftext(x + 14, ty + 24, p, 2, owned[id] ? 0x7fd060 : 0xf6d33c);
    }
    private void scrollBody(Canvas g) {
        for (int y = 60; y < H; y++) {
            int sy = y + msy;
            if (sy >= H) sy = 740;
            System.arraycopy(g.img[SC], sy * W + 81, g.cv, y * W + 81, 1326 - 81);
        }
        int end = 836 - msy;
        if (end < H) {
            g.fill(81, end, 1245, H - end, 0);
            for (int k = 0; k < 4; k++) g.fill(ROWX[k], end - 3, 256, 3, 0x171718);
        }
    }

    /** Returns true when the whole screen has to be dimmed behind the item window. */
    boolean draw(Canvas g, Ui.Wd hover, boolean typing) {
        List<Integer> l = list();
        int c = l.size(), oy = -msy, rm = rowMax();
        if (msy != 0) scrollBody(g);
        for (int s = 0; s < 5; s++) {
            int x = SLOT[s][0], y = SLOT[s][1] + oy, w = SLOT[s][2], h = SLOT[s][3];
            if (y < 60) { h -= 60 - y; y = 60; }
            if (s >= c) g.fill(x - 2, y - 2, w + 4, h + 4, 0);
            else itemText(g, hover, x, y, h, l.get(s), s > 0 ? SLOT[s][1] + 125 + oy - y : 0);
        }
        if (c == 0) g.ftext(700 - Canvas.ftextW("Nothing found.", TS) / 2, 270 + oy, "Nothing found.", TS, 0xffffff);
        for (int k = 0; k < 4; k++) {
            if (5 + mrow + k < c) itemText(g, hover, ROWX[k], 654 + oy, H - (654 + oy), l.get(5 + mrow + k), 0);
            else g.fill(ROWX[k] - 2, 652 + oy, 260, H - (652 + oy), 0);
        }
        if (mrow > 0) g.fill(98, 654 + oy, 63, H - (654 + oy), 0x8c8d8f);
        if (mrow > 0 && mrow >= rm) g.fill(1249, 654 + oy, 64, H - (654 + oy), 0x6e6f71);
        if (msy != 0) { g.fill(1326, 60, 8, H - 60, g.src(SC, 1329, 600)); g.fill(1326, 60 + msy * 2, 8, 266, g.src(SC, 1329, 150)); }
        if (mflyout) { g.fill(70, 130, 139, 386, g.src(SC, 5, 600)); g.fill(209, 130, 3, 386, 0x1a1a1c); }
        for (int i = 0; i < 6; i++) {
            if (mfilt == i && i > 0) {
                g.fill(0, SY[i] - 6, mflyout ? 209 : 70, 50, 0x505253);
                g.fill(0, SY[i] - 6, 4, 50, 0xffffff);
                for (int y = SY[i]; y < SY[i] + 38; y++) for (int x = 10; x < 50; x++) g.cv[y * W + x] = g.src(SC, x, y);
            }
            if (mflyout) g.ftext(62, SY[i] + 10, FILT[i], 2.2f, 0xf4f6f6);
        }
        int bar = g.src(SC, 500, 29);
        String title = mlib ? "My Library" : !search.isEmpty() ? "Results" : mfilt > 0 ? FILT[mfilt] : CATS[mcat];
        if (!title.equals("Shaders")) { g.fill(70, 8, 500, 44, bar); g.ftext(75, 20, title, TS, 0x4c4c4e); }
        if (mlib) { g.fill(718, 11, 134, 36, 0x3c8526); g.ftext(726, 19, "My Library", 2.33f, 0xf4f6f6); }
        if (coins != 2740) {
            g.fill(869, 11, 142, 36, g.src(SC, 880, 29));
            String num = "" + coins;
            g.ftext(1003 - Canvas.ftextW(num, TS), 19, num, TS, 0xf6e04a);
        }
        if (!search.isEmpty() || typing) {
            if (typing) g.fill(1069, 10, 221, 38, 0xffffff);
            g.fill(1071, 12, 217, 34, 0x707173);
            g.ftext(1076, 19, search, TS, 0xffffff);
            if (typing) g.fill(1078 + (int) Canvas.ftextW(search, TS), 18, 3, 22, 0xffffff);
        }
        if (!note.isEmpty()) {
            int w = (int) Canvas.ftextW(note, 2) + 28;
            g.fill(1012 - w, 64, w, 34, 0x505253);
            g.ftext(1026 - w, 74, note, 2, 0xffffff);
        }
        if (mdetail < 0) return false;
        for (int i = 60 * W; i < W * H; i++) g.cv[i] = Canvas.mix(g.cv[i], 0, 170);
        g.fill(420, 184, 512, 400, 0x171718); g.fill(422, 186, 508, 396, 0x3f4041); g.fill(424, 188, 505, 393, 0x313233);
        g.ftext(452, 208, name(mdetail), TS, 0xffffff);
        slice(g, 876, 196, 44, 44);
        g.ftext(892, 208, "X", 2.4f, 0x2b2b2d);
        g.fill(452, 252, 440, 190, 0x1c1c1e);
        g.sprite(Data.CAT_ICON[mdetail / NITEM], Data.CAT_PAL[mdetail / NITEM], 612, 287, 120, 120);
        String p = owned[mdetail] ? "In your library" : price(mdetail) == 0 ? "Free" : "Price: " + price(mdetail) + " coins";
        g.ftext(452, 458, p, 2.2f, owned[mdetail] ? 0x7fd060 : 0xf6d33c);
        slice(g, 452, 494, 292, 62);
        String b = owned[mdetail] ? "Owned" : price(mdetail) > coins ? "Not enough" : "Get";
        g.ftext(598 - Canvas.ftextW(b, TS) / 2, 514, b, TS, 0x2b2b2d);
        slice(g, 760, 494, 132, 62);
        g.sprite(Data.SIDE_ICON[5], Data.SIDE_PAL[5], 807, 503, 38, 38);
        if (fav[mdetail]) g.frame(764, 498, 124, 50, 3, 0xd9343c);
        return true;
    }
    private static void slice(Canvas g, int x, int y, int w, int h) {
        g.fill(x, y, w, h, 0x1a1a1c); g.fill(x + 2, y + 2, w - 4, h - 4, 0xeef0f2);
        g.fill(x + 5, y + 5, w - 8, h - 12, 0xc6c7c9); g.fill(x + 2, y + h - 8, w - 4, 6, 0x58585a);
    }

    /** Returns true when the screen should be left. */
    boolean action(int what, int arg) {
        note = "";
        switch (what) {
            case BACK -> { if (mdetail >= 0) mdetail = -1; else return true; }
            case LIB -> { mlib = !mlib; mfilt = 0; mrow = msy = 0; }
            case PLUS -> { coins += 100; note = "+100 test coins"; }
            case MENU -> mflyout = !mflyout;
            case SIDE -> { mfilt = arg; mlib = false; mrow = msy = 0; mflyout = false; }
            case CAT -> { mcat = arg; mfilt = mrow = 0; mlib = false; search = ""; }
            case ITEM -> mdetail = arg;
            case LEFT -> { if (mrow > 0) mrow--; }
            case RIGHT -> { if (mrow < rowMax()) mrow++; }
            case CLOSE -> mdetail = -1;
            case GET -> { if (!owned[mdetail] && price(mdetail) <= coins) { coins -= price(mdetail); owned[mdetail] = true; } }
            case FAV -> fav[mdetail] = !fav[mdetail];
            default -> { }
        }
        mrow = Math.min(mrow, rowMax());
        return false;
    }
    void typed() { mrow = msy = 0; mlib = false; mfilt = 0; }
    boolean wheel(int d, int my) {
        if (mdetail >= 0 || mflyout) return false;
        if (my >= 654 - msy) mrow = Math.max(0, Math.min(mrow - d, rowMax()));
        else msy = Math.max(0, Math.min(msy - d * 40, 120));
        return true;
    }
}
