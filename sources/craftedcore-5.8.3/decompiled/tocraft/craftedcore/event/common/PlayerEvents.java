package tocraft.craftedcore.event.common;

import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;
import tocraft.craftedcore.event.Event;
import tocraft.craftedcore.event.EventFactory;

public final class PlayerEvents {
   public static final Event<PlayerEvents.PlayerJoin> PLAYER_JOIN = EventFactory.createWithVoid();
   public static final Event<PlayerEvents.PlayerQuit> PLAYER_QUIT = EventFactory.createWithVoid();
   public static final Event<PlayerEvents.PlayerRespawn> PLAYER_RESPAWN = EventFactory.createWithVoid();
   public static final Event<PlayerEvents.AwardAdvancement> AWARD_ADVANCEMENT = EventFactory.createWithVoid();
   public static final Event<PlayerEvents.RevokeAdvancement> REVOKE_ADVANCEMENT = EventFactory.createWithVoid();
   public static final Event<PlayerEvents.AllowSleepTime> ALLOW_SLEEP_TIME = EventFactory.createWithInteractionResult();
   public static final Event<PlayerEvents.SleepFinishedTime> SLEEP_FINISHED_TIME = EventFactory.createWithCallback(callbacks -> (level, newTime) -> {
      long newNewTime = 0L;

      for (PlayerEvents.SleepFinishedTime callback : callbacks) {
         long newTimeIn = callback.setTimeAddition(level, newTime);
         if (level.getDayTime() <= newTime) {
            newNewTime = newTimeIn;
         }
      }

      return newNewTime;
   });
   public static final Event<PlayerEvents.DestroySpeed> DESTROY_SPEED = EventFactory.createWithCallback(callbacks -> (player, newSpeed) -> {
      for (PlayerEvents.DestroySpeed callback : callbacks) {
         newSpeed = callback.setDestroySpeed(player, newSpeed);
      }

      return newSpeed;
   });

   @FunctionalInterface
   public interface AllowSleepTime {
      InteractionResult allowSleepTime(Player var1, @Nullable BlockPos var2, boolean var3);
   }

   @FunctionalInterface
   public interface AwardAdvancement {
      void award(ServerPlayer var1, AdvancementHolder var2, String var3);
   }

   @FunctionalInterface
   public interface DestroySpeed {
      float setDestroySpeed(Player var1, float var2);
   }

   @FunctionalInterface
   public interface PlayerJoin {
      void join(ServerPlayer var1);
   }

   @FunctionalInterface
   public interface PlayerQuit {
      void quit(ServerPlayer var1);
   }

   @FunctionalInterface
   public interface PlayerRespawn {
      void clone(ServerPlayer var1, ServerPlayer var2);
   }

   @FunctionalInterface
   public interface RevokeAdvancement {
      void revoke(ServerPlayer var1, AdvancementHolder var2, String var3);
   }

   @FunctionalInterface
   public interface SleepFinishedTime {
      long setTimeAddition(ServerLevel var1, long var2);
   }
}
