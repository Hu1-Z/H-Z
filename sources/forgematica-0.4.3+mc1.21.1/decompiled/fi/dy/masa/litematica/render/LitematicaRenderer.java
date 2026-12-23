package fi.dy.masa.litematica.render;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import fi.dy.masa.litematica.compat.iris.IrisCompat;
import fi.dy.masa.litematica.config.Configs;
import fi.dy.masa.litematica.config.Hotkeys;
import fi.dy.masa.litematica.render.schematic.WorldRendererSchematic;
import fi.dy.masa.litematica.world.WorldSchematic;
import javax.annotation.Nullable;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.client.renderer.culling.Frustum;
import net.minecraft.util.profiling.ProfilerFiller;
import org.joml.Matrix4f;

public class LitematicaRenderer {
   private static final LitematicaRenderer INSTANCE = new LitematicaRenderer();
   private Minecraft mc;
   private WorldRendererSchematic worldRenderer;
   private Frustum frustum;
   private int frameCount;
   private long finishTimeNano;
   private boolean renderCollidingSchematicBlocks;
   private boolean renderPiecewiseSchematic;
   private boolean renderPiecewiseBlocks;
   private boolean renderPiecewiseEntities;
   private boolean renderPiecewiseTileEntities;

   public static LitematicaRenderer getInstance() {
      return INSTANCE;
   }

   private LitematicaRenderer() {
   }

   public WorldRendererSchematic getWorldRenderer() {
      if (this.worldRenderer == null) {
         this.mc = Minecraft.getInstance();
         this.worldRenderer = new WorldRendererSchematic(this.mc);
      }

      return this.worldRenderer;
   }

   public WorldRendererSchematic resetWorldRenderer() {
      if (this.worldRenderer != null) {
         this.worldRenderer.setWorldAndLoadRenderers(null);
         this.worldRenderer = null;
      }

      return this.getWorldRenderer();
   }

   public void loadRenderers(@Nullable ProfilerFiller profiler) {
      this.getWorldRenderer().loadRenderers(profiler);
   }

   public void onSchematicWorldChanged(@Nullable WorldSchematic worldClient) {
      this.getWorldRenderer().setWorldAndLoadRenderers(worldClient);
   }

   private void calculateFinishTime() {
      long fpsTarget = 60L;
      if (Configs.Generic.RENDER_THREAD_NO_TIMEOUT.getBooleanValue()) {
         this.finishTimeNano = Long.MAX_VALUE;
      } else {
         this.finishTimeNano = System.nanoTime() + 1000000000L / fpsTarget / 2L;
      }
   }

   public void renderSchematicOverlay(Matrix4f viewMatrix, Matrix4f projMatrix, ProfilerFiller profiler) {
      boolean invert = Hotkeys.INVERT_OVERLAY_RENDER_STATE.getKeybind().isKeybindHeld();
      if (Configs.Visuals.ENABLE_SCHEMATIC_OVERLAY.getBooleanValue() != invert) {
         boolean renderThrough = Configs.Visuals.SCHEMATIC_OVERLAY_RENDER_THROUGH.getBooleanValue()
            || Hotkeys.RENDER_OVERLAY_THROUGH_BLOCKS.getKeybind().isKeybindHeld();
         float lineWidth = (float)(
            renderThrough
               ? Configs.Visuals.SCHEMATIC_OVERLAY_OUTLINE_WIDTH_THROUGH.getDoubleValue()
               : Configs.Visuals.SCHEMATIC_OVERLAY_OUTLINE_WIDTH.getDoubleValue()
         );
         this.mc.getProfiler().push("litematica_schematic_overlay");
         RenderSystem.disableCull();
         RenderSystem.enablePolygonOffset();
         RenderSystem.polygonOffset(-0.4F, -0.8F);
         RenderSystem.lineWidth(lineWidth);
         fi.dy.masa.malilib.render.RenderUtils.setupBlend();
         fi.dy.masa.malilib.render.RenderUtils.color(1.0F, 1.0F, 1.0F, 1.0F);
         if (!IrisCompat.isShadowPassActive()) {
            this.getWorldRenderer().renderBlockOverlays(viewMatrix, this.getCamera(), projMatrix, profiler);
         }

         RenderSystem.enableDepthTest();
         RenderSystem.polygonOffset(0.0F, 0.0F);
         RenderSystem.disablePolygonOffset();
         RenderSystem.enableCull();
         this.mc.getProfiler().pop();
      }
   }

