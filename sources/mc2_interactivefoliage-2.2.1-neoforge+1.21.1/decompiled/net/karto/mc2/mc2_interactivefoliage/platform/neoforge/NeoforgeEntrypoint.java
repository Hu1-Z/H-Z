package net.karto.mc2.mc2_interactivefoliage.platform.neoforge;

import net.karto.mc2.mc2_interactivefoliage.FoliageConfigScreen;
import net.karto.mc2.mc2_interactivefoliage.ModCompatRegistry;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.karto.mc2.mc2_interactivefoliage.gpu.GpuFoliageSplit;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.world.level.block.Block;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.neoforge.client.gui.IConfigScreenFactory;

@Mod("mc2_interactivefoliage")
public class NeoforgeEntrypoint {
   public NeoforgeEntrypoint(IEventBus modEventBus, ModContainer modContainer) {
      ModTemplate.onInitialize();
      modEventBus.addListener(this::onClientSetup);
      modContainer.registerExtensionPoint(IConfigScreenFactory.class, () -> (client, parent) -> new FoliageConfigScreen(parent));
   }

   private void onClientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(() -> {
         ModTemplate.onInitializeClient();
         ModTemplate.onRegistriesReady();

         for (Block block : ModCompatRegistry.registeredBlocks()) {
            if (GpuFoliageSplit.bends(block)) {
               ItemBlockRenderTypes.setRenderLayer(block, RenderType.cutoutMipped());
            }
         }
      });
   }
}
