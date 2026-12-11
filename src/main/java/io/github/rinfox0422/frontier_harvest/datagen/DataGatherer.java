package io.github.rinfox0422.frontier_harvest.datagen;

import io.github.rinfox0422.frontier_harvest.FrontierHarvest;

import net.minecraft.data.DataGenerator;
import net.minecraft.data.PackOutput;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.data.event.GatherDataEvent;

/**
 * Entry point of data generation. Every provider registered here writes into
 * {@code src/generated/resources}, which the build already treats as a resource source set.
 *
 * <p>The listener is registered explicitly in the mod constructor instead of through
 * {@code @EventBusSubscriber}: the annotation's {@code bus} attribute is deprecated in NeoForge
 * 21.1, and a direct registration keeps the intent visible.</p>
 */
public final class DataGatherer {
    private DataGatherer() {
    }

    public static void gatherData(GatherDataEvent event) {
        DataGenerator generator = event.getGenerator();
        PackOutput output = generator.getPackOutput();
        ExistingFileHelper existingFileHelper = event.getExistingFileHelper();

        // Client resources: block states, block models, item models and language files.
        generator.addProvider(event.includeClient(), new ModBlockStateProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new ModItemModelProvider(output, existingFileHelper));
        generator.addProvider(event.includeClient(), new ModLanguageProvider(output, "en_us"));
        generator.addProvider(event.includeClient(), new ModLanguageProvider(output, "zh_cn"));

        // Server data: recipes, loot tables and tags will be registered here once content exists.
    }
}
