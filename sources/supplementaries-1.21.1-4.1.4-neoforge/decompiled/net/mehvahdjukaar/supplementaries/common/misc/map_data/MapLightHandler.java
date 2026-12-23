package net.mehvahdjukaar.supplementaries.common.misc.map_data;

import com.mojang.blaze3d.platform.NativeImage;
import it.unimi.dsi.fastutil.ints.Int2ObjectArrayMap;
import it.unimi.dsi.fastutil.ints.Int2ObjectMap.Entry;
import it.unimi.dsi.fastutil.objects.ObjectIterator;
import java.util.Objects;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData;
import net.mehvahdjukaar.moonlight.api.map.MapDataRegistry;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData.DirtyCounter;
import net.mehvahdjukaar.moonlight.api.map.CustomMapData.Type;
import net.mehvahdjukaar.moonlight.api.platform.network.NetworkHelper;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.network.ClientBoundSyncAmbientLightPacket;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.saveddata.maps.MapItemSavedData;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

public class MapLightHandler {
   public static final Type<MapLightHandler.Patch, MapLightHandler.LightData> LIGHT_DATA = MapDataRegistry.registerCustomMapSavedData(
      Supplementaries.res("light_data"), MapLightHandler.LightData::new, MapLightHandler.Patch.STREAM_CODEC
   );
   private static boolean enabled = false;

   public static void init() {
   }

   public static MapLightHandler.LightData getLightData(MapItemSavedData data) {
      return (MapLightHandler.LightData)LIGHT_DATA.get(data);
   }

   public static boolean isActive() {
      return enabled;
   }

   public static void setActive(boolean on) {
      enabled = on;
   }

   @Deprecated(forRemoval = true)
   @OnlyIn(Dist.CLIENT)
   public static void setLightMap(@Nullable NativeImage map) {
      MapLightClient.setLightMap(map);
   }

   @Internal
   public static void sendDataToClient(ServerPlayer player) {
      if (enabled) {
         NetworkHelper.sendToClientPlayer(player, new ClientBoundSyncAmbientLightPacket(player.level().registryAccess()));
      }
   }

   public static class Counter implements DirtyCounter {
      private int minDirtyX = 0;
      private int maxDirtyX = 127;
      private int minDirtyZ = 0;
      private int maxDirtyZ = 127;
      private boolean posDirty = true;

      public void markDirty(int x, int z) {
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
         return this.posDirty;
      }

      public void clearDirty() {
         this.posDirty = false;
         this.minDirtyX = 0;
         this.minDirtyZ = 0;
         this.maxDirtyX = 0;
         this.maxDirtyZ = 0;
      }
   }

   public static class LightData implements CustomMapData<MapLightHandler.Counter, MapLightHandler.Patch> {
      public static final String MIN_X = "min_x";
      public static final String MAX_X = "max_x";
      public static final String MIN_Z = "min_z";
      private static final String LIGHTMAP_TAG = "lightmap";
      private byte[][] data = null;

      protected int getEntry(int x, int z) {
         if (this.data == null) {
            return 0;
         } else if (x < 0 || x >= 128 || z < 0 || z >= 128) {
            return 0;
         } else {
            return this.data[x] != null ? Byte.toUnsignedInt(this.data[x][z]) : 0;
         }
      }

      private void addEntry(MapItemSavedData md, int x, int z, int packedLight) {
         if (this.data == null) {
            this.data = new byte[128][];
         }

         if (this.data[x] == null) {
            this.data[x] = new byte[128];
         }

         this.data[x][z] = (byte)packedLight;
         this.setDirty(md, counter -> counter.markDirty(x, z));
      }

