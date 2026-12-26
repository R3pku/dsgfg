package pl.menu;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Deque;
import java.util.List;

/** Screens, buttons, tabs and switches (port of ui.c and profile.h). No Minecraft code here. */
public final class Ui extends Canvas {
    /** Things that leave the menu and open a real Minecraft screen. */
    public enum Action { LOAD_WORLD, CREATE_WORLD, JOIN_SERVER, REALMS }
    public record World(String id, String name, String date, String mode) { }
    public record Server(String name, String ip) { }
    /** Real game options. get() returns -1 when the option is not connected. */
    public interface Options { int get(String id); void set(String id, int value); }
    /** Everything chosen on the Create New World screen. */
    public record NewWorld(String name, boolean creative, int difficulty, boolean bonusChest, boolean fireSpreads, boolean tnt,
        boolean cheats, boolean alwaysDay, boolean keepInventory, boolean mobs, boolean weather, boolean instantRespawn) { }
    public enum Key { TAB, BACKTAB, LEFT, RIGHT, UP, DOWN, ACT, ESC, PREV, NEXT, BKSP }

    public static final String[] BACKGROUNDS = {"menu", "play", "create", "set", "skin", "profile", "market"};
    public static final String[] ASSETS = {"icon_social", "icon_time", "icon_blocks", "icon_mobs", "icon_distance", "icon_hanger", "avatar_head"};
    private static final int[][] ASSET_AT = {{1193, 13, 40, 36}, {476, 190, 34, 34}, {475, 286, 36, 36}, {475, 384, 36, 35},
        {477, 482, 34, 32}, {104, 426, 35, 35}, {46, 328, 78, 76}};

    private static final int MENU = 0, PLAY = 1, CREATE = 2, SET = 3, SKIN = 4, PROFILE = 5, MARKET = 6;
    static final int T_BTN = 0, T_PTAB = 1, T_SEG_MODE = 2, T_SEG_DIFF = 3, T_SIDE = 4, T_CARD = 5, T_FIELD = 6, T_TOGGLE = 7,
        T_NAV = 8, T_NARR = 9, T_SW = 10, T_SEARCH = 11, T_SKIN = 12, T_STAB = 13, T_PROFTAB = 14, T_STAT = 15, T_MKT = 16, T_MSEARCH = 17, T_SERVER = 18;
    private static final int A_PLAY = 1, A_BACK = 2, A_NEW = 3, A_SET = 4, A_SKIN = 5, A_PROFILE = 6, A_MARKET = 7,
        A_REALMS = 8, A_CREATE = 9;

    record Wd(int x, int y, int w, int h, int type, int arg, int lip) { }
    private static Wd wd(int x, int y, int w, int h, int type, int arg, int lip) { return new Wd(x, y, w, h, type, arg, lip); }

    private static final Wd[] MENU_W = {
        wd(467,304,410,79,T_BTN,A_PLAY,5), wd(467,394,410,78,T_BTN,A_SET,5), wd(467,485,410,79,T_BTN,A_REALMS,5), wd(467,575,410,79,T_BTN,A_MARKET,5),
        wd(102,604,171,63,T_BTN,A_PROFILE,4), wd(1003,604,223,65,T_BTN,A_SKIN,4), wd(1115,15,214,64,T_BTN,0,4)};
    private static final Wd[] PLAY_W = {
        wd(0,0,64,62,T_BTN,A_BACK,0), wd(1169,0,175,62,T_BTN,0,0),
        wd(31,81,426,61,T_PTAB,0,0), wd(461,81,421,61,T_PTAB,1,0), wd(886,81,428,61,T_PTAB,2,0),
        wd(30,158,66,64,T_BTN,0,6), wd(555,159,355,63,T_BTN,A_NEW,6), wd(936,159,358,62,T_BTN,0,6)};
    private static final Wd[] CREATE_W = {
        wd(1135,0,209,65,T_BTN,0,0), wd(481,124,832,71,T_FIELD,0,0),
        wd(25,338,392,63,T_BTN,A_CREATE,6), wd(25,411,392,63,T_BTN,A_REALMS,7),
        wd(0,489,441,68,T_SIDE,0,0), wd(0,557,441,68,T_SIDE,1,0), wd(0,625,441,68,T_SIDE,2,0), wd(0,693,441,63,T_SIDE,3,0),
        wd(482,274,415,82,T_SEG_MODE,0,0), wd(897,274,415,82,T_SEG_MODE,1,0),
        wd(482,492,207,82,T_SEG_DIFF,0,0), wd(689,492,208,82,T_SEG_DIFF,1,0), wd(897,492,207,82,T_SEG_DIFF,2,0), wd(1104,492,208,82,T_SEG_DIFF,3,0),
        wd(449,72,895,114,T_TOGGLE,0,0), wd(449,186,895,114,T_TOGGLE,1,0), wd(449,300,895,114,T_TOGGLE,2,0),
        wd(449,414,895,114,T_TOGGLE,3,0), wd(449,528,895,114,T_TOGGLE,4,0), wd(449,642,895,114,T_TOGGLE,5,0)};
    private static final Wd[] SKIN_W = {
        wd(0,0,62,56,T_BTN,A_BACK,0), wd(0,57,83,73,T_STAB,-1,0),
        wd(0,131,83,64,T_STAB,0,0), wd(0,195,83,62,T_STAB,1,0), wd(0,257,83,62,T_STAB,2,0), wd(0,319,83,63,T_STAB,3,0),
        wd(548,215,59,59,T_SKIN,0,4), wd(821,215,59,59,T_SKIN,1,4), wd(916,139,121,240,T_SKIN,2,0),
        wd(450,462,367,59,T_SKIN,3,4), wd(821,462,75,59,T_SKIN,4,4), wd(908,462,72,59,T_SKIN,5,4)};
    private static final Wd[] PROF_W = {
        wd(0,0,64,62,T_BTN,A_BACK,0), wd(1169,0,175,62,T_BTN,0,0),
        wd(467,84,419,57,T_PROFTAB,0,0), wd(893,84,422,57,T_PROFTAB,1,0),
        wd(51,417,299,57,T_BTN,A_SKIN,5), wd(366,417,63,57,T_BTN,0,5),
        wd(467,159,849,97,T_STAT,0,0), wd(467,257,849,96,T_STAT,1,0), wd(467,354,849,97,T_STAT,2,0), wd(467,452,849,97,T_STAT,3,0)};
    private static final Wd[] SET_W = {
        wd(0,0,64,62,T_BTN,A_BACK,0), wd(14,77,413,57,T_SEARCH,0,0),
        wd(0,140,428,51,T_NAV,0,0), wd(0,238,428,53,T_NAV,1,0), wd(0,338,428,52,T_NAV,2,0), wd(0,390,428,53,T_NAV,3,0),
        wd(0,443,428,52,T_NAV,4,0), wd(0,495,428,54,T_NAV,5,0), wd(0,549,428,52,T_NAV,6,0), wd(0,601,428,53,T_NAV,7,0),
        wd(0,654,428,52,T_NAV,8,0), wd(0,706,428,50,T_NAV,9,0),
        wd(482,337,207,82,T_NARR,0,0), wd(689,337,208,82,T_NARR,1,0), wd(897,337,207,82,T_NARR,2,0), wd(1104,337,208,82,T_NARR,3,0),
        wd(449,445,880,90,T_SW,0,0), wd(449,634,880,88,T_SW,1,0),
        wd(449,186,880,114,T_SW,10,0), wd(449,300,880,114,T_SW,11,0), wd(449,414,880,114,T_SW,12,0), wd(449,528,880,114,T_SW,13,0)};

