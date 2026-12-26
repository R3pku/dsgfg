package pl.menu;

import com.mojang.blaze3d.platform.InputConstants;
import com.mojang.blaze3d.platform.NativeImage;
import com.mojang.realmsclient.RealmsMainScreen;
import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.nio.file.Path;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.ConnectScreen;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.client.multiplayer.resolver.ServerAddress;
import net.minecraft.client.input.CharacterEvent;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

/** Shows the menu over the rotating Minecraft panorama. */
public class MenuScreen extends Screen {
    private static final Identifier TEXTURE = Identifier.fromNamespaceAndPath("menumod", "framebuffer");
    private static final Identifier LOGO = Identifier.withDefaultNamespace("textures/gui/title/minecraft.png");

    // SDL scancodes, which KeyEvent.key() returns since 26.3
    private static final int SDL_RETURN = 40, SDL_ESCAPE = 41, SDL_BACKSPACE = 42, SDL_TAB = 43, SDL_SPACE = 44,
        SDL_LBRACKET = 47, SDL_RBRACKET = 48, SDL_RIGHT = 79, SDL_LEFT = 80, SDL_DOWN = 81, SDL_UP = 82, SDL_KP_ENTER = 88;

    private final Ui ui;
    private DynamicTexture texture;
    private boolean dirty = true, typing;
    private int screenW, screenH, ox, oy, dw, dh;

    public MenuScreen() {
        super(Component.literal("Menu"));
        ui = new Ui();
        for (int i = 0; i < Ui.BACKGROUNDS.length; i++)
            try (NativeImage image = load(Ui.BACKGROUNDS[i])) { ui.setBackground(i, pixels(image)); }
        for (int i = 0; i < Ui.ASSETS.length; i++)
            try (NativeImage image = load(Ui.ASSETS[i])) { ui.setAsset(i, pixels(image), image.getWidth(), image.getHeight()); }
    }

    private static NativeImage load(String name) {
        try (InputStream in = MenuScreen.class.getResourceAsStream("/assets/menumod/ui/" + name + ".png")) {
            if (in == null) throw new IOException("missing " + name);
            return NativeImage.read(in);
        } catch (IOException e) {
            throw new UncheckedIOException(e);
        }
    }
    private static int[] pixels(NativeImage image) {
        int w = image.getWidth(), h = image.getHeight();
        int[] px = new int[w * h];
        for (int y = 0; y < h; y++) for (int x = 0; x < w; x++) px[y * w + x] = image.getPixel(x, y);
        return px;
    }

    @Override
    protected void init() {
        Path saves = minecraft.getLevelSource().getBaseDir();
        ui.setOptions(new GameOptions(minecraft));
        ui.setData(GameFiles.worlds(saves), GameFiles.servers(minecraft.gameDirectory.toPath().resolve("servers.dat")),
            minecraft.getUser().getName(), GameFiles.stats(saves, minecraft.getUser().getProfileId()));
        dirty = true;
    }

    /** Redraws the texture at the real window resolution, only when something changed. */
    private void refresh() {
        int w = minecraft.getWindow().getWidth(), h = minecraft.getWindow().getHeight();
        if (w < 1 || h < 1) return;
        if (w != screenW || h != screenH) {
            screenW = w;
            screenH = h;
            dw = w;
            dh = w * Ui.H / Ui.W;
            if (dh > h) { dh = h; dw = h * Ui.W / Ui.H; }
            dw = Math.max(dw, 1);
            dh = Math.max(dh, 1);
            ox = (w - dw) / 2;
            oy = (h - dh) / 2;
            release();
            dirty = true;
        }
        if (!dirty && texture != null) return;
        if (texture == null) {
            texture = new DynamicTexture(() -> "menumod", new NativeImage(dw, dh, true));
            minecraft.getTextureManager().register(TEXTURE, texture);
        }
        int[] px = Scaler.scale(ui.render(), Ui.W, Ui.H, dw, dh);
        NativeImage image = texture.getPixels();
        for (int y = 0; y < dh; y++) for (int x = 0; x < dw; x++) image.setPixel(x, y, px[y * dw + x]);
        texture.upload();
        dirty = false;
    }

    private void release() {
        if (texture != null) {
            minecraft.getTextureManager().release(TEXTURE);
            texture = null;
        }
    }

