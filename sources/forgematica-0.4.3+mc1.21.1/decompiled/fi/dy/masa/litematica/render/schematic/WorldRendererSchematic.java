package fi.dy.masa.litematica.render.schematic;

import com.mojang.blaze3d.shaders.Uniform;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexBuffer;
import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.config.Hotkeys;
import fi.dy.masa.litematica.data.DataManager;
import fi.dy.masa.litematica.mixin.entity.IMixinEntity;
import fi.dy.masa.litematica.render.schematic.blocks.FallbackBlocks;
import fi.dy.masa.litematica.util.IEntityInvoker;
import fi.dy.masa.litematica.world.ChunkSchematic;
import fi.dy.masa.litematica.world.WorldSchematic;
import fi.dy.masa.malilib.util.EntityUtils;
import fi.dy.masa.malilib.util.LayerRange;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.CrashReport;
import net.minecraft.CrashReportCategory;
import net.minecraft.ReportedException;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.ShaderInstance;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderDispatcher;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.profiling.ProfilerFiller;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.animal.Cod;
import net.minecraft.world.entity.animal.Salmon;
import net.minecraft.world.entity.animal.TropicalFish;
import net.minecraft.world.entity.animal.WaterAnimal;
import net.minecraft.world.entity.animal.frog.Tadpole;
import net.minecraft.world.entity.animal.horse.AbstractHorse;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ChunkPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.RenderShape;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;

public class WorldRendererSchematic {
   private final Minecraft mc;
   private final EntityRenderDispatcher entityRenderDispatcher;
   private final BlockEntityRenderDispatcher blockEntityRenderDispatcher;
   private final BlockRenderDispatcher blockRenderManager;
   private final BlockModelRendererSchematic blockModelRenderer;
   private final Set<BlockEntity> blockEntities = new HashSet<>();
   private final List<ChunkRendererSchematicVbo> renderInfos = new ArrayList<>(1024);
   private Set<ChunkRendererSchematicVbo> chunksToUpdate = new LinkedHashSet<>();
   private WorldSchematic world;
   private ChunkRenderDispatcherSchematic chunkRendererDispatcher;
   private double lastCameraChunkUpdateX = Double.MIN_VALUE;
   private double lastCameraChunkUpdateY = Double.MIN_VALUE;
   private double lastCameraChunkUpdateZ = Double.MIN_VALUE;
   private double lastCameraX = Double.MIN_VALUE;
   private double lastCameraY = Double.MIN_VALUE;
   private double lastCameraZ = Double.MIN_VALUE;
   private float lastCameraPitch = Float.MIN_VALUE;
   private float lastCameraYaw = Float.MIN_VALUE;
   private ChunkRenderDispatcherLitematica renderDispatcher;
   private final IChunkRendererFactory renderChunkFactory;
   private ProfilerFiller profiler;
   private int renderDistanceChunks = -1;
   private int renderEntitiesStartupCounter = 2;
   private int countEntitiesTotal;
   private int countEntitiesRendered;
   private int countEntitiesHidden;
   private double lastTranslucentSortX;
   private double lastTranslucentSortY;
   private double lastTranslucentSortZ;
   private boolean displayListEntitiesDirty = true;

   public WorldRendererSchematic(Minecraft mc) {
      this.mc = mc;
      this.renderChunkFactory = ChunkRendererSchematicVbo::new;
      this.blockRenderManager = Minecraft.getInstance().getBlockRenderer();
      this.entityRenderDispatcher = mc.getEntityRenderDispatcher();
      this.blockEntityRenderDispatcher = mc.getBlockEntityRenderDispatcher();
      this.blockModelRenderer = new BlockModelRendererSchematic(mc.getBlockColors());
      this.blockModelRenderer.setBakedManager(mc.getModelManager());
      this.profiler = null;
   }

   public void markNeedsUpdate() {
      this.displayListEntitiesDirty = true;
   }

   public boolean hasWorld() {
      return this.world != null;
   }

