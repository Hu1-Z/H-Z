package top.npcpathfindinglegacy.tactics.group;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.Map.Entry;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.server.ServerStoppingEvent;
import noppes.npcs.entity.EntityNPCInterface;
import top.npcpathfindinglegacy.pathfinding.GroundSurface;
import top.npcpathfindinglegacy.tactics.ITacticsData;
import top.npcpathfindinglegacy.tactics.TacticType;
import top.npcpathfindinglegacy.tactics.TacticalContext;
import top.npcpathfindinglegacy.tactics.TacticalPositions;
import top.npcpathfindinglegacy.tactics.TacticsRuntime;
import top.npcpathfindinglegacy.tactics.TacticsState;
import top.npcpathfindinglegacy.tactics.WeaponRole;
import top.npcpathfindinglegacy.traffic.TrafficController;

public final class SquadService {
   private static final LinkedHashMap<SquadService.Key, SquadService.Squad> SQUADS = new LinkedHashMap<>();

   private SquadService() {
   }

   public static SquadService.Membership membership(EntityNPCInterface npc, int squad) {
      return membership(npc, squad, ((ITacticsData)npc.ais).npcpathfindinglegacy$getTactic() == TacticType.FORMATION.id());
   }

   public static SquadService.Membership membership(EntityNPCInterface npc, int squad, boolean formation) {
      ServerLevel level = (ServerLevel)npc.level();
      long time = level.getGameTime();
      UUID target = !formation && npc.getTarget() != null ? npc.getTarget().getUUID() : null;
      SquadService.Key requested = new SquadService.Key(level.dimension().location(), npc.getFaction().id, squad, target, formation, npc.getUUID());
      SQUADS.entrySet().removeIf(e -> time - e.getValue().created() > 60L);
      SquadService.Key found = SQUADS.entrySet()
         .stream()
         .filter(e -> e.getKey().matches(requested) && e.getValue().members().contains(npc.getUUID()))
         .map(Entry::getKey)
         .findFirst()
         .orElse(null);
      if (found == null) {
         found = SQUADS.entrySet()
            .stream()
            .filter(
               e -> e.getKey().matches(requested)
                  && e.getValue().members().size() < 32
                  && level.getEntity(e.getValue().leader()) instanceof EntityNPCInterface leader
                  && eligible(leader, requested)
                  && leader.distanceToSqr(npc) <= (formation ? 5184 : 1024)
            )
            .map(Entry::getKey)
            .findFirst()
            .orElse(null);
      }

      SquadService.Key key = found == null ? requested : found;
      SquadService.Squad cached = SQUADS.get(key);
      if (cached == null
         || !cached.members().contains(npc.getUUID())
         || time - cached.created() >= 20L
         || !(level.getEntity(cached.leader()) instanceof EntityNPCInterface leader && eligible(leader, key))) {
         EntityNPCInterface scanCenter = cached != null && level.getEntity(cached.leader()) instanceof EntityNPCInterface oldLeader && eligible(oldLeader, key)
            ? oldLeader
            : npc;
         List<EntityNPCInterface> members = level.getEntitiesOfClass(
            EntityNPCInterface.class,
            scanCenter.getBoundingBox().inflate(formation ? 72.0 : 32.0),
            other -> eligible(other, key)
               && SQUADS.entrySet()
                  .stream()
                  .noneMatch(e -> e.getKey().matches(key) && !e.getKey().equals(key) && e.getValue().members().contains(other.getUUID()))
         );
         if (!members.contains(npc)) {
            members.add(npc);
         }

         members.sort(Comparator.comparing(Entity::getUUID));
         if (members.size() > 32) {
            members = new ArrayList<>(members.subList(0, 32));
            if (!members.contains(npc)) {
               members.set(31, npc);
            }
         }

         double centerX = members.stream().mapToDouble(Entity::getX).average().orElse(npc.getX());
         double centerZ = members.stream().mapToDouble(Entity::getZ).average().orElse(npc.getZ());
         UUID previous = cached == null ? null : cached.leader();
         EntityNPCInterface elected = members.stream()
            .max(
               Comparator.comparingDouble(
                  other -> Formation.leaderScore(
                        other.getHealth() / Math.max(1.0F, other.getMaxHealth()),
                        WeaponRole.classify(other.inventory.getProjectile() != null, other.stats.ranged.getMeleeRange()),
                        Math.hypot(other.getX() - centerX, other.getZ() - centerZ),
                        other.hurtTime > 0
                     )
                     + (formation && other.ais.getMovingType() == 2 && other.ais.getMovingPath().size() > 1 ? 2 : 0)
                     + (other.getUUID().equals(previous) ? 0.8 : 0.0)
               )
            )
            .orElse(npc);
         Vec3 targetPosition = headingTarget(elected, cached);
         Vec3 approach = elected.position().subtract(targetPosition).multiply(1.0, 0.0, 1.0).normalize();
         if (approach.lengthSqr() < 0.01) {
            approach = elected.getLookAngle().multiply(-1.0, 0.0, -1.0).normalize();
         }

         if (approach.lengthSqr() < 0.01) {
            approach = new Vec3(0.0, 0.0, 1.0);
         }

         if (cached != null && cached.leader().equals(elected.getUUID()) && cached.targetPosition().distanceToSqr(targetPosition) < 9.0) {
            approach = cached.approach();
            targetPosition = cached.targetPosition();
         }

         Formation.Shape shape = formationShape(elected, members.size(), time, approach);
         long shapeChanged = time;
         if (cached != null && cached.leader().equals(elected.getUUID()) && shape != Formation.Shape.COLUMN && time - cached.shapeChanged() < 60L) {
            shape = cached.shape();
         }

         if (cached != null && cached.shape() == shape) {
            shapeChanged = cached.shapeChanged();
         }

         double spacing = Math.max(1.0, members.stream().mapToDouble(other -> other.getBbWidth() + TrafficController.comfort(other)).max().orElse(2.0));
         List<UUID> ids = members.stream().<UUID>map(Entity::getUUID).toList();
         if (formation) {
            if (cached != null
               && cached.leader().equals(elected.getUUID())
               && cached.shape() == shape
               && cached.members().size() == ids.size()
               && cached.members().containsAll(ids)) {
               ids = cached.members();
            } else {
               double[] x = members.stream().mapToDouble(Entity::getX).toArray();
               double[] z = members.stream().mapToDouble(Entity::getZ).toArray();
               int[] order = Formation.assign(x, z, members.indexOf(elected), shape, approach.x, approach.z, spacing);
               List<UUID> assigned = new ArrayList<>();

               for (int index : order) {
                  assigned.add(members.get(index).getUUID());
               }

               ids = List.copyOf(assigned);
            }
         }

         int flankSide = cached == null ? (npc.getRandom().nextBoolean() ? 1 : -1) : cached.flankSide();
         cached = new SquadService.Squad(ids, elected.getUUID(), shape, approach, targetPosition, spacing, flankSide, shapeChanged, time);
         if (SQUADS.size() >= 64) {
            SQUADS.remove(SQUADS.keySet().iterator().next());
         }

         SQUADS.put(key, cached);
      }

      int slot = cached.members().indexOf(npc.getUUID());
      if (slot < 0) {
         return new SquadService.Membership(
            1,
            0,
            npc.getUUID(),
            npc.getHealth() / Math.max(1.0F, npc.getMaxHealth()),
            true,
            cached.shape(),
            cached.approach(),
            cached.spacing(),
            cached.flankSide()
         );
      }

      if (!formation) {
         int leaderSlot = cached.members().indexOf(cached.leader());
         if (slot == leaderSlot) {
            slot = 0;
         } else if (slot < leaderSlot) {
            slot++;
         }
      }

      EntityNPCInterface leaderx = level.getEntity(cached.leader()) instanceof EntityNPCInterface entity ? entity : npc;
      return new SquadService.Membership(
         cached.members().size(),
         slot,
         cached.leader(),
         leaderx.getHealth() / Math.max(1.0F, leaderx.getMaxHealth()),
         leaderx == npc,
         cached.shape(),
         cached.approach(),
         cached.spacing(),
         cached.flankSide()
      );
   }

