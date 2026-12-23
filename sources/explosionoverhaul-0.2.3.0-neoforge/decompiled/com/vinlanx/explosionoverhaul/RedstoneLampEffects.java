package com.vinlanx.explosionoverhaul;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.Map.Entry;
import java.util.concurrent.ConcurrentHashMap;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class RedstoneLampEffects {
   private static final Map<UUID, List<RedstoneLampEffects.DelayedLampEffect>> perPlayerDelayedLampEffects = new ConcurrentHashMap<>();
   private static final int MIN_INITIAL_FLICKERS = 2;
   private static final int MAX_INITIAL_FLICKERS = 5;
   private static final int MIN_FLICKER_PHASE_TICKS = 1;
   private static final int MAX_FLICKER_PHASE_TICKS = 4;
   private static final int BASE_MIN_LONG_OFF_TICKS = 20;
   private static final int FINAL_FLICKER_COUNT = 4;
   private static final int LAMP_UPDATE_BATCH_SIZE_PER_EFFECT = 25;
   private static final int LAMP_UPDATE_BUDGET_PER_PLAYER_PER_TICK = 200;
   private static final int MAX_CONCURRENT_LAMP_GROUPS_PER_PLAYER = 250;

   public static void triggerLampFlicker(ServerLevel level, ServerPlayer player, float explosionPower, long initialDelayTicks, double distanceToExplosionOrigin) {
      if ((Boolean)Config.COMMON.enableLampFlicker.get()) {
         RandomSource random = level.getRandom();
         BlockPos playerPos = player.blockPosition();
         UUID playerId = player.getUUID();
         int lampEffectRadius = (Integer)Config.COMMON.lampFlickerSearchRadius.get();
         long currentMinLongOffTicks = 20L;
         long currentMaxLongOffTicks;
         if (distanceToExplosionOrigin < 500.0) {
            currentMaxLongOffTicks = 200L;
         } else if (distanceToExplosionOrigin < 1000.0) {
            currentMaxLongOffTicks = 100L;
         } else {
            currentMaxLongOffTicks = 60L;
         }

         if (currentMinLongOffTicks > currentMaxLongOffTicks) {
            currentMinLongOffTicks = Math.max(1L, currentMaxLongOffTicks / 2L);
         }

         if (currentMaxLongOffTicks <= 0L) {
            currentMaxLongOffTicks = 1L;
         }

         long sharedLongOffDuration;
         if (currentMaxLongOffTicks <= currentMinLongOffTicks) {
            sharedLongOffDuration = currentMinLongOffTicks;
         } else {
            sharedLongOffDuration = currentMinLongOffTicks + random.nextInt((int)(currentMaxLongOffTicks - currentMinLongOffTicks + 1L));
         }

         List<RedstoneLampEffects.PotentialLampGroup> potentialLampGroupsFoundThisExplosion = new ArrayList<>();
         List<BlockPos> allCandidates = BlockIndexManager.getNearby(level, playerPos, lampEffectRadius, BlockIndexManager.BlockType.LAMP);
         if (!allCandidates.isEmpty()) {
            List<BlockPos> litLampCandidates = new ArrayList<>();

            for (BlockPos pos : allCandidates) {
               if (level.isLoaded(pos)) {
                  BlockState state = level.getBlockState(pos);
                  if (state.is(Blocks.REDSTONE_LAMP) && (Boolean)state.getValue(BlockStateProperties.LIT)) {
                     litLampCandidates.add(pos);
                  }
               }
            }

            if (!litLampCandidates.isEmpty()) {
               Set<BlockPos> lampsAlreadyInAGroup = new HashSet<>();
               Set<BlockPos> candidateSet = new HashSet<>(litLampCandidates);

               for (BlockPos startPos : litLampCandidates) {
                  if (!lampsAlreadyInAGroup.contains(startPos) && level.isLoaded(startPos)) {
                     BlockState startState = level.getBlockState(startPos);
                     if (startState.is(Blocks.REDSTONE_LAMP)) {
                        List<BlockPos> currentLampGroupPositions = new ArrayList<>();
                        Queue<BlockPos> toProcess = new LinkedList<>();
                        toProcess.add(startPos);
                        lampsAlreadyInAGroup.add(startPos);

                        while (!toProcess.isEmpty()) {
                           BlockPos lampInQueue = toProcess.poll();
                           currentLampGroupPositions.add(lampInQueue);

                           for (Direction direction : Direction.values()) {
                              BlockPos neighborPos = lampInQueue.relative(direction, 1);
                              if (candidateSet.contains(neighborPos) && !lampsAlreadyInAGroup.contains(neighborPos) && level.isLoaded(neighborPos)) {
                                 BlockState neighborState = level.getBlockState(neighborPos);
                                 if (neighborState.is(Blocks.REDSTONE_LAMP) && (Boolean)neighborState.getValue(BlockStateProperties.LIT)) {
                                    lampsAlreadyInAGroup.add(neighborPos);
                                    toProcess.add(neighborPos);
                                 }
                              }
                           }
                        }

                        if (!currentLampGroupPositions.isEmpty()) {
                           double distanceSq = startPos.distSqr(playerPos);
                           long lampSpecificInitialDelay = initialDelayTicks + random.nextInt(10);
                           potentialLampGroupsFoundThisExplosion.add(
                              new RedstoneLampEffects.PotentialLampGroup(
                                 startPos, currentLampGroupPositions, true, sharedLongOffDuration, distanceSq, lampSpecificInitialDelay
                              )
                           );
                        }
                     }
                  }
               }

               if (!potentialLampGroupsFoundThisExplosion.isEmpty()) {
                  potentialLampGroupsFoundThisExplosion.sort(Comparator.comparingDouble(RedstoneLampEffects.PotentialLampGroup::distanceSqToPlayer));
                  List<RedstoneLampEffects.DelayedLampEffect> playerSpecificEffects = perPlayerDelayedLampEffects.computeIfAbsent(
                     playerId, k -> Collections.synchronizedList(new ArrayList<>())
                  );
                  synchronized (playerSpecificEffects) {
                     int currentEffectCountForPlayer = playerSpecificEffects.size();
                     int availableSlotsForThisPlayer = 250 - currentEffectCountForPlayer;
                     if (availableSlotsForThisPlayer > 0) {
                        int numToAdd = Math.min(potentialLampGroupsFoundThisExplosion.size(), availableSlotsForThisPlayer);

                        for (int i = 0; i < numToAdd; i++) {
                           RedstoneLampEffects.PotentialLampGroup chosenGroup = potentialLampGroupsFoundThisExplosion.get(i);
                           playerSpecificEffects.add(
                              new RedstoneLampEffects.DelayedLampEffect(
                                 level,
                                 chosenGroup.representativePos(),
                                 chosenGroup.groupPositions(),
                                 chosenGroup.initialDelay(),
                                 chosenGroup.originallyLit(),
                                 chosenGroup.predeterminedLongOffDuration(),
                                 random
                              )
                           );
                        }
                     }
                  }
               }
            }
         }
      }
   }

   public static void onServerTick() {
      for (Entry<UUID, List<RedstoneLampEffects.DelayedLampEffect>> entry : perPlayerDelayedLampEffects.entrySet()) {
         List<RedstoneLampEffects.DelayedLampEffect> playerEffects = entry.getValue();
         int[] playerBudget = new int[]{200};
         synchronized (playerEffects) {
            Iterator<RedstoneLampEffects.DelayedLampEffect> effectIterator = playerEffects.iterator();

            while (effectIterator.hasNext() && playerBudget[0] > 0) {
               RedstoneLampEffects.DelayedLampEffect effect = effectIterator.next();
               if (effect.tick(playerBudget)) {
                  effectIterator.remove();
               }
            }
         }

         if (playerEffects.isEmpty()) {
            perPlayerDelayedLampEffects.remove(entry.getKey(), playerEffects);
         }
      }
   }

   private static class DelayedLampEffect {
      public ServerLevel level;
      public BlockPos representativeLampPos;
      public List<BlockPos> groupLampPositions;
      public boolean originallyLit;
      private final RandomSource random;
      private RedstoneLampEffects.LampEffectStage currentStage;
      private long ticksUntilNextStageAction;
      private int flickersRemainingInCycle;
      private long actualLongOffDuration;
      private int lampUpdateProgressIndex = 0;
      private boolean currentPhaseTargetLitState;

      public DelayedLampEffect(
         ServerLevel level,
         BlockPos representativeLampPos,
         List<BlockPos> allGroupPositions,
         long initialDelayTicks,
         boolean lit,
         long predeterminedLongOffDuration,
         RandomSource randomSource
      ) {
         this.level = level;
         this.representativeLampPos = representativeLampPos;
         this.groupLampPositions = new ArrayList<>(allGroupPositions);
         this.originallyLit = lit;
         this.actualLongOffDuration = predeterminedLongOffDuration;
         this.random = randomSource;
         this.currentStage = RedstoneLampEffects.LampEffectStage.AWAITING_INITIAL_DELAY;
         this.ticksUntilNextStageAction = initialDelayTicks;
      }

      private void playFlickerSound() {
         if (!ModSounds.LAMP_FLICKER_SOUNDS.isEmpty() && !this.groupLampPositions.isEmpty()) {
            SoundEvent flickerSound = ModSounds.LAMP_FLICKER_SOUNDS.get(this.random.nextInt(ModSounds.LAMP_FLICKER_SOUNDS.size())).get();
            this.level.playSound(null, this.representativeLampPos, flickerSound, SoundSource.BLOCKS, 0.5F, 1.0F + (this.random.nextFloat() - 0.5F) * 0.3F);
         }
      }

      private int getRandomPhaseDuration(int minTicks, int maxTicks) {
         return minTicks >= maxTicks ? minTicks : this.random.nextInt(maxTicks - minTicks + 1) + minTicks;
      }

      private boolean processLampUpdateBatch(int[] budget) {
         if (this.groupLampPositions.isEmpty()) {
            this.lampUpdateProgressIndex = 0;
            return true;
         }

         for (int processedInThisEffectCall = 0;
            this.lampUpdateProgressIndex < this.groupLampPositions.size() && processedInThisEffectCall < 25 && budget[0] > 0;
            processedInThisEffectCall++
         ) {
            BlockPos posInGroup = this.groupLampPositions.get(this.lampUpdateProgressIndex);
            BlockState currentBlockState = this.level.getBlockState(posInGroup);
            if (currentBlockState.is(Blocks.REDSTONE_LAMP)) {
               boolean currentlyLit = (Boolean)currentBlockState.getValue(BlockStateProperties.LIT);
               if (currentlyLit != this.currentPhaseTargetLitState) {
                  this.level.setBlock(posInGroup, (BlockState)currentBlockState.setValue(BlockStateProperties.LIT, this.currentPhaseTargetLitState), 2);
                  budget[0]--;
               }
            }

            this.lampUpdateProgressIndex++;
         }

         if (this.lampUpdateProgressIndex >= this.groupLampPositions.size()) {
            this.lampUpdateProgressIndex = 0;
            return true;
         } else {
            return false;
         }
      }

      public boolean tick(int[] budget) {
         if (this.currentStage == RedstoneLampEffects.LampEffectStage.FINISHED) {
            return true;
         }

         this.ticksUntilNextStageAction--;
         if (this.ticksUntilNextStageAction <= 0L) {
            RedstoneLampEffects.LampEffectStage nextStageDecision = this.currentStage;
            boolean phaseUpdateCompleted = false;
            switch (this.currentStage) {
               case AWAITING_INITIAL_DELAY:
                  this.flickersRemainingInCycle = 2 + this.random.nextInt(4);
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.INITIAL_FLICKER_PREPARE_OFF;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case INITIAL_FLICKER_PREPARE_OFF:
                  this.currentPhaseTargetLitState = false;
                  this.lampUpdateProgressIndex = 0;
                  this.playFlickerSound();
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.INITIAL_FLICKER_UPDATING_TO_OFF;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case INITIAL_FLICKER_UPDATING_TO_OFF:
                  phaseUpdateCompleted = this.processLampUpdateBatch(budget);
                  if (phaseUpdateCompleted) {
                     nextStageDecision = RedstoneLampEffects.LampEffectStage.INITIAL_FLICKER_WAITING_OFF;
                     this.ticksUntilNextStageAction = this.getRandomPhaseDuration(1, 4);
                  } else {
                     this.ticksUntilNextStageAction = 1L;
                  }
                  break;
               case INITIAL_FLICKER_WAITING_OFF:
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.INITIAL_FLICKER_PREPARE_ON;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case INITIAL_FLICKER_PREPARE_ON:
                  this.currentPhaseTargetLitState = true;
                  this.lampUpdateProgressIndex = 0;
                  this.playFlickerSound();
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.INITIAL_FLICKER_UPDATING_TO_ON;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case INITIAL_FLICKER_UPDATING_TO_ON:
                  phaseUpdateCompleted = this.processLampUpdateBatch(budget);
                  if (phaseUpdateCompleted) {
                     this.flickersRemainingInCycle--;
                     if (this.flickersRemainingInCycle > 0) {
                        nextStageDecision = RedstoneLampEffects.LampEffectStage.INITIAL_FLICKER_WAITING_ON;
                        this.ticksUntilNextStageAction = this.getRandomPhaseDuration(1, 4);
                     } else {
                        nextStageDecision = RedstoneLampEffects.LampEffectStage.LONG_OFF_PREPARE;
                        this.ticksUntilNextStageAction = 1L;
                     }
                  } else {
                     this.ticksUntilNextStageAction = 1L;
                  }
                  break;
               case INITIAL_FLICKER_WAITING_ON:
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.INITIAL_FLICKER_PREPARE_OFF;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case LONG_OFF_PREPARE:
                  this.currentPhaseTargetLitState = false;
                  this.lampUpdateProgressIndex = 0;
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.LONG_OFF_UPDATING_TO_OFF;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case LONG_OFF_UPDATING_TO_OFF:
                  phaseUpdateCompleted = this.processLampUpdateBatch(budget);
                  if (phaseUpdateCompleted) {
                     nextStageDecision = RedstoneLampEffects.LampEffectStage.LONG_OFF_WAITING;
                     this.ticksUntilNextStageAction = this.actualLongOffDuration;
                  } else {
                     this.ticksUntilNextStageAction = 1L;
                  }
                  break;
               case LONG_OFF_WAITING:
                  this.flickersRemainingInCycle = 4;
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.FINAL_FLICKER_PREPARE_ON;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case FINAL_FLICKER_PREPARE_ON:
                  this.currentPhaseTargetLitState = true;
                  this.lampUpdateProgressIndex = 0;
                  this.playFlickerSound();
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.FINAL_FLICKER_UPDATING_TO_ON;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case FINAL_FLICKER_UPDATING_TO_ON:
                  phaseUpdateCompleted = this.processLampUpdateBatch(budget);
                  if (phaseUpdateCompleted) {
                     nextStageDecision = RedstoneLampEffects.LampEffectStage.FINAL_FLICKER_WAITING_ON;
                     this.ticksUntilNextStageAction = this.getRandomPhaseDuration(1, 4);
                  } else {
                     this.ticksUntilNextStageAction = 1L;
                  }
                  break;
               case FINAL_FLICKER_WAITING_ON:
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.FINAL_FLICKER_PREPARE_OFF;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case FINAL_FLICKER_PREPARE_OFF:
                  this.currentPhaseTargetLitState = false;
                  this.lampUpdateProgressIndex = 0;
                  this.playFlickerSound();
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.FINAL_FLICKER_UPDATING_TO_OFF;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case FINAL_FLICKER_UPDATING_TO_OFF:
                  phaseUpdateCompleted = this.processLampUpdateBatch(budget);
                  if (phaseUpdateCompleted) {
                     this.flickersRemainingInCycle--;
                     if (this.flickersRemainingInCycle > 0) {
                        nextStageDecision = RedstoneLampEffects.LampEffectStage.FINAL_FLICKER_WAITING_OFF;
                        this.ticksUntilNextStageAction = this.getRandomPhaseDuration(1, 4);
                     } else {
                        nextStageDecision = RedstoneLampEffects.LampEffectStage.RESTORING_PREPARE;
                        this.ticksUntilNextStageAction = 1L;
                     }
                  } else {
                     this.ticksUntilNextStageAction = 1L;
                  }
                  break;
               case FINAL_FLICKER_WAITING_OFF:
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.FINAL_FLICKER_PREPARE_ON;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case RESTORING_PREPARE:
                  this.currentPhaseTargetLitState = this.originallyLit;
                  this.lampUpdateProgressIndex = 0;
                  nextStageDecision = RedstoneLampEffects.LampEffectStage.RESTORING_UPDATING_TO_ORIGINAL;
                  this.ticksUntilNextStageAction = 1L;
                  break;
               case RESTORING_UPDATING_TO_ORIGINAL:
                  phaseUpdateCompleted = this.processLampUpdateBatch(budget);
                  if (phaseUpdateCompleted) {
                     nextStageDecision = RedstoneLampEffects.LampEffectStage.FINISHED;
                  } else {
                     this.ticksUntilNextStageAction = 1L;
                  }
               case FINISHED:
            }

            this.currentStage = nextStageDecision;
         }

         return this.currentStage == RedstoneLampEffects.LampEffectStage.FINISHED;
      }
   }

   private enum LampEffectStage {
      AWAITING_INITIAL_DELAY,
      INITIAL_FLICKER_PREPARE_OFF,
      INITIAL_FLICKER_UPDATING_TO_OFF,
      INITIAL_FLICKER_WAITING_OFF,
      INITIAL_FLICKER_PREPARE_ON,
      INITIAL_FLICKER_UPDATING_TO_ON,
      INITIAL_FLICKER_WAITING_ON,
      LONG_OFF_PREPARE,
      LONG_OFF_UPDATING_TO_OFF,
      LONG_OFF_WAITING,
      FINAL_FLICKER_PREPARE_ON,
      FINAL_FLICKER_UPDATING_TO_ON,
      FINAL_FLICKER_WAITING_ON,
      FINAL_FLICKER_PREPARE_OFF,
      FINAL_FLICKER_UPDATING_TO_OFF,
      FINAL_FLICKER_WAITING_OFF,
      RESTORING_PREPARE,
      RESTORING_UPDATING_TO_ORIGINAL,
      FINISHED;
   }

   private record PotentialLampGroup(
      BlockPos representativePos,
      List<BlockPos> groupPositions,
      boolean originallyLit,
      long predeterminedLongOffDuration,
      double distanceSqToPlayer,
      long initialDelay
   ) {
   }
}
