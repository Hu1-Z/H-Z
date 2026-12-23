package com.moulberry.axiom.packets;

import com.moulberry.axiom.restrictions.ClientRestrictions;
import com.moulberry.axiom.restrictions.Restrictions;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_310;
import net.minecraft.class_5455;

public class AxiomClientboundRestrictions implements AxiomClientboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:restrictions");
   public final Restrictions restrictions;

   public AxiomClientboundRestrictions(Restrictions restrictions) {
      this.restrictions = restrictions;
   }

   public AxiomClientboundRestrictions(class_2540 friendlyByteBuf) {
      this.restrictions = new Restrictions(friendlyByteBuf);
   }

   @Override
   public class_2960 packetIdentifier() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      this.restrictions.write(friendlyByteBuf);
   }

   @Override
   public void handle(class_310 client, class_5455 registryAccess) {
      ClientRestrictions.update(this.restrictions);
   }

   public static void register() {
      AxiomClientboundPacket.register(IDENTIFIER, AxiomClientboundRestrictions::new);
   }
}
