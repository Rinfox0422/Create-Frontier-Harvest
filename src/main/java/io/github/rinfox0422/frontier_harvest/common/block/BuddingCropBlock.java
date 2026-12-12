package io.github.rinfox0422.frontier_harvest.common.block;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.level.block.FarmBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Young stage of a climbing crop.
 *
 * <p>Seeds plant this block, not the mature vine: it is a bush that grows in place and, once it
 * reaches its last age, replaces itself with {@link #matureBlock()}. Keeping the seedling out of the
 * vine class means the young plant cannot climb at all and needs none of the climbing logic.</p>
 */
public abstract class BuddingCropBlock extends BushBlock implements BonemealableBlock {
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;
    private static final VoxelShape[] SHAPES = new VoxelShape[] {
            box(0.0D, 0.0D, 0.0D, 16.0D, 2.0D, 16.0D),
            box(0.0D, 0.0D, 0.0D, 16.0D, 6.0D, 16.0D),
            box(0.0D, 0.0D, 0.0D, 16.0D, 10.0D, 16.0D),
            box(0.0D, 0.0D, 0.0D, 16.0D, 14.0D, 16.0D)
    };

    protected BuddingCropBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** The block this seedling turns into when fully grown. */
    protected abstract Block matureBlock();

    /** The item returned when the block is picked, which is the seeds item. */
    protected abstract net.minecraft.world.item.Item seedItem();

    @Override
    protected abstract com.mojang.serialization.MapCodec<? extends BushBlock> codec();

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPES[state.getValue(AGE)];
    }

    @Override
    protected boolean mayPlaceOn(BlockState state, BlockGetter level, BlockPos pos) {
        return state.getBlock() instanceof FarmBlock;
    }

    @Override
    public boolean isRandomlyTicking(BlockState state) {
        // Always ticking: the last age is transient, it turns into the mature block on the next tick.
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        if (!level.isAreaLoaded(pos, 1)) {
            return;
        }
        int age = state.getValue(AGE);
        if (age >= MAX_AGE) {
            // Fully grown: hand over to the mature vine block.
            level.setBlockAndUpdate(pos, matureBlock().defaultBlockState());
            return;
        }
        if (level.getRawBrightness(pos, 0) >= 9 && random.nextInt(7) == 0) {
            level.setBlockAndUpdate(pos, state.setValue(AGE, age + 1));
        }
    }

    private static boolean isMaxAge(BlockState state) {
        return state.getValue(AGE) >= MAX_AGE;
    }

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public boolean isBonemealSuccess(net.minecraft.world.level.Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int age = state.getValue(AGE);
        if (age >= MAX_AGE) {
            level.setBlockAndUpdate(pos, matureBlock().defaultBlockState());
        } else {
            level.setBlockAndUpdate(pos, state.setValue(AGE, Math.min(MAX_AGE, age + 1 + random.nextInt(2))));
        }
    }

    @Override
    public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
        return new ItemStack(seedItem());
    }
}
