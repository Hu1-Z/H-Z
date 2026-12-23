package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import com.github.franckyi.guapi.api.mvc.Model;
import java.util.Comparator;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.resources.language.I18n;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class ListSelectionElementModel implements Model, Comparable<ListSelectionElementModel> {
   private static final Comparator<ListSelectionElementModel> COMPARATOR = Comparator.comparing(ListSelectionElementModel::getName);
   private final String name;
   private final ResourceLocation id;

   public ListSelectionElementModel(String name, ResourceLocation id) {
      this.name = name;
      this.id = id;
   }

   public String getName() {
      return this.name;
   }

   public Component getDisplayName() {
      MutableComponent component = Component.translatable(this.getName()).withStyle(ChatFormatting.BOLD);
      if (this.name.startsWith("cadeditor.gui.rarity.")) {
         ChatFormatting color = switch (this.id.getPath()) {
            case "uncommon" -> ChatFormatting.YELLOW;
            case "rare" -> ChatFormatting.AQUA;
            case "epic" -> ChatFormatting.LIGHT_PURPLE;
            default -> ChatFormatting.WHITE;
         };
         component = component.copy().withStyle(color);
      }

      return component;
   }

   public ResourceLocation getId() {
      return this.id;
   }

   public boolean matches(String s) {
      if (s.isEmpty()) {
         return true;
      }

      String lower = s.toLowerCase(Locale.ROOT);
      return this.id.toString().toLowerCase(Locale.ROOT).contains(lower) || I18n.get(this.name, new Object[0]).toLowerCase(Locale.ROOT).contains(lower);
   }

   public ListSelectionElementModel.Type getType() {
      return ListSelectionElementModel.Type.DEFAULT;
   }

   public int compareTo(@NotNull ListSelectionElementModel o) {
      return COMPARATOR.compare(this, o);
   }

   public enum Type {
      DEFAULT,
      ITEM,
      IMAGE,
      SPRITE,
      ENCHANTMENT,
      TAG;
   }
}
