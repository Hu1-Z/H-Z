package top.npcpathfindinglegacy.tactics;

import java.util.LinkedHashMap;
import java.util.Map;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.pathfinder.Path;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import noppes.npcs.entity.EntityNPCInterface;
import top.npcpathfindinglegacy.NpcPathfindingConfig;
import top.npcpathfindinglegacy.pathfinding.GroundSurface;
import top.npcpathfindinglegacy.pathfinding.INpcPathfindingEntity;
import top.npcpathfindinglegacy.traffic.TrafficController;

public final class TacticalPositions {
   private static final Map<TacticalPositions.Key, TacticalPositions.Reservation> RESERVED = new LinkedHashMap<>();
   private static long rayTick = Long.MIN_VALUE;
   private static int rays;

   private TacticalPositions() {
   }

   public static BlockPos resolve(EntityNPCInterface npc, Vec3 desired, boolean cover) {
      if (cover) {
         return findCover(npc, TacticsRuntime.state(npc), 12);
      }

      ServerLevel level = (ServerLevel)npc.level();
      long time = level.getGameTime();
      RESERVED.entrySet().removeIf(e -> e.getValue().expires() <= time);
      BlockPos best = null;
      double score = Double.POSITIVE_INFINITY;

      for (int radius = 0; radius <= 3; radius++) {
         for (int dx = -radius; dx <= radius; dx++) {
            for (int dz = -radius; dz <= radius; dz++) {
               if (radius <= 0 || Math.max(Math.abs(dx), Math.abs(dz)) == radius) {
                  BlockPos column = BlockPos.containing(desired.x + dx, desired.y, desired.z + dz);

                  for (int dy : new int[]{0, 1, -1, 2, -2, 3, -3}) {
                     BlockPos pos = column.offset(0, dy, 0);
                     if (standable(npc, pos) && available(npc, pos)) {
                        double cost = pos.distSqr(BlockPos.containing(desired)) + npc.blockPosition().distSqr(pos) * 0.1;
                        if (!(cost >= score)) {
                           if (cost < score) {
                              score = cost;
                              best = pos;
                           }
                           break;
                        }
                     }
                  }
               }
            }
         }

         if (best != null) {
            break;
         }
      }

      return best == null ? npc.blockPosition() : best;
   }

   public static boolean hidden(EntityNPCInterface npc, BlockPos pos) {
      if (npc.getTarget() == null) {
         return false;
      }

      Vec3 from = npc.getTarget().getEyePosition();
      Vec3 center = GroundSurface.center(npc.level(), pos);
      Vec3 side = center.subtract(from).multiply(1.0, 0.0, 1.0).normalize();
      side = new Vec3(-side.z, 0.0, side.x).scale(npc.getBbWidth() * 0.45);
      return blocked(npc, from, center.add(0.0, npc.getEyeHeight(), 0.0))
         && blocked(npc, from, center.add(side).add(0.0, npc.getBbHeight() * 0.55, 0.0))
         && blocked(npc, from, center.subtract(side).add(0.0, npc.getBbHeight() * 0.55, 0.0));
   }

   private static boolean blocked(EntityNPCInterface npc, Vec3 from, Vec3 to) {
      return !lineLoaded(npc, from, to) ? false : npc.level().clip(new ClipContext(from, to, Block.COLLIDER, Fluid.NONE, npc)).getType() != Type.MISS;
   }

   private static boolean lineLoaded(EntityNPCInterface npc, Vec3 from, Vec3 to) {
      int steps = Math.max(1, (int)Math.ceil(from.distanceTo(to)));

      for (int i = 0; i <= steps; i++) {
         if (!npc.level().hasChunkAt(BlockPos.containing(from.lerp(to, (double)i / steps)))) {
            return false;
         }
      }

      return true;
   }

   private static boolean available(EntityNPCInterface npc, BlockPos pos) {
      for (Entry<TacticalPositions.Key, TacticalPositions.Reservation> entry : RESERVED.entrySet()) {
         TacticalPositions.Reservation other = entry.getValue();
         if (entry.getKey().dimension().equals(npc.level().dimension().location())
            && other.expires() > npc.level().getGameTime()
            && !other.owner().equals(npc.getUUID())
            && Math.abs(entry.getKey().position().getY() - pos.getY()) <= 1) {
            double distance = npc.getBbWidth() / 2.0F + other.radius() + (TrafficController.comfort(npc) + other.comfort()) / 2.0;
            int dx = entry.getKey().position().getX() - pos.getX();
            int dz = entry.getKey().position().getZ() - pos.getZ();
            if (dx * dx + dz * dz < distance * distance) {
               return false;
            }
         }
      }

      return true;
   }

