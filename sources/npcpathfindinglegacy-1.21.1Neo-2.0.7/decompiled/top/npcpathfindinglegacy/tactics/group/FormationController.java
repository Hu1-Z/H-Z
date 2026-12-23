package top.npcpathfindinglegacy.tactics.group;

import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.Vec3;
import noppes.npcs.entity.EntityNPCInterface;
import top.npcpathfindinglegacy.pathfinding.GroundSurface;
import top.npcpathfindinglegacy.tactics.ITacticsData;
import top.npcpathfindinglegacy.tactics.TacticType;
import top.npcpathfindinglegacy.tactics.TacticalPositions;
import top.npcpathfindinglegacy.tactics.TacticsRuntime;
import top.npcpathfindinglegacy.tactics.TacticsState;
import top.npcpathfindinglegacy.tactics.flow.FlowFieldService;

public final class FormationController {
   private FormationController() {
   }

   public static void tick(EntityNPCInterface npc, ITacticsData data) {
      TacticsState state = TacticsRuntime.state(npc);
      if (state != null && npc.level() instanceof ServerLevel level) {
         state.active = TacticType.FORMATION;
         SquadService.Membership var16 = SquadService.membership(npc, data.npcpathfindinglegacy$getSquad(), true);
         boolean wasFollowing = state.activeMovement && state.leader != null && !state.leader.equals(npc.getUUID());
         if (!var16.leader().equals(state.leader)) {
            state.formationReady = false;
         }

         state.leader = var16.leader();
         state.allowAttack = true;
         state.concealing = false;
         state.nextDecision = level.getGameTime() + 6L;
         LivingEntity target = npc.getTarget();
         boolean combat = target != null && target.isAlive() && !target.isRemoved();
         state.target = combat ? target.getUUID() : null;
         if (var16.leaderUnit() && !combat) {
            state.activeMovement = false;
            state.destination = null;
            TacticalPositions.release(npc.getUUID());
            if (wasFollowing) {
               npc.getNavigation().stop();
            }

            if (!npc.getNavigation().isDone()) {
               npc.getNavigation().setSpeedModifier(SquadService.assembled(npc, var16, 2.5) ? 1.0 : 0.7);
            }
         } else {
            Vec3 desired;
            double speed;
            if (var16.leaderUnit()) {
               boolean assembled = SquadService.assembled(npc, var16, state.formationReady ? 2.5 : 1.0);
               state.formationReady = assembled;
               double range = npc.inventory.getProjectile() == null ? 1.0 : Math.max(1.0, npc.stats.ranged.getRange() * 0.6);
               desired = assembled ? target.position().add(var16.approach().scale(range)) : npc.position();
               speed = 0.85;
            } else {
               if (!(level.getEntity(var16.leader()) instanceof EntityNPCInterface leader)) {
                  return;
               }

               desired = SquadService.position(leader, var16);
               double error = npc.position().subtract(desired).horizontalDistance();
               speed = Math.min(1.6, Math.max(1.0, 1.05 + error * 0.06));
            }

            BlockPos destination = TacticalPositions.resolve(npc, desired, false);
            state.activeMovement = true;
            state.destination = destination;
            TacticalPositions.release(npc.getUUID());
            TacticalPositions.reserve(npc, destination);
            Entity flowLeader = level.getEntity(var16.leader());
            BlockPos flowAnchor = !var16.leaderUnit() && flowLeader instanceof EntityNPCInterface
               ? ((EntityNPCInterface)flowLeader).blockPosition()
               : destination;
            BlockPos waypoint = npc.position().distanceToSqr(GroundSurface.center(npc.level(), destination)) > 64.0
               ? FlowFieldService.waypoint(npc, destination, data.npcpathfindinglegacy$getSquad(), flowAnchor)
               : destination;
            if (!TacticalPositions.standable(npc, waypoint)) {
               waypoint = destination;
            }

            if (!waypoint.equals(destination)) {
               waypoint = TacticalPositions.resolve(npc, GroundSurface.center(npc.level(), waypoint), false);
               TacticalPositions.reserve(npc, waypoint);
            }

            TacticsRuntime.move(npc, waypoint, speed);
         }
      }
   }
}
