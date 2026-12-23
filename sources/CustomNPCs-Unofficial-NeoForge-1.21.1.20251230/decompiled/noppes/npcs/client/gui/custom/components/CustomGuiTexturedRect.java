package noppes.npcs.client.gui.custom.components;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.BufferBuilder;
import com.mojang.blaze3d.vertex.BufferUploader;
import com.mojang.blaze3d.vertex.DefaultVertexFormat;
import com.mojang.blaze3d.vertex.Tesselator;
import com.mojang.blaze3d.vertex.VertexFormat.Mode;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.AbstractWidget;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.client.sounds.SoundManager;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import noppes.npcs.api.gui.ICustomGuiComponent;
import noppes.npcs.api.wrapper.gui.CustomGuiTexturedRectWrapper;
import noppes.npcs.client.gui.custom.GuiCustom;
import noppes.npcs.client.gui.custom.interfaces.IGuiComponent;
import org.joml.Matrix4f;

public class CustomGuiTexturedRect extends AbstractWidget implements IGuiComponent {
   private CustomGuiTexturedRectWrapper component = null;
   GuiCustom parent;
   ResourceLocation texture;
   public int id;
   public int x;
   public int y;
   public int width;
   public int height;
   public int textureX;
   public int textureY;
   float scale = 1.0F;
   List<Component> hoverText;
   public boolean hasRepeatingTexture = false;
   public int texRepWidth;
   public int texRepHeight;
   public int texRepBorderSize = 0;

   public CustomGuiTexturedRect(GuiCustom parent, CustomGuiTexturedRectWrapper component) {
      super(component.getPosX(), component.getPosY(), component.getWidth(), component.getHeight(), Component.empty());
      this.component = component;
      this.parent = parent;
      this.init();
   }

   @Override
   public void init() {
      this.id = this.component.getID();
      this.texture = ResourceLocation.tryParse(this.component.getTexture());
      this.x = this.component.getPosX();
      this.y = this.component.getPosY();
      this.width = this.component.getWidth();
      this.height = this.component.getHeight();
      this.textureX = this.component.getTextureX();
      this.textureY = this.component.getTextureY();
      this.scale = this.component.getScale();
      this.hasRepeatingTexture = this.component.hasRepeatingTexture;
      this.texRepWidth = this.component.texRepWidth;
      this.texRepHeight = this.component.texRepHeight;
      this.texRepBorderSize = this.component.texRepBorderSize;
      if (this.component.hasHoverText()) {
         this.hoverText = this.component.getHoverTextList();
      }
   }

   public CustomGuiTexturedRect setRep(int texRepWidth, int texRepHeight, int texRepBorderSize) {
      this.texRepWidth = texRepWidth;
      this.texRepHeight = texRepHeight;
      this.texRepBorderSize = texRepBorderSize;
      this.hasRepeatingTexture = true;
      return this;
   }

   @Override
   public int getID() {
      return this.id;
   }

