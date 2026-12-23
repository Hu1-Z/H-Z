package net.geforcemods.securitycraft.screen.components;

import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class TogglePictureButton extends Button implements IToggleableButton {
   private final ResourceLocation[] sprites;
   private final int toggleCount;
   private final int drawOffset;
   private final int drawWidth;
   private final int drawHeight;
   private int currentIndex = 0;

   public TogglePictureButton(
      int xPos, int yPos, int width, int height, int drawOffset, int drawWidth, int drawHeight, int toggleCount, OnPress onPress, ResourceLocation... sprites
   ) {
      super(xPos, yPos, width, height, Component.empty(), onPress, DEFAULT_NARRATION);
      if (sprites.length != toggleCount) {
         throw new IllegalArgumentException("TogglePictureButton was set up incorrectly. Amount of sprites must match toggleCount!");
      }

      this.sprites = sprites;
      this.toggleCount = toggleCount;
      this.drawOffset = drawOffset;
      this.drawWidth = drawWidth;
      this.drawHeight = drawHeight;
   }

   public void renderWidget(GuiGraphics guiGraphics, int mouseX, int mouseY, float partialTicks) {
      if (this.visible) {
         ResourceLocation sprite = this.getCurrentSprite();
         RenderSystem.setShader(GameRenderer::getPositionTexShader);
         this.isHovered = mouseX >= this.getX() && mouseY >= this.getY() && mouseX < this.getX() + this.width && mouseY < this.getY() + this.height;
         guiGraphics.blitSprite(SPRITES.get(this.active, this.isHoveredOrFocused()), this.getX(), this.getY(), this.getWidth(), this.getHeight());
         if (sprite != null) {
            guiGraphics.blitSprite(sprite, this.getX() + this.drawOffset, this.getY() + this.drawOffset, this.drawWidth, this.drawHeight);
         }
      }
   }

   public void onPress() {
      if (Screen.hasShiftDown()) {
         this.setCurrentIndex(this.currentIndex - 1);
      } else {
         this.setCurrentIndex(this.currentIndex + 1);
      }

      super.onPress();
   }

   public boolean mouseScrolled(double mouseX, double mouseY, double scrollX, double scrollY) {
      this.setCurrentIndex(this.currentIndex - (int)Math.signum(scrollY));
      this.onPress.onPress(this);
      return true;
   }

   @Override
   public int getCurrentIndex() {
      return this.currentIndex;
   }

   @Override
   public void setCurrentIndex(int newIndex) {
      this.currentIndex = Math.floorMod(newIndex, this.toggleCount);
   }

   public ResourceLocation getCurrentSprite() {
      return this.sprites[this.getCurrentIndex()];
   }
}