    private static final int[] ROWS = {6, 5, 6}, NROWS = {0, 4, 4, 4, 4, 4, 3, 3, 4, 0};

    private int screen = MENU;
    private final Deque<Integer> history = new ArrayDeque<>();
    private int ptab, mode, diff = 2, side, cat, narr, lang, profTab = 1;
    private boolean hotkey = true, captions, dimmed;
    private int mx = -1, my = -1, dragx = -1;
    private int hover = -1, down = -1, keydown = -1, focus = -1;
    private String name = "My World", query = "";
    private final int[][] stog = {{0,0,0,0},{1,0,0,1},{1,1,0,0},{1,1,0,0},{0,1,1,0},{1,1,1,0},{0,0,0,0},{0,0,0,0},{0,0,0,0},{0,0,0,0}};
    private final int[][] tog = {{0,0,0,1,1,0},{1,1,0,1,1,0},{0,0,0,1,1,0}};
    private final SkinRoom skin = new SkinRoom();
    private final Market market = new Market();
    private final boolean[][] holes = new boolean[7][];
    private final int[][] assetPx = new int[7][];
    private final int[][] assetSize = new int[7][2];
    private final int[] out = new int[W * H];
    private Action pending;
    private List<World> worlds = List.of();
    private List<Server> servers = List.of();
    private String player = "", selected = "";
    private long[] stats = new long[4];
    private int page;
    private Options options;

    public void setBackground(int i, int[] argb) {
        img[i] = new int[W * H];
        for (int p = 0; p < W * H; p++) img[i][p] = argb[p] & 0xffffff;
        holes[i] = blackAreas(img[i]);
        keepControls(i);
    }
    public void setAsset(int i, int[] argb, int w, int h) {
        assetPx[i] = argb.clone();
        assetSize[i] = new int[]{w, h};
    }

    /** Button outlines are nearly black too: keep them solid. */
    private void keepControls(int s) {
        Wd[] list = switch (s) {
            case MENU -> MENU_W;
            case PLAY -> PLAY_W;
            case CREATE -> CREATE_W;
            case SKIN -> SKIN_W;
            case PROFILE -> PROF_W;
            default -> new Wd[0];
        };
        for (Wd w : list) if (w.type == T_BTN || (w.type == T_SKIN && w.arg != 2)) keep(s, Math.max(0, w.x - 2), Math.max(0, w.y - 2), w.w + 4, w.h + 4);
        if (s == SKIN) { keep(s, 449, 418, 447, 45); keep(s, 0, 57, 85, H - 57); }
    }
    private void keep(int s, int x, int y, int w, int h) {
        for (int j = y; j < Math.min(y + h, H); j++) for (int i = x; i < Math.min(x + w, W); i++) holes[s][j * W + i] = false;
    }
    /** Large connected near-black areas of a background: these become transparent. */
    private static boolean[] blackAreas(int[] px) {
        boolean[] dark = new boolean[W * H], seen = new boolean[W * H], hole = new boolean[W * H];
        for (int i = 0; i < W * H; i++) dark[i] = Math.max(px[i] >> 16 & 255, Math.max(px[i] >> 8 & 255, px[i] & 255)) <= 17;
        int[] q = new int[W * H];
        for (int s = 0; s < W * H; s++) {
            if (!dark[s] || seen[s]) continue;
            int head = 0, tail = 0;
            q[tail++] = s; seen[s] = true;
            while (head < tail) {
                int p = q[head++], x = p % W;
                int[] next = {x > 0 ? p - 1 : -1, x < W - 1 ? p + 1 : -1, p - W, p + W};
                for (int n : next) if (n >= 0 && n < W * H && dark[n] && !seen[n]) { seen[n] = true; q[tail++] = n; }
            }
            if (tail > 2000) for (int i = 0; i < tail; i++) hole[q[i]] = true;
        }
        return hole;
    }
    private boolean clear(int i) { return cv[i] == 0 || (holes[screen][i] && cv[i] == img[screen][i]); }

