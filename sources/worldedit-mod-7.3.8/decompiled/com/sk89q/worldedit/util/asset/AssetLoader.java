package com.sk89q.worldedit.util.asset;

import com.google.common.annotations.Beta;
import com.google.common.cache.Cache;
import com.google.common.cache.CacheBuilder;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.util.io.file.FilenameException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import javax.annotation.Nullable;

@Beta
public abstract class AssetLoader<T> {
   private final Cache<String, T> assets = CacheBuilder.newBuilder().expireAfterAccess(5L, TimeUnit.MINUTES).build();
   private final WorldEdit worldEdit;
   private final Path assetDir;

   public AssetLoader(WorldEdit worldEdit, Path assetDir) {
      this.worldEdit = worldEdit;
      this.assetDir = assetDir;
   }

   @Nullable
   public T getAsset(String path) {
      T cached = (T)this.assets.getIfPresent(path);
      if (cached != null) {
         return cached;
      }

      if (!Files.isDirectory(this.assetDir)) {
         return null;
      }

      String[] extensions = this.getAllowedExtensions().toArray(new String[0]);

      Path file;
      try {
         file = this.worldEdit.getSafeOpenFile(null, this.assetDir.toFile(), path, extensions[0], extensions).toPath();
      } catch (FilenameException e) {
         return null;
      }

      T asset;
      try {
         asset = this.loadAssetFromPath(file);
         if (asset == null) {
            return null;
         }
      } catch (Exception e) {
         WorldEdit.logger.error("Error reading asset file directory", e);
         return null;
      }

      this.assets.put(path, asset);
      return asset;
   }

   @Nullable
   protected abstract T loadAssetFromPath(Path path) throws Exception;

   public abstract Set<String> getAllowedExtensions();
}
