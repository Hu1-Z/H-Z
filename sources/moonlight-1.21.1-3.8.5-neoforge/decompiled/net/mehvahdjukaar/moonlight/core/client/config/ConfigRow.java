package net.mehvahdjukaar.moonlight.core.client.config;

import net.minecraft.client.gui.components.ContainerObjectSelectionList.Entry;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

public abstract class ConfigRow extends Entry<ConfigRow> {
   @Nullable
   public abstract Component getTooltip(int var1, int var2);

   @Nullable
   public Component getGutterTooltip(int mouseX, int mouseY) {
      return null;
   }

   public int height(int itemHeight) {
      return itemHeight;
   }

   @Nullable
   public DescriptionPanel.Content panelContent() {
      return null;
   }
}
