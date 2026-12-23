package com.railwayteam.railways.impl.bogeymenu.v0;

import com.railwayteam.railways.api.bogeymenu.v0.BogeyMenuManager;
import com.railwayteam.railways.api.bogeymenu.v0.entry.BogeyEntry;
import com.railwayteam.railways.api.bogeymenu.v0.entry.CategoryEntry;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import net.createmod.catnip.data.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class BogeyMenuManagerImpl implements BogeyMenuManager {
   @Internal
   public static final List<CategoryEntry> CATEGORIES = new ArrayList<>();
   @Internal
   public static final Map<Pair<BogeyStyle, BogeySize>, Float> SIZES_TO_SCALE = new ConcurrentHashMap<>();
   public static final float defaultScale = 23.0F;

   @Override
   public CategoryEntry registerCategory(@NotNull Component name, @NotNull ResourceLocation id) {
      CategoryEntry entry = new CategoryEntry(name, id);
      CATEGORIES.add(CATEGORIES.size() - 1, entry);
      return entry;
   }

   @Nullable
   @Override
   public CategoryEntry getCategoryById(@NotNull ResourceLocation id) {
      for (CategoryEntry categoryEntry : CATEGORIES) {
         if (categoryEntry.getId().equals(id)) {
            return categoryEntry;
         }
      }

      return null;
   }

   @Override
   public BogeyEntry addToCategory(@NotNull CategoryEntry categoryEntry, @NotNull BogeyStyle bogeyStyle, @Nullable ResourceLocation iconLocation) {
      return this.addToCategory(categoryEntry, bogeyStyle, iconLocation, 23.0F);
   }

   @Override
   public BogeyEntry addToCategory(@NotNull CategoryEntry categoryEntry, @NotNull BogeyStyle bogeyStyle, @Nullable ResourceLocation iconLocation, float scale) {
      return BogeyEntry.getOrCreate(categoryEntry, bogeyStyle, iconLocation, scale);
   }

   @Override
   public void setScalesForBogeySizes(BogeyStyle style, BogeySize size, float scale) {
      SIZES_TO_SCALE.put(Pair.of(style, size), scale);
   }

   static {
      CATEGORIES.add(CategoryEntry.FavoritesCategory.INSTANCE);
   }
}
