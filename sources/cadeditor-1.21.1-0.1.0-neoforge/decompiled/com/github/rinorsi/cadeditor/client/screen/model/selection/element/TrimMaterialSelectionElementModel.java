package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import java.util.Locale;
import java.util.function.Supplier;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class TrimMaterialSelectionElementModel extends ItemListSelectionElementModel {
   private final Component displayName;
   private final String searchText;

   public TrimMaterialSelectionElementModel(Component displayName, ResourceLocation id, ItemStack icon) {
      super(displayName.getString(), id, icon);
      this.displayName = displayName;
      this.searchText = displayName.getString().toLowerCase(Locale.ROOT);
   }

   public TrimMaterialSelectionElementModel(Component displayName, ResourceLocation id, Supplier<ItemStack> iconSupplier) {
      super(displayName.getString(), id, iconSupplier);
      this.displayName = displayName;
      this.searchText = displayName.getString().toLowerCase(Locale.ROOT);
   }

   @Override
   public Component getDisplayName() {
      return this.displayName.copy();
   }

   @Override
   public boolean matches(String query) {
      if (query == null || query.isEmpty()) {
         return true;
      }

      if (super.matches(query)) {
         return true;
      }

      String lower = query.toLowerCase(Locale.ROOT);
      return this.searchText.contains(lower);
   }
}
