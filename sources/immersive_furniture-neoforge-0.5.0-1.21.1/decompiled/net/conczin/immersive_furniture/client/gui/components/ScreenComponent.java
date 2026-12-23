package net.conczin.immersive_furniture.client.gui.components;

import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationEditorScreen;
import net.conczin.immersive_furniture.client.gui.ArtisansWorkstationScreen;
import net.conczin.immersive_furniture.client.gui.widgets.LegacyImageButton;
import net.conczin.immersive_furniture.client.gui.widgets.StateImageButton;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.components.ImageButton;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.network.chat.Component;

public class ScreenComponent {
   final ArtisansWorkstationEditorScreen screen;
   final Minecraft minecraft;
   int leftPos = 0;
   int topPos = 0;
   int width = 0;
   int height = 0;

   public ScreenComponent(ArtisansWorkstationEditorScreen screen) {
      this.screen = screen;
      this.minecraft = Minecraft.getInstance();
      assert this.minecraft.level != null;
   }

   public void init(int leftPos, int topPos, int width, int height) {
      this.leftPos = leftPos;
      this.topPos = topPos;
      this.width = width;
      this.height = height;
   }

   protected ImageButton addButton(int x, int y, int size, int u, int v, String tooltip, Runnable clicked) {
      ImageButton button = this.screen
         .addRenderableWidget(
            new LegacyImageButton(
               x,
               y,
               size,
               size,
               u,
               v,
               size,
               ArtisansWorkstationScreen.TEXTURE,
               256,
               256,
               b -> clicked.run(),
               tooltip == null ? Component.literal("") : Component.translatable(tooltip)
            )
         );
      if (tooltip != null) {
         button.setTooltip(Tooltip.create(Component.translatable(tooltip)));
      }

      return button;
   }

   protected StateImageButton addToggleButton(int x, int y, int size, int u, int v, String tooltip, Runnable clicked) {
      StateImageButton button = this.screen
         .addRenderableWidget(
            new StateImageButton(
               x,
               y,
               size,
               size,
               u,
               v,
               ArtisansWorkstationScreen.TEXTURE,
               256,
               256,
               b -> clicked.run(),
               tooltip == null ? Component.literal("") : Component.translatable(tooltip)
            )
         );
      if (tooltip != null) {
         button.setTooltip(Tooltip.create(Component.translatable(tooltip)));
      }

      return button;
   }
}
