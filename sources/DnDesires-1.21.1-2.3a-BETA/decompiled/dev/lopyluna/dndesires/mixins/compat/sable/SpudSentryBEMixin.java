package dev.lopyluna.dndesires.mixins.compat.sable;

import com.simibubi.create.AllEntityTypes;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.api.equipment.potatoCannon.PotatoCannonProjectileType;
import com.simibubi.create.content.equipment.potatoCannon.PotatoProjectileEntity;
import com.simibubi.create.content.equipment.potatoCannon.PotatoCannonItem.Ammo;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.foundation.particle.AirParticleData;
import dev.lopyluna.dndesires.content.blocks.kinetics.spud_sentry.SentryItemHandler;
import dev.lopyluna.dndesires.content.blocks.kinetics.spud_sentry.SpudSentryBE;
import dev.lopyluna.dndesires.mixins.PotatoProjectileEntityAccessor;
import dev.ryanhcode.sable.Sable;
import dev.ryanhcode.sable.sublevel.SubLevel;
import net.createmod.catnip.animation.LerpedFloat;
import net.createmod.catnip.animation.LerpedFloat.Chaser;
import net.createmod.catnip.math.VecHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.particles.ItemParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(SpudSentryBE.class)
public abstract class SpudSentryBEMixin extends KineticBlockEntity {
   @Shadow
   public Vec3 centerPos;
   @Shadow
   public AABB aabbRadius;
   @Shadow
   public int abRadius;
   @Shadow
   public int radius;
   @Shadow
   public int timer;
   @Shadow
   public float xRot;
   @Shadow
   public Player owner;
   @Final
   @Shadow
   public LerpedFloat lerpX;
   @Shadow
   public SentryItemHandler inputInv;

   @Shadow
   public abstract ItemStack getProjectile(ItemStack var1);

   @Shadow
   @Nullable
   public abstract Ammo getAmmo(Level var1, ItemStack var2);

   @Shadow
   public abstract Vec3 getLookAngle();

   protected SpudSentryBEMixin(BlockEntityType<?> type, BlockPos pos, BlockState state) {
      super(type, pos, state);
   }

   @Unique
   @Nullable
   private SubLevel DnDesires$getSubLevel() {
      return this.level == null ? null : Sable.HELPER.getContaining(this);
   }

   @Inject(method = "getTargetPos", at = @At("HEAD"), cancellable = true)
   private void DnDesires$getTargetPos(LivingEntity entity, CallbackInfoReturnable<Vec3> cir) {
      SubLevel subLevel = this.DnDesires$getSubLevel();
      if (subLevel != null) {
         Vec3 targetPos = entity.getBoundingBox().getCenter().add(entity.getEyePosition()).scale(0.5);
         cir.setReturnValue(subLevel.logicalPose().transformPositionInverse(targetPos));
      }
   }

   @Inject(method = "updateRadius", at = @At("HEAD"), cancellable = true)
   private void DnDesires$updateRadius(CallbackInfo ci) {
      if (this.level != null) {
         SubLevel subLevel = this.DnDesires$getSubLevel();
         if (subLevel != null) {
            this.aabbRadius = AABB.ofSize(Sable.HELPER.projectOutOfSubLevel(this.level, this.centerPos), this.radius * 2, this.radius * 2, this.radius * 2);
            this.abRadius = this.radius;
            ci.cancel();
         }
      }
   }

   @Inject(method = "attack", at = @At("HEAD"), cancellable = true)
   private void DnDesires$attack(Level level, ItemStack inputStack, CallbackInfo ci) {
      SubLevel subLevel = this.DnDesires$getSubLevel();
      if (subLevel != null) {
         ItemStack projectileInput = this.getProjectile(inputStack);
         if (projectileInput.isEmpty()) {
            ci.cancel();
         } else {
            Ammo ammo = this.getAmmo(level, projectileInput);
            if (ammo != null && !ammo.stack().isEmpty()) {
               ItemStack ammoStack = ammo.stack();
               PotatoCannonProjectileType projectileType = ammo.type();
               this.timer = projectileType.reloadTicks() * 8;
               Vec3 lookVec = this.getLookAngle();
               Vec3 origin = this.centerPos;
               Vec3 barrelPosLocal = origin.add(lookVec.normalize().scale(1.5)).subtract(0.0, 0.125, 0.0);
               Vec3 correction = barrelPosLocal.subtract(origin);
               Vec3 motionLocal = lookVec.add(correction).normalize().scale(2.0).scale(projectileType.velocityMultiplier());
               Vec3 barrelPos = subLevel.logicalPose().transformPosition(barrelPosLocal);
               Vec3 motionWorld = subLevel.logicalPose().transformNormal(motionLocal);
               Vec3 motionC = motionWorld.normalize();
               float soundPitch = projectileType.soundPitch() + (level.getRandom().nextFloat() - 0.5F) / 4.0F;
               Vec3 m = VecHelper.offsetRandomly(motionC.scale(0.1F), level.random, 0.025F);
               level.addParticle(new ItemParticleOption(ParticleTypes.ITEM, ammoStack), barrelPos.x, barrelPos.y, barrelPos.z, m.x, m.y, m.z);
               Vec3 m2 = VecHelper.offsetRandomly(motionC.scale(2.0), level.random, 0.5F);
               level.addParticle(new AirParticleData(1.0F, 0.25F), barrelPos.x, barrelPos.y, barrelPos.z, m2.x, m2.y, m2.z);
               AllSoundEvents.FWOOMP.playAt(level, barrelPos, 1.0F, soundPitch, true);
               if (level.isClientSide) {
                  this.lerpX.chase(this.xRot - 11.25, 1.0, Chaser.EXP);
                  this.lerpX.tickChaser();
                  ci.cancel();
               } else {
                  boolean spray = projectileType.split() > 1;
                  Vec3 sprayBase = VecHelper.rotate(new Vec3(0.0, 0.1, 0.0), 360.0F * level.getRandom().nextFloat(), Axis.Z);
                  float sprayChange = 360.0F / projectileType.split();
                  ItemStack ammoStackCopy = ammoStack.copy();
                  Vec3 launchVelocity = Sable.HELPER.getVelocity(level, subLevel, barrelPosLocal);

                  for (int i = 0; i < projectileType.split(); i++) {
                     PotatoProjectileEntity projectile = (PotatoProjectileEntity)AllEntityTypes.POTATO_PROJECTILE.create(level);
                     if (projectile != null) {
                        projectile.setItem(ammoStackCopy);
                        Vec3 splitMotionLocal = motionLocal;
                        if (spray) {
                           float imperfection = 40.0F * (level.getRandom().nextFloat() - 0.5F);
                           Vec3 sprayOffset = VecHelper.rotate(sprayBase, i * sprayChange + imperfection, Axis.Z);
                           splitMotionLocal = splitMotionLocal.add(VecHelper.lookAt(sprayOffset, motionLocal));
                        }

                        if (i != 0) {
                           ((PotatoProjectileEntityAccessor)projectile).recoveryChance(0.0F);
                        }

                        projectile.setPos(barrelPos.x, barrelPos.y, barrelPos.z);
                        projectile.setDeltaMovement(subLevel.logicalPose().transformNormal(splitMotionLocal).add(launchVelocity));
                        projectile.setOwner(this.owner);
                        level.addFreshEntity(projectile);
                     }
                  }

                  this.inputInv.extractItem(0, 1, false);
                  ci.cancel();
               }
            } else {
               ci.cancel();
            }
         }
      }
   }
}
