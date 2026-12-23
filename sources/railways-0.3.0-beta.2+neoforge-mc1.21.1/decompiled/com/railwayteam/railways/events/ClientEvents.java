package com.railwayteam.railways.events;

import com.railwayteam.railways.compat.create.MountedFuelTankSyncDeferral;
import com.railwayteam.railways.compat.create.MountedStorageSyncDeferral;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.bogey_menu.handler.BogeyMenuEventsHandler;
import com.railwayteam.railways.content.conductor.ConductorPossessionController;
import com.railwayteam.railways.content.custom_tracks.phantom.PhantomSpriteManager;
import com.railwayteam.railways.content.cycle_menu.TagCycleHandlerClient;
import com.railwayteam.railways.content.fuel.tank.FuelTankBlockEntity;
import com.railwayteam.railways.content.qol.TrackEdgePointHighlighter;
import com.railwayteam.railways.registry.CRKeys;
import com.railwayteam.railways.registry.CRPackets;
import com.railwayteam.railways.util.packet.ConfigureDevCapeC2SPacket;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.client.Minecraft;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.capability.templates.FluidTank;
import org.jetbrains.annotations.ApiStatus.Internal;

public class ClientEvents {
   @Internal
   public static boolean previousDevCapeSetting = false;

   public static void onClientTickStart(Minecraft mc) {
      CRKeys.fixBinds();
      PhantomSpriteManager.tick(mc);
      MountedStorageSyncDeferral.clientTick(mc);
      MountedFuelTankSyncDeferral.clientTick(mc, (be, fluid) -> {
         if (be instanceof FuelTankBlockEntity tank) {
            FluidTank inv = tank.getTankInventory();
            inv.setFluid(fluid);
            float fillLevel = (float)inv.getFluidAmount() / inv.getCapacity();
            if (tank.getFluidLevel() == null) {
               tank.setFluidLevel(LerpedFloat.linear().startWithValue(fillLevel));
            }

            tank.getFluidLevel().chase(fillLevel, 0.5, Chaser.EXP);
            return true;
         } else {
            return false;
         }
      });
      if (isGameActive()) {
         BogeyMenuEventsHandler.clientTick();
         TagCycleHandlerClient.clientTick();
         ConductorPossessionController.onClientTick(mc, true);
         TrackEdgePointHighlighter.clientTick(mc);
      }
   }

   public static void onClientTickEnd(Minecraft mc) {
      if (isGameActive()) {
         ConductorPossessionController.onClientTick(mc, false);
      }
   }

   public static void onClientWorldLoad(Level level) {
      PhantomSpriteManager.firstRun = true;
   }

   public static void onClientJoinedServer(Minecraft mc) {
      previousDevCapeSetting = (Boolean)CRConfigs.client().useDevCape.get();
      CRPackets.PACKETS.send(new ConfigureDevCapeC2SPacket(previousDevCapeSetting));
   }

   protected static boolean isGameActive() {
      return Minecraft.getInstance().level != null && Minecraft.getInstance().player != null;
   }

   public static void onKeyInput(int key, boolean pressed) {
      if (Minecraft.getInstance().screen == null) {
         BogeyMenuEventsHandler.onKeyInput(key, pressed);
         if (Minecraft.getInstance().screen == null) {
            TagCycleHandlerClient.onKeyInput(key, pressed);
         }
      }
   }

   public static void onTagsUpdated() {
      TagCycleHandlerClient.onTagsUpdated();
   }
}