   public String getDebugInfoRenders() {
      int rcTotal = this.chunkRendererDispatcher != null ? this.chunkRendererDispatcher.getRendererCount() : 0;
      int rcRendered = this.chunkRendererDispatcher != null ? this.getRenderedChunks() : 0;
      return String.format(
         "C: %d/%d %sD: %d, L: %d, %s",
         rcRendered,
         rcTotal,
         this.mc.smartCull ? "(s) " : "",
         this.renderDistanceChunks,
         0,
         this.renderDispatcher == null ? "null" : this.renderDispatcher.getDebugInfo()
      );
   }

   public String getDebugInfoEntities() {
      return "E: " + this.countEntitiesRendered + "/" + this.countEntitiesTotal + ", B: " + this.countEntitiesHidden;
   }

   protected int getRenderedChunks() {
      int count = 0;

      for (ChunkRendererSchematicVbo chunkRenderer : this.renderInfos) {
         ChunkRenderDataSchematic data = chunkRenderer.chunkRenderData;
         if (data != ChunkRenderDataSchematic.EMPTY && !data.isEmpty()) {
            count++;
         }
      }

      return count;
   }

   protected ProfilerFiller getProfiler() {
      if (this.profiler != null) {
         return this.profiler;
      }

      if (this.world == null && this.mc != null) {
         this.profiler = this.mc.getProfiler();
      }

      this.profiler = this.world.getProfiler();
      return this.profiler;
   }

   protected BlockModelRendererSchematic getBlockModelRenderer() {
      return this.blockModelRenderer;
   }

   protected EntityRenderDispatcher getEntityRenderer() {
      return this.entityRenderDispatcher;
   }

   protected BlockEntityRenderDispatcher getBlockEntityRenderer() {
      return this.blockEntityRenderDispatcher;
   }

   private <T extends Comparable<T>> BlockState getFallbackState(BlockState origState) {
      Collection<Property<?>> props = origState.getProperties();
      Block block = origState.getBlock();
      if (FallbackBlocks.BLOCK_TO_ID.containsKey(block)) {
         ResourceLocation id = FallbackBlocks.BLOCK_TO_ID.get(block);
         Litematica.LOGGER
            .warn(
               "getFallbackState: Invalid Block State/Block Model for block [{}]; but we found a matching Litematica fallback block state that you can use.  Perhaps you have the Fusion mod installed?",
               origState.getBlock().getName().getString()
            );
         BlockState newState = (BlockState)FallbackBlocks.ID_TO_STATE_MANAGER.get(id).any();

         for (Property<?> entry : props) {
            Property<T> p = (Property<T>)entry;
            if (newState.hasProperty(p)) {
               T value = (T)origState.getValue(p);
               if (!newState.getValue(p).equals(value)) {
                  newState = (BlockState)newState.setValue(p, value);
               }
            }
         }

         Litematica.debugLog("Fallback Block State -- OLD: [{}] --> NEW: [{}]", origState.toString(), newState.toString());
         return newState;
      } else {
         return origState;
      }
   }

   public void setWorldAndLoadRenderers(@Nullable WorldSchematic worldSchematic) {
      this.lastCameraChunkUpdateX = Double.MIN_VALUE;
      this.lastCameraChunkUpdateY = Double.MIN_VALUE;
      this.lastCameraChunkUpdateZ = Double.MIN_VALUE;
      this.world = worldSchematic;
      if (worldSchematic != null) {
         this.loadRenderers(null);
      } else {
         this.chunksToUpdate.forEach(ChunkRendererSchematicVbo::deleteGlResources);
         this.chunksToUpdate.clear();
         this.renderInfos.forEach(ChunkRendererSchematicVbo::deleteGlResources);
         this.renderInfos.clear();
         if (this.chunkRendererDispatcher != null) {
            this.chunkRendererDispatcher.delete();
            this.chunkRendererDispatcher = null;
         }

         if (this.renderDispatcher != null) {
            this.renderDispatcher.stopWorkerThreads();
         }

         this.renderDispatcher = null;
         this.profiler = null;
         synchronized (this.blockEntities) {
            this.blockEntities.clear();
         }
      }
   }