    public void setData(List<World> w, List<Server> s, String playerName, long[] totals) {
        worlds = w; servers = s; player = playerName; stats = totals;
        page = Math.min(page, Math.max(0, (worlds.size() - 1) / 3));
        hover = down = keydown = focus = -1;
    }
    public void setOptions(Options o) { options = o; }
    /** World folder or server address that was clicked. */
    public String selected() { return selected; }
    public NewWorld newWorld() {
        return new NewWorld(name.isBlank() ? "My World" : name, mode == 1, diff, tog[0][1] == 1, tog[0][3] == 1, tog[0][4] == 1,
            tog[2][0] == 1, tog[2][1] == 1, tog[2][2] == 1, tog[2][3] == 1, tog[2][4] == 1, tog[2][5] == 1);
    }

    // settings rows that are connected to real options
    private static final String[][] OPTION_ID = {{}, {"autojump", "invertmouse"}, {}, {null, "chatcolors"}, {"fullscreen", null, null, "viewbob"},
        {"music", null, "ambient"}};
    private static String optionId(int c, int i) { return c < OPTION_ID.length && i < OPTION_ID[c].length ? OPTION_ID[c][i] : null; }
    private int read(String id, int fallback) {
        int v = options == null || id == null ? -1 : options.get(id);
        return v < 0 ? fallback : v;
    }
    private void write(String id, int v) { if (options != null && id != null) options.set(id, v); }
    private void loadOptions() {
        for (int c = 1; c < OPTION_ID.length; c++)
            for (int i = 0; i < OPTION_ID[c].length; i++) stog[c][i] = read(OPTION_ID[c][i], stog[c][i]);
        narr = read("narrator", narr);
        hotkey = read("hotkey", hotkey ? 1 : 0) == 1;
        captions = read("subtitles", captions ? 1 : 0) == 1;
        lang = read("language", lang);
    }

    public boolean onMainMenu() { return screen == MENU; }
    public Action takeAction() { Action a = pending; pending = null; return a; }
    /** Changes whenever the picture may have changed because of the mouse. */
    public int mouseState() { return Arrays.hashCode(new int[]{screen, hover, down, Float.floatToIntBits(skin.yaw)}); }

