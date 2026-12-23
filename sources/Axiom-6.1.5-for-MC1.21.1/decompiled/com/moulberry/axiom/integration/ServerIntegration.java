package com.moulberry.axiom.integration;

import com.moulberry.axiom.AxiomClient;
import com.moulberry.axiom.ClientEvents;
import com.moulberry.axiom.packets.AxiomServerboundSetFlySpeed;
import com.moulberry.axiom.packets.AxiomServerboundSetGameMode;
import com.moulberry.axiom.packets.AxiomServerboundSetTime;
import com.moulberry.axiom.packets.SupportedProtocol;
import com.moulberry.axiom.restrictions.AxiomPermission;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.class_1656;
import net.minecraft.class_1934;
import net.minecraft.class_2596;
import net.minecraft.class_310;
import net.minecraft.class_636;
import net.minecraft.class_638;
import net.minecraft.class_746;

public class ServerIntegration {
   private static Float pendingFlySpeed = null;
   private static class_1934 pendingGameType = null;
   private static Integer pendingTime = null;
   private static Boolean pendingTimeFrozen = null;
   private static List<class_2596<?>> pendingPackets = new ArrayList<>();

   public static void changeFlySpeed(float flySpeed) {
      if (ClientEvents.serverSupportsProtocol(SupportedProtocol.SET_FLY_SPEED)) {
         flySpeed = Math.max(-1.0F, Math.min(1.0F, flySpeed));
         class_746 player = class_310.method_1551().field_1724;
         if (player != null) {
            class_1656 abilities = player.method_31549();
            abilities.method_7248(flySpeed);
            pendingFlySpeed = flySpeed;
         }
      }
   }

   public static void syncFlySpeed() {
      class_746 player = class_310.method_1551().field_1724;
      if (player != null) {
         class_1656 abilities = player.method_31549();
         changeFlySpeed(abilities.method_7252());
      }
   }

   public static void changeGameMode(class_1934 gameType) {
      AxiomPermission permission = switch (gameType) {
         case field_9215 -> AxiomPermission.PLAYER_GAMEMODE_SURVIVAL;
         case field_9220 -> AxiomPermission.PLAYER_GAMEMODE_CREATIVE;
         case field_9216 -> AxiomPermission.PLAYER_GAMEMODE_ADVENTURE;
         case field_9219 -> AxiomPermission.PLAYER_GAMEMODE_SPECTATOR;
         default -> AxiomPermission.PLAYER_GAMEMODE;
      };
      if (AxiomClient.hasPermission(permission)) {
         class_636 gameMode = class_310.method_1551().field_1761;
         if (gameMode != null) {
            gameMode.method_2907(gameType);
         }

         pendingGameType = gameType;
      }
   }

   public static void sendPacketAfterUpdates(class_2596<?> packet) {
      pendingPackets.add(packet);
   }

   public static class_1934 getGameType() {
      class_636 gameMode = class_310.method_1551().field_1761;
      return gameMode != null ? gameMode.method_2920() : null;
   }

   public static void changeTime(int time) {
      if (ClientEvents.serverSupportsProtocol(SupportedProtocol.SET_WORLD_TIME)) {
         pendingTime = time;
      }
   }

   public static void changeTimeFrozen(boolean frozen) {
      if (ClientEvents.serverSupportsProtocol(SupportedProtocol.SET_WORLD_TIME)) {
         pendingTimeFrozen = frozen;
      }
   }

   public static void sendChangeGameModeImmediately(class_1934 gameType) {
      AxiomPermission permission = switch (gameType) {
         case field_9215 -> AxiomPermission.PLAYER_GAMEMODE_SURVIVAL;
         case field_9220 -> AxiomPermission.PLAYER_GAMEMODE_CREATIVE;
         case field_9216 -> AxiomPermission.PLAYER_GAMEMODE_ADVENTURE;
         case field_9219 -> AxiomPermission.PLAYER_GAMEMODE_SPECTATOR;
         default -> AxiomPermission.PLAYER_GAMEMODE;
      };
      if (AxiomClient.hasPermission(permission)) {
         new AxiomServerboundSetGameMode(gameType).send();
      }
   }

   public static void sendPendingUpdates() {
      class_746 player = class_310.method_1551().field_1724;
      class_638 level = class_310.method_1551().field_1687;
      if (player != null && level != null) {
         if (pendingGameType != null) {
            new AxiomServerboundSetGameMode(pendingGameType).send();
         }

         if (pendingFlySpeed != null) {
            new AxiomServerboundSetFlySpeed(pendingFlySpeed).send();
         }

         if (pendingTime != null) {
            new AxiomServerboundSetTime(level.method_27983(), pendingTime, pendingTimeFrozen).send();
         } else if (pendingTimeFrozen != null && pendingTimeFrozen) {
            int currentTime = (int)(level.method_8532() % 24000L);
            new AxiomServerboundSetTime(level.method_27983(), currentTime, pendingTimeFrozen).send();
         } else if (pendingTimeFrozen != null && !pendingTimeFrozen) {
            new AxiomServerboundSetTime(level.method_27983(), null, pendingTimeFrozen).send();
         }

         for (class_2596<?> packet : pendingPackets) {
            player.field_3944.method_52787(packet);
         }

         pendingGameType = null;
         pendingFlySpeed = null;
         pendingTime = null;
         pendingTimeFrozen = null;
         pendingPackets.clear();
      } else {
         pendingGameType = null;
         pendingFlySpeed = null;
         pendingTime = null;
         pendingTimeFrozen = null;
         pendingPackets.clear();
      }
   }
}