   public void loadRenderers(ProfilerFiller profiler) {
      if (this.hasWorld()) {
         if (this.profiler == null) {
            if (profiler == null) {
               profiler = this.getProfiler();
            } else {
               this.profiler = profiler;
            }
         }

         profiler.push("load_renderers");
         if (this.renderDispatcher == null) {
            this.renderDispatcher = new ChunkRenderDispatcherLitematica(profiler);
         }

         this.displayListEntitiesDirty = true;
         this.renderDistanceChunks = (Integer)this.mc.options.renderDistance().get() + 2;
         if (this.chunkRendererDispatcher != null) {
            this.chunkRendererDispatcher.delete();
         }

         this.stopChunkUpdates();
         synchronized (this.blockEntities) {
            this.blockEntities.clear();
         }

         this.chunkRendererDispatcher = new ChunkRenderDispatcherSchematic(this.world, this.renderDistanceChunks, this, this.renderChunkFactory);
         this.renderEntitiesStartupCounter = 2;
         profiler.pop();
      }
   }

   protected void stopChunkUpdates() {
      if (!this.chunksToUpdate.isEmpty()) {
         this.chunksToUpdate.forEach(ChunkRendererSchematicVbo::deleteGlResources);
      }

      this.chunksToUpdate.clear();
      this.renderDispatcher.stopChunkUpdates(this.getProfiler());
      this.profiler = null;
   }

   public void setupTerrain(Camera camera, Frustum frustum, int frameCount, boolean playerSpectator, ProfilerFiller profiler) {
      this.profiler = profiler;
      profiler.push("setup_terrain");
      if (this.chunkRendererDispatcher == null || (Integer)this.mc.options.renderDistance().get() + 2 != this.renderDistanceChunks) {
         this.loadRenderers(profiler);
      }

      Entity entity = EntityUtils.getCameraEntity();
      if (entity == null) {
         entity = this.mc.player;
      }

      profiler.popPush("camera");
      double entityX = entity.getX();
      double entityY = entity.getY();
      double entityZ = entity.getZ();
      double diffX = entityX - this.lastCameraChunkUpdateX;
      double diffY = entityY - this.lastCameraChunkUpdateY;
      double diffZ = entityZ - this.lastCameraChunkUpdateZ;
      if (diffX * diffX + diffY * diffY + diffZ * diffZ > 256.0) {
         this.lastCameraChunkUpdateX = entityX;
         this.lastCameraChunkUpdateY = entityY;
         this.lastCameraChunkUpdateZ = entityZ;
         this.chunkRendererDispatcher.removeOutOfRangeRenderers();
      }

      profiler.popPush("renderlist_camera");
      Vec3 cameraPos = camera.getPosition();
      double cameraX = cameraPos.x;
      double cameraY = cameraPos.y;
      double cameraZ = cameraPos.z;
      this.renderDispatcher.setCameraPosition(cameraPos);
      profiler.popPush("culling");
      BlockPos viewPos = BlockPos.containing(cameraX, cameraY + entity.getEyeHeight(), cameraZ);
      int centerChunkX = viewPos.getX() >> 4;
      int centerChunkZ = viewPos.getZ() >> 4;
      int renderDistance = (Integer)this.mc.options.renderDistance().get() + 2;
      ChunkPos viewChunk = new ChunkPos(viewPos);
      this.displayListEntitiesDirty = this.displayListEntitiesDirty
         || !this.chunksToUpdate.isEmpty()
         || entityX != this.lastCameraX
         || entityY != this.lastCameraY
         || entityZ != this.lastCameraZ
         || entity.getXRot() != this.lastCameraPitch
         || entity.getYRot() != this.lastCameraYaw;
      this.lastCameraX = cameraX;
      this.lastCameraY = cameraY;
      this.lastCameraZ = cameraZ;
      this.lastCameraPitch = camera.getXRot();
      this.lastCameraYaw = camera.getYRot();
      profiler.popPush("update");
      if (this.displayListEntitiesDirty) {
         this.displayListEntitiesDirty = false;
         this.renderInfos.clear();
         profiler.push("update_sort");
         List<ChunkPos> positions = DataManager.getSchematicPlacementManager().getAndUpdateVisibleChunks(viewChunk);
         profiler.popPush("update_iteration");

         for (ChunkPos chunkPos : positions) {
            int cx = chunkPos.x;
            int cz = chunkPos.z;
            if (Math.abs(cx - centerChunkX) <= renderDistance
               && Math.abs(cz - centerChunkZ) <= renderDistance
               && this.world.getChunkProvider().hasChunk(cx, cz)) {
               ChunkRendererSchematicVbo chunkRenderer = this.chunkRendererDispatcher.getChunkRenderer(cx, cz);
               if (chunkRenderer != null && frustum.isVisible(chunkRenderer.getBoundingBox())) {
                  if (chunkRenderer.needsUpdate() && chunkPos.equals(viewChunk)) {
                     chunkRenderer.setNeedsUpdate(true);
                  }

                  this.renderInfos.add(chunkRenderer);
               }
            }
         }

         profiler.pop();
      }

      profiler.popPush("rebuild_near");
      Set<ChunkRendererSchematicVbo> set = this.chunksToUpdate;
      this.chunksToUpdate = new LinkedHashSet<>();

      for (ChunkRendererSchematicVbo chunkRendererTmp : this.renderInfos) {
         if (chunkRendererTmp.needsUpdate() || set.contains(chunkRendererTmp)) {
            this.displayListEntitiesDirty = true;
            BlockPos pos = chunkRendererTmp.getOrigin().offset(8, 8, 8);
            boolean isNear = pos.distSqr(viewPos) < 1024.0;
            if (!chunkRendererTmp.needsImmediateUpdate() && !isNear) {
               this.chunksToUpdate.add(chunkRendererTmp);
            } else {
               profiler.push("update_now");
               this.profiler = profiler;
               this.renderDispatcher.updateChunkNow(chunkRendererTmp, profiler);
               chunkRendererTmp.clearNeedsUpdate();
               profiler.pop();
            }
         }
      }

      this.chunksToUpdate.addAll(set);
      profiler.pop();
   }

