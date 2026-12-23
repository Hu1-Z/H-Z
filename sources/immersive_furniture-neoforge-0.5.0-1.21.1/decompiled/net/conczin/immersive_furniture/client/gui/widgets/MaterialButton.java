package net.conczin.immersive_furniture.client.gui.widgets;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationScreen;
import net.conczin.immersive_furniture.client.model.MaterialSource;
import net.conczin.immersive_furniture.utils.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.network.chat.Component;
import org.joml.Matrix4f;

public class MaterialButton extends StateImageButton {
   MaterialSource material;

   public MaterialButton(int x, int y, int width, int height, int xTexStart, int yTexStart, OnPress onPress) {
      super(x, y, width, height, xTexStart, yTexStart, ArtisansWorkstationScreen.TEXTURE, 256, 256, onPress, Component.literal(""));
   }

   public MaterialSource getMaterial() {
      return this.material;
   }

   public void setMaterial(MaterialSource material) {
      this.material = material;
      if (material != null) {
         Component name = material.name();
         this.setMessage(name);
         Component namespaceTooltip = Component.literal(Utils.capitalize(material.location().getNamespace())).withStyle(ChatFormatting.GRAY);
         this.setTooltip(Tooltip.create(name.copy().append("\n").append(namespaceTooltip)));
      } else {
         this.setMessage(Component.literal(""));
         this.setTooltip(Tooltip.create(Component.literal("")));
      }
   }

   @Override
   public void renderWidget(GuiGraphics graphics, int mouseX, int mouseY, float partialTick) {
      if (this.material != null) {
         super.renderWidget(graphics, mouseX, mouseY, partialTick);
         TextureAtlasSprite up = this.material.up().sprite();
         TextureAtlasSprite north = this.material.north().sprite();
         TextureAtlasSprite east = this.material.east().sprite();
         float size = this.width
            * 0.4F
            * (mouseX > this.getX() && mouseX < this.getX() + this.width && mouseY > this.getY() && mouseY < this.getY() + this.height ? 1.1F : 1.0F);
         float x = this.getX() + this.width / 2.0F;
         float y = this.getY() + this.height / 2.0F - size / 4.0F * 2.5F;
         RenderSystem.setShaderTexture(0, up.atlasLocation());
         RenderSystem.setShader(GameRenderer::getPositionTexColorShader);
         Matrix4f matrix4f = graphics.pose().last().pose();
         BufferBuilder bufferBuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX_COLOR);
         float lx = x - size;
         float rx = x + size;
         float py = y - size / 2.0F;
         float cy = y + size / 2.0F;
         float by = y + size / 4.0F * 5.0F;
         float ry = y + size / 4.0F * 7.0F;
         bufferBuilder.addVertex(matrix4f, x, py, 0.0F).setUv(up.getU0(), up.getV1()).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferBuilder.addVertex(matrix4f, lx, y, 0.0F).setUv(up.getU1(), up.getV1()).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferBuilder.addVertex(matrix4f, x, cy, 0.0F).setUv(up.getU1(), up.getV0()).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         bufferBuilder.addVertex(matrix4f, rx, y, 0.0F).setUv(up.getU0(), up.getV0()).setColor(1.0F, 1.0F, 1.0F, 1.0F);
         float ng = 0.8F;
         bufferBuilder.addVertex(matrix4f, rx, y, 0.0F).setUv(north.getU1(), north.getV0()).setColor(ng, ng, ng, 1.0F);
         bufferBuilder.addVertex(matrix4f, x, cy, 0.0F).setUv(north.getU0(), north.getV0()).setColor(ng, ng, ng, 1.0F);
         bufferBuilder.addVertex(matrix4f, x, ry, 0.0F).setUv(north.getU0(), north.getV1()).setColor(ng, ng, ng, 1.0F);
         bufferBuilder.addVertex(matrix4f, rx, by, 0.0F).setUv(north.getU1(), north.getV1()).setColor(ng, ng, ng, 1.0F);
         float eg = 0.6F;
         bufferBuilder.addVertex(matrix4f, x, cy, 0.0F).setUv(east.getU1(), east.getV0()).setColor(eg, eg, eg, 1.0F);
         bufferBuilder.addVertex(matrix4f, lx, y, 0.0F).setUv(east.getU0(), east.getV0()).setColor(eg, eg, eg, 1.0F);
         bufferBuilder.addVertex(matrix4f, lx, by, 0.0F).setUv(east.getU0(), east.getV1()).setColor(eg, eg, eg, 1.0F);
         bufferBuilder.addVertex(matrix4f, x, ry, 0.0F).setUv(east.getU1(), east.getV1()).setColor(eg, eg, eg, 1.0F);
         BufferUploader.drawWithShader(bufferBuilder.buildOrThrow());
      }
   }
}
