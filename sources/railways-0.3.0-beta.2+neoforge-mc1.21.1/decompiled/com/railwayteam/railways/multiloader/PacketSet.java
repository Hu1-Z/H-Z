package com.railwayteam.railways.multiloader;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.multiloader.neoforge.PacketSetImpl;
import com.railwayteam.railways.registry.CRPackets;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Object2IntMap;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import net.minecraft.client.Minecraft;
import net.minecraft.network.DisconnectionDetails;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.ApiStatus.Internal;

public abstract class PacketSet {
   public final String id;
   public final int version;
   public final ResourceLocation c2sPacket;
   public final ResourceLocation s2cPacket;
   private final List<Function<FriendlyByteBuf, S2CPacket>> s2cPackets;
   private final Object2IntMap<Class<? extends S2CPacket>> s2cTypes;
   private final List<Function<FriendlyByteBuf, C2SPacket>> c2sPackets;
   private final Object2IntMap<Class<? extends C2SPacket>> c2sTypes;

   protected PacketSet(
      String id,
      int version,
      List<Function<FriendlyByteBuf, S2CPacket>> s2cPackets,
      Object2IntMap<Class<? extends S2CPacket>> s2cTypes,
      List<Function<FriendlyByteBuf, C2SPacket>> c2sPackets,
      Object2IntMap<Class<? extends C2SPacket>> c2sTypes
   ) {
      this.id = id;
      this.version = version;
      this.s2cPackets = s2cPackets;
      this.s2cTypes = s2cTypes;
      this.c2sPackets = c2sPackets;
      this.c2sTypes = c2sTypes;
      this.c2sPacket = ResourceLocation.fromNamespaceAndPath(id, "c2s");
      this.s2cPacket = ResourceLocation.fromNamespaceAndPath(id, "s2c");
   }

   @OnlyIn(Dist.CLIENT)
   public void send(C2SPacket packet) {
      int i = this.idOfC2S(packet);
      if (i != -1) {
         FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
         buf.writeVarInt(i);
         packet.write(buf);
         this.doSendC2S(buf);
      } else {
         throw new IllegalArgumentException("Cannot send unregistered C2SPacket: " + packet);
      }
   }

   @OnlyIn(Dist.CLIENT)
   public abstract void send(Object var1);

   public void sendTo(ServerPlayer player, S2CPacket packet) {
      this.sendTo(PlayerSelection.of(player), packet);
   }

   public abstract void sendTo(ServerPlayer var1, Object var2);

   public void sendTo(PlayerSelection selection, S2CPacket packet) {
      int i = this.idOfS2C(packet);
      if (i != -1) {
         FriendlyByteBuf buf = new FriendlyByteBuf(Unpooled.buffer());
         buf.writeVarInt(i);
         packet.write(buf);
         selection.accept(this.s2cPacket, buf);
      } else {
         throw new IllegalArgumentException("Cannot send unregistered S2CPacket: " + packet);
      }
   }

   public abstract void sendTo(PlayerSelection var1, Object var2);

   @OnlyIn(Dist.CLIENT)
   public abstract void registerS2CListener();

   public abstract void registerC2SListener();

   @OnlyIn(Dist.CLIENT)
   protected abstract void doSendC2S(FriendlyByteBuf var1);

   protected int idOfC2S(C2SPacket packet) {
      return this.c2sTypes.getOrDefault(packet.getClass(), -1);
   }

   protected int idOfS2C(S2CPacket packet) {
      return this.s2cTypes.getOrDefault(packet.getClass(), -1);
   }

   @OnlyIn(Dist.CLIENT)
   @Internal
   public void handleS2CPacket(Minecraft mc, FriendlyByteBuf buf) {
      int i = buf.readVarInt();
      if (i >= 0 && i < this.s2cPackets.size()) {
         Function<FriendlyByteBuf, S2CPacket> factory = this.s2cPackets.get(i);
         S2CPacket packet = factory.apply(buf);
         mc.execute(() -> packet.handle(mc));
      } else {
         Railways.LOGGER.error("Invalid S2C Packet {}, ignoring", i);
      }
   }

   @Internal
   public void handleC2SPacket(ServerPlayer sender, FriendlyByteBuf buf) {
      int i = buf.readVarInt();
      if (i >= 0 && i < this.c2sPackets.size()) {
         Function<FriendlyByteBuf, C2SPacket> factory = this.c2sPackets.get(i);
         C2SPacket packet = factory.apply(buf);
         sender.server.execute(() -> packet.handle(sender));
      } else {
         Railways.LOGGER.error("Invalid C2S Packet {}, ignoring", i);
      }
   }

   @Internal
   public static PacketSet create(
      String id,
      int version,
      List<Function<FriendlyByteBuf, S2CPacket>> s2cPackets,
      Object2IntMap<Class<? extends S2CPacket>> s2cTypes,
      List<Function<FriendlyByteBuf, C2SPacket>> c2sPackets,
      Object2IntMap<Class<? extends C2SPacket>> c2sTypes
   ) {
      return PacketSetImpl.create(id, version, s2cPackets, s2cTypes, c2sPackets, c2sTypes);
   }

   public static PacketSet.Builder builder(String id, int version) {
      return new PacketSet.Builder(id, version).s2c(PacketSet.CheckVersionPacket.class, PacketSet.CheckVersionPacket::new);
   }

   public void onPlayerJoin(ServerPlayer player) {
      this.sendTo(player, new PacketSet.CheckVersionPacket(this.version));
   }

   public static class Builder {
      public final String id;
      public final int version;
      private final List<Function<FriendlyByteBuf, S2CPacket>> s2cPackets = new ArrayList<>();
      private final Object2IntMap<Class<? extends S2CPacket>> s2cTypes = new Object2IntOpenHashMap();
      private final List<Function<FriendlyByteBuf, C2SPacket>> c2sPackets = new ArrayList<>();
      private final Object2IntMap<Class<? extends C2SPacket>> c2sTypes = new Object2IntOpenHashMap();

      protected Builder(String id, int version) {
         this.id = id;
         this.version = version;
      }

      public PacketSet.Builder s2c(Class<? extends S2CPacket> clazz, Function<FriendlyByteBuf, S2CPacket> factory) {
         this.s2cPackets.add(factory);
         this.s2cTypes.put(clazz, this.s2cPackets.indexOf(factory));
         return this;
      }

      public PacketSet.Builder c2s(Class<? extends C2SPacket> clazz, Function<FriendlyByteBuf, C2SPacket> factory) {
         this.c2sPackets.add(factory);
         this.c2sTypes.put(clazz, this.c2sPackets.indexOf(factory));
         return this;
      }

      public PacketSet build() {
         return PacketSet.create(this.id, this.version, this.s2cPackets, this.s2cTypes, this.c2sPackets, this.c2sTypes);
      }
   }

   public record CheckVersionPacket(int serverVersion) implements S2CPacket {
      public CheckVersionPacket(FriendlyByteBuf buf) {
         this(buf.readVarInt());
      }

      @Override
      public void write(FriendlyByteBuf buffer) {
         buffer.writeVarInt(this.serverVersion);
      }

      @Override
      public void handle(Minecraft mc) {
         if (CRPackets.PACKETS.version != this.serverVersion) {
            Component error = Component.literal("Steam n' Rails on the client uses a different network format than the server.")
               .append(" You should use the same version of the mod on both sides.");
            mc.getConnection().onDisconnect(new DisconnectionDetails(error));
         }
      }
   }
}