   public void updateChunks(long finishTimeNano, ProfilerFiller profiler) {
      this.profiler = profiler;
      profiler.push("run_chunk_uploads");
      this.displayListEntitiesDirty = this.displayListEntitiesDirty | this.renderDispatcher.runChunkUploads(finishTimeNano, profiler);
      if (this.profiler == null) {
         this.profiler = profiler;
      }

      profiler.popPush("check_update");
      if (!this.chunksToUpdate.isEmpty()) {
         Iterator<ChunkRendererSchematicVbo> iterator = this.chunksToUpdate.iterator();

         for (int index = 0; iterator.hasNext(); index++) {
            ChunkRendererSchematicVbo renderChunk = iterator.next();
            boolean flag;
            if (renderChunk.needsImmediateUpdate()) {
               flag = this.renderDispatcher.updateChunkNow(renderChunk, profiler);
            } else {
               flag = this.renderDispatcher.updateChunkLater(renderChunk, profiler);
            }

            if (!flag) {
               break;
            }

            renderChunk.clearNeedsUpdate();
            iterator.remove();
            long i = finishTimeNano - System.nanoTime();
            if (i < 0L) {
               break;
            }
         }
      }

      profiler.pop();
   }

   public int renderBlockLayer(RenderType renderLayer, Matrix4f matrices, Camera camera, Matrix4f projMatrix, ProfilerFiller profiler, ShaderInstance shader) {
      this.profiler = profiler;
      RenderSystem.assertOnRenderThread();
      if (renderLayer.toString().contains("RenderType")) {
         profiler.push("layer_multi_phase");
      } else {
         profiler.push("layer_" + ChunkRenderLayers.getFriendlyName(renderLayer));
      }

      boolean isTranslucent = renderLayer == RenderType.translucent();
      renderLayer.setupRenderState();
      Vec3 cameraPos = camera.getPosition();
      double x = cameraPos.x;
      double y = cameraPos.y;
      double z = cameraPos.z;
      if (isTranslucent) {
         profiler.push("translucent_sort");
         this.profiler = profiler;
         double diffX = x - this.lastTranslucentSortX;
         double diffY = y - this.lastTranslucentSortY;
         double diffZ = z - this.lastTranslucentSortZ;
         if (diffX * diffX + diffY * diffY + diffZ * diffZ > 1.0) {
            this.lastTranslucentSortX = x;
            this.lastTranslucentSortY = y;
            this.lastTranslucentSortZ = z;
            int h = 0;

            for (ChunkRendererSchematicVbo chunkRenderer : this.renderInfos) {
               if ((
                     chunkRenderer.getChunkRenderData().isBlockLayerStarted(renderLayer)
                        || chunkRenderer.getChunkRenderData() != ChunkRenderDataSchematic.EMPTY && chunkRenderer.hasOverlay()
                  )
                  && h++ < 15) {
                  this.renderDispatcher.updateTransparencyLater(chunkRenderer, profiler);
               }
            }
         }

         profiler.pop();
      }

      profiler.popPush("layer_setup");
      boolean reverse = isTranslucent;
      int startIndex = reverse ? this.renderInfos.size() - 1 : 0;
      int stopIndex = reverse ? -1 : this.renderInfos.size();
      int increment = reverse ? -1 : 1;
      int count = 0;
      BufferUploader.reset();
      boolean renderAsTranslucent = Configs.Visuals.RENDER_BLOCKS_AS_TRANSLUCENT.getBooleanValue();
      if (renderAsTranslucent) {
         float alpha = (float)Configs.Visuals.GHOST_BLOCK_ALPHA.getDoubleValue();
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, alpha);
      }

