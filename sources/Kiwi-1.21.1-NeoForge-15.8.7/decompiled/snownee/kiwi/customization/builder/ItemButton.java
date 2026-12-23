package snownee.kiwi.customization.builder;

import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.navigation.CommonInputs;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.tooltip.DefaultTooltipPositioner;
import net.minecraft.util.Mth;
import net.minecraft.world.item.ItemStack;
import org.jetbrains.annotations.Nullable;

public class ItemButton extends Button {
   private final ItemStack itemStack;
   private final boolean inContainer;
   private float hoverProgress;
   private float pressTime = -1.0F;
   @Nullable
   public Consumer<ItemButton> onPress;
   @Nullable
   public Consumer<ItemButton> onRelease;
   @Nullable
   public Tooltip rawTooltip;

   protected ItemButton(ItemButton.Builder builder) {
      super(builder);
      this.itemStack = builder.itemStack;
      this.inContainer = builder.inContainer;
   }

   public static ItemButton.Builder builder(ItemStack itemStack, boolean inContainer, OnPress pOnPress) {
      return new ItemButton.Builder(itemStack, inContainer, pOnPress);
   }

   public void setTooltip(@Nullable Tooltip tooltip) {
      this.rawTooltip = tooltip;
   }

   @Nullable
   public Tooltip getTooltip() {
      return this.rawTooltip;
   }

   public ItemStack item() {
      return this.itemStack;
   }

   public int pressTime() {
      return (int)this.pressTime;
   }

   public void unpress() {
      this.pressTime = -1.0F;
   }

   protected void renderWidget(GuiGraphics pGuiGraphics, int pMouseX, int pMouseY, float pPartialTick) {
      if (this.rawTooltip != null && this.isHovered() || this.isFocused() && Minecraft.getInstance().getLastInputType().isKeyboard()) {
         Screen screen = Minecraft.getInstance().screen;
         if (screen != null) {
            screen.setTooltipForNextRenderPass(this.rawTooltip, DefaultTooltipPositioner.INSTANCE, true);
         }
      }

      if (this.pressTime >= 0.0F) {
         int i = (int)this.pressTime;
         this.pressTime += pPartialTick;
         if (this.onPress != null && i != (int)this.pressTime) {
            this.onPress.accept(this);
         }
      }

      int x = this.getX();
      int y = this.getY();
      int width = this.getWidth() - 1;
      int height = this.getHeight() - 1;
      if (this.inContainer) {
         pGuiGraphics.fill(x + 1, y + 1, x + width - 1, y + height - 1, 2236962 | (int)(this.alpha * 255.0F) << 24);
      } else {
         pGuiGraphics.fill(x, y, x + width, y + height, 2236962 | (int)(this.alpha * 255.0F) << 24);
      }

      this.hoverProgress = this.hoverProgress + (this.isHoveredOrFocused() ? pPartialTick * 0.2F : -pPartialTick * 0.2F);
      this.hoverProgress = Mth.clamp(this.hoverProgress, this.inContainer ? 0.0F : 0.4F, 1.0F);
      int lineColor = 16777215 | (int)(this.hoverProgress * 255.0F) << 24;
      pGuiGraphics.fill(x, y, x + 1, y + height, lineColor);
      pGuiGraphics.fill(x + width - 1, y, x + width, y + height, lineColor);
      pGuiGraphics.fill(x + 1, y, x + width - 1, y + 1, lineColor);
      pGuiGraphics.fill(x + 1, y + height - 1, x + width - 1, y + height, lineColor);
      pGuiGraphics.renderItem(this.itemStack, x + 2, y + 2);
   }

   public void onPress() {
      super.onPress();
      this.pressTime = 0.0F;
   }

   public void onRelease(double mouseX, double mouseY) {
      this.onRelease();
   }

   public boolean keyReleased(int button, int p_94751_, int p_94752_) {
      if (!this.active || !this.visible) {
         return false;
      } else if (CommonInputs.selected(button)) {
         this.onRelease();
         return true;
      } else {
         return false;
      }
   }

   public void onRelease() {
      if (this.onRelease != null && this.pressTime >= 0.0F) {
         this.onRelease.accept(this);
      }

      this.pressTime = -1.0F;
   }

   public static class Builder extends net.minecraft.client.gui.components.Button.Builder {
      private final ItemStack itemStack;
      private final boolean inContainer;

      protected Builder(ItemStack itemStack, boolean inContainer, OnPress pOnPress) {
         super(itemStack.getHoverName(), pOnPress);
         this.itemStack = itemStack;
         this.inContainer = inContainer;
      }

      public ItemButton build() {
         return new ItemButton(this);
      }
   }
}
