package cz.trapdoorreturn;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class TrapdoorReturn implements ModInitializer {
    public static final String MOD_ID = "trapdoorreturn";
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private static final BlockPos TARGET = new BlockPos(-2187, 84, -893);
    private static int ticksUntilOpen = -1;
    private static MinecraftServer pendingServer;

    @Override
    public void onInitialize() {
        ServerTickEvents.END_SERVER_TICK.register(server -> {
            if (pendingServer != server || ticksUntilOpen < 0) {
                return;
            }

            if (--ticksUntilOpen <= 0) {
                ServerLevel overworld = server.getLevel(Level.OVERWORLD);
                if (overworld != null) {
                    BlockState current = overworld.getBlockState(TARGET);
                    if (current.getBlock() instanceof TrapDoorBlock) {
                        overworld.setBlock(TARGET, current.setValue(TrapDoorBlock.OPEN, true), 3);
                        LOGGER.info("Trapdoor at {} opened again.", TARGET);
                    } else {
                        LOGGER.info("No trapdoor found at {} when the timer finished.", TARGET);
                    }
                }
                ticksUntilOpen = -1;
                pendingServer = null;
            }
        });
    }

    public static void trigger(MinecraftServer server) {
        ServerLevel overworld = server.getLevel(Level.OVERWORLD);
        if (overworld == null) {
            LOGGER.info("Overworld is unavailable.");
            return;
        }

        // Loading this chunk lets the integrated server access the target even from another dimension.
        BlockState state = overworld.getChunk(TARGET).getBlockState(TARGET);
        if (!(state.getBlock() instanceof TrapDoorBlock)) {
            LOGGER.info("No trapdoor found at {}. Found block: {}", TARGET, state.getBlock());
            return;
        }

        overworld.setBlock(TARGET, state.setValue(TrapDoorBlock.OPEN, false), 3);
        pendingServer = server;
        ticksUntilOpen = 40;
        LOGGER.info("Trapdoor at {} closed; it will reopen in two seconds.", TARGET);
    }
}
