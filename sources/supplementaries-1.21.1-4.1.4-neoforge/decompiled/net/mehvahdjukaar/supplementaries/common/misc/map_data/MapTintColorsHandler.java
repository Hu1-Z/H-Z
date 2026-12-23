package net.mehvahdjukaar.supplementaries.common.misc.map_data;

import com.google.common.base.Preconditions;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData;
import net.mehvahdjukaar.moonlight.api.map.MapDataRegistry;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData.DirtyCounter;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData.Type;
import net.mehvahdjukaar.moonlight.api.util.Utils;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.reg.ClientRegistry;
import net.mehvahdjukaar.supplementaries.reg.ModTags;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.Holder.Reference;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.ColorResolver;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.biome.Biome;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BushBlock;
import net.minecraft.world.level.block.LeavesBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.lighting.LevelLightEngine;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import org.jetbrains.annotations.Nullable;

public class MapTintColorsHandler {
   public static final Type<MapTintColorsHandler.Patch, MapTintColorsHandler.ColorData> COLOR_DATA = MapDataRegistry.registerCustomMapSavedData(
      Supplementaries.res("color_data"), MapTintColorsHandler.ColorData::new, MapTintColorsHandler.Patch.STREAM_CODEC
   );
   protected static final int DITHERING = 1;
   private static final Map<Block, Integer> BLOCK_IDS_CACHE = new ConcurrentHashMap<>();
   private static final Map<Integer, Block> IDS_TO_BLOCK_CACHE = new ConcurrentHashMap<>();
   private static final Map<Holder<Biome>, Integer> BIOME_IDS_CACHE = new ConcurrentHashMap<>();
   private static final Map<Integer, Holder<Biome>> IDS_TO_BIOME_CACHE = new ConcurrentHashMap<>();

   public static void init() {
   }

   public static MapTintColorsHandler.ColorData getColorData(MapItemSavedData data) {
      return (MapTintColorsHandler.ColorData)COLOR_DATA.get(data);
   }

   @Nullable
   public static Block getSimilarColoredBlock(Block block) {
      Reference<Block> blockReference = block.builtInRegistryHolder();
      if (blockReference.is(ModTags.NOT_TINTED_ON_MAPS)) {
         return null;
      } else if (blockReference.is(ModTags.TINTED_ON_MAPS_GC)) {
         return block instanceof BushBlock ? Blocks.SHORT_GRASS : Blocks.GRASS_BLOCK;
      } else if (blockReference.is(ModTags.TINTED_ON_MAPS_FC) || block instanceof LeavesBlock) {
         return Blocks.OAK_LEAVES;
      } else if (blockReference.is(ModTags.TINTED_ON_MAPS_WC)) {
         return Blocks.WATER;
      } else {
         return blockReference.is(ModTags.TINTED_ON_MAPS_GENERIC) ? block : null;
      }
   }

   public static void clearIdCache() {
      IDS_TO_BLOCK_CACHE.clear();
      BLOCK_IDS_CACHE.clear();
      IDS_TO_BIOME_CACHE.clear();
      BIOME_IDS_CACHE.clear();
   }

   private static int getBlockId(Block block) {
      return BLOCK_IDS_CACHE.computeIfAbsent(block, BuiltInRegistries.BLOCK::getId);
   }

   private static Block getBlockFromId(int id) {
      return IDS_TO_BLOCK_CACHE.computeIfAbsent(id, BuiltInRegistries.BLOCK::byId);
   }

   private static int getBiomeId(Holder<Biome> biome, RegistryAccess registryAccess) {
      return BIOME_IDS_CACHE.computeIfAbsent(biome, r -> {
         Registry<Biome> biomeReg = registryAccess.registryOrThrow(Registries.BIOME);
         return biomeReg.getId((Biome)r.value());
      });
   }

   private static Holder<Biome> getBiomeFromId(int id, RegistryAccess registryAccess) {
      return IDS_TO_BIOME_CACHE.computeIfAbsent(id, r -> {
         Registry<Biome> biomeReg = registryAccess.registryOrThrow(Registries.BIOME);
         return (Holder<Biome>)biomeReg.getHolder(r).orElseThrow();
      });
   }

