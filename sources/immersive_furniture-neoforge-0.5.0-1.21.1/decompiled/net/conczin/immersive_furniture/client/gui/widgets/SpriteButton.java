package net.conczin.immersive_furniture.client.gui.widgets;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationScreen;
import net.conczin.immersive_furniture.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlas;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.joml.Matrix4f;

public class SpriteButton extends StateImageButton {
   private ResourceLocation spriteLocation;
   private TextureAtlasSprite sprite;

   public SpriteButton(int x, int y, int width, int height, int xTexStart, int yTexStart, OnPress onPress) {
      super(x, y, width, height, xTexStart, yTexStart, ArtisansWorkstationScreen.TEXTURE, 256, 256, onPress, Component.literal(""));
   }

   public ResourceLocation getSpriteLocation() {
      return this.spriteLocation;
   }

   public void setSpriteLocation(ResourceLocation spriteLocation) {
      this.spriteLocation = spriteLocation;
      if (spriteLocation != null) {
         MutableComponent message = Component.literal(Utils.capitalize(spriteLocation));
         this.setMessage(message);
         Component namespaceTooltip = Component.literal(Utils.capitalize(spriteLocation.getNamespace())).withStyle(ChatFormatting.GRAY);
         this.setTooltip(Tooltip.create(message.copy().append("\n").append(namespaceTooltip)));
      }
   }

   public void setSprite(TextureAtlasSprite sprite) {
      this.sprite = sprite;
   }

   @Override
   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.sprite != null) {
         TextureAtlas atlas = Minecraft.getInstance().getModelManager().getAtlas(this.sprite.atlasLocation());
         TextureAtlasSprite sprite = atlas.getSprite(this.sprite.contents().name());
         super.renderWidget(graphics, mouseX, mouseY, partialTick);
         float size = this.width * 0.8F * (this.isHovered ? 1.1F : 1.0F);
         float x = this.getX() + this.width / 2.0F - size / 2.0F;
         float y = this.getY() + this.height / 2.0F - size / 2.0F;
         int blitOffset = 0;
         RenderSystem.setShaderTexture(0, sprite.atlasLocation());
         RenderSystem.setShader(GameRenderer::getPositionTexShader);
         Matrix4f matrix4f = graphics.pose().last().pose();
         BufferBuilder bufferbuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
         bufferbuilder.addVertex(matrix4f, x, y, blitOffset).setUv(sprite.getU0(), sprite.getV0());
         bufferbuilder.addVertex(matrix4f, x, y + size, blitOffset).setUv(sprite.getU0(), sprite.getV1());
         bufferbuilder.addVertex(matrix4f, x + size, y + size, blitOffset).setUv(sprite.getU1(), sprite.getV1());
         bufferbuilder.addVertex(matrix4f, x + size, y, blitOffset).setUv(sprite.getU1(), sprite.getV0());
         BufferUploader.drawWithShader(bufferbuilder.buildOrThrow());
      }
   }
}
