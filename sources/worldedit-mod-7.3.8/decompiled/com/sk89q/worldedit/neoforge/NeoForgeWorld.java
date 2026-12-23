package com.sk89q.worldedit.neoforge;

import com.google.common.base.Preconditions;
import com.google.common.cache.CacheBuilder;
import com.google.common.cache.CacheLoader;
import com.google.common.cache.LoadingCache;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Sets;
import com.google.common.collect.Streams;
import com.google.common.util.concurrent.Futures;
import com.sk89q.worldedit.EditSession;
import com.sk89q.worldedit.WorldEditException;
import com.sk89q.worldedit.blocks.BaseItem;
import com.sk89q.worldedit.blocks.BaseItemStack;
import com.sk89q.worldedit.entity.BaseEntity;
import com.sk89q.worldedit.extent.Extent;
import com.sk89q.worldedit.function.mask.AbstractExtentMask;
import com.sk89q.worldedit.function.mask.Mask;
import com.sk89q.worldedit.internal.Constants;
import com.sk89q.worldedit.math.BlockVector2;
import com.sk89q.worldedit.math.BlockVector3;
import com.sk89q.worldedit.math.Vector3;
import com.sk89q.worldedit.neoforge.internal.NBTConverter;
import com.sk89q.worldedit.neoforge.internal.NeoForgeEntity;
import com.sk89q.worldedit.neoforge.internal.NeoForgeServerLevelDelegateProxy;
import com.sk89q.worldedit.neoforge.internal.NeoForgeWorldNativeAccess;
import com.sk89q.worldedit.regions.Region;
import com.sk89q.worldedit.util.Direction;
import com.sk89q.worldedit.util.Location;
import com.sk89q.worldedit.util.SideEffect;
import com.sk89q.worldedit.util.SideEffectSet;
import com.sk89q.worldedit.util.TreeGenerator;
import com.sk89q.worldedit.util.concurrency.LazyReference;
import com.sk89q.worldedit.util.io.file.SafeFiles;
import com.sk89q.worldedit.world.AbstractWorld;
import com.sk89q.worldedit.world.RegenOptions;
import com.sk89q.worldedit.world.World;
import com.sk89q.worldedit.world.biome.BiomeType;
import com.sk89q.worldedit.world.block.BaseBlock;
import com.sk89q.worldedit.world.block.BlockState;
import com.sk89q.worldedit.world.block.BlockStateHolder;
import com.sk89q.worldedit.world.generation.ConfiguredFeatureType;
import com.sk89q.worldedit.world.generation.StructureType;
import com.sk89q.worldedit.world.item.ItemTypes;
import com.sk89q.worldedit.world.weather.WeatherType;
import com.sk89q.worldedit.world.weather.WeatherTypes;
import java.lang.ref.WeakReference;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.OptionalLong;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.ThreadLocalRandom;
import javax.annotation.Nullable;
import net.minecraft.Util;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.data.worldgen.features.EndFeatures;
import net.minecraft.data.worldgen.features.TreeFeatures;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerChunkCache;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.util.thread.BlockableEventLoop;
import net.minecraft.world.Clearable;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.WorldGenLevel;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.LiquidBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.PalettedContainer;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.LevelStem;
import net.minecraft.world.level.levelgen.WorldOptions;
import net.minecraft.world.level.levelgen.feature.ConfiguredFeature;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.levelgen.structure.Structure;
import net.minecraft.world.level.levelgen.structure.StructureStart;
import net.minecraft.world.level.storage.LevelData;
import net.minecraft.world.level.storage.LevelStorageSource;
import net.minecraft.world.level.storage.PrimaryLevelData;
import net.minecraft.world.level.storage.ServerLevelData;
import net.minecraft.world.level.storage.LevelStorageSource.LevelStorageAccess;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.BlockHitResult;
import org.enginehub.linbus.common.LinTagId;
import org.enginehub.linbus.tree.LinCompoundTag;

