package io.github.rinfox0422.frontier_harvest.common.block;

import com.mojang.serialization.MapCodec;

import io.github.rinfox0422.frontier_harvest.registry.ModBlocks;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Seedling stage of the grape plant; turns into {@code grape_crop} when fully grown. */
public class BuddingGrapeBlock extends BuddingCropBlock {
    public static final MapCodec<BuddingGrapeBlock> CODEC = simpleCodec(BuddingGrapeBlock::new);

    public BuddingGrapeBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    protected MapCodec<? extends BuddingCropBlock> codec() {
        return CODEC;
    }

    @Override
    protected Block matureBlock() {
        return ModBlocks.GRAPE_CROP.get();
    }

    @Override
    protected net.minecraft.world.item.Item seedItem() {
        return io.github.rinfox0422.frontier_harvest.registry.ModItems.GRAPE_SEEDS.get();
    }
}
