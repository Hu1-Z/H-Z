package com.railwayteam.railways.neoforge.events;

import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.content.conductor.ConductorPossessionController;
import com.railwayteam.railways.content.fuel.LiquidFuelManager;
import com.railwayteam.railways.events.CommonEvents;
import com.railwayteam.railways.registry.CREntities;
import com.railwayteam.railways.registry.neoforge.CRBlockEntitiesImpl;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.FluidHandler;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.event.AddReloadListenerEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent;
import net.neoforged.neoforge.event.TagsUpdatedEvent.UpdateCause;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerChangeGameModeEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Pre;

@EventBusSubscriber
public class CommonEventsForge {
   @SubscribeEvent
   public static void onWorldTick(Pre event) {
      CommonEvents.onWorldTickStart(event.getLevel());
   }

   @SubscribeEvent
   public static void onPlayerLogin(PlayerLoggedInEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         CommonEvents.onPlayerJoin(player);
      }
   }

   @SubscribeEvent
   public static void onRegisterCapabilities(RegisterCapabilitiesEvent event) {
      event.registerBlockEntity(FluidHandler.BLOCK, (BlockEntityType)CRBlockEntitiesImpl.FUEL_TANK.get(), (be, side) -> be.getFluidHandler(side));
      event.registerBlockEntity(FluidHandler.BLOCK, (BlockEntityType)CRBlockEntitiesImpl.PORTABLE_FUEL_INTERFACE.get(), (be, side) -> be.getFluidHandler(side));
      event.registerEntity(ItemHandler.ENTITY, (EntityType)CREntities.CONDUCTOR.get(), (entity, context) -> new ConductorItemHandler(entity));
   }

   @SubscribeEvent
   public static void onGameModeChange(PlayerChangeGameModeEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         ConductorEntity conductor = ConductorPossessionController.getPossessingConductor(player);
         if (conductor != null) {
            conductor.stopViewing(player);
         }
      }
   }

   @SubscribeEvent
   public static void onTagsUpdated(TagsUpdatedEvent event) {
      if (event.getUpdateCause() == UpdateCause.SERVER_DATA_LOAD) {
         CommonEvents.onTagsUpdated();
      }
   }

   @SubscribeEvent
   public static void addReloadListeners(AddReloadListenerEvent event) {
      event.addListener(LiquidFuelManager.ReloadListener.INSTANCE);
   }
}
