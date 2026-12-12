package io.github.rinfox0422.frontier_harvest.common.block;

import com.mojang.serialization.MapCodec;

import io.github.rinfox0422.frontier_harvest.FrontierHarvest;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.VoxelShape;

/**
 * Base class for crops that can climb up a rope-like support.
 *
 * <p>The plant is split over several block instances: the bottom one sits on farmland and every
 * further segment replaces one support block above it. Each segment keeps its own age and grows
 * independently, so no block entity is needed to represent the whole plant.</p>
 *
 * <p>Climbing happens in {@code randomTick}, which keeps running even at the last age so a mature
 * plant can still grab a rope placed later. Bone meal and right-clicking are handled here as well:
 * bone meal either advances the age or, at the last age, climbs one more segment; right-clicking a
 * ripe plant harvests it and resets it to age zero.</p>
 */
public abstract class ClimbingCropBlock extends CropBlock {
    public static final int MAX_AGE = 3;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_3;

    /** Maximum number of block instances one plant may occupy, bottom segment included. */
    public static final int MAX_HEIGHT = 3;

    /** Blocks a climbing crop is allowed to grow into. Populated by a data pack tag. */
    public static final TagKey<Block> CLIMBABLE_ROPES = TagKey.create(Registries.BLOCK,
            ResourceLocation.fromNamespaceAndPath(FrontierHarvest.MODID, "climbable_ropes"));

    /**
     * Selection shape of the mature vine. Farmer's Delight uses one fixed box instead of an array
     * per age, so a ripe plant is easy to aim at and every segment offers the same hit area.
     */
    private static final VoxelShape SHAPE = box(2.0D, 0.0D, 2.0D, 14.0D, 16.0D, 14.0D);

    protected ClimbingCropBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    /** The block used for every segment above the bottom one. */
    protected abstract Block hangingBlock();

    /** The item dropped when a ripe plant is harvested by hand. */
    protected abstract Item harvestItem();

    @Override
    public abstract MapCodec<? extends CropBlock> codec();

    @Override
    protected IntegerProperty getAgeProperty() {
        return AGE;
    }

    @Override
    public int getMaxAge() {
        return MAX_AGE;
    }

    @Override
    protected void createBlockStateDefinition(StateDefinition.Builder<Block, BlockState> builder) {
        builder.add(AGE);
    }

    @Override
    protected VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext context) {
        return SHAPE;
    }

    @Override
    protected abstract Item getBaseSeedId();

    /**
     * Always random ticking. Vanilla stops ticking at the last age, which would make a ripe plant
     * unable to climb a rope placed afterwards.
     */
    @Override
    protected boolean isRandomlyTicking(BlockState state) {
        return true;
    }

    @Override
    public void randomTick(BlockState state, ServerLevel level, BlockPos pos, RandomSource random) {
        super.randomTick(state, level, pos, random);
        tryClimb(level, pos);
    }

    /** Replaces the support block above this one, as long as the height limit allows it. */
    protected void tryClimb(ServerLevel level, BlockPos pos) {
        BlockPos above = pos.above();
        BlockState aboveState = level.getBlockState(above);
        if (!aboveState.is(CLIMBABLE_ROPES)) {
            return;
        }
        if (countSegments(level, pos) >= MAX_HEIGHT) {
            return;
        }

        // The new segment starts at age 0 and grows on its own, matching Farmer's Delight:
        // copying the age of the segment below would make the whole plant ripen at once.
        level.setBlockAndUpdate(above, hangingBlock().defaultBlockState());
    }

    /** Counts how many of our own segments sit at or below {@code pos}, the given one included. */
    protected static int countSegments(ServerLevel level, BlockPos pos) {
        int count = 0;
        while (level.getBlockState(pos).getBlock() instanceof ClimbingCropBlock) {
            count++;
            pos = pos.below();
        }
        return count;
    }

    // ---------------------------------------------------------------- bone meal

    @Override
    public boolean isValidBonemealTarget(LevelReader level, BlockPos pos, BlockState state) {
        if (!isMaxAge(state)) {
            return true;
        }
        // Ripe: bone meal is only useful if there is something to climb within reach.
        BlockPos.MutableBlockPos cursor = pos.mutable();
        for (int i = 0; i < 2; i++) {
            cursor.move(Direction.UP);
            BlockState above = level.getBlockState(cursor);
            if (above.is(CLIMBABLE_ROPES) || above.getBlock() instanceof HangingCropsBlock) {
                return true;
            }
        }
        return false;
    }

    @Override
    public boolean isBonemealSuccess(Level level, RandomSource random, BlockPos pos, BlockState state) {
        return true;
    }

    /**
     * Half of the vanilla increase, matching Farmer's Delight. Vanilla adds two to five ages per use,
     * which would overshoot the last age from age two and silently cancel the growth.
     */
    @Override
    protected int getBonemealAgeIncrease(Level level) {
        return super.getBonemealAgeIncrease(level) / 2;
    }

    /**
     * Bone meal either advances the age (with a chance of also climbing one segment) or, once the
     * plant can no longer grow, climbs or passes the bone meal up to the segment above. This mirrors
     * Farmer's Delight, where a single click can both ripen the bottom segment and start a vine.
     */
    @Override
    public void performBonemeal(ServerLevel level, RandomSource random, BlockPos pos, BlockState state) {
        int grownAge = getAge(state) + getBonemealAgeIncrease(level);
        if (grownAge <= getMaxAge()) {
            level.setBlockAndUpdate(pos, state.setValue(AGE, grownAge));
            // A growing plant may at the same time reach up towards a rope above it.
            if (random.nextFloat() < 0.3F) {
                tryClimb(level, pos);
            }
            return;
        }

        // Already fully grown: climb if possible, otherwise hand the bone meal to the segment above,
        // so clicking the bottom of a vine can push growth all the way up.
        BlockState above = level.getBlockState(pos.above());
        if (above.is(CLIMBABLE_ROPES)) {
            tryClimb(level, pos);
        } else if (above.getBlock() instanceof HangingCropsBlock
                && isValidBonemealTarget(level, pos.above(), above)) {
            performBonemeal(level, random, pos.above(), above);
        }
    }

    // ---------------------------------------------------------------- harvest

    /**
     * Ripe plants can be harvested by right-clicking: one to two fruits are dropped and the age is
     * reset to zero so the plant regrows instead of disappearing.
     */
    @Override
    public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player,
            BlockHitResult hitResult) {
        if (!isMaxAge(state)) {
            return InteractionResult.PASS;
        }
        if (level.isClientSide) {
            return InteractionResult.SUCCESS;
        }

        int count = 1 + level.random.nextInt(2);
        popResource(level, pos, new ItemStack(harvestItem(), count));
        level.playSound(null, pos, SoundEvents.SWEET_BERRY_BUSH_PICK_BERRIES, SoundSource.BLOCKS,
                1.0F, 0.8F + level.random.nextFloat() * 0.4F);
        level.setBlock(pos, state.setValue(AGE, 0), 2);
        return InteractionResult.SUCCESS;
    }
}
