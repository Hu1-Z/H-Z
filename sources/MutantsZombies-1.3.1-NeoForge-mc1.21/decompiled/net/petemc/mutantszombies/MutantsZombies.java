package net.petemc.mutantszombies;

import com.mojang.logging.LogUtils;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.level.ItemLike;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLClientSetupEvent;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.BuildCreativeModeTabContentsEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.petemc.mutantszombies.config.Config;
import net.petemc.mutantszombies.entity.ModEntities;
import net.petemc.mutantszombies.item.ModItems;
import net.petemc.mutantszombies.sound.ModSounds;
import org.slf4j.Logger;

@Mod("mutantszombies")
public class MutantsZombies {
   public static final String MOD_ID = "mutantszombies";
   public static final Logger LOGGER = LogUtils.getLogger();

   public MutantsZombies(IEventBus modEventBus, ModContainer modContainer) {
      modEventBus.addListener(this::commonSetup);
      NeoForge.EVENT_BUS.register(this);
      ModItems.register(modEventBus);
      ModSounds.register(modEventBus);
      ModEntities.register(modEventBus);
      modEventBus.addListener(this::addCreative);
      modContainer.registerConfig(Type.SERVER, Config.SPEC_SERVER);
   }

   private void commonSetup(FMLCommonSetupEvent event) {
   }

   private void addCreative(BuildCreativeModeTabContentsEvent event) {
      if (event.getTabKey() == CreativeModeTabs.SPAWN_EGGS) {
         event.accept((ItemLike)ModItems.BLISTER_ZOMBIE_SPAWN_EGG.get());
         event.accept((ItemLike)ModItems.CRAWLER_SPAWN_EGG.get());
         event.accept((ItemLike)ModItems.ZOMBIE_BRUTE_SPAWN_EGG.get());
         event.accept((ItemLike)ModItems.SPITTER_SPAWN_EGG.get());
         event.accept((ItemLike)ModItems.SPLIT_HEAD_ZOMBIE_SPAWN_EGG.get());
         event.accept((ItemLike)ModItems.MUTANT_BRUTE_SPAWN_EGG.get());
         event.accept((ItemLike)ModItems.ROTTEN_MUTANT_SPAWN_EGG.get());
      }
   }

   @SubscribeEvent
   public void onServerStarting(ServerStartingEvent event) {
   }

   @EventBusSubscriber(modid = "mutantszombies", bus = Bus.MOD, value = Dist.CLIENT)
   public static class ClientModEvents {
      @SubscribeEvent
      public static void onClientSetup(FMLClientSetupEvent event) {
      }
   }
}
