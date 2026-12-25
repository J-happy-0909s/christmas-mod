package com.example.christmas;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.BlockTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraftforge.event.TickEvent;
import net.minecraftforge.event.entity.player.PlayerInteractEvent;
import net.minecraftforge.eventbus.api.SubscribeEvent;
import net.minecraftforge.fml.common.Mod;

@Mod.EventBusSubscriber(modid = ChristmasMod.ID)
public class WinterEvents {
    /** Persistent data key: game time until which hot cocoa keeps the player warm. */
    public static final String WARM_UNTIL = "christmasWarmUntil";

    @SubscribeEvent
    public static void onPlayerTick(TickEvent.PlayerTickEvent event) {
        if (event.phase != TickEvent.Phase.END || !(event.player instanceof ServerPlayer player)) {
            return;
        }
        Level level = player.level();
        BlockPos pos = player.blockPosition();
        if (player.isCreative() || player.isSpectator() || !player.canFreeze() || !Blizzard.at(level, pos)
                || level.getGameTime() < player.getPersistentData().getLong(WARM_UNTIL)
                || level.getBrightness(LightLayer.BLOCK, pos) >= 10) {
            return;
        }
        // Vanilla thaws 2 ticks per tick, so +3 is a slow net gain (about 7 seconds to freeze).
        player.setTicksFrozen(Math.min(player.getTicksRequiredToFreeze() + 3, player.getTicksFrozen() + 3));
    }

    /** Sneak + right-click snow while holding 4 snowballs: start a big snowball. */
    @SubscribeEvent
    public static void onUseSnowball(PlayerInteractEvent.RightClickBlock event) {
        ItemStack stack = event.getItemStack();
        if (!stack.is(Items.SNOWBALL) || !event.getEntity().isShiftKeyDown() || stack.getCount() < 4) {
            return;
        }
        Level level = event.getLevel();
        BlockPos pos = event.getPos();
        BlockState state = level.getBlockState(pos);
        if (!state.is(BlockTags.SNOW)) {
            return;
        }
        event.setCanceled(true);
        event.setCancellationResult(InteractionResult.sidedSuccess(level.isClientSide));
        if (!level.isClientSide) {
            BigSnowball ball = new BigSnowball(ChristmasMod.SNOWBALL_ENTITY.get(), level);
            double y = state.is(Blocks.SNOW) ? pos.getY() + 0.2 : pos.getY() + 1.0;
            ball.setPos(pos.getX() + 0.5, y, pos.getZ() + 0.5);
            level.addFreshEntity(ball);
            if (!event.getEntity().getAbilities().instabuild) {
                stack.shrink(4);
            }
            level.playSound(null, pos, SoundEvents.SNOW_PLACE, SoundSource.BLOCKS, 1.0F, 1.0F);
        }
    }

    /** Santa visits at midnight. */
    @SubscribeEvent
    public static void onLevelTick(TickEvent.LevelTickEvent event) {
        if (event.phase == TickEvent.Phase.END && event.level instanceof ServerLevel level
                && level.dimension() == Level.OVERWORLD && level.getDayTime() % 24000L == 18000L
                && !level.players().isEmpty()) {
            SantaSleigh.launch(level, level.players().get(level.random.nextInt(level.players().size())));
        }
    }
}