   private static boolean eligible(EntityNPCInterface npc, SquadService.Key key) {
      if (npc.isAlive()
         && !npc.isRemoved()
         && !npc.isInteracting()
         && !npc.isOnFire()
         && npc.ais.onAttack == 0
         && npc.ais.movementType == 0
         && npc.ais instanceof ITacticsData data
         && data.npcpathfindinglegacy$getSquad() == key.squad()
         && npc.getFaction().id == key.faction()) {
         TacticType selected = TacticType.byId(data.npcpathfindinglegacy$getTactic());
         boolean formation = selected == TacticType.FORMATION
            || selected == TacticType.AUTO && TacticsRuntime.state(npc) != null && TacticsRuntime.state(npc).active == TacticType.FORMATION;
         return key.formation()
            ? formation
            : selected.group() && selected != TacticType.FORMATION && npc.getTarget() != null && npc.getTarget().getUUID().equals(key.target());
      } else {
         return false;
      }
   }

   private static Vec3 headingTarget(EntityNPCInterface leader, SquadService.Squad previous) {
      if (leader.getTarget() != null && leader.getTarget().isAlive()) {
         return leader.getTarget().position();
      } else {
         BlockPos destination = leader.getNavigation().getTargetPos();
         if (destination != null && !leader.getNavigation().isDone()) {
            return GroundSurface.center(leader.level(), destination);
         } else if (leader.ais.getMovingType() == 2 && leader.ais.getMovingPath().size() > 1) {
            int[] point = leader.ais.getCurrentMovingPath();
            return new Vec3(point[0] + 0.5, point[1], point[2] + 0.5);
         } else {
            return leader.position()
               .add(
                  previous != null && previous.leader().equals(leader.getUUID())
                     ? previous.approach().scale(-8.0)
                     : leader.getLookAngle().multiply(1.0, 0.0, 1.0).scale(8.0)
               );
         }
      }
   }

