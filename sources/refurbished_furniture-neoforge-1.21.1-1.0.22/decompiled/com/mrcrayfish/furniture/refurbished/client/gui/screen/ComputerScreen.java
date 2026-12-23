package com.mrcrayfish.furniture.refurbished.client.gui.screen;

import com.mrcrayfish.furniture.refurbished.Components;
import com.mrcrayfish.furniture.refurbished.client.ClientComputer;
import com.mrcrayfish.furniture.refurbished.computer.client.Desktop;
import com.mrcrayfish.furniture.refurbished.computer.client.DisplayableProgram;
import com.mrcrayfish.furniture.refurbished.computer.client.Window;
import com.mrcrayfish.furniture.refurbished.computer.client.widget.ProgramShortcutButton;
import com.mrcrayfish.furniture.refurbished.inventory.ComputerMenu;
import com.mrcrayfish.furniture.refurbished.mixin.client.ScreenAccessor;
import com.mrcrayfish.furniture.refurbished.util.Utils;
import java.util.List;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.player.Inventory;
import org.jetbrains.annotations.Nullable;

public class ComputerScreen extends ElectricityContainerScreen<ComputerMenu> {
   public static final ResourceLocation TEXTURE = Utils.resource("textures/gui/container/computer.png");
   private static final int DISPLAY_LEFT = 15;
   private static final int DISPLAY_TOP = 15;
   public static final int DISPLAY_WIDTH = 226;
   public static final int DISPLAY_HEIGHT = 120;
   private static final int LOADING_TIME = 20;
   private static final int LOADING_BAR_WIDTH = 100;
   private final Desktop desktop;
   @Nullable
   private Window window;
   private int loading = 20;

   public ComputerScreen(ComputerMenu menu, Inventory playerInventory, Component title) {
      super(menu, playerInventory, title);
      this.desktop = new Desktop(this);
      this.desktop.getShortcuts().forEach(x$0 -> {
         ProgramShortcutButton var10000 = (ProgramShortcutButton)this.addWidget(x$0);
      });
      this.imageWidth = 256;
      this.imageHeight = 150;
      this.getComputer().setScreen(this);
   }

   public ClientComputer getComputer() {
      return (ClientComputer)((ComputerMenu)this.menu).getComputer();
   }

   @Nullable
   public Window getOrCreateWindow() {
      DisplayableProgram<?> displayable = this.getComputer().getDisplayable();
      if (this.window == null && displayable != null) {
         this.window = new Window(displayable, this.getComputer());
         this.addRenderableWidget(this.window.getCloseButton());
         this.updateWindow();
      } else if (this.window != null && displayable == null) {
         this.removeWidget(this.window.getCloseButton());
         this.window.onClose();
         this.window = null;
      }

      return this.window;
   }

   private void updateWindow() {
      if (this.window != null) {
         this.window.update(this.leftPos + 15, this.topPos + 15, 226, 120);
      }
   }

   protected void init() {
      super.init();
      this.desktop.update(this.leftPos + 15, this.topPos + 15, 226, 120);
   }

   protected void repositionElements() {
      super.init();
      this.updateWindow();
      this.desktop.update(this.leftPos + 15, this.topPos + 15, 226, 120);
   }

   protected void renderLabels(GuiGraphics graphics, int mouseX, int mouseY) {
   }

   @Override
   protected void renderBg(GuiGraphics graphics, float partialTick, int mouseX, int mouseY) {
      super.renderBg(graphics, partialTick, mouseX, mouseY);
      float frameTime = this.minecraft.getTimer().getGameTimeDeltaPartialTick(true);
      graphics.blit(TEXTURE, this.leftPos, this.topPos, 0, 0, this.imageWidth, this.imageHeight);
      int displayLeft = this.leftPos + 15;
      int displayTop = this.topPos + 15;
      int displayEnd = displayLeft + 226;
      int displayBottom = displayTop + 120;
      if (this.loading > 0) {
         float time = (20.0F - (this.loading - frameTime)) / 20.0F;
         int loadingBarStart = displayLeft + 63;
         int loadingBarWidth = (int)(100.0F * time);
         graphics.fill(loadingBarStart - 1, displayBottom - 31, loadingBarStart + 100 + 1, displayBottom - 23, -12107714);
         graphics.fill(loadingBarStart, displayBottom - 30, loadingBarStart + loadingBarWidth, displayBottom - 24, -1);
         graphics.drawCenteredString(this.font, Components.GUI_BOOTING, displayLeft + 113, displayBottom - 42, -1);
         graphics.blit(TEXTURE, displayLeft + 97, displayTop + 23, 32, 36, 0.0F, this.imageHeight, 16, 18, 256, 256);
      } else {
         graphics.enableScissor(displayLeft, displayTop, displayEnd, displayBottom);
         this.desktop.render(graphics, mouseX, mouseY, partialTick);
         Window window = this.getOrCreateWindow();
         if (window != null) {
            window.render(graphics, this.font, mouseX, mouseY, frameTime);
         }

         graphics.disableScissor();
      }
   }

   protected void containerTick() {
      if (this.loading > 0) {
         this.loading--;
      } else {
         if (this.window != null) {
            this.window.tick();
         }
      }
   }

   public boolean mouseClicked(double mouseX, double mouseY, int button) {
      return this.loading > 0 ? false : super.mouseClicked(mouseX, mouseY, button);
   }

   public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
      return this.getFocused() != null && this.isDragging() && button == 0 && this.getFocused().mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
   }

   public boolean keyPressed(int key, int scanCode, int modifiers) {
      return this.window == null || !this.window.getDisplayable().blocksNavigation() || key != 265 && key != 264 && key != 263 && key != 262
         ? super.keyPressed(key, scanCode, modifiers)
         : true;
   }

   public void addWidgets(IWidgetGroup group) {
      ScreenAccessor accessor = (ScreenAccessor)this;
      group.getWidgets().forEach(listener -> {
         accessor.getChildren().add(listener);
         if (listener instanceof NarratableEntry entry) {
            accessor.getNarratables().add(entry);
         }
      });
   }

   public void removeWidgets(IWidgetGroup group) {
      group.getWidgets().forEach(x$0 -> this.removeWidget(x$0));
   }

   public List<? extends GuiEventListener> children() {
      return super.children();
   }
}
