package net.mehvahdjukaar.supplementaries.common.worldgen;

import com.google.common.collect.Lists;
import com.mojang.datafixers.util.Pair;
import it.unimi.dsi.fastutil.ints.Int2ObjectAVLTreeMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectSortedMap;
import it.unimi.dsi.fastutil.objects.Object2ObjectArrayMap;
import it.unimi.dsi.fastutil.objects.ObjectArraySet;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.util.math.CircularGridUtils;
import net.mehvahdjukaar.moonlight.api.util.math.Vec2i;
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

public class StructureLocator {
   @Nullable
   public static LocatedStructure findNearestStructure(
      ServerLevel level,
      @NotNull HolderSet<Structure> targetStructures,
      BlockPos searchCenter,
      int maximumChunkSearchRadius,
      boolean findNewlyGeneratedOnly,
      int maxStructuresToConsider,
      boolean stopSearchWhenFound
   ) {
      List<LocatedStructure> foundStructures = findNearestStructures(
         level, targetStructures, searchCenter, maximumChunkSearchRadius, findNewlyGeneratedOnly, 1, maxStructuresToConsider, stopSearchWhenFound
      );
      return !foundStructures.isEmpty() ? foundStructures.getFirst() : null;
   }

   public static List<LocatedStructure> findNearestStructures(
      ServerLevel level,
      @NotNull TagKey<Structure> structureTag,
      BlockPos searchCenter,
      int maximumChunkSearchRadius,
      boolean findNewlyGeneratedOnly,
      int requiredStructureCount,
      int maxStructuresToConsider,
      boolean stopSearchWhenFound
   ) {
      HolderSet<Structure> targetStructures = (HolderSet<Structure>)level.registryAccess()
         .registryOrThrow(Registries.STRUCTURE)
         .getTag(structureTag)
         .orElse(null);
      return findNearestStructures(
         level,
         targetStructures,
         searchCenter,
         maximumChunkSearchRadius,
         findNewlyGeneratedOnly,
         requiredStructureCount,
         maxStructuresToConsider,
         stopSearchWhenFound
      );
   }

   public static List<LocatedStructure> findNearestStructures(
      ServerLevel level,
      HolderSet<Structure> targetStructureSet,
      BlockPos searchCenter,
      int maximumChunkSearchRadius,
      boolean findNewlyGeneratedOnly,
      int requiredStructureCount,
      int maxStructuresToConsider,
      boolean stopSearchWhenFound
   ) {
      if (targetStructureSet == null) {
         return List.of();
      }

      if (targetStructureSet.size() > maxStructuresToConsider) {
         ArrayList<Holder<Structure>> structureList = new ArrayList<>(targetStructureSet.stream().toList());
         Collections.shuffle(structureList);
         targetStructureSet = HolderSet.direct(structureList.subList(0, maxStructuresToConsider));
      }

      List<LocatedStructure> foundStructures = new ArrayList<>();
      if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) {
         return foundStructures;
      }

      if (targetStructureSet.size() == 0) {
         Supplementaries.LOGGER.error("Found empty target structures for structure map. It's likely some mod broke some vanilla tag. Check your logs!");
         return foundStructures;
      }

      List<Holder<Structure>> selectedStructures = targetStructureSet.stream().toList();
      ChunkGenerator chunkGenerator = level.getChunkSource().getGenerator();
      double closestDistanceSquared = Double.MAX_VALUE;
      selectedStructures = new ArrayList<>(selectedStructures);
      Collections.shuffle(selectedStructures);
      Supplementaries.LOGGER
         .info(
            "Searching for closest structure among {} from position {}",
            Arrays.toString(selectedStructures.stream().map(Holder::getRegisteredName).toArray()),
            searchCenter
         );
      Map<StructurePlacement, Set<Holder<Structure>>> structuresByPlacement = new Object2ObjectArrayMap();
      ChunkGeneratorStructureState structureState = level.getChunkSource().getGeneratorState();

      for (Holder<Structure> structureHolder : selectedStructures) {
         for (StructurePlacement placement : structureState.getPlacementsForStructure(structureHolder)) {
            structuresByPlacement.computeIfAbsent(placement, p -> new ObjectArraySet()).add(structureHolder);
         }
      }

      if (structuresByPlacement.isEmpty()) {
         return foundStructures;
      }

