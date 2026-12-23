package noppes.npcs;

import com.google.common.collect.Lists;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ChunkHolder;
import net.minecraft.server.level.ChunkMap;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.AbortableIterationConsumer.Continuation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobSpawnType;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.entity.EntitySectionStorage;
import net.minecraft.world.level.levelgen.Heightmap.Types;
import net.minecraft.world.level.pathfinder.PathComputationType;
import net.minecraft.world.phys.AABB;
import noppes.npcs.controllers.SpawnController;
import noppes.npcs.controllers.data.SpawnData;
import noppes.npcs.entity.EntityCustomNpc;
import noppes.npcs.entity.EntityNPCInterface;
import noppes.npcs.mixin.ChunkMapMixin;
import noppes.npcs.mixin.PersistentEntitySectionManagerMixin;
import noppes.npcs.mixin.ServerLevelMixin;

public class NPCSpawning {
   public static void findChunksForSpawning(ServerLevel level) {
      if (!SpawnController.instance.data.isEmpty() && level.getGameTime() % 400L == 0L) {
         EntitySectionStorage<Entity> sectionManager = ((PersistentEntitySectionManagerMixin)((ServerLevelMixin)level).entityManager()).sectionStorage();
         ChunkMap chunkManager = level.getChunkSource().chunkMap;
         List<ChunkHolder> list = new ArrayList<>(((ChunkMapMixin)chunkManager).visibleChunkMap().values());
         Collections.shuffle(list);

         for (ChunkHolder chunkHolder : list) {
            LevelChunk levelchunk = chunkHolder.getTickingChunk();
            if (levelchunk == null) {
               break;
            }

            ChunkPos pos = levelchunk.getPos();
            Biome biome = (Biome)level.getBiome(pos.getWorldPosition()).value();
            if (SpawnController.instance.hasSpawnList(level.registryAccess().registryOrThrow(Registries.BIOME).getKey(biome))) {
               AABB bb = new AABB(pos.getMinBlockX(), 0.0, pos.getMinBlockZ(), pos.getMaxBlockX(), level.getMaxBuildHeight(), pos.getMaxBlockZ());
               List<Entity> entities = Lists.newArrayList();
               sectionManager.getEntities(EntityType.PLAYER, bb.inflate(4.0), e -> {
                  entities.add(e);
                  return Continuation.CONTINUE;
               });
               if (entities.isEmpty()) {
                  sectionManager.getEntities(CustomEntities.entityCustomNpc, bb, e -> {
                     entities.add(e);
                     return Continuation.CONTINUE;
                  });
                  if (entities.size() < CustomNpcs.NpcNaturalSpawningChunkLimit) {
                     spawnChunk(level, levelchunk);
                  }
               }
            }
         }
      }
   }

   private static void spawnChunk(ServerLevel level, LevelChunk chunk) {
      BlockPos chunkposition = getChunk(level, chunk);
      int j1 = chunkposition.getX();
      int k1 = chunkposition.getY();
      int l1 = chunkposition.getZ();

      for (int i = 0; i < 3; i++) {
         int x = j1;
         int y = k1;
         int z = l1;
         byte b1 = 6;
         x += level.random.nextInt(b1) - level.random.nextInt(b1);
         z += level.random.nextInt(b1) - level.random.nextInt(b1);
         BlockPos pos = new BlockPos(x, y, z);
         ResourceLocation name = level.registryAccess().registryOrThrow(Registries.BIOME).getKey((Biome)level.getBiome(pos).value());
         SpawnData data = SpawnController.instance.getRandomSpawnData(name);
         if (data != null && !data.data.isEmpty() && canCreatureTypeSpawnAtLocation(data, level, pos)) {
            spawnData(data, level, pos);
         }
      }
   }

   public static int countNPCs(ServerLevel level) {
      int count = 0;

      for (Entity entity : level.getAllEntities()) {
         if (entity instanceof EntityNPCInterface) {
            count++;
         }
      }

      return count;
   }

   private static BlockPos getChunk(Level level, LevelChunk chunk) {
      ChunkPos chunkpos = chunk.getPos();
      int i = chunkpos.getMinBlockX() + level.random.nextInt(16);
      int j = chunkpos.getMinBlockZ() + level.random.nextInt(16);
      int k = chunk.getHeight(Types.WORLD_SURFACE, i, j) + 1;
      int l = level.random.nextInt(k + 1);
      return new BlockPos(i, l, j);
   }

