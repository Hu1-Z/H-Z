package net.conczin.immersive_furniture.client.gui;

import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.conczin.immersive_furniture.Client;
import net.conczin.immersive_furniture.Common;
import net.conczin.immersive_furniture.client.PreviewParticleEngine;
import net.conczin.immersive_furniture.client.model.CompositeBakedModel;
import net.conczin.immersive_furniture.client.model.DynamicAtlas;
import net.conczin.immersive_furniture.client.model.FurnitureModelBaker;
import net.conczin.immersive_furniture.client.model.TransparencyManager;
import net.conczin.immersive_furniture.client.renderer.FurnitureBlockEntityRenderer;
import net.conczin.immersive_furniture.config.Config;
import net.conczin.immersive_furniture.data.FurnitureData;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.ItemRenderer;
import net.minecraft.client.renderer.texture.OverlayTexture;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

public abstract class ArtisansWorkstationScreen extends Screen {
   public static final Component TITLE = Component.translatable("item.immersive_furniture.artisans_workstation");
   public static final ResourceLocation TEXTURE = Common.locate("textures/gui/gui.png");
   public static final int TEXTURE_SIZE = 256;
   protected Component error;
   protected long lastErrorTime = 0L;
   protected long lastCriticalActionAttempt = 0L;
   private static final int MIN_WINDOW_WIDTH = 280;
   private static final int MIN_WINDOW_HEIGHT = 180;
   private static final int HORIZONTAL_MARGIN = 64;
   private static final int VERTICAL_MARGIN = 48;
   private static final int TAB_SPACE = 24;
   protected static ArtisansWorkstationScreen.WindowSize windowSize = ArtisansWorkstationScreen.WindowSize.LARGE;
   int windowWidth = 280;
   int windowHeight = 180;
   int leftPos;
   int topPos;
   boolean nightMode = false;
   public int currentState = 0;
   private static final float GRID_MARGIN = 0.25F;
   private static final float GRID_SPACING = 0.25F;
   private static final float GRID_SEGMENT = 0.0625F;
   private static CompositeBakedModel lastBakedModel = null;
   private static final Map<Object, PreviewParticleEngine> objectToParticleEngine = Collections.synchronizedMap(
      new LinkedHashMap<Object, PreviewParticleEngine>(30, 0.75F, true) {
         @Override
         protected boolean removeEldestEntry(Entry<Object, PreviewParticleEngine> eldest) {
            return this.size() > 30;
         }
      }
   );

   public ArtisansWorkstationScreen() {
      super(TITLE);
   }

   protected void cycleWindowSize() {
      windowSize = windowSize.cycle();
   }

   protected int getWindowSizeButtonX() {
      return windowSize == ArtisansWorkstationScreen.WindowSize.FULLSCREEN ? this.leftPos + this.windowWidth - 19 : this.leftPos + this.windowWidth + 1;
   }

   protected Component getWindowSizeTooltip() {
      String name = switch (windowSize) {
         case ORIGINAL -> "Original size";
         case LARGE -> "Large";
         case FULLSCREEN -> "Fullscreen";
      };
      return Component.translatableWithFallback("gui.immersive_furniture.window_size." + windowSize.name().toLowerCase(Locale.ROOT), name);
   }

   protected void drawRectangle(GuiGraphics graphics, int x, int y, int w, int h) {
      this.drawRectangle(graphics, x, y, w, h, 0, 0);
   }

   protected void drawRectangle(GuiGraphics graphics, int x, int y, int w, int h, int originY, int originX) {
      graphics.blit(TEXTURE, x, y, originX, originY, 16, 16, 256, 256);
      graphics.blit(TEXTURE, x + w - 16, y, originX + 32, originY, 16, 16, 256, 256);
      graphics.blit(TEXTURE, x + w - 16, y + h - 16, originX + 32, originY + 32, 16, 16, 256, 256);
      graphics.blit(TEXTURE, x, y + h - 16, originX, originY + 32, 16, 16, 256, 256);
      graphics.blit(TEXTURE, x + 16, y, w - 32, 16, originX + 16, originY, 16, 16, 256, 256);
      graphics.blit(TEXTURE, x + 16, y + h - 16, w - 32, 16, originX + 16, originY + 32, 16, 16, 256, 256);
      graphics.blit(TEXTURE, x, y + 16, 16, h - 32, originX, originY + 16, 16, 16, 256, 256);
      graphics.blit(TEXTURE, x + w - 16, y + 16, 16, h - 32, originX + 32, originY + 16, 16, 16, 256, 256);
      graphics.blit(TEXTURE, x + 16, y + 16, w - 32, h - 32, originX + 16, originY + 16, 16, 16, 256, 256);
   }

   public void removed() {
      super.removed();
      DynamicAtlas.tryResizeScratch(Config.getInstance().getScratchAtlasSize());
   }