   public static Vec3 position(EntityNPCInterface leader, SquadService.Membership membership) {
      double[] position = Formation.position(
         leader.getX(), leader.getZ(), membership.approach().x, membership.approach().z, membership.shape(), membership.slot(), membership.spacing()
      );
      return new Vec3(position[0], leader.getY(), position[1]);
   }

   public static boolean assembled(EntityNPCInterface leader, SquadService.Membership membership) {
      return assembled(leader, membership, 1.0);
   }

   public static boolean assembled(EntityNPCInterface leader, SquadService.Membership membership, double tolerance) {
      for (SquadService.Squad group : SQUADS.values()) {
         if (group.leader().equals(membership.leader()) && group.shape() == membership.shape()) {
            for (int slot = 1; slot < group.members().size(); slot++) {
               if (((ServerLevel)leader.level()).getEntity(group.members().get(slot)) instanceof EntityNPCInterface follower && follower.isAlive()) {
                  double[] expected = Formation.position(
                     leader.getX(), leader.getZ(), membership.approach().x, membership.approach().z, membership.shape(), slot, membership.spacing()
                  );
                  BlockPos resolved = TacticalPositions.resolve(follower, new Vec3(expected[0], leader.getY(), expected[1]), false);
                  if (follower.position().distanceToSqr(GroundSurface.center(follower.level(), resolved)) > tolerance * tolerance) {
                     return false;
                  }
               }
            }

            return true;
         }
      }

      return true;
   }

   public static boolean ambushTriggered(EntityNPCInterface npc, SquadService.Membership membership) {
      for (SquadService.Squad group : SQUADS.values()) {
         if (group.leader().equals(membership.leader())) {
            for (UUID id : group.members()) {
               if (((ServerLevel)npc.level()).getEntity(id) instanceof EntityNPCInterface member) {
                  TacticsState state = TacticsRuntime.state(member);
                  if (state != null && state.ambushTriggered && npc.getTarget().getUUID().equals(state.target)) {
                     return true;
                  }
               }
            }
         }
      }

      return false;
   }

   private static Formation.Shape formationShape(EntityNPCInterface leader, int members, long time, Vec3 away) {
      LivingEntity target = leader.getTarget();
      Vec3 side = new Vec3(-away.z, 0.0, away.x);
      BlockPos feet = leader.blockPosition();
      boolean narrow = !TacticalPositions.standable(leader, feet.offset((int)Math.round(side.x * 2.0), 0, (int)Math.round(side.z * 2.0)))
         || !TacticalPositions.standable(leader, feet.offset((int)Math.round(-side.x * 2.0), 0, (int)Math.round(-side.z * 2.0)));
      boolean rough = !TacticalPositions.standable(leader, feet.offset((int)Math.round(-away.x * 3.0), 0, (int)Math.round(-away.z * 3.0)));
      double health = leader.getHealth() / Math.max(1.0F, leader.getMaxHealth());
      return Formation.choose(
         new TacticalContext(
            WeaponRole.classify(leader.inventory.getProjectile() != null, leader.stats.ranged.getMeleeRange()),
            health,
            target == null ? 1.0 : target.getHealth() / Math.max(1.0F, target.getMaxHealth()),
            target == null ? 30.0 : leader.distanceTo(target),
            leader.stats.ranged.getRange(),
            leader.stats.ranged.getMeleeRange(),
            target != null && leader.getSensing().hasLineOfSight(target),
            leader.hurtTime > 0,
            false,
            members,
            0,
            time,
            leader.getId(),
            health,
            narrow,
            rough
         )
      );
   }

   @SubscribeEvent
   public static void stopped(ServerStoppingEvent event) {
      SQUADS.clear();
   }

   private record Key(ResourceLocation dimension, int faction, int squad, UUID target, boolean formation, UUID cohort) {
      boolean matches(SquadService.Key other) {
         return this.dimension.equals(other.dimension)
            && this.faction == other.faction
            && this.squad == other.squad
            && Objects.equals(this.target, other.target)
            && this.formation == other.formation;
      }
   }

   public record Membership(
      int members, int slot, UUID leader, double leaderHealth, boolean leaderUnit, Formation.Shape shape, Vec3 approach, double spacing, int flankSide
   ) {
   }

   private record Squad(
      List<UUID> members,
      UUID leader,
      Formation.Shape shape,
      Vec3 approach,
      Vec3 targetPosition,
      double spacing,
      int flankSide,
      long shapeChanged,
      long created
   ) {
   }
}
