package com.moulberry.axiom;

import com.github.luben.zstd.Zstd;
import com.moulberry.axiom.configuration.AxiomConfig;
import com.moulberry.axiom.editor.EditorUI;
import com.moulberry.axiom.packets.AxiomServerboundPacket;
import com.moulberry.axiom.packets.AxiomServerboundTunnel;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.restrictions.ClientRestrictions;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.StringUtils;
import com.moulberry.axiom.world_modification.Dispatcher;
import com.replaymod.replay.ReplayModReplay;
import io.netty.buffer.Unpooled;
import java.net.InetSocketAddress;
import java.net.SocketAddress;
import java.util.EnumSet;
import java.util.Set;
import java.util.UUID;
import net.fabricmc.api.EnvType;
import net.fabricmc.api.Environment;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayNetworking;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.class_1921;
import net.minecraft.class_1934;
import net.minecraft.class_1937;
import net.minecraft.class_2246;
import net.minecraft.class_2540;
import net.minecraft.class_2561;
import net.minecraft.class_304;
import net.minecraft.class_310;
import net.minecraft.class_4696;
import net.minecraft.class_5250;
import net.minecraft.class_5321;
import net.minecraft.class_636;
import net.minecraft.class_746;
import org.jetbrains.annotations.Nullable;

@Environment(EnvType.CLIENT)
public class AxiomClient {
   public static ServerConfig serverConfig = null;
   public static Set<UUID> ignoredDisplayEntities = Set.of();
   private static byte[] compressDstBuffer = null;
   private static final class_2540 friendlyByteBuf = new class_2540(Unpooled.buffer());
   private static final int DEFAULT_COMPRESSION_LEVEL = Zstd.defaultCompressionLevel();

   public static boolean isAxiomActive(class_1934 gameType) {
      if (!StaticValues.gameHasTicked) {
         return false;
      }

      if (Axiom.getInstance() == null || serverConfig == null) {
         return false;
      }

      if (ClientEvents.allowedOnServer && ClientEvents.serverSupportsAxiom && ClientEvents.processedServerSupportsAxiom && !ClientEvents.remotelyDisabled) {
         if (FabricLoader.getInstance().isModLoaded("replaymod") && ReplayModReplay.instance.getReplayHandler() != null) {
            return false;
         }

         class_746 player = class_310.method_1551().field_1724;
         if (player == null) {
            return false;
         }

         class_636 gameMode = class_310.method_1551().field_1761;
         return gameMode == null ? false : gameMode.method_2920() == gameType;
      } else {
         return false;
      }
   }

   public static void send(AxiomServerboundPacket packet) {
      if (packet.useTunnel()
         && serverConfig != null
         && serverConfig.tunnelSplitSize() > 1
         && serverConfig.maximumTunnelPacketSize() > 1
         && serverConfig.supportedServerboundAxiomPackets().contains(AxiomServerboundTunnel.IDENTIFIER)) {
         if (!serverConfig.supportedServerboundAxiomPackets().contains(packet.id())) {
            ChatUtils.error("Refusing to send packet " + packet.id() + " because server doesn't support it");
            return;
         }

         friendlyByteBuf.method_52931();
         friendlyByteBuf.method_10812(packet.id());
         int headerSizeIndex = friendlyByteBuf.writerIndex();
         friendlyByteBuf.method_53002(0);
         friendlyByteBuf.method_52997(0);
         int dataStart = friendlyByteBuf.writerIndex();
         packet.write(friendlyByteBuf);
         int dataEnd = friendlyByteBuf.writerIndex();
         int dataSize = dataEnd - dataStart;
         if (dataEnd > serverConfig.maximumTunnelPacketSize()) {
            ChatUtils.error("Refusing to send packet " + packet.id() + " because dataEnd > maximum (" + serverConfig.maximumTunnelPacketSize() + ")");
            return;
         }

         if (dataEnd < 256) {
            friendlyByteBuf.method_52990(headerSizeIndex);
            friendlyByteBuf.method_53002(dataSize);
            friendlyByteBuf.method_52997(0);
            friendlyByteBuf.method_52990(dataEnd);
            byte[] copied = new byte[dataEnd + 1];
            copied[0] = 3;
            System.arraycopy(friendlyByteBuf.array(), 0, copied, 1, dataEnd);
            sendInner(new AxiomServerboundTunnel(copied));
            return;
         }

         friendlyByteBuf.method_52990(headerSizeIndex);
         friendlyByteBuf.method_53002(dataSize);
         friendlyByteBuf.method_52997(1);
         friendlyByteBuf.method_52990(dataEnd);
         long compressionBound = Zstd.compressBound(dataSize);
         if (compressionBound + dataStart > 2147483647L) {
            throw new IllegalStateException("Compression bound is >2GB");
         }

         if (compressDstBuffer == null || compressDstBuffer.length < compressionBound + dataStart) {
            compressDstBuffer = new byte[(int)(compressionBound + dataStart)];
         }

         long compressedSize = Zstd.compressByteArray(
            compressDstBuffer, dataStart, compressDstBuffer.length - dataStart, friendlyByteBuf.array(), dataStart, dataSize, DEFAULT_COMPRESSION_LEVEL
         );
         if (Zstd.isError(compressedSize)) {
            throw new IllegalStateException("Zstd compression failed: " + Zstd.getErrorName(compressedSize));
         }

         if (compressedSize + dataStart > 2147483647L) {
            throw new IllegalStateException("Compressed size is >2GB");
         }

         System.arraycopy(friendlyByteBuf.array(), 0, compressDstBuffer, 0, dataStart);
         int splitSize = serverConfig.tunnelSplitSize() - 1;
         int totalSize = (int)(compressedSize + dataStart);
         if (totalSize > serverConfig.maximumTunnelPacketSize()) {
            ChatUtils.error("Refusing to send packet " + packet.id() + " because totalSize > maximum (" + serverConfig.maximumTunnelPacketSize() + ")");
            return;
         }

         if (totalSize <= splitSize) {
            byte[] copied = new byte[totalSize + 1];
            copied[0] = 3;
            System.arraycopy(compressDstBuffer, 0, copied, 1, totalSize);
            sendInner(new AxiomServerboundTunnel(copied));
         } else {
            int srcPos = 0;

            while (srcPos < totalSize) {
               int remaining = Math.min(splitSize, totalSize - srcPos);
               byte bufferFlags = 0;
               if (srcPos == 0) {
                  bufferFlags = (byte)(bufferFlags | 1);
               }

               if (srcPos + remaining >= totalSize) {
                  bufferFlags = (byte)(bufferFlags | 2);
               }

               byte[] copied = new byte[remaining + 1];
               copied[0] = bufferFlags;
               System.arraycopy(compressDstBuffer, srcPos, copied, 1, remaining);
               sendInner(new AxiomServerboundTunnel(copied));
               srcPos += remaining;
            }
         }
      } else {
         sendInner(packet);
      }
   }

