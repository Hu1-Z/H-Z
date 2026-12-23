package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public class TagListSelectionElementModel extends ListSelectionElementModel {
   private final Component displayName;
   private final String lowerDisplay;

   public TagListSelectionElementModel(ResourceLocation id) {
      super(id.toString(), id);
      this.displayName = Component.literal("#" + id);
      this.lowerDisplay = this.displayName.getString().toLowerCase(Locale.ROOT);
   }

   @Override
   public Component getDisplayName() {
      return this.displayName;
   }

   @Override
   public boolean matches(String s) {
      if (s != null && !s.isEmpty()) {
         String lower = s.toLowerCase(Locale.ROOT);
         return this.getId().toString().toLowerCase(Locale.ROOT).contains(lower) || this.lowerDisplay.contains(lower);
      } else {
         return true;
      }
   }

   @Override
   public ListSelectionElementModel.Type getType() {
      return ListSelectionElementModel.Type.TAG;
   }
}