   public record BlockAndBiome(Block block, Holder<Biome> biome) {
      public static MapTintColorsHandler.BlockAndBiome of(Block block, Holder<Biome> biome) {
         return new MapTintColorsHandler.BlockAndBiome(block, biome);
      }
   }

   public static class ColorData implements CustomMapData<MapTintColorsHandler.Counter, MapTintColorsHandler.Patch>, BlockAndTintGetter {
      public static final int BIOME_SIZE = 4;
      public static final String MIN_X = "min_x";
      public static final String MAX_X = "max_x";
      public static final String MIN_Z = "min_z";
      private final List<Holder<Biome>> biomesIndexesPalette = new ArrayList<>();
      private final List<Block> blockIndexesPalette = new ArrayList<>();
      private byte[][] data = null;
      MapTintColorsHandler.BlockAndBiome lastEntryHack;

      protected boolean isEmpty() {
         return this.data == null;
      }

      @Nullable
      protected MapTintColorsHandler.BlockAndBiome getEntry(int x, int z) {
         if (this.data == null) {
            return null;
         } else if (x < 0 || x >= 128 || z < 0 || z >= 128) {
            return null;
         } else if (this.data[x] != null) {
            int paletteIndex = this.paletteIndex(x, z);
            return this.unpackPaletteIndex(paletteIndex);
         } else {
            return null;
         }
      }

      @Nullable
      private MapTintColorsHandler.BlockAndBiome unpackPaletteIndex(int packed) {
         if (packed == 0) {
            return null;
         }

         int bi = --packed & 15;
         int bli = packed >> 4;
         return bi < this.blockIndexesPalette.size() && bli < this.biomesIndexesPalette.size()
            ? MapTintColorsHandler.BlockAndBiome.of(this.blockIndexesPalette.get(bi), this.biomesIndexesPalette.get(bli))
            : null;
      }

      protected byte packPaletteIndex(MapTintColorsHandler.BlockAndBiome entry) {
         int blockIndex = this.blockIndexesPalette.indexOf(entry.block);
         int biomeIndex = this.biomesIndexesPalette.indexOf(entry.biome);
         return (byte)((blockIndex & 15 | biomeIndex << 4) + 1);
      }

      protected int paletteIndex(int x, int z) {
         return this.data != null && this.data[x] != null ? Byte.toUnsignedInt(this.data[x][z]) : 0;
      }

      private void addEntry(MapItemSavedData md, int x, int z, MapTintColorsHandler.BlockAndBiome entry) {
         Block block = entry.block;
         boolean changedBlock;
         if (!this.blockIndexesPalette.contains(block)) {
            if (this.blockIndexesPalette.size() >= 16) {
               return;
            }

            this.blockIndexesPalette.add(block);
            changedBlock = true;
         } else {
            changedBlock = false;
         }

         Holder<Biome> biome = entry.biome;
         boolean changedBiome;
         if (!this.biomesIndexesPalette.contains(biome)) {
            if (this.biomesIndexesPalette.size() >= 16) {
               return;
            }

            this.biomesIndexesPalette.add(biome);
            changedBiome = true;
         } else {
            changedBiome = false;
         }

         if (this.data == null) {
            this.data = new byte[128][];
         }

         if (this.data[x] == null) {
            this.data[x] = new byte[128];
         }

         this.data[x][z] = this.packPaletteIndex(entry);
         this.setDirty(md, counter -> counter.markDirty(x, z, changedBiome, changedBlock));
      }

      public void load(CompoundTag tag, Provider provider) {
         if (tag.contains("palette")) {
            CompoundTag t = tag.getCompound("palette");
            int minX = 0;
            int maxX = 127;
            int minZ = 0;

            for (int x = minX; x <= maxX; x++) {
               byte[] rowData = t.getByteArray("pos_" + x);
               if (this.data == null) {
                  this.data = new byte[128][];
               }

               if (this.data[x] == null) {
                  this.data[x] = new byte[128];
               }

               System.arraycopy(rowData, 0, this.data[x], minZ, rowData.length);
            }
         }

         if (tag.contains("biomes")) {
            this.biomesIndexesPalette.clear();
            ListTag biomes = tag.getList("biomes", 10);

            for (int j = 0; j < biomes.size(); j++) {
               CompoundTag c = biomes.getCompound(j);
               int i = c.getByte("index");
               String id = c.getString("id");

               try {
                  ResourceKey<Biome> resourceKey = ResourceKey.create(Registries.BIOME, ResourceLocation.parse(id));
                  provider.lookupOrThrow(Registries.BIOME).get(resourceKey).ifPresent(b -> this.biomesIndexesPalette.add(i, b));
               } catch (Exception error) {
                  Supplementaries.LOGGER.error("Error loading biome palette index {} with id {}", i, id, error);
                  Supplementaries.error();
               }
            }
         }

         if (tag.contains("blocks")) {
            this.blockIndexesPalette.clear();
            ListTag blocks = tag.getList("blocks", 10);

            for (int j = 0; j < blocks.size(); j++) {
               CompoundTag c = blocks.getCompound(j);
               int i = c.getByte("index");
               String id = c.getString("id");
               this.blockIndexesPalette.add(i, (Block)BuiltInRegistries.BLOCK.get(ResourceLocation.parse(id)));
            }
         }
      }

