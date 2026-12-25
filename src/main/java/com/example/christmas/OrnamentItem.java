package com.example.christmas;

import net.minecraft.core.BlockPos;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

/** Hangs on festive leaves, or on spruce leaves of a self-built tree. */
public class OrnamentItem extends Item {
    private final Decor decor;

    public OrnamentItem(Decor decor, Properties properties) {
        super(properties);
        this.decor = decor;
    }

    @Override
    public InteractionResult useOn(UseOnContext context) {
        Level level = context.getLevel();
        BlockPos pos = context.getClickedPos();
        BlockState state = level.getBlockState(pos);
        Player user = context.getPlayer();
        if (user != null && user.isShiftKeyDown()) {
            return hang(context);
        }
        if (state.is(ChristmasMod.MINI_TREE.get()) && state.getValue(MiniTreeBlock.DECOR) == Decor.NONE) {
            if (!level.isClientSide) {
                MiniTreeBlock.setDecor(level, pos, state, decor);
                if (user == null || !user.getAbilities().instabuild) {
                    context.getItemInHand().shrink(1);
                }
                level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.3F);
            }
            return InteractionResult.sidedSuccess(level.isClientSide);
        }
        boolean festive = state.is(ChristmasMod.FESTIVE_LEAVES.get())
                && state.getValue(FestiveLeavesBlock.DECOR) == Decor.NONE;
        if (!festive && !state.is(Blocks.SPRUCE_LEAVES)) {
            return InteractionResult.PASS;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, ChristmasMod.FESTIVE_LEAVES.get().defaultBlockState()
                    .setValue(FestiveLeavesBlock.DECOR, decor), Block.UPDATE_ALL);
            Player player = context.getPlayer();
            if (player == null || !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.3F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }

    /** Shift + right-click: attach a 3D ball to the clicked face. */
    protected InteractionResult hang(UseOnContext context) {
        BlockPlaceContext place = new BlockPlaceContext(context);
        Level level = context.getLevel();
        BlockPos pos = place.getClickedPos();
        BlockState ball = ChristmasMod.hangingBauble(decor).defaultBlockState()
                .setValue(HangingBaubleBlock.FACING, context.getClickedFace());
        if (!place.canPlace() || !ball.canSurvive(level, pos)) {
            return InteractionResult.FAIL;
        }
        if (!level.isClientSide) {
            level.setBlock(pos, ball, Block.UPDATE_ALL);
            Player player = context.getPlayer();
            if (player == null || !player.getAbilities().instabuild) {
                context.getItemInHand().shrink(1);
            }
            level.playSound(null, pos, SoundEvents.ITEM_FRAME_ADD_ITEM, SoundSource.BLOCKS, 1.0F, 1.5F);
        }
        return InteractionResult.sidedSuccess(level.isClientSide);
    }
}
