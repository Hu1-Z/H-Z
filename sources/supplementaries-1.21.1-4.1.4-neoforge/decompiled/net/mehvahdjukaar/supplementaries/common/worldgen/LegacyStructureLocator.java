package net.mehvahdjukaar.supplementaries.common.worldgen;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.SectionPos;
import net.minecraft.core.Vec3i;
import net.minecraft.core.HolderSet.Named;
import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.StructureManager;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.ChunkGenerator;
import net.minecraft.world.level.chunk.ChunkGeneratorStructureState;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureCheckResult;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.levelgen.structure.placement.ConcentricRingsStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.RandomSpreadStructurePlacement;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacement;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector2i;

public class LegacyStructureLocator {
   private static final Comparator<Vector2i> COMPARATOR = (o1, o2) -> Float.compare((float)o1.lengthSquared(), (float)o2.lengthSquared());

   @Nullable
   public static LegacyStructureLocator.LocatedStruct findNearestMapFeature(
      ServerLevel level,
      @NotNull HolderSet<Structure> targets,
      BlockPos pos,
      int maximumChunkDistance,
      boolean newlyGenerated,
      int maxSearches,
      boolean exitEarly
   ) {
      List<LegacyStructureLocator.LocatedStruct> found = findNearestMapFeatures(
         level, targets, pos, maximumChunkDistance, newlyGenerated, 1, maxSearches, exitEarly
      );
      return !found.isEmpty() ? found.getFirst() : null;
   }

   public static List<LegacyStructureLocator.LocatedStruct> findNearestMapFeatures(
      ServerLevel level,
      @NotNull TagKey<Structure> tagKey,
      BlockPos pos,
      int maximumChunkDistance,
      boolean newlyGenerated,
      int requiredCount,
      int maxSearches,
      boolean exitEarly
   ) {
      HolderSet<Structure> targets = (HolderSet<Structure>)level.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(tagKey).orElse(null);
      return findNearestMapFeatures(level, targets, pos, maximumChunkDistance, newlyGenerated, requiredCount, maxSearches, exitEarly);
   }

   public static List<LegacyStructureLocator.LocatedStruct> findNearestMapFeatures(
      ServerLevel level,
      HolderSet<Structure> taggedStructures,
      BlockPos pos,
      int maximumChunkDistance,
      boolean newlyGenerated,
      int requiredCount,
      int maxSearches,
      boolean exitEarly
   ) {
      if (taggedStructures == null) {
         return List.of();
      }

      if (taggedStructures.size() > maxSearches) {
         ArrayList<Holder<Structure>> list = new ArrayList<>(taggedStructures.stream().toList());
         Collections.shuffle(list);
         taggedStructures = HolderSet.direct(list.subList(0, maxSearches));
      }

      List<LegacyStructureLocator.LocatedStruct> foundStructures = new ArrayList<>();
      if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) {
         return foundStructures;
      }

      if (taggedStructures.size() == 0) {
         Supplementaries.LOGGER.error("Found empty target structures for structure map. Its likely some mod broke some vanilla tag. Check your logs!");
         return foundStructures;
      }

      List<Holder<Structure>> selectedTargets = taggedStructures.stream().toList();
      ChunkGenerator chunkGenerator = level.getChunkSource().getGenerator();
      double maxDist = Double.MAX_VALUE;
      selectedTargets = new ArrayList<>(selectedTargets);
      Collections.shuffle(selectedTargets);
      Supplementaries.LOGGER
         .info("Searching for closest structure among {} from pos {}", Arrays.toString(selectedTargets.stream().map(Holder::getRegisteredName).toArray()), pos);
      Map<StructurePlacement, Set<Holder<Structure>>> reachableTargetsMap = new Object2ObjectArrayMap();
      ChunkGeneratorStructureState structureState = level.getChunkSource().getGeneratorState();

      for (Holder<Structure> holder : selectedTargets) {
         for (StructurePlacement structureplacement : structureState.getPlacementsForStructure(holder)) {
            reachableTargetsMap.computeIfAbsent(structureplacement, placementx -> new ObjectArraySet()).add(holder);
         }
      }

      if (reachableTargetsMap.isEmpty()) {
         return foundStructures;
      }

      List<Pair<RandomSpreadStructurePlacement, Set<Holder<Structure>>>> list = new ArrayList<>(reachableTargetsMap.size());
      int maxSpacing = 1;
      StructureManager structuremanager = level.structureManager();

