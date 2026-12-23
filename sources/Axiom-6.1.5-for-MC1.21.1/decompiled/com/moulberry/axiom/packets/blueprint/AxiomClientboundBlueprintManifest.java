package com.moulberry.axiom.packets.blueprint;

import com.moulberry.axiom.blueprint.RawBlueprint;
import com.moulberry.axiom.blueprint.ServerBlueprintRegistry;
import com.moulberry.axiom.editor.windows.clipboard.BlueprintBrowserWindow;
import com.moulberry.axiom.packets.AxiomClientboundEnable;
import com.moulberry.axiom.packets.AxiomClientboundPacket;
import io.netty.buffer.Unpooled;
import java.util.HashMap;
import java.util.List;
import java.util.Map.Entry;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_3222;
import net.minecraft.class_5455;

public class AxiomClientboundBlueprintManifest implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:blueprint_manifest");
   private final boolean replace;
   private final ServerBlueprintRegistry registry;
   private final class_2540 rawByteBuf;
   private static final int MAX_SIZE = 1000000;

   public AxiomClientboundBlueprintManifest(boolean replace, ServerBlueprintRegistry registry) {
      this.replace = replace;
      this.registry = registry;
      this.rawByteBuf = null;
   }

   public AxiomClientboundBlueprintManifest(class_2540 rawByteBuf) {
      this.replace = false;
      this.registry = null;
      this.rawByteBuf = rawByteBuf;
   }

   public static AxiomClientboundBlueprintManifest read(class_2540 friendlyByteBuf) {
      if (AxiomClientboundEnable.lastReadServerConfig != null && AxiomClientboundEnable.lastReadServerConfig.blueprintVersion() == 2) {
         boolean replace = friendlyByteBuf.readBoolean();
         ServerBlueprintRegistry registry = ServerBlueprintRegistry.readManifest(friendlyByteBuf);
         return new AxiomClientboundBlueprintManifest(replace, registry);
      } else {
         friendlyByteBuf.method_52988(friendlyByteBuf.writerIndex());
         return new AxiomClientboundBlueprintManifest(true, new ServerBlueprintRegistry(new HashMap<>()));
      }
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      if (this.rawByteBuf != null) {
         friendlyByteBuf.method_52975(this.rawByteBuf);
      } else {
         friendlyByteBuf.method_52964(this.replace);
         this.registry.writeManifest(friendlyByteBuf);
      }
   }

   public static void sendMulti(List<class_3222> serverPlayers, ServerBlueprintRegistry registry) {
      class_2540 buf = new class_2540(Unpooled.buffer());
      buf.method_52964(true);

      for (Entry<String, RawBlueprint> entry : registry.blueprints().entrySet()) {
         buf.method_10814(entry.getKey());
         RawBlueprint.writeHeader(buf, entry.getValue());
         if (buf.writerIndex() > 1000000) {
            buf.method_10814("");
            AxiomClientboundBlueprintManifest packet = new AxiomClientboundBlueprintManifest(buf);

            for (class_3222 player : serverPlayers) {
               packet.send(player);
            }

            buf = new class_2540(Unpooled.buffer());
            buf.method_52964(false);
         }
      }

      buf.method_10814("");
      AxiomClientboundBlueprintManifest packet = new AxiomClientboundBlueprintManifest(buf);

      for (class_3222 player : serverPlayers) {
         packet.send(player);
      }
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      BlueprintBrowserWindow.setServerBlueprintRegistry(this.replace, this.registry);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundBlueprintManifest::read);
   }
}