public class NeoForgeWorld extends AbstractWorld {
   private static final RandomSource random = RandomSource.create();
   private final WeakReference<ServerLevel> worldRef;
   private final NeoForgeWorldNativeAccess nativeAccess;
   private static final LoadingCache<ServerLevel, WorldEditFakePlayer> fakePlayers = CacheBuilder.newBuilder()
      .weakKeys()
      .softValues()
      .build(CacheLoader.from(WorldEditFakePlayer::new));

   private static ResourceLocation getDimensionRegistryKey(ServerLevel world) {
      return Objects.requireNonNull(world.getServer(), "server cannot be null")
         .registryAccess()
         .registryOrThrow(Registries.DIMENSION_TYPE)
         .getKey(world.dimensionType());
   }

   NeoForgeWorld(ServerLevel world) {
      Preconditions.checkNotNull(world);
      this.worldRef = new WeakReference<>(world);
      this.nativeAccess = new NeoForgeWorldNativeAccess(this.worldRef);
   }

   public ServerLevel getWorld() {
      ServerLevel world = this.worldRef.get();
      if (world != null) {
         return world;
      } else {
         throw new RuntimeException("The reference to the world was lost (i.e. the world may have been unloaded)");
      }
   }

   @Override
   public String getName() {
      return ((ServerLevelData)this.getWorld().getLevelData()).getLevelName();
   }

   @Override
   public String id() {
      return this.getName() + "_" + getDimensionRegistryKey(this.getWorld());
   }

   @Override
   public Path getStoragePath() {
      ServerLevel world = this.getWorld();
      return world.getServer().storageSource.getDimensionPath(world.dimension());
   }

   @Override
   public <B extends BlockStateHolder<B>> boolean setBlock(BlockVector3 position, B block, SideEffectSet sideEffects) throws WorldEditException {
      this.clearContainerBlockContents(position);
      return this.nativeAccess.setBlock(position, block, sideEffects);
   }

   @Override
   public Set<SideEffect> applySideEffects(BlockVector3 position, BlockState previousType, SideEffectSet sideEffectSet) {
      this.nativeAccess.applySideEffects(position, previousType, sideEffectSet);
      return Sets.intersection(NeoForgeWorldEdit.inst.getPlatform().getSupportedSideEffects(), sideEffectSet.getSideEffectsToApply());
   }

   @Override
   public int getBlockLightLevel(BlockVector3 position) {
      Preconditions.checkNotNull(position);
      return this.getWorld().getLightEmission(NeoForgeAdapter.toBlockPos(position));
   }