      profiler.popPush("layer_uniforms");
      initShader(shader, matrices, projMatrix);
      RenderSystem.setupShaderLights(shader);
      shader.apply();
      Uniform chunkOffsetUniform = shader.CHUNK_OFFSET;
      boolean startedDrawing = false;
      profiler.popPush("layer_iteration");
      this.profiler = profiler;

      for (int i = startIndex; i != stopIndex; i += increment) {
         ChunkRendererSchematicVbo renderer = this.renderInfos.get(i);
         if (!renderer.getChunkRenderData().isBlockLayerEmpty(renderLayer)) {
            BlockPos chunkOrigin = renderer.getOrigin();
            VertexBuffer buffer = renderer.getBlocksVertexBufferByLayer(renderLayer);
            if (buffer != null && !buffer.isInvalid() && renderer.getChunkRenderData().getBuiltBufferCache().hasBuiltBufferByLayer(renderLayer)) {
               if (chunkOffsetUniform != null) {
                  chunkOffsetUniform.set((float)(chunkOrigin.getX() - x), (float)(chunkOrigin.getY() - y), (float)(chunkOrigin.getZ() - z));
                  chunkOffsetUniform.upload();
               }

               buffer.bind();
               buffer.draw();
               VertexBuffer.unbind();
               startedDrawing = true;
               count++;
            }
         }
      }

      profiler.popPush("layer_cleanup");
      if (renderAsTranslucent) {
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      }

      if (chunkOffsetUniform != null) {
         chunkOffsetUniform.set(0.0F, 0.0F, 0.0F);
      }

      shader.clear();
      if (startedDrawing) {
         renderLayer.format().clearBufferState();
      }

