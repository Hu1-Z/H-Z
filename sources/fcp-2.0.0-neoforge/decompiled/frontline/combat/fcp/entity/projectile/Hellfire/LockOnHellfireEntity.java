package frontline.combat.fcp.entity.projectile.Hellfire;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags.EntityTypes;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.ParticleTool;
import com.atsuishio.superbwarfare.tools.ProjectileTool;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.animal.Pig;
import net.minecraft.world.item.Item;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ClipContext.Block;
import net.minecraft.world.level.ClipContext.Fluid;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.phys.HitResult.Type;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;
import software.bernie.geckolib.animatable.GeoEntity;
import software.bernie.geckolib.animatable.instance.AnimatableInstanceCache;
import software.bernie.geckolib.animation.AnimationController;
import software.bernie.geckolib.animation.AnimationState;
import software.bernie.geckolib.animation.PlayState;
import software.bernie.geckolib.animation.RawAnimation;
import software.bernie.geckolib.animation.AnimatableManager.ControllerRegistrar;
import software.bernie.geckolib.util.GeckoLibUtil;

public class LockOnHellfireEntity extends MissileProjectile implements GeoEntity {
   private final AnimatableInstanceCache cache = GeckoLibUtil.createInstanceCache(this);
   private static final float MAX_TURN = 1.5F;
   private static final float TURN_RAMP = 0.15F;
   private static final double SEEKER_CONE = 20.0;
   private static final int HIDDEN_GRACE = 10;
   private int hiddenTicks;

   public LockOnHellfireEntity(EntityType<? extends LockOnHellfireEntity> type, Level level) {
      super(type, level);
      this.noCulling = true;
      this.setDamage(175.0F);
      this.setExplosionDamage(19.4F);
      this.setExplosionRadius(6.0F);
      this.setDistracted(false);
   }

   private boolean seekerLost(Vec3 aim) {
      Vec3 toTarget = this.position().vectorTo(aim);
      if (VectorTool.calculateAngle(this.getLookAngle(), toTarget) > 20.0) {
         return true;
      }

      boolean blocked = this.level().clip(new ClipContext(this.position(), aim, Block.COLLIDER, Fluid.NONE, this)).getType() != Type.MISS;
      this.hiddenTicks = blocked ? this.hiddenTicks + 1 : 0;
      return this.hiddenTicks > 10;
   }

   @NotNull
   protected Item getDefaultItem() {
      return (Item)ModItems.LARGE_ANTI_GROUND_MISSILE.get();
   }

   public void onHitEntity(@NotNull EntityHitResult result) {
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      if (entity != this.getOwner() && (this.getOwner() == null || entity != this.getOwner().getVehicle()) && !(entity instanceof LockOnHellfireEntity)) {
         if (this.level() instanceof ServerLevel) {
            DamageHandler.doDamage(entity, ModDamageTypes.causeProjectileHitDamage(this.level().registryAccess(), this, this.getOwner()), this.getDamage());
            if (entity instanceof LivingEntity) {
               entity.invulnerableTime = 0;
            }

            this.causeExplode(result.getLocation());
            this.discard();
         }
      }
   }

   private void explodeAndDiscard() {
      if (this.level() instanceof ServerLevel) {
         ProjectileTool.causeCustomExplode(
            this,
            ModDamageTypes.causeProjectileExplosionDamage(this.level().registryAccess(), this, this.getOwner()),
            this,
            this.getExplosionDamage(),
            this.getExplosionRadius()
         );
      }

      this.discard();
   }

