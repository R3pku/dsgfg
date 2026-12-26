package pl.menu;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.worldselection.CreateWorldScreen;
import net.minecraft.client.gui.screens.worldselection.WorldCreationUiState;
import net.minecraft.client.input.MouseButtonInfo;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Difficulty;

/** Creates a world from the choices made on our own screen, without showing Mojang's one. */
final class WorldMaker {
    private static Ui.NewWorld rules;      // game rules still to apply once the world runs

    static void create(Minecraft client, Screen menu, Ui.NewWorld w) {
        rules = null;
        CreateWorldScreen.openFresh(client, () -> client.gui.setScreen(menu));
        if (!(client.gui.screen() instanceof CreateWorldScreen screen)) return;
        WorldCreationUiState state = screen.getUiState();
        state.setName(w.name());
        state.setGameMode(w.creative() ? WorldCreationUiState.SelectedGameMode.CREATIVE : WorldCreationUiState.SelectedGameMode.SURVIVAL);
        state.setDifficulty(Difficulty.values()[w.difficulty()]);
        state.setAllowCommands(w.cheats());
        state.setBonusChest(w.bonusChest());
        rules = w;
        Component create = Component.translatable("selectWorld.create");
        for (var child : screen.children()) {
            if (child instanceof Button button && button.getMessage().equals(create)) {
                button.onPress(new MouseButtonInfo(InputConstants.MOUSE_BUTTON_LEFT, 0));
                return;
            }
        }
    }

    static void tick(Minecraft client) {
        if (rules == null) return;
        if (client.gui.screen() instanceof MenuScreen) { rules = null; return; }   // creation was cancelled
        IntegratedServer server = client.getSingleplayerServer();
        if (server == null || client.player == null) return;
        Ui.NewWorld w = rules;
        rules = null;
        server.execute(() -> {
            if (!w.fireSpreads()) run(server, "gamerule fire_spread_radius_around_player 0");
            if (!w.tnt()) run(server, "gamerule tnt_explodes false");
            if (w.alwaysDay()) { run(server, "time set noon"); run(server, "gamerule advance_time false"); }
            if (w.keepInventory()) run(server, "gamerule keep_inventory true");
            if (!w.mobs()) run(server, "gamerule spawn_mobs false");
            if (!w.weather()) run(server, "gamerule advance_weather false");
            if (w.instantRespawn()) run(server, "gamerule immediate_respawn true");
        });
    }
    private static void run(IntegratedServer server, String command) {
        server.getCommands().performPrefixedCommand(server.createCommandSourceStack(), command);
    }
}
