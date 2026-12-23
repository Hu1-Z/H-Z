package net.karto.mc2.mc2_interactivefoliage.gpu;

import com.github.razorplay01.sway.api.SwayAPI;
import com.github.razorplay01.sway.api.behavior.BehaviorPipeline;
import com.github.razorplay01.sway.api.behavior.contributors.DeformationContributor;
import com.github.razorplay01.sway.api.behavior.contributors.MultiBlockContributor;
import com.github.razorplay01.sway.client.behavior.multiblock.HangingVineMultiblockBehavior;
import com.github.razorplay01.sway.config.SwayConfig;
import com.mojang.blaze3d.platform.GlStateManager;
import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormatElement;
import com.mojang.blaze3d.vertex.MeshData.DrawState;
import com.mojang.blaze3d.vertex.VertexFormat.Builder;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.blaze3d.vertex.VertexFormatElement.Type;
import com.mojang.blaze3d.vertex.VertexFormatElement.Usage;
import it.unimi.dsi.fastutil.longs.Long2FloatOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2LongOpenHashMap;
import it.unimi.dsi.fastutil.longs.Long2ObjectOpenHashMap;
import it.unimi.dsi.fastutil.longs.LongIterator;
import it.unimi.dsi.fastutil.longs.LongOpenHashSet;
import it.unimi.dsi.fastutil.objects.Reference2BooleanOpenHashMap;
import it.unimi.dsi.fastutil.objects.ReferenceOpenHashSet;
import java.nio.ByteBuffer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Predicate;
import net.karto.mc2.mc2_interactivefoliage.FoliageSettings;
import net.karto.mc2.mc2_interactivefoliage.ModTemplate;
import net.karto.mc2.mc2_interactivefoliage.WavingWhitelist;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.block.BlockModelShaper;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.renderer.block.model.BakedQuad;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.SectionPos;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.Plane;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.PipeBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BooleanProperty;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.chunk.LevelChunkSection;
import net.minecraft.world.level.chunk.status.ChunkStatus;
import net.minecraft.world.level.levelgen.structure.BoundingBox;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.joml.Matrix4f;
import org.joml.Quaterniond;
import org.joml.Quaternionf;
import org.joml.Vector3d;
import org.joml.Vector3f;
import org.joml.Vector4f;
import org.lwjgl.opengl.GL15;
import org.lwjgl.opengl.GL20;
import org.lwjgl.opengl.GL31;
import org.lwjgl.opengl.GL32;
import org.lwjgl.system.MemoryUtil;

public final class GpuFoliageRenderer {
   private static final int REBUILD_BUDGET = 16;
   private static final long REGION_UPLOAD_MAX_WAIT_MILLIS = 500L;
   private static final long REGION_UPLOAD_STARVE_MILLIS = 2000L;
   private static final long REBUILD_BUDGET_NANOS = 4000000L;
   private static final long REBUILD_BUDGET_FRAME_SHARE = 4L;
   private static final long REBUILD_BUDGET_MAX_NANOS = 16000000L;
   private static final long UPLOAD_BUDGET_SHARE = 2L;
   private static final long URGENT_BUDGET_MIN_NANOS = 8000000L;
   private static final long URGENT_BUDGET_MAX_NANOS = 24000000L;
   private static long lastFrameNanos;
   private static long frameBudgetNanos = 4000000L;
   private static final double SWAY_MARGIN = 5.0;
   private static final int SECTION_SIZE = 16;
   private static final int MIN_NEAR_RADIUS = 2;
   private static final int FULL_NEAR_SHARE_UP_TO = 8;
   private static final float FULL_NEAR_SHARE = 0.5F;
   private static final float NEAR_SHARE_DROP_PER_CHUNK = 0.025F;
   private static final float MIN_NEAR_SHARE = 0.25F;
   private static final float PUSH_REACH_PAST_RADIUS = 4.0F;
   private static final double WIND_EDGE_SPEED = 16.0;
   private static final double WIND_EDGE_JUMP = 48.0;
   private static final int BUILD_MARGIN = 2;
   private static final int REGION_WIDTH_SHIFT = 3;
   private static final int REGION_HEIGHT_SHIFT = 2;
   private static final int REGION_WIDTH = 8;
   private static final int REGION_HEIGHT = 4;
   private static final int SECTIONS_PER_REGION = 256;
   private static final float SWAY_SPAN = 3.0F;
   private static final float STALK_CURVE = 2.0F;
   private static final float HANGING_CURVE = 3.0F;
   private static final float COLUMN_CURVE_BLOCKS = 2.0F;
   private static final float LONG_STRAND_SWAY = 2.0F;
   private static final int SHORT_HANGING_STRAND = 2;
   private static final float VINE_SPAN = 4.0F;
   private static final float VINE_TIP_SWAY = 0.6F;
   private static final float LENGTH_DAMPING_PER_BLOCK = 0.2F;
   private static final float MAX_LENGTH_DAMPING = 0.8F;
   private static final VertexFormatElement SWAY_CELL_ELEMENT = VertexFormatElement.register(freeElementId(), 0, Type.FLOAT, Usage.GENERIC, 1);
   private static final VertexFormatElement SWAY_WEIGHTS_ELEMENT = VertexFormatElement.register(freeElementId(), 0, Type.FLOAT, Usage.GENERIC, 1);
   private static final VertexFormat FOLIAGE_FORMAT = withSwayValues(DefaultVertexFormat.BLOCK);
   private static final String SWAY_SETTINGS_UNIFORM = "FoliageSway";
   private static final int VERTEX_BYTES = DefaultVertexFormat.BLOCK.getVertexSize();
   private static final int WEIGHT_BYTES = 8;
   private static final float PACK_BYTE = 256.0F;
   private static final int CELL_BIAS = 64;
   private static final float WEIGHT_SCALE = 1023.0F;
   private static final float PUSH_SCALE = 255.0F;
   private static final float EXPOSURE_SCALE = 15.0F;
   private static final float HANGING_EXPOSURE_SCALE = 7.0F;
   private static final int INITIAL_SCRATCH_QUADS = 1024;
   private static final double[] WIND_EDGE = new double[]{Double.NaN, Double.NaN, Double.NaN, Double.NaN};
   private static long windEdgeMovedNanos;
   private static final Map<Long, GpuFoliageRenderer.Region> REGIONS = new HashMap<>();
   private static final Set<Long> DIRTY = new LinkedHashSet<>();
   private static final Long2ObjectOpenHashMap<Object> PLOT_OWNERS = new Long2ObjectOpenHashMap();
   private static boolean normalsDropped;
   private static final Map<Object, LongOpenHashSet> SUB_LEVELS = new IdentityHashMap<>();
   private static final Set<GpuFoliageRenderer.Region> DIRTY_REGIONS = new LinkedHashSet<>();
   private static final Predicate<BlockState> FOLIAGE = GpuFoliageSplit::mayHoldFoliage;
   private static final float SNOW_LADEN_SWAY = 0.2F;
   private static final float SNOW_LADEN_WIND = 0.8F;
   private static ModelBlockRenderer modelRenderer;
   private static boolean active;
   private static Frustum cullFrustum;
   private static boolean reseedPending;
   private static boolean meshedForShaderPack;
   private static boolean shelterActive;
   private static final float WEATHER_WIND_FADE_BLOCKS = 4.0F;
   private static final float UNBOUNDED_REACH = 100000.0F;
   private static final double SHELTER_RECHECK_BLOCKS = 2.0;
   private static float shelterCheckedReach = Float.NaN;
   private static double shelterCheckedX;
   private static double shelterCheckedZ;
   private static int meshedPackGeneration;
   private static boolean shaderPackSetUp;
   private static ByteBufferBuilder vertexScratch;
   private static ByteBuffer weightScratch;
   private static int[] draws = new int[768];
   private static int drawsSize;
   private static int[] opaqueDraws = new int[192];
   private static int opaqueDrawsSize;
   private static final List<GpuFoliageRenderer.Region> DRAWN = new ArrayList<>();
   private static final Direction[] SIDES = Direction.values();
   private static boolean berylShadowPass;
   static final int INTERACTION_BINDING = 12;
   private static ShaderInstance legacyShader;
   private static Matrix4f legacyModelView;
   private static Matrix4f legacyProjection;
   private static boolean subLevelPass;
   private static boolean subLevelInShadow;
   private static boolean subLevelShading;
   private static boolean unshaded;
   private static final Vector4f NO_WIND_EDGE = new Vector4f(-1000000.0F, -1000000.0F, 1000000.0F, 1000000.0F);
   private static final Vector3d POSE_POSITION = new Vector3d();
   private static final Quaterniond POSE_ORIENTATION = new Quaterniond();
   private static final Vector3d POSE_ROTATION_POINT = new Vector3d();
   private static long subLevelLoggedAt;
   private static final float SUB_LEVEL_DROOP = 1.0F;
   private static final float SWING_STIFFNESS = 20.0F;
   private static final float SWING_DAMPING = 2.0F;
   private static final float SWING_THROW = 2.5F;
   private static final float SWING_TRAIL = 0.35F;
   private static final float SWING_MOST = 5.0F;
   private static final double SWING_JUMP = 8.0;
   private static final Map<Object, GpuFoliageRenderer.Swing> SWINGS = new IdentityHashMap<>();
   private static long swungNanos;
   private static final Vector3f SUB_LEVEL_HANG = new Vector3f();
   private static final LongOpenHashSet REGIONS_WITH_QUEUED_SECTIONS = new LongOpenHashSet();
   private static final ReferenceOpenHashSet<TextureAtlasSprite> SECTION_SPRITES = new ReferenceOpenHashSet();
   private static final Reference2BooleanOpenHashMap<TextureAtlasSprite> SPRITE_ANIMATES = new Reference2BooleanOpenHashMap();
   private static final Map<Object, TextureAtlasSprite[]> STATE_SPRITES = new IdentityHashMap<>();
   private static final TextureAtlasSprite[] NO_SPRITES = new TextureAtlasSprite[0];
   private static TextureAtlasSprite lastSprite;
   private static final Map<BakedModel, Object> EMISSIVE_LAYERS = new IdentityHashMap<>();
   private static final Object NO_EMISSIVE_LAYER = new Object();
   private static final LongOpenHashSet URGENT = new LongOpenHashSet();
   private static final Long2LongOpenHashMap LIGHT_CHANGED_AT = new Long2LongOpenHashMap();
   private static final long LIGHT_STREAM_MILLIS = 3000L;
   private static final LongOpenHashSet URGENT_REGIONS = new LongOpenHashSet();
   private static final boolean MEASURE_TO_LOG = Files.exists(Path.of("mc2-foliage-timing"));
   private static long burstStartNanos;
   private static int burstFrames;
   private static int burstLightQueued;
   private static int burstLightStreamed;
   private static int burstAsked;
   private static int burstPatched;
   private static int burstRebuiltHidden;
   private static long burstAnchorNanos;
   private static long burstWeightNanos;
   private static long burstPatchNanos;
   private static int burstPeakQueue;
   private static int burstRebuilt;
   private static long burstMeshNanos;
   private static long burstMeshMaxNanos;
   private static int burstUploads;
   private static long burstUploadNanos;
   private static long burstUploadMaxNanos;
   private static long burstWaitMaxMillis;
   private static final int MOST_VERTICES_A_DRAW = 65536;
   private static final double OUT_OF_VIEW = 1.0E12;
   private static boolean warnedForeignVertexFormat;
   private static ByteBuffer uploadStaging;
   private static ByteBufferBuilder uploadBuilder;
   private static boolean warnedWeightCountMismatch;

   private static int freeElementId() {
      int id = 0;

      while (VertexFormatElement.byId(id) != null) {
         id++;
      }

      return id;
   }

   static VertexFormat withSwayValues(VertexFormat base) {
      Builder builder = VertexFormat.builder();
      int written = 0;

      for (VertexFormatElement element : base.getElements()) {
         int offset = base.getOffset(element);
         if (offset > written) {
            builder.padding(offset - written);
         }

         builder.add(base.getElementName(element), element);
         written = offset + element.byteSize();
      }

      if (written < base.getVertexSize()) {
         builder.padding(base.getVertexSize() - written);
      }

      return builder.add("SwayCell", SWAY_CELL_ELEMENT).add("SwayWeights", SWAY_WEIGHTS_ELEMENT).build();
   }

   private static VertexFormat regionFormat() {
      return meshedForShaderPack ? IrisCompat.shaderPackFormat() : FOLIAGE_FORMAT;
   }

   private static float packCell(int x, int y, int z) {
      int cx = Mth.clamp(x + 64, 0, 255);
      int cy = Mth.clamp(y + 64, 0, 255);
      int cz = Mth.clamp(z + 64, 0, 255);
      return (cx * 256 + cy) * 256 + cz;
   }

   private static float packWeights(float wave, float push, boolean still, boolean steady, float exposure, boolean leafHeld) {
      int w = Math.round(Mth.clamp(wave, 0.0F, 1.0F) * 1023.0F);
      int p = Math.round(Mth.clamp(push, 0.0F, 1.0F) * 255.0F);
      int e = still && steady
         ? Math.round(Mth.clamp(exposure, 0.0F, 1.0F) * 7.0F) * 2 + (leafHeld ? 0 : 1)
         : Math.round(Mth.clamp(exposure, 0.0F, 1.0F) * 15.0F);
      return (((w * 256 + p) * 2 + (still ? 1 : 0)) * 2 + (steady ? 1 : 0)) * 16 + e;
   }

   public static void onCullFrustum(Frustum frustum) {
      cullFrustum = frustum;
   }

   private GpuFoliageRenderer() {
   }

   private static boolean partsFromNeighbour(ClientLevel level, LevelChunkSection blocks, int dx, int dy, int dz, BlockPos pos, MutableBlockPos at) {
      for (Direction side : SIDES) {
         int x = dx + side.getStepX();
         int y = dy + side.getStepY();
         int z = dz + side.getStepZ();
         at.setWithOffset(pos, side);
         BlockState beside = (x | y | z) >= 0 && x < 16 && y < 16 && z < 16 ? blocks.getBlockState(x, y, z) : level.getBlockState(at);
         if (!beside.isAir() && !WavingWhitelist.isLeaves(beside.getBlock()) && !holdsLeavesStill(level, at, beside)) {
            return true;
         }
      }

      return false;
   }

