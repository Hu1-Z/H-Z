package com.github.rinorsi.cadeditor.client.screen.model.selection.element;

import java.util.Locale;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SpawnEggItem;

public class EntityListSelectionElementModel extends ItemListSelectionElementModel {
   private final Component displayName;
   private final String displayNameLowercase;

   public EntityListSelectionElementModel(EntityType<?> entityType, ResourceLocation id) {
      super(entityType.getDescriptionId(), id, () -> buildIcon(entityType));
      this.displayName = entityType.getDescription().copy();
      this.displayNameLowercase = this.displayName.getString().toLowerCase(Locale.ROOT);
   }

   @Override
   public Component getDisplayName() {
      return this.displayName;
   }

   @Override
   public boolean matches(String s) {
      if (s != null && !s.isEmpty()) {
         String lower = s.toLowerCase(Locale.ROOT);
         return this.displayNameLowercase.contains(lower) ? true : super.matches(s);
      } else {
         return true;
      }
   }

   private static ItemStack buildIcon(EntityType<?> type) {
      SpawnEggItem egg = SpawnEggItem.byId(type);
      return egg != null ? new ItemStack(egg) : ItemStack.EMPTY;
   }
}
