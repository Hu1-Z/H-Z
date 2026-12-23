package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import java.nio.charset.StandardCharsets;
import java.util.HexFormat;
import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;

public class StringSuggestionListSelectionElementModel extends ListSelectionElementModel {
   private static final String PREFIX = "string/";
   private final String value;

   public StringSuggestionListSelectionElementModel(String value) {
      super(value, toResourceLocation(value));
      this.value = value;
   }

   public String getValue() {
      return this.value;
   }

   public MutableComponent getDisplayName() {
      return Component.literal(this.value);
   }

   @Override
   public boolean matches(String s) {
      if (s != null && !s.isEmpty()) {
         String lower = s.toLowerCase(Locale.ROOT);
         return this.value.toLowerCase(Locale.ROOT).contains(lower) || this.getId().toString().toLowerCase(Locale.ROOT).contains(lower);
      } else {
         return true;
      }
   }

   private static ResourceLocation toResourceLocation(String value) {
      ResourceLocation parsed = ResourceLocation.tryParse(value);
      if (parsed != null) {
         return parsed;
      }

      String hex = HexFormat.of().formatHex(value.getBytes(StandardCharsets.UTF_8));
      return ResourceLocation.fromNamespaceAndPath("cadeditor", "string/" + hex);
   }
}
