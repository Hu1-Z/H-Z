package fi.dy.masa.malilib.network;

import fi.dy.masa.malilib.MaLiLib;
import java.util.Objects;
import javax.annotation.Nonnull;
import javax.annotation.Nullable;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.Context;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking.PlayPayloadHandler;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.ServerboundCustomPayloadPacket;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

public interface IPluginClientPlayHandler<T extends CustomPacketPayload> extends PlayPayloadHandler<T> {
   int FROM_SERVER = 1;
   int TO_SERVER = 2;
   int BOTH_SERVER = 3;
   int TO_CLIENT = 4;
   int FROM_CLIENT = 5;
   int BOTH_CLIENT = 6;

   ResourceLocation getPayloadChannel();

   boolean isPlayRegistered(ResourceLocation var1);

   void setPlayRegistered(ResourceLocation var1);

   void reset(ResourceLocation var1);

   default void registerPlayPayload(@Nonnull Type<T> id, @Nonnull StreamCodec<? super RegistryFriendlyByteBuf, T> codec, int direction) {
      if (!this.isPlayRegistered(this.getPayloadChannel())) {
         try {
            switch (direction) {
               case 1:
               case 4:
                  PayloadTypeRegistry.playS2C().register(id, codec);
                  break;
               case 2:
               case 5:
                  PayloadTypeRegistry.playC2S().register(id, codec);
                  break;
               case 3:
               default:
                  PayloadTypeRegistry.playC2S().register(id, codec);
                  PayloadTypeRegistry.playS2C().register(id, codec);
            }
         } catch (IllegalArgumentException e) {
            MaLiLib.LOGGER.error("registerPlayPayload: channel ID [{}] is is already registered", this.getPayloadChannel());
         }

         this.setPlayRegistered(this.getPayloadChannel());
      } else {
         MaLiLib.LOGGER.error("registerPlayPayload: channel ID [{}] is invalid, or it is already registered", this.getPayloadChannel());
      }
   }

   default boolean registerPlayReceiver(@Nonnull Type<T> id, @Nullable PlayPayloadHandler<T> receiver) {
      if (this.isPlayRegistered(this.getPayloadChannel())) {
         try {
            return ClientPlayNetworking.registerGlobalReceiver(id, Objects.requireNonNullElse(receiver, this::receivePlayPayload));
         } catch (IllegalArgumentException e) {
            MaLiLib.LOGGER.error("registerPlayReceiver: Channel ID [{}] payload has not been registered", this.getPayloadChannel());
            return false;
         }
      } else {
         MaLiLib.LOGGER.error("registerPlayReceiver: Channel ID [{}] is invalid, or not registered", this.getPayloadChannel());
         return false;
      }
   }

   default void unregisterPlayReceiver() {
      ClientPlayNetworking.unregisterGlobalReceiver(this.getPayloadChannel());
   }

   void receivePlayPayload(T var1, Context var2);

   default void receivePlayPayload(T payload, ClientPacketListener handler, CallbackInfo ci) {
   }

   default void decodeNbtCompound(ResourceLocation channel, CompoundTag data) {
   }

   default void decodeByteBuf(ResourceLocation channel, MaLiLibBuf data) {
   }

   default <D> void decodeObject(ResourceLocation channel, D data1) {
   }

   default <P extends IClientPayloadData> void decodeClientData(ResourceLocation channel, P data) {
   }

   default void encodeNbtCompound(CompoundTag data) {
   }

   default void encodeByteBuf(MaLiLibBuf data) {
   }

   default <D> void encodeObject(D data1) {
   }

   default <P extends IClientPayloadData> void encodeClientData(P data) {
   }

   void encodeWithSplitter(FriendlyByteBuf var1, ClientPacketListener var2);

   default boolean sendPlayPayload(@Nonnull T payload) {
      if (payload.type().id().equals(this.getPayloadChannel()) && this.isPlayRegistered(this.getPayloadChannel())) {
         if (ClientPlayNetworking.canSend(payload.type())) {
            ClientPlayNetworking.send(payload);
            return true;
         }
      } else {
         MaLiLib.LOGGER
            .warn("sendPlayPayload: [Fabric-API] error sending payload for channel: {}, check if channel is registered", payload.type().id().toString());
      }

      return false;
   }

   default boolean sendPlayPayload(@Nonnull ClientPacketListener handler, @Nonnull T payload) {
      if (payload.type().id().equals(this.getPayloadChannel()) && this.isPlayRegistered(this.getPayloadChannel())) {
         Packet<?> packet = new ServerboundCustomPayloadPacket(payload);
         if (handler.shouldHandleMessage(packet)) {
            handler.send(packet);
            return true;
         }
      } else {
         MaLiLib.LOGGER
            .warn("sendPlayPayload: [NetworkHandler] error sending payload for channel: {}, check if channel is registered", payload.type().id().toString());
      }

      return false;
   }
}
