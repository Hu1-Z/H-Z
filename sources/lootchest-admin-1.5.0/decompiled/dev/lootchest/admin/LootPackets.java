package dev.lootchest.admin;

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

public final class LootPackets {
   public static Consumer<CompoundTag> clientReceiver = var0 -> {};

   static void register(RegisterPayloadHandlersEvent var0) {
      PayloadRegistrar var1 = var0.registrar("5");
      var1.playToServer(LootPackets.Request.TYPE, LootPackets.Request.CODEC, (var0x, var1x) -> {
         if (var1x.player() instanceof ServerPlayer var2) {
            LootChestAdmin.handleRequest(var2, var0x.data());
         }
      });
      var1.playToClient(LootPackets.Reply.TYPE, LootPackets.Reply.CODEC, (var0x, var1x) -> clientReceiver.accept(var0x.data()));
   }

   private static ResourceLocation id(String var0) {
      return ResourceLocation.fromNamespaceAndPath("lootchestadmin", var0);
   }

   public record Reply(CompoundTag data) implements CustomPacketPayload {
      static final Type<LootPackets.Reply> TYPE = new Type(LootPackets.id("reply"));
      static final StreamCodec<RegistryFriendlyByteBuf, LootPackets.Reply> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, LootPackets.Reply::data, LootPackets.Reply::new
      );

      public Type<LootPackets.Reply> type() {
         return TYPE;
      }
   }

   public record Request(CompoundTag data) implements CustomPacketPayload {
      static final Type<LootPackets.Request> TYPE = new Type(LootPackets.id("request"));
      static final StreamCodec<RegistryFriendlyByteBuf, LootPackets.Request> CODEC = StreamCodec.composite(
         ByteBufCodecs.COMPOUND_TAG, LootPackets.Request::data, LootPackets.Request::new
      );

      public Type<LootPackets.Request> type() {
         return TYPE;
      }
   }
}
