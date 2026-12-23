package com.raiiiden.fracturepoint;

import com.raiiiden.fracturepoint.config.FPConfig;
import com.raiiiden.fracturepoint.event.CommonEvents;
import com.raiiiden.fracturepoint.gear.FilterActions;
import com.raiiiden.fracturepoint.gear.GearHooks;
import com.raiiiden.fracturepoint.init.FPBlocks;
import com.raiiiden.fracturepoint.init.FPComponents;
import com.raiiiden.fracturepoint.init.FPEffects;
import com.raiiiden.fracturepoint.init.FPItems;
import com.raiiiden.fracturepoint.init.FPMenus;
import com.raiiiden.fracturepoint.init.FPRecipes;
import com.raiiiden.fracturepoint.init.FPSounds;
import com.raiiiden.fracturepoint.init.FPTabs;
import com.raiiiden.fracturepoint.network.FPNetwork;
import com.raiiiden.fracturepoint.pack.FracturePackLoader;
import com.raiiiden.fracturepoint.pack.PackResourceProvider;
import com.raiiiden.fracturepoint.plate.PlateActions;
import com.raiiiden.packengine.PackEngine;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.neoforged.bus.api.EventPriority;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

@Mod("fracturepoint")
public class FracturePoint {
   public static final String MODID = "fracturepoint";
   public static final Logger LOGGER = LogManager.getLogger("FracturePoint");

   public FracturePoint(IEventBus modBus, ModContainer container) {
      FracturePackLoader.register();
      PlateActions.register();
      FilterActions.register();
      GearHooks.register();
      FPBlocks.BLOCKS.register(modBus);
      FPBlocks.BLOCK_ENTITIES.register(modBus);
      FPItems.ITEMS.register(modBus);
      FPComponents.COMPONENTS.register(modBus);
      FPMenus.MENUS.register(modBus);
      FPRecipes.TYPES.register(modBus);
      FPRecipes.SERIALIZERS.register(modBus);
      FPSounds.SOUNDS.register(modBus);
      FPEffects.EFFECTS.register(modBus);
      container.registerConfig(Type.COMMON, FPConfig.COMMON_SPEC);
      container.registerConfig(Type.CLIENT, FPConfig.CLIENT_SPEC);
      container.registerConfig(Type.SERVER, FPConfig.SERVER_SPEC);
      modBus.addListener(PackResourceProvider::addPackFinders);
      modBus.addListener(this::commonSetup);
      modBus.addListener(FPNetwork::register);
      modBus.addListener(GearHooks::registerCapabilities);
      modBus.addListener(EventPriority.LOWEST, CommonEvents::aliasLegacyItems);
      modBus.addListener(FracturePoint::registerPackContent);
      modBus.addListener(EventPriority.LOWEST, FPTabs::armorFirst);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> GearHooks.registerCurios());
   }

   private static void registerPackContent(RegisterEvent event) {
      event.register(Registries.ITEM, helper -> {
         PackEngine.ensurePacksLoaded();
         FPItems.registerPackItems(helper);
      });
      event.register(Registries.CREATIVE_MODE_TAB, helper -> {
         PackEngine.ensurePacksLoaded();
         FPTabs.registerPackTabs(helper);
      });
   }

   public static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("fracturepoint", path);
   }
}