   @Override
   public boolean clearContainerBlockContents(BlockVector3 position) {
      Preconditions.checkNotNull(position);
      BlockEntity tile = this.getWorld().getBlockEntity(NeoForgeAdapter.toBlockPos(position));
      if (tile instanceof Clearable) {
         ((Clearable)tile).clearContent();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public BiomeType getBiome(BlockVector3 position) {
      Preconditions.checkNotNull(position);
      LevelChunk chunk = this.getWorld().getChunk(position.x() >> 4, position.z() >> 4);
      return this.getBiomeInChunk(position, chunk);
   }

   private BiomeType getBiomeInChunk(BlockVector3 position, ChunkAccess chunk) {
      return NeoForgeAdapter.adapt((Biome)chunk.getNoiseBiome(position.x() >> 2, position.y() >> 2, position.z() >> 2).value());
   }

   @Override
   public boolean setBiome(BlockVector3 position, BiomeType biome) {
      Preconditions.checkNotNull(position);
      Preconditions.checkNotNull(biome);
      LevelChunk chunk = this.getWorld().getChunk(position.x() >> 4, position.z() >> 4);
      PalettedContainer<Holder<Biome>> biomes = (PalettedContainer<Holder<Biome>>)chunk.getSection(chunk.getSectionIndex(position.y())).getBiomes();
      biomes.getAndSetUnchecked(
         position.x() & 3,
         position.y() & 3,
         position.z() & 3,
         ((Registry)this.getWorld().registryAccess().registry(Registries.BIOME).orElseThrow())
            .getHolderOrThrow(ResourceKey.create(Registries.BIOME, ResourceLocation.parse(biome.id())))
      );
      chunk.setUnsaved(true);
      return true;
   }

   @Override
   public boolean useItem(BlockVector3 position, BaseItem item, Direction face) {
      ItemStack stack = NeoForgeAdapter.adapt(new BaseItemStack(item.getType(), item.getNbtReference(), 1));
      ServerLevel world = this.getWorld();

      WorldEditFakePlayer fakePlayer;
      try {
         fakePlayer = (WorldEditFakePlayer)fakePlayers.get(world);
      } catch (ExecutionException ignored) {
         return false;
      }

      fakePlayer.setItemInHand(InteractionHand.MAIN_HAND, stack);
      fakePlayer.absMoveTo(position.x(), position.y(), position.z(), (float)face.toVector().toYaw(), (float)face.toVector().toPitch());
      BlockPos blockPos = NeoForgeAdapter.toBlockPos(position);
      BlockHitResult rayTraceResult = new BlockHitResult(NeoForgeAdapter.toVec3(position), NeoForgeAdapter.adapt(face), blockPos, false);
      UseOnContext itemUseContext = new UseOnContext(fakePlayer, InteractionHand.MAIN_HAND, rayTraceResult);
      InteractionResult used = stack.onItemUseFirst(itemUseContext);
      if (used != InteractionResult.SUCCESS) {
         InteractionResult resultType = this.getWorld()
            .getBlockState(blockPos)
            .useItemOn(stack, world, fakePlayer, InteractionHand.MAIN_HAND, rayTraceResult)
            .result();
         if (resultType.consumesAction()) {
            used = resultType;
         } else {
            used = stack.getItem().use(world, fakePlayer, InteractionHand.MAIN_HAND).getResult();
         }
      }

      return used == InteractionResult.SUCCESS;
   }

   @Override
   public void dropItem(Vector3 position, BaseItemStack item) {
      Preconditions.checkNotNull(position);
      Preconditions.checkNotNull(item);
      if (item.getType() != ItemTypes.AIR) {
         ItemEntity entity = new ItemEntity(this.getWorld(), position.x(), position.y(), position.z(), NeoForgeAdapter.adapt(item));
         entity.setPickUpDelay(10);
         this.getWorld().addFreshEntity(entity);
      }
   }

   @Override
   public void simulateBlockMine(BlockVector3 position) {
      BlockPos pos = NeoForgeAdapter.toBlockPos(position);
      this.getWorld().destroyBlock(pos, true);
   }

   @Override
   public boolean canPlaceAt(BlockVector3 position, BlockState blockState) {
      return NeoForgeAdapter.adapt(blockState).canSurvive(this.getWorld(), NeoForgeAdapter.toBlockPos(position));
   }

   @Override
   public boolean regenerate(Region region, Extent extent, RegenOptions options) {
      try {
         this.doRegen(region, extent, options);
         return true;
      } catch (Exception e) {
         throw new IllegalStateException("Regen failed", e);
      }
   }

   private void doRegen(Region region, Extent extent, RegenOptions options) throws Exception {
      Path tempDir = Files.createTempDirectory("WorldEditWorldGen");
      LevelStorageSource levelStorage = LevelStorageSource.createDefault(tempDir);

      try {
         LevelStorageAccess session = levelStorage.createAccess("WorldEditTempGen");

         try {
            ServerLevel originalWorld = this.getWorld();
            PrimaryLevelData levelProperties = (PrimaryLevelData)originalWorld.getServer().getWorldData().overworldData();
            WorldOptions originalOpts = levelProperties.worldGenOptions();
            long seed = options.getSeed().orElse(originalWorld.getSeed());
            levelProperties.worldOptions = options.getSeed().isPresent() ? originalOpts.withSeed(OptionalLong.of(seed)) : originalOpts;
            ResourceKey<Level> worldRegKey = originalWorld.dimension();

            try {
               ServerLevel serverWorld = new ServerLevel(
                  originalWorld.getServer(),
                  Util.backgroundExecutor(),
                  session,
                  (ServerLevelData)originalWorld.getLevelData(),
                  worldRegKey,
                  new LevelStem(originalWorld.dimensionTypeRegistration(), originalWorld.getChunkSource().getGenerator()),
                  new WorldEditGenListener(),
                  originalWorld.isDebug(),
                  seed,
                  ImmutableList.of(),
                  false,
                  originalWorld.getRandomSequences()
               );

               try {
                  this.regenForWorld(region, extent, serverWorld, options);

                  while (originalWorld.getServer().pollTask()) {
                     Thread.yield();
                  }
               } catch (Throwable var32) {
                  try {
                     serverWorld.close();
                  } catch (Throwable var31) {
                     var32.addSuppressed(var31);
                  }

                  throw var32;
               }

               serverWorld.close();
            } finally {
               levelProperties.worldOptions = originalOpts;
            }
         } catch (Throwable var34) {
            if (session != null) {
               try {
                  session.close();
               } catch (Throwable var30) {
                  var34.addSuppressed(var30);
               }
            }

            throw var34;
         }

         if (session != null) {
            session.close();
         }
      } finally {
         SafeFiles.tryHardToDeleteDir(tempDir);
      }
   }

   private void regenForWorld(Region region, Extent extent, ServerLevel serverWorld, RegenOptions options) throws WorldEditException {
      List<CompletableFuture<ChunkAccess>> chunkLoadings = this.submitChunkLoadTasks(region, serverWorld);
      BlockableEventLoop<Runnable> executor = serverWorld.getChunkSource().mainThreadProcessor;
      executor.managedBlock(
         () -> chunkLoadings.stream().anyMatch(ftr -> ftr.isDone() && Futures.getUnchecked(ftr) == null)
            ? false
            : chunkLoadings.stream().allMatch(CompletableFuture::isDone)
      );
      Map<ChunkPos, ChunkAccess> chunks = new HashMap<>();

      for (CompletableFuture<ChunkAccess> future : chunkLoadings) {
         ChunkAccess chunk = future.getNow(null);
         Preconditions.checkState(chunk != null, "Failed to generate a chunk, regen failed.");
         chunks.put(chunk.getPos(), chunk);
      }

      for (BlockVector3 vec : region) {
         BlockPos pos = NeoForgeAdapter.toBlockPos(vec);
         ChunkAccess chunk = chunks.get(new ChunkPos(pos));
         BlockStateHolder<?> state = NeoForgeAdapter.adapt(chunk.getBlockState(pos));
         BlockEntity blockEntity = chunk.getBlockEntity(pos);
         if (blockEntity != null) {
            CompoundTag tag = blockEntity.saveWithId(serverWorld.registryAccess());
            state = state.toBaseBlock(LazyReference.from(() -> NBTConverter.fromNative(tag)));
         }

         extent.setBlock(vec, state.toBaseBlock());
         if (options.shouldRegenBiomes()) {
            BiomeType biome = this.getBiomeInChunk(vec, chunk);
            extent.setBiome(vec, biome);
         }
      }
   }

   private List<CompletableFuture<ChunkAccess>> submitChunkLoadTasks(Region region, ServerLevel world) {
      List<CompletableFuture<ChunkAccess>> chunkLoadings = new ArrayList<>();

      for (BlockVector2 chunk : region.getChunks()) {
         chunkLoadings.add(
            world.getChunkSource().getChunkFuture(chunk.x(), chunk.z(), ChunkStatus.FEATURES, true).thenApply(either -> (ChunkAccess)either.orElse(null))
         );
      }

      return chunkLoadings;
   }

   @Nullable
   private static ResourceKey<ConfiguredFeature<?, ?>> createTreeFeatureGenerator(TreeGenerator.TreeType type) {
      return switch (type) {
         case TREE -> TreeFeatures.OAK;
         case BIG_TREE -> TreeFeatures.FANCY_OAK;
         case REDWOOD -> TreeFeatures.SPRUCE;
         case TALL_REDWOOD -> TreeFeatures.MEGA_SPRUCE;
         case MEGA_REDWOOD -> TreeFeatures.MEGA_PINE;
         case BIRCH -> TreeFeatures.BIRCH;
         case JUNGLE -> TreeFeatures.MEGA_JUNGLE_TREE;
         case SMALL_JUNGLE -> TreeFeatures.JUNGLE_TREE;
         case SHORT_JUNGLE -> TreeFeatures.JUNGLE_TREE_NO_VINE;
         case JUNGLE_BUSH -> TreeFeatures.JUNGLE_BUSH;
         case SWAMP -> TreeFeatures.SWAMP_OAK;
         case ACACIA -> TreeFeatures.ACACIA;
         case DARK_OAK -> TreeFeatures.DARK_OAK;
         case TALL_BIRCH -> TreeFeatures.SUPER_BIRCH_BEES_0002;
         case RED_MUSHROOM -> TreeFeatures.HUGE_RED_MUSHROOM;
         case BROWN_MUSHROOM -> TreeFeatures.HUGE_BROWN_MUSHROOM;
         case WARPED_FUNGUS -> TreeFeatures.WARPED_FUNGUS;
         case CRIMSON_FUNGUS -> TreeFeatures.CRIMSON_FUNGUS;
         case CHORUS_PLANT -> EndFeatures.CHORUS_PLANT;
         case MANGROVE -> TreeFeatures.MANGROVE;
         case TALL_MANGROVE -> TreeFeatures.TALL_MANGROVE;
         case CHERRY -> TreeFeatures.CHERRY;
         case RANDOM -> createTreeFeatureGenerator(TreeGenerator.TreeType.values()[ThreadLocalRandom.current().nextInt(TreeGenerator.TreeType.values().length)]);
         default -> null;
      };
   }

   @Override
   public boolean generateTree(TreeGenerator.TreeType type, EditSession editSession, BlockVector3 position) {
      ServerLevel world = this.getWorld();
      ConfiguredFeature<?, ?> generator = Optional.ofNullable(createTreeFeatureGenerator(type))
         .map(k -> (ConfiguredFeature<?, ?>)world.registryAccess().registryOrThrow(Registries.CONFIGURED_FEATURE).get(k))
         .orElse(null);
      ServerChunkCache chunkManager = world.getChunkSource();
      if (type == TreeGenerator.TreeType.CHORUS_PLANT) {
         position = position.add(0, 1, 0);
      }

      WorldGenLevel levelProxy = NeoForgeServerLevelDelegateProxy.newInstance(editSession, world);
      return generator != null && generator.place(levelProxy, chunkManager.getGenerator(), random, NeoForgeAdapter.toBlockPos(position));
   }

   @Override
   public boolean generateFeature(ConfiguredFeatureType type, EditSession editSession, BlockVector3 position) {
      ServerLevel world = this.getWorld();
      ConfiguredFeature<?, ?> k = (ConfiguredFeature<?, ?>)world.registryAccess()
         .registryOrThrow(Registries.CONFIGURED_FEATURE)
         .get(ResourceLocation.tryParse(type.id()));
      ServerChunkCache chunkManager = world.getChunkSource();
      WorldGenLevel levelProxy = NeoForgeServerLevelDelegateProxy.newInstance(editSession, world);
      return k != null && k.place(levelProxy, chunkManager.getGenerator(), random, NeoForgeAdapter.toBlockPos(position));
   }

   @Override
   public boolean generateStructure(StructureType type, EditSession editSession, BlockVector3 position) {
      ServerLevel world = this.getWorld();
      Structure k = (Structure)world.registryAccess().registryOrThrow(Registries.STRUCTURE).get(ResourceLocation.tryParse(type.id()));
      if (k == null) {
         return false;
      }

      ServerChunkCache chunkManager = world.getChunkSource();
      WorldGenLevel proxyLevel = NeoForgeServerLevelDelegateProxy.newInstance(editSession, world);
      ChunkPos chunkPos = new ChunkPos(new BlockPos(position.x(), position.y(), position.z()));
      StructureStart structureStart = k.generate(
         world.registryAccess(),
         chunkManager.getGenerator(),
         chunkManager.getGenerator().getBiomeSource(),
         chunkManager.randomState(),
         world.getStructureManager(),
         world.getSeed(),
         chunkPos,
         0,
         proxyLevel,
         biome -> true
      );
      if (!structureStart.isValid()) {
         return false;
      }

      BoundingBox boundingBox = structureStart.getBoundingBox();
      ChunkPos min = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.minX()), SectionPos.blockToSectionCoord(boundingBox.minZ()));
      ChunkPos max = new ChunkPos(SectionPos.blockToSectionCoord(boundingBox.maxX()), SectionPos.blockToSectionCoord(boundingBox.maxZ()));
      ChunkPos.rangeClosed(min, max)
         .forEach(
            chunkPosx -> structureStart.placeInChunk(
               proxyLevel,
               world.structureManager(),
               chunkManager.getGenerator(),
               world.getRandom(),
               new BoundingBox(
                  chunkPosx.getMinBlockX(),
                  world.getMinBuildHeight(),
                  chunkPosx.getMinBlockZ(),
                  chunkPosx.getMaxBlockX(),
                  world.getMaxBuildHeight(),
                  chunkPosx.getMaxBlockZ()
               ),
               chunkPosx
            )
         );
      return true;
   }

