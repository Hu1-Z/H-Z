package org.thinkingstudio.mafglib.helper;

import com.google.common.base.Joiner;
import com.google.common.base.Stopwatch;
import com.google.common.hash.HashCode;
import com.mojang.logging.LogUtils;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;
import java.util.stream.Collectors;
import net.minecraft.SharedConstants;
import net.minecraft.data.CachedOutput;
import net.minecraft.data.DataProvider;
import net.minecraft.data.PackOutput;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.PackLocationInfo;
import net.minecraft.server.packs.PackResources;
import net.minecraft.server.packs.PackSelectionConfig;
import net.minecraft.server.packs.PackType;
import net.minecraft.server.packs.PackResources.ResourceOutput;
import net.minecraft.server.packs.metadata.MetadataSectionSerializer;
import net.minecraft.server.packs.metadata.pack.PackMetadataSection;
import net.minecraft.server.packs.repository.Pack;
import net.minecraft.server.packs.repository.PackSource;
import net.minecraft.server.packs.repository.RepositorySource;
import net.minecraft.server.packs.repository.Pack.Metadata;
import net.minecraft.server.packs.repository.Pack.Position;
import net.minecraft.server.packs.repository.Pack.ResourcesSupplier;
import net.minecraft.server.packs.resources.IoSupplier;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.ModList;
import net.neoforged.neoforge.common.data.ExistingFileHelper;
import net.neoforged.neoforge.resource.ResourcePackLoader;
import net.neoforged.neoforgespi.language.IModInfo;
import net.neoforged.neoforgespi.locating.IModFile;
import org.jetbrains.annotations.Nullable;
import org.slf4j.Logger;

@Deprecated(since = "1.21.4", forRemoval = true)
public final class RuntimePackHelper implements PackResources, RepositorySource, ResourcesSupplier, CachedOutput {
   private static final Logger LOGGER = LogUtils.getLogger();
   private static final Joiner PATH_JOINER = Joiner.on("/");
   private final IModFile file;
   private final PackType type;
   private final Position position;
   private final PackMetadataSection metadata;
   private final PackLocationInfo info;
   private final PackOutput output;
   private final ExistingFileHelper existingFileHelper;
   private final Map<Path, IoSupplier<InputStream>> resources = new HashMap<>();

   private RuntimePackHelper(String name, ModContainer modContainer, PackType type, Position position, Component title, Component description) {
      IModInfo modInfo = modContainer.getModInfo();
      String modId = modInfo.getModId();
      ResourceLocation packId = ResourceLocation.fromNamespaceAndPath(modId, name);
      this.file = modInfo.getOwningFile().getFile();
      this.type = type;
      this.position = position;
      this.metadata = new PackMetadataSection(description, SharedConstants.getCurrentVersion().getPackVersion(type));
      this.info = new PackLocationInfo(packId.toString(), title, PackSource.BUILT_IN, Optional.empty());
      this.output = new PackOutput(this.file.findResource(new String[]{""}));
      this.existingFileHelper = new ExistingFileHelper(Set.of(), Set.of(), false, null, null);
      Optional<String> logoFile = modInfo.getLogoFile();
      Optional<ResourcesSupplier> modResources = ResourcePackLoader.getPackFor(modInfo.getModId());
      if (logoFile.isPresent() && modResources.isPresent()) {
         PackLocationInfo packInfo = new PackLocationInfo("mod/" + modId, Component.empty(), PackSource.BUILT_IN, Optional.empty());
         PackResources packResources = modResources.get().openPrimary(packInfo);

         try {
            IoSupplier<InputStream> logoResource = packResources.getRootResource(logoFile.get().split("[/\\\\]"));
            this.resources.put(this.file.findResource(new String[]{"pack.png"}), logoResource);
         } catch (Throwable var17) {
            if (packResources != null) {
               try {
                  packResources.close();
               } catch (Throwable var16) {
                  var17.addSuppressed(var16);
               }
            }

            throw var17;
         }

         if (packResources != null) {
            packResources.close();
         }
      }
   }

   public static RuntimePackHelper simpleRuntimePack(String modId, PackType type) {
      ModContainer modContainer = (ModContainer)ModList.get().getModContainerById(modId).orElseThrow();
      MutableComponent title = Component.translatable("pack." + modId + ".runtime");
      MutableComponent description = Component.translatable("pack." + modId + ".runtime.description");
      return createRuntimePack("runtime", modContainer, type, Position.TOP, title, description);
   }

   public static RuntimePackHelper createRuntimePack(
      String name, ModContainer modContainer, PackType type, Position position, Component title, Component description
   ) {
      return new RuntimePackHelper(name, modContainer, type, position, title, description);
   }

   public ExistingFileHelper getExistingFileHelper() {
      return this.existingFileHelper;
   }

   public PackOutput getPackOutput() {
      return this.output;
   }

   public void addDataProvider(DataProvider provider) {
      LOGGER.info("Starting provider [{}] for runtime resource [{}]", provider, this.info.id());
      Stopwatch stopwatch = Stopwatch.createStarted();
      provider.run(this).join();
      LOGGER.info("{} finished after {} ms", provider, stopwatch.elapsed(TimeUnit.MILLISECONDS));
   }

   public PackLocationInfo location() {
      return this.info;
   }

   public PackResources openPrimary(PackLocationInfo info) {
      return this;
   }

   public PackResources openFull(PackLocationInfo info, Metadata metadata) {
      return this;
   }

   public void loadPacks(Consumer<Pack> loader) {
      loader.accept(Pack.readMetaAndCreate(this.info, this, this.type, new PackSelectionConfig(true, this.position, false)));
   }

   @Nullable
   public IoSupplier<InputStream> getRootResource(String... pathName) {
      Path path = this.file.findResource(pathName);
      return this.resources.get(path);
   }

   @Nullable
   public IoSupplier<InputStream> getResource(PackType type, ResourceLocation location) {
      Path path = this.file.findResource(new String[]{type.getDirectory(), location.getNamespace(), location.getPath()});
      return this.resources.get(path);
   }

   public void listResources(PackType type, String namespace, String directory, ResourceOutput output) {
      if (this.type == type) {
         Path namespacePath = this.file.findResource(new String[]{type.getDirectory(), namespace});
         Path directoryPath = namespacePath.resolve(directory);
         this.resources.forEach((path, resource) -> {
            if (path.startsWith(directoryPath)) {
               String file = PATH_JOINER.join(namespacePath.relativize(path));
               ResourceLocation location = ResourceLocation.tryBuild(namespace, file);
               if (location == null) {
                  LOGGER.warn("Invalid path in pack: {}:{}, ignoring", namespace, file);
               } else {
                  output.accept(location, resource);
               }
            }
         });
      }
   }

   public Set<String> getNamespaces(PackType type) {
      Path directoryPath = this.file.findResource(new String[]{type.getDirectory()});
      return this.resources.keySet().stream().map(path -> directoryPath.relativize(path).getName(0).toString()).distinct().filter(namespace -> {
         if (ResourceLocation.isValidNamespace(namespace)) {
            return true;
         }

         LOGGER.warn("Non [a-z0-9_.-] character in namespace {} in pack {}, ignoring", namespace, this.info.id());
         return false;
      }).collect(Collectors.toSet());
   }

   @Nullable
   public <T> T getMetadataSection(MetadataSectionSerializer<T> deserializer) {
      return (T)(deserializer == PackMetadataSection.TYPE ? this.metadata : null);
   }

   public void close() {
   }

   public void writeIfNeeded(Path filePath, byte[] data, HashCode hashCode) {
      this.resources.put(filePath, () -> new ByteArrayInputStream(data));
   }
}
