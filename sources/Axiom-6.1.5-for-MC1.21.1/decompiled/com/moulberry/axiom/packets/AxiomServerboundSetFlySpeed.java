package com.moulberry.axiom.packets;

import com.moulberry.axiom.restrictions.AxiomPermission;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundSetFlySpeed implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:set_fly_speed");
   private final float flySpeed;

   public AxiomServerboundSetFlySpeed(float flySpeed) {
      this.flySpeed = flySpeed;
   }

   public AxiomServerboundSetFlySpeed(class_2540 friendlyByteBuf) {
      this.flySpeed = friendlyByteBuf.readFloat();
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52941(this.flySpeed);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.PLAYER_SPEED)) {
         player.method_31549().method_7248(this.flySpeed);
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundSetFlySpeed::new);
   }
}