      Int2ObjectSortedMap<List<StructureLocator.StructureAndPlacement>> spreadToStructures = new Int2ObjectAVLTreeMap();
      StructureManager structureManager = level.structureManager();

      for (Entry<StructurePlacement, Set<Holder<Structure>>> entry : structuresByPlacement.entrySet()) {
         StructurePlacement placement = entry.getKey();
         if (placement instanceof ConcentricRingsStructurePlacement ringsPlacement) {
            Pair<BlockPos, Holder<Structure>> foundStructurePair = chunkGenerator.getNearestGeneratedStructure(
               entry.getValue(), level, structureManager, searchCenter, findNewlyGeneratedOnly, ringsPlacement
            );
            if (foundStructurePair != null) {
               double distanceSquared = searchCenter.distSqr((Vec3i)foundStructurePair.getFirst());
               if (distanceSquared < closestDistanceSquared) {
                  closestDistanceSquared = distanceSquared;
                  foundStructures.add(
                     new LocatedStructure((BlockPos)foundStructurePair.getFirst(), (Holder<Structure>)foundStructurePair.getSecond(), null, distanceSquared)
                  );
               }
            }
         } else if (placement instanceof RandomSpreadStructurePlacement randomPlacement) {
            int spacing = randomPlacement.spacing();
            List<StructureLocator.StructureAndPlacement> list = (List<StructureLocator.StructureAndPlacement>)spreadToStructures.computeIfAbsent(
               spacing, s -> new ArrayList()
            );

            for (Holder<Structure> struct : entry.getValue()) {
               list.add(new StructureLocator.StructureAndPlacement(struct, randomPlacement));
            }
         }
      }

      if (!spreadToStructures.isEmpty()) {
         int centerChunkX = SectionPos.blockToSectionCoord(searchCenter.getX());
         int centerChunkZ = SectionPos.blockToSectionCoord(searchCenter.getZ());
         long worldSeed = level.getSeed();
         StructureManager manager = level.structureManager();
         FairRingIterator ringIterator = new FairRingIterator(new ArrayList<>(spreadToStructures.keySet()), maximumChunkSearchRadius, true);
         int lastIteration = 0;
         List<Pair<ChunkPos, StructureLocator.StructureAndPlacement>> candidatePosThisIteration = new ArrayList<>();

         label110:
         while (ringIterator.hasNext()) {
            FairRingIterator.Ring ring = ringIterator.next();
            int gridScale = ring.gridSize();
            List<StructureLocator.StructureAndPlacement> placementsInGrid = (List<StructureLocator.StructureAndPlacement>)spreadToStructures.get(gridScale);
            int radius = ring.radius();
            boolean useLessPreciseSearch = stopSearchWhenFound || radius * 16 > 2000;
            if (lastIteration != ring.commonIterationsIndex()) {
               lastIteration = ring.commonIterationsIndex();
               flushCandidates(level, searchCenter, findNewlyGeneratedOnly, candidatePosThisIteration, manager, foundStructures);
               if (foundStructures.size() >= requiredStructureCount) {
                  break;
               }
            }

            Iterator<Vec2i> cellsInRing = CircularGridUtils.iterateInRing(0, 0, radius, gridScale);

            while (cellsInRing.hasNext()) {
               Vec2i cell = cellsInRing.next();

               for (StructureLocator.StructureAndPlacement placementInfo : placementsInGrid) {
                  RandomSpreadStructurePlacement placement = placementInfo.placement;
                  Holder<Structure> structure = placementInfo.structure;
                  int potentialChunkX = centerChunkX + cell.x();
                  int potentialChunkZ = centerChunkZ + cell.y();
                  ChunkPos structureChunk = placement.getPotentialStructureChunk(worldSeed, potentialChunkX, potentialChunkZ);
                  candidatePosThisIteration.add(Pair.of(structureChunk, new StructureLocator.StructureAndPlacement(structure, placement)));
               }

               if (useLessPreciseSearch) {
                  flushCandidates(level, searchCenter, findNewlyGeneratedOnly, candidatePosThisIteration, manager, foundStructures);
                  if (foundStructures.size() >= requiredStructureCount) {
                     break label110;
                  }
               }
            }
         }

         flushCandidates(level, searchCenter, findNewlyGeneratedOnly, candidatePosThisIteration, manager, foundStructures);
      }

