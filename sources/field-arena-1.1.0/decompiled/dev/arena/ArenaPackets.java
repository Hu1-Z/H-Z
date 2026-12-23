package dev.arena;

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

public final class ArenaPackets {
   public static Consumer<CompoundTag> clientReceiver = var0 -> {};

   static void register(RegisterPayloadHandlersEvent var0) {
      PayloadRegistrar var1 = var0.registrar("1");
      var1.playToServer(ArenaPackets.Request.TYPE, ArenaPackets.Request.CODEC, (var0x, var1x) -> {
         if (var1x.player() instanceof ServerPlayer var2) {
            FieldArena.handleRequest(var2, var0x.data());
         }
      });
      var1.playToClient(ArenaPackets.Reply.TYPE, ArenaPackets.Reply.CODEC, (var0x, var1x) -> clientReceiver.accept(var0x.data()));
   }

   private static ResourceLocation id(String var0) {
      return ResourceLocation.fromNamespaceAndPath("fieldarena", var0);
   }

   public record Reply(CompoundTag data) implements CustomPacketPayload {
      static final Type<ArenaPackets.Reply> TYPE = new Type(ArenaPackets.id("reply"));
      static final StreamCodec<RegistryFriendlyByteBuf, ArenaPackets.Reply> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, ArenaPackets.Reply::data, ArenaPackets.Reply::new
      );

      public Type<ArenaPackets.Reply> type() {
         return TYPE;
      }
   }

   public record Request(CompoundTag data) implements CustomPacketPayload {
      static final Type<ArenaPackets.Request> TYPE = new Type(ArenaPackets.id("request"));
      static final StreamCodec<RegistryFriendlyByteBuf, ArenaPackets.Request> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, ArenaPackets.Request::data, ArenaPackets.Request::new
      );

      public Type<ArenaPackets.Request> type() {
         return TYPE;
      }
   }
}
