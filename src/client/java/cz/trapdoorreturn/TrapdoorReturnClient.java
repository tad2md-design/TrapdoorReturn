package cz.trapdoorreturn;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;

public final class TrapdoorReturnClient implements ClientModInitializer {
    private static final KeyMapping.Category CATEGORY =
            KeyMapping.Category.register(Identifier.fromNamespaceAndPath("trapdoorreturn", "main"));

    private static final KeyMapping TOGGLE_KEY = KeyMappingHelper.registerKeyMapping(
            new KeyMapping(
                    "key.trapdoorreturn.activate",
                    InputConstants.Type.KEYBOARD,
                    InputConstants.KEY_H,
                    CATEGORY
            )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.consumeClick()) {
                Minecraft minecraft = Minecraft.getInstance();

                // Do not trigger while typing in chat or using another screen.
                if (minecraft.gui.screen() != null) {
                    continue;
                }

                var server = minecraft.getSingleplayerServer();

                if (server == null) {
                    TrapdoorReturn.LOGGER.warn("Trapdoor Return works in singleplayer only.");
                    continue;
                }

                server.execute(() -> TrapdoorReturn.trigger(server));
            }
        });
    }
}
