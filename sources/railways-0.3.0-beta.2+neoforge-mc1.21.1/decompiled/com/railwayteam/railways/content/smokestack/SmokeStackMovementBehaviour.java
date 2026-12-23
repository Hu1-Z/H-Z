package com.railwayteam.railways.content.smokestack;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.smokestack.block.SmokeStackBlock;
import com.railwayteam.railways.content.smokestack.particles.chimneypush.ChimneyPushParticle;
import com.railwayteam.railways.content.smokestack.particles.chimneypush.ChimneyPushParticleData;
import com.railwayteam.railways.mixin.client.AccessorLevelRenderer;
import com.simibubi.create.api.behaviour.movement.MovementBehaviour;
import com.simibubi.create.content.contraptions.TranslatingContraption;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ContraptionMatrices;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

public class SmokeStackMovementBehaviour implements MovementBehaviour {
   private final boolean renderAsNormalBlockEntity;
   private final boolean createsSmoke;
   private final boolean spawnExtraSmoke;

   public SmokeStackMovementBehaviour() {
      this(true);
   }

   public SmokeStackMovementBehaviour(boolean spawnExtraSmoke) {
      this(false, true, spawnExtraSmoke);
   }

   public SmokeStackMovementBehaviour(boolean renderAsNormalBlockEntity, boolean createsSmoke, boolean spawnExtraSmoke) {
      this.renderAsNormalBlockEntity = renderAsNormalBlockEntity;
      this.createsSmoke = createsSmoke;
      this.spawnExtraSmoke = spawnExtraSmoke;
   }

   public boolean isRenderAsNormalBlockEntity() {
      return this.renderAsNormalBlockEntity;
   }

   public void startMoving(MovementContext context) {
      super.startMoving(context);
      context.temporaryData = new SmokeStackMovementBehaviour.TemporaryData(context);
   }

   public void onSpeedChanged(MovementContext context, Vec3 oldMotion, Vec3 motion) {
      super.onSpeedChanged(context, oldMotion, motion);
      boolean isStopped = Mth.equal(motion.lengthSqr(), 0.0);
      if (context.temporaryData instanceof SmokeStackMovementBehaviour.TemporaryData temporaryData && isStopped != temporaryData.wasStopped) {
         if (!isStopped) {
            temporaryData.startMoving(context);
         }

         temporaryData.wasStopped = isStopped;
      }
   }

   @OnlyIn(Dist.CLIENT)
   public void renderInContraption(MovementContext context, VirtualRenderWorld renderWorld, ContraptionMatrices matrices, MultiBufferSource buffer) {
      if (context.temporaryData instanceof SmokeStackMovementBehaviour.TemporaryData temporaryData) {
         temporaryData.moveParticles(context);
      }
   }