   @Override
   public void checkLoadedChunk(BlockVector3 pt) {
      this.getWorld().getChunk(NeoForgeAdapter.toBlockPos(pt));
   }

   @Override
   public void fixAfterFastMode(Iterable<BlockVector2> chunks) {
      this.fixLighting(chunks);
   }

   @Override
   public void sendBiomeUpdates(Iterable<BlockVector2> chunks) {
      List<ChunkAccess> nativeChunks = chunks instanceof Collection<BlockVector2> chunkCollection
         ? Lists.newArrayListWithCapacity(chunkCollection.size())
         : Lists.newArrayList();

      for (BlockVector2 chunk : chunks) {
         nativeChunks.add(this.getWorld().getChunk(chunk.x(), chunk.z(), ChunkStatus.BIOMES, false));
      }

      this.getWorld().getChunkSource().chunkMap.resendBiomesForChunks(nativeChunks);
   }

   @Override
   public void fixLighting(Iterable<BlockVector2> chunks) {
      ServerLevel world = this.getWorld();

      for (BlockVector2 chunk : chunks) {
         world.getChunkSource().getLightEngine().lightChunk(world.getChunk(chunk.x(), chunk.z(), ChunkStatus.INITIALIZE_LIGHT), false);
      }
   }

   @Override
   public boolean playEffect(Vector3 position, int type, int data) {
      return true;
   }

