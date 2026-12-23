package fi.dy.masa.litematica.world;

import com.google.common.collect.ImmutableList;
import fi.dy.masa.litematica.render.schematic.WorldRendererSchematic;
import fi.dy.masa.malilib.util.WorldUtils;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Predicate;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.DimensionSpecialEffects;
import net.minecraft.client.renderer.DimensionSpecialEffects.OverworldEffects;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderGetter;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.TickRateManager;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.flag.FeatureFlagSet;
import net.minecraft.world.item.alchemy.PotionBrewing;
import net.minecraft.world.item.crafting.RecipeManager;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.dimension.BuiltinDimensionTypes;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.entity.EntityTypeTest;
import net.minecraft.world.level.entity.LevelEntityGetter;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.saveddata.maps.MapId;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.minecraft.world.level.storage.WritableLevelData;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.scores.Scoreboard;
import net.minecraft.world.ticks.BlackholeTickAccess;
import net.minecraft.world.ticks.LevelTickAccess;
import org.jetbrains.annotations.Nullable;

public class WorldSchematic extends Level {
   protected static final ResourceKey<Level> REGISTRY_KEY = ResourceKey.create(
      Registries.DIMENSION, ResourceLocation.fromNamespaceAndPath("litematica", "schematic_world")
   );
   protected final Minecraft mc;
   protected final ChunkManagerSchematic chunkManagerSchematic;
   protected Holder<Biome> biome;
   @Nullable
   protected final WorldRendererSchematic worldRenderer;
   protected int nextEntityId;
   protected int entityCount;
   private final TickRateManager tickManager;
   private final Holder<DimensionType> dimensionType;
   private DimensionSpecialEffects dimensionEffects = new OverworldEffects();

   public WorldSchematic(
      WritableLevelData properties,
      @Nonnull RegistryAccess registryManager,
      Holder<DimensionType> dimension,
      Supplier<ProfilerFiller> supplier,
      @Nullable WorldRendererSchematic worldRenderer
   ) {
      super(
         properties,
         REGISTRY_KEY,
         !registryManager.equals(RegistryAccess.EMPTY) ? registryManager : SchematicWorldHandler.INSTANCE.getRegistryManager(),
         dimension,
         supplier,
         true,
         false,
         0L,
         0
      );
      this.mc = Minecraft.getInstance();
      if (this.mc != null && this.mc.level != null) {
         this.worldRenderer = worldRenderer;
         this.chunkManagerSchematic = new ChunkManagerSchematic(this);
         this.dimensionType = dimension;
         if (!registryManager.equals(RegistryAccess.EMPTY)) {
            this.setDimension(registryManager);
         } else {
            this.setDimension(this.mc.level.registryAccess());
         }

         this.tickManager = new TickRateManager();
      } else {
         throw new RuntimeException("WorldSchematic invoked when MinecraftClient.getInstance() or mc.world is null");
      }
   }

   public String toString() {
      return "SchematicWorld[" + REGISTRY_KEY.location().toString() + "]";
   }

   private void setDimension(RegistryAccess registryManager) {
      registryManager.registry(Registries.DIMENSION_TYPE).ifPresent(entryLookup -> {
         Holder<DimensionType> nether = (Holder<DimensionType>)entryLookup.getHolder(BuiltinDimensionTypes.NETHER).orElse(null);
         Holder<DimensionType> end = (Holder<DimensionType>)entryLookup.getHolder(BuiltinDimensionTypes.END).orElse(null);
         if (nether != null && this.dimensionType.equals(nether)) {
            this.biome = WorldUtils.getWastes(registryManager);
         } else if (end != null && this.dimensionType.equals(end)) {
            this.biome = WorldUtils.getTheEnd(registryManager);
         } else {
            this.biome = WorldUtils.getPlains(registryManager);
         }
      });
      this.dimensionEffects = DimensionSpecialEffects.forType((DimensionType)this.dimensionType.value());
   }

