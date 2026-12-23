package bincnpc.gun.common.combat;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CancellationException;
import java.util.concurrent.ExecutionException;
import java.util.concurrent.FutureTask;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.targeting.TargetingConditions;
import noppes.npcs.entity.EntityNPCInterface;

public final class LongRangeTargets {
   private static final Map<ServerLevel, LongRangeTargets.World> WORLDS = new HashMap<>();

   private LongRangeTargets() {
   }

   public static void clear() {
      WORLDS.clear();
   }

   public static final class Search {
      private FutureTask<CombatDecisions.SearchResult> pending;
      private CombatDecisions.SearchResult result;
      private TargetSearch.Snapshot submitted;
      private int cursor;
      private long nextAttempt;

      public LivingEntity find(EntityNPCInterface npc, Class<? extends LivingEntity> type, TargetingConditions conditions) {
         if (!CombatService.serverThread(npc)) {
            return null;
         }

         if (!CombatService.validNpc(npc)) {
            this.cancel();
            return null;
         }

         long now = npc.level().getGameTime();
         int range = npc.stats.aggroRange;
         String dimension = npc.level().dimension().location().toString();
         if (range == 0) {
            this.cancel();
            return null;
         }

         if (this.pending != null && !this.submitted.matches(npc.getUUID(), dimension, now, range, npc.getX(), npc.getY(), npc.getZ())) {
            this.cancel();
         }

         if (this.pending != null && this.pending.isDone()) {
            try {
               this.result = this.pending.get();
               this.cursor = 0;
            } catch (CancellationException | ExecutionException failed) {
               this.result = null;
            } catch (InterruptedException interrupted) {
               Thread.currentThread().interrupt();
               this.result = null;
            }

            this.pending = null;
            this.submitted = null;
         }

         if (this.result != null) {
            TargetSearch.Snapshot source = this.result.snapshot();
            if (!this.result.currentGeneration() || !source.matches(npc.getUUID(), dimension, now, range, npc.getX(), npc.getY(), npc.getZ())) {
               this.result = null;
            }
         }

         if (this.result != null) {
            ServerLevel level = (ServerLevel)npc.level();

            for (int checked = 0; this.cursor < this.result.targets().size() && checked < 16; checked++) {
               Entity entity = level.getEntity(this.result.targets().get(this.cursor++));
               if (type.isInstance(entity)
                  && entity instanceof LivingEntity living
                  && CombatService.validTarget(npc, living)
                  && npc.distanceToSqr(living) <= (double)range * range
                  && conditions.test(npc, living)) {
                  this.result = null;
                  this.nextAttempt = now + 10L;
                  return living;
               }
            }

            if (this.cursor >= this.result.targets().size()) {
               this.result = null;
               this.nextAttempt = now + 10L;
            }
         }

         if (this.pending == null && this.result == null && now >= this.nextAttempt) {
            ServerLevel level = (ServerLevel)npc.level();
            LongRangeTargets.World world = LongRangeTargets.WORLDS.get(level);
            if (world == null || now < world.tick() || now - world.tick() >= 10L) {
               List<TargetSearch.Candidate> entities = new ArrayList<>();

               for (Entity entity : level.getAllEntities()) {
                  if (entity instanceof LivingEntity living && living.isAlive() && !living.isSpectator()) {
                     if (entities.size() >= 65536) {
                        break;
                     }

                     entities.add(new TargetSearch.Candidate(living.getUUID(), living.getX(), living.getY(), living.getZ()));
                  }
               }

               world = new LongRangeTargets.World(now, List.copyOf(entities));
               LongRangeTargets.WORLDS.put(level, world);
            }

            this.submitted = new TargetSearch.Snapshot(npc.getUUID(), dimension, world.tick(), npc.getX(), npc.getY(), npc.getZ(), range, world.entities());
            this.pending = CombatDecisions.submitSearch(this.submitted);
            if (this.pending == null) {
               this.submitted = null;
            }

            this.nextAttempt = now + 10L;
         }

         return null;
      }

      public void cancel() {
         if (this.pending != null) {
            this.pending.cancel(false);
         }

         this.pending = null;
         this.submitted = null;
         this.result = null;
         this.cursor = 0;
         this.nextAttempt = 0L;
      }
   }

   private record World(long tick, List<TargetSearch.Candidate> entities) {
   }
}
