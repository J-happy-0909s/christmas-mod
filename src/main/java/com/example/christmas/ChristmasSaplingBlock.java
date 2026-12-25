package com.example.christmas;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ChristmasSaplingBlock extends BushBlock implements BonemealableBlock {
    // Canopy radius for heights 1..6 above the sapling position.
    private static final int[] RADIUS = {3, 2, 2, 1, 1, 0};
    private static final int TRUNK = 5;

    public ChristmasSaplingBlock(Properties properties) {
        super(properties);
    }

    @Override
    public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return Block.box(2, 0, 2, 14, 14, 14);
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (level.getMaxLocalRawBrightness(pos.above()) >= 9 && random.nextInt(10) == 0) {
            grow(level, pos);
        }
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state, boolean client) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        grow(level, pos);
    }

    /** Grows only when every block of the tree has room; never overwrites builds. */
    private void grow(ServerLevel level, BlockPos base) {
        if (!hasRoom(level, base)) {
            return;
        }
        BlockState leaves = ChristmasMod.FESTIVE_LEAVES.get().defaultBlockState();
        for (int i = 0; i < RADIUS.length; i++) {
            int y = i + 1;
            int r = RADIUS[i];
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    boolean corner = r > 0 && Math.abs(x) == r && Math.abs(z) == r;
                    if (!corner && !(x == 0 && z == 0 && y < TRUNK)) {
                        level.setBlock(base.offset(x, y, z), leaves, Block.UPDATE_ALL);
                    }
                }
            }
        }
        for (int y = 0; y < TRUNK; y++) {
            level.setBlock(base.above(y), Blocks.SPRUCE_LOG.defaultBlockState(), Block.UPDATE_ALL);
        }
    }

    private boolean hasRoom(ServerLevel level, BlockPos base) {
        if (base.getY() + RADIUS.length >= level.getMaxBuildHeight()) {
            return false;
        }
        for (int i = 0; i < RADIUS.length; i++) {
            int r = RADIUS[i];
            for (int x = -r; x <= r; x++) {
                for (int z = -r; z <= r; z++) {
                    boolean corner = r > 0 && Math.abs(x) == r && Math.abs(z) == r;
                    if (!corner && !level.getBlockState(base.offset(x, i + 1, z)).canBeReplaced()) {
                        return false;
                    }
                }
            }
        }
        return true;
    }
}
