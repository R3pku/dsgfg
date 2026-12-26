package pl.menu;

import net.minecraft.client.Minecraft;
import net.minecraft.client.NarratorStatus;
import net.minecraft.client.OptionInstance;
import net.minecraft.sounds.SoundSource;

/** Connects the switches on our Settings screen to the real game options. */
final class GameOptions implements Ui.Options {
    private static final String[] LANGUAGES = {"en_us", "pl_pl", "de_de"};
    private final Minecraft client;

    GameOptions(Minecraft client) { this.client = client; }

    private OptionInstance<Boolean> flag(String id) {
        var o = client.options;
        return switch (id) {
            case "autojump" -> o.autoJump();
            case "invertmouse" -> o.invertMouseY();
            case "chatcolors" -> o.chatColors();
            case "fullscreen" -> o.fullscreen();
            case "viewbob" -> o.bobView();
            case "hotkey" -> o.narratorHotkey();
            case "subtitles" -> o.showSubtitles();
            default -> null;
        };
    }
    private OptionInstance<Double> volume(String id) {
        return client.options.getSoundSourceOptionInstance(id.equals("music") ? SoundSource.MUSIC : SoundSource.AMBIENT);
    }

    @Override
    public int get(String id) {
        if (id.equals("music") || id.equals("ambient")) return volume(id).get() > 0 ? 1 : 0;
        if (id.equals("narrator")) return client.options.narrator().get().ordinal();   // OFF, ALL, CHAT, SYSTEM
        if (id.equals("language")) {
            for (int i = 0; i < LANGUAGES.length; i++) if (LANGUAGES[i].equals(client.getLanguageManager().getSelected())) return i;
            return -1;
        }
        OptionInstance<Boolean> f = flag(id);
        return f == null ? -1 : f.get() ? 1 : 0;
    }

    @Override
    public void set(String id, int value) {
        if (id.equals("music") || id.equals("ambient")) volume(id).set(value == 1 ? 1.0 : 0.0);
        else if (id.equals("narrator")) client.options.narrator().set(NarratorStatus.values()[value]);
        else if (id.equals("language")) {
            client.getLanguageManager().setSelected(LANGUAGES[value]);
            client.options.languageCode = LANGUAGES[value];
            client.reloadResourcePacks();
        } else if (flag(id) != null) flag(id).set(value == 1);
        client.options.save();
    }
}