      public void load(CompoundTag tag, Provider lookup) {
         if (tag.contains("lightmap")) {
            CompoundTag t = tag.getCompound("lightmap");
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
      }

      public void save(CompoundTag tag, Provider lookup) {
         if (this.data != null) {
            CompoundTag t = new CompoundTag();

            for (int x = 0; x <= 127; x++) {
               if (this.data[x] != null) {
                  byte[] rowData = new byte[128];
                  System.arraycopy(this.data[x], 0, rowData, 0, rowData.length);
                  t.putByteArray("pos_" + x, rowData);
               }
            }

            tag.put("lightmap", t);
         }
      }

      public void applyUpdatePatch(MapLightHandler.Patch patch) {
         int minX = patch.minX;
         int maxX = patch.maxX;
         int minZ = patch.minZ;

         for (int x = minX; x < maxX; x++) {
            byte[] rowData = (byte[])patch.lights.get(x);
            if (this.data == null) {
               this.data = new byte[128][];
            }

            if (this.data[x] == null) {
               this.data[x] = new byte[128];
            }

            System.arraycopy(rowData, 0, this.data[x], minZ, rowData.length);
         }
      }

      public MapLightHandler.Patch createUpdatePatch(MapLightHandler.Counter counter) {
         int minX = counter.minDirtyX;
         int maxX = counter.maxDirtyX;
         int minZ = counter.minDirtyZ;
         int maxZ = counter.maxDirtyZ;
         Int2ObjectArrayMap<byte[]> lights = new Int2ObjectArrayMap();
         if (this.data != null && (minX != maxX || minZ != maxZ)) {
            for (int x = minX; x <= maxX; x++) {
               byte[] rowData = new byte[maxZ - minZ + 1];
               if (this.data[x] != null) {
                  System.arraycopy(this.data[x], minZ, rowData, 0, rowData.length);
               }

               lights.put(x, rowData);
            }
         } else {
            minZ = 0;
            maxX = 0;
            minX = 0;
         }

         return new MapLightHandler.Patch(minX, maxX, minZ, lights);
      }

      public boolean persistOnCopyOrLock() {
         return true;
      }

      public Type<MapLightHandler.Patch, ?> getType() {
         return MapLightHandler.LIGHT_DATA;
      }

      public MapLightHandler.Counter createDirtyCounter() {
         return new MapLightHandler.Counter();
      }

      public void setLightLevel(int x, int z, int blockLight, int skyLight, MapItemSavedData data) {
         int packed = blockLight << 4 | 15 - skyLight;
         if (packed != 0) {
            if (!Objects.equals(this.getEntry(x, z), packed)) {
               this.addEntry(data, x, z, packed);
            }
         } else if (this.data != null && this.data[x] != null && this.data[x][z] != 0) {
            this.data[x][z] = 0;
            this.setDirty(data, counter -> counter.markDirty(x, z));

            for (byte b : this.data[x]) {
               if (b != 0) {
                  return;
               }
            }

            this.data[x] = null;
         }
      }

      public void clear() {
         this.data = null;
      }
   }

   public record Patch(int minX, int maxX, int minZ, Int2ObjectArrayMap<byte[]> lights) {
      public static final StreamCodec<RegistryFriendlyByteBuf, MapLightHandler.Patch> STREAM_CODEC = new StreamCodec<RegistryFriendlyByteBuf, MapLightHandler.Patch>() {
         public MapLightHandler.Patch decode(RegistryFriendlyByteBuf buf) {
            int minX = buf.readInt();
            int maxX = buf.readInt();
            int minZ = buf.readInt();
            int size = buf.readVarInt();
            Int2ObjectArrayMap<byte[]> positions = new Int2ObjectArrayMap(size);

            for (int i = 0; i < size; i++) {
               int x = buf.readVarInt();
               byte[] rowData = buf.readByteArray();
               positions.put(x, rowData);
            }

            return new MapLightHandler.Patch(minX, maxX, minZ, positions);
         }

         public void encode(RegistryFriendlyByteBuf buf, MapLightHandler.Patch patch) {
            buf.writeInt(patch.minX);
            buf.writeInt(patch.maxX);
            buf.writeInt(patch.minZ);
            buf.writeVarInt(patch.lights.size());
            ObjectIterator var3 = patch.lights.int2ObjectEntrySet().iterator();

            while (var3.hasNext()) {
               Entry<byte[]> entry = (Entry<byte[]>)var3.next();
               buf.writeVarInt(entry.getIntKey());
               byte[] rowData = (byte[])entry.getValue();
               buf.writeByteArray(rowData);
            }
         }
      };
   }
}
