package com.vinlanx.explosionoverhaul;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import com.mojang.serialization.DataResult;
import java.io.ByteArrayInputStream;
import java.io.DataInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.RandomAccessFile;
import java.io.Reader;
import java.io.Writer;
import java.lang.reflect.Type;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.LongAdder;
import java.util.stream.Collectors;
import java.util.stream.Stream;
import java.util.zip.GZIPInputStream;
import java.util.zip.InflaterInputStream;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.NbtOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.PalettedContainer.Strategy;
import net.minecraft.world.level.storage.LevelResource;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedInEvent;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.level.BlockEvent.BreakEvent;
import net.neoforged.neoforge.event.level.BlockEvent.EntityPlaceEvent;
import net.neoforged.neoforge.event.level.ChunkEvent.Load;
import net.neoforged.neoforge.event.level.ChunkEvent.Unload;
import net.neoforged.neoforge.event.server.ServerStartedEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

@EventBusSubscriber
public class BlockIndexManager {
   private static volatile MinecraftServer currentServer;
   private static final Map<ResourceKey<Level>, ConcurrentHashMap<Long, Set<Long>>> indexByDimension = new ConcurrentHashMap<>();
   private static final ConcurrentLinkedQueue<BlockIndexManager.ScanTask> chunkScanQueue = new ConcurrentLinkedQueue<>();
   private static final Map<ResourceKey<Level>, Set<Long>> pendingChunkKeys = new ConcurrentHashMap<>();
   public static volatile boolean ENABLED = true;
   private static final boolean SCAN_ONLY_ON_START = true;
   private static volatile boolean INITIAL_SCAN_ENQUEUED = false;
   private static volatile int totalChunksToScan = 0;
   private static volatile int chunksScanned = 0;
   private static volatile boolean scanningComplete = false;
   private static volatile boolean abortCurrentScan = false;
   private static volatile int lampsFound = 0;
   private static volatile int dripstonesFound = 0;
   private static volatile int glassBlocksFound = 0;
   private static volatile ResourceKey<Level> lastScannedDimension = null;
   private static volatile boolean waitingForUserInput = false;
   private static volatile ServerLevel pendingScanLevel = null;
   private static volatile ResourceKey<Level> currentScannedWorld = null;
   private static volatile boolean isSingleplayer = false;
   private static volatile boolean serverScanPromptShown = false;
   private static volatile boolean serverScanDecisionMade = false;
   private static volatile boolean isRescanMode = false;
   private static volatile ServerPlayer rescanRequestingPlayer = null;
   private static volatile boolean userDeclinedScan = false;
   private static volatile boolean waitingForLoadDecision = false;
   private static volatile boolean hasSaveFile = false;
   private static volatile String currentWorldId = null;
   private static final List<String> DEFAULT_REINFORCED_GLASS_BLACKLIST = List.of(
      "securitycraft:reinforced_white_stained_glass",
      "securitycraft:reinforced_orange_stained_glass",
      "securitycraft:reinforced_magenta_stained_glass",
      "securitycraft:reinforced_light_blue_stained_glass",
      "securitycraft:reinforced_yellow_stained_glass",
      "securitycraft:reinforced_lime_stained_glass",
      "securitycraft:reinforced_pink_stained_glass",
      "securitycraft:reinforced_gray_stained_glass",
      "securitycraft:reinforced_light_gray_stained_glass",
      "securitycraft:reinforced_cyan_stained_glass",
      "securitycraft:reinforced_purple_stained_glass",
      "securitycraft:reinforced_blue_stained_glass",
      "securitycraft:reinforced_brown_stained_glass",
      "securitycraft:reinforced_green_stained_glass",
      "securitycraft:reinforced_red_stained_glass",
      "securitycraft:reinforced_black_stained_glass",
      "securitycraft:reinforced_white_stained_glass_pane",
      "securitycraft:reinforced_orange_stained_glass_pane",
      "securitycraft:reinforced_magenta_stained_glass_pane",
      "securitycraft:reinforced_light_blue_stained_glass_pane",
      "securitycraft:reinforced_yellow_stained_glass_pane",
      "securitycraft:reinforced_lime_stained_glass_pane",
      "securitycraft:reinforced_pink_stained_glass_pane",
      "securitycraft:reinforced_gray_stained_glass_pane",
      "securitycraft:reinforced_light_gray_stained_glass_pane",
      "securitycraft:reinforced_cyan_stained_glass_pane",
      "securitycraft:reinforced_purple_stained_glass_pane",
      "securitycraft:reinforced_blue_stained_glass_pane",
      "securitycraft:reinforced_brown_stained_glass_pane",
      "securitycraft:reinforced_green_stained_glass_pane",
      "securitycraft:reinforced_red_stained_glass_pane",
      "securitycraft:reinforced_black_stained_glass_pane",
      "securitycraft:reinforced_glass",
      "securitycraft:reinforced_glass_pane",
      "create_tank_defenses:titanium_morning_reinforced_blast_glass",
      "mofus_better_end_:reinforced_glass",
      "crusty_chunks:reinforced_glass",
      "createnuclear:reinforced_glass",
      "mekanismgenerators:reactor_glass",
      "mekanism:structural_glass"
   );
   private static final Path MOD_CONFIG_DIRECTORY = Paths.get("config", "explosionoverhaul");
   private static final Path GLASS_BLACKLIST_FILE = MOD_CONFIG_DIRECTORY.resolve("GlassBlacklist.json");
   private static final CopyOnWriteArrayList<String> GLASS_BLACKLIST = new CopyOnWriteArrayList<>(DEFAULT_REINFORCED_GLASS_BLACKLIST);
   private static final AtomicReference<Set<String>> GLASS_BLACKLIST_LOOKUP = new AtomicReference<>(new HashSet<>(DEFAULT_REINFORCED_GLASS_BLACKLIST));

   private static ConcurrentHashMap<Long, Set<Long>> getOrCreateDimIndex(ServerLevel level) {
      ResourceKey<Level> dim = level.dimension();
      return indexByDimension.computeIfAbsent(dim, k -> new ConcurrentHashMap<>());
   }

   private static Set<Long> getOrCreatePendingSet(ServerLevel level) {
      ResourceKey<Level> dim = level.dimension();
      return pendingChunkKeys.computeIfAbsent(dim, k -> Collections.newSetFromMap(new ConcurrentHashMap<>()));
   }

   private static long chunkKey(ChunkPos cp) {
      return cp.x & 4294967295L | (cp.z & 4294967295L) << 32;
   }

   private static long packPos(BlockPos pos) {
      return pos.asLong();
   }

   private static BlockPos unpackPos(long packed) {
      return BlockPos.of(packed);
   }

   public static int getTotalChunksToScan() {
      return totalChunksToScan;
   }

   public static int getChunksScanned() {
      return chunksScanned;
   }

   public static float getScanProgress() {
      return totalChunksToScan == 0 ? 1.0F : Math.min(1.0F, (float)chunksScanned / totalChunksToScan);
   }

   public static boolean isScanningComplete() {
      return scanningComplete;
   }

   public static int getLampsFound() {
      return lampsFound;
   }

   public static int getDripstonesFound() {
      return dripstonesFound;
   }

   public static int getGlassBlocksFound() {
      return glassBlocksFound;
   }

   private static void clearScanDataSilent() {
      indexByDimension.clear();
      chunkScanQueue.clear();
      pendingChunkKeys.clear();
      totalChunksToScan = 0;
      chunksScanned = 0;
      scanningComplete = false;
      currentScannedWorld = null;
      lastScannedDimension = null;
      lampsFound = 0;
      dripstonesFound = 0;
      glassBlocksFound = 0;
   }

   private static void clearScanData() {
      clearScanDataSilent();
      sendProgressUpdate();
      ExplosionOverhaul.LOGGER.info("BlockIndexManager: cleared all scan data for world switch");
   }

   private static void clearAndSaveData() {
      if (!indexByDimension.isEmpty() && scanningComplete) {
         try {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
               saveIndexData(server);
               ExplosionOverhaul.LOGGER.info("BlockIndexManager: saved data before clearing");
            }
         } catch (Exception e) {
            ExplosionOverhaul.LOGGER.warn("Failed to save data before clearing: {}", e.getMessage());
         }
      }

