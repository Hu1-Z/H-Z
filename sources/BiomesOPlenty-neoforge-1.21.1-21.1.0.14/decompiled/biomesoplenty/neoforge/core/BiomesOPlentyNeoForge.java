package biomesoplenty.neoforge.core;

import biomesoplenty.core.BiomesOPlenty;
import biomesoplenty.init.ModClient;
import biomesoplenty.neoforge.init.ModFluidTypes;
import glitchcore.neoforge.GlitchCoreNeoForge;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.fluids.FluidType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.NeoForgeRegistries.Keys;

@Mod("biomesoplenty")
public class BiomesOPlentyNeoForge {
   public static final DeferredRegister<FluidType> FORGE_FLUID_REGISTER = DeferredRegister.create(Keys.FLUID_TYPES, "biomesoplenty");

   public BiomesOPlentyNeoForge(IEventBus bus) {
      bus.addListener(this::commonSetup);
      bus.addListener(this::clientSetup);
      FORGE_FLUID_REGISTER.register(bus);
      BiomesOPlenty.init();
      GlitchCoreNeoForge.prepareModEventHandlers(bus);
      ModFluidTypes.setup();
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> {
         BiomesOPlenty.setupTerraBlender();
         ModFluidTypes.registerFluidInteractions();
      });
   }

   private void clientSetup(FMLClientSetupEvent event) {
      event.enqueueWork(ModClient::setup);
   }
}
