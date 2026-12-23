package net.mehvahdjukaar.supplementaries.common.entities;

import it.unimi.dsi.fastutil.ints.IntOpenHashSet;
import it.unimi.dsi.fastutil.ints.IntSet;
import net.mehvahdjukaar.supplementaries.common.block.fire_behaviors.BallisticData;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.LivingEntity.Fallsounds;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public class CannonFlight {
   private final Player player;
   private final IntSet rammedEntities = new IntOpenHashSet();
   private int ticksLeft = 0;
   private Vec3 velocity = Vec3.ZERO;
   private Vec3 prevVelocity = Vec3.ZERO;
   private Vec3 lastPos = Vec3.ZERO;

   public CannonFlight(Player player) {
      this.player = player;
   }

   public boolean isFlying() {
      return this.ticksLeft > 0;
   }

   public void start(Vec3 launchVelocity, int maxTicks) {
      this.player.setDeltaMovement(launchVelocity);
      this.player.setDiscardFriction(true);
      this.player.fallDistance = 0.0F;
      this.ticksLeft = maxTicks;
      this.velocity = launchVelocity;
      this.prevVelocity = launchVelocity;
      this.lastPos = this.player.position();
      this.rammedEntities.clear();
   }

   public void stop() {
      this.ticksLeft = 0;
      this.player.setDiscardFriction(false);
   }

   public Vec3 getVelocity(float partialTick) {
      return this.prevVelocity.lerp(this.velocity, partialTick);
   }

   public void applyDrag() {
      this.player.setDeltaMovement(this.player.getDeltaMovement().scale(BallisticData.PLAYER.drag()));
   }

   public void tick() {
      Vec3 moved = this.trackVelocity();
      if (!this.player.level().isClientSide) {
         this.ramEntitiesInPath(moved);
      }

      boolean landed = this.player.onGround() || this.player.isInWater() || this.player.isPassenger();
      if (landed || --this.ticksLeft <= 0) {
         this.stop();
      }
   }

   private Vec3 trackVelocity() {
      Vec3 pos = this.player.position();
      Vec3 moved = pos.subtract(this.lastPos);
      this.lastPos = pos;
      this.prevVelocity = this.velocity;
      this.velocity = this.player.isLocalPlayer() ? moved : this.velocity.lerp(moved, 0.5);
      return moved;
   }

   private void ramEntitiesInPath(Vec3 moved) {
      double speed = moved.length();
      if (!(speed < 0.5)) {
         AABB sweptBox = this.player.getBoundingBox().expandTowards(moved.reverse()).inflate(0.2);

         for (LivingEntity target : this.player
            .level()
            .getEntitiesOfClass(
               LivingEntity.class, sweptBox, e -> e != this.player && e.isAlive() && !e.isSpectator() && !e.isPassengerOfSameVehicle(this.player)
            )) {
            if (this.rammedEntities.add(target.getId()) && target.hurt(this.player.damageSources().playerAttack(this.player), (float)(speed * 4.0))) {
               target.knockback(speed * 0.6, -moved.x, -moved.z);
            }
         }
      }
   }

   public void playLandingSound(float fallDistance) {
      if (!this.player.level().isClientSide) {
         Fallsounds sounds = this.player.getFallSounds();
         this.player
            .level()
            .playSound(
               null,
               this.player.getX(),
               this.player.getY(),
               this.player.getZ(),
               fallDistance > 4.0F ? sounds.big() : sounds.small(),
               this.player.getSoundSource(),
               1.0F,
               0.8F
            );
      }
   }
}
