package fi.dy.masa.litematica.render.schematic;

import com.google.common.collect.Sets;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.MeshData;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.vertex.ByteBufferBuilder.Result;
import com.mojang.blaze3d.vertex.MeshData.SortState;
import com.mojang.blaze3d.vertex.VertexBuffer.Usage;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.render.RenderUtils;
import fi.dy.masa.litematica.schematic.placement.SchematicPlacementManager;
import fi.dy.masa.litematica.util.IgnoreBlockRegistry;
import fi.dy.masa.litematica.util.OverlayType;
import fi.dy.masa.litematica.world.WorldSchematic;
import fi.dy.masa.malilib.util.Color4f;
import fi.dy.masa.malilib.util.EntityUtils;
import fi.dy.masa.malilib.util.IntBoundingBox;
import fi.dy.masa.malilib.util.LayerRange;
import fi.dy.masa.malilib.util.PositionUtils;
import fi.dy.masa.malilib.util.game.BlockUtils;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.locks.ReentrantLock;
import java.util.function.Supplier;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.ItemBlockRenderTypes;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.RandomSource;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.LevelChunk.EntityCreationType;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class ChunkRendererSchematicVbo implements AutoCloseable {
   protected static int schematicRenderChunksUpdated;
   protected volatile WorldSchematic world;
   protected final WorldRendererSchematic worldRenderer;
   private final RandomSource rand;
   protected final ReentrantLock chunkRenderLock;
   protected final ReentrantLock chunkRenderDataLock;
   protected final Set<BlockEntity> setBlockEntities = new HashSet<>();
   protected ProfilerFiller profiler;
   protected final MutableBlockPos position;
   protected final MutableBlockPos chunkRelativePos;
   protected final Map<RenderType, VertexBuffer> vertexBufferBlocks;
   protected final Map<OverlayRenderType, VertexBuffer> vertexBufferOverlay;
   protected final List<IntBoundingBox> boxes = new ArrayList<>();
   protected final EnumSet<OverlayRenderType> existingOverlays = EnumSet.noneOf(OverlayRenderType.class);
   private AABB boundingBox;
   protected Color4f overlayColor;
   protected boolean hasOverlay;
   private boolean ignoreClientWorldFluids;
   private IgnoreBlockRegistry ignoreBlockRegistry;
   protected ChunkCacheSchematic schematicWorldView;
   protected ChunkCacheSchematic clientWorldView;
   private final BufferBuilderCache builderCache;
   protected ChunkRenderTaskSchematic compileTask;
   protected ChunkRenderDataSchematic chunkRenderData;
   private boolean needsUpdate;
   private boolean needsImmediateUpdate;

   protected ChunkRendererSchematicVbo(WorldSchematic world, WorldRendererSchematic worldRenderer) {
      this.world = world;
      this.worldRenderer = worldRenderer;
      this.rand = RandomSource.create();
      this.chunkRenderData = ChunkRenderDataSchematic.EMPTY;
      this.chunkRenderLock = new ReentrantLock();
      this.chunkRenderDataLock = new ReentrantLock();
      this.vertexBufferBlocks = new IdentityHashMap<>();
      this.vertexBufferOverlay = new IdentityHashMap<>();
      this.position = new MutableBlockPos();
      this.chunkRelativePos = new MutableBlockPos();
      this.builderCache = new BufferBuilderCache();
      this.hasOverlay = false;
   }

   public boolean hasOverlay() {
      return this.hasOverlay;
   }

   protected ProfilerFiller getProfiler() {
      if (this.profiler == null) {
         this.profiler = this.worldRenderer.getProfiler();
      }

      return this.profiler;
   }

   public EnumSet<OverlayRenderType> getOverlayTypes() {
      return this.existingOverlays;
   }

   protected VertexBuffer getBlocksVertexBufferByLayer(RenderType layer) {
      return this.vertexBufferBlocks.computeIfAbsent(layer, l -> new VertexBuffer(Usage.STATIC));
   }

   protected VertexBuffer getOverlayVertexBuffer(OverlayRenderType type) {
      return this.vertexBufferOverlay.computeIfAbsent(type, l -> new VertexBuffer(Usage.STATIC));
   }

   protected ChunkRenderDataSchematic getChunkRenderData() {
      return this.chunkRenderData;
   }

   protected BufferBuilderCache getBuilderCache() {
      return this.builderCache;
   }

   protected void setChunkRenderData(ChunkRenderDataSchematic data) {
      this.chunkRenderDataLock.lock();

      try {
         this.chunkRenderData = data;
      } finally {
         this.chunkRenderDataLock.unlock();
      }
   }

   public BlockPos getOrigin() {
      return this.position;
   }

   public AABB getBoundingBox() {
      if (this.boundingBox == null) {
         int x = this.position.getX();
         int y = this.position.getY();
         int z = this.position.getZ();
         this.boundingBox = new AABB(x, y, z, x + 16, y + this.world.getHeight(), z + 16);
      }

      return this.boundingBox;
   }

   protected void setPosition(int x, int y, int z) {
      if (x != this.position.getX() || y != this.position.getY() || z != this.position.getZ()) {
         this.clear();
         this.boundingBox = null;
         this.position.set(x, y, z);
      }
   }

   protected double getDistanceSq() {
      Entity entity = EntityUtils.getCameraEntity();
      double x = this.position.getX() + 8.0 - entity.getX();
      double z = this.position.getZ() + 8.0 - entity.getZ();
      return x * x + z * z;
   }

   protected void deleteGlResources() {
      this.clear();
      this.closeAllVertexBuffers();
   }

   private void closeAllVertexBuffers() {
      this.vertexBufferBlocks.values().forEach(VertexBuffer::close);
      this.vertexBufferOverlay.values().forEach(VertexBuffer::close);
      this.vertexBufferBlocks.clear();
      this.vertexBufferOverlay.clear();
   }

   protected void resortTransparency(ChunkRenderTaskSchematic task, ProfilerFiller profiler) {
      this.profiler = profiler;
      this.getProfiler().push("resort_task");
      ChunkRenderDataSchematic data = task.getChunkRenderData();
      Vec3 cameraPos = task.getCameraPosSupplier().get();
      RenderType layerTranslucent = RenderType.translucent();
      BufferAllocatorCache allocators = task.getAllocatorCache();
      float x = (float)cameraPos.x - this.position.getX();
      float y = (float)cameraPos.y - this.position.getY();
      float z = (float)cameraPos.z - this.position.getZ();
      if (!data.isBlockLayerEmpty(layerTranslucent) && Configs.Visuals.RENDER_ENABLE_TRANSLUCENT_RESORTING.getBooleanValue()) {
         this.getProfiler().popPush("resort_blocks");
         RenderSystem.setShader(GameRenderer::getRendertypeTranslucentShader);
         if (data.getBuiltBufferCache().hasBuiltBufferByLayer(layerTranslucent)) {
            try {
               this.resortRenderBlocks(layerTranslucent, x, y, z, data, allocators);
            } catch (Exception e) {
               Litematica.LOGGER
                  .error("resortTransparency() [VBO] caught exception for layer [{}] // {}", ChunkRenderLayers.getFriendlyName(layerTranslucent), e.toString());
            }
         }
      }

      this.getProfiler().pop();
      this.profiler = null;
   }

   protected void rebuildChunk(ChunkRenderTaskSchematic task, ProfilerFiller profiler) {
      this.profiler = profiler;
      this.getProfiler().push("rebuild_chunk");
      ChunkRenderDataSchematic data = new ChunkRenderDataSchematic();
      task.getLock().lock();

      try {
         if (task.getStatus() != ChunkRenderTaskSchematic.Status.COMPILING) {
            return;
         }

         task.setChunkRenderData(data);
      } finally {
         task.getLock().unlock();
      }

      this.builderCache.clearAll();
      HashSet tileEntities = new HashSet();
      MutableBlockPos posChunk = this.position;
      LayerRange range = DataManager.getRenderLayerRange();
      BufferAllocatorCache allocators = task.getAllocatorCache();
      this.existingOverlays.clear();
      this.hasOverlay = false;
      this.getProfiler().popPush("rebuild_chunk_start");
      synchronized (this.boxes) {
         int minX = posChunk.getX();
         int minY = posChunk.getY();
         int minZ = posChunk.getZ();
         int maxX = minX + 15;
         int maxY = minY + this.world.getHeight();
         int maxZ = minZ + 15;
         if (!this.boxes.isEmpty()
            && (!this.schematicWorldView.isEmpty() || !this.clientWorldView.isEmpty())
            && range.intersectsBox(minX, minY, minZ, maxX, maxY, maxZ)) {
            schematicRenderChunksUpdated++;
            Vec3 cameraPos = task.getCameraPosSupplier().get();
            float x = (float)cameraPos.x - this.position.getX();
            float y = (float)cameraPos.y - this.position.getY();
            float z = (float)cameraPos.z - this.position.getZ();
            Set<RenderType> usedLayers = new HashSet<>();
            PoseStack matrixStack = new PoseStack();
            int bottomY = this.position.getY();
            this.getProfiler().popPush("rebuild_chunk_boxes");

            for (IntBoundingBox box : this.boxes) {
               box = range.getClampedRenderBoundingBox(box);
               if (box != null) {
                  BlockPos posFrom = new BlockPos(box.minX, box.minY, box.minZ);
                  BlockPos posTo = new BlockPos(box.maxX, box.maxY, box.maxZ);

                  for (BlockPos posMutable : MutableBlockPos.betweenClosed(posFrom, posTo)) {
                     matrixStack.pushPose();
                     matrixStack.translate(posMutable.getX() & 15, posMutable.getY() - bottomY, posMutable.getZ() & 15);
                     this.renderBlocksAndOverlay(posMutable, data, allocators, tileEntities, usedLayers, matrixStack);
                     matrixStack.popPose();
                  }
               }
            }

            this.getProfiler().popPush("rebuild_chunk_layers");

            for (RenderType layerTmp : ChunkRenderLayers.LAYERS) {
               if (usedLayers.contains(layerTmp)) {
                  data.setBlockLayerUsed(layerTmp);
               }

               if (data.isBlockLayerStarted(layerTmp)) {
                  try {
                     data.setBlockLayerUsed(layerTmp);
                     this.postRenderBlocks(layerTmp, x, y, z, data, allocators);
                  } catch (Exception e) {
                     Litematica.LOGGER
                        .error(
                           "rebuildChunk() [VBO] failed to postRenderBlocks() for layer [{}] --> {}", ChunkRenderLayers.getFriendlyName(layerTmp), e.toString()
                        );
                  }
               }
            }

            if (this.hasOverlay) {
               this.getProfiler().popPush("rebuild_chunk_overlays");

               for (OverlayRenderType type : this.existingOverlays) {
                  if (data.isOverlayTypeStarted(type)) {
                     try {
                        data.setOverlayTypeUsed(type);
                        this.postRenderOverlay(type, x, y, z, data, allocators);
                     } catch (Exception e) {
                        Litematica.LOGGER
                           .error("rebuildChunk() [VBO] failed to postRenderOverlay() for overlay type [{}] --> {}", type.getDrawMode().name(), e.toString());
                     }
                  }
               }
            }
         }
      }

      this.getProfiler().popPush("rebuild_chunk_lock");
      this.chunkRenderLock.lock();

      try {
         Set<BlockEntity> set = Sets.newHashSet(tileEntities);
         Set<BlockEntity> set1 = Sets.newHashSet(this.setBlockEntities);
         set.removeAll(this.setBlockEntities);
         set1.removeAll(tileEntities);
         this.setBlockEntities.clear();
         this.setBlockEntities.addAll(tileEntities);
         this.worldRenderer.updateBlockEntities(set1, set);
         this.builderCache.clearAll();
      } finally {
         this.chunkRenderLock.unlock();
      }

      this.getProfiler().pop();
      this.profiler = null;
      data.setTimeBuilt(this.world.getGameTime());
   }

   protected void renderBlocksAndOverlay(
      BlockPos pos,
      @Nonnull ChunkRenderDataSchematic data,
      @Nonnull BufferAllocatorCache allocators,
      Set<BlockEntity> tileEntities,
      Set<RenderType> usedLayers,
      PoseStack matrixStack
   ) {
      BlockState stateSchematic = this.schematicWorldView.getBlockState(pos);
      BlockState stateClient = this.clientWorldView.getBlockState(pos);
      boolean clientHasAir = stateClient.isAir();
      boolean schematicHasAir = stateSchematic.isAir();
      boolean missing = false;
      if (!clientHasAir || !schematicHasAir) {
         this.getProfiler().push("render_build");
         this.overlayColor = null;
         if (clientHasAir || stateSchematic != stateClient && Configs.Visuals.RENDER_COLLIDING_SCHEMATIC_BLOCKS.getBooleanValue()) {
            if (stateSchematic.hasBlockEntity()) {
               this.addBlockEntity(pos, data, tileEntities);
            }

            boolean translucent = Configs.Visuals.RENDER_BLOCKS_AS_TRANSLUCENT.getBooleanValue();
            FluidState fluidState = stateSchematic.getFluidState();
            if (!fluidState.isEmpty() && Configs.Visuals.ENABLE_SCHEMATIC_FLUIDS.getBooleanValue()) {
               this.getProfiler().popPush("render_build_fluids");
               RenderType layer = ItemBlockRenderTypes.getRenderLayer(fluidState);
               int offsetY = (pos.getY() >> 4 << 4) - this.position.getY();
               BufferBuilder bufferSchematic = this.builderCache.getBufferByLayer(layer, allocators);
               if (!data.isBlockLayerStarted(layer) || bufferSchematic == null) {
                  data.setBlockLayerStarted(layer);
                  bufferSchematic = this.preRenderBlocks(layer, allocators);
               }

               ((IBufferBuilderPatch)bufferSchematic).litematica$setOffsetY(offsetY);
               this.worldRenderer.renderFluid(this.schematicWorldView, stateSchematic, fluidState, pos, bufferSchematic);
               usedLayers.add(layer);
               ((IBufferBuilderPatch)bufferSchematic).litematica$setOffsetY(0.0F);
            }

            if (stateSchematic.getRenderShape() != RenderShape.INVISIBLE) {
               this.getProfiler().popPush("render_build_blocks");
               RenderType layer = translucent ? RenderType.translucent() : ItemBlockRenderTypes.getChunkRenderType(stateSchematic);
               BufferBuilder bufferSchematic = this.builderCache.getBufferByLayer(layer, allocators);
               if (!data.isBlockLayerStarted(layer) || bufferSchematic == null) {
                  data.setBlockLayerStarted(layer);
                  bufferSchematic = this.preRenderBlocks(layer, allocators);
               }

               if (this.worldRenderer.renderBlock(this.schematicWorldView, stateSchematic, pos, matrixStack, bufferSchematic)) {
                  usedLayers.add(layer);
               }

               if (clientHasAir) {
                  missing = true;
               }
            }
         }

         if (Configs.Visuals.ENABLE_SCHEMATIC_OVERLAY.getBooleanValue()) {
            this.getProfiler().popPush("render_build_overlays");
            OverlayType type = this.getOverlayType(stateSchematic, stateClient);
            this.overlayColor = getOverlayColor(type);
            if (this.overlayColor != null) {
               if (this.shouldCullOverlayPos(pos, stateSchematic, stateClient)) {
                  this.getProfiler().pop();
                  return;
               }

               this.renderOverlay(type, pos, stateSchematic, missing, data, allocators);
            }
         }

         this.getProfiler().pop();
      }
   }

   private boolean shouldCullOverlayPos(BlockPos posIn, BlockState stateSchematic, BlockState stateClient) {
      if (!stateSchematic.getFluidState().isEmpty() && !Configs.Visuals.ENABLE_SCHEMATIC_FLUIDS.getBooleanValue()) {
         return true;
      }

      if (Configs.Visuals.RENDER_BLOCKS_AS_TRANSLUCENT.getBooleanValue() && Configs.Visuals.RENDER_TRANSLUCENT_INNER_SIDES.getBooleanValue()) {
         return false;
      }

      if (Configs.Visuals.ENABLE_SCHEMATIC_OVERLAY_CULLING.getBooleanValue() && stateClient.is(BlockTags.AIR)) {
         int count = 0;

         for (Direction side : PositionUtils.ALL_DIRECTIONS) {
            if (DataManager.getRenderLayerRange().isPositionAtRenderEdgeOnSide(posIn, side)
               || Block.shouldRenderFace(stateSchematic, this.schematicWorldView, posIn, side, posIn.relative(side))) {
               count++;
            }
         }

         if (count == 0) {
            return true;
         }
      }

      return false;
   }

   protected void renderOverlay(
      OverlayType type,
      BlockPos pos,
      BlockState stateSchematic,
      boolean missing,
      @Nonnull ChunkRenderDataSchematic data,
      @Nonnull BufferAllocatorCache allocators
   ) {
      this.getProfiler().push("render_overlay");
      boolean useDefault = false;
      MutableBlockPos relPos = this.getChunkRelativePosition(pos);
      if (Configs.Visuals.SCHEMATIC_OVERLAY_ENABLE_SIDES.getBooleanValue()) {
         this.getProfiler().push("overlay_sides");
         OverlayRenderType overlayType = OverlayRenderType.QUAD;
         BufferBuilder bufferOverlayQuads = this.builderCache.getBufferByOverlay(overlayType, allocators);
         if (!data.isOverlayTypeStarted(overlayType) || bufferOverlayQuads == null) {
            data.setOverlayTypeStarted(overlayType);
            bufferOverlayQuads = this.preRenderOverlay(overlayType, allocators);
         }

         if (Configs.Visuals.OVERLAY_REDUCED_INNER_SIDES.getBooleanValue()) {
            this.getProfiler().popPush("overlay_sides_cull_inner_sides");
            MutableBlockPos posMutable = new MutableBlockPos();

            for (int i = 0; i < 6; i++) {
               Direction side = PositionUtils.ALL_DIRECTIONS[i];
               posMutable.set(pos.getX() + side.getStepX(), pos.getY() + side.getStepY(), pos.getZ() + side.getStepZ());
               BlockState adjStateSchematic = this.schematicWorldView.getBlockState(posMutable);
               BlockState adjStateClient = this.clientWorldView.getBlockState(posMutable);
               OverlayType typeAdj = this.getOverlayType(adjStateSchematic, adjStateClient);
               if (missing && Configs.Visuals.SCHEMATIC_OVERLAY_MODEL_SIDES.getBooleanValue()) {
                  this.getProfiler().popPush("cull_render_model_sides");
                  BakedModel bakedModel = this.worldRenderer.getModelForState(stateSchematic);
                  if (type.getRenderPriority() > typeAdj.getRenderPriority()
                     || !Block.isFaceFull(stateSchematic.getCollisionShape(this.schematicWorldView, pos), side)) {
                     this.getProfiler().popPush("cull_render_model");
                     RenderUtils.drawBlockModelQuadOverlayBatched(bakedModel, stateSchematic, relPos, side, this.overlayColor, 0.0, bufferOverlayQuads);
                  }
               } else if (type.getRenderPriority() > typeAdj.getRenderPriority()) {
                  this.getProfiler().popPush("cull_render_default");
                  RenderUtils.drawBlockBoxSideBatchedQuads(relPos, side, this.overlayColor, 0.0, bufferOverlayQuads);
               } else {
                  useDefault = true;
               }
            }
         } else if (missing && Configs.Visuals.SCHEMATIC_OVERLAY_MODEL_SIDES.getBooleanValue()) {
            this.getProfiler().popPush("render_model_sides");
            BakedModel bakedModel = this.worldRenderer.getModelForState(stateSchematic);
            if (RenderUtils.modelHasQuads(bakedModel, stateSchematic, this.rand)) {
               this.getProfiler().popPush("render_batched");
               RenderUtils.drawBlockModelQuadOverlayBatched(bakedModel, stateSchematic, relPos, this.overlayColor, 0.0, bufferOverlayQuads);
            } else {
               useDefault = true;
            }
         } else {
            useDefault = true;
         }

         if (useDefault) {
            this.getProfiler().popPush("render_batched_default");
            fi.dy.masa.malilib.render.RenderUtils.drawBlockBoundingBoxSidesBatchedQuads(relPos, this.overlayColor, 0.0, bufferOverlayQuads);
         }

         this.getProfiler().pop();
      }

      if (Configs.Visuals.SCHEMATIC_OVERLAY_ENABLE_OUTLINES.getBooleanValue()) {
         this.getProfiler().push("overlay_outlines");
         useDefault = false;
         OverlayRenderType overlayType = OverlayRenderType.OUTLINE;
         BufferBuilder bufferOverlayOutlines = this.builderCache.getBufferByOverlay(overlayType, allocators);
         if (!data.isOverlayTypeStarted(overlayType) || bufferOverlayOutlines == null) {
            data.setOverlayTypeStarted(overlayType);
            bufferOverlayOutlines = this.preRenderOverlay(overlayType, allocators);
         }

         Color4f overlayColor = new Color4f(this.overlayColor.r, this.overlayColor.g, this.overlayColor.b, 1.0F);
         this.getProfiler().popPush("cull_inner_sides");
         if (!Configs.Visuals.OVERLAY_REDUCED_INNER_SIDES.getBooleanValue()) {
            this.getProfiler().popPush("overlay_outlines_render");
            if (missing && Configs.Visuals.SCHEMATIC_OVERLAY_MODEL_OUTLINE.getBooleanValue()) {
               this.getProfiler().popPush("render_model_batched");
               BakedModel bakedModel = this.worldRenderer.getModelForState(stateSchematic);
               if (RenderUtils.modelHasQuads(bakedModel, stateSchematic, this.rand)) {
                  RenderUtils.drawBlockModelOutlinesBatched(bakedModel, stateSchematic, relPos, overlayColor, 0.0, bufferOverlayOutlines);
               } else {
                  useDefault = true;
               }
            } else {
               useDefault = true;
            }
         } else {
            OverlayType[][][] adjTypes = new OverlayType[3][3][3];
            MutableBlockPos posMutable = new MutableBlockPos();

            for (int y = 0; y <= 2; y++) {
               for (int z = 0; z <= 2; z++) {
                  for (int x = 0; x <= 2; x++) {
                     if (x == 1 && y == 1 && z == 1) {
                        adjTypes[x][y][z] = type;
                     } else {
                        posMutable.set(pos.getX() + x - 1, pos.getY() + y - 1, pos.getZ() + z - 1);
                        BlockState adjStateSchematic = this.schematicWorldView.getBlockState(posMutable);
                        BlockState adjStateClient = this.clientWorldView.getBlockState(posMutable);
                        adjTypes[x][y][z] = this.getOverlayType(adjStateSchematic, adjStateClient);
                     }
                  }
               }
            }

            if (!missing || !Configs.Visuals.SCHEMATIC_OVERLAY_MODEL_OUTLINE.getBooleanValue()) {
               this.getProfiler().popPush("overlay_outlines_render_reduced_edges");
               this.renderOverlayReducedEdges(pos, adjTypes, type, bufferOverlayOutlines);
            } else if (stateSchematic.canOcclude()) {
               useDefault = true;
            } else {
               BakedModel bakedModel = this.worldRenderer.getModelForState(stateSchematic);
               if (RenderUtils.modelHasQuads(bakedModel, stateSchematic, this.rand)) {
                  this.getProfiler().popPush("render_model_batched");
                  RenderUtils.drawBlockModelOutlinesBatched(bakedModel, stateSchematic, relPos, overlayColor, 0.0, bufferOverlayOutlines);
               } else {
                  useDefault = true;
               }
            }
         }

         if (useDefault) {
            try {
               this.getProfiler().popPush("render_batched_box");
               RenderUtils.drawBlockBoundingBoxOutlinesBatchedDebugLines(relPos, overlayColor, 0.0, bufferOverlayOutlines);
            } catch (Exception var19) {
            }
         }

         this.getProfiler().pop();
      }

      this.getProfiler().pop();
   }

   protected MutableBlockPos getChunkRelativePosition(BlockPos pos) {
      return this.chunkRelativePos.set(pos.getX() & 15, pos.getY() - this.position.getY(), pos.getZ() & 15);
   }

   protected void renderOverlayReducedEdges(BlockPos pos, OverlayType[][][] adjTypes, OverlayType typeSelf, BufferBuilder bufferOverlayOutlines) {
      OverlayType[] neighborTypes = new OverlayType[4];
      Vec3i[] neighborPositions = new Vec3i[4];
      int lines = 0;
      this.getProfiler().push("overlay_reduced_edges");

      for (Axis axis : fi.dy.masa.litematica.util.PositionUtils.AXES_ALL) {
         for (int corner = 0; corner < 4; corner++) {
            Vec3i[] offsets = fi.dy.masa.litematica.util.PositionUtils.getEdgeNeighborOffsets(axis, corner);
            int index = -1;
            boolean hasCurrent = false;

            for (int i = 0; i < 4; i++) {
               Vec3i offset = offsets[i];
               OverlayType type = adjTypes[offset.getX() + 1][offset.getY() + 1][offset.getZ() + 1];
               if (type != OverlayType.NONE && (index == -1 || type.getRenderPriority() >= neighborTypes[index - 1].getRenderPriority())) {
                  if (index < 0 || type.getRenderPriority() > neighborTypes[index - 1].getRenderPriority()) {
                     index = 0;
                  }

                  neighborPositions[index] = new Vec3i(pos.getX() + offset.getX(), pos.getY() + offset.getY(), pos.getZ() + offset.getZ());
                  neighborTypes[index] = type;
                  hasCurrent |= i == 0;
                  index++;
               }
            }

            this.getProfiler().popPush("edges_plop");
            if (index > 0 && hasCurrent) {
               Vec3i posTmp = new Vec3i(pos.getX(), pos.getY(), pos.getZ());
               int ind = -1;

               for (int i = 0; i < index; i++) {
                  Vec3i tmp = neighborPositions[i];
                  if (tmp.getX() <= posTmp.getX() && tmp.getY() <= posTmp.getY() && tmp.getZ() <= posTmp.getZ()) {
                     posTmp = tmp;
                  }
               }

               if (posTmp.getX() == pos.getX() && posTmp.getY() == pos.getY() && posTmp.getZ() == pos.getZ()) {
                  try {
                     this.getProfiler().popPush("render_batched");
                     RenderUtils.drawBlockBoxEdgeBatchedLines(this.getChunkRelativePosition(pos), axis, corner, this.overlayColor, bufferOverlayOutlines);
                  } catch (IllegalStateException err) {
                     this.getProfiler().pop();
                     return;
                  }

                  lines++;
               }
            }
         }
      }

      this.getProfiler().pop();
   }

   protected OverlayType getOverlayType(BlockState stateSchematic, BlockState stateClient) {
      if (stateSchematic == stateClient) {
         return OverlayType.NONE;
      }

      boolean clientHasAir = stateClient.isAir();
      boolean schematicHasAir = stateSchematic.isAir();
      if (schematicHasAir) {
         if (clientHasAir) {
            return OverlayType.NONE;
         } else if (this.ignoreClientWorldFluids && stateClient.liquid()) {
            return OverlayType.NONE;
         } else {
            return this.ignoreBlockRegistry.hasBlock(stateClient.getBlock()) ? OverlayType.NONE : OverlayType.EXTRA;
         }
      } else if (!clientHasAir && (!this.ignoreClientWorldFluids || !stateClient.liquid())) {
         if (stateSchematic.getBlock() == stateClient.getBlock()) {
            return OverlayType.WRONG_STATE;
         } else if (!Configs.Generic.ENABLE_DIFFERENT_BLOCKS.getBooleanValue() || !BlockUtils.isInSameGroup(stateSchematic, stateClient)) {
            return OverlayType.WRONG_BLOCK;
         } else {
            return BlockUtils.matchPropertiesOnly(stateSchematic, stateClient) ? OverlayType.DIFF_BLOCK : OverlayType.WRONG_STATE;
         }
      } else {
         return OverlayType.MISSING;
      }
   }

   @Nullable
   protected static Color4f getOverlayColor(OverlayType overlayType) {
      Color4f overlayColor = null;
      switch (overlayType) {
         case MISSING:
            if (Configs.Visuals.SCHEMATIC_OVERLAY_TYPE_MISSING.getBooleanValue()) {
               overlayColor = Configs.Colors.SCHEMATIC_OVERLAY_COLOR_MISSING.getColor();
            }
            break;
         case EXTRA:
            if (Configs.Visuals.SCHEMATIC_OVERLAY_TYPE_EXTRA.getBooleanValue()) {
               overlayColor = Configs.Colors.SCHEMATIC_OVERLAY_COLOR_EXTRA.getColor();
            }
            break;
         case WRONG_BLOCK:
            if (Configs.Visuals.SCHEMATIC_OVERLAY_TYPE_WRONG_BLOCK.getBooleanValue()) {
               overlayColor = Configs.Colors.SCHEMATIC_OVERLAY_COLOR_WRONG_BLOCK.getColor();
            }
            break;
         case WRONG_STATE:
            if (Configs.Visuals.SCHEMATIC_OVERLAY_TYPE_WRONG_STATE.getBooleanValue()) {
               overlayColor = Configs.Colors.SCHEMATIC_OVERLAY_COLOR_WRONG_STATE.getColor();
            }
            break;
         case DIFF_BLOCK:
            if (Configs.Visuals.SCHEMATIC_OVERLAY_TYPE_DIFF_BLOCK.getBooleanValue()) {
               overlayColor = Configs.Colors.SCHEMATIC_OVERLAY_COLOR_DIFF_BLOCK.getColor();
            }
      }

      return overlayColor;
   }

   private void addBlockEntity(BlockPos pos, ChunkRenderDataSchematic chunkRenderData, Set<BlockEntity> blockEntities) {
      BlockEntity te = this.schematicWorldView.getBlockEntity(pos, EntityCreationType.CHECK);
      if (te != null) {
         BlockEntityRenderer<BlockEntity> tesr = Minecraft.getInstance().getBlockEntityRenderDispatcher().getRenderer(te);
         if (tesr != null) {
            chunkRenderData.addBlockEntity(te);
            if (tesr.shouldRenderOffScreen(te)) {
               blockEntities.add(te);
            }
         }
      }
   }

   private BufferBuilder preRenderBlocks(RenderType layer, @Nonnull BufferAllocatorCache allocators) {
      return this.builderCache.getBufferByLayer(layer, allocators);
   }

   private BufferBuilder preRenderOverlay(OverlayRenderType type, @Nonnull BufferAllocatorCache allocators) {
      this.existingOverlays.add(type);
      this.hasOverlay = true;
      return this.builderCache.getBufferByOverlay(type, allocators);
   }

   protected void uploadBuiltBuffer(@Nonnull MeshData builtBuffer, @Nonnull VertexBuffer vertexBuffer) {
      if (vertexBuffer.isInvalid()) {
         builtBuffer.close();
      } else {
         vertexBuffer.bind();
         vertexBuffer.upload(builtBuffer);
         VertexBuffer.unbind();
      }
   }

   private void postRenderBlocks(
      RenderType layer, float x, float y, float z, @Nonnull ChunkRenderDataSchematic chunkRenderData, @Nonnull BufferAllocatorCache allocators
   ) throws RuntimeException {
      if (!chunkRenderData.isBlockLayerEmpty(layer)) {
         if (chunkRenderData.getBuiltBufferCache().hasBuiltBufferByLayer(layer)) {
            chunkRenderData.getBuiltBufferCache().getBuiltBufferByLayer(layer).close();
         }

         if (!this.builderCache.hasBufferByLayer(layer)) {
            chunkRenderData.setBlockLayerUnused(layer);
            return;
         }

         BufferBuilder builder = this.builderCache.getBufferByLayer(layer, allocators);
         MeshData built = builder.build();
         if (built == null) {
            chunkRenderData.setBlockLayerUnused(layer);
            return;
         }

         chunkRenderData.getBuiltBufferCache().storeBuiltBufferByLayer(layer, built);
         if (layer == RenderType.translucent() && Configs.Visuals.RENDER_ENABLE_TRANSLUCENT_RESORTING.getBooleanValue()) {
            try {
               this.resortRenderBlocks(layer, x, y, z, chunkRenderData, allocators);
            } catch (Exception e) {
               throw new RuntimeException(e.toString());
            }
         }
      }
   }

   private void postRenderOverlay(
      OverlayRenderType type, float x, float y, float z, @Nonnull ChunkRenderDataSchematic chunkRenderData, @Nonnull BufferAllocatorCache allocators
   ) throws RuntimeException {
      if (!chunkRenderData.isOverlayTypeEmpty(type)) {
         if (chunkRenderData.getBuiltBufferCache().hasBuiltBufferByType(type)) {
            chunkRenderData.getBuiltBufferCache().getBuiltBufferByType(type).close();
         }

         if (!this.builderCache.hasBufferByOverlay(type)) {
            chunkRenderData.setOverlayTypeUnused(type);
            return;
         }

         BufferBuilder builder = this.builderCache.getBufferByOverlay(type, allocators);
         MeshData built = builder.build();
         if (built == null) {
            chunkRenderData.setOverlayTypeUnused(type);
            return;
         }

         chunkRenderData.getBuiltBufferCache().storeBuiltBufferByType(type, built);
      }
   }

   protected VertexSorting createVertexSorter(float x, float y, float z) {
      return VertexSorting.byDistance(x, y, z);
   }

   protected VertexSorting createVertexSorter(Vec3 pos) {
      return VertexSorting.byDistance((float)pos.x(), (float)pos.y(), (float)pos.z());
   }

   protected VertexSorting createVertexSorter(Vec3 pos, BlockPos origin) {
      return VertexSorting.byDistance((float)(pos.x - origin.getX()), (float)(pos.y - origin.getY()), (float)(pos.z - origin.getZ()));
   }

   protected VertexSorting createVertexSorter(Camera camera) {
      Vec3 vec3d = camera.getPosition();
      return this.createVertexSorter(vec3d, this.getOrigin());
   }

   protected void uploadSortingState(@Nonnull Result result, @Nonnull VertexBuffer vertexBuffer) {
      if (vertexBuffer.isInvalid()) {
         result.close();
      } else {
         vertexBuffer.bind();
         vertexBuffer.uploadIndexBuffer(result);
         VertexBuffer.unbind();
      }
   }

   private void resortRenderBlocks(
      RenderType layer, float x, float y, float z, @Nonnull ChunkRenderDataSchematic chunkRenderData, @Nonnull BufferAllocatorCache allocators
   ) throws InterruptedException {
      if (!chunkRenderData.isBlockLayerEmpty(layer)) {
         ByteBufferBuilder allocator = allocators.getBufferByLayer(layer);
         if (allocator == null) {
            chunkRenderData.setBlockLayerUnused(layer);
            return;
         }

         if (!chunkRenderData.getBuiltBufferCache().hasBuiltBufferByLayer(layer)) {
            chunkRenderData.setBlockLayerUnused(layer);
            return;
         }

         MeshData built = chunkRenderData.getBuiltBufferCache().getBuiltBufferByLayer(layer);
         if (built == null) {
            chunkRenderData.setBlockLayerUnused(layer);
            return;
         }

         if (layer == RenderType.translucent() && Configs.Visuals.RENDER_ENABLE_TRANSLUCENT_RESORTING.getBooleanValue()) {
            VertexSorting sorter = VertexSorting.byDistance(x, y, z);
            SortState sortingData;
            if (!chunkRenderData.hasTransparentSortingData()) {
               sortingData = built.sortQuads(allocator, sorter);
               if (sortingData == null) {
                  throw new InterruptedException("Sort State failure");
               }

               chunkRenderData.setTransparentSortingData(sortingData);
            } else {
               sortingData = chunkRenderData.getTransparentSortingData();
            }

            if (sortingData == null) {
               throw new InterruptedException("Sorting Data failure");
            }
         }
      }
   }

   private void resortRenderOverlay(
      OverlayRenderType type, float x, float y, float z, @Nonnull ChunkRenderDataSchematic chunkRenderData, @Nonnull BufferAllocatorCache allocators
   ) throws InterruptedException {
      if (!chunkRenderData.isOverlayTypeEmpty(type)) {
         ByteBufferBuilder allocator = allocators.getBufferByOverlay(type);
         if (allocator == null) {
            chunkRenderData.setOverlayTypeUnused(type);
            return;
         }

         if (!chunkRenderData.getBuiltBufferCache().hasBuiltBufferByType(type)) {
            chunkRenderData.setOverlayTypeUnused(type);
            return;
         }

         MeshData built = chunkRenderData.getBuiltBufferCache().getBuiltBufferByType(type);
         if (built == null) {
            chunkRenderData.setOverlayTypeUnused(type);
            return;
         }
      }
   }

   protected ChunkRenderTaskSchematic makeCompileTaskChunkSchematic(Supplier<Vec3> cameraPosSupplier) {
      this.chunkRenderLock.lock();

      ChunkRenderTaskSchematic generator;
      try {
         this.finishCompileTask();
         this.rebuildWorldView();
         this.compileTask = new ChunkRenderTaskSchematic(this, ChunkRenderTaskSchematic.Type.REBUILD_CHUNK, cameraPosSupplier, this.getDistanceSq());
         generator = this.compileTask;
      } finally {
         this.chunkRenderLock.unlock();
      }

      return generator;
   }

   @Nullable
   protected ChunkRenderTaskSchematic makeCompileTaskTransparencySchematic(Supplier<Vec3> cameraPosSupplier) {
      this.chunkRenderLock.lock();

      try {
         if (this.compileTask == null || this.compileTask.getStatus() != ChunkRenderTaskSchematic.Status.PENDING) {
            if (this.compileTask != null && this.compileTask.getStatus() != ChunkRenderTaskSchematic.Status.DONE) {
               this.compileTask.finish();
            }

            this.compileTask = new ChunkRenderTaskSchematic(this, ChunkRenderTaskSchematic.Type.RESORT_TRANSPARENCY, cameraPosSupplier, this.getDistanceSq());
            this.compileTask.setChunkRenderData(this.chunkRenderData);
            return this.compileTask;
         }
      } finally {
         this.chunkRenderLock.unlock();
      }

      return null;
   }

   protected void finishCompileTask() {
      this.chunkRenderLock.lock();

      try {
         if (this.compileTask != null && this.compileTask.getStatus() != ChunkRenderTaskSchematic.Status.DONE) {
            this.compileTask.finish();
            this.compileTask = null;
         }
      } finally {
         this.chunkRenderLock.unlock();
      }
   }

   protected ReentrantLock getLockCompileTask() {
      return this.chunkRenderLock;
   }

   protected void clear() {
      try {
         this.finishCompileTask();
      } finally {
         if (this.chunkRenderData != null && !this.chunkRenderData.equals(ChunkRenderDataSchematic.EMPTY)) {
            this.chunkRenderData.clearAll();
         }

         this.builderCache.clearAll();
         this.chunkRenderData = ChunkRenderDataSchematic.EMPTY;
         this.existingOverlays.clear();
         this.hasOverlay = false;
      }
   }

   protected void setNeedsUpdate(boolean immediate) {
      if (this.needsUpdate) {
         immediate |= this.needsImmediateUpdate;
      }

      this.needsUpdate = true;
      this.needsImmediateUpdate = immediate;
   }

   protected void clearNeedsUpdate() {
      this.needsUpdate = false;
      this.needsImmediateUpdate = false;
   }

   protected boolean needsUpdate() {
      return this.needsUpdate;
   }

   protected boolean needsImmediateUpdate() {
      return this.needsUpdate && this.needsImmediateUpdate;
   }

   private void rebuildWorldView() {
      synchronized (this.boxes) {
         this.ignoreClientWorldFluids = Configs.Visuals.IGNORE_EXISTING_FLUIDS.getBooleanValue();
         this.ignoreBlockRegistry = new IgnoreBlockRegistry();
         ClientLevel worldClient = Minecraft.getInstance().level;
         assert worldClient != null;
         this.schematicWorldView = new ChunkCacheSchematic(this.world, worldClient, this.position, 2);
         this.clientWorldView = new ChunkCacheSchematic(worldClient, worldClient, this.position, 2);
         this.boxes.clear();
         int chunkX = this.position.getX() / 16;
         int chunkZ = this.position.getZ() / 16;

         for (SchematicPlacementManager.PlacementPart part : DataManager.getSchematicPlacementManager().getPlacementPartsInChunk(chunkX, chunkZ)) {
            this.boxes.add(part.bb);
         }
      }
   }

   @Override
   public void close() throws Exception {
      this.deleteGlResources();
   }
}