   private static boolean holdsLeavesStill(ClientLevel level, BlockPos pos, BlockState state) {
      if (state.isAir() || state.getBlock() instanceof LeavesBlock || WavingWhitelist.isLeaves(state.getBlock())) {
         return false;
      } else {
         return WavingWhitelist.restsOnLeaves(state.getBlock())
            ? !WavingWhitelist.isLeaves(level.getBlockState(pos.below()).getBlock())
            : state.isCollisionShapeFullBlock(level, pos);
      }
   }

   static boolean isActive() {
      return active;
   }

   public static void onSectionAsked(int sectionX, int sectionY, int sectionZ) {
      if (active) {
         long key = SectionPos.asLong(sectionX, sectionY, sectionZ);
         GpuFoliageRenderer.Region region = REGIONS.get(regionKeyOf(key));
         if (region != null && region.sections[slotOf(key)] != null && DIRTY.add(key)) {
            burstAsked++;
         }
      }
   }

   public static void onLightChanged(int sectionX, int sectionY, int sectionZ) {
      long key = SectionPos.asLong(sectionX, sectionY, sectionZ);
      long now = System.currentTimeMillis();
      long last = LIGHT_CHANGED_AT.put(key, now);
      if (LIGHT_CHANGED_AT.size() > 8192) {
         LIGHT_CHANGED_AT.clear();
      }

      if (now - last < 3000L) {
         GpuFoliageRenderer.Region region = REGIONS.get(regionKeyOf(key));
         if (region != null && region.sections[slotOf(key)] != null && DIRTY.add(key)) {
            burstLightQueued++;
            burstLightStreamed++;
         }
      } else {
         if (queueUrgent(key)) {
            burstLightQueued++;
         }
      }
   }

   public static void onBlockUpdated(BlockPos pos, BlockState state) {
      if (SnowRealMagicCompat.isSnowBlock(state)) {
         onBlockChanged(pos);
      }
   }

   public static void onBlockChanged(BlockPos pos) {
      if (active) {
         int sectionX = SectionPos.blockToSectionCoord(pos.getX());
         int sectionY = SectionPos.blockToSectionCoord(pos.getY());
         int sectionZ = SectionPos.blockToSectionCoord(pos.getZ());
         int localX = pos.getX() & 15;
         int localZ = pos.getZ() & 15;

         for (int dy = -1; dy <= 1; dy++) {
            queueChanged(SectionPos.asLong(sectionX, sectionY + dy, sectionZ));
         }

         if (localX == 0) {
            queueChanged(SectionPos.asLong(sectionX - 1, sectionY, sectionZ));
         } else if (localX == 15) {
            queueChanged(SectionPos.asLong(sectionX + 1, sectionY, sectionZ));
         }

         if (localZ == 0) {
            queueChanged(SectionPos.asLong(sectionX, sectionY, sectionZ - 1));
         } else if (localZ == 15) {
            queueChanged(SectionPos.asLong(sectionX, sectionY, sectionZ + 1));
         }

         if (shelterActive) {
            int westX = SectionPos.blockToSectionCoord(pos.getX() - 16);
            int lowY = SectionPos.blockToSectionCoord(pos.getY() - Math.max(4, 8));

            for (int x = westX; x <= sectionX; x++) {
               for (int y = lowY; y <= sectionY; y++) {
                  markIfHeld(SectionPos.asLong(x, y, sectionZ));
               }
            }
         }
      }
   }

   private static void followRain(Minecraft minecraft) {
      boolean raining = FoliageSettings.weatherWind() && minecraft.level != null && minecraft.level.getRainLevel(1.0F) > 0.0F;
      if (raining != shelterActive) {
         shelterActive = raining;
         shelterCheckedReach = Float.NaN;
      }

      if (shelterActive && minecraft.player != null) {
         float reach = weatherWindReach();
         double x = minecraft.player.getX();
         double z = minecraft.player.getZ();
         if (reach != shelterCheckedReach || !(reach >= 100000.0F) && !(Math.abs(x - shelterCheckedX) + Math.abs(z - shelterCheckedZ) < 2.0)) {
            shelterCheckedReach = reach;
            shelterCheckedX = x;
            shelterCheckedZ = z;

            for (GpuFoliageRenderer.Region region : REGIONS.values()) {
               for (GpuFoliageRenderer.Section section : region.sections) {
                  if (section != null && !section.sheltered && withinReach(section.origin, x, z, reach)) {
                     DIRTY.add(section.key);
                  }
               }
            }
         }
      }
   }

   private static float weatherWindReach() {
      return switch (FoliageSettings.weatherWindDistance()) {
         case PERFORMANCE -> SwayConfig.INSTANCE.maxDistance;
         case HALF -> (GpuFoliageSplit.radius() + 0.5F) * 16.0F / 2.0F;
         default -> 100000.0F;
      };
   }

   private static boolean withinReach(BlockPos sectionOrigin, double x, double z, float reach) {
      if (reach >= 100000.0F) {
         return true;
      }

      double dx = Math.max(0.0, Math.max(sectionOrigin.getX() - x, x - (sectionOrigin.getX() + 16)));
      double dz = Math.max(0.0, Math.max(sectionOrigin.getZ() - z, z - (sectionOrigin.getZ() + 16)));
      return dx * dx + dz * dz <= (double)reach * reach;
   }

   private static void queueChanged(long key) {
      if (!queueUrgent(key)) {
         DIRTY.add(key);
      }
   }

   private static void markIfHeld(long key) {
      GpuFoliageRenderer.Region region = REGIONS.get(regionKeyOf(key));
      if (region != null && region.sections[slotOf(key)] != null) {
         DIRTY.add(key);
      }
   }

   public static void discardAll() {
      REGIONS.values().forEach(GpuFoliageRenderer.Region::free);
      REGIONS.clear();
      DIRTY.clear();
      DIRTY.addAll(PLOT_OWNERS.keySet());
      DIRTY_REGIONS.clear();
      URGENT.clear();
      URGENT_REGIONS.clear();
      LIGHT_CHANGED_AT.clear();
      SPRITE_ANIMATES.clear();
      STATE_SPRITES.clear();
      modelRenderer = null;
      reseedPending = true;
      GpuFoliageInteraction.reset();
   }

   public static void discoverChunk(ClientLevel level, LevelChunk chunk) {
      if (active) {
         int chunkX = SectionPos.blockToSectionCoord(chunk.getPos().getMinBlockX());
         int chunkZ = SectionPos.blockToSectionCoord(chunk.getPos().getMinBlockZ());
         LevelChunkSection[] sections = chunk.getSections();

         for (int index = 0; index < sections.length; index++) {
            int sectionY = level.getSectionYFromSectionIndex(index);
            if (mayHoldFoliage(sections[index])) {
               DIRTY.add(SectionPos.asLong(chunkX, sectionY, chunkZ));
            }

            if (shelterActive) {
               markIfHeld(SectionPos.asLong(chunkX - 1, sectionY, chunkZ));
            }
         }
      }
   }

   public static void forgetChunk(ClientLevel level, LevelChunk chunk) {
      int chunkX = SectionPos.blockToSectionCoord(chunk.getPos().getMinBlockX());
      int chunkZ = SectionPos.blockToSectionCoord(chunk.getPos().getMinBlockZ());

      for (int sectionY = minSectionY(level); sectionY <= maxSectionY(level); sectionY++) {
         long key = SectionPos.asLong(chunkX, sectionY, chunkZ);
         DIRTY.remove(key);
         removeSection(key);
         GpuFoliageSplit.forgetSection(key);
      }
   }

   private static void reseedLoadedChunks(Minecraft minecraft, ClientLevel level) {
      int radius = buildRadius();
      int centreX = SectionPos.blockToSectionCoord(minecraft.player.getBlockX());
      int centreZ = SectionPos.blockToSectionCoord(minecraft.player.getBlockZ());

      for (int chunkX = centreX - radius; chunkX <= centreX + radius; chunkX++) {
         for (int chunkZ = centreZ - radius; chunkZ <= centreZ + radius; chunkZ++) {
            LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
            if (chunk != null) {
               discoverChunk(level, chunk);
            }
         }
      }
   }

   private static boolean mayHoldFoliage(LevelChunkSection section) {
      return !section.hasOnlyAir() && section.maybeHas(FOLIAGE);
   }

   private static boolean mayHoldFoliage(ClientLevel level, long key) {
      int sectionY = SectionPos.y(key);
      return sectionY >= minSectionY(level) && sectionY <= maxSectionY(level)
         ? mayHoldFoliage(level.getChunk(SectionPos.x(key), SectionPos.z(key)).getSection(level.getSectionIndexFromSectionY(sectionY)))
         : false;
   }

   private static int minSectionY(ClientLevel level) {
      return level.getMinSection();
   }

   private static int maxSectionY(ClientLevel level) {
      return level.getMaxSection() - 1;
   }

   private static long regionKeyOf(long sectionKey) {
      return SectionPos.asLong(SectionPos.x(sectionKey) >> 3, SectionPos.y(sectionKey) >> 2, SectionPos.z(sectionKey) >> 3);
   }

   private static BlockPos regionOrigin(long regionKey) {
      return new BlockPos(
         SectionPos.sectionToBlockCoord(SectionPos.x(regionKey) << 3),
         SectionPos.sectionToBlockCoord(SectionPos.y(regionKey) << 2),
         SectionPos.sectionToBlockCoord(SectionPos.z(regionKey) << 3)
      );
   }

   private static int slotOf(long sectionKey) {
      int x = SectionPos.x(sectionKey) & 7;
      int y = SectionPos.y(sectionKey) & 3;
      int z = SectionPos.z(sectionKey) & 7;
      return (y * 8 + z) * 8 + x;
   }

   private static void putSection(long key, GpuFoliageRenderer.Section section) {
      GpuFoliageRenderer.Region region = REGIONS.computeIfAbsent(regionKeyOf(key), GpuFoliageRenderer.Region::new);
      region.subLevel = PLOT_OWNERS.get(key);
      int slot = slotOf(key);
      GpuFoliageRenderer.Section shown = region.uploadedSections[slot];
      boolean sameSize = shown != null
         && region.vertices != null
         && shown.stride == section.stride
         && shown.vertexCount == section.vertexCount
         && shown.opaqueVertexCount == section.opaqueVertexCount;
      region.put(slot, section);
      if (sameSize) {
         long start = System.nanoTime();
         if (region.patch(slot, section)) {
            region.uploadedSections[slot] = section;
            burstPatched++;
            burstPatchNanos = burstPatchNanos + (System.nanoTime() - start);
            return;
         }
      }

      if (DIRTY_REGIONS.add(region)) {
         region.pendingSince = System.currentTimeMillis();
      }
   }

   private static void removeSection(long key) {
      long regionKey = regionKeyOf(key);
      GpuFoliageRenderer.Region region = REGIONS.get(regionKey);
      if (region != null && region.remove(slotOf(key))) {
         if (region.sectionCount == 0) {
            region.free();
            REGIONS.remove(regionKey);
            DIRTY_REGIONS.remove(region);
         } else if (DIRTY_REGIONS.add(region)) {
            region.pendingSince = System.currentTimeMillis();
         }
      }
   }

   public static void draw(Vec3 camera, Frustum frustum, Matrix4f modelView, Matrix4f projection) {
      if (!IrisCompat.renderingShadows()) {
         legacyModelView = modelView;
         legacyProjection = projection;
         drawFrame(camera, frustum);
      }
   }

   private static boolean canDrawOpaqueLeaves() {
      return !IrisCompat.shaderPackInUse() || IrisCompat.hasOpaquePrograms();
   }

