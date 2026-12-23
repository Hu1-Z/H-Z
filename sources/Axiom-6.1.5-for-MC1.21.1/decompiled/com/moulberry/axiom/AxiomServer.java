package com.moulberry.axiom;

import com.github.luben.zstd.Zstd;
import com.moulberry.axiom.blueprint.ServerBlueprintManager;
import com.moulberry.axiom.editor.EditorWarningType;
import com.moulberry.axiom.hooks.MinecraftServerExt;
import com.moulberry.axiom.hooks.ServerPlayerExt;
import com.moulberry.axiom.packets.AxiomClientboundEditorWarning;
import com.moulberry.axiom.packets.AxiomClientboundEnable;
import com.moulberry.axiom.packets.AxiomClientboundGoodbye;
import com.moulberry.axiom.packets.AxiomClientboundHello;
import com.moulberry.axiom.packets.AxiomClientboundRestrictions;
import com.moulberry.axiom.packets.AxiomClientboundUpdateAvailableDispatchSends;
import com.moulberry.axiom.packets.AxiomServerboundPacket;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.restrictions.AxiomPermissionSet;
import com.moulberry.axiom.restrictions.Restrictions;
import io.netty.buffer.Unpooled;
import it.unimi.dsi.fastutil.objects.Object2IntOpenHashMap;
import it.unimi.dsi.fastutil.objects.Object2LongOpenHashMap;
import java.lang.reflect.Method;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import net.fabricmc.api.EnvType;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents;
import net.fabricmc.fabric.api.entity.event.v1.ServerEntityWorldChangeEvents.AfterPlayerChange;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents.EndTick;
import net.fabricmc.fabric.api.util.TriState;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1928;
import net.minecraft.class_2540;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.class_5250;
import net.minecraft.server.MinecraftServer;

public class AxiomServer {
   private static final int ALLOWED_DISPATCH_SENDS_PER_SECOND = 1024;
   public final Set<UUID> activeAxiomPlayers = new HashSet<>();
   public final Set<UUID> sentDisableReasonPlayers = new HashSet<>();
   private final Object2LongOpenHashMap<UUID> pendingHandshakeIds = new Object2LongOpenHashMap();
   private final Map<UUID, List<byte[]>> tunnelPendingBuffers = new HashMap<>();
   private final Set<UUID> skipCurrentTunnelPacket = new HashSet<>();
   private final Map<UUID, Restrictions> playerRestrictions = new ConcurrentHashMap<>();
   private final Map<UUID, AxiomPermissionSet> playerPermissions = new ConcurrentHashMap<>();
   private final Object2IntOpenHashMap<UUID> availableDispatchSends = new Object2IntOpenHashMap();
   private static boolean checkedForFabricPermissionAPI = false;
   private static Method permissionCheckMethod = null;

