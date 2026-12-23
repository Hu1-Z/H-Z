package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

public class VaultItemListSelectionElementModel extends ItemListSelectionElementModel {
   private final Component displayName;
   private final String hoverNameLowercase;

   public VaultItemListSelectionElementModel(ResourceLocation id, ItemStack stack) {
      this(id, stack.copy(), stack.getHoverName().copy());
   }

   private VaultItemListSelectionElementModel(ResourceLocation id, ItemStack copy, Component displayName) {
      super(copy.getDescriptionId(), id, () -> copy.copy());
      this.displayName = displayName;
      this.hoverNameLowercase = displayName.getString().toLowerCase(Locale.ROOT);
   }

   @Override
   public Component getDisplayName() {
      return this.displayName;
   }

   @Override
   public boolean matches(String s) {
      if (s != null && !s.isEmpty()) {
         return this.hoverNameLowercase.contains(s.toLowerCase(Locale.ROOT)) ? true : super.matches(s);
      } else {
         return true;
      }
   }
}