   private static void sendInner(AxiomServerboundPacket packet) {
      ClientPlayNetworking.send(packet);
   }

   public static void updateItemBlockRenderTypes() {
      AxiomConfig.SubcategoryBlockAttributes attributes = Axiom.configuration.blockAttributes;
      if (attributes.showStructureVoidBlocks) {
         class_4696.field_21469.put(class_2246.field_10369, class_1921.method_23581());
      }

      if (attributes.showLightBlocks) {
         class_4696.field_21469.put(class_2246.field_31037, class_1921.method_23581());
      }

      if (attributes.showMovingPistonBlocks) {
         class_4696.field_21469.put(class_2246.field_10008, class_1921.method_23583());
      }
   }

   public static boolean hasPermission(AxiomPermission axiomPermission) {
      return ClientRestrictions.permissions.contains(axiomPermission);
   }

   public static boolean hasPermissions(EnumSet<AxiomPermission> permissions) {
      return ClientRestrictions.permissions.containsAll(permissions);
   }

   public static boolean isAxiomActive() {
      return isAxiomActive(EditorUI.isEnabled() ? class_1934.field_9219 : class_1934.field_9220);
   }

   public static void loadCommercialLicenseHistory(class_5321<class_1937> resourceKey) {
      String newHistoryIdentifier;
      if (class_310.method_1551().method_1496()) {
         String resource = StringUtils.convertResourceToPretty(resourceKey.method_29177());
         newHistoryIdentifier = "Singleplayer/" + class_310.method_1551().method_1576().field_23784.method_27005() + "/" + resource;
      } else {
         SocketAddress address = class_310.method_1551().method_1562().method_48296().method_10755();
         String addressIdentifier;
         if (address instanceof InetSocketAddress inetSocketAddress) {
            addressIdentifier = inetSocketAddress.getAddress().getHostAddress();
         } else {
            addressIdentifier = address.toString();
         }

         String resource = StringUtils.convertResourceToPretty(resourceKey.method_29177());
         newHistoryIdentifier = "Multiplayer/" + addressIdentifier + "/" + resource;
      }

      Dispatcher.tryLoadHistory(newHistoryIdentifier);
   }

   public static void onAxiomEnabled(class_310 client) {
      if (Axiom.configuration.internal.shownIntroduction) {
         if (Axiom.configuration.internal.hadEditorUIOpen && client.field_1761 != null && client.field_1761.method_2920() == class_1934.field_9219) {
            EditorUI.enable();
         }

         class_2561 conflicts = getEditorUiKeybindConflicts(client);
         if (conflicts != null) {
            ChatUtils.error(class_2561.method_43470("The Editor UI keybind has conflicts: ").method_10852(conflicts));
         } else if (Axiom.configuration.internal.showOpenConfigTip) {
            ChatUtils.info("Tip: Access the Axiom config by running /axiomconfig");
         } else if (Axiom.configuration.internal.showOpenContextMenuTip) {
            ChatUtils.info(
               class_2561.method_43470("Tip: Access the Axiom context menu by holding [")
                  .method_10852(class_2561.method_43472("axiom.keybind.context").method_27693("]"))
            );
         } else if (Axiom.configuration.internal.showOpenEditorTip) {
            ChatUtils.info(
               class_2561.method_43470("Tip: Access the Axiom Editor UI by pressing [")
                  .method_10852(class_2561.method_43472("axiom.keybind.toggle_editor_ui").method_27693("]"))
            );
         }
      }
   }

   @Nullable
   private static class_2561 getEditorUiKeybindConflicts(class_310 client) {
      class_304 toggleEditor = ClientEvents.toggleEditorUiKeyBind;
      if (!toggleEditor.method_1415()) {
         boolean hasCollision = false;
         class_5250 mutableComponent = class_2561.method_43473();

         for (class_304 other : client.field_1690.field_1839) {
            if (other != toggleEditor && toggleEditor.method_1435(other)) {
               if (hasCollision) {
                  mutableComponent.method_27693(", ");
               }

               hasCollision = true;
               mutableComponent.method_10852(class_2561.method_43471(other.method_1431()));
            }
         }

         return hasCollision ? mutableComponent : null;
      } else {
         return null;
      }
   }
}
