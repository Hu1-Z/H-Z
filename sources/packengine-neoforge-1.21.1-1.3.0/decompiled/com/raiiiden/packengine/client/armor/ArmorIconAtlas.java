package com.raiiiden.packengine.client.armor;

import com.mojang.blaze3d.pipeline.RenderTarget;
import com.mojang.blaze3d.pipeline.TextureTarget;
import com.mojang.blaze3d.platform.Lighting;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.ByteBufferBuilder;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexSorting;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import com.mojang.logging.LogUtils;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.MultiBufferSource.BufferSource;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;
import org.joml.Matrix4f;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.slf4j.Logger;

public final class ArmorIconAtlas {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final int CELL = 64;
   private static final int PAGE_COLUMNS = 16;
   private static final int PAGE_SIZE = 1024;
   private static final int CELLS_PER_PAGE = 256;
   private static final int MAX_PAGES = 8;
   private static final float DEPTH = 10.0F;
   private static final float ICON_Z = 150.0F;
   private static final Vector3f LIGHT_KEY = new Vector3f(0.6F, 0.9F, 0.6F).normalize();
   private static final Vector3f LIGHT_FILL = new Vector3f(-0.6F, 0.5F, 0.5F).normalize();
   private static final ArmorIconAtlas.Cell UNAVAILABLE = new ArmorIconAtlas.Cell(-1, 0, 0);
   private static final Map<Item, ArmorIconAtlas.Cell> CELLS = new IdentityHashMap<>();
   private static final List<RenderTarget> PAGES = new ArrayList<>();
   private static int nextCell;

   private ArmorIconAtlas() {
   }

   public static boolean draw(PoseStack poseStack, ItemStack stack, int x, int y) {
      if (!stack.isEmpty() && RenderSystem.isOnRenderThread()) {
         Item item = stack.getItem();
         if (!ArmorIcons.isSupported(item)) {
            return false;
         }

         ArmorIconAtlas.Cell cell = CELLS.get(item);
         if (cell == null) {
            cell = bake(item);
            CELLS.put(item, cell);
         }

         if (cell.page() < 0) {
            return false;
         }

         blit(poseStack, cell, x, y);
         return true;
      } else {
         return false;
      }
   }

   public static void invalidate() {
      if (!RenderSystem.isOnRenderThread()) {
         RenderSystem.recordRenderCall(ArmorIconAtlas::invalidate);
      } else {
         for (RenderTarget page : PAGES) {
            page.destroyBuffers();
         }

         PAGES.clear();
         CELLS.clear();
         nextCell = 0;
         ArmorIcons.clear();
      }
   }

   private static ArmorIconAtlas.Cell bake(Item item) {
      ArmorIcons.Fit fit = ArmorIcons.fit(item);
      if (fit == null) {
         return UNAVAILABLE;
      }

      ArmorIconAtlas.Cell cell = allocate();
      if (cell == null) {
         return UNAVAILABLE;
      }

      Minecraft minecraft = Minecraft.getInstance();
      Matrix4fStack modelView = RenderSystem.getModelViewStack();
      RenderSystem.backupProjectionMatrix();
      float[] tint = (float[])RenderSystem.getShaderColor().clone();
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      modelView.pushMatrix();
      modelView.identity();
      RenderSystem.applyModelViewMatrix();

      try {
         PAGES.get(cell.page()).bindWrite(false);
         RenderSystem.viewport(cell.x(), cell.y(), 64, 64);
         RenderSystem.setProjectionMatrix(
            new Matrix4f()
               .setOrtho(fit.centerX() - fit.half(), fit.centerX() + fit.half(), fit.centerY() - fit.half(), fit.centerY() + fit.half(), -10.0F, 10.0F),
            VertexSorting.ORTHOGRAPHIC_Z
         );
         RenderSystem.enableDepthTest();
         RenderSystem.depthMask(true);
         RenderSystem.setShaderLights(LIGHT_KEY, LIGHT_FILL);
         BufferSource buffers = MultiBufferSource.immediate(new ByteBufferBuilder(2048));
         PoseStack poseStack = new PoseStack();
         ArmorIcons.applyView(poseStack, item);
         ArmorIcons.draw(item, poseStack, buffers);
         buffers.endBatch();
      } catch (Exception e) {
         LOGGER.error("PackEngine: could not bake the inventory icon of {}", item, e);
         return UNAVAILABLE;
      } finally {
         RenderSystem.setShaderColor(tint[0], tint[1], tint[2], tint[3]);
         modelView.popMatrix();
         RenderSystem.applyModelViewMatrix();
         RenderSystem.restoreProjectionMatrix();
         minecraft.getMainRenderTarget().bindWrite(true);
         Lighting.setupFor3DItems();
      }

      return cell;
   }

   @Nullable
   private static ArmorIconAtlas.Cell allocate() {
      int page = nextCell / 256;
      if (page >= 8) {
         return null;
      }

      while (PAGES.size() <= page) {
         TextureTarget target = new TextureTarget(1024, 1024, true, Minecraft.ON_OSX);
         target.setFilterMode(9729);
         PAGES.add(target);
      }

      int local = nextCell++ % 256;
      return new ArmorIconAtlas.Cell(page, local % 16 * 64, local / 16 * 64);
   }

   private static void blit(PoseStack poseStack, ArmorIconAtlas.Cell cell, int x, int y) {
      float u0 = cell.x() / 1024.0F;
      float u1 = (cell.x() + 64) / 1024.0F;
      float vTop = (cell.y() + 64) / 1024.0F;
      float vBottom = cell.y() / 1024.0F;
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderTexture(0, PAGES.get(cell.page()).getColorTextureId());
      RenderSystem.enableBlend();
      RenderSystem.defaultBlendFunc();
      RenderSystem.enableDepthTest();
      Matrix4f pose = poseStack.last().pose();
      BufferBuilder builder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      builder.addVertex(pose, x, y, 150.0F).setUv(u0, vTop);
      builder.addVertex(pose, x, y + 16, 150.0F).setUv(u0, vBottom);
      builder.addVertex(pose, x + 16, y + 16, 150.0F).setUv(u1, vBottom);
      builder.addVertex(pose, x + 16, y, 150.0F).setUv(u1, vTop);
      BufferUploader.drawWithShader(builder.buildOrThrow());
      RenderSystem.disableBlend();
   }

   private record Cell(int page, int x, int y) {
   }
}
