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
    // Canopy radius per layer, measured from the middle of the 2x2 trunk.
    private static final double[] MEDIUM = {3.0, 2.2, 2.6, 1.8, 2.0, 1.2, 1.2, 0.8, 0.8};
    private static final double[] LARGE =
            {6.0, 5.0, 5.4, 4.3, 4.8, 3.7, 4.0, 2.9, 3.2, 2.2, 2.4, 1.6, 1.2, 0.8, 0.8};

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

    /** Four saplings in a square grow the large tree, otherwise the medium one. */
    private void grow(ServerLevel level, BlockPos pos) {
        for (int x = -1; x <= 0; x++) {
            for (int z = -1; z <= 0; z++) {
                BlockPos base = pos.offset(x, 0, z);
                if (level.getBlockState(base).is(this) && level.getBlockState(base.east()).is(this)
                        && level.getBlockState(base.south()).is(this)
                        && level.getBlockState(base.south().east()).is(this)) {
                    plant(level, base, LARGE, 2);
                    return;
                }
            }
        }
        plant(level, pos, MEDIUM, 1);
    }

    private static boolean inside(int x, int z, double radius) {
        double dx = x - 0.5;
        double dz = z - 0.5;
        return dx * dx + dz * dz <= radius * radius;
    }

    private static boolean isTrunk(int x, int z) {
        return (x == 0 || x == 1) && (z == 0 || z == 1);
    }

    /** Grows only when the whole tree has room; never overwrites builds. */
    private void plant(ServerLevel level, BlockPos base, double[] layers, int start) {
        int height = start + layers.length;
        int trunk = height - 3;
        if (base.getY() + height >= level.getMaxBuildHeight()) {
            return;
        }
        for (int y = 0; y < height; y++) {
            double radius = y < start ? 0 : layers[y - start];
            for (int x = -5; x <= 6; x++) {
                for (int z = -5; z <= 6; z++) {
                    boolean used = (isTrunk(x, z) && y < trunk) || inside(x, z, radius);
                    BlockState there = level.getBlockState(base.offset(x, y, z));
                    if (used && !there.canBeReplaced() && !there.is(this)) {
                        return;
                    }
                }
            }
        }
        BlockState leaves = ChristmasMod.FESTIVE_LEAVES.get().defaultBlockState();
        for (int i = 0; i < layers.length; i++) {
            for (int x = -5; x <= 6; x++) {
                for (int z = -5; z <= 6; z++) {
                    if (inside(x, z, layers[i])) {
                        level.setBlock(base.offset(x, start + i, z), leaves, Block.UPDATE_ALL);
                    }
                }
            }
        }
        for (int y = 0; y < trunk; y++) {
            for (int x = 0; x <= 1; x++) {
                for (int z = 0; z <= 1; z++) {
                    level.setBlock(base.offset(x, y, z), Blocks.SPRUCE_LOG.defaultBlockState(), Block.UPDATE_ALL);
                }
            }
        }
    }
}
