package io.github.rinfox0422.frontier_harvest.common.block;

import com.mojang.serialization.MapCodec;

import io.github.rinfox0422.frontier_harvest.registry.ModItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.StateDefinition;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.IntegerProperty;

/**
 * The cultivated canola crop.
 *
 * <p>Vanilla {@link CropBlock} hardcodes an 8 stage property ({@code AGE_7}). This crop uses six
 * stages instead, following the same pattern as carrots: the age property, the max age and the
 * block state definition are overridden, while the growth chance per random tick stays vanilla.</p>
 *
 * <p>Fewer stages means faster maturity: every successful growth tick advances the age by exactly
 * one, so a six stage crop needs five increments instead of seven.</p>
 */
public class CanolaCropBlock extends CropBlock {
    public static final MapCodec<CanolaCropBlock> CODEC = simpleCodec(CanolaCropBlock::new);
    public static final int MAX_AGE = 5;
    public static final IntegerProperty AGE = BlockStateProperties.AGE_5;

    public CanolaCropBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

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
    protected Item getBaseSeedId() {
        return ModItems.CANOLA_SEEDS.get();
    }
}
