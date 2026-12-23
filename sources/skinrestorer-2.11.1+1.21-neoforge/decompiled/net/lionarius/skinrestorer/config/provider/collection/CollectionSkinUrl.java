package net.lionarius.skinrestorer.config.provider.collection;

import java.net.URI;
import net.lionarius.skinrestorer.SkinRestorer;
import net.lionarius.skinrestorer.skin.SkinVariant;
import net.lionarius.skinrestorer.util.gson.GsonPostProcessable;
import org.jetbrains.annotations.Nullable;

public final class CollectionSkinUrl implements CollectionSkinSource, GsonPostProcessable {
   private String url = "";
   private SkinVariant variant = SkinVariant.CLASSIC;
   @Nullable
   private String name = null;

   @Nullable
   @Override
   public URI uri() {
      try {
         return this.url.isEmpty() ? null : new URI(this.url);
      } catch (Exception e) {
         SkinRestorer.LOGGER.warn("Invalid URI: {}", this.url, e);
         return null;
      }
   }

   @Override
   public SkinVariant variant() {
      return this.variant;
   }

   @Nullable
   @Override
   public String name() {
      return this.name;
   }

   @Override
   public void gsonPostProcess() {
      if (this.url == null) {
         this.url = "";
      }

      if (this.variant == null) {
         this.variant = SkinVariant.CLASSIC;
      }

      if (this.name != null && this.name.isBlank()) {
         this.name = null;
      }
   }
}