      foundStructures.sort(Comparator.comparingDouble(LocatedStructure::distSqrt));
      if (foundStructures.size() >= requiredStructureCount) {
         foundStructures = (List<LocatedStructure>)Lists.partition(foundStructures, requiredStructureCount).getFirst();
      }

      if (findNewlyGeneratedOnly) {
         for (LocatedStructure structure : foundStructures) {
            if (structure.start() != null && structure.start().canBeReferenced()) {
               structureManager.addReference(structure.start());
            }
         }
      }

      Supplementaries.LOGGER
         .info(
            "\n Structure locator found {} structures: \n{}",
            foundStructures.size(),
            String.join("\n", foundStructures.stream().map(LocatedStructure::toString).toArray(CharSequence[]::new))
         );
      return foundStructures;
   }

   private static void flushCandidates(
      ServerLevel level,
      BlockPos searchCenter,
      boolean findNewlyGeneratedOnly,
      List<Pair<ChunkPos, StructureLocator.StructureAndPlacement>> candidatePosThisIteration,
      StructureManager manager,
      List<LocatedStructure> found
   ) {
      for (Pair<ChunkPos, StructureLocator.StructureAndPlacement> entry : candidatePosThisIteration) {
         ChunkPos chunkPos = (ChunkPos)entry.getFirst();
         RandomSpreadStructurePlacement placement = ((StructureLocator.StructureAndPlacement)entry.getSecond()).placement;
         Holder<Structure> structure = ((StructureLocator.StructureAndPlacement)entry.getSecond()).structure;
         LocatedStructure located = getStructureThatWillSpawnAt(structure, level, manager, findNewlyGeneratedOnly, placement, chunkPos, searchCenter);
         if (located != null) {
            found.add(located);
         }
      }

      candidatePosThisIteration.clear();
   }

   @Nullable
   private static LocatedStructure getStructureThatWillSpawnAt(
      Holder<Structure> targetStructures,
      LevelReader level,
      StructureManager structureManager,
      boolean skipKnownStructures,
      RandomSpreadStructurePlacement placement,
      ChunkPos chunkPosition,
      BlockPos searchCenter
   ) {
      StructureCheckResult checkResult = structureManager.checkStructurePresence(
         chunkPosition, (Structure)targetStructures.value(), placement, skipKnownStructures
      );
      if (checkResult == StructureCheckResult.START_NOT_PRESENT) {
         return null;
      }

      if (!skipKnownStructures) {
         return LocatedStructure.relativeTo(placement.getLocatePos(chunkPosition), targetStructures, null, searchCenter);
      }

      ChunkAccess chunk = level.getChunk(chunkPosition.x, chunkPosition.z, ChunkStatus.STRUCTURE_STARTS);
      StructureStart structureStart = structureManager.getStartForStructure(SectionPos.bottomOf(chunk), (Structure)targetStructures.value(), chunk);
      return structureStart != null && structureStart.isValid() && structureStart.canBeReferenced()
         ? LocatedStructure.relativeTo(placement.getLocatePos(structureStart.getChunkPos()), targetStructures, structureStart, searchCenter)
         : null;
   }

   @Nullable
   public BlockPos findRandomStructure(TagKey<Structure> structureTag, BlockPos searchCenter, int searchRadius, boolean findUnexploredOnly, ServerLevel level) {
      if (!level.getServer().getWorldData().worldGenOptions().generateStructures()) {
         return null;
      }

      Optional<Named<Structure>> structureSet = level.registryAccess().registryOrThrow(Registries.STRUCTURE).getTag(structureTag);
      if (structureSet.isEmpty()) {
         return null;
      }

      Named<Structure> structures = structureSet.get();
      List<Holder<Structure>> structureList = structures.stream().toList();
      Holder<Structure> chosenStructure = structureList.get(level.random.nextInt(structureList.size()));
      Pair<BlockPos, Holder<Structure>> foundPair = level.getChunkSource()
         .getGenerator()
         .findNearestMapStructure(level, HolderSet.direct(new Holder[]{chosenStructure}), searchCenter, searchRadius, findUnexploredOnly);
      return foundPair != null ? (BlockPos)foundPair.getFirst() : null;
   }

   private record StructureAndPlacement(Holder<Structure> structure, RandomSpreadStructurePlacement placement) {
   }
}
