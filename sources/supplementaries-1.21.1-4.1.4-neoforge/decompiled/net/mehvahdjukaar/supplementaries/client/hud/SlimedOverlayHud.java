package net.mehvahdjukaar.supplementaries.client.hud;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.mehvahdjukaar.supplementaries.common.entities.data.SlimedData;
import net.mehvahdjukaar.supplementaries.reg.ModData;
import net.mehvahdjukaar.supplementaries.reg.ModTextures;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.LayeredDraw.Layer;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class SlimedOverlayHud implements Layer {
   public static final SlimedOverlayHud INSTANCE = new SlimedOverlayHud();
   protected final Minecraft mc = Minecraft.getInstance();

   protected SlimedOverlayHud() {
   }

   public void render(GuiGraphics graphics, DeltaTracker deltaTracker) {
      float partialTicks = deltaTracker.getGameTimeDeltaPartialTick(false);
      SlimedData data = (SlimedData)ModData.SLIMED_DATA.getOrCreate(this.mc.player);
      float alpha = data.getAlpha(partialTicks);
      if (alpha > 0.0F) {
         RenderSystem.enableBlend();
         RenderSystem.defaultBlendFunc();
         RenderSystem.setShader(GameRenderer::getPositionTexShader);
         RenderSystem.disableDepthTest();
         RenderSystem.depthMask(false);
         graphics.setColor(1.0F, 1.0F, 1.0F, alpha);
         int screenHeight = graphics.guiHeight();
         int screenWidth = graphics.guiWidth();
         int slide = (int)(screenHeight / 3.0F * (1.0F - alpha));

         ResourceLocation texture = switch (data.getType()) {
            case SLIME -> ModTextures.SLIME_GUI_OVERLAY;
            case MUD -> ModTextures.MUD_GUI_OVERLAY;
         };
         this.blit(graphics, texture, 0, 0, -90, 0.0F, 0.0F, screenWidth, screenHeight + slide, screenWidth, screenHeight + slide);
         RenderSystem.depthMask(true);
         RenderSystem.enableDepthTest();
         RenderSystem.disableBlend();
         graphics.setColor(1.0F, 1.0F, 1.0F, 1.0F);
      }
   }

   public void blit(
      GuiGraphics gui,
      ResourceLocation atlasLocation,
      int x,
      int y,
      int blitOffset,
      float uOffset,
      float vOffset,
      float uWidth,
      float vHeight,
      int textureWidth,
      int textureHeight
   ) {
      this.blit(gui, atlasLocation, x, x + uWidth, y, y + vHeight, blitOffset, uWidth, vHeight, uOffset, vOffset, textureWidth, textureHeight);
   }

   public void blit(
      GuiGraphics gui,
      ResourceLocation atlasLocation,
      float x1,
      float x2,
      float y1,
      float y2,
      int blitOffset,
      float uWidth,
      float vHeight,
      float uOffset,
      float vOffset,
      int textureWidth,
      int textureHeight
   ) {
      this.innerBlit(
         gui,
         atlasLocation,
         x1,
         x2,
         y1,
         y2,
         blitOffset,
         (uOffset + 0.0F) / textureWidth,
         (uOffset + uWidth) / textureWidth,
         (vOffset + 0.0F) / textureHeight,
         (vOffset + vHeight) / textureHeight
      );
   }

   public void innerBlit(
      GuiGraphics gui, ResourceLocation atlasLocation, float x1, float x2, float y1, float y2, float blitOffset, float minU, float maxU, float minV, float maxV
   ) {
      RenderSystem.setShaderTexture(0, atlasLocation);
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      Matrix4f matrix4f = gui.pose().last().pose();
      BufferBuilder bufferBuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      bufferBuilder.addVertex(matrix4f, x1, y1, blitOffset).setUv(minU, minV);
      bufferBuilder.addVertex(matrix4f, x1, y2, blitOffset).setUv(minU, maxV);
      bufferBuilder.addVertex(matrix4f, x2, y2, blitOffset).setUv(maxU, maxV);
      bufferBuilder.addVertex(matrix4f, x2, y1, blitOffset).setUv(maxU, minV);
      BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
   }
}
