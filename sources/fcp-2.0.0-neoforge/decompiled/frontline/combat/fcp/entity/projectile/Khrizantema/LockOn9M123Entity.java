package frontline.combat.fcp.entity.projectile.Khrizantema;

import com.atsuishio.superbwarfare.config.server.ExplosionConfig;
import com.atsuishio.superbwarfare.entity.projectile.MissileProjectile;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.init.ModDamageTypes;
import com.atsuishio.superbwarfare.init.ModItems;
import com.atsuishio.superbwarfare.init.ModSounds;
import com.atsuishio.superbwarfare.init.ModTags.EntityTypes;
import com.atsuishio.superbwarfare.tools.DamageHandler;
import com.atsuishio.superbwarfare.tools.EntityFindUtil;
import com.atsuishio.superbwarfare.tools.ProjectileTool;
import com.atsuishio.superbwarfare.tools.RangeTool;
import com.atsuishio.superbwarfare.tools.SeekTool;
import com.atsuishio.superbwarfare.tools.VectorTool;
import net.minecraft.core.BlockPos;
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

public class LockOn9M123Entity extends MissileProjectile {
   private static final float MAX_TURN = 1.0F;
   private static final float TURN_RAMP = 0.1F;
   private static final double SEEKER_CONE = 20.0;
   private static final int HIDDEN_GRACE = 10;
   private int hiddenTicks;

   public LockOn9M123Entity(EntityType<? extends LockOn9M123Entity> type, Level level) {
      super(type, level);
      this.noCulling = true;
      this.setDamage(175.0F);
      this.setExplosionDamage(17.0F);
      this.setExplosionRadius(5.0F);
      this.setDistracted(false);
   }

   @NotNull
   protected Item getDefaultItem() {
      return (Item)ModItems.MEDIUM_ANTI_GROUND_MISSILE.get();
   }

   public void tick() {
      super.tick();
      this.mediumTrail();
      Entity target = EntityFindUtil.findEntity(this.level(), (String)this.entityData.get(TARGET_UUID));

      for (Entity e : SeekTool.seekLivingEntities(this, 32.0, 90.0)) {
         if (e.getType().is(EntityTypes.DECOY) && !this.isDistracted()) {
            this.entityData.set(TARGET_UUID, e.getStringUUID());
            this.setDistracted(true);
            break;
         }
      }

      this.setDeltaMovement(this.getDeltaMovement().scale(0.5).add(this.getLookAngle().scale(2.0)));
      Vec3 toVec = null;
      if (this.level() instanceof ServerLevel) {
         if (this.getGuideType() == 0) {
            if (!((String)this.entityData.get(TARGET_UUID)).equals("none") && target != null) {
               Vec3 aim = target.getBoundingBox().getCenter();
               if (this.seekerLost(aim)) {
                  this.entityData.set(TARGET_UUID, "none");
               } else {
                  if ((!target.getPassengers().isEmpty() || target instanceof VehicleEntity)
                     && target.tickCount % (int)Math.max(0.04 * this.distanceTo(target), 2.0) == 0) {
                     target.level()
                        .playSound(
                           null,
                           target.getOnPos(),
                           target instanceof Pig ? SoundEvents.PIG_HURT : (SoundEvent)ModSounds.MISSILE_WARNING.get(),
                           SoundSource.PLAYERS,
                           2.0F,
                           1.0F
                        );
                  }

                  toVec = RangeTool.calculateFiringSolution(this.position(), aim, target.getDeltaMovement(), this.getDeltaMovement().length(), 0.0);
               }
            }
         } else {
            toVec = RangeTool.calculateFiringSolution(this.position(), this.getTargetPos(), Vec3.ZERO, this.getDeltaMovement().length(), 0.0);
         }
      }

      if (toVec != null && this.tickCount > 0) {
         this.turn(toVec, Mth.clamp(this.tickCount * 0.1F, 0.0F, 1.0F));
      }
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

   public void onHitEntity(@NotNull EntityHitResult result) {
      super.onHitEntity(result);
      Entity entity = result.getEntity();
      if (entity != this.getOwner() && (this.getOwner() == null || entity != this.getOwner().getVehicle()) && !(entity instanceof LockOn9M123Entity)) {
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

   public void onHitBlock(@NotNull BlockHitResult blockHitResult) {
      super.onHitBlock(blockHitResult);
      if (this.level() instanceof ServerLevel) {
         BlockPos resultPos = blockHitResult.getBlockPos();
         float hardness = this.level().getBlockState(resultPos).getBlock().defaultDestroyTime();
         if (hardness != -1.0F && (Boolean)ExplosionConfig.EXPLOSION_DESTROY.get() && (Boolean)ExplosionConfig.EXTRA_EXPLOSION_EFFECT.get()) {
            this.level().destroyBlock(resultPos, true);
         }

         ProjectileTool.causeCustomExplode(
            this,
            ModDamageTypes.causeProjectileExplosionDamage(this.level().registryAccess(), this, this.getOwner()),
            this,
            this.getExplosionDamage(),
            this.getExplosionRadius()
         );
         this.discard();
      }
   }

   @NotNull
   public SoundEvent getSound() {
      return (SoundEvent)ModSounds.ROCKET_FLY.get();
   }

   public float getVolume() {
      return 0.4F;
   }

   public float getMaxHealth() {
      return 20.0F;
   }
}
