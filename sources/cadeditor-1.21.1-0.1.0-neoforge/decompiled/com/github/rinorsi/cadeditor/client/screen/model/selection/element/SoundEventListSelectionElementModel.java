package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import java.util.Locale;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvent;

public class SoundEventListSelectionElementModel extends ListSelectionElementModel {
   private final Component displayName;
   private final String namespace;
   private final String searchName;
   private final String subtitleSearch;

   public SoundEventListSelectionElementModel(ResourceLocation id, SoundEvent event) {
      super(id.toString(), id);
      this.namespace = id.getNamespace();
      Component translated = Component.translatable(Util.makeDescriptionId("sound_event", id));
      this.displayName = translated;
      this.searchName = translated.getString().toLowerCase(Locale.ROOT);
      this.subtitleSearch = "";
   }

   @Override
   public Component getDisplayName() {
      return this.displayName;
   }

   public String getNamespace() {
      return this.namespace;
   }

   @Override
   public boolean matches(String s) {
      if (s != null && !s.isEmpty()) {
         String lower = s.toLowerCase(Locale.ROOT);
         return super.matches(s) || this.searchName.contains(lower) || !this.subtitleSearch.isEmpty() && this.subtitleSearch.contains(lower);
      } else {
         return true;
      }
   }
}