   public void piecewisePrepareAndUpdate(Frustum frustum, ProfilerFiller profiler) {
      boolean render = Configs.Visuals.ENABLE_RENDERING.getBooleanValue() && this.mc.getCameraEntity() != null;
      this.renderPiecewiseSchematic = false;
      this.renderPiecewiseBlocks = false;
      this.renderPiecewiseEntities = false;
      this.renderPiecewiseTileEntities = false;
      WorldRendererSchematic worldRenderer = this.getWorldRenderer();
      if (render && frustum != null && worldRenderer.hasWorld()) {
         boolean invert = Hotkeys.INVERT_GHOST_BLOCK_RENDER_STATE.getKeybind().isKeybindHeld();
         this.renderPiecewiseSchematic = Configs.Visuals.ENABLE_SCHEMATIC_RENDERING.getBooleanValue() != invert;
         this.renderPiecewiseBlocks = this.renderPiecewiseSchematic && Configs.Visuals.ENABLE_SCHEMATIC_BLOCKS.getBooleanValue();
         this.renderCollidingSchematicBlocks = Configs.Visuals.RENDER_COLLIDING_SCHEMATIC_BLOCKS.getBooleanValue();
         this.renderPiecewiseEntities = this.renderPiecewiseSchematic && Configs.Visuals.RENDER_SCHEMATIC_ENTITIES.getBooleanValue();
         this.renderPiecewiseTileEntities = this.renderPiecewiseSchematic && Configs.Visuals.RENDER_SCHEMATIC_TILE_ENTITIES.getBooleanValue();
         if (this.renderPiecewiseSchematic) {
            this.mc.getProfiler().push("litematica_culling");
            this.calculateFinishTime();
            this.mc.getProfiler().popPush("litematica_terrain_setup");
            worldRenderer.setupTerrain(this.getCamera(), frustum, this.frameCount++, this.mc.player.isSpectator(), profiler);
            this.mc.getProfiler().popPush("litematica_update_chunks");
            worldRenderer.updateChunks(this.finishTimeNano, profiler);
            this.mc.getProfiler().pop();
            this.frustum = frustum;
         }
      }
   }

   public void piecewiseRenderSolid(Matrix4f matrix4f, Matrix4f projMatrix, ProfilerFiller profiler) {
      if (this.renderPiecewiseBlocks) {
         this.mc.getProfiler().push("litematica_blocks_solid");
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-0.3F, -0.6F);
         }

