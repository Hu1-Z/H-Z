package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import java.util.Locale;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;

public class VaultEntityListSelectionElementModel extends ListSelectionElementModel {
   private final Component displayName;
   private final String searchLabel;

   public VaultEntityListSelectionElementModel(ResourceLocation id, CompoundTag tag) {
      super(buildName(tag), id);
      this.searchLabel = buildName(tag);
      this.displayName = Component.literal(this.searchLabel);
   }

   private static String buildName(CompoundTag tag) {
      String id = tag.getString("id");
      if (id.isEmpty()) {
         id = "minecraft:unknown";
      }

      String prettyName = EntityType.byString(id).map(type -> type.getDescription().getString()).orElse(id);
      return String.format(Locale.ROOT, "%s (%s)", prettyName, id);
   }

   @Override
   public Component getDisplayName() {
      return this.displayName;
   }

   @Override
   public boolean matches(String s) {
      return s != null && !s.isEmpty() ? this.searchLabel.toLowerCase(Locale.ROOT).contains(s.toLowerCase(Locale.ROOT)) || super.matches(s) : true;
   }
}
