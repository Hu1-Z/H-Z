package com.moulberry.axiom.packets;

import com.moulberry.axiom.VersionUtils;
import com.moulberry.axiom.restrictions.AxiomPermission;
import java.util.Set;
import net.minecraft.class_1937;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3218;
import net.minecraft.class_3222;
import net.minecraft.class_5321;
import net.minecraft.class_7924;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundTeleport implements AxiomServerboundPacket {
   public static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:teleport");
   private final class_5321<class_1937> world;
   private final double x;
   private final double y;
   private final double z;
   private final float yRot;
   private final float xRot;

   public AxiomServerboundTeleport(class_5321<class_1937> world, double x, double y, double z, float yRot, float xRot) {
      this.world = world;
      this.x = x;
      this.y = y;
      this.z = z;
      this.yRot = yRot;
      this.xRot = xRot;
   }

   public AxiomServerboundTeleport(class_2540 friendlyByteBuf) {
      this.world = friendlyByteBuf.method_44112(class_7924.field_41223);
      this.x = friendlyByteBuf.readDouble();
      this.y = friendlyByteBuf.readDouble();
      this.z = friendlyByteBuf.readDouble();
      this.yRot = friendlyByteBuf.readFloat();
      this.xRot = friendlyByteBuf.readFloat();
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_44116(this.world);
      friendlyByteBuf.method_52940(this.x);
      friendlyByteBuf.method_52940(this.y);
      friendlyByteBuf.method_52940(this.z);
      friendlyByteBuf.method_52941(this.yRot);
      friendlyByteBuf.method_52941(this.xRot);
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      if (AxiomServerboundPacket.canUseAxiom(player, AxiomPermission.PLAYER_TELEPORT)) {
         class_3218 level = server.method_3847(this.world);
         if (level != null) {
            VersionUtils.genericTeleportTo(player, level, this.x, this.y, this.z, Set.of(), this.yRot, this.xRot, true);
         }
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundTeleport::new);
   }
}