      public void save(CompoundTag tag, Provider registries) {
         if (this.data != null) {
            this.clearUnusedPalette();
            CompoundTag t = new CompoundTag();

            for (int x = 0; x <= 127; x++) {
               if (this.data[x] != null) {
                  byte[] rowData = new byte[128];
                  System.arraycopy(this.data[x], 0, rowData, 0, rowData.length);
                  t.putByteArray("pos_" + x, rowData);
               }
            }

            tag.put("palette", t);
            if (!this.biomesIndexesPalette.isEmpty()) {
               ListTag biomesList = new ListTag();

               for (int i = 0; i < this.biomesIndexesPalette.size(); i++) {
                  CompoundTag biomeTag = new CompoundTag();
                  biomeTag.putByte("index", (byte)i);
                  biomeTag.putString("id", this.biomesIndexesPalette.get(i).getRegisteredName());
                  biomesList.add(biomeTag);
               }

               tag.put("biomes", biomesList);
            }

            if (!this.blockIndexesPalette.isEmpty()) {
               ListTag blocksList = new ListTag();

               for (int i = 0; i < this.blockIndexesPalette.size(); i++) {
                  CompoundTag blockTag = new CompoundTag();
                  blockTag.putByte("index", (byte)i);
                  blockTag.putString("id", Utils.getID(this.blockIndexesPalette.get(i)).toString());
                  blocksList.add(blockTag);
               }

               tag.put("blocks", blocksList);
            }
         }
      }

      private void clearUnusedPalette() {
      }

      public MapTintColorsHandler.Patch createUpdatePatch(MapTintColorsHandler.Counter dc) {
         int minX = dc.minDirtyX;
         int maxX = dc.maxDirtyX;
         int minZ = dc.minDirtyZ;
         int maxZ = dc.maxDirtyZ;
         boolean pos = dc.posDirty;
         boolean block = dc.blockDirty;
         boolean biome = dc.biomesDirty;
         Int2ObjectArrayMap<byte[]> positions = null;
         if (pos && this.data != null && (minX != maxX || minZ != maxZ)) {
            positions = new Int2ObjectArrayMap();

            for (int x = minX; x <= maxX; x++) {
               byte[] rowData = new byte[maxZ - minZ + 1];
               if (this.data[x] != null) {
                  System.arraycopy(this.data[x], minZ, rowData, 0, rowData.length);
               }

               positions.put(x, rowData);
            }
         }

         return new MapTintColorsHandler.Patch(
            minX,
            maxX,
            minZ,
            Optional.ofNullable(positions),
            biome ? Optional.of(this.biomesIndexesPalette) : Optional.empty(),
            block ? Optional.of(this.blockIndexesPalette) : Optional.empty()
         );
      }

      public void applyUpdatePatch(MapTintColorsHandler.Patch patch) {
         if (patch.positions.isPresent()) {
            Int2ObjectArrayMap<byte[]> positions = patch.positions.get();
            int minX = patch.minX;
            int maxX = patch.maxX;
            int minZ = patch.minZ;

            for (int x = minX; x <= maxX; x++) {
               if (this.data == null) {
                  this.data = new byte[128][];
               }

               if (this.data[x] == null) {
                  this.data[x] = new byte[128];
               }

               byte[] rowData = (byte[])positions.get(x);
               System.arraycopy(Preconditions.checkNotNull(rowData), 0, this.data[x], minZ, rowData.length);
            }
         }

         if (patch.biomes.isPresent()) {
            this.biomesIndexesPalette.clear();
            this.biomesIndexesPalette.addAll(patch.biomes.get());
         }

         if (patch.blocks.isPresent()) {
            this.blockIndexesPalette.clear();
            this.blockIndexesPalette.addAll(patch.blocks.get());
         }
      }

