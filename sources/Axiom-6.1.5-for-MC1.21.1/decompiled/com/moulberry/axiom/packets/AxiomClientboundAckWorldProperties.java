package com.moulberry.axiom.packets;

import com.moulberry.axiom.world_properties.client.ClientWorldPropertiesRegistry;
import com.moulberry.axiom.world_properties.client.ClientWorldProperty;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundAckWorldProperties implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:ack_world_properties");
   private final int updateId;

   public AxiomClientboundAckWorldProperties(int updateId) {
      this.updateId = updateId;
   }

   public AxiomClientboundAckWorldProperties(class_2540 friendlyByteBuf) {
      this.updateId = friendlyByteBuf.method_10816();
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10804(this.updateId);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      for (ClientWorldProperty<?> worldProperty : ClientWorldPropertiesRegistry.PROPERTY_MAP.values()) {
         worldProperty.ackChangesUpTo(this.updateId);
      }
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundAckWorldProperties::new);
   }
}
