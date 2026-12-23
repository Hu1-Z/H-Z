package fi.dy.masa.malilib.util;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.minecraft.client.Minecraft;
import net.minecraft.client.server.IntegratedServer;
import net.minecraft.core.Holder;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.SectionPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.biome.Biomes;
import net.minecraft.world.level.chunk.ChunkAccess;
import net.minecraft.world.level.chunk.LevelChunk;
import net.minecraft.world.level.dimension.DimensionType;

public class WorldUtils {
   public static String getDimensionId(Level world) {
      ResourceLocation id = world.dimension().location();
      return id != null ? id.getNamespace() + "_" + id.getPath() : "__fallback";
   }

   @Nullable
   public static Level getBestWorld(Minecraft mc) {
      IntegratedServer server = mc.getSingleplayerServer();
      return (Level)(mc.level != null && server != null ? server.getLevel(mc.level.dimension()) : mc.level);
   }

   @Nullable
   public static LevelChunk getBestChunk(int chunkX, int chunkZ, Minecraft mc) {
      IntegratedServer server = mc.getSingleplayerServer();
      LevelChunk chunk = null;
      if (mc.level != null && server != null) {
         ServerLevel world = server.getLevel(mc.level.dimension());
         if (world != null) {
            chunk = world.getChunk(chunkX, chunkZ);
         }
      }

      if (chunk != null) {
         return chunk;
      } else {
         return mc.level != null ? mc.level.getChunk(chunkX, chunkZ) : null;
      }
   }

   public static int getHighestSectionYOffset(ChunkAccess chunk) {
      int yMax = chunk.getHighestFilledSectionIndex();
      return yMax == -1 ? chunk.getMinBuildHeight() : SectionPos.sectionToBlockCoord(chunk.getSectionYFromSectionIndex(yMax));
   }

   public static Holder<DimensionType> getDimensionTypeEntry(DimensionType key, @Nonnull RegistryAccess registry) {
      try {
         return registry.registryOrThrow(Registries.DIMENSION_TYPE).wrapAsHolder(key);
      } catch (Exception e) {
         return null;
      }
   }

   public static Holder<DimensionType> getDimensionTypeEntry(ResourceLocation id, @Nonnull RegistryAccess registry) {
      try {
         return (Holder<DimensionType>)registry.registryOrThrow(Registries.DIMENSION_TYPE).getHolder(id).orElseThrow();
      } catch (Exception e) {
         return null;
      }
   }

   public static Holder<DimensionType> getDimensionTypeEntry(String id, @Nonnull RegistryAccess registry) {
      try {
         return (Holder<DimensionType>)registry.registryOrThrow(Registries.DIMENSION_TYPE).getHolder(ResourceLocation.tryParse(id)).orElseThrow();
      } catch (Exception e) {
         return null;
      }
   }

   public static Holder<Biome> getBiomeEntry(ResourceKey<Biome> key, @Nonnull RegistryAccess registry) {
      try {
         return (Holder<Biome>)registry.registryOrThrow(Registries.BIOME).getHolder(key).orElse(null);
      } catch (Exception e) {
         return null;
      }
   }

   public static Holder<Biome> getBiomeEntry(ResourceLocation id, @Nonnull RegistryAccess registry) {
      try {
         return (Holder<Biome>)registry.registryOrThrow(Registries.BIOME).getHolder(id).orElseThrow();
      } catch (Exception e) {
         return null;
      }
   }

   public static Holder<Biome> getBiomeEntry(String id, @Nonnull RegistryAccess registry) {
      try {
         return (Holder<Biome>)registry.registryOrThrow(Registries.BIOME).getHolder(ResourceLocation.tryParse(id)).orElseThrow();
      } catch (Exception e) {
         return null;
      }
   }

   public static Holder<Biome> getPlains(@Nonnull RegistryAccess registry) {
      return getBiomeEntry(Biomes.PLAINS, registry);
   }

   public static Holder<Biome> getWastes(@Nonnull RegistryAccess registry) {
      return getBiomeEntry(Biomes.NETHER_WASTES, registry);
   }

   public static Holder<Biome> getTheEnd(@Nonnull RegistryAccess registry) {
      return getBiomeEntry(Biomes.THE_END, registry);
   }
}