      public boolean persistOnCopyOrLock() {
         return true;
      }

      public boolean persistOnRescale() {
         return false;
      }

      public Type<MapTintColorsHandler.Patch, ?> getType() {
         return MapTintColorsHandler.COLOR_DATA;
      }

      public MapTintColorsHandler.Counter createDirtyCounter() {
         return new MapTintColorsHandler.Counter();
      }

      public void markColored(int x, int z, Block block, Level level, BlockPos pos, MapItemSavedData data) {
         Block simplifiedBlock = MapTintColorsHandler.getSimilarColoredBlock(block);
         if (simplifiedBlock != null) {
            boolean odd = x % 2 == 0 ^ z % 2 == 1;
            pos = pos.offset(odd ? 1 : -1, 0, odd ? 1 : -1);
            Holder<Biome> biome = level.getBiome(pos);
            MapTintColorsHandler.BlockAndBiome pair = MapTintColorsHandler.BlockAndBiome.of(simplifiedBlock, biome);
            if (!Objects.equals(this.getEntry(x, z), pair)) {
               this.addEntry(data, x, z, pair);
            }
         } else if (this.data != null && this.data[x] != null && this.data[x][z] != 0) {
            this.data[x][z] = 0;
            this.setDirty(data, counter -> counter.markDirty(x, z, false, false));

            for (byte b : this.data[x]) {
               if (b != 0) {
                  return;
               }
            }

            this.data[x] = null;
         }
      }

      @Nullable
      public BlockEntity getBlockEntity(BlockPos pos) {
         return null;
      }

      public BlockState getBlockState(BlockPos pos) {
         MapTintColorsHandler.BlockAndBiome entry = this.getEntry(pos.getX(), pos.getZ());
         return entry == null ? Blocks.AIR.defaultBlockState() : entry.block.defaultBlockState();
      }

      public FluidState getFluidState(BlockPos pos) {
         return this.getBlockState(pos).getFluidState();
      }

      public int getHeight() {
         return 0;
      }

      public int getMinBuildHeight() {
         return 0;
      }

      public float getShade(Direction direction, boolean shade) {
         return 0.0F;
      }

      public LevelLightEngine getLightEngine() {
         return ClientRegistry.getLightEngine();
      }

      public int getBlockTint(BlockPos pos, ColorResolver colorResolver) {
         if (this.lastEntryHack != null) {
            if (pos != null && colorResolver != null) {
               int x = pos.getX();
               int z = pos.getZ();
               Biome b = (Biome)this.lastEntryHack.biome.value();
               boolean odd = x % 2 == 0 ^ z % 2 == 1;
               pos = pos.offset(odd ? 1 : -1, 0, odd ? 1 : -1);
               return colorResolver.getColor(b, pos.getX() + 0.5, pos.getZ() + 0.5);
            } else {
               throw new IllegalStateException("Block position of Color resolvers were null. How? " + pos + colorResolver);
            }
         } else {
            return 0;
         }
      }

      public void clear() {
         this.data = null;
         this.biomesIndexesPalette.clear();
         this.blockIndexesPalette.clear();
      }
   }

   public static class Counter implements DirtyCounter {
      private int minDirtyX = 0;
      private int maxDirtyX = 127;
      private int minDirtyZ = 0;
      private int maxDirtyZ = 127;
      private boolean posDirty = true;
      private boolean blockDirty = true;
      private boolean biomesDirty = true;

      public void markDirty(int x, int z, boolean changedBiome, boolean changedBlock) {
         if (changedBiome) {
            this.biomesDirty = true;
         }

         if (changedBlock) {
            this.blockDirty = true;
         }

         if (this.posDirty) {
            this.minDirtyX = Math.min(this.minDirtyX, x);
            this.minDirtyZ = Math.min(this.minDirtyZ, z);
            this.maxDirtyX = Math.max(this.maxDirtyX, x);
            this.maxDirtyZ = Math.max(this.maxDirtyZ, z);
         } else {
            this.posDirty = true;
            this.minDirtyX = x;
            this.minDirtyZ = z;
            this.maxDirtyX = x;
            this.maxDirtyZ = z;
         }
      }