   public ChunkManagerSchematic getChunkProvider() {
      return this.getChunkManager();
   }

   public ChunkManagerSchematic getChunkManager() {
      return this.chunkManagerSchematic;
   }

   public TickRateManager tickRateManager() {
      return this.tickManager;
   }

   @Nullable
   public MapItemSavedData getMapData(MapId id) {
      return null;
   }

   public void setMapData(MapId id, MapItemSavedData state) {
   }

   public MapId getFreeMapId() {
      return null;
   }

   public LevelTickAccess<Block> getBlockTicks() {
      return BlackholeTickAccess.emptyLevelList();
   }

   public LevelTickAccess<Fluid> getFluidTicks() {
      return BlackholeTickAccess.emptyLevelList();
   }

   public int getRegularEntityCount() {
      return this.entityCount;
   }

   public LevelChunk getChunkAt(BlockPos pos) {
      return this.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
   }

   public ChunkSchematic getChunk(int chunkX, int chunkZ) {
      return this.chunkManagerSchematic.getChunk(chunkX, chunkZ);
   }

   public ChunkAccess getChunk(int chunkX, int chunkZ, ChunkStatus status, boolean required) {
      return this.getChunk(chunkX, chunkZ);
   }

   public Holder<Biome> getUncachedNoiseBiome(int biomeX, int biomeY, int biomeZ) {
      return this.biome;
   }

   public int getSeaLevel() {
      return 0;
   }

   public boolean setBlock(BlockPos pos, BlockState newState, int flags) {
      return pos.getY() >= this.getMinBuildHeight() && pos.getY() < this.getMaxBuildHeight()
         ? this.getChunk(pos.getX() >> 4, pos.getZ() >> 4).setBlockState(pos, newState, false) != null
         : false;
   }

   public boolean addFreshEntity(Entity entity) {
      int chunkX = Mth.floor(entity.getX() / 16.0);
      int chunkZ = Mth.floor(entity.getZ() / 16.0);
      if (!this.chunkManagerSchematic.hasChunk(chunkX, chunkZ)) {
         return false;
      }

      entity.setId(this.nextEntityId++);
      ChunkSchematic chunk = this.chunkManagerSchematic.getChunk(chunkX, chunkZ);
      if (chunk == null) {
         return false;
      }

      chunk.addEntity(entity);
      this.entityCount++;
      return true;
   }

   public void unloadedEntities(int count) {
      this.entityCount -= count;
   }

   @Nullable
   public Entity getEntity(int id) {
      return null;
   }

   public List<? extends Player> players() {
      return ImmutableList.of();
   }

   public long getGameTime() {
      return this.mc.level != null ? this.mc.level.getGameTime() : 0L;
   }

   public Scoreboard getScoreboard() {
      return this.mc.level != null ? this.mc.level.getScoreboard() : null;
   }

   public RecipeManager getRecipeManager() {
      return this.mc.level != null ? this.mc.level.getRecipeManager() : null;
   }

   protected LevelEntityGetter<Entity> getEntities() {
      return null;
   }

   public List<Entity> getEntities(@Nullable Entity except, AABB box, Predicate<? super Entity> predicate) {
      List<Entity> list = new ArrayList<>();

      for (ChunkSchematic chunk : this.getChunksWithinBox(box)) {
         chunk.getEntityList().forEach(e -> {
            if (e != except && box.intersects(e.getBoundingBox()) && predicate.test(e)) {
               list.add(e);
            }
         });
      }

      return list;
   }

   public <T extends Entity> List<T> getEntities(EntityTypeTest<Entity, T> arg, AABB box, Predicate<? super T> predicate) {
      ArrayList<T> list = new ArrayList<>();

      for (Entity e : this.getEntities((Entity)null, box, ex -> true)) {
         T t = (T)arg.tryCast(e);
         if (t != null && predicate.test(t)) {
            list.add(t);
         }
      }

      return list;
   }

