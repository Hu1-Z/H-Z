package com.tacz.guns.network.message;

import com.tacz.guns.entity.sync.core.DataEntry;
import com.tacz.guns.entity.sync.core.SyncedEntityData;
import java.util.List;
import net.minecraft.client.Minecraft;
import net.minecraft.core.NonNullList;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public class ServerMessageUpdateEntityData implements CustomPacketPayload {
   public static final Type<ServerMessageUpdateEntityData> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("tacz", "server_update_entity_data"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ServerMessageUpdateEntityData> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.INT,
      message -> message.entityId,
      DataEntry.STREAM_CODEC.apply(ByteBufCodecs.collection(NonNullList::createWithCapacity)),
      message -> message.entries,
      ServerMessageUpdateEntityData::new
   );
   private final int entityId;
   private final List<DataEntry<?, ?>> entries;

   @NotNull
   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }

   public ServerMessageUpdateEntityData(int entityId, List<DataEntry<?, ?>> entries) {
      this.entityId = entityId;
      this.entries = entries;
   }

   public static void handle(ServerMessageUpdateEntityData message, IPayloadContext context) {
      context.enqueueWork(() -> onHandle(message));
   }

   @OnlyIn(Dist.CLIENT)
   private static void onHandle(ServerMessageUpdateEntityData message) {
      Level level = Minecraft.getInstance().level;
      if (level != null) {
         Entity entity = level.getEntity(message.entityId);
         if (entity != null) {
            SyncedEntityData instance = SyncedEntityData.instance();
            message.entries.forEach(entry -> instance.set(entity, entry.getKey(), entry.getValue()));
         }
      }
   }
}