   @Override
   public void onRender(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      if (!this.component.getTexture().isEmpty() && this.component.getVisible()) {
         boolean hovered = mouseX >= this.x && mouseY >= this.y && mouseX < this.x + this.width && mouseY < this.y + this.height;
         graphics.pose().pushPose();
         RenderSystem.setShader(GameRenderer::getPositionTexShader);
         RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
         RenderSystem.setShaderTexture(0, this.texture);
         Matrix4f m = graphics.pose().last().pose();
         if (!this.hasRepeatingTexture) {
            this.draw(m, this.x, this.y, this.textureX, this.textureY, this.width, this.height);
         } else {
            if (this.texRepBorderSize > 0) {
               this.draw(m, this.x, this.y, this.textureX, this.textureY, this.texRepBorderSize, this.texRepBorderSize);
               this.draw(
                  m,
                  this.x + this.width - this.texRepBorderSize,
                  this.y,
                  this.textureX + this.texRepWidth - this.texRepBorderSize,
                  this.textureY,
                  this.texRepBorderSize,
                  this.texRepBorderSize
               );
               this.draw(
                  m,
                  this.x,
                  this.y + this.height - this.texRepBorderSize,
                  this.textureX,
                  this.textureY + this.texRepHeight - this.texRepBorderSize,
                  this.texRepBorderSize,
                  this.texRepBorderSize
               );
               this.draw(
                  m,
                  this.x + this.width - this.texRepBorderSize,
                  this.y + this.height - this.texRepBorderSize,
                  this.textureX + this.texRepWidth - this.texRepBorderSize,
                  this.textureY + this.texRepHeight - this.texRepBorderSize,
                  this.texRepBorderSize,
                  this.texRepBorderSize
               );
            }

            float w = this.width - this.texRepBorderSize * 2.0F;
            float h = this.height - this.texRepBorderSize * 2.0F;
            float tw = this.texRepWidth - this.texRepBorderSize * 2.0F;
            float th = this.texRepHeight - this.texRepBorderSize * 2.0F;
            float mx = w / tw;
            float my = h / th;

            for (int i = 0; i < my; i++) {
               float dh = th * Math.min(1.0F, my - i);
               this.draw(m, this.x, this.y + this.texRepBorderSize + th * i, this.textureX, this.textureY + this.texRepBorderSize, this.texRepBorderSize, dh);
               this.draw(
                  m,
                  this.x + this.width - this.texRepBorderSize,
                  this.y + this.texRepBorderSize + th * i,
                  this.textureX + this.texRepWidth - this.texRepBorderSize,
                  this.textureY + this.texRepBorderSize,
                  this.texRepBorderSize,
                  dh
               );

               for (int j = 0; j < mx; j++) {
                  float dw = tw * Math.min(1.0F, mx - j);
                  this.draw(m, this.x + this.texRepBorderSize + tw * j, this.y, this.textureX + this.texRepBorderSize, this.textureY, dw, this.texRepBorderSize);
                  this.draw(
                     m,
                     this.x + this.texRepBorderSize + tw * j,
                     this.y + this.height - this.texRepBorderSize,
                     this.textureX + this.texRepBorderSize,
                     this.textureY + this.texRepHeight - this.texRepBorderSize,
                     dw,
                     this.texRepBorderSize
                  );
                  this.draw(
                     m,
                     this.x + this.texRepBorderSize + tw * j,
                     this.y + this.texRepBorderSize + th * i,
                     this.textureX + this.texRepBorderSize,
                     this.textureY + this.texRepBorderSize,
                     dw,
                     dh
                  );
               }
            }
         }

         if (hovered && this.hoverText != null && this.hoverText.size() > 0) {
            this.parent.hoverText = this.hoverText;
         }

         graphics.pose().popPose();
      }
   }

   private void draw(Matrix4f m, float x, float y, float texX, float texY, float width, float height) {
      BufferBuilder bufferbuilder = Tesselator.getInstance().begin(Mode.QUADS, DefaultVertexFormat.POSITION_TEX);
      int blitLevel = Math.max(0, this.id);
      bufferbuilder.addVertex(m, x, y + height * this.scale, blitLevel).setUv(texX * 0.00390625F, (texY + height) * 0.00390625F);
      bufferbuilder.addVertex(m, x + width * this.scale, y + height * this.scale, blitLevel).setUv((texX + width) * 0.00390625F, (texY + height) * 0.00390625F);
      bufferbuilder.addVertex(m, x + width * this.scale, y, blitLevel).setUv((texX + width) * 0.00390625F, texY * 0.00390625F);
      bufferbuilder.addVertex(m, x, y, blitLevel).setUv(texX * 0.00390625F, texY * 0.00390625F);
      BufferUploader.drawWithShader(bufferbuilder.build());
   }

   public void setTexture(ResourceLocation texture) {
      this.texture = texture;
   }

   @Override
   public ICustomGuiComponent component() {
      return this.component;
   }

   public void playDownSound(SoundManager p_93665_) {
   }

   protected void renderWidget(GuiGraphics p_282139_, int p_268034_, int p_268009_, float p_268085_) {
   }

   protected void updateWidgetNarration(NarrationElementOutput p_259858_) {
   }
}
