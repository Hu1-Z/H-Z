package com.concorddeco;

import com.concorddeco.client.ClientConfig;
import com.concorddeco.client.GunCrateInput;
import com.concorddeco.client.ModSettingsScreen;
import com.concorddeco.client.handheld.HandheldPose;
import com.concorddeco.init.ModCreativeTabs;
import com.concorddeco.init.ModEffects;
import com.concorddeco.init.ModRegistries;
import com.concorddeco.menu.ModMenus;
import com.concorddeco.network.CamoNetNetwork;
import com.concorddeco.network.ClutterNetwork;
import com.concorddeco.network.DugoutNetwork;
import com.concorddeco.network.ImpactNetwork;
import com.concorddeco.network.NotebookNetwork;
import com.concorddeco.network.StereotrubaNetwork;
import com.concorddeco.network.WireNetwork;
import com.concorddeco.network.WorkbenchNetwork;
import com.concorddeco.platform.Channel;
import com.concorddeco.recipe.ModRecipes;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.loading.FMLEnvironment;

@Mod("concord_deco")
public class ConcordDeco {
   public static final String MODID = "concord_deco";

   public ConcordDeco(IEventBus modEventBus, ModContainer container) {
      ModRegistries.register(modEventBus);
      ModCreativeTabs.CREATIVE_MODE_TABS.attach(modEventBus);
      ModEffects.EFFECTS.attach(modEventBus);
      ModMenus.MENUS.attach(modEventBus);
      ModRecipes.TYPES.attach(modEventBus);
      ModRecipes.SERIALIZERS.attach(modEventBus);
      modEventBus.addListener(ModRecipes::registerIngredients);
      Channel.init(modEventBus);
      WorkbenchNetwork.register();
      NotebookNetwork.register();
      StereotrubaNetwork.register();
      WireNetwork.register();
      ClutterNetwork.register();
      DugoutNetwork.register();
      ImpactNetwork.register();
      CamoNetNetwork.register();
      container.registerConfig(Type.CLIENT, ClientConfig.SPEC);
      if (FMLEnvironment.dist == Dist.CLIENT) {
         HandheldPose.init();
         ModSettingsScreen.register(container);
         GunCrateInput.register();
      }
   }
}