   @Override
   public WeatherType getWeather() {
      LevelData info = this.getWorld().getLevelData();
      if (info.isThundering()) {
         return WeatherTypes.THUNDER_STORM;
      } else {
         return info.isRaining() ? WeatherTypes.RAIN : WeatherTypes.CLEAR;
      }
   }

   @Override
   public long getRemainingWeatherDuration() {
      ServerLevelData info = (ServerLevelData)this.getWorld().getLevelData();
      if (info.isThundering()) {
         return info.getThunderTime();
      } else {
         return info.isRaining() ? info.getRainTime() : info.getClearWeatherTime();
      }
   }

   @Override
   public void setWeather(WeatherType weatherType) {
      this.setWeather(weatherType, 0L);
   }

   @Override
   public void setWeather(WeatherType weatherType, long duration) {
      ServerLevelData info = (ServerLevelData)this.getWorld().getLevelData();
      if (weatherType == WeatherTypes.THUNDER_STORM) {
         info.setClearWeatherTime(0);
         info.setThundering(true);
         info.setThunderTime((int)duration);
      } else if (weatherType == WeatherTypes.RAIN) {
         info.setClearWeatherTime(0);
         info.setRaining(true);
         info.setRainTime((int)duration);
      } else if (weatherType == WeatherTypes.CLEAR) {
         info.setRaining(false);
         info.setThundering(false);
         info.setClearWeatherTime((int)duration);
      }
   }