   private static void drawFrame(Vec3 camera, Frustum frustum) {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level != null) {
         GpuFoliageSplit.applyMeshDecisions();
         if (WavingWhitelist.followGameLeaves(canDrawOpaqueLeaves())) {
            foliageListChanged();
         }

         if (FoliageSettings.gpuRenderer() && SodiumBridge.canSplitChunkMeshes() && !VulkanBridge.keepsRendererOut()) {
            boolean shaderPack = IrisCompat.shaderPackInUse();
            if (shaderPack) {
               setUpShaderPack();
            }

            if (shaderPack && !IrisCompat.programsReady()) {
               if (active) {
                  deactivate(minecraft);
               }
            } else {
               int packGeneration = shaderPack ? IrisCompat.programGeneration() : 0;
               if (active && (shaderPack != meshedForShaderPack || packGeneration != meshedPackGeneration)) {
                  deactivate(minecraft);
               }

               if (!active) {
                  active = true;
                  reseedPending = true;
                  meshedForShaderPack = shaderPack;
                  meshedPackGeneration = packGeneration;
               }

               if (camera != null) {
                  updateNearArea(minecraft);
                  followSubLevels(minecraft);
                  followWindEdge();
                  followRain(minecraft);
                  GpuFoliageSplit.forEachRebuildDue(key -> rebuildChunkMesh(minecraft, SectionPos.x(key), SectionPos.y(key), SectionPos.z(key)));
                  GpuFoliageSplit.forEachRemeshDue(DIRTY::add);
                  if (reseedPending && minecraft.player != null) {
                     reseedPending = false;
                     reseedLoadedChunks(minecraft, minecraft.level);
                  }

                  measureFrame();
                  buildNearest(minecraft, camera, frustum);
                  uploadDueRegion(camera);
                  measureBurst();
                  if (frustum != null) {
                     Iterator<Entry<Long, GpuFoliageRenderer.Region>> regions = REGIONS.entrySet().iterator();

                     while (regions.hasNext()) {
                        Entry<Long, GpuFoliageRenderer.Region> entry = regions.next();
                        if (!regionWithinRange(minecraft, entry.getKey())) {
                           entry.getValue().free();
                           regions.remove();
                           DIRTY_REGIONS.remove(entry.getValue());
                        }
                     }

                     boolean anything = collectDraws(frustum, SodiumBridge.renderer());
                     if (meshedForShaderPack) {
                        IrisCompat.inTerrainPhase(() -> {
                           if (anything) {
                              drawLegacy(minecraft, camera, DRAWN, null, null);
                           }

                           drawSubLevels(minecraft, camera, legacyModelView, legacyProjection, false);
                        });
                     } else {
                        if (anything) {
                           drawLegacy(minecraft, camera, DRAWN, null, null);
                        }

                        drawSubLevels(minecraft, camera, legacyModelView, legacyProjection, false);
                     }
                  }
               }
            }
         } else {
            if (active) {
               deactivate(minecraft);
            }
         }
      }
   }

   private static void setUpShaderPack() {
      if (!shaderPackSetUp) {
         shaderPackSetUp = true;
         IrisCompat.setUp(GpuFoliageRenderer::drawShadow);
      }
   }

   public static void drawPolytoneShadow(Matrix4f shadowMatrix) {
      Minecraft minecraft = Minecraft.getInstance();
      if (active && !meshedForShaderPack && minecraft.level != null) {
         Vec3 camera = minecraft.gameRenderer.getMainCamera().getPosition();
         if (collectDraws(null, null)) {
            drawLegacy(minecraft, camera, DRAWN, new Matrix4f(), shadowMatrix);
         }
      }
   }

   public static void drawBerylShadow() {
      Minecraft minecraft = Minecraft.getInstance();
      if (active && !meshedForShaderPack && minecraft.level != null && VulkanBridge.drawsThroughItself()) {
         Vec3 camera = minecraft.gameRenderer.getMainCamera().getPosition();
         if (collectDraws(null, null)) {
            drawLegacyThroughVulkanMod(minecraft, camera, DRAWN, null, null);
         }
      }
   }

   private static void drawShadow(Matrix4f modelView, Matrix4f projection, double cameraX, double cameraY, double cameraZ) {
      Minecraft minecraft = Minecraft.getInstance();
      if (active && meshedForShaderPack && IrisCompat.hasShadowProgram() && minecraft.level != null) {
         boolean anything = collectDraws(null, null);
         Vec3 camera = new Vec3(cameraX, cameraY, cameraZ);
         IrisCompat.inTerrainPhase(() -> {
            if (anything) {
               drawLegacy(minecraft, camera, DRAWN, modelView, projection);
            }

            drawSubLevels(minecraft, camera, modelView, projection, true);
         });
      }
   }

   private static boolean collectDraws(Frustum frustum, Object sodium) {
      return collectDraws(frustum, sodium, null);
   }

   private static boolean collectDraws(Frustum frustum, Object sodium, Object subLevel) {
      List<GpuFoliageRenderer.Region> drawn = DRAWN;
      drawn.clear();
      drawsSize = 0;
      opaqueDrawsSize = 0;

      for (GpuFoliageRenderer.Region region : REGIONS.values()) {
         if (region.subLevel == subLevel && (frustum == null || frustum.isVisible(region.bounds))) {
            Frustum sectionFrustum = frustum;
            int regionIndex = drawn.size();
            int drawsBefore = drawsSize;
            int opaqueDrawsBefore = opaqueDrawsSize;
            int runStart = -1;
            int runEnd = -1;
            int opaqueStart = -1;
            int opaqueEnd = -1;

            for (int i = 0; i < region.occupiedCount; i++) {
               int slot = region.occupied[i];
               GpuFoliageRenderer.Section section = region.uploadedSections[slot];
               if (!isVisible(section, sectionFrustum, sodium)) {
                  if (runStart >= 0) {
                     addDraw(regionIndex, runStart, runEnd - runStart);
                     runStart = -1;
                  }

                  if (opaqueStart >= 0) {
                     addOpaqueDraw(regionIndex, opaqueStart, opaqueEnd - opaqueStart);
                     opaqueStart = -1;
                  }
               } else {
                  if (section.animatedSprites != null) {
                     SodiumBridge.markActive(section.animatedSprites);
                  }

                  if (runStart < 0) {
                     runStart = region.firstVertex[slot];
                  }

                  runEnd = region.firstVertex[slot] + section.cutoutVertexCount();
                  if (opaqueStart < 0) {
                     opaqueStart = region.firstOpaqueVertex[slot];
                  }

                  opaqueEnd = region.firstOpaqueVertex[slot] + section.opaqueVertexCount;
               }
            }

            if (runStart >= 0) {
               addDraw(regionIndex, runStart, runEnd - runStart);
            }

            if (opaqueStart >= 0) {
               addOpaqueDraw(regionIndex, opaqueStart, opaqueEnd - opaqueStart);
            }

            if (drawsSize > drawsBefore || opaqueDrawsSize > opaqueDrawsBefore) {
               drawn.add(region);
            }
         }
      }

      return !drawn.isEmpty();
   }

   public static VertexFormat legacyVertexFormat() {
      return FOLIAGE_FORMAT;
   }

   public static void onLegacyShaderLoaded(ShaderInstance shader) {
      legacyShader = shader;
      LegacyTerrainShader.invalidate();
      if (!VulkanBridge.drawsChunks()) {
         int index = GL31.glGetUniformBlockIndex(shader.getId(), "FoliageInteraction");
         if (index != -1) {
            GL31.glUniformBlockBinding(shader.getId(), index, 12);
         }
      }
   }

   private static void swingSubLevels() {
      long now = System.nanoTime();
      float delta = swungNanos == 0L ? 0.0F : Math.min((float)(now - swungNanos) / 1.0E9F, 0.1F);
      swungNanos = now;
      SWINGS.keySet().retainAll(SUB_LEVELS.keySet());

      for (Object subLevel : SUB_LEVELS.keySet()) {
         if (SableBridge.pose(subLevel, POSE_POSITION, POSE_ORIENTATION, POSE_ROTATION_POINT)) {
            GpuFoliageRenderer.Swing swing = SWINGS.computeIfAbsent(subLevel, found -> new GpuFoliageRenderer.Swing());
            if (!swing.placed || swing.weight.distance(POSE_POSITION) > 8.0) {
               swing.placed = true;
               swing.weight.set(POSE_POSITION);
               swing.speed.zero();
               swing.lastPosition.set(POSE_POSITION);
               swing.moving.zero();
            }

            if (delta > 0.0F) {
               double ease = Math.min(1.0, delta / 0.15);
               swing.moving.x = swing.moving.x + ((POSE_POSITION.x - swing.lastPosition.x) / delta - swing.moving.x) * ease;
               swing.moving.y = swing.moving.y + ((POSE_POSITION.y - swing.lastPosition.y) / delta - swing.moving.y) * ease;
               swing.moving.z = swing.moving.z + ((POSE_POSITION.z - swing.lastPosition.z) / delta - swing.moving.z) * ease;
               swing.lastPosition.set(POSE_POSITION);
            }

            int steps = Math.max(1, Mth.ceil(delta / 0.01F));
            double step = delta / steps;

            for (int i = 0; i < steps; i++) {
               swing.speed.x = swing.speed.x + ((POSE_POSITION.x - swing.weight.x) * 20.0 - swing.speed.x * 2.0) * step;
               swing.speed.y = swing.speed.y + ((POSE_POSITION.y - swing.weight.y) * 20.0 - swing.speed.y * 2.0) * step;
               swing.speed.z = swing.speed.z + ((POSE_POSITION.z - swing.weight.z) * 20.0 - swing.speed.z * 2.0) * step;
               swing.weight.add(swing.speed.x * step, swing.speed.y * step, swing.speed.z * step);
            }

            swing.hang
               .set(
                  (float)((swing.weight.x - POSE_POSITION.x) * 2.5 - swing.moving.x * 0.35F),
                  (float)((swing.weight.y - POSE_POSITION.y) * 2.5 - swing.moving.y * 0.35F) - 1.0F,
                  (float)((swing.weight.z - POSE_POSITION.z) * 2.5 - swing.moving.z * 0.35F)
               );
            float length = swing.hang.length();
            if (length > 5.0F) {
               swing.hang.mul(5.0F / length);
            }
         }
      }
   }

   private static void followSubLevels(Minecraft minecraft) {
      if (SableBridge.LOADED) {
         boolean shading = SableBridge.shadesByFacing();
         if (shading != subLevelShading) {
            subLevelShading = shading;
            DIRTY.addAll(PLOT_OWNERS.keySet());
         }

         GpuFoliageSplit.forEachPlotFound(
            keyx -> {
               if (!PLOT_OWNERS.containsKey(keyx)) {
                  Object subLevel = SableBridge.subLevelAt(SectionPos.x(keyx), SectionPos.z(keyx));
                  if (subLevel != null) {
                     PLOT_OWNERS.put(keyx, subLevel);
                     SUB_LEVELS.computeIfAbsent(subLevel, found -> new LongOpenHashSet()).add(keyx);
                     GpuFoliageSplit.addPlotColumn(SectionPos.x(keyx), SectionPos.z(keyx));
                     DIRTY.add(keyx);
                     if (SableBridge.LOG) {
                        ModTemplate.LOGGER
                           .info(
                              "[Sable] section {} {} {} of sub-level {} holds foliage: queued",
                              new Object[]{SectionPos.x(keyx), SectionPos.y(keyx), SectionPos.z(keyx), System.identityHashCode(subLevel)}
                           );
                     }
                  }
               }
            }
         );
         Iterator<Entry<Object, LongOpenHashSet>> followed = SUB_LEVELS.entrySet().iterator();

         while (followed.hasNext()) {
            Entry<Object, LongOpenHashSet> entry = followed.next();
            long any = entry.getValue().iterator().nextLong();
            if (SableBridge.subLevelAt(SectionPos.x(any), SectionPos.z(any)) != entry.getKey()) {
               LongIterator var6 = entry.getValue().iterator();

               while (var6.hasNext()) {
                  long key = (Long)var6.next();
                  DIRTY.remove(key);
                  removeSection(key);
                  GpuFoliageSplit.forgetSection(key);
                  GpuFoliageSplit.removePlotColumn(SectionPos.x(key), SectionPos.z(key));
                  PLOT_OWNERS.remove(key);
               }

               if (SableBridge.LOG) {
                  ModTemplate.LOGGER.info("[Sable] sub-level {} is gone: {} sections let go", System.identityHashCode(entry.getKey()), entry.getValue().size());
               }

               followed.remove();
            }
         }

         pushSubLevelPlants(minecraft);
         swingSubLevels();
      }
   }

   private static void pushSubLevelPlants(Minecraft minecraft) {
      GpuFoliageInteraction.beginPlotForces();
      if (!SUB_LEVELS.isEmpty() && minecraft.player != null && SwayConfig.INSTANCE.enabled) {
         List<Entity> entities = minecraft.level
            .getEntities(
               (Entity)null, minecraft.player.getBoundingBox().inflate(SwayConfig.INSTANCE.maxDistance), entityx -> !entityx.isSpectator() && entityx.isAlive()
            );
         Vector3d corner = new Vector3d();
         Vector3d centre = new Vector3d();

         for (Entry<Object, LongOpenHashSet> subLevel : SUB_LEVELS.entrySet()) {
            if (SableBridge.pose(subLevel.getKey(), POSE_POSITION, POSE_ORIENTATION, POSE_ROTATION_POINT)) {
               LongOpenHashSet sections = subLevel.getValue();

               for (Entity entity : entities) {
                  AABB box = entity.getBoundingBox();
                  double minX = Double.MAX_VALUE;
                  double minY = Double.MAX_VALUE;
                  double minZ = Double.MAX_VALUE;
                  double maxX = -Double.MAX_VALUE;
                  double maxY = -Double.MAX_VALUE;
                  double maxZ = -Double.MAX_VALUE;

                  for (int i = 0; i < 8; i++) {
                     corner.set((i & 1) == 0 ? box.minX : box.maxX, (i & 2) == 0 ? box.minY : box.maxY, (i & 4) == 0 ? box.minZ : box.maxZ).sub(POSE_POSITION);
                     POSE_ORIENTATION.transformInverse(corner).add(POSE_ROTATION_POINT);
                     minX = Math.min(minX, corner.x);
                     minY = Math.min(minY, corner.y);
                     minZ = Math.min(minZ, corner.z);
                     maxX = Math.max(maxX, corner.x);
                     maxY = Math.max(maxY, corner.y);
                     maxZ = Math.max(maxZ, corner.z);
                  }

                  centre.set((minX + maxX) * 0.5, (minY + maxY) * 0.5, (minZ + maxZ) * 0.5);
                  if (nearSection(sections, centre)) {
                     GpuFoliageInteraction.pushPlot(minecraft.level, new AABB(minX, minY, minZ, maxX, maxY, maxZ));
                  }
               }
            }
         }
      }
   }

   private static boolean nearSection(LongOpenHashSet sections, Vector3d place) {
      for (int dx = -4; dx <= 4; dx += 8) {
         for (int dz = -4; dz <= 4; dz += 8) {
            for (int dy = -4; dy <= 4; dy += 8) {
               if (sections.contains(
                  SectionPos.asLong(
                     SectionPos.blockToSectionCoord(Mth.floor(place.x + dx)),
                     SectionPos.blockToSectionCoord(Mth.floor(place.y + dy)),
                     SectionPos.blockToSectionCoord(Mth.floor(place.z + dz))
                  )
               )) {
                  return true;
               }
            }
         }
      }

      return false;
   }

   private static void drawSubLevels(Minecraft minecraft, Vec3 camera, Matrix4f view, Matrix4f projection, boolean shadowMap) {
      if (!SUB_LEVELS.isEmpty() && view != null && projection != null) {
         boolean log = !shadowMap && SableBridge.LOG && System.currentTimeMillis() - subLevelLoggedAt > 2000L;

         for (Object subLevel : SUB_LEVELS.keySet()) {
            if (SableBridge.pose(subLevel, POSE_POSITION, POSE_ORIENTATION, POSE_ROTATION_POINT)) {
               GpuFoliageRenderer.Swing swing = SWINGS.get(subLevel);
               if (swing == null) {
                  SUB_LEVEL_HANG.set(0.0F, -1.0F, 0.0F);
               } else {
                  SUB_LEVEL_HANG.set(swing.hang);
               }

               new Quaternionf(POSE_ORIENTATION).transformInverse(SUB_LEVEL_HANG).mul(1.0F);
               boolean anything = collectDraws(null, null, subLevel);
               Vector3d inPlot = new Vector3d(camera.x, camera.y, camera.z).sub(POSE_POSITION);
               POSE_ORIENTATION.transformInverse(inPlot).add(POSE_ROTATION_POINT);
               if (log) {
                  ModTemplate.LOGGER
                     .info(
                        "[Sable] sub-level {}: {} sections followed, {} regions drawn ({} cut out runs, {} solid), at {}, turned {}, about {}, camera {} and in its plot {}, shader pack {}",
                        new Object[]{
                           System.identityHashCode(subLevel),
                           SUB_LEVELS.get(subLevel).size(),
                           DRAWN.size(),
                           drawsSize / 3,
                           opaqueDrawsSize / 3,
                           POSE_POSITION,
                           POSE_ORIENTATION,
                           POSE_ROTATION_POINT,
                           camera,
                           inPlot,
                           meshedForShaderPack
                        }
                     );
               }

               if (anything) {
                  Matrix4f modelView = new Matrix4f(view).rotate(new Quaternionf(POSE_ORIENTATION));
                  subLevelPass = true;
                  subLevelInShadow = shadowMap;

                  try {
                     drawLegacy(minecraft, new Vec3(inPlot.x, inPlot.y, inPlot.z), DRAWN, modelView, projection);
                  } finally {
                     subLevelPass = false;
                     subLevelInShadow = false;
                  }
               }
            }
         }

         if (log) {
            subLevelLoggedAt = System.currentTimeMillis();
         }
      }
   }

   private static void drawLegacy(Minecraft minecraft, Vec3 camera, List<GpuFoliageRenderer.Region> drawn, Matrix4f shadowModelView, Matrix4f shadowProjection) {
      boolean given = shadowModelView != null;
      boolean shadowPass = subLevelPass ? subLevelInShadow : given;
      Matrix4f modelView = given ? shadowModelView : legacyModelView;
      Matrix4f projection = given ? shadowProjection : legacyProjection;
      if (modelView != null && projection != null) {
         if (VulkanBridge.drawsThroughItself()) {
            if (!shadowPass) {
               drawLegacyThroughVulkanMod(minecraft, camera, drawn, modelView, projection);
            }
         } else {
            boolean uploaded = false;

            for (int kind = 0; kind < 2; kind++) {
               int[] list = kind == 0 ? opaqueDraws : draws;
               int listSize = kind == 0 ? opaqueDrawsSize : drawsSize;
               if (listSize != 0) {
                  boolean solid = kind == 0;
                  ShaderInstance shader = legacyShader;
                  boolean shaderPack = false;
                  if (meshedForShaderPack) {
                     shader = IrisCompat.program(shadowPass, solid);
                     if (shader == null && solid) {
                        solid = false;
                        shader = IrisCompat.program(shadowPass, false);
                     }

                     shaderPack = true;
                  }

                  if (!shaderPack && legacyShader != null && !SodiumBridge.drawsChunks()) {
                     ShaderInstance terrain = LegacyTerrainShader.get(FOLIAGE_FORMAT, 12, solid);
                     if (terrain != null) {
                        shader = terrain;
                     }
                  }

                  if (shader != null) {
                     if (!uploaded) {
                        GpuFoliageInteraction.uploadLegacy(camera, 12);
                        uploaded = true;
                     }

                     drawLegacyRuns(minecraft, camera, drawn, shader, solid, modelView, projection, list, listSize);
                  }
               }
            }
         }
      }
   }

   private static void drawLegacyThroughVulkanMod(
      Minecraft minecraft, Vec3 camera, List<GpuFoliageRenderer.Region> drawn, Matrix4f modelView, Matrix4f projection
   ) {
      boolean shadowMap = modelView == null;
      if (shadowMap
         ? VulkanLegacyDraw.built()
         : VulkanLegacyDraw.ready(
            FOLIAGE_FORMAT,
            FOLIAGE_FORMAT.getElementAttributeNames().indexOf("Normal"),
            FOLIAGE_FORMAT.getElementAttributeNames().indexOf("SwayCell"),
            GpuFoliageInteraction.legacyCells(camera)
         )) {
         Vector4f edge = windEdgeFrom(camera);
         Vector4f weather = weather();
         BlockPos cameraBlock = BlockPos.containing(camera);
         if (VulkanLegacyDraw.begin(
            modelView,
            projection,
            cameraBlock.getX(),
            cameraBlock.getY(),
            cameraBlock.getZ(),
            (float)(cameraBlock.getX() - camera.x),
            (float)(cameraBlock.getY() - camera.y),
            (float)(cameraBlock.getZ() - camera.z),
            RenderSystem.getShaderGameTime(),
            swayIntensity(),
            calmSway(),
            edge.x,
            edge.y,
            edge.z,
            edge.w,
            weather.x,
            weather.y,
            weather.z,
            weather.w
         )) {
            int longestRun = 0;

            for (int i = 2; i < drawsSize; i += 3) {
               longestRun = Math.max(longestRun, draws[i]);
            }

            for (int i = 2; i < opaqueDrawsSize; i += 3) {
               longestRun = Math.max(longestRun, opaqueDraws[i]);
            }

            for (int kind = 0; kind < 2; kind++) {
               int[] list = kind == 0 ? opaqueDraws : draws;
               int listSize = kind == 0 ? opaqueDrawsSize : drawsSize;
               if (listSize != 0) {
                  boolean solid = kind == 0;
                  RenderType renderType = solid ? RenderType.solid() : RenderType.cutout();
                  if (!shadowMap) {
                     renderType.setupRenderState();
                  }

                  VulkanLegacyDraw.cutout(solid ? 0.0F : 0.1F);
                  int boundRegion = -1;

                  for (int i = 0; i < listSize; i += 3) {
                     int regionIndex = list[i];
                     if (regionIndex != boundRegion) {
                        GpuFoliageRenderer.Region region = drawn.get(regionIndex);
                        VulkanLegacyDraw.region(
                           region.vertices,
                           (float)(region.origin.getX() - camera.x),
                           (float)(region.origin.getY() - camera.y),
                           (float)(region.origin.getZ() - camera.z),
                           longestRun
                        );
                        boundRegion = regionIndex;
                     }

                     VulkanLegacyDraw.run(list[i + 1], indexCountFor(list[i + 2]));
                  }

                  if (!shadowMap) {
                     renderType.clearRenderState();
                  }
               }
            }

            if (!shadowMap) {
               VulkanLegacyDraw.end(RenderSystem.getModelViewMatrix(), RenderSystem.getProjectionMatrix());
            }
         }
      }
   }

   private static void drawLegacyRuns(
      Minecraft minecraft,
      Vec3 camera,
      List<GpuFoliageRenderer.Region> drawn,
      ShaderInstance shader,
      boolean solid,
      Matrix4f modelView,
      Matrix4f projection,
      int[] list,
      int listSize
   ) {
      if (meshedForShaderPack) {
         IrisCompat.setTerrainPhase(solid);
      }

      RenderType renderType = solid ? RenderType.solid() : RenderType.cutout();
      renderType.setupRenderState();
      ShaderInstance program = shader;
      RenderSystem.setShader(() -> program);
      shader.setDefaultUniforms(Mode.QUADS, modelView, projection, minecraft.getWindow());
      shader.safeGetUniform("SwayIntensity").set(swayIntensity());
      shader.safeGetUniform("CalmSway").set(calmSway());
      Vector4f edge = subLevelPass ? NO_WIND_EDGE : windEdgeFrom(camera);
      shader.safeGetUniform("SwayEdge").set(edge.x, edge.y, edge.z, edge.w);
      BlockPos cameraBlock = BlockPos.containing(camera);
      shader.safeGetUniform("CameraBlockPos").set(cameraBlock.getX(), cameraBlock.getY(), cameraBlock.getZ());
      shader.safeGetUniform("CameraOffset")
         .set((float)(cameraBlock.getX() - camera.x), (float)(cameraBlock.getY() - camera.y), (float)(cameraBlock.getZ() - camera.z));
      Vector4f weather = weather();
      shader.safeGetUniform("Weather").set(weather.x, weather.y, weather.z, weather.w);
      shader.safeGetUniform("AlphaCutout").set(solid ? 0.0F : 0.1F);
      shader.safeGetUniform("mc2_SwayIntensity").set(swayIntensity());
      shader.safeGetUniform("mc2_CalmSway").set(calmSway());
      shader.safeGetUniform("mc2_SwayEdge").set(edge.x, edge.y, edge.z, edge.w);
      shader.safeGetUniform("mc2_CameraBlockPos").set(cameraBlock.getX(), cameraBlock.getY(), cameraBlock.getZ());
      shader.safeGetUniform("mc2_CameraOffset")
         .set((float)(cameraBlock.getX() - camera.x), (float)(cameraBlock.getY() - camera.y), (float)(cameraBlock.getZ() - camera.z));
      shader.safeGetUniform("mc2_Weather").set(weather.x, weather.y, weather.z, weather.w);
      shader.safeGetUniform("mc2_GameTime").set(RenderSystem.getShaderGameTime());
      Vector3f down = new Vector3f();
      Vector3f west = new Vector3f(-1.0F, 0.0F, 0.0F);
      if (subLevelPass) {
         Quaternionf turn = new Quaternionf(POSE_ORIENTATION);
         turn.transformInverse(down.set(0.0F, -1.0F, 0.0F));
         turn.transformInverse(west);
      }

      Vector3f hang = subLevelPass ? SUB_LEVEL_HANG : down;
      shader.safeGetUniform("mc2_SubLevelDown").set(down.x, down.y, down.z);
      shader.safeGetUniform("mc2_SubLevelWind").set(west.x, west.z);
      shader.safeGetUniform("mc2_SubLevelHang").set(hang.x, hang.y, hang.z);
      if (subLevelPass && subLevelShading) {
         shader.safeGetUniform("mc2_SubLevelTurn")
            .set((float)POSE_ORIENTATION.x, (float)POSE_ORIENTATION.y, (float)POSE_ORIENTATION.z, (float)POSE_ORIENTATION.w);
         shader.safeGetUniform("mc2_SubLevelShade")
            .set(
               minecraft.level.getShade(Direction.DOWN, true),
               minecraft.level.getShade(Direction.UP, true),
               minecraft.level.getShade(Direction.NORTH, true),
               minecraft.level.getShade(Direction.EAST, true)
            );
      } else {
         shader.safeGetUniform("mc2_SubLevelTurn").set(0.0F, 0.0F, 0.0F, 0.0F);
      }

      shader.apply();
      int interactionBlock = GL31.glGetUniformBlockIndex(shader.getId(), "FoliageInteraction");
      if (interactionBlock != -1) {
         GL31.glUniformBlockBinding(shader.getId(), interactionBlock, 12);
      }

      if (meshedForShaderPack) {
         IrisCompat.setSwayUniforms(
            shader,
            swayIntensity(),
            calmSway(),
            edge,
            cameraBlock.getX(),
            cameraBlock.getY(),
            cameraBlock.getZ(),
            (float)(cameraBlock.getX() - camera.x),
            (float)(cameraBlock.getY() - camera.y),
            (float)(cameraBlock.getZ() - camera.z),
            RenderSystem.getShaderGameTime(),
            weather,
            down,
            west.x,
            west.z,
            hang
         );
      }

      Uniform regionOffset = shader.CHUNK_OFFSET;
      int boundRegion = -1;
      int indexType = 0;

      for (int i = 0; i < listSize; i += 3) {
         int regionIndex = list[i];
         if (regionIndex != boundRegion) {
            GpuFoliageRenderer.Region region = drawn.get(regionIndex);
            if (regionOffset != null) {
               regionOffset.set((float)(region.origin.getX() - camera.x), (float)(region.origin.getY() - camera.y), (float)(region.origin.getZ() - camera.z));
               regionOffset.upload();
            }

            region.vertices.bind();
            indexType = RenderSystem.getSequentialBuffer(Mode.QUADS).type().asGLType;
            boundRegion = regionIndex;
         }

         GL32.glDrawElementsBaseVertex(4, indexCountFor(list[i + 2]), indexType, 0L, list[i + 1]);
      }

      if (regionOffset != null) {
         regionOffset.set(0.0F, 0.0F, 0.0F);
      }

      shader.clear();
      VertexBuffer.unbind();
      renderType.clearRenderState();
   }

   private static Vector4f weather() {
      Minecraft minecraft = Minecraft.getInstance();
      if (minecraft.level == null) {
         return new Vector4f();
      }

      float partialTick = minecraft.getTimer().getGameTimeDeltaPartialTick(false);
      return !FoliageSettings.weatherWind()
         ? new Vector4f()
         : new Vector4f(minecraft.level.getRainLevel(partialTick), minecraft.level.getThunderLevel(partialTick), weatherWindReach(), 4.0F);
   }

   private static float swayIntensity() {
      return FoliageSettings.wavingFoliage() ? FoliageSettings.wavingIntensity() : 1.0F;
   }

   private static float calmSway() {
      return FoliageSettings.wavingFoliage() ? 1.0F : 0.0F;
   }

   private static void followWindEdge() {
      long now = System.nanoTime();
      double step = 16.0 * Math.min((now - windEdgeMovedNanos) / 1.0E9, 0.1);
      windEdgeMovedNanos = now;
      if (!GpuFoliageSplit.hasArea()) {
         Arrays.fill(WIND_EDGE, Double.NaN);
      } else {
         int radius = GpuFoliageSplit.radius();
         double[] target = new double[]{
            SectionPos.sectionToBlockCoord(GpuFoliageSplit.centreX() - radius),
            SectionPos.sectionToBlockCoord(GpuFoliageSplit.centreZ() - radius),
            SectionPos.sectionToBlockCoord(GpuFoliageSplit.centreX() + radius + 1),
            SectionPos.sectionToBlockCoord(GpuFoliageSplit.centreZ() + radius + 1)
         };
         boolean jump = false;

         for (int i = 0; i < target.length; i++) {
            jump |= !(Math.abs(target[i] - WIND_EDGE[i]) <= 48.0);
         }

         for (int i = 0; i < target.length; i++) {
            double gap = target[i] - WIND_EDGE[i];
            WIND_EDGE[i] = !jump && !(Math.abs(gap) <= step) ? WIND_EDGE[i] + Math.signum(gap) * step : target[i];
         }
      }
   }

   private static Vector4f windEdgeFrom(Vec3 camera) {
      return new Vector4f(
         (float)(WIND_EDGE[0] - camera.x), (float)(WIND_EDGE[1] - camera.z), (float)(WIND_EDGE[2] - camera.x), (float)(WIND_EDGE[3] - camera.z)
      );
   }

   private static void noteSprite(TextureAtlasSprite sprite) {
      if (sprite != lastSprite && SodiumBridge.tracksSprites()) {
         lastSprite = sprite;
         if (animates(sprite)) {
            SECTION_SPRITES.add(sprite);
         }
      }
   }

   private static boolean animates(TextureAtlasSprite sprite) {
      if (!SPRITE_ANIMATES.containsKey(sprite)) {
         SPRITE_ANIMATES.put(sprite, SodiumBridge.animates(sprite));
      }

      return SPRITE_ANIMATES.getBoolean(sprite);
   }

   private static void noteSprites(BlockState state, BakedModel model, RandomSource random, long seed) {
      if (SodiumBridge.tracksSprites()) {
         TextureAtlasSprite[] sprites = STATE_SPRITES.get(model);
         if (sprites == null) {
            Set<TextureAtlasSprite> found = new LinkedHashSet<>();

            for (int side = -1; side < SIDES.length; side++) {
               random.setSeed(seed);

               for (BakedQuad quad : model.getQuads(state, side < 0 ? null : SIDES[side], random)) {
                  if (animates(quad.getSprite())) {
                     found.add(quad.getSprite());
                  }
               }
            }

            sprites = found.isEmpty() ? NO_SPRITES : found.toArray(NO_SPRITES);
            STATE_SPRITES.put(model, sprites);
         }

         for (TextureAtlasSprite sprite : sprites) {
            SECTION_SPRITES.add(sprite);
         }
      }
   }

   private static BakedModel emissiveLayerOf(BakedModel model) {
      return null;
   }

   private static boolean queueUrgent(long key) {
      GpuFoliageRenderer.Region region = REGIONS.get(regionKeyOf(key));
      if (region != null && region.sections[slotOf(key)] != null) {
         DIRTY.add(key);
         return URGENT.add(key);
      } else {
         return false;
      }
   }

   private static void uploadUrgentRegions() {
      if (!URGENT_REGIONS.isEmpty()) {
         long now = System.currentTimeMillis();
         LongIterator regions = URGENT_REGIONS.iterator();

         while (regions.hasNext()) {
            GpuFoliageRenderer.Region region = REGIONS.get(regions.nextLong());
            regions.remove();
            if (region != null && DIRTY_REGIONS.remove(region)) {
               uploadMeasured(region, now);
            }
         }
      }
   }

   private static void measureFrame() {
      long now = System.nanoTime();
      long frame = lastFrameNanos == 0L ? 0L : now - lastFrameNanos;
      lastFrameNanos = now;
      frameBudgetNanos = Math.max(4000000L, Math.min(frame / 4L, 16000000L));
   }

   private static void measureBurst() {
      if (MEASURE_TO_LOG || ModTemplate.LOGGER.isDebugEnabled()) {
         if (DIRTY.isEmpty() && DIRTY_REGIONS.isEmpty()) {
            if (burstRebuilt > 0) {
               if (burstStartNanos == 0L) {
                  burstStartNanos = System.nanoTime();
                  burstFrames = 1;
               }

               String report = String.format(
                  Locale.ROOT,
                  "Foliage burst: %.0f ms over %d frames; %d sections rebuilt (%d queued by light, %d of them by a light on the move, %d asked for by another route, peak queue %d), meshing %.1f ms in all, %.1f ms the slowest; %d region uploads, %.1f ms in all, %.1f ms the slowest, longest wait before upload %d ms; %d sections written over their own, %.1f ms in all; %d of the sections rebuilt were out of view; of the meshing, %.1f ms setting each block up and %.1f ms on the vertices' weights",
                  (System.nanoTime() - burstStartNanos) / 1000000.0,
                  burstFrames,
                  burstRebuilt,
                  burstLightQueued,
                  burstLightStreamed,
                  burstAsked,
                  burstPeakQueue,
                  burstMeshNanos / 1000000.0,
                  burstMeshMaxNanos / 1000000.0,
                  burstUploads,
                  burstUploadNanos / 1000000.0,
                  burstUploadMaxNanos / 1000000.0,
                  burstWaitMaxMillis,
                  burstPatched,
                  burstPatchNanos / 1000000.0,
                  burstRebuiltHidden,
                  burstAnchorNanos / 1000000.0,
                  burstWeightNanos / 1000000.0
               );
               if (MEASURE_TO_LOG) {
                  ModTemplate.LOGGER.info(report);
               } else {
                  ModTemplate.LOGGER.debug(report);
               }
            }

            burstStartNanos = 0L;
            burstFrames = 0;
            burstLightQueued = 0;
            burstLightStreamed = 0;
            burstAsked = 0;
            burstPatched = 0;
            burstRebuiltHidden = 0;
            burstAnchorNanos = 0L;
            burstWeightNanos = 0L;
            burstPatchNanos = 0L;
            burstPeakQueue = 0;
            burstRebuilt = 0;
            burstMeshNanos = 0L;
            burstMeshMaxNanos = 0L;
            burstUploads = 0;
            burstUploadNanos = 0L;
            burstUploadMaxNanos = 0L;
            burstWaitMaxMillis = 0L;
         } else {
            if (burstStartNanos == 0L) {
               burstStartNanos = System.nanoTime();
            }

            burstFrames++;
            burstPeakQueue = Math.max(burstPeakQueue, DIRTY.size());
         }
      }
   }

   private static void uploadMeasured(GpuFoliageRenderer.Region region, long now) {
      long start = System.nanoTime();
      burstWaitMaxMillis = Math.max(burstWaitMaxMillis, now - region.pendingSince);
      region.upload();
      long taken = System.nanoTime() - start;
      burstUploads++;
      burstUploadNanos += taken;
      burstUploadMaxNanos = Math.max(burstUploadMaxNanos, taken);
   }

   private static void uploadDueRegion(Vec3 camera) {
      uploadUrgentRegions();
      long budgetEnd = System.nanoTime() + frameBudgetNanos / 2L;

      while (uploadOneDueRegion(camera) && System.nanoTime() < budgetEnd) {
      }
   }

   private static boolean uploadOneDueRegion(Vec3 camera) {
      if (DIRTY_REGIONS.isEmpty()) {
         return false;
      }

      long now = System.currentTimeMillis();
      GpuFoliageRenderer.Region oldest = DIRTY_REGIONS.iterator().next();
      if (now - oldest.pendingSince >= 2000L) {
         DIRTY_REGIONS.remove(oldest);
         uploadMeasured(oldest, now);
         return true;
      }

      REGIONS_WITH_QUEUED_SECTIONS.clear();

      for (long key : DIRTY) {
         REGIONS_WITH_QUEUED_SECTIONS.add(regionKeyOf(key));
      }

      GpuFoliageRenderer.Region nearest = null;
      double nearestDistance = Double.MAX_VALUE;

      for (GpuFoliageRenderer.Region region : DIRTY_REGIONS) {
         if (now - region.pendingSince >= 500L || !REGIONS_WITH_QUEUED_SECTIONS.contains(region.key)) {
            double distance = region.distanceSqTo(camera);
            if (distance < nearestDistance) {
               nearestDistance = distance;
               nearest = region;
            }
         }
      }

      if (nearest != null) {
         DIRTY_REGIONS.remove(nearest);
         uploadMeasured(nearest, now);
         return true;
      } else {
         return false;
      }
   }

   private static boolean isVisible(GpuFoliageRenderer.Section section, Frustum frustum, Object sodium) {
      if (!GpuFoliageSplit.chunkMeshLeftFoliage(section.key)) {
         return false;
      }

      if (frustum != null && !frustum.isVisible(section.bounds)) {
         return false;
      }

      if (sodium == null) {
         return true;
      }

      BlockPos origin = section.origin;
      return SodiumBridge.isVisible(
         sodium, origin.getX() + 1, origin.getY() + 1, origin.getZ() + 1, origin.getX() + 16 - 1, origin.getY() + 16 - 1, origin.getZ() + 16 - 1
      );
   }

   private static void addDraw(int regionIndex, int firstVertex, int vertexCount) {
      while (vertexCount > 0) {
         int piece = Math.min(vertexCount, 65536);
         if (drawsSize + 3 > draws.length) {
            draws = Arrays.copyOf(draws, draws.length * 2);
         }

         draws[drawsSize++] = regionIndex;
         draws[drawsSize++] = firstVertex;
         draws[drawsSize++] = piece;
         firstVertex += piece;
         vertexCount -= piece;
      }
   }

   private static void addOpaqueDraw(int regionIndex, int firstVertex, int vertexCount) {
      while (vertexCount > 0) {
         int piece = Math.min(vertexCount, 65536);
         if (opaqueDrawsSize + 3 > opaqueDraws.length) {
            opaqueDraws = Arrays.copyOf(opaqueDraws, opaqueDraws.length * 2);
         }

         opaqueDraws[opaqueDrawsSize++] = regionIndex;
         opaqueDraws[opaqueDrawsSize++] = firstVertex;
         opaqueDraws[opaqueDrawsSize++] = piece;
         firstVertex += piece;
         vertexCount -= piece;
      }
   }

   private static int indexCountFor(int vertexCount) {
      return vertexCount / 4 * 6;
   }

   static int nearRadius(int renderDistance) {
      int radius = switch (FoliageSettings.gpuDistance()) {
         case PERFORMANCE -> pushRadius();
         case HALF -> renderDistance / 2;
         case ADAPTIVE -> adaptiveRadius(renderDistance);
         case FULL -> renderDistance;
      };
      return Math.max(2, radius);
   }

   private static int pushRadius() {
      return (int)Math.ceil((SwayConfig.INSTANCE.maxDistance + 4.0F) / 16.0F);
   }

   private static int adaptiveRadius(int renderDistance) {
      if (renderDistance <= 8) {
         return renderDistance / 2;
      }

      float share = Math.max(0.25F, 0.5F - (renderDistance - 8) * 0.025F);
      return Math.round(renderDistance * share);
   }

   private static void updateNearArea(Minecraft minecraft) {
      if (minecraft.player != null) {
         int centreX = SectionPos.blockToSectionCoord(minecraft.player.getBlockX());
         int centreZ = SectionPos.blockToSectionCoord(minecraft.player.getBlockZ());
         int radius = nearRadius((Integer)minecraft.options.renderDistance().get());
         boolean hadArea = GpuFoliageSplit.hasArea();
         int oldX = GpuFoliageSplit.centreX();
         int oldZ = GpuFoliageSplit.centreZ();
         int oldRadius = GpuFoliageSplit.radius();
         if (!hadArea || centreX != oldX || centreZ != oldZ || radius != oldRadius) {
            GpuFoliageSplit.setArea(centreX, centreZ, radius);
            if (hadArea) {
               for (int chunkX = oldX - oldRadius; chunkX <= oldX + oldRadius; chunkX++) {
                  for (int chunkZ = oldZ - oldRadius; chunkZ <= oldZ + oldRadius; chunkZ++) {
                     if (!GpuFoliageSplit.isNear(chunkX, chunkZ)) {
                        remeshColumn(minecraft, chunkX, chunkZ, false);
                     }
                  }
               }
            }

            for (int chunkX = centreX - radius; chunkX <= centreX + radius; chunkX++) {
               for (int chunkZ = centreZ - radius; chunkZ <= centreZ + radius; chunkZ++) {
                  boolean wasNear = hadArea && Math.max(Math.abs(chunkX - oldX), Math.abs(chunkZ - oldZ)) <= oldRadius;
                  if (!wasNear) {
                     remeshColumn(minecraft, chunkX, chunkZ, true);
                  }
               }
            }
         }
      }
   }

   private static void deactivate(Minecraft minecraft) {
      active = false;
      GpuFoliageSplit.clearPlots();
      LongIterator centreX = PLOT_OWNERS.keySet().iterator();

      while (centreX.hasNext()) {
         long key = (Long)centreX.next();
         rebuildChunkMesh(minecraft, SectionPos.x(key), SectionPos.y(key), SectionPos.z(key));
      }

      PLOT_OWNERS.clear();
      SUB_LEVELS.clear();
      if (GpuFoliageSplit.hasArea()) {
         int centreXx = GpuFoliageSplit.centreX();
         int centreZ = GpuFoliageSplit.centreZ();
         int radius = GpuFoliageSplit.radius();
         GpuFoliageSplit.clearArea();

         for (int chunkX = centreXx - radius; chunkX <= centreXx + radius; chunkX++) {
            for (int chunkZ = centreZ - radius; chunkZ <= centreZ + radius; chunkZ++) {
               remeshColumn(minecraft, chunkX, chunkZ, false);
            }
         }
      }

      discardAll();
   }

   public static void foliageListChanged() {
      GpuFoliageSplit.foliageChanged();
      Minecraft minecraft = Minecraft.getInstance();
      ClientLevel level = minecraft.level;
      if (active && level != null && GpuFoliageSplit.hasArea()) {
         int centreX = GpuFoliageSplit.centreX();
         int centreZ = GpuFoliageSplit.centreZ();
         int radius = GpuFoliageSplit.radius();
         boolean takingOver = WavingWhitelist.leavesWave();

         for (int chunkX = centreX - radius; chunkX <= centreX + radius; chunkX++) {
            for (int chunkZ = centreZ - radius; chunkZ <= centreZ + radius; chunkZ++) {
               LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
               if (chunk != null && GpuFoliageSplit.isNear(chunkX, chunkZ)) {
                  LevelChunkSection[] sections = chunk.getSections();

                  for (int index = 0; index < sections.length; index++) {
                     int sectionY = level.getSectionYFromSectionIndex(index);
                     long key = SectionPos.asLong(chunkX, sectionY, chunkZ);
                     if (!sections[index].maybeHas(state -> WavingWhitelist.listed(state.getBlock()) || WavingWhitelist.restsOnLeaves(state.getBlock()))) {
                        if (sections[index]
                           .maybeHas(state -> WavingWhitelist.followsLeaves(state.getBlock()) || HangingVineMultiblockBehavior.isHangingVine(state))) {
                           markIfHeld(key);
                        }
                     } else if (GpuFoliageSplit.isGpuReady(key)) {
                        if (takingOver) {
                           GpuFoliageSplit.awaitGroup(key);
                           DIRTY.add(key);
                        } else {
                           rebuildChunkMesh(minecraft, chunkX, sectionY, chunkZ);
                           GpuFoliageSplit.remeshOnSwap(key);
                        }
                     } else {
                        DIRTY.add(key);
                     }
                  }
               }
            }
         }
      }
   }

   private static void rebuildChunkMesh(Minecraft minecraft, int sectionX, int sectionY, int sectionZ) {
      minecraft.levelRenderer.setSectionDirty(sectionX, sectionY, sectionZ);
      SodiumBridge.scheduleRebuild(sectionX, sectionY, sectionZ);
   }

   private static void remeshColumn(Minecraft minecraft, int chunkX, int chunkZ, boolean nowNear) {
      ClientLevel level = minecraft.level;
      LevelChunk chunk = level.getChunkSource().getChunk(chunkX, chunkZ, ChunkStatus.FULL, false);
      if (chunk != null) {
         LevelChunkSection[] sections = chunk.getSections();

         for (int index = 0; index < sections.length; index++) {
            if (mayHoldFoliage(sections[index])) {
               int sectionY = level.getSectionYFromSectionIndex(index);
               long key = SectionPos.asLong(chunkX, sectionY, chunkZ);
               if (nowNear && !GpuFoliageSplit.isGpuReady(key)) {
                  DIRTY.add(key);
               } else {
                  rebuildChunkMesh(minecraft, chunkX, sectionY, chunkZ);
               }
            }
         }
      }
   }

   private static int buildRadius() {
      return GpuFoliageSplit.hasArea() ? GpuFoliageSplit.radius() + 2 : 0;
   }

   private static void buildNearest(Minecraft minecraft, Vec3 camera, Frustum frustum) {
      long[] nearest = new long[16];
      double[] distances = new double[16];
      Arrays.fill(distances, Double.MAX_VALUE);
      int found = 0;
      Object sodium = SodiumBridge.renderer();
      Iterator<Long> pending = DIRTY.iterator();

      while (pending.hasNext()) {
         long key = pending.next();
         if (!withinRange(minecraft, key)) {
            pending.remove();
            URGENT.remove(key);
         } else {
            boolean plot = PLOT_OWNERS.containsKey(key);
            double distance = plot ? 0.0 : distanceSqTo(key, camera);
            if (!plot && !inView(key, frustum, sodium)) {
               distance += 1.0E12;
            }

            for (int slot = 0; slot < 16; slot++) {
               if (distance < distances[slot]) {
                  int tail = 16 - slot - 1;
                  System.arraycopy(distances, slot, distances, slot + 1, tail);
                  System.arraycopy(nearest, slot, nearest, slot + 1, tail);
                  distances[slot] = distance;
                  nearest[slot] = key;
                  found = Math.min(found + 1, 16);
                  break;
               }
            }
         }
      }

      long begin = System.nanoTime();
      int hiddenBuilt = 0;
      long budgetEnd = begin + frameBudgetNanos;
      long urgentEnd = begin + Math.max(8000000L, Math.min(frameBudgetNanos * 2L, 24000000L));

      for (int i = 0; i < found; i++) {
         long key = nearest[i];
         boolean urgent = distances[i] < 1.0E12 && URGENT.contains(key);
         long now = System.nanoTime();
         boolean hidden = distances[i] >= 1.0E12;
         if (hidden && hiddenBuilt > 0) {
            break;
         }

         if (i > 0 && now >= (urgent ? urgentEnd : budgetEnd)) {
            if (now >= urgentEnd) {
               break;
            }
         } else {
            DIRTY.remove(key);
            if (URGENT.remove(key)) {
               URGENT_REGIONS.add(regionKeyOf(key));
            }

            long start = System.nanoTime();
            rebuild(minecraft, minecraft.level, key);
            long taken = System.nanoTime() - start;
            burstRebuilt++;
            if (hidden) {
               hiddenBuilt++;
               burstRebuiltHidden++;
            }

            burstMeshNanos += taken;
            burstMeshMaxNanos = Math.max(burstMeshMaxNanos, taken);
         }
      }
   }

   private static boolean inView(long key, Frustum frustum, Object sodium) {
      int x = SectionPos.sectionToBlockCoord(SectionPos.x(key));
      int y = SectionPos.sectionToBlockCoord(SectionPos.y(key));
      int z = SectionPos.sectionToBlockCoord(SectionPos.z(key));
      return frustum != null && !frustum.isVisible(new AABB(x - 5.0, y - 5.0, z - 5.0, x + 16 + 5.0, y + 16 + 5.0, z + 16 + 5.0))
         ? false
         : sodium == null || SodiumBridge.isVisible(sodium, x + 1, y + 1, z + 1, x + 16 - 1, y + 16 - 1, z + 16 - 1);
   }

   private static double distanceSqTo(long key, Vec3 camera) {
      double x = SectionPos.sectionToBlockCoord(SectionPos.x(key)) + 8.0 - camera.x;
      double y = SectionPos.sectionToBlockCoord(SectionPos.y(key)) + 8.0 - camera.y;
      double z = SectionPos.sectionToBlockCoord(SectionPos.z(key)) + 8.0 - camera.z;
      return x * x + y * y + z * z;
   }

   private static boolean withinRange(Minecraft minecraft, long key) {
      if (minecraft.player == null) {
         return false;
      }

      if (PLOT_OWNERS.containsKey(key)) {
         return true;
      }

      int limit = buildRadius();
      int dx = SectionPos.x(key) - SectionPos.blockToSectionCoord(minecraft.player.getBlockX());
      int dz = SectionPos.z(key) - SectionPos.blockToSectionCoord(minecraft.player.getBlockZ());
      int dy = SectionPos.y(key) - SectionPos.blockToSectionCoord(minecraft.player.getBlockY());
      return Math.abs(dx) <= limit && Math.abs(dz) <= limit && Math.abs(dy) <= limit;
   }

   private static boolean regionWithinRange(Minecraft minecraft, long regionKey) {
      if (minecraft.player == null) {
         return false;
      }

      GpuFoliageRenderer.Region held = REGIONS.get(regionKey);
      if (held != null && held.subLevel != null) {
         return true;
      }

      int minX = SectionPos.x(regionKey) << 3;
      int minY = SectionPos.y(regionKey) << 2;
      int minZ = SectionPos.z(regionKey) << 3;
      return withinRange(
         minecraft,
         SectionPos.asLong(
            Mth.clamp(SectionPos.blockToSectionCoord(minecraft.player.getBlockX()), minX, minX + 8 - 1),
            Mth.clamp(SectionPos.blockToSectionCoord(minecraft.player.getBlockY()), minY, minY + 4 - 1),
            Mth.clamp(SectionPos.blockToSectionCoord(minecraft.player.getBlockZ()), minZ, minZ + 8 - 1)
         )
      );
   }

   private static ByteBuffer uploadScratch(int bytes) {
      if (uploadStaging == null || uploadStaging.capacity() < bytes) {
         if (uploadStaging != null) {
            MemoryUtil.memFree(uploadStaging);
         }

         uploadStaging = MemoryUtil.memAlloc(Math.max(bytes, 65536));
      }

      return uploadStaging.clear().limit(bytes);
   }

   private static ByteBufferBuilder uploadBuilder() {
      if (uploadBuilder == null) {
         uploadBuilder = new ByteBufferBuilder(65536);
      }

      return uploadBuilder;
   }

   private static void warnWeightCountMismatch(int vertices, int weights) {
      if (!warnedWeightCountMismatch) {
         warnedWeightCountMismatch = true;
         ModTemplate.LOGGER
            .warn(
               "Foliage was meshed with {} vertices but {} sway weights, so the GPU renderer left it to the chunk mesh. Another mod is writing vertices the mod cannot see.",
               vertices,
               weights
            );
      }
   }

   private static void warnForeignVertexFormat(Object format) {
      if (!warnedForeignVertexFormat) {
         warnedForeignVertexFormat = true;
         ModTemplate.LOGGER
            .warn(
               "Foliage was meshed in {} rather than the block format, so the GPU renderer left it to the chunk mesh. Another mod is widening the mod's vertex buffer.",
               format
            );
      }
   }

   private static void reserveWeights(int bytes) {
      if (weightScratch.remaining() < bytes) {
         ByteBuffer grown = MemoryUtil.memAlloc(Math.max(weightScratch.capacity() * 2, weightScratch.position() + bytes));
         weightScratch.flip();
         grown.put(weightScratch);
         MemoryUtil.memFree(weightScratch);
         weightScratch = grown;
      }
   }

   private static void rebuild(Minecraft minecraft, ClientLevel level, long key) {
      boolean wasSkipping = meshedForShaderPack ? IrisVertexExtension.allow() : IrisVertexExtension.begin();

      try {
         meshSection(minecraft, level, key);
      } finally {
         IrisVertexExtension.end(wasSkipping);
      }
   }

   private static void meshSection(Minecraft minecraft, ClientLevel level, long key) {
      if (!mayHoldFoliage(level, key)) {
         removeSection(key);
      } else {
         normalsDropped = false;
         unshaded = subLevelShading && PLOT_OWNERS.containsKey(key);
         if (modelRenderer == null) {
            modelRenderer = new ModelBlockRenderer(minecraft.getBlockColors());
         }

         if (vertexScratch == null) {
            vertexScratch = new ByteBufferBuilder(VERTEX_BYTES * 4 * 1024);
            weightScratch = MemoryUtil.memAlloc(32768);
         }

         vertexScratch.clear();
         weightScratch.clear();
         BlockPos origin = new BlockPos(
            SectionPos.sectionToBlockCoord(SectionPos.x(key)),
            SectionPos.sectionToBlockCoord(SectionPos.y(key)),
            SectionPos.sectionToBlockCoord(SectionPos.z(key))
         );
         BlockPos regionOrigin = regionOrigin(regionKeyOf(key));
         WindShelter shelter = shelterActive
               && minecraft.player != null
               && withinReach(origin, minecraft.player.getX(), minecraft.player.getZ(), weatherWindReach())
            ? new WindShelter(level, origin)
            : null;
         int offsetX = origin.getX() - regionOrigin.getX();
         int offsetY = origin.getY() - regionOrigin.getY();
         int offsetZ = origin.getZ() - regionOrigin.getZ();
         BufferBuilder builder = new BufferBuilder(vertexScratch, Mode.QUADS, DefaultVertexFormat.BLOCK);
         GpuFoliageRenderer.SwayAnchor anchor = new GpuFoliageRenderer.SwayAnchor();
         SECTION_SPRITES.clear();
         lastSprite = null;
         anchor.fieldShelter = shelter == null ? null : new WindShelter(level, origin, true);
         GpuFoliageRenderer.FoliageVertexWriter output = new GpuFoliageRenderer.FoliageVertexWriter(builder, anchor, regionOrigin);
         PoseStack poseStack = new PoseStack();
         RandomSource random = RandomSource.create();
         BlockModelShaper models = minecraft.getModelManager().getBlockModelShaper();
         LevelChunkSection blocks = level.getChunk(SectionPos.x(key), SectionPos.z(key)).getSection(level.getSectionIndexFromSectionY(SectionPos.y(key)));
         MutableBlockPos pos = new MutableBlockPos();
         MutableBlockPos neighbour = new MutableBlockPos();
         boolean opaqueLeaves = WavingWhitelist.opaqueLeaves();
         int cutoutVertices = 0;

         for (int walk = 0; walk < 2; walk++) {
            if (walk == 1) {
               cutoutVertices = weightScratch.position() / 8;
               if (!opaqueLeaves) {
                  break;
               }
            }

            for (int dx = 0; dx < 16; dx++) {
               for (int dy = 0; dy < 16; dy++) {
                  for (int dz = 0; dz < 16; dz++) {
                     BlockState state = blocks.getBlockState(dx, dy, dz);
                     float raised = 0.0F;
                     boolean inSnow = false;
                     pos.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                     if (!GpuFoliageSplit.isFoliage(state) && !GpuFoliageSplit.restsOnWavingLeaves(level, pos, state)) {
                        if (!SnowRealMagicCompat.isSnowBlock(state)) {
                           continue;
                        }

                        BlockState plant = SnowRealMagicCompat.plantIn(level, pos, state);
                        if (plant == null || !GpuFoliageSplit.isFoliage(plant)) {
                           continue;
                        }

                        state = plant;
                        raised = SnowRealMagicCompat.liftOf(plant);
                        inSnow = true;
                     }

                     if (!opaqueLeaves || state.getBlock() instanceof LeavesBlock == (walk == 1)) {
                        pos.set(origin.getX() + dx, origin.getY() + dy, origin.getZ() + dz);
                        long anchorStart = MEASURE_TO_LOG ? System.nanoTime() : 0L;
                        anchor.prepare(state, pos, level);
                        anchor.exposure = shelter == null ? 1.0F : shelter.exposureAt(pos.getX(), anchor.cellY, pos.getZ(), anchor.length);
                        anchor.still = false;
                        boolean laden = inSnow || SnowRealMagicCompat.standsOnSnow(level, pos, state);
                        anchor.waving = laden ? 0.2F : 1.0F;
                        anchor.waving = anchor.waving * WavingWhitelist.intensityOf(state.getBlock());
                        anchor.field = WavingWhitelist.wavesAsField(state.getBlock());
                        anchor.restY = WavingWhitelist.restsOnLeaves(state.getBlock()) ? pos.getY() : Integer.MIN_VALUE;
                        anchor.steady = anchor.field;
                        if (laden && !anchor.field) {
                           anchor.waving *= 4.0F;
                           anchor.still = true;
                        }

                        if (anchor.field) {
                           anchor.exposure = 1.0F;
                        }

                        anchor.hangsOnLeaves = false;
                        anchor.pushless = false;
                        anchor.vineFree = false;
                        anchor.vineOnLeaves = false;
                        if (anchor.hanging && WavingWhitelist.followsLeaves(state.getBlock())) {
                           anchor.hangVine(level, pos, state);
                        } else if (anchor.hanging && WavingWhitelist.leavesWave() && anchor.hangOnLeaves(level)) {
                           anchor.hangsOnLeaves = true;
                           anchor.still = true;
                           anchor.steady = true;
                           anchor.exposure = 1.0F;
                        }

                        if (MEASURE_TO_LOG) {
                           burstAnchorNanos = burstAnchorNanos + (System.nanoTime() - anchorStart);
                        }

                        float lift = TerrainSlabsCompat.offsetY(level, pos, state) + raised;
                        if (meshedForShaderPack) {
                           IrisCompat.beginBlock(builder, state, offsetX + dx, offsetY + dy, offsetZ + dz);
                        }

                        poseStack.pushPose();
                        poseStack.translate(offsetX + dx, offsetY + dy + lift, offsetZ + dz);
                        output.beginBlock(offsetY + dy + lift);
                        output.lightBits = BerylBridge.materialBits(state);
                        tesselate(
                           level,
                           SnowRealMagicCompat.snowyVariant(GpuFoliageSplit.modelFor(state, models.getBlockModel(state)), state, level, pos, inSnow),
                           state,
                           pos,
                           poseStack,
                           output,
                           random,
                           !anchor.field || !partsFromNeighbour(level, blocks, dx, dy, dz, pos, neighbour)
                        );
                        poseStack.popPose();
                        BakedModel emissive = emissiveLayerOf(models.getBlockModel(state));
                        if (emissive != null) {
                           poseStack.pushPose();
                           poseStack.translate(offsetX + dx, offsetY + dy + lift, offsetZ + dz);
                           output.beginBlock(offsetY + dy + lift);
                           output.fullBright = true;
                           tesselate(level, emissive, state, pos, poseStack, output, random, true);
                           output.fullBright = false;
                           poseStack.popPose();
                        }
                     }
                  }
               }
            }
         }

         if (meshedForShaderPack) {
            IrisCompat.endBlock(builder);
         }

         MeshData mesh = builder.build();
         if (mesh == null) {
            removeSection(key);
         } else {
            MeshData var36 = mesh;

            label274: {
               label275: {
                  try {
                     VertexFormat expected = meshedForShaderPack ? IrisCompat.shaderPackMeshFormat() : DefaultVertexFormat.BLOCK;
                     if (!expected.equals(mesh.drawState().format())) {
                        warnForeignVertexFormat(mesh.drawState().format());
                        removeSection(key);
                        break label274;
                     }

                     int vertexBytes = expected.getVertexSize();
                     ByteBuffer meshVertices = mesh.vertexBuffer();
                     int vertexCount = mesh.drawState().vertexCount();
                     weightScratch.flip();
                     if (weightScratch.remaining() != vertexCount * 8) {
                        warnWeightCountMismatch(vertexCount, weightScratch.remaining() / 8);
                        removeSection(key);
                        break label275;
                     }

                     int stride = vertexBytes + 8;
                     int meshBase = meshVertices.position();
                     ByteBuffer data = MemoryUtil.memAlloc(vertexCount * stride);

                     for (int vertex = 0; vertex < vertexCount; vertex++) {
                        data.put(vertex * stride, meshVertices, meshBase + vertex * vertexBytes, vertexBytes);
                        data.put(vertex * stride + vertexBytes, weightScratch, vertex * 8, 8);
                     }

                     GpuFoliageRenderer.Section section = new GpuFoliageRenderer.Section(key, origin, data, vertexCount, vertexCount - cutoutVertices, stride);
                     section.animatedSprites = SECTION_SPRITES.isEmpty() ? null : (TextureAtlasSprite[])SECTION_SPRITES.toArray(new TextureAtlasSprite[0]);
                     section.sheltered = shelter != null;
                     section.listGeneration = GpuFoliageSplit.listGeneration();
                     putSection(key, section);
                  } catch (Throwable var34) {
                     if (var36 != null) {
                        try {
                           var36.close();
                        } catch (Throwable var33) {
                           var34.addSuppressed(var33);
                        }
                     }

                     throw var34;
                  }

                  if (var36 != null) {
                     var36.close();
                  }

                  return;
               }

               if (var36 != null) {
                  var36.close();
               }

               return;
            }

            if (var36 != null) {
               var36.close();
            }
         }
      }
   }

   private static void tesselate(
      ClientLevel level, BakedModel model, BlockState state, BlockPos pos, PoseStack poseStack, VertexConsumer output, RandomSource random, boolean cull
   ) {
      boolean var10000;
      label34: {
         label33: {
            if (Minecraft.useAmbientOcclusion()) {
               switch (model.useAmbientOcclusion(state, ModelData.EMPTY, null)) {
                  case TRUE:
                     break label33;
                  case DEFAULT:
                     if (state.getLightEmission(level, pos) == 0) {
                        break label33;
                     }
                  case FALSE:
                     break;
                  default:
                     throw new MatchException(null, null);
               }
            }

            var10000 = false;
            break label34;
         }

         var10000 = true;
      }

      boolean smoothLighting = var10000;
      Vec3 offset = state.getOffset(level, pos);
      poseStack.translate(offset.x, offset.y, offset.z);
      long seed = state.getSeed(pos);
      noteSprites(state, model, random, seed);
      BlockAndTintGetter lit = (BlockAndTintGetter)(unshaded ? new GpuFoliageRenderer.UnshadedLevel(level) : level);
      if (smoothLighting) {
         modelRenderer.tesselateWithAO(lit, model, state, pos, poseStack, output, cull, random, seed, OverlayTexture.NO_OVERLAY);
      } else {
         modelRenderer.tesselateWithoutAO(lit, model, state, pos, poseStack, output, cull, random, seed, OverlayTexture.NO_OVERLAY);
      }

      normalsDropped = false;
   }

   private static final class FoliageVertexWriter implements VertexConsumer {
      private final VertexConsumer delegate;
      private final GpuFoliageRenderer.SwayAnchor anchor;
      private final BlockPos regionOrigin;
      private float blockY;
      boolean fullBright;
      int lightBits;
      private final boolean straightened = BerylBridge.straightensColours();

      FoliageVertexWriter(VertexConsumer delegate, GpuFoliageRenderer.SwayAnchor anchor, BlockPos regionOrigin) {
         this.delegate = delegate;
         this.anchor = anchor;
         this.regionOrigin = regionOrigin;
      }

      void beginBlock(float blockY) {
         this.blockY = blockY;
      }

      public VertexConsumer addVertex(float x, float y, float z) {
         this.delegate.addVertex(x, y, z);
         long weightStart = GpuFoliageRenderer.MEASURE_TO_LOG ? System.nanoTime() : 0L;
         float localY = y - this.blockY;
         GpuFoliageRenderer.reserveWeights(8);
         GpuFoliageRenderer.weightScratch
            .putFloat(
               GpuFoliageRenderer.packCell(
                  this.anchor.cellX - this.regionOrigin.getX(), this.anchor.cellY - this.regionOrigin.getY(), this.anchor.cellZ - this.regionOrigin.getZ()
               )
            );
         GpuFoliageRenderer.weightScratch
            .putFloat(
               GpuFoliageRenderer.packWeights(
                  this.anchor.waveAt(this.regionOrigin.getY() + y)
                     * this.anchor.pinAt(this.regionOrigin.getX() + x, this.regionOrigin.getY() + y, this.regionOrigin.getZ() + z),
                  this.anchor.pushAt(localY, this.regionOrigin.getY() + y),
                  this.anchor.still,
                  this.anchor.steady,
                  this.anchor.exposureAt(this.regionOrigin.getX() + x, this.regionOrigin.getY() + y, this.regionOrigin.getZ() + z),
                  this.anchor.leafHeldAt(this.regionOrigin.getX() + x, this.regionOrigin.getY() + y, this.regionOrigin.getZ() + z)
               )
            );
         if (GpuFoliageRenderer.MEASURE_TO_LOG) {
            GpuFoliageRenderer.burstWeightNanos = GpuFoliageRenderer.burstWeightNanos + (System.nanoTime() - weightStart);
         }

         return this;
      }

      public VertexConsumer setColor(int red, int green, int blue, int alpha) {
         this.delegate.setColor(red, green, blue, alpha);
         return this;
      }

      public VertexConsumer setColor(int packed) {
         if (VulkanBridge.swapsColours()) {
            packed = packed & -16711936 | (packed & 0xFF0000) >> 16 | (packed & 0xFF) << 16;
         }

         if (this.straightened) {
            packed = BerylBridge.beforeStraightening(packed);
         }

         this.delegate.setColor(packed);
         return this;
      }

      public VertexConsumer setUv(float u, float v) {
         this.delegate.setUv(u, v);
         return this;
      }

      public VertexConsumer setUv1(int u, int v) {
         this.delegate.setUv1(u, v);
         return this;
      }

      public VertexConsumer setUv2(int u, int v) {
         if (this.fullBright) {
            this.delegate.setUv2(240 | this.lightBits, 240);
            return this;
         } else {
            this.delegate.setUv2(u | this.lightBits, v);
            return this;
         }
      }

      public VertexConsumer setNormal(float x, float y, float z) {
         if (GpuFoliageRenderer.normalsDropped) {
            this.delegate.setNormal(0.0F, 1.0F, 0.0F);
         } else {
            this.delegate.setNormal(x, y, z);
         }

         return this;
      }
   }

   private static final class Region {
      final long key;
      Object subLevel;
      final BlockPos origin;
      final AABB bounds;
      final BoundingBox blockBounds;
      final GpuFoliageRenderer.Section[] sections = new GpuFoliageRenderer.Section[256];
      final int[] firstVertex = new int[256];
      final int[] firstOpaqueVertex = new int[256];
      final int[] occupied = new int[256];
      int occupiedCount;
      int sectionCount;
      final GpuFoliageRenderer.Section[] uploadedSections = new GpuFoliageRenderer.Section[256];
      long pendingSince;
      VertexBuffer vertices;

      Region(long regionKey) {
         this.key = regionKey;
         this.origin = GpuFoliageRenderer.regionOrigin(regionKey);
         this.bounds = new AABB(
            this.origin.getX() - 5.0,
            this.origin.getY() - 5.0,
            this.origin.getZ() - 5.0,
            this.origin.getX() + 128 + 5.0,
            this.origin.getY() + 64 + 5.0,
            this.origin.getZ() + 128 + 5.0
         );
         this.blockBounds = new BoundingBox(
            this.origin.getX(), this.origin.getY(), this.origin.getZ(), this.origin.getX() + 128 - 1, this.origin.getY() + 64 - 1, this.origin.getZ() + 128 - 1
         );
      }

      double distanceSqTo(Vec3 camera) {
         double x = this.origin.getX() + 64.0 - camera.x;
         double y = this.origin.getY() + 32.0 - camera.y;
         double z = this.origin.getZ() + 64.0 - camera.z;
         return x * x + y * y + z * z;
      }

      void put(int slot, GpuFoliageRenderer.Section section) {
         if (this.sections[slot] == null) {
            this.sectionCount++;
         } else {
            this.sections[slot].free();
         }

         this.sections[slot] = section;
      }

      boolean remove(int slot) {
         GpuFoliageRenderer.Section section = this.sections[slot];
         if (section == null) {
            return false;
         }

         GpuFoliageSplit.unmarkGpuReady(section.key);
         section.free();
         this.sections[slot] = null;
         this.sectionCount--;
         return true;
      }

      boolean patch(int slot, GpuFoliageRenderer.Section section) {
         int stride = section.stride;
         int cutoutBytes = section.cutoutVertexCount() * stride;
         int opaqueBytes = section.opaqueVertexCount * stride;
         if (cutoutBytes + opaqueBytes == 0) {
            return true;
         }

         if (VulkanBridge.drawsChunks()) {
            return false;
         }

         this.vertices.bind();
         int buffer = GL20.glGetVertexAttribi(0, 34975);
         if (buffer == 0) {
            VertexBuffer.unbind();
            return false;
         }

         GlStateManager._glBindBuffer(34962, buffer);
         if (cutoutBytes > 0) {
            GL15.glBufferSubData(34962, (long)this.firstVertex[slot] * stride, section.data.slice(0, cutoutBytes));
         }

         if (opaqueBytes > 0) {
            GL15.glBufferSubData(34962, (long)this.firstOpaqueVertex[slot] * stride, section.data.slice(cutoutBytes, opaqueBytes));
         }

         VertexBuffer.unbind();
         return true;
      }

      void upload() {
         int vertexCount = 0;
         this.occupiedCount = 0;

         for (int slot = 0; slot < 256; slot++) {
            this.uploadedSections[slot] = this.sections[slot];
            if (this.sections[slot] != null) {
               this.firstVertex[slot] = vertexCount;
               vertexCount += this.sections[slot].cutoutVertexCount();
               this.occupied[this.occupiedCount++] = slot;
            }
         }

         for (int i = 0; i < this.occupiedCount; i++) {
            this.firstOpaqueVertex[this.occupied[i]] = vertexCount;
            vertexCount += this.sections[this.occupied[i]].opaqueVertexCount;
         }

         int stride = this.occupiedCount == 0 ? GpuFoliageRenderer.VERTEX_BYTES + 8 : this.sections[this.occupied[0]].stride;
         ByteBufferBuilder staging = GpuFoliageRenderer.uploadBuilder();
         long pointer = staging.reserve(vertexCount * stride);

         for (int i = 0; i < this.occupiedCount; i++) {
            int slot = this.occupied[i];
            GpuFoliageRenderer.Section section = this.sections[slot];
            long cutoutBytes = (long)section.cutoutVertexCount() * stride;
            MemoryUtil.memCopy(MemoryUtil.memAddress(section.data, 0), pointer + (long)this.firstVertex[slot] * stride, cutoutBytes);
            if (section.opaqueVertexCount > 0) {
               MemoryUtil.memCopy(
                  MemoryUtil.memAddress(section.data, 0) + cutoutBytes,
                  pointer + (long)this.firstOpaqueVertex[slot] * stride,
                  (long)section.opaqueVertexCount * stride
               );
            }
         }

         MeshData mesh = new MeshData(
            staging.build(),
            new DrawState(
               GpuFoliageRenderer.regionFormat(), vertexCount, GpuFoliageRenderer.indexCountFor(vertexCount), Mode.QUADS, IndexType.least(vertexCount)
            )
         );
         if (this.vertices == null) {
            this.vertices = new VertexBuffer(com.mojang.blaze3d.vertex.VertexBuffer.Usage.STATIC);
         }

         this.vertices.bind();
         this.vertices.upload(mesh);
         VertexBuffer.unbind();
         this.markSectionsReady();
      }

      void markSectionsReady() {
         Minecraft minecraft = Minecraft.getInstance();

         for (int i = 0; i < this.occupiedCount; i++) {
            long key = this.sections[this.occupied[i]].key;
            if (GpuFoliageSplit.markGpuReady(key) && GpuFoliageSplit.isNear(SectionPos.x(key), SectionPos.z(key))) {
               GpuFoliageRenderer.rebuildChunkMesh(minecraft, SectionPos.x(key), SectionPos.y(key), SectionPos.z(key));
            } else if (GpuFoliageSplit.groupTakenOver(key, this.sections[this.occupied[i]].listGeneration)) {
               GpuFoliageRenderer.rebuildChunkMesh(minecraft, SectionPos.x(key), SectionPos.y(key), SectionPos.z(key));
            }
         }
      }

      void closeBuffers() {
         if (this.vertices != null) {
            this.vertices.close();
            this.vertices = null;
         }
      }

      void free() {
         this.closeBuffers();

         for (int slot = 0; slot < 256; slot++) {
            this.remove(slot);
         }
      }
   }

   private static final class Section {
      final long key;
      final BlockPos origin;
      final AABB bounds;
      final ByteBuffer data;
      final int vertexCount;
      final int opaqueVertexCount;
      final int stride;
      boolean sheltered;
      int listGeneration;
      TextureAtlasSprite[] animatedSprites;

      Section(long key, BlockPos origin, ByteBuffer data, int vertexCount, int opaqueVertexCount, int stride) {
         this.opaqueVertexCount = opaqueVertexCount;
         this.stride = stride;
         this.key = key;
         this.origin = origin;
         this.bounds = new AABB(
            origin.getX() - 5.0, origin.getY() - 5.0, origin.getZ() - 5.0, origin.getX() + 16 + 5.0, origin.getY() + 16 + 5.0, origin.getZ() + 16 + 5.0
         );
         this.data = data;
         this.vertexCount = vertexCount;
      }

      int cutoutVertexCount() {
         return this.vertexCount - this.opaqueVertexCount;
      }

      void free() {
         MemoryUtil.memFree(this.data);
      }
   }

   private static final class SwayAnchor {
      private final Map<BlockPos, Integer> lengthByAnchor = new HashMap<>();
      private final Long2ObjectOpenHashMap<float[]> freeByAnchor = new Long2ObjectOpenHashMap();
      private boolean hangsOnLeaves;
      private boolean pushless;
      private final Long2ObjectOpenHashMap<int[]> holdByAnchor = new Long2ObjectOpenHashMap();
      private boolean vineFree;
      private boolean vineOnLeaves;
      private float freeTop;
      private int freeLength;
      private float anchorY;
      private int cellX;
      private int cellY;
      private int cellZ;
      private boolean hanging;
      private int length = 1;
      private float exposure = 1.0F;
      private WindShelter fieldShelter;
      private float waving = 1.0F;
      private boolean still;
      private boolean field;
      private boolean steady;
      private DeformationContributor deformation;
      private float deformationScale;
      private BlockState state;
      private BlockPos pos;
      private ClientLevel level;
      private int restY = Integer.MIN_VALUE;
      private static final int NOT_RESTING = Integer.MIN_VALUE;
      private final Long2FloatOpenHashMap fieldPins = new Long2FloatOpenHashMap();
      private final MutableBlockPos pinCursor = new MutableBlockPos();
      private static final float FREE_PART_MARGIN = 0.01F;
      private final Long2FloatOpenHashMap strandExposureByAnchor = new Long2FloatOpenHashMap();
      private static final int BEHIND_NOTHING = 0;
      private static final int BEHIND_LEAVES = 1;
      private static final int BEHIND_OTHER = 2;
      private static final int BEHIND_LEAVES_RANK = 3;

      void prepare(BlockState state, BlockPos pos, ClientLevel level) {
         this.level = level;
         this.hanging = HangingVineMultiblockBehavior.isHangingVine(state);
         BlockPos anchor = pos;
         MultiBlockContributor multiblock = null;
         BehaviorPipeline pipeline = SwayAPI.getBehaviorPipeline(state.getBlock());
         if (pipeline != null) {
            for (MultiBlockContributor contributor : pipeline.getMultiBlockContributors()) {
               if (contributor.appliesTo(state)) {
                  multiblock = contributor;
                  anchor = contributor.getAnchorPosition(pos, state);
                  break;
               }
            }
         }

         this.deformation = null;
         if (pipeline != null) {
            for (DeformationContributor contributor : pipeline.getDeformationContributors()) {
               if (contributor.appliesTo(state)) {
                  this.deformation = contributor;
                  break;
               }
            }
         }

         this.deformationScale = this.deformation == null ? 0.0F : this.deformation.getDeformationScale(state, pos);
         this.state = state;
         this.pos = pos;
         this.anchorY = this.hanging
            ? anchor.getY() + 1
            : anchor.getY() + TerrainSlabsCompat.offsetY(level, anchor, anchor.equals(pos) ? state : SnowRealMagicCompat.plantAt(level, anchor));
         this.cellX = anchor.getX();
         this.cellY = anchor.getY();
         this.cellZ = anchor.getZ();
         this.length = multiblock == null ? 1 : this.lengthOf(multiblock, anchor, level);
      }

      private int lengthOf(MultiBlockContributor multiblock, BlockPos anchor, ClientLevel level) {
         Integer cached = this.lengthByAnchor.get(anchor);
         if (cached != null) {
            return cached;
         }

         BlockState anchorState = SnowRealMagicCompat.plantAt(level, anchor);
         int value = multiblock.getLinkedBlocks(anchor, anchorState, level).size() + 1;
         this.lengthByAnchor.put(anchor.immutable(), value);
         return value;
      }

      float pushWeightAt(float localY) {
         return this.deformation == null ? 0.0F : this.deformation.getVertexWeight(localY, this.state, this.pos) * this.deformationScale;
      }

      float weightAt(float worldY) {
         float distance = this.hanging ? this.anchorY - worldY : worldY - this.anchorY;
         return curveAt(distance, this.length, this.hanging);
      }

      private static float curveAt(float distance, int length, boolean hanging) {
         float along = Mth.clamp(distance / Math.max(3.0F, length), 0.0F, 1.0F);
         float curving = Mth.clamp((length - 3.0F) / 2.0F, 0.0F, 1.0F);
         float eased = curving * curving * (3.0F - 2.0F * curving);
         float exponent = Mth.lerp(eased, 1.0F, hanging ? 3.0F : 2.0F);
         float damping = 1.0F - Math.min(0.8F, (length - 1) * 0.2F);
         return (float)Math.pow(along, exponent) * damping * Mth.lerp(eased, 1.0F, 2.0F);
      }

      float waveAt(float worldY) {
         if (this.field) {
            return this.waving;
         } else if (this.hangsOnLeaves) {
            return this.freeLength == 0 ? 0.0F : curveAt(this.freeTop - worldY, this.freeLength, true) * this.waving;
         } else {
            return this.vineFree
               ? 0.6F * Mth.clamp((this.freeTop - worldY) / Math.max(4.0F, this.freeLength), 0.0F, 1.0F) * this.waving
               : this.weightAt(worldY) * this.waving;
         }
      }

      float exposureAt(float worldX, float worldY, float worldZ) {
         if ((this.field || this.hangsOnLeaves || this.vineFree || this.vineOnLeaves) && this.fieldShelter != null) {
            return (this.vineFree || this.hangsOnLeaves && this.freeLength > 0) && worldY < this.freeTop - 0.01F
               ? this.strandExposure()
               : this.fieldShelter.cornerExposure(Math.round(worldX), this.cornerY(worldY), Math.round(worldZ));
         } else {
            return this.exposure;
         }
      }

      private float strandExposure() {
         long anchor = BlockPos.asLong(this.cellX, this.cellY, this.cellZ);
         if (this.strandExposureByAnchor.containsKey(anchor)) {
            return this.strandExposureByAnchor.get(anchor);
         }

         int middle = Math.round(this.freeTop - this.freeLength * 0.5F);
         float sum = 0.0F;

         for (int dx = 0; dx <= 1; dx++) {
            for (int dz = 0; dz <= 1; dz++) {
               sum += this.fieldShelter.cornerExposure(this.cellX + dx, middle, this.cellZ + dz);
            }
         }

         float reach = sum / 4.0F;
         this.strandExposureByAnchor.put(anchor, reach);
         return reach;
      }

      private int cornerY(float worldY) {
         return this.restY != Integer.MIN_VALUE ? this.restY : Math.round(worldY);
      }

      float pinAt(float worldX, float worldY, float worldZ) {
         return this.field ? this.cornerPin(worldX, worldY, worldZ) : 1.0F;
      }

      boolean leafHeldAt(float worldX, float worldY, float worldZ) {
         if (this.vineFree) {
            worldY = this.freeTop;
         }

         return (this.hangsOnLeaves || this.vineOnLeaves) && this.still && this.steady && this.cornerPin(worldX, worldY, worldZ) == 0.0F;
      }

      private float cornerPin(float worldX, float worldY, float worldZ) {
         int x = Math.round(worldX);
         int y = this.cornerY(worldY);
         int z = Math.round(worldZ);
         long key = BlockPos.asLong(x, y, z);
         if (this.fieldPins.containsKey(key)) {
            return this.fieldPins.get(key);
         }

         float pin = 1.0F;

         for (int dy = -1; dy <= 0 && pin > 0.0F; dy++) {
            for (int dz = -1; dz <= 0 && pin > 0.0F; dz++) {
               for (int dx = -1; dx <= 0; dx++) {
                  this.pinCursor.set(x + dx, y + dy, z + dz);
                  if (GpuFoliageRenderer.holdsLeavesStill(this.level, this.pinCursor, this.level.getBlockState(this.pinCursor))) {
                     pin = 0.0F;
                     break;
                  }
               }
            }
         }

         this.fieldPins.put(key, pin);
         return pin;
      }

      float pushAt(float localY, float worldY) {
         if (this.pushless) {
            return 0.0F;
         } else {
            return this.vineFree ? this.pushWeightAt(localY) * Mth.clamp(this.freeTop - worldY, 0.0F, 1.0F) : this.pushWeightAt(localY);
         }
      }

      void hangVine(ClientLevel level, BlockPos pos, BlockState state) {
         long anchor = BlockPos.asLong(this.cellX, this.cellY, this.cellZ);
         int[] hold = (int[])this.holdByAnchor.get(anchor);
         if (hold == null) {
            hold = this.measureHold(level);
            this.holdByAnchor.put(anchor, hold);
         }

         int tipY = this.cellY - this.length + 1;
         this.freeTop = hold[0];
         this.freeLength = hold[0] - tipY;
         boolean leavesWave = WavingWhitelist.leavesWave();
         this.exposure = 1.0F;
         if (pos.getY() >= hold[0]) {
            this.waving = 0.0F;
            this.pushless = true;
            this.vineOnLeaves = leavesWave && behind(level, pos, state) != 2;
            this.still = this.vineOnLeaves;
            this.steady = this.vineOnLeaves;
         } else {
            this.vineFree = true;
            this.vineOnLeaves = leavesWave && hold[1] != 0;
            this.still = this.vineOnLeaves;
            this.steady = true;
         }
      }

      private int[] measureHold(ClientLevel level) {
         MutableBlockPos at = new MutableBlockPos();

         for (int y = this.cellY - this.length + 1; y <= this.cellY; y++) {
            at.set(this.cellX, y, this.cellZ);
            int behind = behind(level, at, level.getBlockState(at));
            if (behind != 0) {
               return new int[]{y, behind == 1 ? 1 : 0};
            }
         }

         at.set(this.cellX, this.cellY + 1, this.cellZ);
         return new int[]{this.cellY + 1, WavingWhitelist.isLeaves(level.getBlockState(at).getBlock()) ? 1 : 0};
      }

      boolean hangOnLeaves(ClientLevel level) {
         this.freeLength = 0;
         if (!this.hanging) {
            return false;
         }

         long anchor = BlockPos.asLong(this.cellX, this.cellY, this.cellZ);
         float[] known = (float[])this.freeByAnchor.get(anchor);
         if (known == null) {
            known = this.measureHang(level);
            this.freeByAnchor.put(anchor, known);
         }

         if (known[0] == 0.0F) {
            return false;
         }

         this.freeTop = known[1];
         this.freeLength = (int)known[2];
         return true;
      }

      private float[] measureHang(ClientLevel level) {
         MutableBlockPos at = new MutableBlockPos(this.cellX, this.cellY + 1, this.cellZ);
         if (!WavingWhitelist.isLeaves(level.getBlockState(at).getBlock())) {
            return new float[]{0.0F, 0.0F, 0.0F};
         }

         if (this.length <= 2) {
            return new float[]{1.0F, 0.0F, 0.0F};
         }

         int tipY = this.cellY - this.length + 1;
         int heldY = this.cellY + 1;

         for (int y = this.cellY; y >= tipY; y--) {
            at.set(this.cellX, y, this.cellZ);
            if (behind(level, at, level.getBlockState(at)) != 0) {
               heldY = y;
            }
         }

         return heldY > this.cellY ? new float[]{1.0F, this.anchorY, this.length} : new float[]{1.0F, heldY, heldY - tipY};
      }

      private static int behind(ClientLevel level, BlockPos pos, BlockState state) {
         boolean clings = false;
         int found = 0;
         MutableBlockPos beside = new MutableBlockPos();

         for (Direction side : Plane.HORIZONTAL) {
            BooleanProperty face = (BooleanProperty)PipeBlock.PROPERTY_BY_DIRECTION.get(side);
            if (state.hasProperty(face) && (Boolean)state.getValue(face)) {
               clings = true;
               found = Math.max(found, supportAt(level, beside.setWithOffset(pos, side), side.getAxis()));
            }
         }

         if (!clings) {
            for (Direction side : Plane.HORIZONTAL) {
               found = Math.max(found, supportAt(level, beside.setWithOffset(pos, side), side.getAxis()));
            }
         }

         return found == 3 ? 1 : found;
      }

      private static int supportAt(ClientLevel level, BlockPos pos, Axis axis) {
         BlockState state = level.getBlockState(pos);
         if (state.isAir()) {
            return 0;
         } else if (WavingWhitelist.isLeaves(state.getBlock())) {
            return 3;
         } else {
            return WindShelter.isSolidSide(level, pos, state, axis) ? 2 : 0;
         }
      }
   }

   private static final class Swing {
      final Vector3d weight = new Vector3d();
      final Vector3d speed = new Vector3d();
      final Vector3d lastPosition = new Vector3d();
      final Vector3d moving = new Vector3d();
      final Vector3f hang = new Vector3f(0.0F, -1.0F, 0.0F);
      boolean placed;
   }

   private static final class UnshadedLevel implements BlockAndTintGetter {
      private final ClientLevel level;

      UnshadedLevel(ClientLevel level) {
         this.level = level;
      }

      public float getShade(Direction direction, boolean shade) {
         GpuFoliageRenderer.normalsDropped = !shade;
         return 1.0F;
      }

      public LevelLightEngine getLightEngine() {
         return this.level.getLightEngine();
      }

      public int getBlockTint(BlockPos pos, ColorResolver resolver) {
         return this.level.getBlockTint(pos, resolver);
      }

      public BlockEntity getBlockEntity(BlockPos pos) {
         return this.level.getBlockEntity(pos);
      }

      public BlockState getBlockState(BlockPos pos) {
         return this.level.getBlockState(pos);
      }

      public FluidState getFluidState(BlockPos pos) {
         return this.level.getFluidState(pos);
      }

      public int getHeight() {
         return this.level.getHeight();
      }

      public int getMinBuildHeight() {
         return this.level.getMinBuildHeight();
      }
   }
}
