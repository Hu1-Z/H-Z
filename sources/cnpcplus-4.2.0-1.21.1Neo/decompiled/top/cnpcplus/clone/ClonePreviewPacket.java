package top.cnpcplus.clone;

import java.io.File;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.WeakHashMap;
import java.util.Map.Entry;
import java.util.concurrent.ArrayBlockingQueue;
import java.util.concurrent.Future;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.server.network.ServerGamePacketListenerImpl;
import net.minecraft.world.item.Item;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.player.PlayerEvent.PlayerLoggedOutEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import net.neoforged.neoforge.network.PacketDistributor;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import net.neoforged.neoforge.network.registration.NetworkRegistry;
import noppes.npcs.CustomItems;
import noppes.npcs.CustomNpcs;
import noppes.npcs.CustomNpcsPermissions;
import top.cnpcplus.clone.client.ClonePreview;

@EventBusSubscriber(modid = "cnpcplus")
public record ClonePreviewPacket(int slot, int tab, String name, long request) implements CustomPacketPayload {
   public static final Type<ClonePreviewPacket> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "clone_preview"));
   public static final StreamCodec<RegistryFriendlyByteBuf, ClonePreviewPacket> STREAM_CODEC = StreamCodec.of((buf, p) -> {
      buf.writeByte(p.slot);
      buf.writeInt(p.tab);
      buf.writeUtf(p.name, 256);
      buf.writeLong(p.request);
   }, buf -> new ClonePreviewPacket(buf.readUnsignedByte(), buf.readInt(), buf.readUtf(256), buf.readLong()));
   private static final ThreadPoolExecutor IO = new ThreadPoolExecutor(1, 1, 30L, TimeUnit.SECONDS, new ArrayBlockingQueue<>(16), r -> {
      Thread t = new Thread(r, "CNPCPlus-ClonePreview");
      t.setDaemon(true);
      return t;
   });
   private static final Map<MinecraftServer, Map<UUID, ClonePreviewPacket.Pending[]>> PENDING = new WeakHashMap<>();
   private static final byte[] EMPTY = new byte[0];

   public Type<ClonePreviewPacket> type() {
      return TYPE;
   }

   public static void send(int slot, int tab, String name, long nonce) {
      PacketDistributor.sendToServer(new ClonePreviewPacket(slot, tab, name, nonce), new CustomPacketPayload[0]);
   }

   private static boolean allowed(ServerPlayer player) {
      if (CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.NPC_GUI)
         && (!CustomNpcs.OpsOnly || player.server.getPlayerList().isOp(player.getGameProfile()))) {
         Item tool = player.getMainHandItem().getItem();
         return tool != CustomItems.wand && tool != CustomItems.mount
            ? tool == CustomItems.cloner
               && (
                  CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.SPAWNER_MOB)
                     || CustomNpcsPermissions.hasPermission(player, CustomNpcsPermissions.SPAWNER_CREATE)
               )
            : true;
      } else {
         return false;
      }
   }

   public static void handle(ClonePreviewPacket p, IPayloadContext context) {
      context.enqueueWork(() -> {
         if (context.player() instanceof ServerPlayer player && p.slot <= 1) {
            Map<UUID, ClonePreviewPacket.Pending[]> pending = PENDING.computeIfAbsent(player.server, server -> new HashMap<>());
            ClonePreviewPacket.Pending[] slots = pending.get(player.getUUID());
            if (slots == null) {
               if (pending.size() >= 128) {
                  return;
               }

               slots = new ClonePreviewPacket.Pending[2];
               pending.put(player.getUUID(), slots);
            }

            ClonePreviewPacket.Pending previous = slots[p.slot];
            if (previous != null && previous.future != null) {
               previous.future.cancel(false);
            }

            long now = System.nanoTime();
            if (previous != null && now - previous.submitted < TimeUnit.MILLISECONDS.toNanos(150L)) {
               slots[p.slot] = new ClonePreviewPacket.Pending(player.connection, p.tab, p.name, p.request, previous.submitted, null);
            } else {
               slots[p.slot] = new ClonePreviewPacket.Pending(player.connection, p.tab, p.name, p.request, now, null);

               try {
                  if (!allowed(player) || !ClonePreviewData.validSelection(p.tab, p.name)) {
                     reply(player, p.tab, p.name, p.request, EMPTY);
                     return;
                  }

                  File world = CustomNpcs.getLevelSaveDirectory();
                  Future<byte[]> future = readAsync(new File(world, "clones"), world, p.tab, p.name);
                  slots[p.slot] = new ClonePreviewPacket.Pending(player.connection, p.tab, p.name, p.request, now, future);
               } catch (RuntimeException e) {
                  reply(player, p.tab, p.name, p.request, EMPTY);
               }
            }
         }
      });
   }

   public static Future<byte[]> readAsync(File clones, File world, int tab, String name) {
      IO.purge();
      return IO.submit(() -> ClonePreviewData.read(clones, world, tab, name));
   }

   @SubscribeEvent
   public static void tick(Post event) {
      Map<UUID, ClonePreviewPacket.Pending[]> pending = PENDING.get(event.getServer());
      if (pending != null) {
         Iterator<Entry<UUID, ClonePreviewPacket.Pending[]>> iterator = pending.entrySet().iterator();

         while (iterator.hasNext()) {
            Entry<UUID, ClonePreviewPacket.Pending[]> entry = iterator.next();
            ClonePreviewPacket.Pending[] slots = entry.getValue();
            ServerPlayer player = event.getServer().getPlayerList().getPlayer(entry.getKey());

            for (int slot = 0; slot < slots.length; slot++) {
               ClonePreviewPacket.Pending value = slots[slot];
               if (value != null) {
                  if (player != null && player.connection == value.connection) {
                     if (value.future != null && (value.future.isDone() || System.nanoTime() - value.submitted > TimeUnit.SECONDS.toNanos(5L))) {
                        byte[] bytes = EMPTY;

                        try {
                           if (value.future.isDone() && allowed(player)) {
                              bytes = value.future.get();
                           }
                        } catch (Exception var10) {
                        }

                        value.future.cancel(false);
                        slots[slot] = new ClonePreviewPacket.Pending(value.connection, value.tab, value.name, value.request, value.submitted, null);
                        reply(player, value.tab, value.name, value.request, bytes);
                     }
                  } else {
                     if (value.future != null) {
                        value.future.cancel(false);
                     }

                     slots[slot] = null;
                  }
               }
            }

            if (slots[0] == null && slots[1] == null) {
               iterator.remove();
            }
         }
      }
   }

   @SubscribeEvent
   public static void logout(PlayerLoggedOutEvent event) {
      if (event.getEntity() instanceof ServerPlayer player) {
         Map<UUID, ClonePreviewPacket.Pending[]> pending = PENDING.get(player.server);
         ClonePreviewPacket.Pending[] removed = pending == null ? null : pending.remove(player.getUUID());
         if (removed != null) {
            for (ClonePreviewPacket.Pending value : removed) {
               if (value != null && value.future != null) {
                  value.future.cancel(false);
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void stopped(ServerStoppedEvent event) {
      Map<UUID, ClonePreviewPacket.Pending[]> pending = PENDING.remove(event.getServer());
      if (pending != null) {
         for (ClonePreviewPacket.Pending[] slots : pending.values()) {
            for (ClonePreviewPacket.Pending value : slots) {
               if (value != null && value.future != null) {
                  value.future.cancel(false);
               }
            }
         }
      }

      IO.purge();
   }

   private static void reply(ServerPlayer player, int tab, String name, long request, byte[] bytes) {
      if (NetworkRegistry.hasChannel(player.connection, ClonePreviewPacket.Snapshot.TYPE.id())) {
         PacketDistributor.sendToPlayer(player, new ClonePreviewPacket.Snapshot(tab, name, request, bytes), new CustomPacketPayload[0]);
      }
   }

   static {
      IO.allowCoreThreadTimeOut(true);
   }

   private record Pending(ServerGamePacketListenerImpl connection, int tab, String name, long request, long submitted, Future<byte[]> future) {
   }

   public record Snapshot(int tab, String name, long request, byte[] bytes) implements CustomPacketPayload {
      public static final Type<ClonePreviewPacket.Snapshot> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("cnpcplus", "clone_preview_snapshot"));
      public static final StreamCodec<RegistryFriendlyByteBuf, ClonePreviewPacket.Snapshot> STREAM_CODEC = StreamCodec.of((buf, p) -> {
         buf.writeInt(p.tab);
         buf.writeUtf(p.name, 256);
         buf.writeLong(p.request);
         buf.writeByteArray(p.bytes);
      }, buf -> new ClonePreviewPacket.Snapshot(buf.readInt(), buf.readUtf(256), buf.readLong(), buf.readByteArray(524288)));

      public Type<ClonePreviewPacket.Snapshot> type() {
         return TYPE;
      }

      public static void handle(ClonePreviewPacket.Snapshot p, IPayloadContext context) {
         context.enqueueWork(() -> ClonePreview.accept(p.tab, p.name, p.request, p.bytes));
      }
   }
}
