package net.mehvahdjukaar.supplementaries.client.screens.widgets;

import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.PoseStack;
import net.mehvahdjukaar.moonlight.api.client.gui.GuiHelper;
import net.mehvahdjukaar.supplementaries.client.screens.BlackBoardScreen;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.narration.NarratableEntry.NarrationPriority;
import net.minecraft.resources.ResourceLocation;

public abstract class BlackboardButton implements GuiEventListener, Renderable, NarratableEntry {
   public final int size;
   public final int x;
   public final int y;
   protected final BlackBoardScreen parent;
   private final ResourceLocation outlineTexture;
   protected boolean shouldDrawOverlay;
   protected byte color;
   protected boolean focused;

   public BlackboardButton(BlackBoardScreen screen, int x, int y, byte color, int size, ResourceLocation outlineTexture) {
      this.x = x;
      this.y = y;
      this.parent = screen;
      this.color = color;
      this.size = size;
      this.outlineTexture = outlineTexture;
   }

   public byte getColor() {
      return this.color;
   }

   public void render(GuiGraphics graphics, int mouseX, int mouseY, float partialTicks) {
      this.shouldDrawOverlay = this.isMouseOver(mouseX, mouseY);
      this.renderButton(graphics);
      if (this.isShouldDrawOverlay()) {
         this.renderHoverOverlay(graphics);
      }
   }

   protected abstract void renderButton(GuiGraphics var1);

   public void renderHoverOverlay(GuiGraphics graphics) {
      PoseStack pose = graphics.pose();
      pose.pushPose();
      pose.translate(0.0F, 0.0F, 90.0F);
      RenderSystem.setShaderColor(1.0F, 1.0F, 1.0F, 1.0F);
      graphics.blitSprite(this.outlineTexture, this.x - 1, this.y - 1, this.size + 2, this.size + 2);
      pose.popPose();
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      if (this.isValidClickButton(button)) {
         boolean flag = this.isMouseOver(mouseX, mouseY);
         if (flag) {
            GuiHelper.playClickSound();
            this.onClick();
            return true;
         }
      }

      return false;
   }

   protected abstract void onClick();

   protected boolean isValidClickButton(int button) {
      return button == 0;
   }

   public boolean isShouldDrawOverlay() {
      return this.shouldDrawOverlay;
   }

   public boolean isFocused() {
      return this.focused;
   }

   public void setFocused(boolean focused) {
      this.focused = focused;
   }

   public boolean isMouseOver(double mouseX, double mouseY) {
      return GuiHelper.isMouseOver(mouseX, mouseY, this.x, this.y, this.size, this.size);
   }

   public NarrationPriority narrationPriority() {
      return NarrationPriority.NONE;
   }

   public void updateNarration(NarrationElementOutput narrationElementOutput) {
   }
}