      for (Entry<StructurePlacement, Set<Holder<Structure>>> entry : reachableTargetsMap.entrySet()) {
         StructurePlacement placement = entry.getKey();
         if (placement instanceof ConcentricRingsStructurePlacement concentricringsstructureplacement) {
            Pair<BlockPos, Holder<Structure>> foundPair = chunkGenerator.getNearestGeneratedStructure(
               entry.getValue(), level, structuremanager, pos, newlyGenerated, concentricringsstructureplacement
            );
            if (foundPair != null) {
               double d1 = pos.distSqr((Vec3i)foundPair.getFirst());
               if (d1 < maxDist) {
                  maxDist = d1;
                  foundStructures.add(new LegacyStructureLocator.LocatedStruct(foundPair));
               }
            }
         } else if (placement instanceof RandomSpreadStructurePlacement randomPlacement) {
            list.add(Pair.of(randomPlacement, entry.getValue()));
            maxSpacing = Math.max(maxSpacing, randomPlacement.spacing());
         }
      }

      if (!list.isEmpty()) {
         int chunkX = SectionPos.blockToSectionCoord(pos.getX());
         int chunkZ = SectionPos.blockToSectionCoord(pos.getZ());
         long seed = level.getSeed();
         StructureManager manager = level.structureManager();

         label124:
         for (int k = 0; k <= maximumChunkDistance / maxSpacing; k++) {
            int outerRing = (k + 1) * maxSpacing;
            int innerRing = k * maxSpacing;
            TreeMap<Vector2i, List<Pair<RandomSpreadStructurePlacement, Set<Holder<Structure>>>>> possiblePositions = new TreeMap<>(COMPARATOR);

            for (Pair<RandomSpreadStructurePlacement, Set<Holder<Structure>>> p : list) {
               RandomSpreadStructurePlacement placement = (RandomSpreadStructurePlacement)p.getFirst();
               int spacing = placement.spacing();

               for (int r = innerRing; r < outerRing; r += spacing) {
                  addAllPossibleFeatureChunksAtDistance(chunkX, chunkZ, r, seed, placement, c -> {
                     Vector2i v = new Vector2i(c.x - chunkX, c.z - chunkZ);
                     if (possiblePositions.containsKey(v)) {
                     }

                     List<Pair<RandomSpreadStructurePlacement, Set<Holder<Structure>>>> ll = possiblePositions.computeIfAbsent(v, o -> new ArrayList<>());
                     if (!ll.contains(p)) {
                        ll.add(p);
                     }
                  });
               }
            }

            boolean lessPrecision = innerRing * 16 > 2000;
            int earlyStopAt = !exitEarly && !lessPrecision ? Integer.MAX_VALUE : requiredCount;

            for (Entry<Vector2i, List<Pair<RandomSpreadStructurePlacement, Set<Holder<Structure>>>>> e : possiblePositions.entrySet()) {
               Vector2i vec2i = e.getKey();
               ChunkPos chunkPos = new ChunkPos(vec2i.x() + chunkX, vec2i.y() + chunkZ);

               for (Pair<RandomSpreadStructurePlacement, Set<Holder<Structure>>> pp : e.getValue()) {
                  foundStructures.addAll(
                     getStructuresAtChunkPos(
                        (Set<Holder<Structure>>)pp.getSecond(),
                        level,
                        manager,
                        newlyGenerated,
                        (RandomSpreadStructurePlacement)pp.getFirst(),
                        chunkPos,
                        earlyStopAt
                     )
                  );
               }

               if (foundStructures.size() >= requiredCount) {
                  break label124;
               }
            }
         }
      }

      foundStructures.sort(Comparator.comparingDouble(f -> pos.distSqr(f.pos)));
      if (foundStructures.size() >= requiredCount) {
         foundStructures = (List<LegacyStructureLocator.LocatedStruct>)Lists.partition(foundStructures, requiredCount).getFirst();
      }

      if (newlyGenerated) {
         for (LegacyStructureLocator.LocatedStruct s : foundStructures) {
            if (s.start != null && s.start.canBeReferenced()) {
               structuremanager.addReference(s.start);
            }
         }
      }

