package io.github.rinfox0422.frontier_harvest.datagen;

import io.github.rinfox0422.frontier_harvest.FrontierHarvest;
import io.github.rinfox0422.frontier_harvest.common.block.CanolaCropBlock;
import io.github.rinfox0422.frontier_harvest.registry.ModBlocks;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Generates block states and block models.
 *
 * <p>Cultivated crops use {@code minecraft:block/crop}, the model vanilla wheat and Farmer's Delight
 * crops use: two crossed planes with ambient occlusion disabled, so the plant stays evenly lit.
 * Wild variants are decorative bushes and use {@code minecraft:block/cross} instead.</p>
 */
public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FrontierHarvest.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        getVariantBuilder(ModBlocks.CANOLA_CROP.get()).forAllStates(state -> {
            int age = state.getValue(CanolaCropBlock.AGE);
            String texture = "canola_stage" + age;
            return ConfiguredModel.builder()
                    .modelFile(models().crop(texture, modLoc("block/" + texture)).renderType("cutout"))
                    .build();
        });

        simpleBlock(ModBlocks.WILD_CANOLA.get(),
                models().cross("wild_canola", modLoc("block/wild_canola")).renderType("cutout"));
    }
}
