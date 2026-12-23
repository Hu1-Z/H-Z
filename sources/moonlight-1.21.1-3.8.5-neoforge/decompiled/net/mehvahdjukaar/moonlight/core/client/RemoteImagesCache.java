package net.mehvahdjukaar.moonlight.core.client;

import com.mojang.blaze3d.platform.NativeImage;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.mehvahdjukaar.moonlight.api.client.gui.Icon;
import net.mehvahdjukaar.moonlight.api.resources.textures.SpriteUtils;
import net.mehvahdjukaar.moonlight.api.util.FileDownloadUtils;
import net.mehvahdjukaar.moonlight.core.Moonlight;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.texture.DynamicTexture;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.Nullable;

public final class RemoteImagesCache {
   private static final Map<String, Optional<Icon>> CACHE = new ConcurrentHashMap<>();

   @Nullable
   public static Icon get(String key, String url) {
      Optional<Icon> cached = CACHE.get(key);
      if (cached != null) {
         return cached.orElse(null);
      }

      if (CACHE.putIfAbsent(key, Optional.empty()) == null) {
         startLoad(key, url);
      }

      return null;
   }

   private static void startLoad(String key, String url) {
      Thread t = new Thread(() -> {
         try {
            byte[] bytes = FileDownloadUtils.readBytes(url);
            NativeImage image = SpriteUtils.readImage(bytes);
            Minecraft mc = Minecraft.getInstance();
            mc.execute(() -> {
               try {
                  ResourceLocation id = Moonlight.res("remote_mod_icon/" + key.toLowerCase(Locale.ROOT).replaceAll("[^a-z0-9_.-]", "_"));
                  mc.getTextureManager().register(id, new DynamicTexture(image));
                  CACHE.put(key, Optional.of(new Icon(id, image.getWidth(), image.getHeight())));
               } catch (Exception e) {
                  image.close();
                  Moonlight.LOGGER.warn("Failed to register remote icon for {}", key, ex);
               }
            });
         } catch (Exception e) {
            Moonlight.LOGGER.warn("Failed to fetch remote icon for {} from {}: {}", key, url, e.toString());
         }
      }, "Moonlight Icon Fetcher " + key);
      t.setDaemon(true);
      t.start();
   }
}
