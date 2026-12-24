package com.example.christmas;

import net.minecraft.core.BlockPos;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.GameRules;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.level.SleepFinishedTimeEvent;
import net.minecraftforge.event.server.ServerStartedEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChristmasMod.ID)
public class ServerEvents {
    private static final int SNOW_HEIGHT = 5;

    /** Deeper snow: raise the vanilla gamerule, only while it is still at the default of 1. */
    @SubscribeEvent
    public static void onServerStarted(ServerStartedEvent event) {
        MinecraftServer server = event.getServer();
        if (server.getGameRules().getInt(GameRules.RULE_SNOW_ACCUMULATION_HEIGHT) == 1) {
            server.getCommands().performPrefixedCommand(server.createCommandSourceStack(),
                    "gamerule snowAccumulationHeight " + SNOW_HEIGHT);
        }
    }

    /** After a night's sleep, fill the stockings near each sleeper. */
    @SubscribeEvent
    public static void onSleepFinished(SleepFinishedTimeEvent event) {
        if (!(event.getLevel() instanceof ServerLevel level)) {
            return;
        }
        for (ServerPlayer player : level.players()) {
            if (!player.isSleeping()) {
                continue;
            }
            BlockPos center = player.blockPosition();
            for (BlockPos pos : BlockPos.betweenClosed(center.offset(-8, -4, -8), center.offset(8, 4, 8))) {
                BlockState state = level.getBlockState(pos);
                if (state.is(ChristmasMod.STOCKING.get())) {
                    level.setBlock(pos, state.setValue(StockingBlock.FILLED, true), Block.UPDATE_ALL);
                }
            }
        }
    }
}
