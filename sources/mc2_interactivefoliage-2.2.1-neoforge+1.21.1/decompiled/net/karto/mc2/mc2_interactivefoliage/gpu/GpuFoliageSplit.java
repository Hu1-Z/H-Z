package net.karto.mc2.mc2_interactivefoliage.gpu;

import com.github.razorplay01.sway.api.SwayAPI;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongArrayList;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.longs.Long2LongMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ConcurrentLinkedQueue;
import java.util.function.LongConsumer;
import net.karto.mc2.mc2_interactivefoliage.WavingWhitelist;
import net.minecraft.client.renderer.chunk.RenderChunkRegion;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public final class GpuFoliageSplit {
   private static final Class<?> SODIUM_LEVEL_SLICE = findClass("net.caffeinemc.mods.sodium.client.world.LevelSlice");
   private static final Set<Long> PLOT_COLUMNS = ConcurrentHashMap.newKeySet();
   private static final Set<Long> PLOT_FOUND = ConcurrentHashMap.newKeySet();
   private static volatile GpuFoliageSplit.Area area;
   private static volatile int generation;
   private static final ThreadLocal<GpuFoliageSplit.LastDecision> LAST_DECISION = ThreadLocal.withInitial(GpuFoliageSplit.LastDecision::new);
   private static final ConcurrentLinkedQueue<Record> DECISIONS = new ConcurrentLinkedQueue<>();
   private static final LongOpenHashSet MESHED_WITHOUT_FOLIAGE = new LongOpenHashSet();
   private static final Long2LongOpenHashMap HANDING_BACK = new Long2LongOpenHashMap();
   private static final long HAND_BACK_GIVE_UP_MILLIS = 5000L;
   private static final LongOpenHashSet NEEDS_REBUILD = new LongOpenHashSet();
   private static final LongArrayList REBUILD_NOW = new LongArrayList();
   private static final Long2LongOpenHashMap REMESH_ON_SWAP = new Long2LongOpenHashMap();
   private static final long REMESH_GIVE_UP_MILLIS = 2000L;
   private static final LongArrayList REMESH_NOW = new LongArrayList();
   private static final Set<Long> AWAITING_GROUP = ConcurrentHashMap.newKeySet();
   private static volatile int listGeneration;
   private static final Set<Long> GPU_READY = ConcurrentHashMap.newKeySet();
   private static final LongOpenHashSet TAKING_OVER = new LongOpenHashSet();
   private static final Map<BlockState, BakedModel> GPU_MODELS = new IdentityHashMap<>();
   private static volatile Set<Block> foliage;
   private static final ThreadLocal<Boolean> SNOW_PLANT_LEFT = ThreadLocal.withInitial(() -> Boolean.FALSE);

   private static long columnKey(int chunkX, int chunkZ) {
      return chunkX & 4294967295L | (chunkZ & 4294967295L) << 32;
   }

   static void addPlotColumn(int chunkX, int chunkZ) {
      if (PLOT_COLUMNS.add(columnKey(chunkX, chunkZ))) {
         generation++;
      }
   }

   static void removePlotColumn(int chunkX, int chunkZ) {
      if (PLOT_COLUMNS.remove(columnKey(chunkX, chunkZ))) {
         generation++;
      }
   }

   static void clearPlots() {
      if (!PLOT_COLUMNS.isEmpty()) {
         PLOT_COLUMNS.clear();
         generation++;
      }
   }

   static void forEachPlotFound(LongConsumer found) {
      if (!PLOT_FOUND.isEmpty()) {
         Iterator<Long> keys = PLOT_FOUND.iterator();

         while (keys.hasNext()) {
            long key = keys.next();
            keys.remove();
            found.accept(key);
         }
      }
   }

   private GpuFoliageSplit() {
   }

   public static boolean leaveToGpu(BlockAndTintGetter level, BlockPos pos) {
      boolean chunkBuild = level instanceof RenderChunkRegion;
      return !chunkBuild && (SODIUM_LEVEL_SLICE == null || !SODIUM_LEVEL_SLICE.isInstance(level)) && !VulkanBridge.isChunkBuild(level) ? false : decide(pos);
   }

   private static boolean decide(BlockPos pos) {
      int sectionX = SectionPos.blockToSectionCoord(pos.getX());
      int sectionZ = SectionPos.blockToSectionCoord(pos.getZ());
      long sectionKey = SectionPos.asLong(sectionX, SectionPos.blockToSectionCoord(pos.getY()), sectionZ);
      GpuFoliageSplit.LastDecision last = LAST_DECISION.get();
      int currentGeneration = generation;
      if (last.sectionKey == sectionKey && last.generation == currentGeneration) {
         return last.leftFoliage;
      }

      GpuFoliageSplit.Area current = area;
      boolean near = current != null && current.contains(sectionX, sectionZ);
      boolean plot = !near && SableBridge.LOADED && (PLOT_COLUMNS.contains(columnKey(sectionX, sectionZ)) || SableBridge.inPlot(sectionX, sectionZ));
      boolean leave = current != null && (near || plot) && GPU_READY.contains(sectionKey);
      if (plot && !leave) {
         PLOT_FOUND.add(sectionKey);
      }

      last.sectionKey = sectionKey;
      last.leftFoliage = leave;
      last.generation = currentGeneration;
      DECISIONS.add(new GpuFoliageSplit.MeshDecision(sectionKey, leave));
      return leave;
   }

   public static void beginIndigoBlock(BlockState state, BlockPos pos) {
      SNOW_PLANT_LEFT.set(SnowRealMagicCompat.isSnowBlock(state) && decide(pos));
   }

   public static void beginIndigoBlock(BlockAndTintGetter level, BlockState state, BlockPos pos) {
      SNOW_PLANT_LEFT.set(SnowRealMagicCompat.isSnowBlock(state) && leaveToGpu(level, pos));
   }

   public static void endIndigoBlock() {
      SNOW_PLANT_LEFT.set(Boolean.FALSE);
   }

   public static boolean snowPlantLeftToGpu() {
      return SNOW_PLANT_LEFT.get();
   }

   static void applyMeshDecisions() {
      Record event;
      while ((event = DECISIONS.poll()) != null) {
         if (event instanceof GpuFoliageSplit.MeshSwap swap) {
            long key = swap.sectionKey();
            HANDING_BACK.remove(key);
            if (REMESH_ON_SWAP.remove(key) != 0L) {
               REMESH_NOW.add(key);
            }

            if (TAKING_OVER.remove(key)) {
               MESHED_WITHOUT_FOLIAGE.add(key);
            }

            if (NEEDS_REBUILD.remove(key) && isNear(SectionPos.x(key), SectionPos.z(key)) && !MESHED_WITHOUT_FOLIAGE.contains(key)) {
               REBUILD_NOW.add(key);
            }
         } else {
            GpuFoliageSplit.MeshDecision decision = (GpuFoliageSplit.MeshDecision)event;
            long key = decision.sectionKey();
            if (decision.leftFoliage()) {
               if (!MESHED_WITHOUT_FOLIAGE.contains(key)) {
                  TAKING_OVER.add(key);
               }

               NEEDS_REBUILD.remove(key);
            } else {
               TAKING_OVER.remove(key);
               if (MESHED_WITHOUT_FOLIAGE.remove(key)) {
                  HANDING_BACK.put(key, System.currentTimeMillis() + 5000L);
               }

               if (isNear(SectionPos.x(key), SectionPos.z(key)) && GPU_READY.contains(key)) {
                  NEEDS_REBUILD.add(key);
               }
            }
         }
      }
   }

   public static void onChunkMeshSwapped(int sectionX, int sectionY, int sectionZ) {
      long key = SectionPos.asLong(sectionX, sectionY, sectionZ);
      if (MESHED_WITHOUT_FOLIAGE.contains(key) || HANDING_BACK.containsKey(key) || TAKING_OVER.contains(key) || isNear(sectionX, sectionZ)) {
         DECISIONS.add(new GpuFoliageSplit.MeshSwap(key));
      }
   }

   public static void onChunkMeshSwappedElsewhere(int sectionX, int sectionY, int sectionZ) {
      long key = SectionPos.asLong(sectionX, sectionY, sectionZ);
      if (GPU_READY.contains(key)) {
         DECISIONS.add(new GpuFoliageSplit.MeshSwap(key));
      }
   }

   static boolean markGpuReady(long sectionKey) {
      if (!GPU_READY.add(sectionKey)) {
         return false;
      }

      generation++;
      if (isNear(SectionPos.x(sectionKey), SectionPos.z(sectionKey)) && !MESHED_WITHOUT_FOLIAGE.contains(sectionKey) && !TAKING_OVER.contains(sectionKey)) {
         NEEDS_REBUILD.add(sectionKey);
      }

      return true;
   }

   static void unmarkGpuReady(long sectionKey) {
      if (GPU_READY.remove(sectionKey)) {
         generation++;
      }

      AWAITING_GROUP.remove(sectionKey);
   }

   static boolean isGpuReady(long sectionKey) {
      return GPU_READY.contains(sectionKey);
   }

   static int listGeneration() {
      return listGeneration;
   }

   static void awaitGroup(long sectionKey) {
      AWAITING_GROUP.add(sectionKey);
   }

   static boolean groupTakenOver(long sectionKey, int meshedGeneration) {
      return meshedGeneration == listGeneration && AWAITING_GROUP.remove(sectionKey);
   }

   static void forEachRebuildDue(LongConsumer rebuild) {
      for (int i = 0; i < REBUILD_NOW.size(); i++) {
         rebuild.accept(REBUILD_NOW.getLong(i));
      }

      REBUILD_NOW.clear();
   }

   static void remeshOnSwap(long sectionKey) {
      REMESH_ON_SWAP.put(sectionKey, System.currentTimeMillis() + 2000L);
   }

   static void forEachRemeshDue(LongConsumer remesh) {
      if (!REMESH_ON_SWAP.isEmpty()) {
         long now = System.currentTimeMillis();
         ObjectIterator<Entry> entries = REMESH_ON_SWAP.long2LongEntrySet().fastIterator();

         while (entries.hasNext()) {
            Entry entry = (Entry)entries.next();
            if (now > entry.getLongValue()) {
               REMESH_NOW.add(entry.getLongKey());
               entries.remove();
            }
         }
      }

      for (int i = 0; i < REMESH_NOW.size(); i++) {
         remesh.accept(REMESH_NOW.getLong(i));
      }

      REMESH_NOW.clear();
   }

   static boolean chunkMeshLeftFoliage(long sectionKey) {
      if (MESHED_WITHOUT_FOLIAGE.contains(sectionKey)) {
         return true;
      } else {
         long giveUp = HANDING_BACK.get(sectionKey);
         if (giveUp == 0L) {
            return false;
         } else if (System.currentTimeMillis() > giveUp) {
            HANDING_BACK.remove(sectionKey);
            return false;
         } else {
            return true;
         }
      }
   }

   public static void registerGpuModel(BlockState state, BakedModel model) {
      GPU_MODELS.put(state, model);
   }

   static BakedModel modelFor(BlockState state, BakedModel fallback) {
      BakedModel model = GPU_MODELS.get(state);
      return model == null ? fallback : model;
   }

   static void forgetSection(long sectionKey) {
      HANDING_BACK.remove(sectionKey);
      REMESH_ON_SWAP.remove(sectionKey);
      NEEDS_REBUILD.remove(sectionKey);
      TAKING_OVER.remove(sectionKey);
      if (MESHED_WITHOUT_FOLIAGE.remove(sectionKey)) {
         generation++;
      }
   }

   static boolean isNear(int chunkX, int chunkZ) {
      GpuFoliageSplit.Area current = area;
      return current != null && (current.contains(chunkX, chunkZ) || !PLOT_COLUMNS.isEmpty() && PLOT_COLUMNS.contains(columnKey(chunkX, chunkZ)));
   }

   static boolean hasArea() {
      return area != null;
   }

   static int centreX() {
      GpuFoliageSplit.Area current = area;
      return current == null ? 0 : current.centreX();
   }

   static int centreZ() {
      GpuFoliageSplit.Area current = area;
      return current == null ? 0 : current.centreZ();
   }

   static int radius() {
      GpuFoliageSplit.Area current = area;
      return current == null ? 0 : current.radius();
   }

   static void setArea(int centreX, int centreZ, int radius) {
      area = new GpuFoliageSplit.Area(centreX, centreZ, radius);
      generation++;
   }

   static void clearArea() {
      area = null;
      HANDING_BACK.clear();
      NEEDS_REBUILD.clear();
      REBUILD_NOW.clear();
      TAKING_OVER.clear();
      REMESH_ON_SWAP.clear();
      REMESH_NOW.clear();
      AWAITING_GROUP.clear();
      PLOT_COLUMNS.clear();
      generation++;
   }

   public static boolean isFoliage(BlockState state) {
      Set<Block> known = foliage;
      if (known == null) {
         Set<Block> found = Collections.newSetFromMap(new IdentityHashMap<>());

         for (Block block : BuiltInRegistries.BLOCK) {
            if (waves(block)) {
               found.add(block);
            }
         }

         known = found;
         foliage = found;
      }

      return known.contains(state.getBlock());
   }

   public static boolean bends(Block block) {
      return SwayAPI.isInteractive(block) && !SwayAPI.getBehaviorPipeline(block).getDeformationContributors().isEmpty();
   }

   public static boolean waves(Block block) {
      return bends(block) || WavingWhitelist.contains(block);
   }

   public static boolean mayWave(Block block) {
      return bends(block) || WavingWhitelist.listed(block) || WavingWhitelist.restsOnLeaves(block);
   }

   public static boolean isFoliageAt(BlockGetter level, BlockPos pos, BlockState state) {
      if (!AWAITING_GROUP.isEmpty()
         && (WavingWhitelist.isLeaves(state.getBlock()) || WavingWhitelist.restsOnLeaves(state.getBlock()))
         && AWAITING_GROUP.contains(
            SectionPos.asLong(
               SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getY()), SectionPos.blockToSectionCoord(pos.getZ())
            )
         )) {
         return false;
      } else if (isFoliage(state)) {
         return true;
      } else if (WavingWhitelist.leavesWave() && WavingWhitelist.restsOnLeaves(state.getBlock())) {
         GpuFoliageSplit.Area current = area;
         return current != null
            && current.contains(SectionPos.blockToSectionCoord(pos.getX()), SectionPos.blockToSectionCoord(pos.getZ()))
            && WavingWhitelist.isLeaves(level.getBlockState(pos.below()).getBlock());
      } else {
         return false;
      }
   }

   public static boolean restsOnWavingLeaves(BlockGetter level, BlockPos pos, BlockState state) {
      return WavingWhitelist.leavesWave()
         && WavingWhitelist.restsOnLeaves(state.getBlock())
         && WavingWhitelist.isLeaves(level.getBlockState(pos.below()).getBlock());
   }

   public static void foliageChanged() {
      foliage = null;
      listGeneration++;
   }

   static boolean mayHoldFoliage(BlockState state) {
      return isFoliage(state) || SnowRealMagicCompat.isSnowBlock(state) || WavingWhitelist.leavesWave() && WavingWhitelist.restsOnLeaves(state.getBlock());
   }

   private static Class<?> findClass(String name) {
      try {
         return Class.forName(name, false, GpuFoliageSplit.class.getClassLoader());
      } catch (ClassNotFoundException e) {
         return null;
      }
   }

   private record Area(int centreX, int centreZ, int radius) {
      boolean contains(int chunkX, int chunkZ) {
         return Math.max(Math.abs(chunkX - this.centreX), Math.abs(chunkZ - this.centreZ)) <= this.radius;
      }
   }

   private static final class LastDecision {
      long sectionKey;
      boolean leftFoliage;
      int generation = -1;
   }

   private record MeshDecision(long sectionKey, boolean leftFoliage) {
   }

   private record MeshSwap(long sectionKey) {
   }
}
