package com.moulberry.axiom.packets;

import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.List;
import java.util.UUID;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2540;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_1297.class_5529;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundDeleteEntity implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:delete_entity");
   private final List<UUID> delete;
   private static final class_2561 UNSUPPORTED_MESSAGE = class_2561.method_43470("Server doesn't support (or doesn't allow) deleting entities")
      .method_27692(class_124.field_1061);

   public AxiomServerboundDeleteEntity(List<UUID> delete) {
      this.delete = List.copyOf(delete);
   }

   public AxiomServerboundDeleteEntity(class_2540 friendlyByteBuf) {
      this.delete = NetworkHelper.readList(friendlyByteBuf, buf -> buf.method_10790());
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      NetworkHelper.writeCollection(friendlyByteBuf, this.delete, (buf, uuid) -> buf.method_10797(uuid));
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.ENTITY_DELETE)) {
         class_3218 serverLevel = player.method_51469();

         for (UUID uuid : this.delete) {
            class_1297 entity = serverLevel.method_14190(uuid);
            if (entity != null && !(entity instanceof class_1657) && !entity.method_5703(e -> e instanceof class_1657)) {
               entity.method_5650(class_5529.field_26999);
            }
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundDeleteEntity::new);
   }

   @Override
   public void send() {
      if (!ClientEvents.serverSupportsProtocol(SupportedProtocol.DELETE_ENTITY)) {
         ChatUtils.error(UNSUPPORTED_MESSAGE);
      } else {
         AxiomServerboundPacket.super.send();
      }
   }
}