   void renderModel(GuiGraphics graphics, FurnitureData data, double x, double y, double width, double height, float yaw, float pitch, boolean anyPitch) {
      long maxPixels = (long)Client.getMaxAtlasSize() * Client.getMaxAtlasSize() / 10L;
      if (data.getAtlasPixels() <= maxPixels) {
         AABB bounds = data.meshBoundingBox();
         double footprintRadius = Math.hypot(bounds.getXsize(), bounds.getZsize()) / 32.0;
         double halfMeshHeight = bounds.getYsize() / 32.0;
         double halfHeight = anyPitch
            ? Math.hypot(halfMeshHeight, footprintRadius)
            : halfMeshHeight * Math.abs(Math.cos(pitch)) + footprintRadius * Math.abs(Math.sin(pitch));
         float scale = (float)Math.min(width * 0.45 / Math.max(1.0, footprintRadius), height * 0.45 / Math.max(1.0, halfHeight));
         graphics.pose().pushPose();
         graphics.pose().translate(x, y, 100.0);
         graphics.pose().last().pose().mul(new Matrix4f().scaling(scale));
         graphics.pose().mulPose(new Quaternionf().rotateX(pitch).rotateY(yaw));
         graphics.pose().last().pose().mul(new Matrix4f().scaling(1.0F, -1.0F, 1.0F));
         Vec3 center = bounds.getCenter();
         graphics.pose().translate(-center.x / 16.0, -center.y / 16.0, -center.z / 16.0);
         Lighting.setupForEntityInInventory(Axis.XP.rotationDegrees(180.0F));
         this.renderModel(graphics, data, yaw, pitch, false);
         this.renderFloorGrid(graphics, bounds, scale);
         Lighting.setupFor3DItems();
         graphics.pose().popPose();
      }
   }

   private void renderFloorGrid(GuiGraphics graphics, AABB bounds, float scale) {
      float minX = (float)bounds.minX / 16.0F;
      float maxX = (float)bounds.maxX / 16.0F;
      float minZ = (float)bounds.minZ / 16.0F;
      float maxZ = (float)bounds.maxZ / 16.0F;
      float y = (float)bounds.minY / 16.0F - 0.002F;
      float halfWidth = 0.5F / scale;
      Matrix4f matrix = graphics.pose().last().pose();
      VertexConsumer consumer = graphics.bufferSource().getBuffer(RenderType.gui());

      for (int axis = 0; axis < 2; axis++) {
         float lineMin = axis == 0 ? minX : minZ;
         float lineMax = axis == 0 ? maxX : maxZ;
         float runMin = axis == 0 ? minZ : minX;
         float runMax = axis == 0 ? maxZ : maxX;
         float first = (float)Math.ceil((lineMin - 0.25F) / 0.25F) * 0.25F;

         for (float line = first; line <= lineMax + 0.25F; line += 0.25F) {
            boolean blockLine = Math.abs(line - Math.round(line)) < 0.001F;
            float alpha = blockLine ? 0.2F : 0.05F;

            for (float run = runMin - 0.25F; run < runMax + 0.25F; run += 0.0625F) {
               float next = Math.min(run + 0.0625F, runMax + 0.25F);
               float a0 = alpha * getGridFade(line, lineMin, lineMax, run, runMin, runMax);
               float a1 = alpha * getGridFade(line, lineMin, lineMax, next, runMin, runMax);
               if (axis == 0) {
                  gridQuad(consumer, matrix, line - halfWidth, line + halfWidth, run, next, y, a0, a1, false);
               } else {
                  gridQuad(consumer, matrix, run, next, line - halfWidth, line + halfWidth, y, a0, a1, true);
               }
            }
         }
      }
   }

   private static float getGridFade(float line, float lineMin, float lineMax, float run, float runMin, float runMax) {
      float dx = Math.max(0.0F, Math.max(lineMin - line, line - lineMax));
      float dz = Math.max(0.0F, Math.max(runMin - run, run - runMax));
      return Math.max(0.0F, 1.0F - (float)Math.sqrt(dx * dx + dz * dz) / 0.25F);
   }

   private static void gridQuad(
      VertexConsumer consumer, Matrix4f matrix, float x0, float x1, float z0, float z1, float y, float a0, float a1, boolean runAlongX
   ) {
      float[][] corners = new float[][]{{x0, z0}, {x0, z1}, {x1, z1}, {x1, z0}};
      float[] alphas = runAlongX ? new float[]{a0, a0, a1, a1} : new float[]{a0, a1, a1, a0};

      for (int i = 0; i < 4; i++) {
         consumer.addVertex(matrix, corners[i][0], y, corners[i][1]).setColor(1.0F, 1.0F, 1.0F, alphas[i]);
      }

      for (int i = 3; i >= 0; i--) {
         consumer.addVertex(matrix, corners[i][0], y, corners[i][1]).setColor(1.0F, 1.0F, 1.0F, alphas[i]);
      }
   }