      VertexBuffer.unbind();
      renderLayer.clearRenderState();
      profiler.pop();
      return count;
   }

   public void renderBlockOverlays(Matrix4f viewMatrix, Camera camera, Matrix4f projMatrix, ProfilerFiller profiler) {
      this.profiler = profiler;
      this.renderBlockOverlay(OverlayRenderType.OUTLINE, viewMatrix, camera, projMatrix, profiler);
      this.renderBlockOverlay(OverlayRenderType.QUAD, viewMatrix, camera, projMatrix, profiler);
   }

   protected static void initShader(ShaderInstance shader, Matrix4f matrix4f, Matrix4f projMatrix) {
      for (int i = 0; i < 12; i++) {
         shader.setSampler("Sampler" + i, RenderSystem.getShaderTexture(i));
      }

      if (shader.MODEL_VIEW_MATRIX != null) {
         shader.MODEL_VIEW_MATRIX.set(matrix4f);
      }

      if (shader.PROJECTION_MATRIX != null) {
         shader.PROJECTION_MATRIX.set(projMatrix);
      }

      if (shader.COLOR_MODULATOR != null) {
         shader.COLOR_MODULATOR.set(RenderSystem.getShaderColor());
      }

      if (shader.FOG_START != null) {
         shader.FOG_START.set(RenderSystem.getShaderFogStart());
      }

      if (shader.FOG_END != null) {
         shader.FOG_END.set(RenderSystem.getShaderFogEnd());
      }

      if (shader.FOG_COLOR != null) {
         shader.FOG_COLOR.set(RenderSystem.getShaderFogColor());
      }

      if (shader.TEXTURE_MATRIX != null) {
         shader.TEXTURE_MATRIX.set(RenderSystem.getTextureMatrix());
      }

      if (shader.GAME_TIME != null) {
         shader.GAME_TIME.set(RenderSystem.getShaderGameTime());
      }
   }

   protected void renderBlockOverlay(OverlayRenderType type, Matrix4f viewMatrix, Camera camera, Matrix4f projMatrix, ProfilerFiller profiler) {
      profiler.push("overlay_" + type.name());
      this.profiler = profiler;
      RenderType renderLayer = RenderType.translucent();
      renderLayer.setupRenderState();
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      Vec3 cameraPos = camera.getPosition();
      double x = cameraPos.x;
      double y = cameraPos.y;
      double z = cameraPos.z;
      boolean renderThrough = Configs.Visuals.SCHEMATIC_OVERLAY_RENDER_THROUGH.getBooleanValue()
         || Hotkeys.RENDER_OVERLAY_THROUGH_BLOCKS.getKeybind().isKeybindHeld();
      if (renderThrough) {
         RenderSystem.disableDepthTest();
      } else {
         RenderSystem.enableDepthTest();
      }

      ShaderInstance originalShader = RenderSystem.getShader();
      RenderSystem.setShader(GameRenderer::getPositionColorShader);
      ShaderInstance shader = RenderSystem.getShader();
      BufferUploader.reset();
      Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
      profiler.popPush("overlay_iterate");
      this.profiler = profiler;

      for (int i = this.renderInfos.size() - 1; i >= 0; i--) {
         ChunkRendererSchematicVbo renderer = this.renderInfos.get(i);
         if (renderer.getChunkRenderData() != ChunkRenderDataSchematic.EMPTY && renderer.hasOverlay()) {
            ChunkRenderDataSchematic compiledChunk = renderer.getChunkRenderData();
            if (!compiledChunk.isOverlayTypeEmpty(type)) {
               VertexBuffer buffer = renderer.getOverlayVertexBuffer(type);
               BlockPos chunkOrigin = renderer.getOrigin();
               if (buffer != null && !buffer.isInvalid() && renderer.getChunkRenderData().getBuiltBufferCache().hasBuiltBufferByType(type)) {
                  matrix4fStack.pushMatrix();
                  matrix4fStack.translate((float)(chunkOrigin.getX() - x), (float)(chunkOrigin.getY() - y), (float)(chunkOrigin.getZ() - z));
                  buffer.bind();
                  buffer.drawWithShader(matrix4fStack, RenderSystem.getProjectionMatrix(), shader);
                  VertexBuffer.unbind();
                  matrix4fStack.popMatrix();
               }
            }
         }
      }

      renderLayer.clearRenderState();
      RenderSystem.setShader(() -> originalShader);
      RenderSystem.disableBlend();
      profiler.pop();
   }

   public boolean renderBlock(BlockAndTintGetter world, BlockState state, BlockPos pos, PoseStack matrices, BufferBuilder bufferBuilderIn) {
      try {
         RenderShape renderType = state.getRenderShape();
         if (renderType == RenderShape.INVISIBLE) {
            return false;
         }

         this.getProfiler().push("render_block");
         BlockModelRendererSchematic.enableCache();
         boolean result = renderType == RenderShape.MODEL
            && this.blockModelRenderer.renderModel(world, this.getModelForState(state), state, pos, matrices, bufferBuilderIn, state.getSeed(pos));
         BlockModelRendererSchematic.disableCache();
         this.getProfiler().pop();
         return result;
      } catch (Throwable throwable) {
         CrashReport crashreport = CrashReport.forThrowable(throwable, "Tesselating block in world");
         CrashReportCategory crashreportcategory = crashreport.addCategory("Block being tesselated");
         CrashReportCategory.populateBlockDetails(crashreportcategory, world, pos, state);
         throw new ReportedException(crashreport);
      }
   }

   public void renderFluid(BlockAndTintGetter world, BlockState blockState, FluidState fluidState, BlockPos pos, BufferBuilder bufferBuilderIn) {
      this.getProfiler().push("render_fluid");

      try {
         this.blockRenderManager.renderLiquid(pos, world, bufferBuilderIn, blockState, fluidState);
      } catch (Exception var7) {
      }

      this.getProfiler().pop();
   }

   public BakedModel getModelForState(BlockState state) {
      return state.getRenderShape() == RenderShape.ENTITYBLOCK_ANIMATED
         ? this.blockRenderManager.getBlockModelShaper().getModelManager().getMissingModel()
         : this.blockRenderManager.getBlockModelShaper().getBlockModel(state);
   }

   public void renderEntities(Camera camera, Frustum frustum, PoseStack matrices, BufferSource immediate, float partialTicks, ProfilerFiller profiler) {
      if (this.renderEntitiesStartupCounter > 0) {
         this.renderEntitiesStartupCounter--;
      } else {
         profiler.push("entities_prepare");
         double cameraX = camera.getPosition().x;
         double cameraY = camera.getPosition().y;
         double cameraZ = camera.getPosition().z;
         this.entityRenderDispatcher.prepare(this.world, camera, this.mc.crosshairPickEntity);
         this.countEntitiesTotal = 0;
         this.countEntitiesRendered = 0;
         this.countEntitiesHidden = 0;
         this.countEntitiesTotal = this.world.getRegularEntityCount();
         profiler.popPush("regular");
         LayerRange layerRange = DataManager.getRenderLayerRange();
         profiler.popPush("regular_iterate");
         this.profiler = profiler;

         for (ChunkRendererSchematicVbo chunkRenderer : this.renderInfos) {
            BlockPos pos = chunkRenderer.getOrigin();
            ChunkSchematic chunk = this.world.getChunk(pos.getX() >> 4, pos.getZ() >> 4);
            List<Entity> list = chunk.getEntityList();
            if (!list.isEmpty()) {
               for (Entity entityTmp : list) {
                  if (layerRange.isPositionWithinRange((int)entityTmp.getX(), (int)entityTmp.getY(), (int)entityTmp.getZ())) {
                     boolean shouldRender = this.entityRenderDispatcher.shouldRender(entityTmp, frustum, cameraX, cameraY, cameraZ);
                     if (shouldRender) {
                        double x = entityTmp.getX() - cameraX;
                        double y = entityTmp.getY() - cameraY;
                        double z = entityTmp.getZ() - cameraZ;
                        matrices.pushPose();
                        if (entityTmp instanceof Salmon
                           || entityTmp instanceof Cod
                           || entityTmp instanceof Tadpole
                           || entityTmp instanceof AbstractHorse
                           || entityTmp instanceof TropicalFish
                           || entityTmp instanceof WaterAnimal) {
                           BlockState state = this.world.getBlockState(entityTmp.blockPosition());
                           Fluid fluid = state.getFluidState() != null ? state.getFluidState().getType() : Fluids.EMPTY;
                           if ((fluid == Fluids.WATER || fluid == Fluids.FLOWING_WATER) && !((IMixinEntity)entityTmp).litematica_isTouchingWater()) {
                              ((IEntityInvoker)entityTmp).litematica$toggleTouchingWater(true);
                           }
                        }

                        this.entityRenderDispatcher
                           .render(
                              entityTmp,
                              x,
                              y,
                              z,
                              entityTmp.getViewYRot(partialTicks),
                              partialTicks,
                              matrices,
                              immediate,
                              this.entityRenderDispatcher.getPackedLightCoords(entityTmp, partialTicks)
                           );
                        this.countEntitiesRendered++;
                        matrices.popPose();
                     }
                  }
               }

               immediate.endLastBatch();
            }
         }

         profiler.pop();
      }
   }

   public void renderBlockEntities(
      Camera camera, Frustum frustum, PoseStack matrices, BufferSource immediate, BufferSource immediate2, float partialTicks, ProfilerFiller profiler
   ) {
      this.profiler = profiler;
      profiler.push("block_entities_prepare");
      double cameraX = camera.getPosition().x;
      double cameraY = camera.getPosition().y;
      double cameraZ = camera.getPosition().z;
      this.blockEntityRenderDispatcher.prepare(this.world, camera, this.mc.hitResult);
      LayerRange layerRange = DataManager.getRenderLayerRange();
      profiler.popPush("block_entities");
      this.profiler = profiler;
      profiler.popPush("render_be");

      for (ChunkRendererSchematicVbo chunkRenderer : this.renderInfos) {
         ChunkRenderDataSchematic data = chunkRenderer.getChunkRenderData();
         List<BlockEntity> tiles = data.getBlockEntities();
         if (!tiles.isEmpty()) {
            BlockPos chunkOrigin = chunkRenderer.getOrigin();
            ChunkSchematic chunk = this.world.getChunkProvider().getChunk(chunkOrigin.getX() >> 4, chunkOrigin.getZ() >> 4);
            if (chunk != null && data.getTimeBuilt() >= chunk.getTimeCreated()) {
               for (BlockEntity te : tiles) {
                  BlockPos pos = te.getBlockPos();
                  if (layerRange.isPositionWithinRange(pos.getX(), pos.getY(), pos.getZ())) {
                     try {
                        matrices.pushPose();
                        matrices.translate(pos.getX() - cameraX, pos.getY() - cameraY, pos.getZ() - cameraZ);
                        this.blockEntityRenderDispatcher.render(te, partialTicks, matrices, immediate);
                        matrices.popPose();
                     } catch (Exception err) {
                        Litematica.LOGGER.error("[Pass 1] Error rendering blockEntities; Exception: {}", err.getLocalizedMessage());
                     }
                  }
               }
            }
         }
      }

      immediate.endLastBatch();
      profiler.popPush("render_be_no_cull");
      synchronized (this.blockEntities) {
         for (BlockEntity te : this.blockEntities) {
            BlockPos pos = te.getBlockPos();
            if (layerRange.isPositionWithinRange(pos.getX(), pos.getY(), pos.getZ())) {
               try {
                  matrices.pushPose();
                  matrices.translate(pos.getX() - cameraX, pos.getY() - cameraY, pos.getZ() - cameraZ);
                  this.blockEntityRenderDispatcher.render(te, partialTicks, matrices, immediate2);
                  matrices.popPose();
               } catch (Exception err) {
                  Litematica.LOGGER.error("[Pass 2] Error rendering blockEntities; Exception: {}", err.getLocalizedMessage());
               }
            }
         }
      }

      immediate2.endLastBatch();
      profiler.pop();
   }

   public void updateBlockEntities(Collection<BlockEntity> toRemove, Collection<BlockEntity> toAdd) {
      synchronized (this.blockEntities) {
         this.blockEntities.removeAll(toRemove);
         this.blockEntities.addAll(toAdd);
      }
   }

   public void scheduleChunkRenders(int chunkX, int chunkZ) {
      this.getProfiler().push("schedule_render");
      if (Configs.Visuals.ENABLE_RENDERING.getBooleanValue() && Configs.Visuals.ENABLE_SCHEMATIC_RENDERING.getBooleanValue()) {
         this.chunkRendererDispatcher.scheduleChunkRender(chunkX, chunkZ);
      }

      this.getProfiler().pop();
   }
}