    @Override
    public void removed() {
        release();
        setTyping(false);
        super.removed();
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        extractPanorama(graphics, a);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float a) {
        refresh();
        if (texture == null) return;
        float unit = 1f / (float) minecraft.getWindow().getGuiScale();   // one real pixel
        graphics.pose().pushMatrix();
        graphics.pose().scale(unit);
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, ox, oy, 0f, 0f, dw, dh, dw, dh);
        if (ui.onMainMenu()) {
            // the plain "MINECRAFT" logo above Play, without the edition line
            float s = dw / (float) Ui.W * 2.2f;                          // 256x44 -> 563x97 design pixels
            graphics.pose().translate(ox + dw / 2f - 128 * s, oy + 165f * dh / Ui.H);
            graphics.pose().scale(s);
            graphics.blit(RenderPipelines.GUI_TEXTURED, LOGO, 0, 0, 0f, 0f, 256, 44, 256, 64);
        }
        graphics.pose().popMatrix();
    }

    /* ---------- input ---------- */
    private int designX(double x) { return dw == 0 ? -1 : (int) Math.floor((x * screenW / width - ox) * Ui.W / dw); }
    private int designY(double y) { return dh == 0 ? -1 : (int) Math.floor((y * screenH / height - oy) * Ui.H / dh); }

    private void setTyping(boolean now) {
        if (now == typing) return;
        typing = now;
        minecraft.onTextInputFocusChange(this, now);    // SDL only sends characters while this is on
    }

    /** After every click or key: redraw, open vanilla screens. */
    private void changed() {
        dirty = true;
        setTyping(ui.typing());
        Ui.Action action = ui.takeAction();
        if (action == null) return;
        switch (action) {
            case LOAD_WORLD -> minecraft.createWorldOpenFlows().openWorld(ui.selected(), () -> minecraft.gui.setScreen(this));
            case CREATE_WORLD -> WorldMaker.create(minecraft, this, ui.newWorld());
            case JOIN_SERVER -> {
                ServerData data = new ServerData(ui.selected(), ui.selected(), ServerData.Type.OTHER);
                ConnectScreen.startConnecting(this, minecraft, ServerAddress.parseString(ui.selected()), data, false, null);
            }
            case REALMS -> minecraft.gui.setScreen(new RealmsMainScreen(this));
        }
    }

    @Override
    public void mouseMoved(double x, double y) {
        int before = ui.mouseState();
        ui.move(designX(x), designY(y));
        if (ui.mouseState() != before) dirty = true;
    }
    @Override
    public boolean mouseDragged(MouseButtonEvent event, double dragX, double dragY) {
        mouseMoved(event.x(), event.y());
        return true;
    }
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        ui.press(designX(event.x()), designY(event.y()));
        changed();
        return true;
    }
    @Override
    public boolean mouseReleased(MouseButtonEvent event) {
        if (event.button() != InputConstants.MOUSE_BUTTON_LEFT) return false;
        ui.release(designX(event.x()), designY(event.y()));
        changed();
        return true;
    }
    @Override
    public boolean mouseScrolled(double x, double y, double scrollX, double scrollY) {
        if (scrollY == 0) return false;
        ui.wheel(scrollY > 0 ? 1 : -1);
        changed();
        return true;
    }

    private Ui.Key map(KeyEvent event) {
        return switch (event.key()) {
            case SDL_TAB -> event.hasShiftDown() ? Ui.Key.BACKTAB : Ui.Key.TAB;
            case SDL_LEFT -> Ui.Key.LEFT;
            case SDL_RIGHT -> Ui.Key.RIGHT;
            case SDL_UP -> Ui.Key.UP;
            case SDL_DOWN -> Ui.Key.DOWN;
            case SDL_RETURN, SDL_KP_ENTER -> Ui.Key.ACT;
            case SDL_SPACE -> ui.typing() ? null : Ui.Key.ACT;
            case SDL_ESCAPE -> Ui.Key.ESC;
            case SDL_BACKSPACE -> Ui.Key.BKSP;
            case SDL_LBRACKET -> ui.typing() ? null : Ui.Key.PREV;
            case SDL_RBRACKET -> ui.typing() ? null : Ui.Key.NEXT;
            default -> null;
        };
    }
    @Override
    public boolean keyPressed(KeyEvent event) {
        Ui.Key key = map(event);
        if (key == null) return super.keyPressed(event);
        ui.key(key);
        changed();
        return true;
    }
    @Override
    public boolean keyReleased(KeyEvent event) {
        Ui.Key key = map(event);
        if (key == null) return false;
        ui.keyUp(key);
        changed();
        return true;
    }
    @Override
    public boolean charTyped(CharacterEvent event) {
        ui.type(event.codepoint());
        changed();
        return true;
    }

    @Override
    public boolean shouldCloseOnEsc() { return false; }
    @Override
    public boolean isPauseScreen() { return false; }
}
