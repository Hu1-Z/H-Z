package top.cnpcplus.mixin;

import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.network.syncher.SynchedEntityData.Builder;
import noppes.npcs.entity.EntityProjectile;
import noppes.npcs.entity.data.DataRanged;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import top.cnpcplus.ranged.ProjectileSpinAccess;
import top.cnpcplus.ranged.RangedSpinStore;

@Mixin(value = EntityProjectile.class, remap = false)
public class MixinEntityProjectileSpin implements ProjectileSpinAccess {
   @Unique
   private static final EntityDataAccessor<Float> cnpcplus$spinX = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.FLOAT);
   @Unique
   private static final EntityDataAccessor<Float> cnpcplus$spinY = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.FLOAT);
   @Unique
   private static final EntityDataAccessor<Float> cnpcplus$spinZ = SynchedEntityData.defineId(EntityProjectile.class, EntityDataSerializers.FLOAT);

   @Override
   public boolean cnpcplus$hasCustomSpin() {
      SynchedEntityData data = ((EntityProjectile)this).getEntityData();
      return (Float)data.get(cnpcplus$spinX) != 0.0F || (Float)data.get(cnpcplus$spinY) != 0.0F || (Float)data.get(cnpcplus$spinZ) != 0.0F;
   }

   @Inject(method = "defineSynchedData", at = @At("RETURN"), require = 1, remap = false)
   private void cnpcplus$defineSpinFactors(Builder builder, CallbackInfo ci) {
      builder.define(cnpcplus$spinX, 0.0F);
      builder.define(cnpcplus$spinY, 0.0F);
      builder.define(cnpcplus$spinZ, 0.0F);
   }

   @Inject(method = "getStatProperties", at = @At("RETURN"), require = 1, remap = false)
   private void cnpcplus$snapshotSpinFactors(DataRanged stats, CallbackInfo ci) {
      if (stats != null) {
         EntityProjectile projectile = (EntityProjectile)this;
         float x = RangedSpinStore.get(stats, 0);
         float y = RangedSpinStore.get(stats, 1);
         float z = RangedSpinStore.get(stats, 2);
         SynchedEntityData data = projectile.getEntityData();
         data.set(cnpcplus$spinX, x);
         data.set(cnpcplus$spinY, y);
         data.set(cnpcplus$spinZ, z);
      }
   }

   @Inject(method = "tick", at = @At("TAIL"), require = 1, remap = false)
   private void cnpcplus$advanceContinuousSpin(CallbackInfo ci) {
      EntityProjectile self = (EntityProjectile)this;
      SynchedEntityData data = self.getEntityData();
      float x = (Float)data.get(cnpcplus$spinX);
      float y = (Float)data.get(cnpcplus$spinY);
      float z = (Float)data.get(cnpcplus$spinZ);
      if (self.level().isClientSide && !self.isArrow() && self.isRotating()) {
         if (x != 0.0F || y != 0.0F || z != 0.0F) {
            float step = self.getSpeed();
            RangedSpinStore.advanceAngles(self, x * step, y * step, z * step);
         }
      }
   }
}
