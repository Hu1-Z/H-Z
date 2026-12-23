package com.moulberry.axiom.packets;

import com.moulberry.axiom.world_properties.client.ClientWorldPropertiesRegistry;
import com.moulberry.axiom.world_properties.client.ClientWorldProperty;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundSetWorldProperty implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:set_world_property");
   private final class_2960 id;
   private final int type;
   private final byte[] bytes;

   public AxiomClientboundSetWorldProperty(class_2960 id, int type, byte[] bytes) {
      this.id = id;
      this.type = type;
      this.bytes = bytes;
   }

   public AxiomClientboundSetWorldProperty(class_2540 friendlyByteBuf) {
      this.id = friendlyByteBuf.method_10810();
      this.type = friendlyByteBuf.method_10816();
      this.bytes = friendlyByteBuf.method_10795();
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10812(this.id);
      friendlyByteBuf.method_10804(this.type);
      friendlyByteBuf.method_10813(this.bytes);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      ClientWorldProperty<?> worldProperty = ClientWorldPropertiesRegistry.PROPERTY_MAP.get(this.id);
      if (worldProperty != null && worldProperty.getType().getTypeId() == this.type) {
         worldProperty.setRemoteValue(this.bytes);
      }
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundSetWorldProperty::new);
   }
}
