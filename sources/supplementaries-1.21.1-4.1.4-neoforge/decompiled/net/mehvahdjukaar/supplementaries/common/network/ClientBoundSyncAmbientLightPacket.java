package net.mehvahdjukaar.supplementaries.common.network;

import it.unimi.dsi.fastutil.objects.Object2IntArrayMap;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.platform.network.Message;
import net.mehvahdjukaar.moonlight.api.platform.network.Message.Context;
import net.mehvahdjukaar.supplementaries.Supplementaries;
import net.mehvahdjukaar.supplementaries.common.misc.map_data.MapLightClient;
import net.minecraft.core.RegistryAccess;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.TypeAndCodec;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.dimension.DimensionType;
import net.minecraft.world.level.dimension.LevelStem;

public class ClientBoundSyncAmbientLightPacket implements Message {
   public static final TypeAndCodec<RegistryFriendlyByteBuf, ClientBoundSyncAmbientLightPacket> CODEC = Message.makeType(
      Supplementaries.res("s2c_sync_ambient_light"), ClientBoundSyncAmbientLightPacket::new
   );
   private final Object2IntMap<ResourceKey<Level>> ambientLight = new Object2IntArrayMap();

   public ClientBoundSyncAmbientLightPacket(RegistryAccess registryAccess) {
      for (Entry<ResourceKey<Level>, Level> d : registryAccess.registryOrThrow(Registries.DIMENSION).entrySet()) {
         Object obj = d.getValue();
         DimensionType type = null;
         if (obj instanceof LevelStem stem) {
            type = (DimensionType)stem.type().value();
         } else if (obj instanceof Level l) {
            type = l.dimensionType();
         }

         if (type != null) {
            float light = type.hasSkyLight() ? type.ambientLight() : 1.0F;
            this.ambientLight.put(d.getKey(), Mth.ceil(light * 15.0F));
         }
      }
   }

   public ClientBoundSyncAmbientLightPacket(FriendlyByteBuf buf) {
      this.ambientLight.putAll(buf.readMap(buf1 -> buf1.readResourceKey(Registries.DIMENSION), FriendlyByteBuf::readVarInt));
   }

   public void write(RegistryFriendlyByteBuf buf) {
      buf.writeMap(this.ambientLight, FriendlyByteBuf::writeResourceKey, FriendlyByteBuf::writeVarInt);
   }

   public void handle(Context context) {
      MapLightClient.setAmbientLight(this.ambientLight);
   }

   public Type<? extends CustomPacketPayload> type() {
      return CODEC.type();
   }
}
