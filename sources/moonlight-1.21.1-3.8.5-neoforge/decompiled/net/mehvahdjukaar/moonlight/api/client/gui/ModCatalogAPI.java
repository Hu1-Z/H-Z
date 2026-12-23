package net.mehvahdjukaar.moonlight.api.client.gui;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public final class ModCatalogAPI {
   private static final List<ModCatalogAPI.Catalog> CATALOGS = new ArrayList<>();

   public static synchronized void register(ModCatalogAPI.Catalog catalog) {
      CATALOGS.add(catalog);
   }

   public static synchronized void register(final Component author, List<ModCatalogAPI.Entry> mods) {
      final List<ModCatalogAPI.Entry> copy = List.copyOf(mods);
      register(new ModCatalogAPI.Catalog() {
         @Override
         public Component author() {
            return author;
         }

         @Override
         public List<ModCatalogAPI.Entry> mods() {
            return copy;
         }
      });
   }

   @Internal
   public static synchronized List<ModCatalogAPI.Catalog> getCatalogs() {
      return List.copyOf(CATALOGS);
   }

   public interface Catalog {
      Component author();

      List<ModCatalogAPI.Entry> mods();

      default boolean isLoading() {
         return false;
      }

      default void onScreenOpened() {
      }
   }

   public record Entry(String modId, String name, String description, @Nullable String iconUrl, @Nullable String curseforgeUrl, @Nullable String modrinthUrl) {
      public static final Codec<ModCatalogAPI.Entry> CODEC = RecordCodecBuilder.create(
         i -> i.group(
               Codec.STRING.fieldOf("id").forGetter(ModCatalogAPI.Entry::modId),
               Codec.STRING.fieldOf("name").forGetter(ModCatalogAPI.Entry::name),
               Codec.STRING.optionalFieldOf("description", "").forGetter(ModCatalogAPI.Entry::description),
               Codec.STRING.optionalFieldOf("icon").forGetter(e -> Optional.ofNullable(e.iconUrl)),
               Codec.STRING.optionalFieldOf("curseforge").forGetter(e -> Optional.ofNullable(e.curseforgeUrl)),
               Codec.STRING.optionalFieldOf("modrinth").forGetter(e -> Optional.ofNullable(e.modrinthUrl))
            )
            .apply(
               i,
               (id, name, desc, icon, cf, mr) -> new ModCatalogAPI.Entry(
                  id, name, desc, (String)icon.orElse(null), (String)cf.orElse(null), (String)mr.orElse(null)
               )
            )
      );

      @Nullable
      public String firstPageUrl() {
         if (this.curseforgeUrl != null) {
            return this.curseforgeUrl;
         } else {
            return this.modrinthUrl != null ? this.modrinthUrl : null;
         }
      }
   }
}