   @Override
   public int getMinY() {
      return this.getWorld().getMinBuildHeight();
   }

   @Override
   public int getMaxY() {
      return this.getWorld().getMaxBuildHeight() - 1;
   }

   @Override
   public BlockVector3 getSpawnPosition() {
      return NeoForgeAdapter.adapt(this.getWorld().getLevelData().getSpawnPos());
   }

   @Override
   public BlockState getBlock(BlockVector3 position) {
      net.minecraft.world.level.block.state.BlockState mcState = this.getWorld()
         .getChunk(position.x() >> 4, position.z() >> 4)
         .getBlockState(NeoForgeAdapter.toBlockPos(position));
      return NeoForgeAdapter.adapt(mcState);
   }

   @Override
   public BaseBlock getFullBlock(BlockVector3 position) {
      BlockPos pos = new BlockPos(position.x(), position.y(), position.z());
      BlockEntity tile = this.getWorld().getChunk(pos).getBlockEntity(pos);
      if (tile != null) {
         CompoundTag tag = tile.saveWithId(this.getWorld().registryAccess());
         return this.getBlock(position).toBaseBlock(LazyReference.from(() -> NBTConverter.fromNative(tag)));
      } else {
         return this.getBlock(position).toBaseBlock();
      }
   }

   @Override
   public int hashCode() {
      return this.getWorld().hashCode();
   }

