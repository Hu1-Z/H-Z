package net.luckystudio.cozyhome;

import java.util.List;
import net.luckystudio.cozyhome.block.ModBlocks;
import net.luckystudio.cozyhome.block.util.ModBlockEntityTypes;
import net.luckystudio.cozyhome.components.ModDataComponents;
import net.luckystudio.cozyhome.entity.ModEntities;
import net.luckystudio.cozyhome.item.ModItemGroups;
import net.luckystudio.cozyhome.item.ModItems;
import net.luckystudio.cozyhome.screen.ModScreenHandlers;
import net.luckystudio.cozyhome.util.ModFlammableBlocks;
import net.luckystudio.cozyhome.util.ModFuels;
import net.luckystudio.cozyhome.util.ModSoundEvents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.npc.VillagerProfession;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.trading.ItemCost;
import net.minecraft.world.item.trading.MerchantOffer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.fml.loading.FMLEnvironment;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.village.VillagerTradesEvent;
import net.neoforged.neoforge.event.village.WandererTradesEvent;
import net.neoforged.neoforge.registries.RegisterEvent;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

@Mod("cozyhome")
public class CozyHome {
   public static final String MOD_ID = "cozyhome";
   public static final Logger LOGGER = LoggerFactory.getLogger("cozyhome");

   public CozyHome(IEventBus modEventBus) {
      modEventBus.addListener(this::registerContent);
      modEventBus.addListener(this::commonSetup);
      NeoForge.EVENT_BUS.addListener(this::addVillagerTrades);
      NeoForge.EVENT_BUS.addListener(this::addWanderingTraderTrades);
      if (FMLEnvironment.dist == Dist.CLIENT) {
         CozyHomeClient.init(modEventBus);
      }
   }

   private void registerContent(RegisterEvent event) {
      if (event.getRegistryKey().equals(Registries.BLOCK)) {
         ModBlocks.onRegister(event);
      }

      if (event.getRegistryKey().equals(Registries.ITEM)) {
         ModItems.onRegister(event);
         ModBlocks.onRegister(event);
      }

      if (event.getRegistryKey().equals(Registries.ENTITY_TYPE)) {
         ModEntities.onRegister(event);
      }

      if (event.getRegistryKey().equals(Registries.BLOCK_ENTITY_TYPE)) {
         ModBlockEntityTypes.onRegister(event);
      }

      if (event.getRegistryKey().equals(Registries.CREATIVE_MODE_TAB)) {
         ModItemGroups.onRegister(event);
      }

      if (event.getRegistryKey().equals(Registries.MENU)) {
         ModScreenHandlers.onRegister(event);
      }

      if (event.getRegistryKey().equals(Registries.SOUND_EVENT)) {
         ModSoundEvents.onRegister(event);
      }

      if (event.getRegistryKey().equals(Registries.DATA_COMPONENT_TYPE)) {
         ModDataComponents.onRegister(event);
      }
   }

   private void commonSetup(FMLCommonSetupEvent event) {
      event.enqueueWork(() -> {
         ModFuels.registerFuels();
         ModFlammableBlocks.registerFlammables();
      });
   }

   private void addVillagerTrades(VillagerTradesEvent event) {
      if (event.getType() == VillagerProfession.CARTOGRAPHER) {
         ((List)event.getTrades().get(5))
            .add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 26), new ItemStack(ModBlocks.TELESCOPE, 1), 2, 5, 0.5F));
      }
   }

   private void addWanderingTraderTrades(WandererTradesEvent event) {
      event.getGenericTrades()
         .add((entity, random) -> new MerchantOffer(new ItemCost(Items.EMERALD, 6), new ItemStack(ModItems.TRADER_CUSHION, 1), 8, 5, 0.5F));
   }

   public static ResourceLocation id(String path) {
      return ResourceLocation.fromNamespaceAndPath("cozyhome", path);
   }
}
