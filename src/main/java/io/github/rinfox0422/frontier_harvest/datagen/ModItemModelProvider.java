package io.github.rinfox0422.frontier_harvest.datagen;

import io.github.rinfox0422.frontier_harvest.FrontierHarvest;
import io.github.rinfox0422.frontier_harvest.registry.ModItems;

import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.client.model.generators.ItemModelProvider;
import net.neoforged.neoforge.common.data.ExistingFileHelper;

/**
 * Generates item models from texture names. For every entry the corresponding texture must exist at
 * {@code assets/frontier_harvest/textures/item/<name>.png}.
 */
public class ModItemModelProvider extends ItemModelProvider {
    public ModItemModelProvider(PackOutput output, ExistingFileHelper existingFileHelper) {
        super(output, FrontierHarvest.MODID, existingFileHelper);
    }

    @Override
    protected void registerModels() {
        basicItem(ModItems.CANOLA_SEEDS.get());
        basicItem(ModItems.CANOLA.get());
        basicItem(ModItems.CANOLA_OIL.get());
        basicItem(ModItems.GRAPE_SEEDS.get());
        basicItem(ModItems.GRAPE.get());
    }
}
