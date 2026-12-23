package top.cnpcplus.drop.fx.runtime;

import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Map;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppedEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent.Post;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import top.cnpcplus.drop.fx.DropFxConfig;
import top.cnpcplus.drop.fx.ShapePreset;

public final class DropFxEngine {
   private static final Logger LOGGER = LoggerFactory.getLogger("cnpcplus");
   private static final Map<ServerLevel, List<DropFxInstance>> LEVEL_QUEUES = new IdentityHashMap<>();

   private DropFxEngine() {
   }

   public static void spawn(ServerLevel level, double cx, double cy, double cz, List<DropFxConfig> fxs) {
      spawn(level, cx, cy, cz, fxs, null);
   }

   public static void spawnFollowing(ServerLevel level, Entity projectile, List<DropFxConfig> fxs) {
      spawn(level, projectile.getX(), projectile.getY(), projectile.getZ(), fxs, projectile);
   }

   private static void spawn(ServerLevel level, double cx, double cy, double cz, List<DropFxConfig> fxs, Entity anchor) {
      if (fxs != null && !fxs.isEmpty()) {
         List<DropFxInstance> queue = queueOf(level);
         if (queue.size() >= 32) {
            LOGGER.debug("[drop-fx] 维度实例数达上限 {}，丢弃新特效 pos=({},{},{})", new Object[]{32, cx, cy, cz});
         } else {
            DropFxInstance inst = new DropFxInstance(cx, cy, cz, fxs, level.getGameTime(), anchor);
            queue.add(inst);
            String fxsDetail = String.join(", ", inst.fxs.stream().map(fx -> fx.summary()).toList());
            LOGGER.debug("[drop-fx] 合成特效启动 configs={} pos=({},{},{}) dur={}t fxs=[{}]", new Object[]{inst.fxs.size(), cx, cy, cz, inst.maxDuration, fxsDetail});
         }
      }
   }

   @SubscribeEvent
   public static void onLevelTick(Post event) {
      if (event.getLevel() instanceof ServerLevel level) {
         List<DropFxInstance> queue = queueOf(level);
         if (!queue.isEmpty()) {
            int levelBudget = 1024;
            long now = level.getGameTime();
            Iterator<DropFxInstance> it = queue.iterator();

            while (it.hasNext()) {
               DropFxInstance inst = it.next();
               if (inst.anchor == null ? now - inst.startTick < inst.maxDuration : !inst.anchor.isRemoved() && inst.anchor.level() == level) {
                  if (levelBudget > 0) {
                     int consumed = drive(level, inst, now - inst.startTick, Math.min(256, levelBudget));
                     levelBudget -= consumed;
                  }
               } else {
                  it.remove();
               }
            }
         }
      }
   }

   private static int drive(ServerLevel level, DropFxInstance inst, long age, int budget) {
      int consumed = 0;
      Vec3 center = inst.center();

      for (DropFxConfig cfg : inst.fxs) {
         if (budget <= 0) {
            return consumed;
         }

         ResourceLocation id = ResourceLocation.tryParse(cfg.particleId);
         if ((id == null ? null : (ParticleType)BuiltInRegistries.PARTICLE_TYPE.get(id)) instanceof ParticleOptions po) {
            for (ShapePreset shape : cfg.shapes) {
               if (budget <= 0) {
                  return consumed;
               }

               long shapeAge = inst.shapeAge(age, shape);
               if (shapeAge < shape.durationTicks) {
                  double[] pts = DropFxSampler.points(shape);
                  double ax = Math.toRadians(shape.rotationX) + shape.rotSpeedX * shapeAge;
                  double ay = Math.toRadians(shape.rotation) + shape.rotSpeed * shapeAge;
                  double az = Math.toRadians(shape.rotationZ) + shape.rotSpeedZ * shapeAge;
                  double cx = Math.cos(ax);
                  double sx = Math.sin(ax);
                  double cy = Math.cos(ay);
                  double sy = Math.sin(ay);
                  double cz = Math.cos(az);
                  double sz = Math.sin(az);
                  int n = pts.length / 3;

                  for (int i = 0; i < n; i++) {
                     if (budget <= 0) {
                        return consumed;
                     }

                     double px = pts[i * 3];
                     double py = pts[i * 3 + 1];
                     double pz = pts[i * 3 + 2];
                     double y1 = py * cx - pz * sx;
                     double z1 = py * sx + pz * cx;
                     double x2 = px * cy - z1 * sy;
                     double z2 = px * sy + z1 * cy;
                     double x3 = x2 * cz - y1 * sz;
                     double y3 = x2 * sz + y1 * cz;
                     double x = center.x + shape.offsetX + x3;
                     double z = center.z + shape.offsetZ + z2;
                     double y = center.y + shape.offsetY + y3;
                     level.sendParticles(po, x, y, z, 1, 0.0, 0.0, 0.0, 0.0);
                     budget--;
                     consumed++;
                  }
               }
            }
         }
      }

      return consumed;
   }

   @SubscribeEvent
   public static void onServerStopped(ServerStoppedEvent event) {
      LEVEL_QUEUES.clear();
   }

   private static List<DropFxInstance> queueOf(ServerLevel level) {
      return LEVEL_QUEUES.computeIfAbsent(level, k -> new ArrayList<>(8));
   }
}