   void renderModel(GuiGraphics graphics, FurnitureData data, float yaw, float pitch, boolean inEditor) {
      TransparencyManager.heySodiumImInUse(data);
      if (inEditor) {
         TransparencyManager.prepare(data);
      }

      CompositeBakedModel bakedModel = FurnitureModelBaker.getAsyncModel(data, DynamicAtlas.SCRATCH, this.currentState);
      if (inEditor) {
         if (bakedModel == null) {
            bakedModel = lastBakedModel;
         } else {
            lastBakedModel = bakedModel;
         }
      }

      if (bakedModel != null) {
         int light = this.nightMode ? data.lightLevel : 15;
         int packedLight = light << 20 | light << 4;
         FurnitureBlockEntityRenderer.renderFurniture(
            null, graphics.pose(), graphics.bufferSource(), packedLight, OverlayTexture.NO_OVERLAY, bakedModel, DynamicAtlas.SCRATCH
         );
         assert this.minecraft != null;
         ItemRenderer itemRenderer = this.minecraft.getItemRenderer();
         FurnitureBlockEntityRenderer.drawItems(
            itemRenderer, this.minecraft.level, null, this.currentState, graphics.pose(), graphics.bufferSource(), packedLight, OverlayTexture.NO_OVERLAY, data
         );
      }

      long time = System.currentTimeMillis() / 50L;
      float partialTicks = (float)(System.currentTimeMillis() % 50L) / 50.0F;
      if (time != data.lastTick) {
         data.lastTick = time;
         ClientLevel level = Minecraft.getInstance().level;
         LocalPlayer player = Minecraft.getInstance().player;
         if (level == null || player == null) {
            return;
         }

         if (level.getRandom().nextFloat() < 0.2F) {
            data.tick(level, player.getOnPos(), this.currentState, null, level.getRandom(), getParticleEngine(data)::addParticle, true, inEditor);
         }

         getParticleEngine(data).tick();
      }

      getParticleEngine(data).renderParticles(graphics, yaw, pitch, partialTicks);
      graphics.flush();
   }

   void line(GuiGraphics graphics, float x0, float y0, float z0, float x1, float y1, float z1, float width, boolean overlay, float r, float g, float b, float a) {
      float length = (float)Math.sqrt((x1 - x0) * (x1 - x0) + (y1 - y0) * (y1 - y0));
      float nx = (y1 - y0) / length * width * 0.5F;
      float ny = (x0 - x1) / length * width * 0.5F;
      Matrix4f matrix4f = graphics.pose().last().pose();
      VertexConsumer vertexConsumer = graphics.bufferSource().getBuffer(overlay ? RenderType.guiOverlay() : RenderType.gui());
      float z = 2.0F;
      vertexConsumer.addVertex(matrix4f, x1 - nx + 0.5F, y1 - ny + 0.5F, z1 + z).setColor(r, g, b, a);
      vertexConsumer.addVertex(matrix4f, x1 + nx + 0.5F, y1 + ny + 0.5F, z1 + z).setColor(r, g, b, a);
      vertexConsumer.addVertex(matrix4f, x0 + nx + 0.5F, y0 + ny + 0.5F, z0 + z).setColor(r, g, b, a);
      vertexConsumer.addVertex(matrix4f, x0 - nx + 0.5F, y0 - ny + 0.5F, z0 + z).setColor(r, g, b, a);
   }

   protected void init() {
      this.clearWidgets();
      super.init();
      switch (windowSize) {
         case ORIGINAL:
            this.windowWidth = 280;
            this.windowHeight = 180;
            break;
         case LARGE:
            this.windowWidth = Math.max(280, this.width - 128);
            this.windowHeight = Math.max(180, this.height - 96);
            break;
         case FULLSCREEN:
            this.windowWidth = this.width;
            this.windowHeight = this.height - 24;
            this.leftPos = 0;
            this.topPos = 24;
            return;
      }

      this.leftPos = (this.width - this.windowWidth) / 2;
      this.topPos = (this.height - this.windowHeight) / 2;
   }

   public <T extends GuiEventListener & Renderable & NarratableEntry> T addRenderableWidget(T widget) {
      return (T)super.addRenderableWidget(widget);
   }

   public static PreviewParticleEngine getParticleEngine(FurnitureData data) {
      return objectToParticleEngine.computeIfAbsent(data, d -> new PreviewParticleEngine());
   }

   public void clearError() {
      this.error = null;
   }

   public void setError(String text) {
      this.error = Component.translatable(text);
      this.lastErrorTime = System.currentTimeMillis();
   }

   protected void renderError(GuiGraphics graphics, int y) {
      if (this.error != null) {
         graphics.fill(this.width / 2 - 80, y - 3, this.width / 2 + 80, y + 10, Integer.MIN_VALUE);
         graphics.drawCenteredString(this.font, this.error, this.width / 2, y, -65536);
         if (System.currentTimeMillis() - this.lastErrorTime > 5000L) {
            this.clearError();
         }
      }
   }

   protected enum WindowSize {
      ORIGINAL,
      LARGE,
      FULLSCREEN;

      ArtisansWorkstationScreen.WindowSize cycle() {
         return values()[(this.ordinal() + 1) % values().length];
      }
   }
}