    private Wd[] widgets() {
        return switch (screen) {
            case MARKET -> market.widgets().toArray(Wd[]::new);
            case MENU -> MENU_W;
            case PLAY -> playWidgets();
            case SET -> SET_W;
            case SKIN -> SKIN_W;
            case PROFILE -> PROF_W;
            default -> CREATE_W;
        };
    }
    private Wd[] playWidgets() {
        List<Wd> list = new ArrayList<>(Arrays.asList(PLAY_W));
        if (ptab == 0) for (int i = page * 3; i < Math.min(page * 3 + 3, worlds.size()); i++)
            list.add(wd(32 + (i % 3) * 440, 239, 401, 317, T_CARD, i, 0));
        if (ptab == 2) for (int i = 0; i < Math.min(6, servers.size()); i++)
            list.add(wd(232, 170 + i * 92, 880, 80, T_SERVER, i, 6));
        return list.toArray(Wd[]::new);
    }
    private String cut(String s, int max) {
        while (!s.isEmpty() && textW(s) > max) s = s.substring(0, s.length() - 1);
        return s;
    }
    private static String printable(String s) {
        StringBuilder b = new StringBuilder();
        for (char c : java.text.Normalizer.normalize(s.replace('ł', 'l').replace('Ł', 'L'), java.text.Normalizer.Form.NFD).toCharArray())
            if (c == ' ' || glyph(c) != null) b.append(c);
        return b.toString();
    }
    private void drawPlay() {
        fill(0, 146, W, H - 146, 0);
        if (ptab == 0) {
            copyRect(PLAY, 30, 158, 66, 64);
            copyRect(PLAY, 555, 159, 355, 63);
            copyRect(PLAY, 936, 159, 358, 62);
        }
        drawPlayTabs();
        for (Wd w : playWidgets()) {
            if (w.type == T_CARD) {
                World world = worlds.get(w.arg);
                fill(w.x, w.y, w.w, w.h, 0x1a1a1c);
                fill(w.x + 2, w.y + 2, w.w - 4, w.h - 4, 0x48494a);
                fill(w.x + 2, w.y + 2, w.w - 4, 214, 0);
                fill(w.x + 2, w.y + 180, textW(world.mode) + 20, 36, 0x2f3132);
                text(w.x + 12, w.y + 190, world.mode, 0xf4f6f6);
                text(w.x + 14, w.y + 238, cut(printable(world.name), w.w - 28), 0xf4f6f6);
                text(w.x + 14, w.y + 272, world.date, 0xc4c6c8);
            } else if (w.type == T_SERVER) {
                Server s = servers.get(w.arg);
                fill(w.x, w.y, w.w, w.h, 0x1a1a1c);
                fill(w.x + 2, w.y + 2, w.w - 4, w.h - 10, 0x48494a);
                text(w.x + 20, w.y + 16, cut(printable(s.name), w.w - 40), 0xf4f6f6);
                text(w.x + 20, w.y + 44, cut(printable(s.ip), w.w - 40), 0xc4c6c8);
            }
        }
        if (ptab == 0 && worlds.isEmpty()) panoText(672, 380, "No worlds yet. Press Create new world.");
        if (ptab == 0 && worlds.size() > 3) panoText(672, 590, "Scroll for more: " + (page + 1) + "/" + ((worlds.size() + 2) / 3));
        if (ptab == 1) panoText(672, 400, "Host a world to play with friends.");
        if (ptab == 2 && servers.isEmpty()) panoText(672, 400, "No servers added yet.");
    }
    private boolean visible(Wd w) {
        if (w.type == T_STAT) return profTab == 1;
        if (screen == SKIN && w.type == T_SKIN) return skin.visible(w.arg);
        if (screen == SET) {
            if (w.type == T_NARR) return cat == 0;
            if (w.type == T_SW) return w.arg < 10 ? cat == 0 : cat != 0 && w.arg - 10 < NROWS[cat];
        }
        if (screen == PLAY && ptab != 0) return !(w.type == T_BTN && w.y > 150);
        if (screen == CREATE) {
            if (w.type == T_TOGGLE) return side != 0 && w.arg < ROWS[side - 1];
            if (w.type == T_FIELD || w.type == T_SEG_MODE || w.type == T_SEG_DIFF) return side == 0;
        }
        return true;
    }

    /* ---------- drawing ---------- */
    private void copyRect(int s, int x0, int y0, int w, int h) {
        for (int y = y0; y < y0 + h; y++) System.arraycopy(img[s], y * W + x0, cv, y * W + x0, w);
    }
    private void drawPlayTabs() {
        int[] lx = {180, 640, 1040};
        fill(48, 80, 1248, 66, 0);
        for (int i = 0; i < 3; i++) {
            Wd w = PLAY_W[2 + i];
            boolean sel = ptab == i;
            int y = sel ? 87 : 81;
            fill(w.x, y, w.w, 56, 0x181a1a);
            fill(w.x + 2, y + 2, w.w - 4, 52, sel ? 0x525454 : 0x6a6c6b);
            fill(w.x + 5, y + 5, w.w - 10, 46, sel ? 0x2f3132 : 0x48494a);
            if (i == 0) {
                String t = "Worlds (" + worlds.size() + ")";
                text(w.x + w.w / 2 - textW(t) / 2, sel ? 104 : 97, t, 0xf4f6f6);
            } else label(PLAY, lx[i], 95, 120, 24, lx[i], sel ? 102 : 95, 0xf4f6f6);
            if (sel) fill(w.x + w.w / 2 - 34, 139, 68, 4, 0xffffff);
        }
        for (int s = 0; s < 2; s++) copyRect(PLAY, s == 1 ? 1297 : 16, 95, 32, 35);
    }
    private void drawSeg(int s, Wd w, boolean sel, int lx, int ly) {
        fill(w.x, w.y, w.w, w.h, 0x48494a);
        if (sel) {
            int y = w.y + 5, h = w.h - 5;
            fill(w.x, y, w.w, h, 0x10200c);
            fill(w.x + 2, y + 2, w.w - 4, h - 4, 0x5ea04a);
            fill(w.x + 5, y + 5, w.w - 10, h - 9, 0x3c8526);
            fill(w.x + w.w / 2 - 35, w.y + w.h - 5, 70, 4, 0xffffff);
        } else {
            fill(w.x, w.y, w.w, w.h, 0x1a1a1c);
            fill(w.x + 2, w.y + 2, w.w - 4, w.h - 4, 0xeef0f2);
            fill(w.x + 5, w.y + 5, w.w - 8, w.h - 12, 0xd0d1d4);
            fill(w.x + 2, w.y + w.h - 8, w.w - 4, 6, 0x58585a);
        }
        int cy = w.y + (sel ? 43 : 38);
        label(s, lx - 70, ly - 13, 140, 27, w.x + w.w / 2 - 70, cy - 13, sel ? 0xffffff : 0x2b2b2d);
    }
    private void drawSwitch(int x, int y, boolean on, boolean pressed) {
        int tx = on ? x : x + 39, k = on ? x + 39 : x, d = pressed ? 2 : 0;
        fill(tx, y + 5, 39, 36, 0x1a1a1c);
        fill(tx + 2, y + 7, 35, 32, on ? 0x5ea04a : 0xa9abae);
        fill(tx + 5, y + 10, 32, 29, on ? 0x3c8526 : 0x8c8d90);
        if (on) fill(x + 17, y + 15, 4, 17, 0xffffff);
        else { fill(x + 51, y + 15, 15, 18, 0x202022); fill(x + 55, y + 19, 7, 10, 0x8c8d90); }
        fill(k, y + d, 39, 41 - d, 0x1a1a1c);
        fill(k + 2, y + 2 + d, 35, 37 - d, 0xeef0f2);
        fill(k + 5, y + 5 + d, 32, 29 - d, pressed ? 0xb4b5b8 : 0xd0d1d4);
        if (!pressed) fill(k + 2, y + 34, 35, 5, 0x58585a);
    }

