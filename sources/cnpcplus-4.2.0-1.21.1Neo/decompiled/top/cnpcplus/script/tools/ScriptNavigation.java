package top.cnpcplus.script.tools;

import java.util.ArrayList;
import java.util.List;
import java.util.WeakHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.navigation.PathNavigation;
import net.minecraft.world.level.pathfinder.Node;
import net.minecraft.world.level.pathfinder.Path;
import noppes.npcs.api.entity.IEntity;

public final class ScriptNavigation {
   private final WeakHashMap<Mob, ScriptNavigation.Probe> probes = new WeakHashMap<>();

   public ScriptNavigation.Options options(int accuracy, int maxNodes) {
      if (accuracy >= 0 && accuracy <= 8 && maxNodes >= 1) {
         return new ScriptNavigation.Options(accuracy, maxNodes);
      } else {
         throw new IllegalArgumentException("Invalid accuracy or node limit");
      }
   }

   public OperationResult<ScriptNavigation.PathSnapshot> canReach(IEntity<?> entity, Position target) {
      return this.canReach(entity, target, this.options(1, 256));
   }

   public OperationResult<ScriptNavigation.PathSnapshot> canReach(IEntity<?> entity, Position target, ScriptNavigation.Options options) {
      int tick = ScriptWorld.server().getTickCount();
      if (entity.getMCEntity() instanceof Mob mob) {
         if (!(mob.level() instanceof ServerLevel level && !mob.isRemoved())) {
            return OperationResult.failure("NAVIGATION", "NAVIGATION_UNAVAILABLE");
         } else {
            if (!ScriptWorld.valid(target)) {
               return this.probe(mob, tick, "TARGET_INVALID");
            }

            BlockPos pos = ScriptWorld.block(target);
            if (level.isOutsideBuildHeight(pos)) {
               return this.probe(mob, tick, "TARGET_INVALID");
            }

            if (!ScriptWorld.loaded(level, pos)) {
               return this.probe(mob, tick, "TARGET_UNLOADED");
            }

            ScriptNavigation.Probe last = this.probes.get(mob);
            if (last != null && tick - last.tick < 10) {
               return OperationResult.failure("NAVIGATION", "RATE_LIMITED");
            }

            Path path = mob.getNavigation().createPath(pos, options.accuracy);
            if (path == null || !path.canReach()) {
               return this.probe(mob, tick, "NO_PATH");
            }

            if (path.getNodeCount() > options.maxNodes) {
               return this.probe(mob, tick, "PATH_TOO_LONG");
            }

            this.probes.put(mob, new ScriptNavigation.Probe(tick, null));
            return OperationResult.success(this.snapshot(path, "REACHABLE"));
         }
      } else {
         return OperationResult.failure("NAVIGATION", "ENTITY_NOT_MOB");
      }
   }

   private OperationResult<ScriptNavigation.PathSnapshot> probe(Mob mob, int tick, String reason) {
      this.probes.put(mob, new ScriptNavigation.Probe(tick, reason));
      return OperationResult.failure("NAVIGATION", reason);
   }

   public String getState(IEntity<?> entity) {
      ScriptWorld.server();
      if (entity.getMCEntity() instanceof Mob mob && !mob.isRemoved()) {
         PathNavigation navigation = mob.getNavigation();
         Path path = navigation.getPath();
         if (path == null) {
            return this.getFailureReason(entity) != null && "INTERRUPTED".equals(this.getFailureReason(entity)) ? "CANCELLED" : "IDLE";
         } else if (!navigation.isDone()) {
            return "FOLLOWING";
         } else {
            return path.canReach() && mob.blockPosition().distManhattan(path.getTarget()) <= 1 ? "REACHED" : "UNKNOWN";
         }
      } else {
         return "UNKNOWN";
      }
   }

   public ScriptNavigation.PathSnapshot getPath(IEntity<?> entity) {
      ScriptWorld.server();
      if (entity.getMCEntity() instanceof Mob mob) {
         Path path = mob.getNavigation().getPath();
         return path == null ? null : this.snapshot(path, this.getState(entity));
      } else {
         return null;
      }
   }

   public String getPathStatus(IEntity<?> entity) {
      return this.getState(entity);
   }

   public String getFailureReason(IEntity<?> entity) {
      ScriptWorld.server();
      if (entity.getMCEntity() instanceof Mob mob) {
         if (mob.isRemoved()) {
            return "NAVIGATION_UNAVAILABLE";
         }

         ScriptNavigation.Probe probe = this.probes.get(mob);
         return probe == null ? null : probe.outcome;
      } else {
         return "ENTITY_NOT_MOB";
      }
   }

   public boolean stop(IEntity<?> entity) {
      int tick = ScriptWorld.server().getTickCount();
      if (entity.getMCEntity() instanceof Mob mob && !mob.isRemoved()) {
         mob.getNavigation().stop();
         this.probes.put(mob, new ScriptNavigation.Probe(tick, "INTERRUPTED"));
         return true;
      } else {
         return false;
      }
   }

   private ScriptNavigation.PathSnapshot snapshot(Path path, String status) {
      ArrayList<Position> nodes = new ArrayList<>(path.getNodeCount());
      double length = 0.0;

      for (int i = 0; i < path.getNodeCount(); i++) {
         Node node = path.getNode(i);
         Position pos = new Position(node.x, node.y, node.z);
         if (!nodes.isEmpty()) {
            length += pos.distance(nodes.get(nodes.size() - 1));
         }

         nodes.add(pos);
      }

      BlockPos target = path.getTarget();
      return new ScriptNavigation.PathSnapshot(
         path.canReach(),
         nodes.size(),
         length,
         nodes.isEmpty() ? null : nodes.get(0),
         new Position(target.getX(), target.getY(), target.getZ()),
         List.copyOf(nodes),
         status,
         path.canReach() ? null : "NO_PATH"
      );
   }

   public record Options(int accuracy, int maxNodes) {
   }

   public record PathSnapshot(
      boolean isReachable,
      int nodeCount,
      double length,
      Position startPosition,
      Position targetPosition,
      List<Position> nodes,
      String status,
      String failureReason
   ) {
   }

   private record Probe(int tick, String outcome) {
   }
}
