package io.github.rinfox0422.frontier_harvest;

import io.github.rinfox0422.frontier_harvest.registry.ModBlocks;

import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;

/**
 * Client-only entry point.
 *
 * <p>Deferred registry objects can only be resolved after registration has finished, so render
 * layers are assigned in {@link FMLClientSetupEvent} rather than in the constructor. Resolving a
 * {@code DeferredBlock} too early throws "Trying to access unbound value".</p>
 */
@Mod(value = FrontierHarvest.MODID, dist = Dist.CLIENT)
public class FrontierHarvestClient {
    public FrontierHarvestClient(IEventBus modEventBus, ModContainer container) {
        modEventBus.addListener(this::clientSetup);
    }

    private void clientSetup(FMLClientSetupEvent event) {
        event.enqueueWork(() -> {
            // Cross shaped models need a cutout render type, otherwise the transparent parts render black.
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.CANOLA_CROP.get(), RenderType.cutout());
            ItemBlockRenderTypes.setRenderLayer(ModBlocks.WILD_CANOLA.get(), RenderType.cutout());
        });
    }
}
