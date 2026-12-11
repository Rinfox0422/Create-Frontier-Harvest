package io.github.rinfox0422.frontier_harvest.registry;

import io.github.rinfox0422.frontier_harvest.FrontierHarvest;
import io.github.rinfox0422.frontier_harvest.common.block.CanolaCropBlock;
import io.github.rinfox0422.frontier_harvest.common.block.WildCanolaBlock;

import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.material.MapColor;
import net.minecraft.world.level.material.PushReaction;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlocks {
    public static final DeferredRegister.Blocks BLOCKS = DeferredRegister.createBlocks(FrontierHarvest.MODID);

    /** Cultivated crop, planted on farmland by the seeds item. */
    public static final DeferredBlock<CanolaCropBlock> CANOLA_CROP = BLOCKS.registerBlock(
            "canola_crop",
            CanolaCropBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .randomTicks()
                    .instabreak()
                    .sound(SoundType.CROP)
                    .pushReaction(PushReaction.DESTROY));

    /** World generated variant. No BlockItem: it can only be broken, not placed by the player. */
    public static final DeferredBlock<WildCanolaBlock> WILD_CANOLA = BLOCKS.registerBlock(
            "wild_canola",
            WildCanolaBlock::new,
            BlockBehaviour.Properties.of()
                    .mapColor(MapColor.PLANT)
                    .noCollission()
                    .instabreak()
                    .sound(SoundType.GRASS)
                    .offsetType(BlockBehaviour.OffsetType.XZ)
                    .pushReaction(PushReaction.DESTROY));

    private ModBlocks() {
    }
}
