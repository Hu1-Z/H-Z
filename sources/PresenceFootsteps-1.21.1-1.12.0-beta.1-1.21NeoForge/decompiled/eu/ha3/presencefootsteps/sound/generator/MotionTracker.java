package eu.ha3.presencefootsteps.sound.generator;

import eu.ha3.presencefootsteps.config.Variator;
import eu.ha3.presencefootsteps.sound.State;
import eu.ha3.presencefootsteps.util.PlayerUtil;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;

public class MotionTracker {
   private double lastX;
   private double lastY;
   private double lastZ;
   protected double motionX;
   protected double motionY;
   protected double motionZ;
   private final TerrestrialStepSoundGenerator generator;

   public MotionTracker(TerrestrialStepSoundGenerator generator) {
      this.generator = generator;
   }

   public double getMotionX() {
      return this.motionX;
   }

   public double getMotionY() {
      return this.motionY;
   }

   public double getMotionZ() {
      return this.motionZ;
   }

   public double getHorizontalSpeed() {
      return this.motionX * this.motionX + this.motionZ * this.motionZ;
   }

   public boolean isStationary() {
      return this.motionX == 0.0 && this.motionZ == 0.0;
   }

   public void simulateMotionData(LivingEntity ply) {
      if (PlayerUtil.isClientPlayer(ply)) {
         this.motionX = ply.getDeltaMovement().x;
         this.motionY = ply.getDeltaMovement().y;
         this.motionZ = ply.getDeltaMovement().z;
      } else {
         this.motionX = ply.getX() - this.lastX;
         this.lastX = ply.getX();
         this.motionY = ply.getY() - this.lastY;
         if (ply.onGround()) {
            this.motionY += 0.0784000015258789;
         }

         this.lastY = ply.getY();
         this.motionZ = ply.getZ() - this.lastZ;
         this.lastZ = ply.getZ();
      }

      if (ply instanceof RemotePlayer && ply.level().getGameTime() % 1L == 0L) {
         if (this.motionX == 0.0 && this.motionZ == 0.0) {
            ply.moveDist = (float)(ply.moveDist + Math.sqrt(Math.pow(this.motionX, 2.0) + Math.pow(this.motionZ, 2.0)) * 0.8);
         } else {
            ply.moveDist = (float)(ply.moveDist + Math.sqrt(Math.pow(this.motionX, 2.0) + Math.pow(this.motionY, 2.0) + Math.pow(this.motionZ, 2.0)) * 0.8);
         }

         if (ply.onGround()) {
            ply.fallDistance = 0.0F;
         } else if (this.motionY < 0.0) {
            ply.fallDistance = (float)(ply.fallDistance - this.motionY * 200.0);
         }
      }
   }

   public State pickState(LivingEntity ply, State walk, State run) {
      if (!(ply instanceof Player) || PlayerUtil.isClientPlayer(ply)) {
         return this.getHorizontalSpeed() > this.generator.engine.getIsolator().variator().SPEED_TO_RUN ? run : walk;
      } else {
         return ply.isSprinting() ? run : walk;
      }
   }

   public float getSpeedScalingRatio(LivingEntity entity) {
      Variator variator = this.generator.engine.getIsolator().variator();
      variator.RUNNING_RAMPUP_BEGIN = 0.011F;
      variator.RUNNING_RAMPUP_END = 0.022F;
      double relativeSpeed = this.getHorizontalSpeed() + this.getMotionY() * this.getMotionY() - variator.RUNNING_RAMPUP_BEGIN;
      double maxSpeed = variator.RUNNING_RAMPUP_END - variator.RUNNING_RAMPUP_BEGIN;
      return (float)Mth.clamp(relativeSpeed / maxSpeed, 0.0, 1.0);
   }
}