    private static final String[][][] OPTS = {
        {{"Starting map", "Start with a map in your inventory."}, {"Bonus chest", "A chest with useful items appears near the start."},
         {"Show coordinates", "Shows your position on the screen."}, {"Fire spreads", "Fire can move to nearby blocks."},
         {"TNT explodes", "TNT can be lit and can destroy blocks."}, {"Show days played", "Shows how many days this world has lasted."}},
        {{"Multiplayer game", "Other players can join this world."}, {"Visible to LAN players", "Players on the same network can find the world."},
         {"Friends only", "Only your friends can join."}, {"Friendly fire", "Players can hurt each other."},
         {"Show player names", "Names are shown above players."}},
        {{"Activate cheats", "Lets you use commands in this world."}, {"Always day", "The sun never sets."},
         {"Keep inventory", "You keep your items after you die."}, {"Mob spawning", "Creatures can appear in the world."},
         {"Weather cycle", "Rain and storms can happen."}, {"Instant respawn", "You come back right away after you die."}}};

    private Wd hovered() {
        Wd[] w = widgets();
        return hover >= 0 && hover < w.length ? w[hover] : null;
    }
    private void drawOptions() {
        int t = side - 1;
        fill(449, 72, W - 449, H - 72, 0x48494a);
        Wd h = hovered();
        for (int i = 0; i < ROWS[t]; i++) {
            int y = 72 + i * 114;
            boolean hot = h != null && h.type == T_TOGGLE && h.arg == i;
            if (hot) fill(449, y, W - 449, 106, down == hover ? 0x434445 : 0x525455);
            text(482, y + 30, OPTS[t][i][0], 0xf4f6f6);
            text(482, y + 60, OPTS[t][i][1], 0xc4c6c8);
            drawSwitch(1232, y + 32, tog[t][i] == 1, down == hover && hot);
            for (int dy = 0; dy < 9; dy++)
                for (int x = 449; x < W; x++) cv[Math.min(y + 106 + dy, H - 1) * W + x] = src(CREATE, x, 214 + dy);
        }
    }
    private void drawCreate() {
        int[] mlx = {689, 1103}, mly = {317, 312}, dlx = {585, 792, 999, 1207}, dly = {530, 530, 535, 530};
        String[] md = {"Explore a mysterious world where you build, collect, craft, and fight monsters.", "Build freely with unlimited resources."};
        String[] dd = {"No hostile mobs spawn. Health and hunger stay safe.", "Hostile mobs spawn and deal less damage.",
            "Hostile mobs spawn and deal standard damage. Hunger bar depletes and drains health down to half a heart.",
            "Hostile mobs spawn and deal more damage."};
        if (side != 0) {
            int[] ly = {522, 590, 658, 726}, lw = {130, 130, 150, 110};
            for (int i = 0; i < 4; i++) {
                Wd w = CREATE_W[4 + i];
                boolean sel = side == i;
                for (int dy = 0; dy < w.h; dy++) fill(0, w.y + dy, 441, 1, src(CREATE, 330, (sel ? 489 : 557) + Math.min(dy, 66)));
                label(CREATE, 66, ly[i] - 13, lw[i] + 30, 26, 66, ly[i] - 13, 0xf0f2f2);
            }
            drawOptions();
            return;
        }
        if (mode != 0) {
            for (int i = 0; i < 2; i++) drawSeg(CREATE, CREATE_W[8 + i], mode == i, mlx[i], mly[i]);
            fill(470, 362, 860, 62, 0x48494a);
            wrap(482, 370, 780, md[mode], 0xc4c6c8);
        }
        if (diff != 2) {
            for (int i = 0; i < 4; i++) drawSeg(CREATE, CREATE_W[10 + i], diff == i, dlx[i], dly[i]);
            fill(470, 580, 860, 62, 0x48494a);
            wrap(482, 588, 800, dd[diff], 0xc4c6c8);
        }
        if (!name.equals("My World") || focus == 1) {
            fill(484, 128, 826, 62, 0x313233);
            int x = text(501, 151, name, 0xf4f6f6);
            if (focus == 1) fill(x + 2, 149, 3, 20, 0xffffff);
        }
    }

