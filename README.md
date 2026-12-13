# Trapdoor Return

Fabric mod for Minecraft Java 26.3.

- Press **H** in a singleplayer world.
- The mod accesses the Overworld block at **-2187 84 -893** from the integrated server.
- It closes any trapdoor found there, waits 40 server ticks (about two seconds), then opens it.
- It does not use commands, cheats, or player reach.

The target chunk is accessed by the integrated server when the key is pressed. This does not guarantee permanent chunk loading after the server unloads it.

## Build

GitHub Actions builds the JAR on every push. Open the **Actions** tab, select the latest successful **Build Trapdoor Return** run, and download the artifact named **TrapdoorReturn-1.0.0**.