   public void onHitBlock(@NotNull BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      if (this.level() instanceof ServerLevel) {
         BlockPos resultPos = blockHitResult.getBlockPos();
         float hardness = this.level().getBlockState(resultPos).getBlock().defaultDestroyTime();
         if (hardness != -1.0F && (Boolean)ExplosionConfig.EXPLOSION_DESTROY.get() && (Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get()) {
            this.level().destroyBlock(resultPos, true);
         }

         this.explodeAndDiscard();
      }
   }

   public void tick() {
      super.tick();
      this.largeTrail();
      Entity entity = EntityFindUtil.findEntity(this.level(), (String)this.entityData.get(TARGET_UUID));

      for (Entity e : SeekTool.seekLivingEntities(this, 32.0, 90.0)) {
         if (e.getType().is(EntityTypes.DECOY) && !this.isDistracted()) {
            this.entityData.set(TARGET_UUID, e.getStringUUID());
            this.setDistracted(true);
            break;
         }
      }

      Vec3 toVec = null;
      if (this.getGuideType() == 0) {
         if (!((String)this.entityData.get(TARGET_UUID)).equals("none") && entity != null && this.level() instanceof ServerLevel) {
            Vec3 aim = entity.getBoundingBox().getCenter();
            if (this.tickCount > 8 && this.seekerLost(aim)) {
               this.entityData.set(TARGET_UUID, "none");
            } else {
               if ((!entity.getPassengers().isEmpty() || entity instanceof VehicleEntity)
                  && entity.tickCount % (int)Math.max(0.04 * this.distanceTo(entity), 2.0) == 0) {
                  entity.level()
                     .playSound(
                        null,
                        entity.getOnPos(),
                        entity instanceof Pig ? SoundEvents.PIG_HURT : (SoundEvent)ModSounds.MISSILE_WARNING.get(),
                        SoundSource.PLAYERS,
                        2.0F,
                        1.0F
                     );
               }

               toVec = RangeTool.calculateFiringSolution(this.position(), aim, entity.getDeltaMovement(), this.getDeltaMovement().length(), 0.0);
            }
         }
      } else if (this.level() instanceof ServerLevel) {
         double dis = this.getTargetPos().vectorTo(this.position()).horizontalDistance();
         double height = dis > 30.0 ? 0.4 * (dis - 30.0) : 0.0;
         Vec3 targetPos = this.getTargetPos().add(0.0, height, 0.0);
         toVec = RangeTool.calculateFiringSolution(this.position(), targetPos, Vec3.ZERO, this.getDeltaMovement().length(), 0.0);
      }

      if (this.tickCount > 8) {
         this.setDeltaMovement(this.getDeltaMovement().scale(0.05).add(this.getLookAngle().scale(8.0)));
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.85, 0.85, 0.85));
         if (toVec != null) {
            this.turn(toVec, Mth.clamp((this.tickCount - 8) * 0.15F, 0.0F, 1.5F));
         }
      } else {
         this.setDeltaMovement(this.getDeltaMovement().add(0.0, -0.06, 0.0));
         this.setDeltaMovement(this.getDeltaMovement().multiply(0.99, 0.99, 0.99));
      }

      if (this.tickCount == 8) {
         this.level().playSound(null, BlockPos.containing(this.position()), (SoundEvent)ModSounds.MISSILE_START.get(), SoundSource.PLAYERS, 4.0F, 1.0F);
         if (!this.level().isClientSide() && this.level() instanceof ServerLevel serverLevel) {
            ParticleTool.sendParticle(serverLevel, ParticleTypes.CLOUD, this.xo, this.yo, this.zo, 15, 0.8, 0.8, 0.8, 0.01, true);
            ParticleTool.sendParticle(serverLevel, ParticleTypes.CAMPFIRE_COSY_SMOKE, this.xo, this.yo, this.zo, 10, 0.8, 0.8, 0.8, 0.01, true);
         }
      }
   }

   private PlayState movementPredicate(AnimationState<LockOnHellfireEntity> event) {
      return event.setAndContinue(RawAnimation.begin().thenLoop("animation.jvm.idle"));
   }

   protected double getDefaultGravity() {
      return this.tickCount < 8 ? 0.15 : super.getDefaultGravity();
   }

   public void registerControllers(ControllerRegistrar data) {
      data.add(new AnimationController(this, "movement", 0, this::movementPredicate));
   }

   public AnimatableInstanceCache getAnimatableInstanceCache() {
      return this.cache;
   }

   @NotNull
   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.ROCKET_FLY.get();
   }

   public float getVolume() {
      return 0.7F;
   }

   public float getMaxHealth() {
      return 70.0F;
   }
}