    private static final String[] CNAME = {"ACCESSIBILITY", "KEYBOARD & MOUSE", "GENERAL", "CHAT", "VIDEO", "AUDIO", "GLOBAL RESOURCES", "LANGUAGE", "MORE OPTIONS", "MODS"};
    private static final String[] CDESC = {"", "Change how you control the game", "Change general game options", "Change how chat looks",
        "Change how the game looks", "Change what you hear", "Manage resource packs", "Choose the language", "Other options", "No mods installed"};
    private static final String[][] SOPT = {{},
        {"Auto Jump", "Invert Mouse", "Raw Mouse Input", "Show Key Hints"}, {"Show Coordinates", "Autosave", "Hide Online Status", "Allow Mobile Data"},
        {"Show Chat", "Colored Names", "Mentions Only", "Hide Chat in Menus"}, {"Fullscreen", "Smooth Lighting", "Fancy Graphics", "View Bobbing"},
        {"Music", "Sound Effects", "Ambient Sounds", "Mute in Background"}, {"Default Textures", "Extra Sounds", "High Contrast Text"},
        {"English", "Polski", "Deutsch"}, {"Show Tooltips", "Splash Text", "Developer Options", "Telemetry"}, {}};

    private void drawSettings() {
        int[] ny = {164, 264, 364, 417, 469, 522, 575, 627, 680, 732};
        boolean searching = focus >= 0 && SET_W[focus].type == T_SEARCH;
        Wd h = hovered();
        if (cat != 0) {
            for (int i = 0; i < 10; i++) {
                Wd w = SET_W[2 + i];
                boolean sel = cat == i;
                for (int dy = 0; dy < w.h; dy++) fill(0, w.y + dy, 428, 1, src(SET, 370, (sel ? 140 : 338) + Math.min(dy, 49)));
                label(SET, 60, ny[i] - 14, 260, 28, 60, ny[i] - 14, 0xf0f2f2);
            }
            fill(449, 72, 880, H - 72, 0x48494a);
            text(482, 90, CNAME[cat], 0xf4f6f6);
            text(482, 124, CDESC[cat], 0xa6a8aa);
            for (int dy = 0; dy < 9; dy++) for (int x = 449; x < 1329; x++) cv[(177 + dy) * W + x] = src(SET, x, 151 + dy);
            for (int i = 0; i < NROWS[cat]; i++) {
                int y = 186 + i * 114;
                boolean on = cat == 7 ? lang == i : stog[cat][i] == 1;
                boolean hot = h != null && h.type == T_SW && h.arg == 10 + i;
                if (hot) fill(449, y, 880, 105, down == hover ? 0x434445 : 0x525455);
                text(482, y + 45, SOPT[cat][i], 0xf4f6f6);
                drawSwitch(1232, y + 32, on, hot && down == hover);
                for (int dy = 0; dy < 9; dy++) for (int x = 449; x < 1329; x++) cv[(y + 105 + dy) * W + x] = src(SET, x, 151 + dy);
            }
        } else {
            int[] lx = {585, 792, 1000, 1207}, ly = {380, 375, 375, 375};
            if (narr != 0) for (int i = 0; i < 4; i++) drawSeg(SET, SET_W[12 + i], narr == i, lx[i], ly[i]);
            boolean hk = h != null && down == hover && h.type == T_SW && h.arg == 0;
            boolean cc = h != null && down == hover && h.type == T_SW && h.arg == 1;
            if (!hotkey || hk) { fill(1230, 476, 82, 44, src(SET, 1200, 490)); drawSwitch(1232, 478, hotkey, hk); }
            if (captions || cc) { fill(1230, 664, 82, 44, src(SET, 1200, 678)); drawSwitch(1232, 665, captions, cc); }
        }
        if (!query.isEmpty() || searching) {
            fill(20, 83, 358, 45, src(SET, 370, 105));
            int x = text(34, 97, query, 0xf4f6f6);
            if (searching) fill(x + 2, 95, 3, 20, 0xffffff);
        }
    }

    private void drawAsset(int i) {
        int[] at = ASSET_AT[i];
        if (assetPx[i] == null) return;
        int w = assetSize[i][0], h = assetSize[i][1];
        for (int y = 0; y < at[3]; y++) for (int x = 0; x < at[2]; x++) {
            int c = assetPx[i][(y * h / at[3]) * w + x * w / at[2]] & 0xffffff;
            if (c != 0xff00ff) cv[(at[1] + y) * W + at[0] + x] = c;
        }
    }
    private void drawProfile() {
        if (profTab == 0) {
            int[] tx = {467, 893}, tw = {419, 422}, lx = {675, 1102}, ly = {110, 115};
            fill(460, 78, 862, 70, 0);
            for (int i = 0; i < 2; i++) {
                boolean sel = profTab == i;
                int y = sel ? 89 : 84;
                fill(tx[i], y, tw[i], 54, 0x181a1a);
                fill(tx[i] + 2, y + 2, tw[i] - 4, 50, sel ? 0x525454 : 0x6a6c6b);
                fill(tx[i] + 5, y + 5, tw[i] - 10, 44, sel ? 0x2f3132 : 0x48494a);
                label(PROFILE, lx[i] - 70, ly[i] - 13, 140, 26, lx[i] - 70, (sel ? 115 : 110) - 13, 0xf4f6f6);
                if (sel) fill(tx[i] + tw[i] / 2 - 34, 140, 68, 4, 0xffffff);
            }
            copyRect(PROFILE, 452, 99, 29, 29);
            copyRect(PROFILE, 1303, 99, 29, 29);
            fill(467, 159, 849, 391, 0x303133);
            text(891 - textW("No overview yet.") / 2, 345, "No overview yet.", 0xc4c6c8);
        }
        text(140, 350, cut(printable(player), 310), 0xf4f6f6);
        if (profTab == 1) {
            long minutes = stats[0] / 1200, metres = stats[3] / 100;
            String[] v = {minutes < 60 ? minutes + " m" : minutes / 60 + " h " + minutes % 60 + " m", "" + stats[1], "" + stats[2], metres + " m"};
            int[] y = {210, 308, 406, 503};
            for (int i = 0; i < 4; i++) {
                fill(518, y[i] - 4, 300, 26, src(PROFILE, 900, y[i] + 6));
                text(521, y[i], v[i], 0xc4c6c8);
            }
        }
        for (int i = 0; i < 7; i++) if (profTab == 1 || i < 1 || i > 4) drawAsset(i);
    }

