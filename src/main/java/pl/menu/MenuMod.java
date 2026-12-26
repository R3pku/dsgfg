package pl.menu;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.gui.screens.TitleScreen;

/** Replaces the vanilla title screen with the custom menu. */
public class MenuMod implements ClientModInitializer {
    private MenuScreen menu;

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            WorldMaker.tick(client);
            if (client.gui.screen() instanceof TitleScreen) {
                if (menu == null) menu = new MenuScreen();
                client.gui.setScreen(menu);
            }
        });
    }
}
