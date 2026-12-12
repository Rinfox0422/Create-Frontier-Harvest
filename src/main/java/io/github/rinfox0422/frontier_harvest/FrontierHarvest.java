package io.github.rinfox0422.frontier_harvest;

import com.mojang.logging.LogUtils;

import io.github.rinfox0422.frontier_harvest.datagen.DataGatherer;
import io.github.rinfox0422.frontier_harvest.registry.ModBlocks;
import io.github.rinfox0422.frontier_harvest.registry.ModItems;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

import org.slf4j.Logger;

/**
 * Main entry point of Create: Frontier Harvest.
 */
@Mod(FrontierHarvest.MODID)
public class FrontierHarvest {
    public static final String MODID = "frontier_harvest";
    public static final Logger LOGGER = LogUtils.getLogger();

    public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS =
            DeferredRegister.create(Registries.CREATIVE_MODE_TAB, MODID);

    /** The single creative tab of the mod. */
    public static final DeferredHolder<CreativeModeTab, CreativeModeTab> TAB = CREATIVE_MODE_TABS.register("main",
            () -> CreativeModeTab.builder()
                    .title(Component.translatable("itemGroup." + MODID))
                    .withTabsBefore(CreativeModeTabs.COMBAT)
                    .icon(() -> new ItemStack(ModItems.CANOLA.get()))
                    .displayItems((parameters, output) -> {
                        output.accept(ModItems.CANOLA_SEEDS.get());
                        output.accept(ModItems.CANOLA.get());
                        output.accept(ModItems.CANOLA_OIL.get());
                        output.accept(ModItems.GRAPE_SEEDS.get());
                        output.accept(ModItems.GRAPE.get());
                    })
                    .build());

    public FrontierHarvest(IEventBus modEventBus, ModContainer modContainer) {
        ModBlocks.BLOCKS.register(modEventBus);
        ModItems.ITEMS.register(modEventBus);
        CREATIVE_MODE_TABS.register(modEventBus);

        modEventBus.addListener(DataGatherer::gatherData);
    }
}
