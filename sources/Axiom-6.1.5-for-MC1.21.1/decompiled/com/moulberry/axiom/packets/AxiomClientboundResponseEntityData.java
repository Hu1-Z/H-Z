package com.moulberry.axiom.packets;

import com.moulberry.axiom.utils.NetworkHelper;
import com.moulberry.axiom.world_modification.Dispatcher;
import java.util.Map;
import java.util.UUID;
import net.minecraft.class_2487;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundResponseEntityData implements AxiomClientboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:response_entity_data");
   private final long id;
   private final boolean finished;
   private final Map<UUID, class_2487> entityData;

   public AxiomClientboundResponseEntityData(long id, boolean finished, Map<UUID, class_2487> entityData) {
      this.id = id;
      this.finished = finished;
      this.entityData = Map.copyOf(entityData);
   }

   public static AxiomClientboundResponseEntityData read(class_2540 friendlyByteBuf) {
      long id = friendlyByteBuf.readLong();
      boolean finished = friendlyByteBuf.readBoolean();
      Map<UUID, class_2487> entityData = NetworkHelper.readLinkedHashMap(friendlyByteBuf, buf -> buf.method_10790(), buf -> buf.method_10798());
      return new AxiomClientboundResponseEntityData(id, finished, entityData);
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52974(this.id);
      friendlyByteBuf.method_52964(this.finished);
      NetworkHelper.writeMap(friendlyByteBuf, this.entityData, (buf, uuid) -> buf.method_10797(uuid), (buf, nbt) -> buf.method_10794(nbt));
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      Dispatcher.finishRequestEntityData(this.id, this.finished, this.entityData);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundResponseEntityData::read);
   }
}