   public void tick(MovementContext context) {
      if (context.world != null && context.world.isClientSide && context.position != null && (Boolean)context.state.getValue(SmokeStackBlock.ENABLED)) {
         SmokeStackMovementBehaviour.TemporaryData data;
         if (context.temporaryData instanceof SmokeStackMovementBehaviour.TemporaryData tempDat) {
            data = tempDat;
         } else {
            data = new SmokeStackMovementBehaviour.TemporaryData(context);
            context.temporaryData = data;
         }

         data.moveParticles(context);
         LerpedFloat chanceChaser = data.chanceChaser;
         LerpedFloat speedMultiplierChaser = data.speedMultiplierChaser;
         long movementTicks = data.getMovementTicks(context);
         float chanceModifierTarget = (Math.abs(context.getAnimationSpeed()) + 100.0F) / 800.0F;
         chanceModifierTarget *= chanceModifierTarget;
         if (context.contraption.getContraptionWorld().getBlockEntity(context.localPos) instanceof ISpeedNotifiable notifiable) {
            notifiable.notifySpeed(chanceModifierTarget);
         }

         if (this.createsSmoke) {
            chanceChaser.chase(chanceModifierTarget, chanceModifierTarget > chanceChaser.getChaseTarget() ? 0.1 : 0.01, Chaser.LINEAR);
            chanceChaser.tickChaser();
            float chanceModifier = chanceChaser.getValue() * (this.spawnExtraSmoke ? 1.0F : 0.5F);
            int maxModifier = 0;
            int minModifier = 0;
            if (chanceModifier > 2.0F) {
               maxModifier += (int)(chanceModifier + 0.5) - 1;
               if (chanceModifier > 3.0F) {
                  minModifier = (int)(chanceModifier + 0.5) - 2;
               } else {
                  minModifier = 1;
               }
            } else if (chanceModifier > 1.0F) {
               maxModifier++;
            }

            SmokeType smokeType = (SmokeType)CRConfigs.client().smokeType.get();
            if (smokeType == SmokeType.CARTOON) {
               maxModifier += 2;
            } else {
               minModifier += 5;
               maxModifier += 15;
            }

            RandomSource random = context.world.random;
            SmokeEmissionParams emissionParams = ((SmokeStackBlock)context.state.getBlock()).emissionParams;
            double speedModifierTarget = 5.0 * (0.5 + maxModifier);
            speedMultiplierChaser.chase(speedModifierTarget, 0.4, Chaser.LINEAR);
            speedMultiplierChaser.tickChaser();
            DyeColor color = null;
            boolean isSoul = false;
            if (context.blockEntityData != null) {
               if (context.blockEntityData.contains("color", 3)) {
                  int colorOrdinal = context.blockEntityData.getInt("color");
                  color = DyeColor.byId(colorOrdinal);
               }

               isSoul = context.blockEntityData.getBoolean("isSoul");
            }

            if (smokeType == SmokeType.CARTOON && color != DyeColor.WHITE) {
               if (movementTicks == 0L) {
                  ChimneyPushParticleData<?> particleType;
                  if (color != null) {
                     particleType = ChimneyPushParticleData.create(random.nextBoolean(), false, color);
                  } else {
                     particleType = ChimneyPushParticleData.create(random.nextBoolean(), false);
                  }

                  Vec3 pos = context.position.subtract(0.5, 0.0, 0.5).add(emissionParams.particleSpawnOffset());
                  data.addAndTrackParticle(particleType, true, pos.x, pos.y, pos.z, context.motion.x, context.motion.y, context.motion.z);
               } else if (movementTicks == 8L) {
                  for (int i = 0; i < 3; i++) {
                     emissionParams.makeParticles(
                        context.world,
                        context.position
                           .subtract(0.5, 0.0, 0.5)
                           .subtract((random.nextDouble() - 0.5) * 0.5, (random.nextDouble() - 0.5) * 0.5, (random.nextDouble() - 0.5) * 0.5),
                        random.nextBoolean(),
                        speedMultiplierChaser.getValue(),
                        true,
                        color,
                        true,
                        isSoul
                     );
                  }
               } else {
                  if (movementTicks < 15L) {
                     return;
                  }

                  movementTicks -= 15L;
               }
            }

            if ((smokeType != SmokeType.CARTOON || color != DyeColor.WHITE)
               && random.nextFloat() < emissionParams.particleSpawnChance() * chanceModifier * (Double)CRConfigs.client().smokePercentage.get()) {
               for (int i = 0;
                  i
                     < random.nextInt(emissionParams.maxParticles() + maxModifier - (emissionParams.minParticles() + minModifier))
                        + emissionParams.minParticles()
                        + minModifier;
                  i++
               ) {
                  boolean small = movementTicks < 50L;
                  if (!small) {
                     double smallChance = 0.33;
                     if (movementTicks < 100L) {
                        smallChance = Mth.lerp((float)(movementTicks - 50L) / 50.0F, 1.0, 0.33);
                     }

                     double speedFactor = 0.3 + 0.7 * Math.max(0.0F, Math.min(chanceModifier / 2.0F, 1.0F));
                     small = random.nextDouble() * speedFactor < smallChance;
                  }

                  emissionParams.makeParticles(
                     context.world,
                     context.position
                        .subtract(0.5, 0.0, 0.5)
                        .subtract((random.nextDouble() - 0.5) * 0.5, (random.nextDouble() - 0.5) * 0.5, (random.nextDouble() - 0.5) * 0.5),
                     random.nextBoolean(),
                     speedMultiplierChaser.getValue(),
                     true,
                     color,
                     small,
                     isSoul
                  );
               }
            }

            if (smokeType == SmokeType.CARTOON) {
               if (context.contraption instanceof CarriageContraption || context.contraption instanceof TranslatingContraption) {
                  if (chanceModifier >= 0.25 && (Boolean)CRConfigs.client().spawnFasterPuffs.get()) {
                     int littleSmokeInterval = (int)Mth.clamp(21.25 / chanceModifier, 15.0, 85.0);
                     long time = context.world.getGameTime() - data.nextSmallPuffOffset;
                     if (time % littleSmokeInterval >= 0L && time % littleSmokeInterval <= 2L) {
                        for (int i = 0;
                           i
                              < random.nextInt(emissionParams.maxParticles() + maxModifier - (emissionParams.minParticles() + minModifier))
                                 + emissionParams.minParticles()
                                 + minModifier;
                           i++
                        ) {
                           boolean small = true;
                           emissionParams.makeParticles(
                              context.world,
                              context.position
                                 .subtract(0.5, 0.0, 0.5)
                                 .subtract((random.nextDouble() - 0.5) * 0.5, (random.nextDouble() - 0.5) * 0.5, (random.nextDouble() - 0.5) * 0.5),
                              random.nextBoolean(),
                              -1.0,
                              true,
                              color,
                              small,
                              isSoul
                           );
                        }
                     }

                     if (time % littleSmokeInterval == 3L) {
                        data.nextSmallPuffOffset = random.nextIntBetweenInclusive(0, littleSmokeInterval / 2);
                     }
                  }

                  int steamInterval = (int)Mth.clamp(6.25 / chanceModifier, 13.0, 50.0);
                  if (((Boolean)CRConfigs.client().spawnSteam.get() || color == DyeColor.WHITE)
                     && context.world.getGameTime() % steamInterval >= 0L
                     && context.world.getGameTime() % steamInterval <= 3L) {
                     color = isSoul ? DyeColor.RED : DyeColor.WHITE;
                     if (data.getPushParticles().isEmpty()) {
                        ChimneyPushParticleData<?> particleType = ChimneyPushParticleData.create(false, false, color);
                        Vec3 pos = context.position.subtract(0.5, 0.0, 0.5).add(emissionParams.particleSpawnOffset());
                        data.addAndTrackParticle(particleType, true, pos.x, pos.y, pos.z, context.motion.x, context.motion.y, context.motion.z);
                     }

                     for (int i = 0;
                        i
                           < random.nextInt(emissionParams.maxParticles() + maxModifier - (emissionParams.minParticles() + minModifier))
                              + emissionParams.minParticles()
                              + minModifier;
                        i++
                     ) {
                        boolean small = movementTicks < 50L;
                        if (!small) {
                           double smallChance = 0.33;
                           if (movementTicks < 100L) {
                              smallChance = Mth.lerp((float)(movementTicks - 50L) / 50.0F, 1.0, 0.33);
                           }

                           double speedFactor = 0.3 + 0.7 * Math.max(0.0F, Math.min(chanceModifier / 2.0F, 1.0F));
                           small = random.nextDouble() * speedFactor < smallChance;
                        }

                        emissionParams.makeParticles(
                           context.world,
                           context.position
                              .subtract(0.5, 0.0, 0.5)
                              .subtract((random.nextDouble() - 0.5) * 0.5, (random.nextDouble() - 0.5) * 0.5, (random.nextDouble() - 0.5) * 0.5),
                           random.nextBoolean(),
                           speedMultiplierChaser.getValue(),
                           true,
                           color,
                           small,
                           false
                        );
                     }
                  }
               }
            }
         }
      }
   }

