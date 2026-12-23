package com.sk89q.worldedit.util.asset;

import com.google.common.annotations.Beta;
import com.google.common.collect.HashBasedTable;
import com.google.common.collect.ImmutableList;
import com.google.common.collect.Lists;
import com.google.common.collect.Table;
import com.google.common.io.MoreFiles;
import com.sk89q.worldedit.WorldEdit;
import com.sk89q.worldedit.internal.util.LogManagerCompat;
import com.sk89q.worldedit.util.asset.holder.ImageHeightmap;
import java.io.IOException;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import org.apache.logging.log4j.Logger;

@Beta
public class AssetLoaders {
   private static final Logger LOGGER = LogManagerCompat.getLogger();
   private final List<AssetLoader<?>> assetLoaders = Lists.newArrayList();
   private final Table<Class<?>, String, AssetLoader<?>> assetLoaderRegistration = HashBasedTable.create();
   private final WorldEdit worldEdit;
   private Path assetsDir;

   public AssetLoaders(WorldEdit worldEdit) {
      this.worldEdit = worldEdit;
   }

   public void init() {
      this.assetsDir = this.worldEdit.getWorkingDirectoryPath("assets");

      try {
         Files.createDirectories(this.assetsDir);
      } catch (IOException e) {
         LOGGER.warn("Failed to create asset directory", e);
      }

      this.registerAssetLoader(new ImageHeightmapLoader(this.worldEdit, this.assetsDir), ImageHeightmap.class);
   }

   public void uninit() {
      this.assetsDir = null;
      this.assetLoaderRegistration.clear();
   }

   public <T> void registerAssetLoader(AssetLoader<T> loader, Class<T> assetClass) {
      this.assetLoaders.add(loader);

      for (String extension : loader.getAllowedExtensions()) {
         if (this.assetLoaderRegistration.contains(assetClass, extension)) {
            LOGGER.warn(
               String.format(
                  "Tried to register asset loader '%s' with extension '%s' and asset class '%s', but it is already registered to '%s'",
                  loader.getClass().getName(),
                  extension,
                  assetClass.getName(),
                  ((AssetLoader)this.assetLoaderRegistration.get(assetClass, extension)).getClass().getName()
               )
            );
         } else {
            this.assetLoaderRegistration.put(assetClass, extension, loader);
         }
      }
   }

   public <T> Optional<AssetLoader<T>> getAssetLoader(Class<T> assetClass, String filename) {
      if (!this.assetLoaderRegistration.containsRow(assetClass)) {
         return Optional.empty();
      }

      Path directPath = this.assetsDir.resolve(filename);
      String ext = MoreFiles.getFileExtension(directPath);
      if (Files.exists(directPath) && this.assetLoaderRegistration.contains(assetClass, ext)) {
         return Optional.ofNullable((AssetLoader<T>)this.assetLoaderRegistration.get(assetClass, ext));
      }

      for (Entry<String, AssetLoader<?>> entry : this.assetLoaderRegistration.row(assetClass).entrySet()) {
         Path extensionPath = this.assetsDir.resolve(filename + "." + entry.getKey());
         if (Files.exists(extensionPath)) {
            return Optional.ofNullable((AssetLoader<T>)entry.getValue());
         }
      }

      return Optional.empty();
   }

   public <T> List<AssetLoader<T>> getAssetLoaders(Class<T> assetClass) {
      return !this.assetLoaderRegistration.containsRow(assetClass)
         ? ImmutableList.of()
         : ImmutableList.copyOf(this.assetLoaderRegistration.row(assetClass).values());
   }

   public List<Path> getFilesForAsset(Class<?> assetClass) {
      Set<String> extensions = this.assetLoaderRegistration.row(assetClass).keySet();

      try (DirectoryStream<Path> stream = Files.newDirectoryStream(this.assetsDir, entry -> extensions.contains(MoreFiles.getFileExtension(entry)))) {
         return ImmutableList.copyOf(stream);
      } catch (IOException e) {
         LOGGER.warn("Failed to get files for asset type " + assetClass.getName(), e);
         return ImmutableList.of();
      }
   }

   public List<AssetLoader<?>> getAssetLoaders() {
      return ImmutableList.copyOf(this.assetLoaders);
   }
}