   @Override
   public boolean equals(Object o) {
      if (o == null) {
         return false;
      } else if (!(o instanceof NeoForgeWorld other)) {
         return o instanceof World ? ((World)o).getName().equals(this.getName()) : false;
      } else {
         Level otherWorld = (Level)other.worldRef.get();
         Level thisWorld = (Level)this.worldRef.get();
         return otherWorld != null && otherWorld.equals(thisWorld);
      }
   }

   @Override
   public List<? extends com.sk89q.worldedit.entity.Entity> getEntities(Region region) {
      ServerLevel world = this.getWorld();
      AABB box = new AABB(NeoForgeAdapter.toVec3(region.getMinimumPoint()), NeoForgeAdapter.toVec3(region.getMaximumPoint().add(BlockVector3.ONE)));
      List<Entity> nmsEntities = world.getEntities((Entity)null, box, e -> region.contains(NeoForgeAdapter.adapt(e.blockPosition())));
      return nmsEntities.stream().map(NeoForgeEntity::new).collect(ImmutableList.toImmutableList());
   }

   @Override
   public List<? extends com.sk89q.worldedit.entity.Entity> getEntities() {
      ServerLevel world = this.getWorld();
      return Streams.stream(world.getAllEntities()).map(NeoForgeEntity::new).collect(ImmutableList.toImmutableList());
   }

   @Nullable
   @Override
   public com.sk89q.worldedit.entity.Entity createEntity(Location location, BaseEntity entity) {
      ServerLevel world = this.getWorld();
      String entityId = entity.getType().id();
      Optional<EntityType<?>> entityType = EntityType.byString(entityId);
      if (entityType.isEmpty()) {
         return null;
      }

      LinCompoundTag nativeTag = entity.getNbt();
      CompoundTag tag;
      if (nativeTag != null) {
         tag = NBTConverter.toNative(nativeTag);
         this.removeUnwantedEntityTagsRecursively(tag);
      } else {
         tag = new CompoundTag();
      }

      tag.putString("id", entityId);
      Entity createdEntity = EntityType.loadEntityRecursive(tag, world, loadedEntity -> {
         loadedEntity.absMoveTo(location.getX(), location.getY(), location.getZ(), location.getYaw(), location.getPitch());
         return loadedEntity;
      });
      if (createdEntity != null) {
         world.addFreshEntityWithPassengers(createdEntity);
         return new NeoForgeEntity(createdEntity);
      } else {
         return null;
      }
   }

   private void removeUnwantedEntityTagsRecursively(CompoundTag tag) {
      for (String name : Constants.NO_COPY_ENTITY_NBT_FIELDS) {
         tag.remove(name);
      }

      if (tag.contains("Passengers", LinTagId.LIST.id())) {
         ListTag nbttaglist = tag.getList("Passengers", LinTagId.COMPOUND.id());

         for (int i = 0; i < nbttaglist.size(); i++) {
            this.removeUnwantedEntityTagsRecursively(nbttaglist.getCompound(i));
         }
      }
   }

   @Override
   public Mask createLiquidMask() {
      return new AbstractExtentMask(this) {
         @Override
         public boolean test(BlockVector3 vector) {
            return NeoForgeAdapter.adapt(this.getExtent().getBlock(vector)).getBlock() instanceof LiquidBlock;
         }
      };
   }
}