   public static void register() {
      ServerTickEvents.END_SERVER_TICK
         .register(
            (EndTick)minecraftServer -> {
               AxiomServer server = ((MinecraftServerExt)minecraftServer).axiom$getAxiomServer();
               Set<UUID> stillActiveAxiomPlayers = new HashSet<>();
               Set<UUID> allPlayers = new HashSet<>();
               server.playerPermissions.clear();

               for (class_3222 player : minecraftServer.method_3760().method_14571()) {
                  UUID uuid = player.method_5667();
                  allPlayers.add(uuid);
                  if (server.activeAxiomPlayers.contains(uuid)) {
                     if (!hasPermission(player, AxiomPermission.USE)) {
                        new AxiomClientboundEnable(false, null).send(player);
                     } else {
                        stillActiveAxiomPlayers.add(uuid);
                        tickPlayer(player);
                     }
                  } else if (hasPermission(player, AxiomPermission.USE)) {
                     if (!server.pendingHandshakeIds.containsKey(uuid)) {
                        long id = ThreadLocalRandom.current().nextLong();
                        if (id == 0L) {
                           id++;
                        }

                        new AxiomClientboundHello(id).send(player);
                        server.pendingHandshakeIds.put(uuid, id);
                        server.sentDisableReasonPlayers.remove(uuid);
                     }
                  } else if (!server.sentDisableReasonPlayers.contains(uuid)) {
                     if (minecraftServer.method_3724()) {
                        new AxiomClientboundGoodbye("Cheats are not enabled on this world. Run /axiomenablecheats to enable them").send(player);
                     } else {
                        new AxiomClientboundGoodbye("You don't have permission to use Axiom. Give yourself /op or axiom.default (if using a permission plugin)")
                           .send(player);
                     }

                     server.pendingHandshakeIds.removeLong(uuid);
                     server.sentDisableReasonPlayers.add(uuid);
                  }
               }

               server.pendingHandshakeIds.keySet().retainAll(allPlayers);
               server.sentDisableReasonPlayers.retainAll(allPlayers);
               server.tunnelPendingBuffers.keySet().retainAll(stillActiveAxiomPlayers);
               server.skipCurrentTunnelPacket.retainAll(stillActiveAxiomPlayers);
               server.activeAxiomPlayers.retainAll(stillActiveAxiomPlayers);
               server.availableDispatchSends.keySet().retainAll(stillActiveAxiomPlayers);
               server.playerRestrictions.keySet().retainAll(stillActiveAxiomPlayers);
            }
         );
      ServerEntityWorldChangeEvents.AFTER_PLAYER_CHANGE_WORLD.register((AfterPlayerChange)(player, origin, destination) -> {
         AxiomServer server = ((MinecraftServerExt)origin.method_8503()).axiom$getAxiomServer();
         server.playerPermissions.remove(player.method_5667());
         server.playerRestrictions.remove(player.method_5667());
         server.availableDispatchSends.removeInt(player.method_5667());
      });
   }

   public static void handleTunnelBuffer(MinecraftServer minecraftServer, class_3222 player, byte[] bytes) {
      AxiomServer server = ((MinecraftServerExt)minecraftServer).axiom$getAxiomServer();
      if (server.activeAxiomPlayers.contains(player.method_5667())) {
         if (bytes.length > 31000) {
            Axiom.LOGGER.warn("Kicking player {} because they sent a tunnel buffer with length > split size", player.method_5820());
            player.field_13987.method_52396(class_2561.method_43470("Axiom: Sent split buffer that was too large"));
         } else {
            byte bufferFlags = bytes[0];
            boolean isFirst = (bufferFlags & 1) != 0;
            boolean isLast = (bufferFlags & 2) != 0;
            if (isFirst && isLast) {
               class_2540 buf = new class_2540(Unpooled.wrappedBuffer(bytes));
               buf.method_52994(1);
               handleTunnelPacket(minecraftServer, player, buf);
            } else {
               if (isFirst) {
                  server.skipCurrentTunnelPacket.remove(player.method_5667());
               } else if (server.skipCurrentTunnelPacket.contains(player.method_5667())) {
                  return;
               }

               List<byte[]> buffers = server.tunnelPendingBuffers.computeIfAbsent(player.method_5667(), k -> new ArrayList<>());
               if (isFirst) {
                  buffers.clear();
               } else if (buffers.isEmpty()) {
                  server.skipCurrentTunnelPacket.add(player.method_5667());
                  return;
               }

               buffers.add(bytes);
               if (isLast) {
                  int totalSize = 0;

                  for (byte[] buffer : buffers) {
                     totalSize += buffer.length - 1;
                  }

                  byte[] combined = new byte[totalSize];
                  int dstPos = 0;

                  for (byte[] buffer : buffers) {
                     System.arraycopy(buffer, 1, combined, dstPos, buffer.length - 1);
                     dstPos += buffer.length - 1;
                  }

                  class_2540 buf = new class_2540(Unpooled.wrappedBuffer(combined));
                  handleTunnelPacket(minecraftServer, player, buf);
               }
            }
         }
      }
   }

