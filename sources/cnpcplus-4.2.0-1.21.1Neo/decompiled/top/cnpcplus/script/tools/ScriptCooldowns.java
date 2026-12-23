package top.cnpcplus.script.tools;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;
import noppes.npcs.api.block.IBlock;
import noppes.npcs.api.entity.IEntity;
import noppes.npcs.api.item.IItemScripted;

@EventBusSubscriber(modid = "cnpcplus")
public final class ScriptCooldowns {
   private static final Map<ScriptCooldowns.Key, Integer> ENDS = new HashMap<>();

   public void start(Object owner, String id, int durationTicks) {
      if (durationTicks < 0) {
         throw new IllegalArgumentException("durationTicks must be nonnegative");
      }

      int tick = ScriptWorld.server().getTickCount();
      ScriptCooldowns.Key key = key(owner, id);
      if (durationTicks == 0) {
         ENDS.remove(key);
      } else {
         ENDS.put(key, tick + durationTicks);
      }
   }

   public int getRemaining(Object owner, String id) {
      int tick = ScriptWorld.server().getTickCount();
      return Math.max(0, ENDS.getOrDefault(key(owner, id), tick) - tick);
   }

   public boolean isReady(Object owner, String id) {
      return this.getRemaining(owner, id) == 0;
   }

   public boolean tryStart(Object owner, String id, int durationTicks) {
      if (durationTicks < 0) {
         throw new IllegalArgumentException("durationTicks must be nonnegative");
      }

      int tick = ScriptWorld.server().getTickCount();
      ScriptCooldowns.Key key = key(owner, id);
      if (ENDS.getOrDefault(key, tick) - tick > 0) {
         return false;
      }

      if (durationTicks > 0) {
         ENDS.put(key, tick + durationTicks);
      }

      return true;
   }

   public void clear(Object owner, String id) {
      ScriptWorld.server();
      ENDS.remove(key(owner, id));
   }

   private static ScriptCooldowns.Key key(Object owner, String id) {
      if (id == null || id.isBlank() || id.length() > 128) {
         throw new IllegalArgumentException("Invalid cooldown ID");
      } else if (owner instanceof IEntity<?> entity) {
         return new ScriptCooldowns.Key(new ScriptCooldowns.EntityOwner(entity.getMCEntity().getUUID()), id);
      } else if (owner instanceof IBlock block && block.getMCTileEntity() != null) {
         return new ScriptCooldowns.Key(block.getMCTileEntity(), id);
      } else if (owner instanceof IItemScripted item) {
         return new ScriptCooldowns.Key(item.getMCItemStack(), id);
      } else {
         throw new IllegalArgumentException("Expected NPC, player, scripted block, door or carrier");
      }
   }

   @SubscribeEvent
   public static void tick(Post event) {
      int now = event.getServer().getTickCount();
      if (now % 20 == 0) {
         ENDS.values().removeIf(end -> end - now <= 0);
      }
   }

   @SubscribeEvent
   public static void stop(ServerStoppedEvent event) {
      ENDS.clear();
   }

   private record EntityOwner(UUID uuid) {
   }

   private record Key(Object owner, String id) {
   }
}
