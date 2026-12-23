package com.moulberry.axiom.packets;

import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.restrictions.AxiomPermission;
import com.moulberry.axiom.utils.ChatUtils;
import com.moulberry.axiom.utils.EntityDataUtils;
import com.moulberry.axiom.utils.NetworkHelper;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.UUID;
import net.minecraft.class_124;
import net.minecraft.class_1297;
import net.minecraft.class_1657;
import net.minecraft.class_2487;
import net.minecraft.class_2540;
import net.minecraft.class_2561;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundRequestEntityData implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:request_entity_data");
   private final long id;
   private final List<UUID> request;
   private static final class_2561 UNSUPPORTED_MESSAGE = class_2561.method_43470("Server doesn't support (or doesn't allow) requesting entity data")
      .method_27692(class_124.field_1061);

   public AxiomServerboundRequestEntityData(long id, List<UUID> request) {
      this.id = id;
      this.request = List.copyOf(request);
   }

   public AxiomServerboundRequestEntityData(class_2540 friendlyByteBuf) {
      this.id = friendlyByteBuf.readLong();
      this.request = NetworkHelper.readList(friendlyByteBuf, buf -> buf.method_10790());
   }

   @Override
   public boolean useTunnel() {
      return true;
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52974(this.id);
      NetworkHelper.writeCollection(friendlyByteBuf, this.request, (buf, uuid) -> buf.method_10797(uuid));
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (!AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.ENTITY_REQUESTDATA)) {
         new AxiomClientboundResponseEntityData(this.id, true, Map.of()).send(player);
      } else {
         class_3218 serverLevel = player.method_51469();
         int maxPacketSize = 1048576;
         int remainingBytes = 1048576;
         Map<UUID, class_2487> entityData = new HashMap<>();
         Set<UUID> visitedEntities = new HashSet<>();

         for (UUID uuid : this.request) {
            if (visitedEntities.add(uuid)) {
               class_1297 entity = serverLevel.method_14190(uuid);
               if (entity != null && !(entity instanceof class_1657)) {
                  class_2487 entityTag = EntityDataUtils.saveRoot(entity);
                  if (entityTag != null) {
                     int size = entityTag.method_47988();
                     if (size >= 1048576) {
                        new AxiomClientboundResponseEntityData(this.id, false, Map.of(uuid, entityTag)).send(player);
                     } else {
                        if (remainingBytes - size < 0) {
                           new AxiomClientboundResponseEntityData(this.id, false, entityData).send(player);
                           entityData.clear();
                           remainingBytes = 1048576;
                        }

                        entityData.put(uuid, entityTag);
                        remainingBytes -= size;
                     }
                  }
               }
            }
         }

         new AxiomClientboundResponseEntityData(this.id, true, entityData).send(player);
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundRequestEntityData::new);
   }

   @Override
   public void send() {
      if (!ClientEvents.serverSupportsProtocol(SupportedProtocol.REQUEST_ENTITY)) {
         ChatUtils.error(UNSUPPORTED_MESSAGE);
      } else {
         AxiomServerboundPacket.super.send();
      }
   }
}