      clearScanData();
   }

   private static void startSingleplayerScan(ServerLevel level) {
      ExplosionOverhaul.LOGGER.info("BlockIndexManager: starting singleplayer scan for ALL dimensions");
      clearScanDataSilent();
      MinecraftServer server = level.getServer();
      scanExistingChunksOnServer(server);
   }

   private static void startServerScan(MinecraftServer server) {
      ExplosionOverhaul.LOGGER.info("BlockIndexManager: starting server-wide scan for all dimensions");
      clearScanDataSilent();
      scanExistingChunksOnServer(server);
   }

   private static void scanSingleWorld(ServerLevel level) {
      try {
         chunksScanned = 0;
         scanningComplete = false;
         lastScannedDimension = level.dimension();
         lampsFound = 0;
         dripstonesFound = 0;
         glassBlocksFound = 0;
         String dimensionName = level.dimension().location().toString();
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: scanning existing chunks in world: {}", dimensionName);
         Set<ChunkPos> existingChunks = getAllExistingChunks(level);
         totalChunksToScan = existingChunks.size();
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: found {} chunks to scan", totalChunksToScan);
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: using safe server-thread scanning for live chunks");
         scanWithSingleThread(level, existingChunks);
      } catch (Exception ex) {
         ExplosionOverhaul.LOGGER.warn("BlockIndexManager: failed to start scan: {}", ex.toString());
      }
   }

   private static void scanWithSingleThread(ServerLevel level, Set<ChunkPos> existingChunks) {
      for (ChunkPos cp : existingChunks) {
         chunkScanQueue.add(new BlockIndexManager.ScanTask(level.dimension(), cp));
      }

      sendProgressUpdate();
   }

   private static Set<ChunkPos> getAllExistingChunks(ServerLevel level) {
      Set<ChunkPos> existingChunks = Collections.newSetFromMap(new ConcurrentHashMap<>());

      try {
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: scanning for all existing chunks...");
         MinecraftServer server = level.getServer();
         String dimPath = level.dimension().location().getPath();
         Path worldPath = server.getWorldPath(LevelResource.ROOT);
         Path regionPath;
         if ("overworld".equals(dimPath)) {
            regionPath = worldPath.resolve("region");
         } else if ("the_nether".equals(dimPath)) {
            regionPath = worldPath.resolve("DIM-1").resolve("region");
         } else if ("the_end".equals(dimPath)) {
            regionPath = worldPath.resolve("DIM1").resolve("region");
         } else {
            regionPath = worldPath.resolve("dimensions")
               .resolve(level.dimension().location().getNamespace())
               .resolve(level.dimension().location().getPath())
               .resolve("region");
         }

         ExplosionOverhaul.LOGGER.info("BlockIndexManager: scanning region files in: {}", regionPath);
         if (Files.exists(regionPath)) {
            try (Stream<Path> regionFiles = Files.list(regionPath)) {
               List<Path> mcaFiles = regionFiles.filter(path -> path.toString().endsWith(".mca")).collect(Collectors.toList());
               ExplosionOverhaul.LOGGER.info("BlockIndexManager: found {} .mca files in region directory", mcaFiles.size());
               mcaFiles.parallelStream()
                  .forEach(
                     regionFile -> {
                        try {
                           String fileName = regionFile.getFileName().toString();
                           if (fileName.startsWith("r.") && fileName.endsWith(".mca")) {
                              String[] parts = fileName.substring(2, fileName.length() - 4).split("\\.");
                              if (parts.length == 2) {
                                 int regionX = Integer.parseInt(parts[0]);
                                 int regionZ = Integer.parseInt(parts[1]);
                                 int chunksInThisRegion = 0;

                                 try (InputStream is = Files.newInputStream(regionFile)) {
                                    byte[] header = new byte[4096];
                                    int bytesRead = is.read(header);
                                    if (bytesRead >= 4096) {
                                       for (int i = 0; i < 1024; i++) {
                                          int offset = i * 4;
                                          int chunkOffset = (header[offset] & 255) << 16 | (header[offset + 1] & 255) << 8 | header[offset + 2] & 255;
                                          if (chunkOffset > 0) {
                                             int cx = i % 32;
                                             int cz = i / 32;
                                             int chunkX = regionX * 32 + cx;
                                             int chunkZ = regionZ * 32 + cz;
                                             ChunkPos cp = new ChunkPos(chunkX, chunkZ);
                                             existingChunks.add(cp);
                                             chunksInThisRegion++;
                                          }
                                       }
                                    }
                                 } catch (Exception readEx) {
                                    ExplosionOverhaul.LOGGER.warn("BlockIndexManager: failed to read region file {}: {}", fileName, readEx.getMessage());

                                    for (int cx = 0; cx < 32; cx++) {
                                       for (int cz = 0; cz < 32; cz++) {
                                          int chunkX = regionX * 32 + cx;
                                          int chunkZ = regionZ * 32 + cz;
                                          ChunkPos cp = new ChunkPos(chunkX, chunkZ);
                                          existingChunks.add(cp);
                                          chunksInThisRegion++;
                                       }
                                    }
                                 }

                                 ExplosionOverhaul.LOGGER
                                    .info(
                                       "BlockIndexManager: region {},{} - found {} existing chunks (read from .mca header)",
                                       new Object[]{regionX, regionZ, chunksInThisRegion}
                                    );
                              }
                           }
                        } catch (Exception e) {
                           ExplosionOverhaul.LOGGER.warn("BlockIndexManager: failed to parse region file {}: {}", regionFile.getFileName(), ex.getMessage());
                        }
                     }
                  );
            }

            ExplosionOverhaul.LOGGER.info("BlockIndexManager: scanned region files and found {} existing chunks", existingChunks.size());
         } else {
            ExplosionOverhaul.LOGGER.warn("BlockIndexManager: region directory not found: {}", regionPath);
         }
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.error("BlockIndexManager: failed to scan world storage: {}", e.getMessage());
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: using fallback - estimate chunks from .mca files");

         try {
            String dimPath = level.dimension().location().getPath();
            MinecraftServer server = level.getServer();
            Path worldPath = server.getWorldPath(LevelResource.ROOT);
            Path regionPath;
            if ("overworld".equals(dimPath)) {
               regionPath = worldPath.resolve("region");
            } else if ("the_nether".equals(dimPath)) {
               regionPath = worldPath.resolve("DIM-1").resolve("region");
            } else if ("the_end".equals(dimPath)) {
               regionPath = worldPath.resolve("DIM1").resolve("region");
            } else {
               regionPath = worldPath.resolve("dimensions")
                  .resolve(level.dimension().location().getNamespace())
                  .resolve(level.dimension().location().getPath())
                  .resolve("region");
            }

            if (Files.exists(regionPath)) {
               try (Stream<Path> regionFiles = Files.list(regionPath)) {
                  regionFiles.filter(path -> path.toString().endsWith(".mca")).forEach(regionFile -> {
                     String fileName = regionFile.getFileName().toString();
                     if (fileName.startsWith("r.") && fileName.endsWith(".mca")) {
                        String[] parts = fileName.substring(2, fileName.length() - 4).split("\\.");
                        if (parts.length == 2) {
                           int regionX = Integer.parseInt(parts[0]);
                           int regionZ = Integer.parseInt(parts[1]);

                           for (int cx = 0; cx < 32; cx++) {
                              for (int cz = 0; cz < 32; cz++) {
                                 int chunkX = regionX * 32 + cx;
                                 int chunkZ = regionZ * 32 + cz;
                                 ChunkPos cp = new ChunkPos(chunkX, chunkZ);
                                 existingChunks.add(cp);
                              }
                           }

                           ExplosionOverhaul.LOGGER.info("BlockIndexManager: fallback added ~1024 chunks from region {},{}", regionX, regionZ);
                        }
                     }
                  });
               }

               ExplosionOverhaul.LOGGER.info("BlockIndexManager: fallback found {} estimated chunks", existingChunks.size());
            }
         } catch (Exception fallbackEx) {
            ExplosionOverhaul.LOGGER.error("BlockIndexManager: fallback also failed: {}", fallbackEx.getMessage());
         }
      }

      return existingChunks;
   }

   private static void saveIndexDataAfterScan(MinecraftServer server) {
      try {
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: Starting auto-save after scan completion...");
         saveIndexData(server);
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("Failed to auto-save scan data: {}", e.getMessage());
         e.printStackTrace();
      }
   }

   private static void sendProgressUpdate() {
      try {
         ExplosionOverhaul.LOGGER
            .debug(
               "sendProgressUpdate: {}/{} chunks, complete={}, L:{} D:{} G:{}",
               new Object[]{chunksScanned, totalChunksToScan, scanningComplete, lampsFound, dripstonesFound, glassBlocksFound}
            );
         if (scanningComplete) {
            ExplosionOverhaul.LOGGER
               .info(
                  "BlockIndexManager: sending final progress update to OP players - {}/{} chunks, lamps={}, dripstones={}, glass={}",
                  new Object[]{chunksScanned, totalChunksToScan, lampsFound, dripstonesFound, glassBlocksFound}
               );
         }

         ScanProgressPacket packet = new ScanProgressPacket(totalChunksToScan, chunksScanned, scanningComplete, lampsFound, dripstonesFound, glassBlocksFound);
         MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
         if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
               if (isPlayerAuthorized(player)) {
                  PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
               }
            }
         }
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("Failed to send scan progress update: {}", e.getMessage());
      }
   }

   private static void sendMultiThreadProgressUpdate(int currentProcessed, int currentLamps, int currentDripstones, int currentGlass) {
      try {
         ScanProgressPacket packet = new ScanProgressPacket(totalChunksToScan, currentProcessed, false, currentLamps, currentDripstones, currentGlass);
         MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
         if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
               if (isPlayerAuthorized(player)) {
                  PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
               }
            }
         }
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("Failed to send multi-thread progress update: {}", e.getMessage());
      }
   }

   private static void sendScanPromptPacket(ServerPlayer player) {
      try {
         ScanPromptPacket packet = new ScanPromptPacket(true);
         PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
         ExplosionOverhaul.LOGGER.info("Sent scan prompt to authorized player: {}", player.getName().getString());
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("Failed to send scan prompt: {}", e.getMessage());
      }
   }

   public static void startManualScan() {
      if (isChunkScanningDisabled()) {
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: manual scan cancelled - chunk scanning is disabled in config");
         cancelManualScan();
      } else {
         if (waitingForUserInput && pendingScanLevel != null) {
            waitingForUserInput = false;
            serverScanDecisionMade = true;
            userDeclinedScan = false;
            if (isRescanMode) {
               ExplosionOverhaul.LOGGER.info("BlockIndexManager: clearing data for rescan as user confirmed");
               clearScanDataSilent();

               try {
                  MinecraftServer server = pendingScanLevel.getServer();
                  Path saveFile = getSaveFilePath(server);
                  if (Files.exists(saveFile)) {
                     Files.delete(saveFile);
                     ExplosionOverhaul.LOGGER.info("BlockIndexManager: deleted old save file for rescan");
                  }
               } catch (Exception e) {
                  ExplosionOverhaul.LOGGER.warn("Failed to delete old save file: {}", e.getMessage());
               }
            }

            if (!isSingleplayer && !isRescanMode) {
               startServerScan(pendingScanLevel.getServer());
            } else {
               startSingleplayerScan(pendingScanLevel);
            }

            ServerPlayer requestingPlayer = rescanRequestingPlayer;
            pendingScanLevel = null;
            isRescanMode = false;
            rescanRequestingPlayer = null;

            try {
               if (requestingPlayer != null && requestingPlayer.isAlive()) {
                  ScanPromptPacket packet = new ScanPromptPacket(false);
                  PacketHandler.INSTANCE.send(PacketHandler.player(requestingPlayer), packet);
               } else {
                  MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
                  if (server != null) {
                     for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                        if (isPlayerAuthorized(player)) {
                           ScanPromptPacket packet = new ScanPromptPacket(false);
                           PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
                        }
                     }
                  }
               }
            } catch (Exception e) {
               ExplosionOverhaul.LOGGER.warn("Failed to hide scan prompt: {}", e.getMessage());
            }
         }
      }
   }

   public static void loadExistingData() {
      if (waitingForLoadDecision && pendingScanLevel != null) {
         waitingForLoadDecision = false;
         serverScanDecisionMade = true;
         MinecraftServer server = pendingScanLevel.getServer();
         boolean loaded = loadIndexData(server);
         if (loaded) {
            ExplosionOverhaul.LOGGER.info("BlockIndexManager: Successfully loaded existing scan data");
            sendProgressUpdate();

            try {
               MinecraftServer currentServer = ServerLifecycleHooks.getCurrentServer();
               if (currentServer != null) {
                  for (ServerPlayer serverPlayer : currentServer.getPlayerList().getPlayers()) {
                     if (isPlayerAuthorized(serverPlayer)) {
                        ScanLoadPromptPacket packet = new ScanLoadPromptPacket(false);
                        PacketHandler.INSTANCE.send(PacketHandler.player(serverPlayer), packet);
                        ExplosionOverhaul.LOGGER.debug("Hidden load prompt for authorized player: {}", serverPlayer.getName().getString());
                     }
                  }
               }
            } catch (Exception e) {
               ExplosionOverhaul.LOGGER.warn("Failed to hide load prompt: {}", e.getMessage());
            }
         } else {
            ExplosionOverhaul.LOGGER.warn("BlockIndexManager: Failed to load existing data, falling back to new scan");
            startNewScan();
         }

         pendingScanLevel = null;
      }
   }

   public static void startNewScan() {
      if (waitingForLoadDecision && pendingScanLevel != null) {
         waitingForLoadDecision = false;
         serverScanDecisionMade = true;
         userDeclinedScan = false;

         try {
            MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
            if (server != null) {
               for (ServerPlayer serverPlayer : server.getPlayerList().getPlayers()) {
                  if (isPlayerAuthorized(serverPlayer)) {
                     ScanLoadPromptPacket hideLoadPacket = new ScanLoadPromptPacket(false);
                     PacketHandler.INSTANCE.send(PacketHandler.player(serverPlayer), hideLoadPacket);
                     ScanPromptPacket showScanPacket = new ScanPromptPacket(true);
                     PacketHandler.INSTANCE.send(PacketHandler.player(serverPlayer), showScanPacket);
                     ExplosionOverhaul.LOGGER.debug("Switched prompts for authorized player: {}", serverPlayer.getName().getString());
                  }
               }
            }
         } catch (Exception e) {
            ExplosionOverhaul.LOGGER.warn("Failed to switch prompts: {}", e.getMessage());
         }

         waitingForUserInput = true;
         serverScanDecisionMade = false;
      }
   }

   public static void cancelManualScan() {
      if (waitingForUserInput) {
         waitingForUserInput = false;
         serverScanDecisionMade = true;
         userDeclinedScan = true;
         pendingScanLevel = null;
         ServerPlayer requestingPlayer = rescanRequestingPlayer;
         isRescanMode = false;
         rescanRequestingPlayer = null;
         chunkScanQueue.clear();
         totalChunksToScan = 0;
         chunksScanned = 0;
         scanningComplete = false;
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: manual scan cancelled by user - cleared scan queue");

         try {
            if (requestingPlayer != null && requestingPlayer.isAlive()) {
               ScanPromptPacket packet = new ScanPromptPacket(false);
               PacketHandler.INSTANCE.send(PacketHandler.player(requestingPlayer), packet);
            } else {
               MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
               if (server != null) {
                  for (ServerPlayer player : server.getPlayerList().getPlayers()) {
                     if (isPlayerAuthorized(player)) {
                        ScanPromptPacket packet = new ScanPromptPacket(false);
                        PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
                     }
                  }
               }
            }
         } catch (Exception e) {
            ExplosionOverhaul.LOGGER.warn("Failed to hide scan prompt: {}", e.getMessage());
         }
      }
   }

   public static void resetScanState() {
      waitingForUserInput = false;
      waitingForLoadDecision = false;
      pendingScanLevel = null;
      serverScanPromptShown = false;
      serverScanDecisionMade = false;
      isRescanMode = false;
      rescanRequestingPlayer = null;
      userDeclinedScan = false;
      hasSaveFile = false;
      INITIAL_SCAN_ENQUEUED = false;
      clearAndSaveData();
      ExplosionOverhaul.LOGGER.info("BlockIndexManager: scan state reset by command");
   }

   public static void forceServerScan(MinecraftServer server) {
      resetScanState();
      startServerScan(server);
   }

   public static void forceSingleplayerScan(ServerLevel level) {
      resetScanState();
      startSingleplayerScan(level);
   }

   public static void showRescanPrompt(ServerPlayer player) {
      isRescanMode = true;
      waitingForUserInput = true;
      pendingScanLevel = player.serverLevel();
      rescanRequestingPlayer = player;
      serverScanPromptShown = true;
      serverScanDecisionMade = false;

      try {
         ScanPromptPacket packet = new ScanPromptPacket(true);
         PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: showing rescan prompt to player: {}", player.getName().getString());
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("Failed to send rescan prompt: {}", e.getMessage());
      }
   }

   private static void sendScanPromptPacket(boolean show) {
      try {
         MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
         if (server != null) {
            for (ServerPlayer player : server.getPlayerList().getPlayers()) {
               if (isPlayerAuthorized(player)) {
                  ScanPromptPacket packet = new ScanPromptPacket(show);
                  PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
                  if (show) {
                     ExplosionOverhaul.LOGGER.debug("Sent scan prompt to authorized player: {}", player.getName().getString());
                  }
               }
            }
         }
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("Failed to send scan prompt packet: {}", e.getMessage());
      }
   }

   private static boolean isGlassBlock(BlockState state) {
      try {
         String blockName = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().toLowerCase(Locale.ROOT);
         return isGlassProtected(blockName) ? false : blockName.contains("glass");
      } catch (Exception e) {
         return state.is(Blocks.GLASS) || state.is(Blocks.TINTED_GLASS);
      }
   }

   private static boolean isLampName(String name) {
      return "minecraft:redstone_lamp".equals(name);
   }

   private static boolean isDripstoneName(String name) {
      return "minecraft:pointed_dripstone".equals(name);
   }

   private static boolean isGlassName(String name) {
      if (name == null) {
         return false;
      }

      String normalized = name.toLowerCase(Locale.ROOT);
      return normalized.contains("glass") && !isGlassProtected(normalized);
   }

   public static boolean isReinforcedGlass(BlockState state) {
      try {
         String blockName = BuiltInRegistries.BLOCK.getKey(state.getBlock()).toString().toLowerCase(Locale.ROOT);
         return isGlassProtected(blockName);
      } catch (Exception e) {
         return false;
      }
   }

   public static List<String> getReinforcedGlassBlacklist() {
      return new ArrayList<>(GLASS_BLACKLIST);
   }

   public static List<String> getDefaultReinforcedGlassBlacklist() {
      return new ArrayList<>(DEFAULT_REINFORCED_GLASS_BLACKLIST);
   }

   public static void setReinforcedGlassBlacklistFromList(List<String> list) {
      applyGlassBlacklistList(list);
      saveGlassBlacklistToJson();
   }

   private static void ensureModConfigDirectory() {
      try {
         Files.createDirectories(MOD_CONFIG_DIRECTORY);
      } catch (IOException e) {
         ExplosionOverhaul.LOGGER.warn("BlockIndexManager: failed to create config directory for glass blacklist", e);
      }
   }

   private static void loadGlassBlacklistFromJson() {
      ensureModConfigDirectory();
      Gson gson = new GsonBuilder().setPrettyPrinting().create();
      if (!Files.exists(GLASS_BLACKLIST_FILE)) {
         applyGlassBlacklistList(DEFAULT_REINFORCED_GLASS_BLACKLIST);
         saveGlassBlacklistToJson();
      } else {
         try (Reader reader = Files.newBufferedReader(GLASS_BLACKLIST_FILE)) {
            List<String> list = (List<String>)gson.fromJson(reader, (new TypeToken<List<String>>() {}).getType());
            if (list != null) {
               applyGlassBlacklistList(list);
            } else {
               applyGlassBlacklistList(DEFAULT_REINFORCED_GLASS_BLACKLIST);
            }
         } catch (Exception e) {
            ExplosionOverhaul.LOGGER.warn("BlockIndexManager: failed to load GlassBlacklist.json, falling back to defaults", e);
            applyGlassBlacklistList(DEFAULT_REINFORCED_GLASS_BLACKLIST);
         }
      }
   }

   private static void saveGlassBlacklistToJson() {
      ensureModConfigDirectory();
      Gson gson = new GsonBuilder().setPrettyPrinting().create();

      try (Writer writer = Files.newBufferedWriter(GLASS_BLACKLIST_FILE)) {
         gson.toJson(new ArrayList<>(GLASS_BLACKLIST), writer);
      } catch (IOException e) {
         ExplosionOverhaul.LOGGER.warn("BlockIndexManager: failed to save GlassBlacklist.json", e);
      }
   }

   private static void applyGlassBlacklistList(List<String> list) {
      List<String> normalized = normalizeBlacklist(list);
      GLASS_BLACKLIST.clear();
      GLASS_BLACKLIST.addAll(normalized);
      GLASS_BLACKLIST_LOOKUP.set(new HashSet<>(normalized));
   }

   private static List<String> normalizeBlacklist(List<String> entries) {
      if (entries == null) {
         return new ArrayList<>();
      }

      List<String> result = new ArrayList<>();
      Set<String> seen = new HashSet<>();

      for (String raw : entries) {
         if (raw != null) {
            String candidate = raw.trim().toLowerCase(Locale.ROOT);
            if (!candidate.isEmpty() && seen.add(candidate)) {
               result.add(candidate);
            }
         }
      }

      return result;
   }

   private static boolean isGlassProtected(String name) {
      return GLASS_BLACKLIST_LOOKUP.get().contains(name);
   }

   private static String generateWorldId(MinecraftServer server) {
      try {
         Path worldPath = server.getWorldPath(LevelResource.ROOT);
         String worldName = server.getWorldData().getLevelName();
         String folderName = worldPath.getFileName().toString();
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: World path: {}", worldPath);
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: World name from level.dat: '{}'", worldName);
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: Folder name: '{}'", folderName);
         if (folderName == null || folderName.trim().isEmpty()) {
            folderName = "world";
         }

         if (worldName == null || worldName.trim().isEmpty()) {
            worldName = "Unknown";
         }

         String combined = folderName + "_" + worldName;
         String result = combined.replaceAll("[^a-zA-Z0-9_-]", "_").toLowerCase();
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: Generated world ID: '{}'", result);
         return result;
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("Failed to generate world ID, using fallback: {}", e.getMessage());
         String fallback = "unknown_world_" + System.currentTimeMillis();
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: Using fallback ID: '{}'", fallback);
         return fallback;
      }
   }

   private static Path getSaveFilePath(MinecraftServer server) {
      String worldId = generateWorldId(server);
      Path configDir = server.getWorldPath(LevelResource.ROOT).getParent().resolve("config").resolve("explosionoverhaul");

      try {
         Files.createDirectories(configDir);
         ExplosionOverhaul.LOGGER.debug("BlockIndexManager: Using config directory: {}", configDir);
      } catch (IOException e) {
         ExplosionOverhaul.LOGGER.error("Failed to create config directory: {}", e.getMessage());
      }

      Path saveFile = configDir.resolve("block_index_" + worldId + ".json");
      ExplosionOverhaul.LOGGER.debug("BlockIndexManager: Save file path: {}", saveFile);
      return saveFile;
   }

   public static void saveIndexData(MinecraftServer server) {
      ExplosionOverhaul.LOGGER.info("BlockIndexManager: Attempting to save data...");
      ExplosionOverhaul.LOGGER.info("BlockIndexManager: IndexByDimension size: {}", indexByDimension.size());

      try {
         Path saveFile = getSaveFilePath(server);
         if (!scanningComplete) {
            ExplosionOverhaul.LOGGER.warn("BlockIndexManager: Scan incomplete - deleting save file instead of saving corrupted data");
            if (Files.exists(saveFile)) {
               Files.delete(saveFile);
               ExplosionOverhaul.LOGGER.info("BlockIndexManager: Deleted incomplete save file: {}", saveFile);
            }

            return;
         }

         if (indexByDimension.isEmpty()) {
            ExplosionOverhaul.LOGGER.warn("BlockIndexManager: No data to save - index is empty!");
            return;
         }

         ExplosionOverhaul.LOGGER.info("BlockIndexManager: Saving to file: {}", saveFile);
         Map<String, Map<String, Set<Long>>> saveData = new HashMap<>();
         int totalBlocks = 0;

         for (Entry<ResourceKey<Level>, ConcurrentHashMap<Long, Set<Long>>> dimEntry : indexByDimension.entrySet()) {
            String dimKey = dimEntry.getKey().location().toString();
            Map<String, Set<Long>> chunkMap = new HashMap<>();
            ExplosionOverhaul.LOGGER.info("BlockIndexManager: Processing dimension: {}", dimKey);
            ExplosionOverhaul.LOGGER.info("BlockIndexManager: Chunks in dimension: {}", dimEntry.getValue().size());

            for (Entry<Long, Set<Long>> chunkEntry : dimEntry.getValue().entrySet()) {
               Set<Long> blocks = chunkEntry.getValue();
               if (!blocks.isEmpty()) {
                  chunkMap.put(chunkEntry.getKey().toString(), blocks);
                  totalBlocks += blocks.size();
               }
            }

            if (!chunkMap.isEmpty()) {
               saveData.put(dimKey, chunkMap);
               ExplosionOverhaul.LOGGER.info("BlockIndexManager: Added {} chunks with blocks to save data for dimension {}", chunkMap.size(), dimKey);
            }
         }

         ExplosionOverhaul.LOGGER.info("BlockIndexManager: Total blocks to save: {}", totalBlocks);
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: Dimensions to save: {}", saveData.size());
         Gson gson = new GsonBuilder().setPrettyPrinting().create();
         String json = gson.toJson(saveData);
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: JSON length: {}", json.length());
         if (json.length() < 20) {
            ExplosionOverhaul.LOGGER.warn("BlockIndexManager: JSON too small ({} bytes) - skipping save to prevent corruption", json.length());
            return;
         }

         Files.write(saveFile, json.getBytes());
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: Successfully saved index data to {}", saveFile);
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.error("BlockIndexManager: Failed to save index data: {}", e.getMessage());
         e.printStackTrace();
      }
   }

   public static boolean loadIndexData(MinecraftServer server) {
      try {
         Path saveFile = getSaveFilePath(server);
         if (!Files.exists(saveFile)) {
            ExplosionOverhaul.LOGGER.debug("BlockIndexManager: No save file found at {}", saveFile);
            return false;
         }

         String json = new String(Files.readAllBytes(saveFile));
         Gson gson = new Gson();
         Type saveDataType = (new TypeToken<Map<String, Map<String, Set<Long>>>>() {}).getType();
         Map<String, Map<String, Set<Long>>> saveData = (Map<String, Map<String, Set<Long>>>)gson.fromJson(json, saveDataType);
         if (saveData != null && !saveData.isEmpty()) {
            indexByDimension.clear();

            for (Entry<String, Map<String, Set<Long>>> dimEntry : saveData.entrySet()) {
               try {
                  ResourceKey<Level> dimKey = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(dimEntry.getKey()));
                  ConcurrentHashMap<Long, Set<Long>> chunkMap = new ConcurrentHashMap<>();

                  for (Entry<String, Set<Long>> chunkEntry : dimEntry.getValue().entrySet()) {
                     Long chunkKey = Long.parseLong(chunkEntry.getKey());
                     Set<Long> blockSet = Collections.newSetFromMap(new ConcurrentHashMap<>());
                     blockSet.addAll(chunkEntry.getValue());
                     chunkMap.put(chunkKey, blockSet);
                  }

                  indexByDimension.put(dimKey, chunkMap);
               } catch (Exception e) {
                  ExplosionOverhaul.LOGGER.warn("BlockIndexManager: Failed to load dimension {}: {}", dimEntry.getKey(), e.getMessage());
               }
            }

            ExplosionOverhaul.LOGGER.info("BlockIndexManager: Successfully loaded index data from {}", saveFile);
            ExplosionOverhaul.LOGGER.info("BlockIndexManager: Loaded {} dimensions with indexed blocks", indexByDimension.size());
            scanningComplete = true;
            totalChunksToScan = 0;
            chunksScanned = 0;
            lampsFound = 0;
            dripstonesFound = 0;
            glassBlocksFound = 0;
            return true;
         } else {
            ExplosionOverhaul.LOGGER.warn("BlockIndexManager: Save file is empty or corrupted");
            return false;
         }
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.error("BlockIndexManager: Failed to load index data: {}", e.getMessage());
         e.printStackTrace();
         return false;
      }
   }

   public static boolean hasSaveFile(MinecraftServer server) {
      Path saveFile = getSaveFilePath(server);
      return Files.exists(saveFile) && Files.isRegularFile(saveFile);
   }

   private static int getChunksToScanPerTick() {
      int cpuPercent = (Integer)Config.COMMON.scan.cpuUsagePercent.get();
      int baseChunks = 500;
      return Math.max(1, baseChunks * cpuPercent / 100);
   }

   private static boolean isChunkScanningDisabled() {
      return !(Boolean)Config.COMMON.scan.enableBlockIndexing.get();
   }

   private static boolean isScanning() {
      return !chunkScanQueue.isEmpty() && totalChunksToScan > 0 && !scanningComplete;
   }

   public static boolean isRescanMode() {
      return isRescanMode;
   }

   public static void register(ServerLevel level, BlockPos pos, BlockIndexManager.BlockType type) {
      ConcurrentHashMap<Long, Set<Long>> dimIndex = getOrCreateDimIndex(level);
      ChunkPos cp = new ChunkPos(pos);
      long ck = chunkKey(cp);
      dimIndex.computeIfAbsent(ck, k -> Collections.newSetFromMap(new ConcurrentHashMap<>())).add(packPos(pos));
   }

   public static void unregister(ServerLevel level, BlockPos pos, BlockIndexManager.BlockType type) {
      ConcurrentHashMap<Long, Set<Long>> dimIndex = getOrCreateDimIndex(level);
      ChunkPos cp = new ChunkPos(pos);
      long ck = chunkKey(cp);
      Set<Long> set = dimIndex.get(ck);
      if (set != null) {
         set.remove(packPos(pos));
         if (set.isEmpty()) {
            dimIndex.remove(ck);
         }
      }
   }

   public static void scanChunk(ServerLevel level, ChunkPos cp) {
      ConcurrentHashMap<Long, Set<Long>> dimIndex = getOrCreateDimIndex(level);
      long ck = chunkKey(cp);
      if (!dimIndex.containsKey(ck)) {
         int baseX = cp.getMinBlockX();
         int baseZ = cp.getMinBlockZ();
         Set<Long> set = Collections.newSetFromMap(new ConcurrentHashMap<>());
         int chunkLamps = 0;
         int chunkDripstones = 0;
         int chunkGlass = 0;

         for (int lx = 0; lx < 16; lx++) {
            for (int lz = 0; lz < 16; lz++) {
               for (int y = level.getMinBuildHeight(); y < level.getMaxBuildHeight(); y++) {
                  BlockPos pos = new BlockPos(baseX + lx, y, baseZ + lz);
                  if (level.isLoaded(pos)) {
                     BlockState state = level.getBlockState(pos);
                     if (state.is(Blocks.REDSTONE_LAMP)) {
                        set.add(packPos(pos));
                        chunkLamps++;
                     } else if (state.is(Blocks.POINTED_DRIPSTONE)) {
                        set.add(packPos(pos));
                        chunkDripstones++;
                     } else if (isGlassBlock(state)) {
                        set.add(packPos(pos));
                        chunkGlass++;
                     }
                  }
               }
            }
         }

         lampsFound += chunkLamps;
         dripstonesFound += chunkDripstones;
         glassBlocksFound += chunkGlass;
         if (!set.isEmpty()) {
            dimIndex.put(ck, set);
            ExplosionOverhaul.LOGGER
               .info(
                  "BlockIndexManager: Found {} blocks in chunk {} {}: {}", new Object[]{set.size(), cp.x, cp.z, set.size() > 10 ? set.size() + " blocks" : set}
               );
         }

         chunksScanned++;
         if (chunksScanned >= totalChunksToScan && totalChunksToScan > 0) {
            scanningComplete = true;
            int totalBlocksFound = 0;

            for (Entry<ResourceKey<Level>, ConcurrentHashMap<Long, Set<Long>>> dimEntry : indexByDimension.entrySet()) {
               for (Entry<Long, Set<Long>> chunkEntry : dimEntry.getValue().entrySet()) {
                  totalBlocksFound += chunkEntry.getValue().size();
               }
            }

            ExplosionOverhaul.LOGGER.info("BlockIndexManager: chunk scanning completed! Scanned {}/{} chunks", chunksScanned, totalChunksToScan);
            ExplosionOverhaul.LOGGER.info("BlockIndexManager: Found {} total blocks across {} dimensions", totalBlocksFound, indexByDimension.size());

            try {
               MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
               if (server != null) {
                  ExplosionOverhaul.LOGGER.info("BlockIndexManager: Starting auto-save after scan completion...");
                  saveIndexData(server);
               }
            } catch (Exception e) {
               ExplosionOverhaul.LOGGER.warn("Failed to auto-save scan data: {}", e.getMessage());
               e.printStackTrace();
            }

            try {
               MinecraftServer server = ServerLifecycleHooks.getCurrentServer();
               if (server != null) {
                  server.execute(() -> sendProgressUpdate());
               }
            } catch (Exception e) {
               ExplosionOverhaul.LOGGER.warn("Failed to enqueue final progress update: {}", e.getMessage());
            }
         }

         if (chunksScanned % 10 == 0 || scanningComplete) {
            sendProgressUpdate();
         }
      }
   }

   public static void removeChunk(ServerLevel level, ChunkPos cp) {
      ConcurrentHashMap<Long, Set<Long>> dimIndex = getOrCreateDimIndex(level);
      long ck = chunkKey(cp);
      dimIndex.remove(ck);
      Set<Long> pending = getOrCreatePendingSet(level);
      pending.remove(ck);
   }

   public static List<BlockPos> getNearby(ServerLevel level, BlockPos center, int radius, BlockIndexManager.BlockType type) {
      List<BlockPos> result = new ArrayList<>();
      int minX = center.getX() - radius;
      int maxX = center.getX() + radius;
      int minZ = center.getZ() - radius;
      int maxZ = center.getZ() + radius;
      int minChunkX = minX >> 4;
      int maxChunkX = maxX >> 4;
      int minChunkZ = minZ >> 4;
      int maxChunkZ = maxZ >> 4;
      ConcurrentHashMap<Long, Set<Long>> dimIndex = getOrCreateDimIndex(level);
      long r2 = (long)radius * radius;

      for (int cx = minChunkX; cx <= maxChunkX; cx++) {
         for (int cz = minChunkZ; cz <= maxChunkZ; cz++) {
            long ck = chunkKey(new ChunkPos(cx, cz));
            Set<Long> set = dimIndex.get(ck);
            if (set != null && !set.isEmpty()) {
               for (long packed : set) {
                  BlockPos pos = unpackPos(packed);
                  long dx = pos.getX() - center.getX();
                  long dy = pos.getY() - center.getY();
                  long dz = pos.getZ() - center.getZ();
                  if (dx * dx + dy * dy + dz * dz <= r2) {
                     BlockState state = level.getBlockState(pos);
                     if (type == BlockIndexManager.BlockType.LAMP && state.is(Blocks.REDSTONE_LAMP)) {
                        result.add(pos);
                     }

                     if (type == BlockIndexManager.BlockType.DRIPSTONE && state.is(Blocks.POINTED_DRIPSTONE)) {
                        result.add(pos);
                     }

                     if (type == BlockIndexManager.BlockType.GLASS && isGlassBlock(state)) {
                        result.add(pos);
                     }
                  }
               }
            }
         }
      }

      return result;
   }

   @SubscribeEvent
   public static void onChunkLoad(Load event) {
      if (ENABLED) {
         if (!isChunkScanningDisabled()) {
            if (event.getLevel() instanceof ServerLevel level) {
               if (!userDeclinedScan) {
                  if (isSingleplayer || serverScanDecisionMade) {
                     if (!INITIAL_SCAN_ENQUEUED) {
                        ResourceKey<Level> chunkDimension = level.dimension();
                        if (lastScannedDimension == null || lastScannedDimension.equals(chunkDimension)) {
                           if (!scanningComplete) {
                              long ck = chunkKey(event.getChunk().getPos());
                              Set<Long> pending = getOrCreatePendingSet(level);
                              if (pending.add(ck)) {
                                 chunkScanQueue.add(new BlockIndexManager.ScanTask(level.dimension(), event.getChunk().getPos()));
                              }
                           }
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onChunkUnload(Unload event) {
      if (ENABLED) {
         if (event.getLevel() instanceof ServerLevel level) {
            removeChunk(level, event.getChunk().getPos());
            chunkScanQueue.removeIf(t -> t.dim().equals(level.dimension()) && t.chunkPos().equals(event.getChunk().getPos()));
         }
      }
   }

   @SubscribeEvent
   public static void onBlockPlaced(EntityPlaceEvent event) {
      if (ENABLED) {
         if (event.getLevel() instanceof ServerLevel level) {
            BlockPos var4 = event.getPos();
            BlockState state = level.getBlockState(var4);
            if (state.is(Blocks.REDSTONE_LAMP)) {
               register(level, var4, BlockIndexManager.BlockType.LAMP);
            } else if (state.is(Blocks.POINTED_DRIPSTONE)) {
               register(level, var4, BlockIndexManager.BlockType.DRIPSTONE);
            } else if (isGlassBlock(state)) {
               register(level, var4, BlockIndexManager.BlockType.GLASS);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onBlockBroken(BreakEvent event) {
      if (ENABLED) {
         if (event.getLevel() instanceof ServerLevel level) {
            BlockPos var3 = event.getPos();
            unregister(level, var3, BlockIndexManager.BlockType.LAMP);
            unregister(level, var3, BlockIndexManager.BlockType.DRIPSTONE);
            unregister(level, var3, BlockIndexManager.BlockType.GLASS);
         }
      }
   }

   public static boolean isPlayerAuthorized(ServerPlayer player) {
      return player == null ? false : player.hasPermissions(2) || isSingleplayer;
   }

   @SubscribeEvent
   public static void onPlayerJoinServer(PlayerLoggedInEvent event) {
      if (ENABLED) {
         if (!isChunkScanningDisabled()) {
            if (event.getEntity() instanceof ServerPlayer player) {
               if (isPlayerAuthorized(player)) {
                  ServerLevel level = player.serverLevel();
                  MinecraftServer server = level.getServer();
                  boolean saveFileExists = hasSaveFile(server);
                  if (isSingleplayer) {
                     if (!waitingForUserInput && !waitingForLoadDecision && !scanningComplete) {
                        chunkScanQueue.clear();
                        totalChunksToScan = 0;
                        chunksScanned = 0;
                     }

                     if (!waitingForUserInput && !waitingForLoadDecision && !isScanning() && !scanningComplete && !userDeclinedScan) {
                        pendingScanLevel = level;
                        if (saveFileExists) {
                           waitingForLoadDecision = true;
                           hasSaveFile = true;

                           try {
                              ScanLoadPromptPacket packet = new ScanLoadPromptPacket(true);
                              PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
                              ExplosionOverhaul.LOGGER
                                 .info("BlockIndexManager: showing load prompt for existing save file in world: {}", level.dimension().location());
                           } catch (Exception e) {
                              ExplosionOverhaul.LOGGER.warn("Failed to send load prompt: {}", e.getMessage());
                           }
                        } else {
                           waitingForUserInput = true;
                           hasSaveFile = false;
                           sendScanPromptPacket(true);
                           ExplosionOverhaul.LOGGER.info("BlockIndexManager: waiting for user input to start scan in world: {}", level.dimension().location());
                        }
                     } else if (isScanning() || !chunkScanQueue.isEmpty() && totalChunksToScan > 0) {
                        try {
                           ScanProgressPacket packet = new ScanProgressPacket(
                              totalChunksToScan, chunksScanned, scanningComplete, lampsFound, dripstonesFound, glassBlocksFound
                           );
                           PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
                           ExplosionOverhaul.LOGGER.debug("Sent scan progress to rejoining OP player: {}/{} chunks", chunksScanned, totalChunksToScan);
                        } catch (Exception e) {
                           ExplosionOverhaul.LOGGER.warn("Failed to send scan progress to rejoining OP player: {}", e.getMessage());
                        }
                     }
                  } else if (!serverScanDecisionMade && !userDeclinedScan) {
                     if (!serverScanPromptShown) {
                        serverScanPromptShown = true;
                        ExplosionOverhaul.LOGGER
                           .info("BlockIndexManager: first OP joined server, waiting for scan decision from: {}", player.getName().getString());
                     } else {
                        ExplosionOverhaul.LOGGER
                           .info("BlockIndexManager: additional OP joined server, showing pending decision to: {}", player.getName().getString());
                     }

                     pendingScanLevel = level;
                     if (saveFileExists) {
                        waitingForLoadDecision = true;
                        hasSaveFile = true;

                        try {
                           ScanLoadPromptPacket packet = new ScanLoadPromptPacket(true);
                           PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
                           ExplosionOverhaul.LOGGER
                              .info("BlockIndexManager: showing load prompt for existing save file to OP: {}", player.getName().getString());
                        } catch (Exception e) {
                           ExplosionOverhaul.LOGGER.warn("Failed to send load prompt: {}", e.getMessage());
                        }
                     } else {
                        waitingForUserInput = true;
                        hasSaveFile = false;

                        try {
                           ScanPromptPacket packet = new ScanPromptPacket(true);
                           PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
                           ExplosionOverhaul.LOGGER.info("BlockIndexManager: showing scan prompt to OP: {}", player.getName().getString());
                        } catch (Exception e) {
                           ExplosionOverhaul.LOGGER.warn("Failed to send scan prompt: {}", e.getMessage());
                        }
                     }
                  } else if (totalChunksToScan > 0 && !scanningComplete) {
                     try {
                        ScanProgressPacket packet = new ScanProgressPacket(
                           totalChunksToScan, chunksScanned, scanningComplete, lampsFound, dripstonesFound, glassBlocksFound
                        );
                        PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
                        ExplosionOverhaul.LOGGER.debug("Sent scan progress to joining OP player: {}/{} chunks", chunksScanned, totalChunksToScan);
                     } catch (Exception e) {
                        ExplosionOverhaul.LOGGER.warn("Failed to send scan progress to joining OP player: {}", e.getMessage());
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onServerTick(Post event) {
      if (!isChunkScanningDisabled()) {
         if (!userDeclinedScan) {
            if (isSingleplayer || serverScanDecisionMade) {
               int processed = 0;

               for (int chunksToScan = getChunksToScanPerTick(); processed < chunksToScan; processed++) {
                  BlockIndexManager.ScanTask task = chunkScanQueue.poll();
                  if (task == null) {
                     break;
                  }

                  MinecraftServer server = event.getServer();
                  ServerLevel level = server.getLevel(task.dim());
                  if (level != null) {
                     try {
                        scanChunk(level, task.chunkPos());
                        long ck = chunkKey(task.chunkPos());
                        Set<Long> pending = getOrCreatePendingSet(level);
                        pending.remove(ck);
                     } catch (Exception ex) {
                        ExplosionOverhaul.LOGGER
                           .warn("BlockIndexManager: error scanning chunk {} {}: {}", new Object[]{task.chunkPos().x, task.chunkPos().z, ex.toString()});
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onServerStarted(ServerStartedEvent event) {
      currentServer = event.getServer();
      abortCurrentScan = false;
      if (ENABLED) {
         if (!isChunkScanningDisabled()) {
            if (!INITIAL_SCAN_ENQUEUED) {
               MinecraftServer server = event.getServer();
               isSingleplayer = server.isSingleplayer();
               if (!isSingleplayer) {
                  userDeclinedScan = false;
               }

               serverScanPromptShown = false;
               serverScanDecisionMade = false;
               if (isSingleplayer) {
                  ExplosionOverhaul.LOGGER.info("BlockIndexManager: singleplayer detected, will scan on world entry");
                  INITIAL_SCAN_ENQUEUED = true;
               } else {
                  ExplosionOverhaul.LOGGER.info("BlockIndexManager: multiplayer server detected, will wait for user decision before scanning");
                  INITIAL_SCAN_ENQUEUED = true;
               }
            }
         }
      }
   }

   private static void scanExistingChunksOnServer(MinecraftServer server) {
      try {
         chunksScanned = 0;
         scanningComplete = false;
         lampsFound = 0;
         dripstonesFound = 0;
         glassBlocksFound = 0;
         chunkScanQueue.clear();
         pendingChunkKeys.clear();
         BlockIndexManager.HyperScanner scanner = new BlockIndexManager.HyperScanner(server);
         int totalChunks = scanner.prepareTasks();
         totalChunksToScan = totalChunks;
         INITIAL_SCAN_ENQUEUED = true;
         sendProgressUpdate();
         CompletableFuture.runAsync(
            () -> {
               try {
                  scanner.run();
                  chunksScanned = scanner.getProcessedChunks();
                  lampsFound = scanner.getLampsFound();
                  dripstonesFound = scanner.getDripstonesFound();
                  glassBlocksFound = scanner.getGlassFound();
                  scanningComplete = true;
                  server.execute(
                     () -> {
                        sendProgressUpdate();
                        saveIndexDataAfterScan(server);
                        ExplosionOverhaul.LOGGER
                           .info(
                              "HyperScanner: background scan complete. Found {} lamps, {} dripstones, {} glass.",
                              new Object[]{lampsFound, dripstonesFound, glassBlocksFound}
                           );
                     }
                  );
               } catch (Exception e) {
                  ExplosionOverhaul.LOGGER.error("HyperScanner: background scan failed", e);
               }
            }
         );
      } catch (Exception ex) {
         ExplosionOverhaul.LOGGER.warn("BlockIndexManager: failed to start scan: {}", ex.toString());
      }
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      if (ENABLED) {
         abortCurrentScan = true;
         if (!indexByDimension.isEmpty() && scanningComplete) {
            try {
               saveIndexData(event.getServer());
               ExplosionOverhaul.LOGGER.info("BlockIndexManager: saved data before server shutdown");
            } catch (Exception e) {
               ExplosionOverhaul.LOGGER.warn("Failed to save data on server stop: {}", e.getMessage());
            }
         }

         userDeclinedScan = false;
         serverScanPromptShown = false;
         serverScanDecisionMade = false;
         waitingForUserInput = false;
         waitingForLoadDecision = false;
         pendingScanLevel = null;
         isRescanMode = false;
         rescanRequestingPlayer = null;
         hasSaveFile = false;
         currentWorldId = null;
         INITIAL_SCAN_ENQUEUED = false;

         try {
            ScanProgressPacket packet = new ScanProgressPacket(0, 0, true, 0, 0, 0);
            PacketHandler.INSTANCE.send(PacketHandler.all(), packet);
         } catch (Exception var2) {
         }

         currentServer = null;
         scanningComplete = false;
         totalChunksToScan = 0;
         chunksScanned = 0;
         ExplosionOverhaul.LOGGER.info("BlockIndexManager: reset scan state and aborted background tasks on server stop");
      }
   }

   @SubscribeEvent
   public static void onPlayerLogout(PlayerLoggedOutEvent event) {
      if (ENABLED) {
         if (isSingleplayer) {
            abortCurrentScan = true;
            waitingForUserInput = false;
            waitingForLoadDecision = false;
            pendingScanLevel = null;
            userDeclinedScan = false;
            hasSaveFile = false;
            scanningComplete = false;
            totalChunksToScan = 0;
            chunksScanned = 0;
            clearAndSaveData();
            ExplosionOverhaul.LOGGER.info("BlockIndexManager: saved and cleared scan data on singleplayer logout");
         }

         if (event.getEntity() instanceof ServerPlayer player) {
            try {
               ScanProgressPacket packet = new ScanProgressPacket(0, 0, true, 0, 0, 0);
               PacketHandler.INSTANCE.send(PacketHandler.player(player), packet);
            } catch (Exception var3) {
            }
         }
      }
   }

   private static Path resolveRegionPath(ServerLevel lvl) {
      try {
         Path worldPath = lvl.getServer().getWorldPath(LevelResource.ROOT);
         String dimPath = lvl.dimension().location().getPath();
         if ("overworld".equals(dimPath)) {
            return worldPath.resolve("region");
         } else if ("the_nether".equals(dimPath)) {
            return worldPath.resolve("DIM-1").resolve("region");
         } else {
            return "the_end".equals(dimPath)
               ? worldPath.resolve("DIM1").resolve("region")
               : worldPath.resolve("dimensions")
                  .resolve(lvl.dimension().location().getNamespace())
                  .resolve(lvl.dimension().location().getPath())
                  .resolve("region");
         }
      } catch (Exception e) {
         ExplosionOverhaul.LOGGER.warn("HyperScanner: failed to resolve region path: {}", e.getMessage());
         return null;
      }
   }

   static {
      loadGlassBlacklistFromJson();
   }

   public enum BlockType {
      LAMP,
      DRIPSTONE,
      GLASS;
   }

   private static class HyperScanner {
      private static final int SECTOR_BYTES = 4096;
      private final MinecraftServer server;
      private final ConcurrentLinkedQueue<BlockIndexManager.RegionTask> tasks = new ConcurrentLinkedQueue<>();
      private final AtomicInteger processedChunks = new AtomicInteger();
      private final LongAdder lamps = new LongAdder();
      private final LongAdder drips = new LongAdder();
      private final LongAdder glass = new LongAdder();
      private final int workerCount;

      HyperScanner(MinecraftServer server) {
         this.server = server;
         this.workerCount = this.resolveWorkerCount();
      }

      int prepareTasks() {
         int total = 0;

         for (ServerLevel level : this.server.getAllLevels()) {
            Path regionPath = BlockIndexManager.resolveRegionPath(level);
            if (regionPath != null && Files.exists(regionPath)) {
               try (Stream<Path> regionFiles = Files.list(regionPath)) {
                  for (Path regionFile : regionFiles.filter(p -> p.toString().endsWith(".mca")).toList()) {
                     BlockIndexManager.RegionInfo info = this.parseRegion(regionFile);
                     if (info != null && info.chunkCount > 0) {
                        this.tasks.add(new BlockIndexManager.RegionTask(level, regionFile, info.regionX, info.regionZ));
                        total += info.chunkCount;
                     }
                  }
               } catch (Exception e) {
                  ExplosionOverhaul.LOGGER.warn("HyperScanner: failed to enumerate region files in {}: {}", regionPath, e.getMessage());
               }
            } else {
               ExplosionOverhaul.LOGGER.info("HyperScanner: region path not found for {}", level.dimension().location());
            }
         }

         ExplosionOverhaul.LOGGER.info("HyperScanner: prepared {} region tasks, total chunks {}", this.tasks.size(), total);
         return total;
      }

      void run() {
         if (this.tasks.isEmpty()) {
            ExplosionOverhaul.LOGGER.info("HyperScanner: no tasks to run");
         } else {
            ExecutorService pool = Executors.newFixedThreadPool(this.workerCount, r -> {
               Thread t = new Thread(r, "EO-HyperScanner");
               t.setDaemon(true);
               return t;
            });

            for (int i = 0; i < this.workerCount; i++) {
               pool.execute(this::workerLoop);
            }

            pool.shutdown();

            try {
               while (!pool.isTerminated()) {
                  pool.awaitTermination(1L, TimeUnit.SECONDS);
               }
            } catch (InterruptedException ie) {
               Thread.currentThread().interrupt();
            }
         }
      }

      int getProcessedChunks() {
         return this.processedChunks.get();
      }

      int getLampsFound() {
         return this.lamps.intValue();
      }

      int getDripstonesFound() {
         return this.drips.intValue();
      }

      int getGlassFound() {
         return this.glass.intValue();
      }

      private void workerLoop() {
         BlockIndexManager.RegionTask task;
         while (!BlockIndexManager.abortCurrentScan && (task = this.tasks.poll()) != null) {
            this.scanRegion(task);
         }
      }

      private void scanRegion(BlockIndexManager.RegionTask task) {
         try (RandomAccessFile raf = new RandomAccessFile(task.file().toFile(), "r")) {
            byte[] header = new byte[4096];
            int read = raf.read(header);
            if (read >= 4096) {
               for (int i = 0; i < 1024; i++) {
                  if (BlockIndexManager.abortCurrentScan) {
                     return;
                  }

                  int offsetIndex = i * 4;
                  int chunkOffset = (header[offsetIndex] & 255) << 16 | (header[offsetIndex + 1] & 255) << 8 | header[offsetIndex + 2] & 255;
                  int sectorCount = header[offsetIndex + 3] & 255;
                  if (chunkOffset != 0 && sectorCount != 0) {
                     int localX = i % 32;
                     int localZ = i / 32;
                     int chunkX = task.regionX() * 32 + localX;
                     int chunkZ = task.regionZ() * 32 + localZ;

                     try {
                        this.processChunk(raf, chunkOffset, sectorCount, new ChunkPos(chunkX, chunkZ), task.level());
                     } catch (Exception e) {
                        ExplosionOverhaul.LOGGER
                           .warn(
                              "HyperScanner: failed to process chunk {} {} in {}: {}", new Object[]{chunkX, chunkZ, task.file().getFileName(), e.getMessage()}
                           );
                     }
                  }
               }
            }
         } catch (Exception e) {
            ExplosionOverhaul.LOGGER.warn("HyperScanner: failed to scan region {}: {}", task.file().getFileName(), e.getMessage());
         }
      }

      private void processChunk(RandomAccessFile raf, int chunkOffsetSectors, int sectorCount, ChunkPos chunkPos, ServerLevel level) throws IOException {
         long filePos = chunkOffsetSectors * 4096L;
         raf.seek(filePos);
         int length = raf.readInt();
         if (length > 0 && length <= sectorCount * 4096) {
            int compressionType = raf.readUnsignedByte();
            byte[] data = new byte[length - 1];
            raf.readFully(data);
            InputStream base = new ByteArrayInputStream(data);
            InputStream in;
            if (compressionType == 2) {
               in = new InflaterInputStream(base);
            } else {
               if (compressionType != 1) {
                  return;
               }

               in = new GZIPInputStream(base);
            }

            CompoundTag root = NbtIo.read(new DataInputStream(in));
            if (root != null) {
               CompoundTag levelTag;
               if (root.contains("Level", 10)) {
                  levelTag = root.getCompound("Level");
               } else if (root.contains("level", 10)) {
                  levelTag = root.getCompound("level");
               } else {
                  levelTag = root;
               }

               ListTag sections = levelTag.getList("sections", 10);
               Set<Long> found = new HashSet<>();

               for (int i = 0; i < sections.size(); i++) {
                  CompoundTag section = sections.getCompound(i);
                  this.processSection(section, chunkPos, level, found);
               }

               if (!found.isEmpty()) {
                  ConcurrentHashMap<Long, Set<Long>> dimIndex = BlockIndexManager.getOrCreateDimIndex(level);
                  dimIndex.put(BlockIndexManager.chunkKey(chunkPos), found);
               }

               if (!BlockIndexManager.abortCurrentScan) {
                  int processed = this.processedChunks.incrementAndGet();
                  this.maybeSendProgress(processed);
               }
            }
         }
      }

      private void processSection(CompoundTag section, ChunkPos chunkPos, ServerLevel level, Set<Long> out) {
         if (section.contains("block_states", 10)) {
            CompoundTag blockStatesTag = section.getCompound("block_states");
            if (blockStatesTag.contains("palette", 9)) {
               ListTag palette = blockStatesTag.getList("palette", 10);
               boolean hasInterestingBlock = false;

               for (int i = 0; i < palette.size(); i++) {
                  String name = palette.getCompound(i).getString("Name");
                  if (name.equals("minecraft:redstone_lamp")
                     || name.equals("minecraft:pointed_dripstone")
                     || name.contains("glass") && !BlockIndexManager.isGlassProtected(name)) {
                     hasInterestingBlock = true;
                     break;
                  }
               }

               if (!hasInterestingBlock) {
                  return;
               }
            }

            try {
               DataResult<PalettedContainer<BlockState>> result = PalettedContainer.codecRW(
                     Block.BLOCK_STATE_REGISTRY, BlockState.CODEC, Strategy.SECTION_STATES, Blocks.AIR.defaultBlockState()
                  )
                  .parse(NbtOps.INSTANCE, blockStatesTag);
               result.resultOrPartial(err -> {}).ifPresent(container -> {
                  int sectionY = section.getByte("Y");
                  int baseY = sectionY * 16;
                  if (baseY >= level.getMinBuildHeight() && baseY < level.getMaxBuildHeight()) {
                     Map<BlockState, Byte> stateTypeCache = new IdentityHashMap<>();

                     for (int y = 0; y < 16; y++) {
                        int worldY = baseY + y;
                        if (worldY >= level.getMinBuildHeight() && worldY < level.getMaxBuildHeight()) {
                           for (int z = 0; z < 16; z++) {
                              for (int x = 0; x < 16; x++) {
                                 BlockState state = (BlockState)container.get(x, y, z);
                                 Byte type = stateTypeCache.get(state);
                                 if (type == null) {
                                    if (state.is(Blocks.REDSTONE_LAMP)) {
                                       type = (byte)1;
                                    } else if (state.is(Blocks.POINTED_DRIPSTONE)) {
                                       type = (byte)2;
                                    } else if (BlockIndexManager.isGlassBlock(state)) {
                                       type = (byte)3;
                                    } else {
                                       type = (byte)0;
                                    }

                                    stateTypeCache.put(state, type);
                                 }

                                 if (type != 0) {
                                    int worldX = chunkPos.getMinBlockX() + x;
                                    int worldZ = chunkPos.getMinBlockZ() + z;
                                    out.add(BlockPos.asLong(worldX, worldY, worldZ));
                                    if (type == 1) {
                                       this.lamps.increment();
                                    } else if (type == 2) {
                                       this.drips.increment();
                                    } else if (type == 3) {
                                       this.glass.increment();
                                    }
                                 }
                              }
                           }
                        }
                     }
                  }
               });
            } catch (Exception var10) {
            }
         }
      }

      private void maybeSendProgress(int processed) {
         if (processed % 50 == 0 || processed == BlockIndexManager.totalChunksToScan) {
            int l = this.lamps.intValue();
            int d = this.drips.intValue();
            int g = this.glass.intValue();
            this.server.execute(() -> BlockIndexManager.sendMultiThreadProgressUpdate(processed, l, d, g));
         }
      }

      private BlockIndexManager.RegionInfo parseRegion(Path regionFile) {
         String fileName = regionFile.getFileName().toString();
         if (fileName.startsWith("r.") && fileName.endsWith(".mca")) {
            String[] parts = fileName.substring(2, fileName.length() - 4).split("\\.");
            if (parts.length != 2) {
               return null;
            }

            int regionX;
            int regionZ;
            try {
               regionX = Integer.parseInt(parts[0]);
               regionZ = Integer.parseInt(parts[1]);
            } catch (NumberFormatException nfe) {
               return null;
            }

            int chunkCount = this.countChunksInRegion(regionFile);
            return new BlockIndexManager.RegionInfo(regionX, regionZ, chunkCount);
         } else {
            return null;
         }
      }

      private int countChunksInRegion(Path regionFile) {
         int count = 0;

         try (RandomAccessFile raf = new RandomAccessFile(regionFile.toFile(), "r")) {
            byte[] header = new byte[4096];
            int read = raf.read(header);
            if (read >= 4096) {
               for (int i = 0; i < 1024; i++) {
                  int offset = i * 4;
                  int chunkOffset = (header[offset] & 255) << 16 | (header[offset + 1] & 255) << 8 | header[offset + 2] & 255;
                  int sectorCount = header[offset + 3] & 255;
                  if (chunkOffset > 0 && sectorCount > 0) {
                     count++;
                  }
               }

               return count;
            } else {
               return 0;
            }
         } catch (Exception e) {
            ExplosionOverhaul.LOGGER.warn("HyperScanner: failed to read region header {}: {}", regionFile.getFileName(), e.getMessage());
            return count;
         }
      }

      private int resolveWorkerCount() {
         int configured = (Integer)Config.COMMON.scan.maxScanThreads.get();
         int cores = Runtime.getRuntime().availableProcessors();
         return configured <= 0 ? Math.max(1, cores) : Math.max(1, Math.min(configured, cores));
      }
   }

   private record RegionInfo(int regionX, int regionZ, int chunkCount) {
   }

   private record RegionTask(ServerLevel level, Path file, int regionX, int regionZ) {
   }

   private record ScanTask(ResourceKey<Level> dim, ChunkPos chunkPos) {
   }
}
