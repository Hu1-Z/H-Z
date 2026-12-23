package com.moulberry.axiom.packets;

import com.moulberry.axiom.hooks.ServerPlayerExt;
import com.moulberry.axiom.restrictions.AxiomPermission;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundSetNoPhysicalTrigger implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:set_no_physical_trigger");
   private final boolean noPhysicalTrigger;

   public AxiomServerboundSetNoPhysicalTrigger(boolean noPhysicalTrigger) {
      this.noPhysicalTrigger = noPhysicalTrigger;
   }

   public AxiomServerboundSetNoPhysicalTrigger(class_2540 friendlyByteBuf) {
      this.noPhysicalTrigger = friendlyByteBuf.readBoolean();
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52964(this.noPhysicalTrigger);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.PLAYER_SETNOPHYSICALTRIGGER)) {
         ((ServerPlayerExt)player).axiom$setNoPhysicalTrigger(this.noPhysicalTrigger);
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundSetNoPhysicalTrigger::new);
   }
}