   private static class TemporaryData {
      @NotNull
      final LerpedFloat chanceChaser;
      @NotNull
      final LerpedFloat speedMultiplierChaser;
      long movementStartTick;
      boolean wasStopped = true;
      int nextSmallPuffOffset = 0;
      @OnlyIn(Dist.CLIENT)
      private List<ChimneyPushParticle> pushParticles;

      public TemporaryData(MovementContext context) {
         this.chanceChaser = LerpedFloat.linear();
         this.speedMultiplierChaser = LerpedFloat.linear();
         this.movementStartTick = 0L;
         this.startMoving(context);
      }

      public void startMoving(MovementContext context) {
         this.movementStartTick = context.world.getGameTime();
      }

      public long getMovementTicks(MovementContext context) {
         return context.world.getGameTime() - this.movementStartTick;
      }

      @OnlyIn(Dist.CLIENT)
      void moveParticles(MovementContext context) {
         if (this.pushParticles != null) {
            SmokeEmissionParams emissionParams = ((SmokeStackBlock)context.state.getBlock()).emissionParams;
            Vec3 pos = context.position.subtract(0.5, 0.0, 0.5).add(emissionParams.particleSpawnOffset());
            Iterator<ChimneyPushParticle> iterator = this.pushParticles.iterator();

            while (iterator.hasNext()) {
               ChimneyPushParticle particle = iterator.next();
               particle.setPos(pos.x, pos.y, pos.z);
               particle.setOldPos();
               if (!particle.isAlive()) {
                  iterator.remove();
               }
            }
         }
      }

      @OnlyIn(Dist.CLIENT)
      List<ChimneyPushParticle> getPushParticles() {
         return this.pushParticles == null ? Collections.emptyList() : this.pushParticles;
      }

      @OnlyIn(Dist.CLIENT)
      void addAndTrackParticle(
         ChimneyPushParticleData<?> particleType, boolean force, double x, double y, double z, double xSpeed, double ySpeed, double zSpeed
      ) {
         if (this.pushParticles == null) {
            this.pushParticles = new ArrayList<>();
         }

         if (((AccessorLevelRenderer)Minecraft.getInstance().levelRenderer).callAddParticleInternal(particleType, force, true, x, y, z, xSpeed, ySpeed, zSpeed) instanceof ChimneyPushParticle chimneyPushParticle
            )
          {
            this.pushParticles.add(chimneyPushParticle);
         }
      }
   }
}
