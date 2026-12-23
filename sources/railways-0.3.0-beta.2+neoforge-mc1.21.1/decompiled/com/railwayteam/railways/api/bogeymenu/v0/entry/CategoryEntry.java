package com.railwayteam.railways.api.bogeymenu.v0.entry;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.bogey_menu.handler.BogeyMenuHandlerClient;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public class CategoryEntry {
   @NotNull
   private final Component name;
   @NotNull
   private final ResourceLocation id;
   @NotNull
   private final List<BogeyEntry> bogeyEntryList = new ArrayList<>();

   public CategoryEntry(@NotNull Component name, @NotNull ResourceLocation id) {
      this.name = name;
      this.id = id;
   }

   @NotNull
   public Component getName() {
      return this.name;
   }

   @NotNull
   public ResourceLocation getId() {
      return this.id;
   }

   @NotNull
   public List<BogeyEntry> getBogeyEntryList() {
      return this.bogeyEntryList;
   }

   @Internal
   void addToBogeyEntryList(BogeyEntry entry) {
      this.bogeyEntryList.add(entry);
   }

   public static class FavoritesCategory extends CategoryEntry {
      public static final CategoryEntry INSTANCE = new CategoryEntry.FavoritesCategory();
      @Nullable
      private List<BogeyEntry> cachedEntryList = null;
      private int cachedVersion = -1;

      private FavoritesCategory() {
         super(Component.translatable("railways.gui.bogey_menu.category.favorites"), Railways.asResource("favorites"));
      }

      @NotNull
      @Override
      public List<BogeyEntry> getBogeyEntryList() {
         int version = BogeyMenuHandlerClient.getFavorites().hashCode();
         if (this.cachedEntryList == null || this.cachedVersion != version) {
            this.cachedEntryList = new ArrayList<>();

            for (BogeyStyle style : BogeyMenuHandlerClient.getFavorites()) {
               if (BogeyEntry.STYLE_TO_ENTRY.containsKey(style)) {
                  this.cachedEntryList.add(BogeyEntry.STYLE_TO_ENTRY.get(style));
               } else {
                  this.cachedEntryList.add(BogeyEntry.getOrCreate(style, null, 23.0F));
               }
            }

            this.cachedVersion = version;
         }

         return this.cachedEntryList;
      }

      @Override
      void addToBogeyEntryList(BogeyEntry entry) {
      }
   }
}
