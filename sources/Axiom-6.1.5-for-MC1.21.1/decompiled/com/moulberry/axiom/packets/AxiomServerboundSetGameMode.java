package com.moulberry.axiom.packets;

import com.moulberry.axiom.restrictions.AxiomPermission;
import net.minecraft.class_1934;
import net.minecraft.class_2540;
import net.minecraft.class_2960;
import net.minecraft.class_3222;
import net.minecraft.server.MinecraftServer;

public class AxiomServerboundSetGameMode implements AxiomServerboundPacket {
   private static final class_2960 IDENTIFIER = class_2960.method_60654("axiom:set_gamemode");
   private final class_1934 gameType;

   public AxiomServerboundSetGameMode(class_1934 gameType) {
      this.gameType = gameType;
   }

   public AxiomServerboundSetGameMode(class_2540 friendlyByteBuf) {
      this.gameType = class_1934.method_8384(friendlyByteBuf.readByte());
   }

   @Override
   public class_2960 id() {
      return IDENTIFIER;
   }

   @Override
   public void write(class_2540 friendlyByteBuf) {
      friendlyByteBuf.method_52997(this.gameType.method_8379());
   }

   @Override
   public void handle(MinecraftServer server, class_3222 player) {
      AxiomPermission permission = switch (this.gameType) {
         case field_9215 -> AxiomPermission.PLAYER_GAMEMODE_SURVIVAL;
         case field_9220 -> AxiomPermission.PLAYER_GAMEMODE_CREATIVE;
         case field_9216 -> AxiomPermission.PLAYER_GAMEMODE_ADVENTURE;
         case field_9219 -> AxiomPermission.PLAYER_GAMEMODE_SPECTATOR;
         default -> AxiomPermission.PLAYER_GAMEMODE;
      };
      if (AxiomServerboundPacket.canUseAxiom(player, permission)) {
         player.method_7336(this.gameType);
      }
   }

   public static void register() {
      AxiomServerboundPacket.register(IDENTIFIER, AxiomServerboundSetGameMode::new);
   }
}