   public List<ChunkSchematic> getChunksWithinBox(AABB box) {
      int minX = Mth.floor(box.minX / 16.0);
      int minZ = Mth.floor(box.minZ / 16.0);
      int maxX = Mth.floor(box.maxX / 16.0);
      int maxZ = Mth.floor(box.maxZ / 16.0);
      List<ChunkSchematic> chunks = new ArrayList<>();

      for (int cx = minX; cx <= maxX; cx++) {
         for (int cz = minZ; cz <= maxZ; cz++) {
            ChunkSchematic chunk = this.chunkManagerSchematic.getChunkIfExists(cx, cz);
            if (chunk != null) {
               chunks.add(chunk);
            }
         }
      }

      return chunks;
   }

   public void setBlocksDirty(BlockPos pos, BlockState stateOld, BlockState stateNew) {
      if (stateNew != stateOld) {
         this.scheduleChunkRenders(pos.getX() >> 4, pos.getZ() >> 4);
      }
   }

   public void scheduleChunkRenders(int chunkX, int chunkZ) {
      if (this.worldRenderer != null) {
         this.worldRenderer.scheduleChunkRenders(chunkX, chunkZ);
      }
   }

   public int getMinBuildHeight() {
      return this.mc.level != null ? this.mc.level.getMinBuildHeight() : -64;
   }

   public int getHeight() {
      return this.mc.level != null ? this.mc.level.getHeight() : 384;
   }

   public int getMaxBuildHeight() {
      return this.getMinBuildHeight() + this.getHeight();
   }

   public int getMinSection() {
      return this.getMinBuildHeight() >> 4;
   }

   public int getMaxSection() {
      return this.getMaxBuildHeight() >> 4;
   }

   public int getSectionsCount() {
      return this.getMaxSection() - this.getMinSection();
   }

   public boolean isOutsideBuildHeight(BlockPos pos) {
      return this.isOutsideBuildHeight(pos.getY());
   }

   public boolean isOutsideBuildHeight(int y) {
      return y < this.getMinBuildHeight() || y >= this.getMaxBuildHeight();
   }

   public int getSectionIndex(int y) {
      return (y >> 4) - (this.getMinBuildHeight() >> 4);
   }

   public int getSectionIndexFromSectionY(int coord) {
      return coord - (this.getMinBuildHeight() >> 4);
   }

   public int getSectionYFromSectionIndex(int index) {
      return index + (this.getMinBuildHeight() >> 4);
   }

   public Holder<DimensionType> getDimensionType() {
      return this.dimensionType;
   }

   public DimensionSpecialEffects getDimensionEffects() {
      return this.dimensionEffects;
   }

   public float getShade(Direction direction, boolean shaded) {
      boolean darkened = this.getDimensionEffects().constantAmbientLight();
      if (!shaded) {
         return darkened ? 0.9F : 1.0F;
      }

      return switch (direction) {
         case DOWN -> darkened ? 0.9F : 0.5F;
         case UP -> darkened ? 0.9F : 1.0F;
         case NORTH, SOUTH -> 0.8F;
         case WEST, EAST -> 0.6F;
         default -> throw new MatchException(null, null);
      };
   }

   public LevelLightEngine getLightEngine() {
      return this.getChunkManager().getLightEngine();
   }

   public void sendBlockUpdated(BlockPos blockPos_1, BlockState blockState_1, BlockState blockState_2, int flags) {
   }

   public void destroyBlockProgress(int entityId, BlockPos pos, int progress) {
   }

   public void globalLevelEvent(int eventId, BlockPos pos, int data) {
   }

   public void levelEvent(@Nullable Player entity, int id, BlockPos pos, int data) {
   }

   public void gameEvent(Holder<GameEvent> event, Vec3 emitterPos, Context emitter) {
   }

   public void playSeededSound(
      @Nullable Player except, double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, long seed
   ) {
   }

   public void playSeededSound(
      @javax.annotation.Nullable Player except, Entity entity, Holder<SoundEvent> sound, SoundSource category, float volume, float pitch, long seed
   ) {
   }

