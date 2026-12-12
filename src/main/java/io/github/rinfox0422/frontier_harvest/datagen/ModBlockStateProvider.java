package io.github.rinfox0422.frontier_harvest.datagen;

import io.github.rinfox0422.frontier_harvest.FrontierHarvest;
import io.github.rinfox0422.frontier_harvest.common.block.BuddingCropBlock;
import io.github.rinfox0422.frontier_harvest.common.block.CanolaCropBlock;
import io.github.rinfox0422.frontier_harvest.common.block.ClimbingCropBlock;
import io.github.rinfox0422.frontier_harvest.registry.ModBlocks;

import net.minecraft.data.PackOutput;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.properties.IntegerProperty;
import net.neoforged.neoforge.client.model.generators.BlockStateProvider;
import net.neoforged.neoforge.client.model.generators.ConfiguredModel;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Generates block states and block models.
 *
 * <p>Two model shapes are used:</p>
 * <ul>
 *     <li>{@code minecraft:block/crop} for canola and other vanilla style field crops: two crossed
 *     planes with ambient occlusion disabled, so the plant stays evenly lit;</li>
 *     <li>{@code minecraft:block/cross} for vines and bushes such as grape, where the plant should
 *     shade like a flower.</li>
 * </ul>
 */
public class ModBlockStateProvider extends BlockStateProvider {
    public ModBlockStateProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FrontierHarvest.MODID, existingFileHelper);
    }

    @Override
    protected void registerStatesAndModels() {
        cropBlockStates(ModBlocks.CANOLA_CROP.get(), CanolaCropBlock.AGE, "canola_stage", false);

        cropBlockStates(ModBlocks.BUDDING_GRAPE.get(), BuddingCropBlock.AGE, "budding_grapes_stage", true);
        cropBlockStates(ModBlocks.GRAPE_CROP.get(), ClimbingCropBlock.AGE, "grape_stage", true);
        cropBlockStates(ModBlocks.GRAPE_VINE.get(), ClimbingCropBlock.AGE, "grapevine_stage", true);

        simpleBlock(ModBlocks.WILD_CANOLA.get(),
                models().cross("wild_canola", modLoc("block/wild_canola")).renderType("cutout"));
    }

    /**
     * Emits one model per age for a crop. The texture prefix is combined with the age, so a crop with
     * four stages needs {@code <prefix>0} to {@code <prefix>3}.
     *
     * <p>The age property must be passed in: crops define their own property instances, and reading a
     * property the block does not have throws {@code IllegalArgumentException}.</p>
     *
     * @param ageProperty the age property of exactly this block
     * @param crossModel  true for {@code minecraft:block/cross}, false for {@code minecraft:block/crop}
     */
    private void cropBlockStates(Block block, IntegerProperty ageProperty, String texturePrefix, boolean crossModel) {
        getVariantBuilder(block).forAllStates(state -> {
            int age = state.getValue(ageProperty);
            String texture = texturePrefix + age;
            var model = crossModel
                    ? models().cross(texture, modLoc("block/" + texture))
                    : models().crop(texture, modLoc("block/" + texture));
            return ConfiguredModel.builder()
                    .modelFile(model.renderType("cutout"))
                    .build();
        });
    }
}
