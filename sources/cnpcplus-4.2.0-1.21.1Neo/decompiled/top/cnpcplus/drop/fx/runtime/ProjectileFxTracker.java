package top.cnpcplus.drop.fx.runtime;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.drop.fx.DropFxConfig;
import top.cnpcplus.drop.fx.ShapePreset;

public final class ProjectileFxTracker {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   public static final int MAX_TRACKED = 16;
   private static final Map<Entity, ProjectileFxTracker.Track> TRACKED = new HashMap<>();

   private ProjectileFxTracker() {
   }

   public static void track(Entity projectile, List<DropFxConfig> fxs) {
      track(projectile, fxs, false);
   }

   public static void track(Entity projectile, List<DropFxConfig> fxs, boolean follow) {
      if (projectile != null && fxs != null && !fxs.isEmpty()) {
         if (projectile.level() instanceof ServerLevel level) {
            synchronized (TRACKED) {
               if (TRACKED.size() >= 16 && !TRACKED.containsKey(projectile)) {
                  LOGGER.debug("[drop-fx] 尾迹跟踪数达上限 {}，丢弃弹射物 {}", 16, projectile.getName().getString());
                  return;
               }

               long now = level.getGameTime();
               TRACKED.put(projectile, new ProjectileFxTracker.Track(deepCopy(fxs), cycleOf(fxs), now, follow));
            }

            if (follow) {
               DropFxEngine.spawnFollowing(level, projectile, fxs);
            } else {
               DropFxEngine.spawn(level, projectile.getX(), projectile.getY(), projectile.getZ(), fxs);
            }
         }
      }
   }

   @SubscribeEvent
   public static void onLevelTick(Post event) {
      if (event.getLevel() instanceof ServerLevel level) {
         synchronized (TRACKED) {
            if (!TRACKED.isEmpty()) {
               long now = level.getGameTime();
               Iterator<Entry<Entity, ProjectileFxTracker.Track>> it = TRACKED.entrySet().iterator();

               while (it.hasNext()) {
                  Entry<Entity, ProjectileFxTracker.Track> entry = it.next();
                  Entity e = entry.getKey();
                  if (e.isRemoved()) {
                     it.remove();
                  } else {
                     ProjectileFxTracker.Track t = entry.getValue();
                     if (e.level() == level && !t.follow && now - t.lastSpawnTick >= t.cycleLen) {
                        if (e.level() instanceof ServerLevel el) {
                           t.lastSpawnTick = now;
                           DropFxEngine.spawn(el, e.getX(), e.getY(), e.getZ(), t.fxs);
                        } else {
                           it.remove();
                        }
                     }
                  }
               }
            }
         }
      }
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      synchronized (TRACKED) {
         TRACKED.clear();
      }
   }

   private static long cycleOf(List<DropFxConfig> fxs) {
      long max = 1L;

      for (DropFxConfig c : fxs) {
         for (ShapePreset p : c.shapes) {
            if (p.durationTicks > max) {
               max = p.durationTicks;
            }
         }
      }

      return max;
   }

   private static List<DropFxConfig> deepCopy(List<DropFxConfig> fxs) {
      List<DropFxConfig> out = new ArrayList<>(fxs.size());

      for (DropFxConfig c : fxs) {
         out.add(c.copy());
      }

      return out;
   }

   private static final class Track {
      final List<DropFxConfig> fxs;
      final long cycleLen;
      long lastSpawnTick;
      final boolean follow;

      Track(List<DropFxConfig> fxs, long cycleLen, long lastSpawnTick, boolean follow) {
         this.fxs = fxs;
         this.cycleLen = cycleLen;
         this.lastSpawnTick = lastSpawnTick;
         this.follow = follow;
      }
   }
}