   public void addParticle(
      ParticleOptions particleParameters_1, double double_1, double double_2, double double_3, double double_4, double double_5, double double_6
   ) {
   }

   public void addParticle(
      ParticleOptions particleParameters_1,
      boolean boolean_1,
      double double_1,
      double double_2,
      double double_3,
      double double_4,
      double double_5,
      double double_6
   ) {
   }

   public void addAlwaysVisibleParticle(
      ParticleOptions particleParameters_1, double double_1, double double_2, double double_3, double double_4, double double_5, double double_6
   ) {
   }

   public void addAlwaysVisibleParticle(
      ParticleOptions particleParameters_1,
      boolean boolean_1,
      double double_1,
      double double_2,
      double double_3,
      double double_4,
      double double_5,
      double double_6
   ) {
   }

   public void playLocalSound(double x, double y, double z, SoundEvent soundIn, SoundSource category, float volume, float pitch, boolean distanceDelay) {
   }

   public void playSound(Player player, BlockPos pos, SoundEvent soundIn, SoundSource category, float volume, float pitch) {
   }

   public void playSeededSound(
      @javax.annotation.Nullable Player except,
      double x,
      double y,
      double z,
      Holder<SoundEvent> sound,
      SoundSource category,
      float volume,
      float pitch,
      long seed
   ) {
   }

   public void playSound(Player player, double x, double y, double z, SoundEvent soundIn, SoundSource category, float volume, float pitch) {
   }

   public void playSound(@Nullable Player player, Entity entity, SoundEvent sound, SoundSource category, float volume, float pitch) {
   }

   public RegistryAccess registryAccess() {
      if (this.mc != null && this.mc.level != null) {
         return this.mc.level.registryAccess();
      } else {
         return (RegistryAccess)(!SchematicWorldHandler.INSTANCE.getRegistryManager().equals(RegistryAccess.EMPTY)
            ? SchematicWorldHandler.INSTANCE.getRegistryManager()
            : RegistryAccess.EMPTY);
      }
   }

   public PotionBrewing potionBrewing() {
      return this.mc != null && this.mc.level != null ? this.mc.level.potionBrewing() : PotionBrewing.EMPTY;
   }

   public void setDayTimeFraction(float f) {
   }

   public float getDayTimeFraction() {
      return 0.0F;
   }

   public float getDayTimePerTick() {
      return 0.0F;
   }

   public void setDayTimePerTick(float f) {
   }

   public FeatureFlagSet enabledFeatures() {
      return this.mc != null && this.mc.level != null ? this.mc.level.enabledFeatures() : FeatureFlagSet.of();
   }

   private Holder<Biome> getPlains(RegistryAccess registryManager) {
      HolderGetter<Biome> biomeLookup = registryManager.registryOrThrow(Registries.BIOME).asLookup();
      return biomeLookup.getOrThrow(Biomes.PLAINS);
   }

   private Holder<Biome> getWastes(RegistryAccess registryManager) {
      HolderGetter<Biome> biomeLookup = registryManager.registryOrThrow(Registries.BIOME).asLookup();
      return biomeLookup.getOrThrow(Biomes.NETHER_WASTES);
   }

   private Holder<Biome> getTheEnd(RegistryAccess registryManager) {
      HolderGetter<Biome> biomeLookup = registryManager.registryOrThrow(Registries.BIOME).asLookup();
      return biomeLookup.getOrThrow(Biomes.THE_END);
   }

   public String gatherChunkSourceStats() {
      return "Chunks[SCH] W: " + this.getChunkManager().gatherStats() + " E: " + this.getRegularEntityCount();
   }

   public void gameEvent(@Nullable Entity entity, Holder<GameEvent> event, Vec3 pos) {
   }

   public void gameEvent(@Nullable Entity entity, Holder<GameEvent> event, BlockPos pos) {
   }

   public void gameEvent(ResourceKey<GameEvent> event, BlockPos pos, @Nullable Context emitter) {
   }
}