   public static void performLevelGenSpawning(ServerLevelAccessor level, Biome biome, int x, int z, RandomSource rand) {
      if (!(biome.getMobSettings().getCreatureProbability() >= 1.0F)
         && !(biome.getMobSettings().getCreatureProbability() < 0.0F)
         && SpawnController.instance.hasSpawnList(level.registryAccess().registryOrThrow(Registries.BIOME).getKey(biome))) {
         int tries = 0;

         while (rand.nextFloat() < biome.getMobSettings().getCreatureProbability()) {
            if (++tries > 20) {
               break;
            }

            SpawnData data = SpawnController.instance.getRandomSpawnData(level.registryAccess().registryOrThrow(Registries.BIOME).getKey(biome));
            int size = 16;
            int j1 = x + rand.nextInt(size);
            int k1 = z + rand.nextInt(size);
            int l1 = j1;
            int i2 = k1;

            for (int k2 = 0; k2 < 4; k2++) {
               BlockPos pos = getTopNonCollidingPos(level, CustomEntities.entityCustomNpc, j1, k1);
               if (canCreatureTypeSpawnAtLocation(data, level, pos)) {
                  if (spawnData(data, level, pos)) {
                     break;
                  }
               } else {
                  j1 += rand.nextInt(5) - rand.nextInt(5);

                  for (k1 += rand.nextInt(5) - rand.nextInt(5);
                     j1 < x || j1 >= x + size || k1 < z || k1 >= z + size;
                     k1 = i2 + rand.nextInt(5) - rand.nextInt(5)
                  ) {
                     j1 = l1 + rand.nextInt(5) - rand.nextInt(5);
                  }
               }
            }
         }
      }
   }

   private static boolean spawnData(SpawnData data, ServerLevelAccessor level, BlockPos pos) {
      try {
         CompoundTag nbt = data.getCompound(1);
         if (nbt == null) {
            return false;
         }

         Entity entity = (Entity)EntityType.create(nbt, level.getLevel()).orElse(null);
         if (entity == null || !(entity instanceof Mob entityliving)) {
            return false;
         }

         if (entity instanceof EntityCustomNpc npc) {
            npc.stats.spawnCycle = 4;
            npc.stats.respawnTime = 0;
            npc.ais.returnToStart = false;
            npc.ais.setStartPos(pos);
         }

         entity.moveTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
      } catch (Exception exception) {
         exception.printStackTrace();
         return false;
      }

      if (entityliving.checkSpawnRules(level, MobSpawnType.NATURAL) && entityliving.checkSpawnObstruction(level)) {
         level.getServer().submit(() -> level.addFreshEntity(entityliving));
         return true;
      } else {
         return false;
      }
   }

   public static float getLightLevel(LevelReader level, BlockPos pos) {
      int blockLight = level.getBrightness(LightLayer.BLOCK, pos);
      int skyLight = level.getBrightness(LightLayer.SKY, pos);
      int skyDarken = level.getSkyDarken();
      float skyLightValue = (11.0F - skyDarken) * 15.0F / 11.0F;
      return Math.max(blockLight, skyLight / 15.0F * skyLightValue);
   }

   public static boolean canCreatureTypeSpawnAtLocation(SpawnData data, LevelReader level, BlockPos pos) {
      if (!level.getWorldBorder().isWithinBounds(pos) || !level.noCollision(CustomEntities.entityCustomNpc.getSpawnAABB(pos.getX(), pos.getY(), pos.getZ()))) {
         return false;
      }

      if ((data.type != 1 || !(getLightLevel(level, pos) > 8.0F)) && (data.type != 2 || !(getLightLevel(level, pos) <= 8.0F))) {
         BlockState state = level.getBlockState(pos);
         Block block = state.getBlock();
         if (data.liquid) {
            return state.liquid() && level.getBlockState(pos.below()).liquid() && !level.getBlockState(pos.above()).isRedstoneConductor(level, pos.above());
         }

         BlockPos blockpos1 = pos.below();
         BlockState state1 = level.getBlockState(blockpos1);
         Block block1 = state1.getBlock();
         boolean flag = block1 != Blocks.BEDROCK && block1 != Blocks.BARRIER;
         BlockPos down = blockpos1.below();
         flag |= level.getBlockState(down).isValidSpawn(level, down, CustomEntities.entityCustomNpc);
         return flag && !state.isSignalSource() && !state.liquid() && !level.getBlockState(pos.above()).isSignalSource();
      } else {
         return false;
      }
   }

   private static BlockPos getTopNonCollidingPos(LevelReader p_208498_0_, EntityType<?> p_208498_1_, int p_208498_2_, int p_208498_3_) {
      int i = p_208498_0_.getHeight(Types.MOTION_BLOCKING_NO_LEAVES, p_208498_2_, p_208498_3_);
      MutableBlockPos blockpos$mutable = new MutableBlockPos(p_208498_2_, i, p_208498_3_);
      if (p_208498_0_.dimensionType().hasCeiling()) {
         do {
            blockpos$mutable.move(Direction.DOWN);
         } while (!p_208498_0_.getBlockState(blockpos$mutable).isAir());

         do {
            blockpos$mutable.move(Direction.DOWN);
         } while (p_208498_0_.getBlockState(blockpos$mutable).isAir() && blockpos$mutable.getY() > 0);
      }

      BlockPos blockpos = blockpos$mutable.below();
      return p_208498_0_.getBlockState(blockpos).isPathfindable(PathComputationType.LAND) ? blockpos : blockpos$mutable.immutable();
   }
}