   private static void handleTunnelPacket(MinecraftServer server, class_3222 player, class_2540 byteBuf) {
      class_2960 identifier = byteBuf.method_10810();
      Function<class_2540, AxiomServerboundPacket> decoder = AxiomServerboundPacket.REGISTERED.get(identifier);
      if (decoder == null) {
         Axiom.LOGGER.warn("Kicking player {} because they sent an unregistered packet", player.method_5820());
         player.field_13987.method_52396(class_2561.method_43470("Axiom: Sent packet that was unregistered"));
      } else {
         int uncompressedSize = byteBuf.readInt();
         byte packetFlags = byteBuf.readByte();
         if (uncompressedSize > 2097152) {
            Axiom.LOGGER.warn("Kicking player {} because they sent a packet with uncompressedSize > maximum", player.method_5820());
            player.field_13987.method_52396(class_2561.method_43470("Axiom: Sent packet was too large"));
         } else {
            if ((packetFlags & 1) != 0) {
               byte[] decompressedDstBuffer = new byte[uncompressedSize];
               long codeOrLen = Zstd.decompressByteArray(
                  decompressedDstBuffer, 0, uncompressedSize, byteBuf.array(), byteBuf.readerIndex(), byteBuf.readableBytes()
               );
               if (Zstd.isError(codeOrLen)) {
                  player.field_13987.method_52396(class_2561.method_43470("Axiom: Zstd failed to decompress: " + Zstd.getErrorName(codeOrLen)));
                  return;
               }

               if (codeOrLen != uncompressedSize) {
                  player.field_13987.method_52396(class_2561.method_43470("Axiom: Uncompressed size didn't match real size"));
                  return;
               }

               class_2540 decompressedBuf = new class_2540(Unpooled.wrappedBuffer(decompressedDstBuffer));
               AxiomServerboundPacket packet = decoder.apply(decompressedBuf);
               if (decompressedBuf.readerIndex() < decompressedBuf.writerIndex()) {
                  player.field_13987.method_52396(class_2561.method_43470("Axiom: Failed to fully read " + identifier + " packet"));
                  return;
               }

               packet.handle(server, player);
            } else {
               AxiomServerboundPacket packet = decoder.apply(byteBuf);
               if (byteBuf.readerIndex() < byteBuf.writerIndex()) {
                  player.field_13987.method_52396(class_2561.method_43470("Axiom: Failed to fully read " + identifier + " packet"));
                  return;
               }

               packet.handle(server, player);
            }
         }
      }
   }

   public static boolean supportsServerBlueprints() {
      return FabricLoader.getInstance().getEnvironmentType() == EnvType.SERVER;
   }

   public static boolean consumeDispatchSends(class_3222 player, int sends, int clientAvailableDispatchSends) {
      AxiomServer server = ((MinecraftServerExt)player.field_13995).axiom$getAxiomServer();
      int currentSends = server.availableDispatchSends.getOrDefault(player.method_5667(), 20480);
      currentSends -= sends * 20;
      currentSends = Math.min(currentSends, clientAvailableDispatchSends * 20);
      server.availableDispatchSends.put(player.method_5667(), currentSends);
      if (currentSends < -20480) {
         player.field_13987.method_52396(class_2561.method_43470("You are sending updates too fast!"));
         return false;
      } else {
         return true;
      }
   }

   public static boolean acceptHandshake(class_3222 player, long handshakeId) {
      AxiomServer server = ((MinecraftServerExt)player.field_13995).axiom$getAxiomServer();
      if (!server.pendingHandshakeIds.containsKey(player.method_5667())) {
         return false;
      } else {
         long expected = server.pendingHandshakeIds.getLong(player.method_5667());
         if (expected == handshakeId) {
            server.pendingHandshakeIds.removeLong(player.method_5667());
            return true;
         } else {
            return false;
         }
      }
   }

