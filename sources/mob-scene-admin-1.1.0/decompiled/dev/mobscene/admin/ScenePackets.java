package dev.mobscene.admin;

import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;

public final class ScenePackets {
   public static Consumer<CompoundTag> clientReceiver = var0 -> {};

   private ScenePackets() {
   }

   static void register(RegisterPayloadHandlersEvent var0) {
      PayloadRegistrar var1 = var0.registrar("2");
      var1.playToServer(ScenePackets.Request.TYPE, ScenePackets.Request.CODEC, (var0x, var1x) -> {
         if (var1x.player() instanceof ServerPlayer var2) {
            MobSceneAdmin.request(var2, var0x.data());
         }
      });
      var1.playToClient(ScenePackets.Reply.TYPE, ScenePackets.Reply.CODEC, (var0x, var1x) -> clientReceiver.accept(var0x.data()));
   }

   private static ResourceLocation id(String var0) {
      return ResourceLocation.fromNamespaceAndPath("mobsceneadmin", var0);
   }

   public record Reply(CompoundTag data) implements CustomPacketPayload {
      private static final Type<ScenePackets.Reply> TYPE = new Type(ScenePackets.id("reply"));
      private static final StreamCodec<RegistryFriendlyByteBuf, ScenePackets.Reply> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, ScenePackets.Reply::data, ScenePackets.Reply::new
      );

      public Type<ScenePackets.Reply> type() {
         return TYPE;
      }
   }

   public record Request(CompoundTag data) implements CustomPacketPayload {
      private static final Type<ScenePackets.Request> TYPE = new Type(ScenePackets.id("request"));
      private static final StreamCodec<RegistryFriendlyByteBuf, ScenePackets.Request> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, ScenePackets.Request::data, ScenePackets.Request::new
      );

      public Type<ScenePackets.Request> type() {
         return TYPE;
      }
   }
}
