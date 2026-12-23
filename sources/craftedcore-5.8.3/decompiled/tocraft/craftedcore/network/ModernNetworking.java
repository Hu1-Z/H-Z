package tocraft.craftedcore.network;

import dev.architectury.injectables.annotations.ExpectPlatform;
import dev.architectury.injectables.annotations.ExpectPlatform.Transformed;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientPacketListener;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.Packet;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.player.Player;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.ApiStatus.Internal;
import tocraft.craftedcore.network.neoforge.ModernNetworkingImpl;

public class ModernNetworking {
   private static final Map<ResourceLocation, Type<ModernNetworking.PacketPayload>> TYPES = new HashMap<>();

   @ExpectPlatform
   @Transformed
   public static void registerReceiver(ModernNetworking.Side side, ResourceLocation id, ModernNetworking.Receiver receiver) {
      ModernNetworkingImpl.registerReceiver(side, id, receiver);
   }

   @ExpectPlatform
   @Transformed
   public static void registerType(ResourceLocation id) {
      ModernNetworkingImpl.registerType(id);
   }

   public static Type<ModernNetworking.PacketPayload> getType(ResourceLocation id) {
      if (!TYPES.containsKey(id)) {
         TYPES.put(id, new Type(id));
      }

      return TYPES.get(id);
   }

   public static void sendToPlayer(ServerPlayer player, ResourceLocation packetId, CompoundTag data) {
      player.connection.send(toPacket(ModernNetworking.Side.S2C, new ModernNetworking.PacketPayload(packetId, data)));
   }

   public static void sendToPlayers(Iterable<ServerPlayer> players, ResourceLocation packetId, CompoundTag data) {
      for (ServerPlayer player : players) {
         sendToPlayer(player, packetId, data);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public static void sendToServer(ResourceLocation packetId, CompoundTag data) {
      ClientPacketListener connection = Minecraft.getInstance().getConnection();
      if (connection != null) {
         connection.send(toPacket(ModernNetworking.Side.C2S, new ModernNetworking.PacketPayload(packetId, data)));
      }
   }

   @ExpectPlatform
   @Internal
   @Transformed
   public static Packet<?> toPacket(ModernNetworking.Side side, CustomPacketPayload payload) {
      return ModernNetworkingImpl.toPacket(side, payload);
   }

   public interface Context {
      Player getPlayer();

      ModernNetworking.Env getEnv();

      void queue(Runnable var1);
   }

   public enum Env {
      CLIENT,
      SERVER;
   }

   @Internal
   public record PacketPayload(ResourceLocation id, CompoundTag nbt) implements CustomPacketPayload {
      public PacketPayload(RegistryFriendlyByteBuf buf) {
         this(buf.readResourceLocation(), buf.readNbt());
      }

      public void write(RegistryFriendlyByteBuf buf) {
         buf.writeResourceLocation(this.id);
         buf.writeNbt(this.nbt);
      }

      @NotNull
      public Type<? extends CustomPacketPayload> type() {
         return ModernNetworking.getType(this.id);
      }

      public static StreamCodec<RegistryFriendlyByteBuf, ModernNetworking.PacketPayload> streamCodec() {
         return new StreamCodec<RegistryFriendlyByteBuf, ModernNetworking.PacketPayload>() {
            @NotNull
            public ModernNetworking.PacketPayload decode(@NotNull RegistryFriendlyByteBuf buf) {
               return new ModernNetworking.PacketPayload(buf);
            }

            public void encode(@NotNull RegistryFriendlyByteBuf buf, @NotNull ModernNetworking.PacketPayload payload) {
               buf.writeResourceLocation(payload.id);
               buf.writeNbt(payload.nbt);
            }
         };
      }
   }

   @FunctionalInterface
   public interface Receiver {
      void receive(ModernNetworking.Context var1, CompoundTag var2);
   }

   public enum Side {
      S2C,
      C2S;
   }
}
