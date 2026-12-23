package net.mehvahdjukaar.supplementaries.reg;

import java.util.function.Supplier;
import net.mehvahdjukaar.moonlight.api.platform.RegHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.worldgen.BarnaclesMultifaceGrowthFeature;
import net.mehvahdjukaar.supplementaries.common.worldgen.BasaltAshFeature;
import net.mehvahdjukaar.supplementaries.common.worldgen.GalleonStructure;
import net.mehvahdjukaar.supplementaries.common.worldgen.MineshaftElevatorPiece;
import net.mehvahdjukaar.supplementaries.common.worldgen.RandomSpreadStructurePlacementWithExclusion;
import net.mehvahdjukaar.supplementaries.common.worldgen.RemoveDisabledBlocksProcessor;
import net.mehvahdjukaar.supplementaries.common.worldgen.RoadSignFeature;
import net.mehvahdjukaar.supplementaries.common.worldgen.RoadSignStructure;
import net.mehvahdjukaar.supplementaries.common.worldgen.SpawnEntityWithPassengersFeature;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.structure.StructureType;
import net.minecraft.world.level.levelgen.structure.pieces.StructurePieceType;
import net.minecraft.world.level.levelgen.structure.placement.StructurePlacementType;
import net.minecraft.world.level.levelgen.structure.templatesystem.StructureProcessorType;

public class ModWorldgen {
   public static final Supplier<StructurePlacementType<RandomSpreadStructurePlacementWithExclusion>> RANDOM_SPREAD_WITH_EXCLUSION_PLACEMENT = RegHelper.register(
      Supplementaries.res("random_spread_with_exclusion"), () -> () -> RandomSpreadStructurePlacementWithExclusion.CODEC, Registries.STRUCTURE_PLACEMENT
   );
   public static final Supplier<StructureType<RoadSignStructure>> ROAD_SIGN_STRUCTURE = RegHelper.registerStructure(
      Supplementaries.res("road_sign"), RoadSignStructure.Type::new
   );
   public static final Supplier<StructureProcessorType<RemoveDisabledBlocksProcessor>> REMOVE_DISABLED_PROCESSOR = RegHelper.register(
      Supplementaries.res("remove_disabled_blocks"), () -> () -> RemoveDisabledBlocksProcessor.CODEC, Registries.STRUCTURE_PROCESSOR
   );
   public static final Supplier<StructurePieceType> MINESHAFT_ELEVATOR_PIECE = RegHelper.registerStructurePiece(
      Supplementaries.res("mineshaft_elevator"), MineshaftElevatorPiece::new
   );
   public static final Supplier<StructureType<GalleonStructure>> GALLEON_STRUCTURE = RegHelper.registerStructure(
      Supplementaries.res("galleon"), GalleonStructure.Type::new
   );
   public static final Supplier<Feature<SpawnEntityWithPassengersFeature.Config>> ENTITY_WITH_PASSENGERS_FEATURE = RegHelper.registerFeature(
      Supplementaries.res("spawn_entity_with_passengers"), SpawnEntityWithPassengersFeature::new
   );
   public static final Supplier<Feature<RoadSignFeature.Config>> ROAD_SIGN_FEATURE = RegHelper.registerFeature(
      Supplementaries.res("road_sign"), RoadSignFeature::new
   );
   public static final Supplier<Feature<BasaltAshFeature.Config>> BASALT_ASH_FEATURE = RegHelper.registerFeature(
      Supplementaries.res("surface_scan_random_patch"), BasaltAshFeature::new
   );
   public static final Supplier<Feature<BarnaclesMultifaceGrowthFeature.Config>> BARNACLES_GROWTH = RegHelper.registerFeature(
      Supplementaries.res("barnacles_multiface_growth"), BarnaclesMultifaceGrowthFeature::new
   );

   public static void init() {
   }
}