   public static BlockPos findCover(EntityNPCInterface npc, TacticsState state, int radius) {
      if (state != null && npc.getTarget() != null) {
         long now = npc.level().getGameTime();
         if (state.coverDestination != null
            && standable(npc, state.coverDestination)
            && available(npc, state.coverDestination)
            && hidden(npc, state.coverDestination)) {
            return state.coverDestination;
         }

         state.coverDestination = null;
         if (now < state.nextCoverSearch) {
            return null;
         }

         state.nextCoverSearch = now + 10L;
         long tick = npc.level().getServer().getTickCount();
         if (rayTick != tick) {
            rayTick = tick;
            rays = 0;
         }

         int rings = Math.max(4, Math.min(12, radius / 2));
         int count = rings * 16;
         BlockPos origin = state.ambushOrigin == null ? npc.blockPosition() : state.ambushOrigin;
         BlockPos best = null;
         double score = Double.POSITIVE_INFINITY;

         for (int attempt = 0; attempt < 32 && rays + 3 <= 192; attempt++) {
            int candidate = Math.floorMod(state.coverCursor++, count);
            int distance = (candidate / 16 + 1) * 2;
            double angle = candidate % 16 * Math.PI / 8.0;
            BlockPos column = origin.offset((int)Math.round(Math.cos(angle) * distance), 0, (int)Math.round(Math.sin(angle) * distance));
            BlockPos pos = null;
            int[] cost = new int[]{0, 1, -1, 2, -2};
            int var21 = cost.length;
            int var22 = 0;

            while (true) {
               if (var22 < var21) {
                  int dy = cost[var22];
                  BlockPos feet = column.offset(0, dy, 0);
                  if (!standable(npc, feet) || !available(npc, feet)) {
                     var22++;
                     continue;
                  }

                  pos = feet;
               }

               if (pos != null) {
                  rays += 3;
                  if (hidden(npc, pos)) {
                     double costx = npc.blockPosition().distSqr(pos) + origin.distSqr(pos) * 0.2;
                     if (costx < score && reachable(npc, pos)) {
                        best = pos;
                        score = costx;
                     }
                  }
               }
               break;
            }
         }

         state.coverDestination = best;
         return best;
      } else {
         return null;
      }
   }

   private static boolean reachable(EntityNPCInterface npc, BlockPos pos) {
      if (npc.blockPosition().distSqr(pos) < 2.0) {
         return true;
      }

      PathNavigation navigation = npc instanceof INpcPathfindingEntity entity ? entity.npcpathfindinglegacy$getVanillaNavigation() : npc.getNavigation();
      if (navigation == null) {
         return false;
      }

      Path path = navigation.createPath(pos, 0);
      return path != null && path.canReach();
   }

   public static BlockPos peek(EntityNPCInterface npc, BlockPos cover) {
      LivingEntity target = npc.getTarget();
      if (target == null) {
         return null;
      }

      BlockPos best = null;
      double score = Double.POSITIVE_INFINITY;

      for (int distance = 1; distance <= 3; distance++) {
         for (int angle = 0; angle < 8; angle++) {
            double heading = angle * Math.PI / 4.0;
            BlockPos pos = cover.offset((int)Math.round(Math.cos(heading) * distance), 0, (int)Math.round(Math.sin(heading) * distance));
            if (standable(npc, pos) && available(npc, pos)) {
               Vec3 eyes = GroundSurface.center(npc.level(), pos).add(0.0, npc.getEyeHeight(), 0.0);
               if (!(eyes.distanceToSqr(target.getEyePosition()) > npc.stats.ranged.getRange() * npc.stats.ranged.getRange())
                  && lineLoaded(npc, eyes, target.getEyePosition())
                  && !blocked(npc, eyes, target.getEyePosition())) {
                  double cost = cover.distSqr(pos);
                  if (cost < score && reachable(npc, pos)) {
                     best = pos;
                     score = cost;
                  }
               }
            }
         }
      }

      return best;
   }

   public static void reserve(EntityNPCInterface npc, BlockPos destination) {
      if (RESERVED.size() >= 256) {
         RESERVED.remove(RESERVED.keySet().iterator().next());
      }

      RESERVED.put(
         new TacticalPositions.Key(npc.level().dimension().location(), destination),
         new TacticalPositions.Reservation(npc.getUUID(), npc.level().getGameTime() + 35L, npc.getBbWidth() / 2.0F, TrafficController.comfort(npc))
      );
   }

   public static boolean standable(EntityNPCInterface npc, BlockPos pos) {
      if (npc.level() instanceof ServerLevel level
         && pos.getY() > level.getMinBuildHeight()
         && !(pos.getY() + npc.getBbHeight() >= level.getMaxBuildHeight())
         && level.hasChunkAt(pos)) {
         BlockState support = level.getBlockState(pos.below());
         if (support.isFaceSturdy(level, pos.below(), Direction.UP)
            && support.getFluidState().isEmpty()
            && !NpcPathfindingConfig.isBlacklisted(support.getBlock())
            && !support.is(Blocks.MAGMA_BLOCK)
            && !support.is(Blocks.CACTUS)
            && !support.is(Blocks.CAMPFIRE)
            && !support.is(Blocks.SOUL_CAMPFIRE)) {
            double floor = GroundSurface.bodyY(level, pos);
            AABB body = new AABB(
               pos.getX() + 0.5 - npc.getBbWidth() / 2.0F,
               floor + 1.0E-5,
               pos.getZ() + 0.5 - npc.getBbWidth() / 2.0F,
               pos.getX() + 0.5 + npc.getBbWidth() / 2.0F,
               floor + npc.getBbHeight(),
               pos.getZ() + 0.5 + npc.getBbWidth() / 2.0F
            );

            for (int x = (int)Math.floor(body.minX); x <= (int)Math.floor(body.maxX); x++) {
               for (int z = (int)Math.floor(body.minZ); z <= (int)Math.floor(body.maxZ); z++) {
                  if (!level.hasChunkAt(new BlockPos(x, pos.getY(), z))) {
                     return false;
                  }
               }
            }

            return !level.getBlockCollisions(npc, body).iterator().hasNext() && level.getFluidState(pos).isEmpty();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static void release(UUID owner) {
      RESERVED.entrySet().removeIf(e -> e.getValue().owner().equals(owner));
   }

   @SubscribeEvent
   public static void stopped(ServerStoppingEvent event) {
      RESERVED.clear();
   }

   private record Key(ResourceLocation dimension, BlockPos position) {
   }

   private record Reservation(UUID owner, long expires, double radius, double comfort) {
   }
}
