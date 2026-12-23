package com.macatmovie.livingwind.client;

import com.macatmovie.livingwind.client.compat.FwaWindMotion;
import com.macatmovie.livingwind.client.compat.GliderWindCompat;
import com.macatmovie.livingwind.compat.CreateAtmosphericsWindCompat;
import com.macatmovie.livingwind.compat.SableShelterCompat;
import com.macatmovie.livingwind.config.ClientWindConfig;
import com.macatmovie.livingwind.wind.EntityWindMotion;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.client.event.ClientTickEvent.Post;

public final class ClientWindEvents {
   private static int tickCounter;
   private static int shelterTickCounter;
   private static float smoothedExposure = 1.0F;

   private ClientWindEvents() {
   }

   public static void onClientTick(Post event) {
      Minecraft mc = Minecraft.getInstance();
      ClientLevel level = mc.level;
      Player player = mc.player;
      if (level == null || player == null) {
         WindAudioManager.reset();
         WindLeafSpawner.reset();
         WindStreakSpawner.reset();
         ClientWindState.reset();
         ClientBiomeWindCache.reset();
         WindShelter.clear();
         ParticleWaterProtection.clear();
         FwaWindMotion.reset();
         GliderWindCompat.reset();
         tickCounter = 0;
         shelterTickCounter = 0;
         smoothedExposure = 1.0F;
      } else if (ClientWindState.dimensionWindDisabled()) {
         WindAudioManager.reset();
         WindLeafSpawner.reset();
         WindStreakSpawner.reset();
         ClientWindState.setBiomeWeight(0.0F);
         ClientBiomeWindCache.reset();
         ClientWindState.tick();
         CreateAtmosphericsWindCompat.clientTick(level);
      } else {
         ClientBiomeWindCache.tick(level, player, tickCounter);
         ClientWindState.tick();
         ClientWindState.updateAltitude(player.getBlockY(), level.dimension() == Level.OVERWORLD);
         CreateAtmosphericsWindCompat.clientTick(level);
         tickCounter++;
         if (tickCounter % 20 == 1) {
            ParticleWindFilter.refresh();
         }

         WindShelter.configure(
            (Boolean)ClientWindConfig.REDUCE_WIND_INDOORS.get(),
            ((Double)ClientWindConfig.SHELTER_EFFECTIVENESS.get()).floatValue(),
            (Boolean)ClientWindConfig.SHELTER_LOW_COST.get()
         );
         WindShelter.setObserverPosition(player.getX(), player.getY(), player.getZ());
         if (!mc.isPaused()) {
            WindShelter.tick(level, ++shelterTickCounter);
         }

         ParticleWaterProtection.tick(level, tickCounter);
         if (!mc.isPaused() && (Boolean)ClientWindConfig.REDUCE_WIND_INDOORS.get() && shelterTickCounter % 5 == 0) {
            float target = WindShelter.playerExposure(level, player.blockPosition().above());
            if ((Boolean)ClientWindConfig.SABLE_SUBLEVEL_SHELTER.get()) {
               target = SableShelterCompat.playerExposure(level, player, target, ((Double)ClientWindConfig.SHELTER_EFFECTIVENESS.get()).floatValue());
            }

            smoothedExposure = smoothedExposure + (target - smoothedExposure) * 0.3F;
            ClientWindState.setExposure(smoothedExposure);
         } else if (!(Boolean)ClientWindConfig.REDUCE_WIND_INDOORS.get()) {
            smoothedExposure = 1.0F;
            ClientWindState.setExposure(1.0F);
         }

         if (!mc.isPaused()) {
            if (!GliderWindCompat.tickClientPlayer(player)) {
               EntityWindMotion.tickClientPlayer(player);
            }

            if (player.getVehicle() instanceof Boat boat && boat.getControllingPassenger() == player) {
               EntityWindMotion.tickClientBoat(boat);
            }

            AmbientWindParticles.tick(level, player);
            WindStreakSpawner.tick(level, player);
            WindLeafSpawner.tick(level, player);
            WindAudioManager.tick(level, player);
         }
      }
   }
}
