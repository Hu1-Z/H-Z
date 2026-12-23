package com.moulberry.axiom.packets;

import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.hooks.MarkerEntityExt;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.ChatUtils;
import java.util.UUID;
import net.minecraft.class_124;
import net.minecraft.class_2540;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_6335;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundMarkerNbtRequest implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:marker_nbt_request");
   public static int REASON_COPY = 0;
   public static int REASON_RIGHT_CLICK = 1;
   private final UUID uuid;
   private final int reason;
   private static final class_2561 UNSUPPORTED_MESSAGE = class_2561.method_43470("Server doesn't support (or doesn't allow) manipulating entities")
      .method_27692(class_124.field_1061);

   public AxiomServerboundMarkerNbtRequest(UUID uuid, int reason) {
      this.uuid = uuid;
      this.reason = reason;
   }

   public AxiomServerboundMarkerNbtRequest(class_2540 friendlyByteBuf) {
      this.uuid = friendlyByteBuf.method_10790();
      this.reason = friendlyByteBuf.method_10816();
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10797(this.uuid);
      friendlyByteBuf.method_10804(this.reason);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.ENTITY_REQUESTDATA)) {
         class_3218 serverLevel = player.method_51469();
         if (serverLevel.method_14190(this.uuid) instanceof class_6335 marker) {
            new AxiomClientboundMarkerNbtResponse(this.uuid, ((MarkerEntityExt)marker).axiom$getData()).send(player);
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundMarkerNbtRequest::new);
   }

   @Override
   public void send() {
      if (!ClientEvents.serverSupportsProtocol(SupportedProtocol.MANIPULATE_ENTITY)) {
         ChatUtils.error(UNSUPPORTED_MESSAGE);
      } else {
         AxiomServerboundPacket.super.send();
      }
   }
}
