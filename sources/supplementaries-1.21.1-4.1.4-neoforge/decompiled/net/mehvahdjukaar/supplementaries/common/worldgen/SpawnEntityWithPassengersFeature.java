package net.mehvahdjukaar.supplementaries.common.worldgen;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import java.util.Optional;
import net.mehvahdjukaar.moonlight.api.set.wood.WoodType;
import net.mehvahdjukaar.supplementaries.common.entities.CannonBoatEntity;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.TickTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.entity.vehicle.Boat;
import net.minecraft.world.entity.vehicle.ContainerEntity;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.levelgen.feature.Feature;
import net.minecraft.world.level.levelgen.feature.FeaturePlaceContext;
import net.minecraft.world.level.levelgen.feature.configurations.FeatureConfiguration;
import net.minecraft.world.level.levelgen.structure.pools.StructureTemplatePool.Projection;
import net.minecraft.world.level.levelgen.structure.templatesystem.AlwaysTrueTest;
import net.minecraft.world.level.levelgen.structure.templatesystem.RuleTest;

public class SpawnEntityWithPassengersFeature extends Feature<SpawnEntityWithPassengersFeature.Config> {
   public SpawnEntityWithPassengersFeature() {
      super(SpawnEntityWithPassengersFeature.Config.CODEC);
   }

   private static boolean trySpawningAt(
      FeaturePlaceContext<SpawnEntityWithPassengersFeature.Config> context,
      SpawnEntityWithPassengersFeature.Config config,
      ServerLevel serverLevel,
      BlockPos blockPos,
      WorldGenLevel worldgenLevel
   ) {
      Entity boat = config.entity.create(serverLevel);
      if (boat == null) {
         return false;
      }

      if (boat instanceof Boat b && config.data.boatType.isPresent()) {
         b.setVariant(config.data.boatType.get().toVanillaBoat());
         if (boat instanceof CannonBoatEntity cb) {
            cb.setWoodType(config.data.boatType.get());
         }
      }

      if (boat instanceof ContainerEntity cb && config.data.lootTable.isPresent()) {
         cb.setLootTable(ResourceKey.create(Registries.LOOT_TABLE, config.data.lootTable.get()));
      }

      boat.moveTo(blockPos.getX() + 0.5, blockPos.getY(), blockPos.getZ() + 0.5, 360.0F * context.random().nextFloat(), 0.0F);

      for (EntityType<?> passengerType : config.passengers) {
         Entity passenger = passengerType.create(serverLevel);
         if (passenger != null) {
            passenger.setPos(blockPos.getX(), blockPos.getY(), blockPos.getZ());
            passenger.startRiding(boat);
         }
      }

      for (Entity e : boat.getSelfAndPassengers().toList()) {
         if (e instanceof Mob m) {
            if (config.persistent) {
               m.setPersistenceRequired();
            }

            m.finalizeSpawn(worldgenLevel, worldgenLevel.getCurrentDifficultyAt(blockPos), MobSpawnType.STRUCTURE, null);
         }
      }

      worldgenLevel.addFreshEntityWithPassengers(boat);
      MinecraftServer server = serverLevel.getServer();
      server.tell(new TickTask(server.getTickCount() + 1, () -> {}));
      return true;
   }

   public boolean place(FeaturePlaceContext<SpawnEntityWithPassengersFeature.Config> context) {
      SpawnEntityWithPassengersFeature.Config config = (SpawnEntityWithPassengersFeature.Config)context.config();
      BlockPos blockPos = context.origin();
      WorldGenLevel level = context.level();
      ServerLevel serverLevel = level.getLevel();

      for (int i = 0; i < config.attempts + 5; i++) {
         int dx = context.random().nextIntBetweenInclusive(-config.spread, config.spread);
         int dz = context.random().nextIntBetweenInclusive(-config.spread, config.spread);
         BlockPos spawnPos = blockPos.offset(dx, 0, dz);
         if (config.projection == Projection.TERRAIN_MATCHING) {
            int y = level.getHeight(Types.WORLD_SURFACE_WG, blockPos.getX(), blockPos.getZ());
            spawnPos = spawnPos.atY(y);
         }

         if (level.isEmptyBlock(spawnPos)) {
            BlockPos groundPos = spawnPos.below();
            if (config.groundRule.test(level.getBlockState(groundPos), context.random())
               && level.hasChunkAt(groundPos)
               && trySpawningAt(context, config, serverLevel, spawnPos, level)) {
               return true;
            }
         }
      }

      return false;
   }

   public record Config(
      EntityType<?> entity,
      List<EntityType<?>> passengers,
      int spread,
      Projection projection,
      int attempts,
      RuleTest groundRule,
      boolean persistent,
      SpawnEntityWithPassengersFeature.ExtraData data
   ) implements FeatureConfiguration {
      public static final Codec<SpawnEntityWithPassengersFeature.Config> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               BuiltInRegistries.ENTITY_TYPE.byNameCodec().fieldOf("entity").forGetter(SpawnEntityWithPassengersFeature.Config::entity),
               BuiltInRegistries.ENTITY_TYPE
                  .byNameCodec()
                  .listOf()
                  .optionalFieldOf("passengers", List.of())
                  .forGetter(SpawnEntityWithPassengersFeature.Config::passengers),
               Codec.INT.optionalFieldOf("spread", 0).forGetter(SpawnEntityWithPassengersFeature.Config::spread),
               Projection.CODEC.optionalFieldOf("projection", Projection.RIGID).forGetter(SpawnEntityWithPassengersFeature.Config::projection),
               Codec.INT.optionalFieldOf("attempts", 1).forGetter(SpawnEntityWithPassengersFeature.Config::attempts),
               RuleTest.CODEC.optionalFieldOf("ground_rule", AlwaysTrueTest.INSTANCE).forGetter(SpawnEntityWithPassengersFeature.Config::groundRule),
               Codec.BOOL.optionalFieldOf("persistent", true).forGetter(SpawnEntityWithPassengersFeature.Config::persistent),
               SpawnEntityWithPassengersFeature.ExtraData.CODEC
                  .optionalFieldOf("data", SpawnEntityWithPassengersFeature.ExtraData.EMPTY)
                  .forGetter(SpawnEntityWithPassengersFeature.Config::data)
            )
            .apply(instance, SpawnEntityWithPassengersFeature.Config::new)
      );
   }

   record ExtraData(Optional<WoodType> boatType, Optional<ResourceLocation> lootTable) {
      public static final SpawnEntityWithPassengersFeature.ExtraData EMPTY = new SpawnEntityWithPassengersFeature.ExtraData(Optional.empty(), Optional.empty());
      private static final Codec<SpawnEntityWithPassengersFeature.ExtraData> CODEC = RecordCodecBuilder.create(
         instance -> instance.group(
               WoodType.CODEC.optionalFieldOf("boat_type").forGetter(SpawnEntityWithPassengersFeature.ExtraData::boatType),
               ResourceLocation.CODEC.optionalFieldOf("loot_table").forGetter(SpawnEntityWithPassengersFeature.ExtraData::lootTable)
            )
            .apply(instance, SpawnEntityWithPassengersFeature.ExtraData::new)
      );
   }
}