   public static void onAxiomActive(MinecraftServer minecraftServer, class_3222 player) {
      new AxiomClientboundEnable().send(player);
      AxiomServer server = ((MinecraftServerExt)minecraftServer).axiom$getAxiomServer();
      server.activeAxiomPlayers.add(player.method_5667());
      server.pendingHandshakeIds.removeLong(player.method_5667());
      server.playerPermissions.remove(player.method_5667());
      server.playerRestrictions.remove(player.method_5667());
      tickPlayer(player);
      sendInitialAxiomPackets(minecraftServer, player);
   }

   private static void sendInitialAxiomPackets(MinecraftServer server, class_3222 player) {
      boolean spectatorsGenerateChunks = server.method_3767().method_8355(class_1928.field_19402);
      if (!spectatorsGenerateChunks) {
         new AxiomClientboundEditorWarning(EditorWarningType.SPECTATORS_GENERATE_CHUNKS, true).send(player);
      }

      if (supportsServerBlueprints()) {
         ServerBlueprintManager.sendManifest(List.of(player));
      }

      if (usingDeprecatedAxiomStarPermission(player)) {
         class_5250 text = class_2561.method_43470(
            "Axiom: Using deprecated axiom.* permission. Please switch to axiom.default for public servers, or axiom.all for private servers"
         );
         player.method_43496(text.method_27692(class_124.field_1054));
      }
   }

   private static void tickPlayer(class_3222 player) {
      AxiomServer server = ((MinecraftServerExt)player.field_13995).axiom$getAxiomServer();
      if (!server.availableDispatchSends.containsKey(player.method_5667())) {
         server.availableDispatchSends.put(player.method_5667(), 20480);
         new AxiomClientboundUpdateAvailableDispatchSends(1024, 1024).send(player);
      } else {
         int previousAllowed20 = server.availableDispatchSends.getInt(player.method_5667());
         int newAllowed20 = Math.min(20480, previousAllowed20 + 1024);
         server.availableDispatchSends.put(player.method_5667(), newAllowed20);
         int previousAllowed = previousAllowed20 / 20;
         int newAllowed = newAllowed20 / 20;
         if (previousAllowed != newAllowed) {
            new AxiomClientboundUpdateAvailableDispatchSends(newAllowed - previousAllowed, 1024).send(player);
         }
      }

      Restrictions restrictions = calculateRestrictions(player);
      boolean restrictionsChanged;
      if (server.playerRestrictions.containsKey(player.method_5667())) {
         Restrictions oldRestrictions = server.playerRestrictions.get(player.method_5667());
         restrictionsChanged = !Objects.equals(restrictions, oldRestrictions);
      } else {
         restrictionsChanged = true;
      }

      if (restrictionsChanged) {
         new AxiomClientboundRestrictions(restrictions).send(player);
         server.playerRestrictions.put(player.method_5667(), restrictions);
      }
   }

   private static boolean isOp(class_3222 serverPlayer) {
      return serverPlayer.method_5687(2);
   }

   private static Restrictions calculateRestrictions(class_3222 player) {
      if (isOp(player)) {
         Restrictions restrictions = new Restrictions();
         restrictions.allowedPermissions = EnumSet.of(AxiomPermission.ALL);
         return restrictions;
      }

      AxiomPermissionSet permissionSet = getPermissions(player);
      if (permissionSet.contains(AxiomPermission.ALL)) {
         Restrictions restrictions = new Restrictions();
         restrictions.allowedPermissions = EnumSet.of(AxiomPermission.ALL);
         return restrictions;
      }

      EnumSet<AxiomPermission> allowed = EnumSet.noneOf(AxiomPermission.class);
      EnumSet<AxiomPermission> denied = EnumSet.noneOf(AxiomPermission.class);

      for (AxiomPermission permission : permissionSet.explicitlyAllowed) {
         if (permission.parent == null || !permissionSet.explicitlyAllowed.contains(permission.parent)) {
            allowed.add(permission);
         }
      }

      for (AxiomPermission permission : permissionSet.explicitlyDenied) {
         if (permission.parent == null || !permissionSet.explicitlyDenied.contains(permission.parent)) {
            denied.add(permission);
         }
      }

      Restrictions restrictions = new Restrictions();
      restrictions.allowedPermissions = allowed;
      restrictions.deniedPermissions = denied;
      return restrictions;
   }

