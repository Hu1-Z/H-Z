package com.tryken.trydeas_meleez;

import com.mojang.logging.LogUtils;
import com.tryken.trydeas_meleez.block.ModBlocks;
import com.tryken.trydeas_meleez.block.entity.ModBlockEntities;
import com.tryken.trydeas_meleez.client.ClientSetup;
import com.tryken.trydeas_meleez.client.screen.InventorTableScreen;
import com.tryken.trydeas_meleez.config.ModConfig;
import com.tryken.trydeas_meleez.container.ModMenuTypes;
import com.tryken.trydeas_meleez.creativemodetab.ModCreativeModeTabs;
import com.tryken.trydeas_meleez.effect.ModEffects;
import com.tryken.trydeas_meleez.entity.ModEntities;
import com.tryken.trydeas_meleez.event.ModEvents;
import com.tryken.trydeas_meleez.item.ModItems;
import com.tryken.trydeas_meleez.network.PacketSyncRecipesS2C;
import com.tryken.trydeas_meleez.particle.ModParticles;
import com.tryken.trydeas_meleez.recipe.GuiRecipeLoader;
import com.tryken.trydeas_meleez.recipe.ModRecipes;
import com.tryken.trydeas_meleez.util.WeaponList;
import com.tryken.trydeas_meleez.util.WeaponRarityHelper;
import com.tryken.trydeas_meleez.weapon.ModWeapons;
import com.tryken.trydeas_meleez.weapon.ModWeaponsGeckolib;
import java.nio.file.Path;
import java.util.Optional;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PathPackResources.PathResourcesSupplier;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.fml.event.lifecycle.FMLCommonSetupEvent;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.event.AddPackFindersEvent;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.OnDatapackSyncEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.server.ServerStartingEvent;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.registries.RegisterEvent;
import net.neoforged.neoforgespi.locating.IModFile;
import org.slf4j.Logger;

@Mod("trydeas_meleez")
public class ModMain {
   public static final String MOD_ID = "trydeas_meleez";
   public static final Logger LOGGER = LogUtils.getLogger();

   public ModMain(IEventBus modEventBus, ModContainer modContainer) {
      NeoForge.EVENT_BUS.register(this);
      WeaponRarityHelper.init();
      ModWeapons.register(modEventBus);
      ModWeaponsGeckolib.register(modEventBus);
      ModCreativeModeTabs.register(modEventBus);
      ModItems.register(modEventBus);
      ModBlocks.register(modEventBus);
      ModBlockEntities.register(modEventBus);
      ModEntities.register(modEventBus);
      ModRecipes.register(modEventBus);
      ModMenuTypes.register(modEventBus);
      ModEffects.register(modEventBus);
      ModParticles.register(modEventBus);
      modEventBus.addListener(this::onRegisterScreens);
      modEventBus.addListener(ClientSetup::onClientSetup);
      modEventBus.addListener(this::setup);
      modEventBus.addListener(this::onRegisterEvent);
      modEventBus.addListener(this::addPackFinders);
      modEventBus.addListener(ClientSetup::onRegisterAdditionalModels);
      modEventBus.addListener(ClientSetup::onRegisterParticles);
      modEventBus.addListener(ClientSetup::onRegisterRenderers);
      NeoForge.EVENT_BUS.register(ModEvents.class);
      modContainer.registerConfig(Type.COMMON, ModConfig.SPEC, "trydeas_meleez-common.toml");
   }

   private void setup(FMLCommonSetupEvent event) {
   }

   private void onRegisterEvent(RegisterEvent event) {
      if (event.getRegistryKey().equals(Registries.ITEM)) {
         WeaponList.registerWeapons();
      }
   }

   private void onRegisterScreens(RegisterMenuScreensEvent event) {
      event.register((MenuType)ModMenuTypes.INVENTOR_TABLE_CONTAINER.get(), InventorTableScreen::new);
   }

   public void addPackFinders(AddPackFindersEvent event) {
      if (event.getPackType() == PackType.CLIENT_RESOURCES) {
         IModFile modFile = ModList.get().getModFileById("trydeas_meleez").getFile();
         Path resourcePath = modFile.findResource(new String[]{"resourcepacks/Real Size"});
         PackLocationInfo locationInfo = new PackLocationInfo(
            "trydeas_meleez:real_size", Component.literal("Trydeas: Meleez - Real Size"), PackSource.BUILT_IN, Optional.empty()
         );
         ResourcesSupplier resourcesSupplier = new PathResourcesSupplier(resourcePath);
         PackSelectionConfig selectionConfig = new PackSelectionConfig(false, Position.TOP, false);
         Pack pack = Pack.readMetaAndCreate(locationInfo, resourcesSupplier, PackType.CLIENT_RESOURCES, selectionConfig);
         if (pack != null) {
            event.addRepositorySource(packConsumer -> packConsumer.accept(pack));
         }
      }
   }

   @SubscribeEvent
   public void onAddReloadListeners(AddReloadListenerEvent event) {
      event.addListener(new GuiRecipeLoader());
   }

   @SubscribeEvent
   public void onPlayerJoin(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer serverPlayer) {
         PacketDistributor.sendToPlayer(serverPlayer, PacketSyncRecipesS2C.create(), new CustomPacketPayload[0]);
      }
   }

   @SubscribeEvent
   public void onDatapackSync(OnDatapackSyncEvent event) {
      if (event.getPlayer() != null) {
         PacketDistributor.sendToPlayer(event.getPlayer(), PacketSyncRecipesS2C.create(), new CustomPacketPayload[0]);
      } else {
         for (ServerPlayer player : event.getPlayerList().getPlayers()) {
            PacketDistributor.sendToPlayer(player, PacketSyncRecipesS2C.create(), new CustomPacketPayload[0]);
         }
      }
   }

   @SubscribeEvent
   public void onServerStarting(ServerStartingEvent event) {
      LOGGER.info("Trydeas: Meleez 1.5.0 initialized.");
   }
}