      public boolean isDirty() {
         return this.posDirty || this.biomesDirty || this.blockDirty;
      }

      public void clearDirty() {
         this.biomesDirty = false;
         this.blockDirty = false;
         this.posDirty = false;
         this.minDirtyX = 0;
         this.minDirtyZ = 0;
         this.maxDirtyX = 0;
         this.maxDirtyZ = 0;
      }
   }

   public record Patch(
      int minX, int maxX, int minZ, Optional<Int2ObjectArrayMap<byte[]>> positions, Optional<List<Holder<Biome>>> biomes, Optional<List<Block>> blocks
   ) {
      public static final StreamCodec<RegistryFriendlyByteBuf, MapTintColorsHandler.Patch> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, MapTintColorsHandler.Patch>() {
         public MapTintColorsHandler.Patch decode(RegistryFriendlyByteBuf buf) {
            int minX = 0;
            int maxX = 0;
            int minZ = 0;
            boolean hasPositions = buf.readBoolean();
            Int2ObjectArrayMap<byte[]> positions = null;
            if (hasPositions) {
               minX = buf.readInt();
               maxX = buf.readInt();
               minZ = buf.readInt();
               int size = buf.readVarInt();
               positions = new Int2ObjectArrayMap(size);

               for (int i = 0; i < size; i++) {
                  int x = buf.readVarInt();
                  byte[] rowData = buf.readByteArray();
                  positions.put(x, rowData);
               }
            }

            boolean hasBiomes = buf.readBoolean();
            List<Holder<Biome>> biomes = null;
            if (hasBiomes) {
               int size = buf.readVarInt();
               biomes = new ArrayList<>(size);

               for (int i = 0; i < size; i++) {
                  int id = buf.readVarInt();
                  biomes.add(MapTintColorsHandler.getBiomeFromId(id, buf.registryAccess()));
               }
            }

            boolean hasBlocks = buf.readBoolean();
            List<Block> blocks = null;
            if (hasBlocks) {
               int size = buf.readVarInt();
               blocks = new ArrayList<>(size);

               for (int i = 0; i < size; i++) {
                  int id = buf.readVarInt();
                  blocks.add(MapTintColorsHandler.getBlockFromId(id));
               }
            }

            return new MapTintColorsHandler.Patch(minX, maxX, minZ, Optional.ofNullable(positions), Optional.ofNullable(biomes), Optional.ofNullable(blocks));
         }

         public void encode(RegistryFriendlyByteBuf buf, MapTintColorsHandler.Patch patch) {
            if (patch.positions.isPresent()) {
               buf.writeBoolean(true);
               buf.writeInt(patch.minX);
               buf.writeInt(patch.maxX);
               buf.writeInt(patch.minZ);
               Int2ObjectArrayMap<byte[]> positions = patch.positions.get();
               buf.writeVarInt(positions.size());
               ObjectIterator var4 = positions.int2ObjectEntrySet().iterator();

               while (var4.hasNext()) {
                  Entry<byte[]> entry = (Entry<byte[]>)var4.next();
                  buf.writeVarInt(entry.getIntKey());
                  byte[] rowData = (byte[])entry.getValue();
                  buf.writeByteArray(rowData);
               }
            } else {
               buf.writeBoolean(false);
            }

            if (patch.biomes.isPresent()) {
               buf.writeBoolean(true);
               List<Holder<Biome>> biomes = patch.biomes.get();
               buf.writeVarInt(biomes.size());

               for (Holder<Biome> biome : biomes) {
                  int id = MapTintColorsHandler.getBiomeId(biome, buf.registryAccess());
                  buf.writeVarInt(id);
               }
            } else {
               buf.writeBoolean(false);
            }

            if (patch.blocks.isPresent()) {
               buf.writeBoolean(true);
               List<Block> blocks = patch.blocks.get();
               buf.writeVarInt(blocks.size());

               for (Block block : blocks) {
                  int id = MapTintColorsHandler.getBlockId(block);
                  buf.writeVarInt(id);
               }
            } else {
               buf.writeBoolean(false);
            }
         }
      };
   }
}