         RenderSystem.setShader(GameRenderer::getRendertypeSolidShader);
         this.getWorldRenderer()
            .renderBlockLayer(RenderType.solid(), matrix4f, this.getCamera(), projMatrix, profiler, GameRenderer.getRendertypeSolidShader());
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
         }

         this.mc.getProfiler().pop();
      }
   }

   public void piecewiseRenderCutoutMipped(Matrix4f matrix4f, Matrix4f projMatrix, ProfilerFiller profiler) {
      if (this.renderPiecewiseBlocks) {
         this.mc.getProfiler().push("litematica_blocks_cutout_mipped");
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-0.3F, -0.6F);
         }

         RenderSystem.setShader(GameRenderer::getRendertypeCutoutMippedShader);
         this.getWorldRenderer()
            .renderBlockLayer(RenderType.cutoutMipped(), matrix4f, this.getCamera(), projMatrix, profiler, GameRenderer.getRendertypeCutoutMippedShader());
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
         }

         this.mc.getProfiler().pop();
      }
   }

   public void piecewiseRenderCutout(Matrix4f matrix4f, Matrix4f projMatrix, ProfilerFiller profiler) {
      if (this.renderPiecewiseBlocks) {
         this.mc.getProfiler().push("litematica_blocks_cutout");
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-0.3F, -0.6F);
         }

         RenderSystem.setShader(GameRenderer::getRendertypeCutoutShader);
         this.getWorldRenderer()
            .renderBlockLayer(RenderType.cutout(), matrix4f, this.getCamera(), projMatrix, profiler, GameRenderer.getRendertypeCutoutShader());
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
         }

         this.mc.getProfiler().pop();
      }
   }

   public void piecewiseRenderTranslucent(Matrix4f matrix4f, Matrix4f projMatrix, ProfilerFiller profiler) {
      if (this.renderPiecewiseBlocks) {
         this.mc.getProfiler().push("litematica_translucent");
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-0.3F, -0.6F);
         }

         RenderSystem.setShader(GameRenderer::getRendertypeTranslucentShader);
         this.getWorldRenderer()
            .renderBlockLayer(RenderType.translucent(), matrix4f, this.getCamera(), projMatrix, profiler, GameRenderer.getRendertypeTranslucentShader());
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
         }

         this.mc.getProfiler().pop();
      }
   }

   public void piecewiseRenderTripwire(Matrix4f viewMatrix, Matrix4f posMatrix, ProfilerFiller profiler) {
      if (this.renderPiecewiseBlocks) {
         profiler.push("litematica_tripwire");
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.enablePolygonOffset();
            RenderSystem.polygonOffset(-0.3F, -0.6F);
         }

         RenderSystem.setShader(GameRenderer::getRendertypeTripwireShader);
         this.getWorldRenderer()
            .renderBlockLayer(RenderType.tripwire(), viewMatrix, this.getCamera(), posMatrix, profiler, GameRenderer.getRendertypeTripwireShader());
         if (this.renderCollidingSchematicBlocks) {
            RenderSystem.polygonOffset(0.0F, 0.0F);
            RenderSystem.disablePolygonOffset();
         }

         profiler.pop();
      }
   }

   public void piecewiseRenderOverlay(Matrix4f posMatrix, Matrix4f projMatrix, ProfilerFiller profiler) {
      if (this.renderPiecewiseSchematic) {
         this.mc.getProfiler().push("litematica_overlay");
         RenderTarget fb = Minecraft.useShaderTransparency() ? this.mc.levelRenderer.getTranslucentTarget() : null;
         if (fb != null) {
            fb.bindWrite(false);
         }

         this.renderSchematicOverlay(posMatrix, projMatrix, profiler);
         if (fb != null) {
            this.mc.getMainRenderTarget().bindWrite(false);
         }

         this.mc.getProfiler().pop();
      }

      this.cleanup();
   }

   public void piecewiseRenderEntities(PoseStack matrices, BufferSource immediate, float partialTicks, ProfilerFiller profiler) {
      if (this.renderPiecewiseEntities) {
         profiler.push("litematica_entities");
         this.getWorldRenderer().renderEntities(this.getCamera(), this.frustum, matrices, immediate, partialTicks, profiler);
         profiler.pop();
      }
   }

   public void piecewiseRenderBlockEntities(PoseStack matrices, BufferSource immediate, BufferSource immediate2, float partialTicks, ProfilerFiller profiler) {
      if (this.renderPiecewiseTileEntities) {
         profiler.push("litematica_block_entities");
         this.getWorldRenderer().renderBlockEntities(this.getCamera(), this.frustum, matrices, immediate, immediate2, partialTicks, profiler);
         profiler.pop();
      }
   }

   private Camera getCamera() {
      return this.mc.gameRenderer.getMainCamera();
   }

   private void cleanup() {
      this.renderPiecewiseSchematic = false;
      this.renderPiecewiseBlocks = false;
      this.renderPiecewiseEntities = false;
      this.renderPiecewiseTileEntities = false;
   }
}
