package noppes.npcs.client.gui.model;

import com.mojang.blaze3d.systems.RenderSystem;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.io.InputStream;
import javax.imageio.ImageIO;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;
import noppes.npcs.api.wrapper.gui.CustomGuiButtonWrapper;
import noppes.npcs.api.wrapper.gui.CustomGuiTextFieldWrapper;
import noppes.npcs.api.wrapper.gui.CustomGuiTexturedRectWrapper;
import noppes.npcs.client.gui.custom.GuiCustom;
import noppes.npcs.client.gui.custom.components.CustomGuiButton;
import noppes.npcs.client.gui.custom.components.CustomGuiTextField;
import noppes.npcs.client.gui.custom.components.CustomGuiTexturedRect;
import noppes.npcs.containers.ContainerCustomGui;
import noppes.npcs.shared.client.gui.components.GuiTextFieldNop;
import noppes.npcs.shared.client.gui.listeners.ITextfieldListener;

public class GuiModelColor extends GuiCustom implements ITextfieldListener {
   private GuiCustom parent;
   private static final ResourceLocation colorPicker = ResourceLocation.tryParse("moreplayermodels:textures/gui/color.png");
   private static final ResourceLocation colorgui = ResourceLocation.tryParse("moreplayermodels:textures/gui/color_gui.png");
   private int colorX;
   private int colorY;
   public int color;
   private CustomGuiTextField textfield;
   private CustomGuiButton button;
   private GuiModelColor.ColorCallback callback;

   public GuiModelColor(GuiCustom parent, int c, GuiModelColor.ColorCallback callback) {
      super((ContainerCustomGui)parent.getMenu(), parent.inv, Component.empty());
      this.parent = parent;
      this.callback = callback;
      this.imageHeight = 170;
      this.imageWidth = 130;
      this.color = c;
      CustomGuiTexturedRectWrapper bg = new CustomGuiTexturedRectWrapper();
      bg.setTexture("customnpcs:textures/gui/components.png").setSize(this.imageWidth, this.imageHeight);
      bg.setTextureOffset(0, 0).setRepeatingTexture(64, 64, 4);
      this.background = new CustomGuiTexturedRect(this, bg);
      this.textfield = new CustomGuiTextField(
         this, new CustomGuiTextFieldWrapper(24, 35, 25, 60, 20).setCharacterType(2).setColor(this.color).setText(this.getColor()).setOnChange((gui, text) -> {
            this.color = Integer.parseInt(text.getText(), 16);
            callback.color(this.color);
            this.textfield.setTextColor(this.color);
         })
      );
      this.button = new CustomGuiButton(
         this,
         (CustomGuiButtonWrapper)new CustomGuiButtonWrapper(66, "x", 107, 8, 20, 20).setOnPress((gui, button) -> parent.subgui = null).setDisablePackets()
      );
      this.minecraft = Minecraft.getInstance();
   }

   @Override
   public void init() {
      super.init();
      this.add(this.textfield);
      this.add(this.button);
      this.background.setTexture(colorgui);
      this.colorX = this.leftPos + 4;
      this.colorY = this.topPos + 50;
   }

   @Override
   public void render(GuiGraphics graphics, int par1, int limbSwingAmount, float par3) {
      super.render(graphics, par1, limbSwingAmount, par3);
      RenderSystem.setShader(GameRenderer::getPositionTexShader);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      RenderSystem.setShaderTexture(0, colorPicker);
      graphics.blit(colorPicker, this.colorX, this.colorY, 0, 0, 120, 120);
   }

   @Override
   public boolean mouseClicked(double i, double j, int k) {
      super.mouseClicked(i, j, k);
      if (!(i < this.colorX) && !(i > this.colorX + 120) && !(j < this.colorY) && !(j > this.colorY + 120)) {
         Resource resource = (Resource)this.minecraft.getResourceManager().getResource(colorPicker).orElse(null);
         if (resource != null) {
            try (InputStream stream = resource.open()) {
               BufferedImage bufferedimage = ImageIO.read(stream);
               int color = bufferedimage.getRGB((int)(i - this.leftPos - 4.0) * 4, (int)(j - this.topPos - 50.0) * 4) & 16777215;
               if (color != 0) {
                  this.color = color;
                  this.callback.color(color);
                  this.textfield.setTextColor(color);
                  this.textfield.setValue(this.getColor());
               }
            } catch (IOException var12) {
            }
         }

         return true;
      } else {
         return false;
      }
   }

   @Override
   public void unFocused(GuiTextFieldNop textfield) {
      try {
         this.color = Integer.parseInt(textfield.getValue(), 16);
      } catch (NumberFormatException e) {
         this.color = 0;
      }

      this.callback.color(this.color);
      textfield.setTextColor(this.color);
   }

   public String getColor() {
      String str = Integer.toHexString(this.color);

      while (str.length() < 6) {
         str = "0" + str;
      }

      return str;
   }

   public interface ColorCallback {
      void color(int var1);
   }
}
