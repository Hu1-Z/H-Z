package fi.dy.masa.litematica.network;

import fi.dy.masa.litematica.Litematica;
import fi.dy.masa.litematica.data.EntitiesDataStorage;
import fi.dy.masa.malilib.network.IClientPayloadData;
import fi.dy.masa.malilib.network.IPluginClientPlayHandler;
import fi.dy.masa.malilib.network.PacketSplitter;
import io.netty.buffer.Unpooled;
import javax.annotation.Nullable;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.minecraft.Util;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtAccounter;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.RandomSource;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

@OnlyIn(Dist.CLIENT)
public abstract class ServuxLitematicaHandler<T extends CustomPacketPayload> implements IPluginClientPlayHandler<T> {
   private static final ServuxLitematicaHandler<ServuxLitematicaPacket.Payload> INSTANCE = new ServuxLitematicaHandler<ServuxLitematicaPacket.Payload>() {
      public void receive(ServuxLitematicaPacket.Payload payload, Context context) {
         ServuxLitematicaHandler.INSTANCE.receivePlayPayload(payload, context);
      }
   };
   public static final ResourceLocation CHANNEL_ID = ResourceLocation.fromNamespaceAndPath("servux", "litematics");
   private boolean servuxRegistered;
   private boolean payloadRegistered = false;
   private int failures = 0;
   private static final int MAX_FAILURES = 4;
   private long readingSessionKey = -1L;

   public static ServuxLitematicaHandler<ServuxLitematicaPacket.Payload> getInstance() {
      return INSTANCE;
   }

   public ResourceLocation getPayloadChannel() {
      return CHANNEL_ID;
   }

   public boolean isPlayRegistered(ResourceLocation channel) {
      return channel.equals(CHANNEL_ID) ? this.payloadRegistered : false;
   }

   public void setPlayRegistered(ResourceLocation channel) {
      if (channel.equals(CHANNEL_ID)) {
         this.payloadRegistered = true;
      }
   }

   public <P extends IClientPayloadData> void decodeClientData(ResourceLocation channel, P data) {
      ServuxLitematicaPacket packet = (ServuxLitematicaPacket)data;
      if (channel.equals(CHANNEL_ID)) {
         switch (packet.getType()) {
            case PACKET_S2C_METADATA:
               if (EntitiesDataStorage.getInstance().receiveServuxMetadata(packet.getCompound())) {
                  this.servuxRegistered = true;
               }
               break;
            case PACKET_S2C_BLOCK_NBT_RESPONSE_SIMPLE:
               if (this.servuxRegistered) {
                  EntitiesDataStorage.getInstance().handleBlockEntityData(packet.getPos(), packet.getCompound(), null);
               }
               break;
            case PACKET_S2C_ENTITY_NBT_RESPONSE_SIMPLE:
               if (this.servuxRegistered) {
                  EntitiesDataStorage.getInstance().handleEntityData(packet.getEntityId(), packet.getCompound());
               }
               break;
            case PACKET_S2C_NBT_RESPONSE_DATA:
               if (!this.servuxRegistered) {
                  return;
               }

               if (this.readingSessionKey == -1L) {
                  this.readingSessionKey = RandomSource.create(Util.getMillis()).nextLong();
               }

               FriendlyByteBuf fullPacket = PacketSplitter.receive(this, this.readingSessionKey, packet.getBuffer());
               if (fullPacket != null) {
                  try {
                     this.readingSessionKey = -1L;
                     this.handleBulkData(fullPacket.readVarInt(), (CompoundTag)fullPacket.readNbt(NbtAccounter.unlimitedHeap()));
                  } catch (Exception e) {
                     Litematica.LOGGER.error("ServuxLitematicaHandler#decodeClientData(): Entity Data: error reading fullBuffer [{}]", e.getLocalizedMessage());
                  }
               }
               break;
            default:
               Litematica.LOGGER
                  .warn(
                     "ServuxLitematicaHandler#decodeClientData(): received unhandled packetType {} of size {} bytes.",
                     packet.getPacketType(),
                     packet.getTotalSize()
                  );
         }
      }
   }

   private void handleBulkData(int type, @Nullable CompoundTag nbt) {
      if (nbt != null && !nbt.isEmpty()) {
         String task = nbt.getString("Task");
         Litematica.debugLog("handleBulkData: received task: {}", task);
         EntitiesDataStorage.getInstance().handleBulkEntityData(type, nbt);
      }
   }

   public void reset(ResourceLocation channel) {
      if (channel.equals(CHANNEL_ID) && this.servuxRegistered) {
         this.servuxRegistered = false;
         this.failures = 0;
         this.readingSessionKey = -1L;
      }
   }

   public void resetFailures(ResourceLocation channel) {
      if (channel.equals(CHANNEL_ID) && this.failures > 0) {
         this.failures = 0;
      }
   }

   public void receivePlayPayload(T payload, Context ctx) {
      if (payload.type().id().equals(CHANNEL_ID)) {
         INSTANCE.decodeClientData(CHANNEL_ID, ((ServuxLitematicaPacket.Payload)payload).data());
      }
   }

   public void encodeWithSplitter(FriendlyByteBuf buffer, ClientPacketListener handler) {
      INSTANCE.sendPlayPayload(new ServuxLitematicaPacket.Payload(ServuxLitematicaPacket.ResponseC2SData(buffer)));
   }

   public <P extends IClientPayloadData> void encodeClientData(P data) {
      ServuxLitematicaPacket packet = (ServuxLitematicaPacket)data;
      if (packet.getType().equals(ServuxLitematicaPacket.Type.PACKET_C2S_NBT_RESPONSE_START)) {
         FriendlyByteBuf buffer = new FriendlyByteBuf(Unpooled.buffer());
         buffer.writeVarInt(packet.getTransactionId());
         buffer.writeNbt(packet.getCompound());
         PacketSplitter.send(this, buffer, Minecraft.getInstance().getConnection());
      } else if (!INSTANCE.sendPlayPayload(new ServuxLitematicaPacket.Payload(packet))) {
         if (this.failures > 4) {
            Litematica.LOGGER.warn("encodeClientData(): encountered [{}] sendPayload failures, cancelling any Servux join attempt(s)", 4);
            this.servuxRegistered = false;
            INSTANCE.unregisterPlayReceiver();
            EntitiesDataStorage.getInstance().onPacketFailure();
         } else {
            this.failures++;
         }
      }
   }
}
