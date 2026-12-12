package io.github.rinfox0422.frontier_harvest.registry;

import io.github.rinfox0422.frontier_harvest.FrontierHarvest;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemNameBlockItem;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModItems {
    public static final DeferredRegister.Items ITEMS = DeferredRegister.createItems(FrontierHarvest.MODID);

    /** Plantable seeds; the item places the crop block and therefore needs ItemNameBlockItem. */
    public static final DeferredItem<Item> CANOLA_SEEDS = ITEMS.registerItem(
            "canola_seeds",
            properties -> new ItemNameBlockItem(ModBlocks.CANOLA_CROP.get(), properties));

    /** Harvested produce, pressed into oil in a later step. */
    public static final DeferredItem<Item> CANOLA = ITEMS.registerSimpleItem("canola");

    /** Oil extracted from canola seeds. Registered now so the texture and name already exist. */
    public static final DeferredItem<Item> CANOLA_OIL = ITEMS.registerSimpleItem("canola_oil");

    /** Grape seeds plant the seedling block, which later turns into the mature vine. */
    public static final DeferredItem<Item> GRAPE_SEEDS = ITEMS.registerItem(
            "grape_seeds",
            properties -> new ItemNameBlockItem(ModBlocks.BUDDING_GRAPE.get(), properties));

    /** Harvested grapes. */
    public static final DeferredItem<Item> GRAPE = ITEMS.registerSimpleItem("grape");

    private ModItems() {
    }
}
