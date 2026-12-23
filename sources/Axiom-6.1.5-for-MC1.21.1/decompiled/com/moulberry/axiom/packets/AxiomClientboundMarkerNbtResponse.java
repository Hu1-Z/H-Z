package com.moulberry.axiom.packets;

import com.moulberry.axiom.marker.MarkerEntityManipulator;
import java.util.UUID;
import net.minecraft.class_2487;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundMarkerNbtResponse implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:marker_nbt_response");
   public final UUID uuid;
   public final class_2487 data;

   public AxiomClientboundMarkerNbtResponse(UUID uuid, class_2487 data) {
      this.uuid = uuid;
      this.data = data.method_10553();
   }

   public AxiomClientboundMarkerNbtResponse(class_2540 friendlyByteBuf) {
      this.uuid = friendlyByteBuf.method_10790();
      this.data = friendlyByteBuf.method_10798();
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10797(this.uuid);
      friendlyByteBuf.method_10794(this.data);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      MarkerEntityManipulator.receivedNbtData(this.uuid, this.data);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundMarkerNbtResponse::new);
   }
}