   private static AxiomPermissionSet calculatePermissions(class_3222 player) {
      if (isOp(player)) {
         return AxiomPermissionSet.ALL;
      }

      checkForFabricPermissionAPI();
      if (permissionCheckMethod == null) {
         return AxiomPermissionSet.NONE;
      }

      try {
         EnumSet<AxiomPermission> allowed = EnumSet.noneOf(AxiomPermission.class);
         EnumSet<AxiomPermission> denied = EnumSet.noneOf(AxiomPermission.class);

         for (AxiomPermission permission : AxiomPermission.values()) {
            TriState value = (TriState)permissionCheckMethod.invoke(null, player, permission.getPermissionNode());
            switch (value) {
               case FALSE:
                  denied.add(permission);
               case DEFAULT:
               default:
                  break;
               case TRUE:
                  allowed.add(permission);
            }
         }

         return new AxiomPermissionSet(allowed, denied);
      } catch (Throwable t) {
         Axiom.LOGGER.error("Error when trying to check permission using fabric permission api", t);
         permissionCheckMethod = null;
         return AxiomPermissionSet.NONE;
      }
   }

   public static boolean usingDeprecatedAxiomStarPermission(class_3222 player) {
      checkForFabricPermissionAPI();
      if (permissionCheckMethod == null) {
         return false;
      }

      if (isOp(player)) {
         return false;
      }

      try {
         TriState value = (TriState)permissionCheckMethod.invoke(null, player, "*");
         if (value == TriState.TRUE) {
            return false;
         }

         value = (TriState)permissionCheckMethod.invoke(null, player, "axiom.*");
         return value == TriState.TRUE;
      } catch (Throwable t) {
         Axiom.LOGGER.error("Error when trying to check permission using fabric permission api", t);
         permissionCheckMethod = null;
         return false;
      }
   }

   public static boolean isNoPhysicalTrigger(class_3222 serverPlayer) {
      return canUseAxiom(serverPlayer, AxiomPermission.PLAYER_SETNOPHYSICALTRIGGER) && ((ServerPlayerExt)serverPlayer).axiom$isNoPhysicalTrigger();
   }

   public static boolean canUseAxiom(class_3222 player) {
      AxiomServer server = ((MinecraftServerExt)player.field_13995).axiom$getAxiomServer();
      return server.activeAxiomPlayers.contains(player.method_5667());
   }

   public static boolean canUseAxiom(class_3222 player, AxiomPermission axiomPermission) {
      AxiomServer server = ((MinecraftServerExt)player.field_13995).axiom$getAxiomServer();
      return server.activeAxiomPlayers.contains(player.method_5667()) && hasPermission(player, axiomPermission);
   }

   private static void checkForFabricPermissionAPI() {
      if (!checkedForFabricPermissionAPI) {
         checkedForFabricPermissionAPI = true;

         try {
            Class<?> clazz = Class.forName("me.lucko.fabric.api.permissions.v0.Permissions");
            permissionCheckMethod = clazz.getMethod("getPermissionValue", class_1297.class, String.class);
         } catch (Throwable var1) {
         }
      }
   }

   public static AxiomPermissionSet getPermissions(class_3222 player) {
      AxiomServer server = ((MinecraftServerExt)player.field_13995).axiom$getAxiomServer();
      return server.playerPermissions.computeIfAbsent(player.method_5667(), uuid -> calculatePermissions(player));
   }

   public static boolean hasPermission(class_3222 player, AxiomPermission axiomPermission) {
      return isOp(player) ? true : getPermissions(player).contains(axiomPermission);
   }
}