      List<LocatedStructure> newStr = foundStructures.stream().map(sx -> LocatedStructure.relativeTo(sx.pos, sx.structure, sx.start, pos)).toList();
      Supplementaries.LOGGER
         .info(
            "\n Structure locator found {} structures: \n{}",
            foundStructures.size(),
            String.join("\n", newStr.stream().map(LocatedStructure::toString).toArray(CharSequence[]::new))
         );
      return foundStructures;
   }

   private static void addAllPossibleFeatureChunksAtDistance(
      int chunkX, int chunkZ, int radius, long seed, RandomSpreadStructurePlacement placement, Consumer<ChunkPos> positionConsumer
   ) {
      for (int j = -radius; j <= radius; j++) {
         boolean flag = j == -radius || j == radius;

         for (int k = -radius; k <= radius; k++) {
            boolean flag1 = k == -radius || k == radius;
            if (flag || flag1) {
               int px = chunkX + j;
               int pz = chunkZ + k;
               ChunkPos chunkpos = placement.getPotentialStructureChunk(seed, px, pz);
               positionConsumer.accept(chunkpos);
            }
         }
      }
   }

   private static Set<LegacyStructureLocator.LocatedStruct> getStructuresAtChunkPos(
      Set<Holder<Structure>> targets,
      LevelReader level,
      StructureManager structureManager,
      boolean skipKnown,
      RandomSpreadStructurePlacement placement,
      ChunkPos chunkpos,
      int stopAt
   ) {
      Set<LegacyStructureLocator.LocatedStruct> foundStructures = new HashSet<>();

      for (Holder<Structure> holder : targets) {
         StructureCheckResult structurecheckresult = structureManager.checkStructurePresence(chunkpos, (Structure)holder.value(), placement, skipKnown);
         if (structurecheckresult != StructureCheckResult.START_NOT_PRESENT) {
            if (!skipKnown && structurecheckresult == StructureCheckResult.START_PRESENT) {
               foundStructures.add(new LegacyStructureLocator.LocatedStruct(placement.getLocatePos(chunkpos), holder, null));
            } else {
               ChunkAccess chunkaccess = level.getChunk(chunkpos.x, chunkpos.z, ChunkStatus.STRUCTURE_STARTS);
               StructureStart structurestart = structureManager.getStartForStructure(SectionPos.bottomOf(chunkaccess), (Structure)holder.value(), chunkaccess);
               if (structurestart != null && structurestart.isValid() && (!skipKnown || structurestart.canBeReferenced())) {
                  foundStructures.add(new LegacyStructureLocator.LocatedStruct(placement.getLocatePos(structurestart.getChunkPos()), holder, structurestart));
               }
            }

            if (foundStructures.size() >= stopAt) {
               break;
            }
         }
      }

      for (LegacyStructureLocator.LocatedStruct foundStructures1 : foundStructures) {
         Holder var15 = foundStructures1.structure;
      }

      return foundStructures;
   }

   @Nullable
   private static Set<LegacyStructureLocator.LocatedStruct> getNearestGeneratedStructureAtDistance(
      Set<Holder<Structure>> targets,
      LevelReader level,
      StructureManager featureManager,
      int x,
      int z,
      int distance,
      boolean newChunk,
      long seed,
      RandomSpreadStructurePlacement placement
   ) {
      int i = placement.spacing();

      for (int j = -distance; j <= distance; j++) {
         boolean flag = j == -distance || j == distance;

         for (int k = -distance; k <= distance; k++) {
            boolean flag1 = k == -distance || k == distance;
            if (flag || flag1) {
               int px = x + i * j;
               int pz = z + i * k;
               ChunkPos chunkpos = placement.getPotentialStructureChunk(seed, px, pz);
               return getStructuresAtChunkPos(targets, level, featureManager, newChunk, placement, chunkpos, Integer.MAX_VALUE);
            }
         }
      }

      return null;
   }

   @Nullable
   public BlockPos findRandomMapFeature(TagKey<Structure> tagKey, BlockPos pos, int radius, boolean unexplored, ServerLevel level) {
      if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) {
         return null;
      }

      Optional<Named<Structure>> optional = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(tagKey);
      if (optional.isEmpty()) {
         return null;
      }

      Named<Structure> set = optional.get();
      List<Holder<Structure>> list = set.stream().toList();
      Holder<Structure> chosen = list.get(level.random.nextInt(list.size()));
      Pair<BlockPos, Holder<Structure>> pair = level.getChunkSource()
         .getGenerator()
         .findNearestMapStructure(level, HolderSet.direct(new Holder[]{chosen}), pos, radius, unexplored);
      return pair != null ? (BlockPos)pair.getFirst() : null;
   }

   public record LocatedStruct(BlockPos pos, Holder<Structure> structure, @Nullable StructureStart start) {
      public LocatedStruct(Pair<BlockPos, Holder<Structure>> pair) {
         this((BlockPos)pair.getFirst(), (Holder<Structure>)pair.getSecond(), null);
      }
   }
}
