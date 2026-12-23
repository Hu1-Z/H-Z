package com.railwayteam.railways.content.bogey_menu.handler;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.api.bogeymenu.v0.entry.BogeyEntry;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.simibubi.create.AllBogeyStyles;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.track.TrackMaterial.TrackType;
import com.simibubi.create.foundation.gui.widget.Indicator.State;
import java.io.File;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.createmod.catnip.data.Pair;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.NbtIo;
import net.minecraft.nbt.StringTag;
import net.minecraft.nbt.Tag;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BogeyMenuHandlerClient {
   private static final Map<BogeyStyle, List<Pair<BogeyStyle, BogeySize>>> CACHED_RENDER_CYCLES = new HashMap<>();
   private static final Map<BogeyEntry, State[]> CACHED_COMPATS = new HashMap<>();
   @Nullable
   private static List<BogeyStyle> favorites = null;

   public static void addFavorite(BogeyStyle style) {
      if (favorites == null) {
         loadFavorites();
      }

      if (!favorites.contains(style)) {
         favorites.add(style);
         saveFavorites();
      }
   }

   public static void removeFavorite(BogeyStyle style) {
      if (favorites == null) {
         loadFavorites();
      }

      if (favorites.contains(style)) {
         favorites.remove(style);
         saveFavorites();
      }
   }

   public static void toggleFavorite(BogeyStyle style) {
      if (favorites == null) {
         loadFavorites();
      }

      if (favorites.contains(style)) {
         removeFavorite(style);
      } else {
         addFavorite(style);
      }
   }

   public static boolean isFavorited(BogeyStyle style) {
      if (favorites == null) {
         loadFavorites();
      }

      return favorites.contains(style);
   }

   @NotNull
   public static List<BogeyStyle> getFavorites() {
      if (favorites == null) {
         loadFavorites();
      }

      return favorites;
   }

   private static void optimizeFavorites() {
      List<BogeyStyle> newFavorites = new ArrayList<>();

      for (BogeyStyle style : getFavorites()) {
         if (!newFavorites.contains(style)) {
            newFavorites.add(style);
         }
      }

      favorites = newFavorites;
      saveFavorites();
   }

   private static void loadFavorites() {
      favorites = new ArrayList<>();

      try {
         Minecraft mc = Minecraft.getInstance();
         File file = new File(mc.gameDirectory, "snr_favorite_styles.nbt");
         CompoundTag tag = NbtIo.read(file.toPath());
         if (tag == null) {
            return;
         }

         if (tag.contains("Favorites", 9)) {
            ListTag favoritesList = tag.getList("Favorites", 8);
            if (favorites == null) {
               favorites = new ArrayList<>();
            }

            favorites.clear();

            for (Tag favoriteTag : favoritesList) {
               if (favoriteTag instanceof StringTag stringTag) {
                  ResourceLocation loc = ResourceLocation.tryParse(stringTag.getAsString());
                  if (loc != null && AllBogeyStyles.BOGEY_STYLES.containsKey(loc)) {
                     favorites.add((BogeyStyle)AllBogeyStyles.BOGEY_STYLES.get(loc));
                  }
               }
            }
         }

         optimizeFavorites();
      } catch (Exception e) {
         Railways.LOGGER.error("Failed to load favorite styles", e);
      }
   }

   private static void saveFavorites() {
      if (favorites != null) {
         try {
            CompoundTag tag = new CompoundTag();
            ListTag listTag = new ListTag();

            for (BogeyStyle style : favorites) {
               listTag.add(StringTag.valueOf(style.displayName.toString()));
            }

            tag.put("Favorites", listTag);
            NbtIo.write(tag, new File(Minecraft.getInstance().gameDirectory, "snr_favorite_styles.nbt").toPath());
         } catch (Exception e) {
            Railways.LOGGER.error("Failed to save favorite styles", e);
         }
      }
   }

   @Nullable
   public static BogeySize getSize(BogeyStyle style) {
      Iterator var1 = style.validSizes().iterator();
      return var1.hasNext() ? (BogeySize)var1.next() : null;
   }

   public static List<Pair<BogeyStyle, BogeySize>> getRenderCycle(BogeyStyle style) {
      return CACHED_RENDER_CYCLES.computeIfAbsent(style, s -> {
         List<Pair<BogeyStyle, BogeySize>> cycle = new ArrayList<>();

         for (BogeySize size : style.validSizes()) {
            cycle.add(Pair.of(style, size));
         }

         for (BogeyStyle subStyle : CRBogeyStyles.getSubStyles(style)) {
            for (BogeySize size : subStyle.validSizes()) {
               cycle.add(Pair.of(subStyle, size));
            }
         }

         return cycle;
      });
   }

   public static State[] getTrackCompat(BogeyEntry bogeyEntry) {
      return CACHED_COMPATS.computeIfAbsent(
         bogeyEntry,
         k -> new State[]{
            styleFits(bogeyEntry, CRTrackMaterials.CRTrackType.NARROW_GAUGE),
            styleFits(bogeyEntry, TrackType.STANDARD),
            styleFits(bogeyEntry, CRTrackMaterials.CRTrackType.WIDE_GAUGE)
         }
      );
   }

   private static State styleFits(BogeyEntry bogeyEntry, TrackType trackType) {
      if (CRBogeyStyles.styleFitsTrack(bogeyEntry.bogeyStyle(), trackType)) {
         return State.GREEN;
      }

      for (BogeyStyle subStyle : CRBogeyStyles.getSubStyles(bogeyEntry.bogeyStyle())) {
         if (CRBogeyStyles.styleFitsTrack(subStyle, trackType)) {
            return State.GREEN;
         }
      }

      return State.RED;
   }
}
