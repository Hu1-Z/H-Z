package frontline.combat.fcp.entity.projectile;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.WeakHashMap;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.projectile.Projectile;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.entity.EntityJoinLevelEvent;
import net.neoforged.neoforge.event.tick.ServerTickEvent.Post;

@EventBusSubscriber(modid = "fcp")
public final class FrozenProjectileReaper {
   private static final int FROZEN_SECONDS = 5;
   private static final int CHECK_INTERVAL = 20;
   private static final Map<Entity, int[]> SEEN = new WeakHashMap<>();
   private static int clock;

   private FrozenProjectileReaper() {
   }

   private static boolean ours(Entity entity) {
      if (!(entity instanceof Projectile)) {
         return false;
      }

      String name = entity.getClass().getName();
      return name.startsWith("com.atsuishio.superbwarfare.") || name.startsWith("frontline.combat.fcp.");
   }

   @SubscribeEvent
   public static void onJoin(EntityJoinLevelEvent event) {
      if (!event.getLevel().isClientSide() && event.loadedFromDisk() && ours(event.getEntity())) {
         event.setCanceled(true);
      }
   }

   @SubscribeEvent
   public static void onServerTick(Post event) {
      if (++clock % 20 == 0) {
         MinecraftServer server = event.getServer();
         if (server != null) {
            for (ServerLevel level : server.getAllLevels()) {
               List<Entity> frozen = new ArrayList<>();

               for (Entity entity : level.getAllEntities()) {
                  if (ours(entity) && !entity.isRemoved()) {
                     int[] seen = SEEN.get(entity);
                     if (seen == null) {
                        SEEN.put(entity, new int[]{entity.tickCount, 0});
                     } else if (entity.tickCount != seen[0]) {
                        seen[0] = entity.tickCount;
                        seen[1] = 0;
                     } else if (++seen[1] >= 5) {
                        frozen.add(entity);
                     }
                  }
               }

               frozen.forEach(Entity::discard);
            }
         }
      }
   }
}