    private void pressEffect(Wd w) {
        int L = w.lip, x = w.x, y = w.y, wdt = w.w, h = w.h;
        int[] t = new int[wdt * h];
        boolean[] e = new boolean[wdt * h];
        for (int j = 0; j < h; j++) for (int i = 0; i < wdt; i++) {
            t[j * wdt + i] = cv[(y + j) * W + x + i];
            e[j * wdt + i] = clear((y + j) * W + x + i);
        }
        int around = y > 2 ? cv[(y - 2) * W + x + wdt / 2] : t[0];
        for (int j = 0; j < h; j++) for (int i = 0; i < wdt; i++) {
            if (e[j * wdt + i]) continue;
            int c;
            if (L == 0) c = mix(t[(j < 2 ? j : j - 2) * wdt + i], 0, 45);
            else if (j < 2) c = around;
            else if (j >= h - 2) c = 0x141416;
            else c = mix(t[Math.min(j - 2, h - L - 4) * wdt + i], 0, 45);
            cv[(y + j) * W + x + i] = c;
        }
    }
    private void hoverEffect(Wd w) {
        for (int j = w.y + 2; j < w.y + w.h - 2 - w.lip; j++)
            for (int i = w.x + 2; i < w.x + w.w - 2; i++) if (!clear(j * W + i)) cv[j * W + i] = mix(cv[j * W + i], 0xffffff, 26);
        int y = w.y + (w.type == T_SIDE || w.type == T_NAV || w.type == T_STAB ? 0 : 2);
        frame(w.x + 2, y, w.w - 4, w.h - 4 - w.lip, 2, 0xf4f6f6);
    }

    private static boolean isText(int type) { return type == T_FIELD || type == T_SEARCH || type == T_MSEARCH; }

    /** Returns the 1344x756 picture as ARGB; black background pixels are transparent. */
    public int[] render() {
        System.arraycopy(img[screen], 0, cv, 0, W * H);
        dimmed = false;
        if (screen == PLAY) drawPlay();
        if (screen == CREATE) drawCreate();
        if (screen == SET) drawSettings();
        if (screen == SKIN) skin.draw(this);
        if (screen == PROFILE) drawProfile();
        if (screen == MARKET) dimmed = market.draw(this, hovered(), typing());
        Wd[] w = widgets();
        int pressed = keydown >= 0 ? keydown : (down >= 0 && down == hover ? down : -1);
        if (pressed >= 0 && pressed < w.length) {
            int t = w[pressed].type;
            if (isText(t)) hoverEffect(w[pressed]);
            else if (t != T_TOGGLE && t != T_SW) pressEffect(w[pressed]);
        } else if (hover >= 0 && hover < w.length && visible(w[hover]) && w[hover].type != T_TOGGLE && w[hover].type != T_SW) hoverEffect(w[hover]);
        if (focus >= 0 && focus < w.length && visible(w[focus])) {
            Wd f = w[focus];
            int x = Math.max(f.x - 3, 0), y = Math.max(f.y - 3, 0);
            int fw = Math.min(f.x + f.w + 3, W) - x, fh = Math.min(f.y + f.h + 3, H) - y;
            frame(x, y, fw, fh, 3, 0xffffff);
        }
        for (int i = 0; i < W * H; i++) out[i] = clear(i) ? (dimmed && i >= 60 * W ? 170 << 24 : 0) : 0xff000000 | cv[i];
        return out;
    }

    /* ---------- input ---------- */
    private int hit(int x, int y) {
        Wd[] w = widgets();
        for (int i = 0; i < w.length; i++)
            if (visible(w[i]) && x >= w[i].x && x < w[i].x + w[i].w && y >= w[i].y && y < w[i].y + w[i].h) return i;
        return -1;
    }
    private void enter(int s) { screen = s; hover = down = keydown = focus = dragx = -1; }
    private void go(int s) { history.push(screen); enter(s); }
    private void back() { if (!history.isEmpty()) enter(history.pop()); }

