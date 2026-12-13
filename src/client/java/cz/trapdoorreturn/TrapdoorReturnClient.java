package cz.trapdoorreturn;

import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import org.lwjgl.glfw.GLFW;

public final class TrapdoorReturnClient implements ClientModInitializer {
    private static final KeyMapping TOGGLE_KEY = KeyBindingHelper.registerKeyBinding(
            new KeyMapping(
                    "key.trapdoorreturn.activate",
                    InputConstants.Type.KEYSYM,
                    GLFW.GLFW_KEY_H,
                    KeyMapping.Category.MISC
            )
    );

    @Override
    public void onInitializeClient() {
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (TOGGLE_KEY.consumeClick()) {
                Minecraft minecraft = Minecraft.getInstance();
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
