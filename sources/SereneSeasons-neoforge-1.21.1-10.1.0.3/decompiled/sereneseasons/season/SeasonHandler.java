package sereneseasons.season;

import glitchcore.event.EventManager;
import glitchcore.event.TickEvent.Phase;
import glitchcore.event.player.PlayerEvent.JoinLevel;
import java.util.HashMap;
import java.util.function.Supplier;
import net.minecraft.core.Holder;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.Mth;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.saveddata.SavedData.Factory;
import net.minecraft.world.level.storage.DimensionDataStorage;
import sereneseasons.api.SSGameRules;
import sereneseasons.api.season.ISeasonState;
import sereneseasons.api.season.Season;
import sereneseasons.api.season.SeasonChangedEvent;
import sereneseasons.api.season.SeasonHelper;
import sereneseasons.init.ModConfig;
import sereneseasons.init.ModPackets;
import sereneseasons.init.ModTags;
import sereneseasons.network.SyncSeasonCyclePacket;

public class SeasonHandler implements SeasonHelper.ISeasonDataProvider {
   public static final HashMap<Level, Long> lastDayTimes = new HashMap<>();
   public static final HashMap<Level, Integer> updateTicks = new HashMap<>();
   public static final HashMap<ResourceKey<Level>, Integer> prevServerSeasonCycleTicks = new HashMap<>();

   public static void onLevelTick(glitchcore.event.TickEvent.Level event) {
      Level level = event.getLevel();
      if (event.getPhase() == Phase.START && !level.isClientSide() && ModConfig.seasons.isDimensionWhitelisted(level.dimension())) {
         long dayTime = level.getDayTime();
         long lastDayTime = lastDayTimes.getOrDefault(level, dayTime);
         lastDayTimes.put(level, dayTime);
         if (level.getGameRules().getBoolean(SSGameRules.RULE_DOSEASONCYCLE)) {
            if (!ModConfig.seasons.progressSeasonWhileOffline) {
               MinecraftServer server = level.getServer();
               if (server != null && server.getPlayerList().getPlayerCount() == 0) {
                  return;
               }
            }

            long difference = dayTime - lastDayTime;
            if (difference != 0L) {
               if (difference < 0L) {
                  difference += 24000L;
               }

               SeasonSavedData savedData = getSeasonSavedData(level);
               savedData.seasonCycleTicks = Mth.positiveModulo(savedData.seasonCycleTicks + (int)difference, SeasonTime.ZERO.getCycleDuration());
               int ticks = updateTicks.getOrDefault(level, 0);
               if (ticks >= 20) {
                  sendSeasonUpdate(level);
                  ticks %= 20;
               }

               updateTicks.put(level, ticks + 1);
               savedData.setDirty();
            }
         }
      }
   }

   public static void onJoinLevel(JoinLevel event) {
      if (event.getPlayer() instanceof ServerPlayer player) {
         Level level = player.level();
         SeasonSavedData savedData = getSeasonSavedData(level);
         ModPackets.HANDLER.sendToPlayer(new SyncSeasonCyclePacket(level.dimension(), savedData.seasonCycleTicks), player);
      }
   }

   public static void sendSeasonUpdate(Level level) {
      if (!level.isClientSide()) {
         SeasonSavedData savedData = getSeasonSavedData(level);
         SeasonTime newTime = new SeasonTime(savedData.seasonCycleTicks);
         SeasonTime prevTime = new SeasonTime(prevServerSeasonCycleTicks.computeIfAbsent(level.dimension(), key -> newTime.getSeasonCycleTicks()));
         Season.SubSeason prevSeason = prevTime.getSubSeason();
         Season.TropicalSeason prevTropicalSeason = prevTime.getTropicalSeason();
         Season.SubSeason newSeason = newTime.getSubSeason();
         Season.TropicalSeason newTropicalSeason = newTime.getTropicalSeason();
         prevServerSeasonCycleTicks.put(level.dimension(), newTime.getSeasonCycleTicks());
         if (!prevSeason.equals(newSeason)) {
            EventManager.fire(new SeasonChangedEvent.Standard(level, prevSeason, newSeason));
         }

         if (!prevTropicalSeason.equals(newTropicalSeason)) {
            EventManager.fire(new SeasonChangedEvent.Tropical(level, prevTropicalSeason, newTropicalSeason));
         }

         ModPackets.HANDLER.sendToAll(new SyncSeasonCyclePacket(level.dimension(), savedData.seasonCycleTicks), ((ServerLevel)level).getServer());
      }
   }

   public static SeasonSavedData getSeasonSavedData(Level w) {
      if (!w.isClientSide() && w instanceof ServerLevel world) {
         DimensionDataStorage saveDataManager = world.getChunkSource().getDataStorage();
         Supplier<SeasonSavedData> defaultSaveDataSupplier = () -> {
            SeasonSavedData savedData = new SeasonSavedData();
            int startingSeason = ModConfig.seasons.startingSubSeason;
            if (startingSeason == 0) {
               savedData.seasonCycleTicks = world.random.nextInt(12) * SeasonTime.ZERO.getSubSeasonDuration();
            }

            if (startingSeason > 0) {
               savedData.seasonCycleTicks = (startingSeason - 1) * SeasonTime.ZERO.getSubSeasonDuration();
            }

            savedData.setDirty();
            return savedData;
         };
         return (SeasonSavedData)saveDataManager.computeIfAbsent(new Factory(defaultSaveDataSupplier, SeasonSavedData::load, DataFixTypes.LEVEL), "seasons");
      } else {
         return null;
      }
   }

   @Override
   public ISeasonState getServerSeasonState(Level world) {
      SeasonSavedData savedData = getSeasonSavedData(world);
      return new SeasonTime(savedData.seasonCycleTicks);
   }

   @Override
   public ISeasonState getClientSeasonState(Level level) {
      int time = level != null ? SeasonHandlerClient.clientSeasonCycleTicks.getOrDefault(level.dimension(), 0) : 0;
      return new SeasonTime(time);
   }

   @Override
   public boolean usesTropicalSeasons(Holder<Biome> biome) {
      return biome.is(ModTags.Biomes.TROPICAL_BIOMES);
   }
}
