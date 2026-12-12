package io.github.rinfox0422.frontier_harvest.common.block;

import com.mojang.serialization.MapCodec;

import io.github.rinfox0422.frontier_harvest.registry.ModBlocks;
import io.github.rinfox0422.frontier_harvest.registry.ModItems;

import net.minecraft.world.item.Item;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.CropBlock;
import net.minecraft.world.level.block.state.BlockBehaviour;

/** Upper segment of the grape plant, occupying a support block position. */
public class GrapeVineBlock extends HangingCropsBlock {
    public static final MapCodec<GrapeVineBlock> CODEC = simpleCodec(GrapeVineBlock::new);

    public GrapeVineBlock(BlockBehaviour.Properties properties) {
        super(properties);
    }

    @Override
    public MapCodec<? extends CropBlock> codec() {
        return CODEC;
    }

    @Override
    protected Block hangingBlock() {
        return ModBlocks.GRAPE_VINE.get();
    }

    @Override
    protected Item harvestItem() {
        return ModItems.GRAPE.get();
    }

    @Override
    protected Item getBaseSeedId() {
        return ModItems.GRAPE_SEEDS.get();
    }
}
