package com.moulberry.axiom.packets;

import com.moulberry.axiom.world_modification.Dispatcher;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundUpdateAvailableDispatchSends implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:update_available_dispatch_sends");
   private final int add;
   private final int max;

   public AxiomClientboundUpdateAvailableDispatchSends(int add, int max) {
      this.add = add;
      this.max = max;
   }

   public AxiomClientboundUpdateAvailableDispatchSends(class_2540 friendlyByteBuf) {
      this.add = friendlyByteBuf.method_10816();
      this.max = friendlyByteBuf.method_10816();
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_10804(this.add);
      friendlyByteBuf.method_10804(this.max);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      Dispatcher.updateAvailableDispatchSends(this.add, this.max);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundUpdateAvailableDispatchSends::new);
   }
}