    private void activate(int i) {
        Wd[] all = widgets();
        if (i < 0 || i >= all.length) return;
        Wd w = all[i];
        if (screen == MARKET) {
            if (w.type == T_MKT) { focus = -1; if (market.action(w.arg >> 8, w.arg & 255)) back(); }
            return;
        }
        switch (w.type) {
            case T_BTN -> {
                switch (w.arg) {
                    case A_PLAY -> { ptab = 0; page = 0; go(PLAY); }
                    case A_BACK -> back();
                    case A_MARKET -> { market.reset(); go(MARKET); }
                    case A_PROFILE -> { profTab = 1; go(PROFILE); }
                    case A_SKIN -> { skin.open(); go(SKIN); }
                    case A_SET -> { cat = 0; query = ""; loadOptions(); go(SET); }
                    case A_NEW -> {
                        side = 0; mode = 0; diff = 2; name = "My World";
                        int[][] start = {{0,0,0,1,1,0},{1,1,0,1,1,0},{0,0,0,1,1,0}};
                        for (int t = 0; t < 3; t++) tog[t] = start[t];
                        go(CREATE);
                    }
                    case A_REALMS -> pending = Action.REALMS;
                    case A_CREATE -> pending = Action.CREATE_WORLD;
                    default -> { }
                }
            }
            case T_PTAB -> ptab = w.arg;
            case T_SEG_MODE -> mode = w.arg;
            case T_SEG_DIFF -> diff = w.arg;
            case T_SIDE -> side = w.arg;
            case T_CARD -> { selected = worlds.get(w.arg).id; pending = Action.LOAD_WORLD; }
            case T_SERVER -> { selected = servers.get(w.arg).ip; pending = Action.JOIN_SERVER; }
            case T_NAV -> cat = w.arg;
            case T_PROFTAB -> profTab = w.arg;
            case T_STAB -> { if (w.arg >= 0) skin.stab = w.arg; }
            case T_SKIN -> skin.action(w.arg);
            case T_NARR -> { narr = w.arg; write("narrator", narr); }
            case T_SW -> {
                if (w.arg == 0) { hotkey = !hotkey; write("hotkey", hotkey ? 1 : 0); }
                else if (w.arg == 1) { captions = !captions; write("subtitles", captions ? 1 : 0); }
                else if (cat == 7) { lang = w.arg - 10; write("language", lang); }
                else { stog[cat][w.arg - 10] ^= 1; write(optionId(cat, w.arg - 10), stog[cat][w.arg - 10]); }
            }
            case T_TOGGLE -> tog[side - 1][w.arg] ^= 1;
            default -> { }
        }
    }

    public void move(int x, int y) {
        mx = x; my = y;
        if (dragx >= 0 && x != dragx) { skin.yaw += (x - dragx) * 0.012f; dragx = x; skin.turned = true; }
        hover = hit(x, y);
    }
    public void press(int x, int y) {
        hover = down = hit(x, y);
        keydown = -1;
        if (screen == SKIN && down < 0 && x > 620 && x < 805 && y > 125 && y < 412 && skin.canDrag()) dragx = x;
        Wd[] w = widgets();
        focus = down >= 0 && isText(w[down].type) ? down : -1;
    }
    public void release(int x, int y) {
        int d = down;
        down = -1; dragx = -1; hover = hit(x, y);
        if (d >= 0 && d == hover) { activate(d); hover = hit(x, y); }
    }
    public boolean typing() {
        Wd[] w = widgets();
        return focus >= 0 && focus < w.length && isText(w[focus].type);
    }
    public void wheel(int d) {
        if (screen == PLAY && ptab == 0) page = Math.max(0, Math.min(page - d, (worlds.size() - 1) / 3));
        else if (screen != MARKET || !market.wheel(d, my)) return;
        focus = -1;
        hover = hit(mx, my);
    }
    private void step(int d) {
        Wd[] w = widgets();
        int n = w.length, f = focus;
        for (int k = 0; k < n; k++) {
            f = f < 0 ? (d > 0 ? 0 : n - 1) : (f + d + n) % n;
            if (visible(w[f])) { focus = f; return; }
        }
    }
    public void key(Key k) {
        Wd[] w = widgets();
        if (k != Key.ACT) keydown = -1;
        switch (k) {
            case TAB, RIGHT, DOWN -> step(1);
            case BACKTAB, LEFT, UP -> step(-1);
            case ACT -> { if (focus >= 0 && focus < w.length && visible(w[focus])) keydown = focus; }
            case ESC -> {
                if (screen == MARKET && (market.mdetail >= 0 || market.mflyout)) { market.mdetail = -1; market.mflyout = false; focus = -1; }
                else back();
            }
            case PREV, NEXT -> {
                if (screen == PROFILE) { profTab ^= 1; focus = -1; }
                if (screen == PLAY) { ptab = (ptab + (k == Key.PREV ? 2 : 1)) % 3; focus = -1; }
            }
            case BKSP -> {
                if (!typing()) return;
                if (screen == SET) query = chop(query);
                else if (screen == MARKET) { market.search = chop(market.search); market.mrow = 0; }
                else name = chop(name);
            }
        }
    }
    private static String chop(String s) { return s.isEmpty() ? s : s.substring(0, s.length() - 1); }
    public void keyUp(Key k) {
        if (k == Key.ACT && keydown >= 0) { int i = keydown; keydown = -1; activate(i); }
    }
    public void type(int c) {
        if (!typing() || c < 32 || c > 126 || (c != ' ' && glyph((char) c) == null)) return;
        String ch = String.valueOf((char) c);
        if (screen == SET) {
            if (query.length() < 22 && textW(query + ch) <= 320) query += ch;
        } else if (screen == MARKET) {
            if (market.search.length() < 22 && ftextW(market.search + ch, 2.67f) <= 205) market.search += ch;
            market.typed();
        } else if (name.length() < 30 && textW(name + ch) <= 780) name += ch;
    }
}
