package com.atsuishio.superbwarfare.mixins;

import com.atsuishio.superbwarfare.entity.mixin.OBBHitter;
import com.atsuishio.superbwarfare.entity.vehicle.base.VehicleEntity;
import com.atsuishio.superbwarfare.item.gun.GunItem;
import com.atsuishio.superbwarfare.item.gun.launcher.SuperStarShooterItem;
import com.atsuishio.superbwarfare.tools.OBB;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityDimensions;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.NotNull;
import org.joml.Math;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin implements OBBHitter {
   @Shadow
   private AABB bb;
   @Shadow
   private float eyeHeight;
   @Shadow
   private Vec3 position;
   @Unique
   public OBB.Part sbw$currentHitPart;

   @Shadow
   @Nullable
   public abstract Entity getVehicle();

   @Shadow
   public abstract Vec3 position();

   @Shadow
   public abstract EntityDimensions getDimensions(Pose var1);

   @Override
   public OBB.Part sbw$getCurrentHitPart() {
      return this.sbw$currentHitPart;
   }

   @Override
   public void sbw$setCurrentHitPart(OBB.@NotNull Part part) {
      this.sbw$currentHitPart = part;
   }

   @Inject(method = "turn(DD)V", at = @At("HEAD"), cancellable = true)
   public void turn(double pYRot, double pXRot, CallbackInfo ci) {
      Entity entity = (Entity)this;
      if (entity instanceof Player player && player.getMainHandItem().getItem() instanceof GunItem && player.getPose() == Pose.SWIMMING && !player.isSwimming()
         )
       {
         ci.cancel();
         float f = (float)pXRot * 0.15F;
         float f1 = (float)pYRot * 0.15F;
         player.setXRot(player.getXRot() + f);
         player.setYRot(player.getYRot() + f1);
         Vec3 forward = new Vec3(player.getLookAngle().x, 0.0, player.getLookAngle().z).normalize();
         if (player.level()
            .getBlockState(BlockPos.containing(player.getX() + 0.25 * forward.x, player.getY() - 0.1, player.getZ() + 0.25 * forward.z))
            .canOcclude()) {
            player.setXRot(Mth.clamp(player.getXRot(), -45.0F, 30.0F));
         } else {
            player.setXRot(Mth.clamp(player.getXRot(), -45.0F, 89.0F));
         }

         player.xRotO += f;
         player.yRotO += f1;
         player.xRotO = Mth.clamp(player.xRotO, -90.0F, 90.0F);
         float diffY = Math.clamp(-90.0F, 90.0F, Mth.wrapDegrees(player.getYHeadRot() - player.yBodyRot));
         player.setYBodyRot(player.yBodyRot + 0.5F * diffY);
         if (player.getVehicle() != null) {
            player.getVehicle().onPassengerTurned(player);
         }
      }

      if (entity instanceof Player player && player.getMainHandItem().getItem() instanceof SuperStarShooterItem) {
         ci.cancel();
         float f = (float)pXRot * 0.15F;
         float f1 = (float)pYRot * 0.15F;
         player.setXRot(player.getXRot() + f);
         player.setYRot(player.getYRot() + f1);
         player.setXRot(Mth.clamp(player.getXRot(), -90.0F, 90.0F));
         player.xRotO += f;
         player.yRotO += f1;
         player.xRotO = Mth.clamp(player.xRotO, -90.0F, 90.0F);
         if (player.getVehicle() != null) {
            player.getVehicle().onPassengerTurned(player);
         }

         float diffY = Math.clamp(-90.0F, 90.0F, Mth.wrapDegrees(player.getYHeadRot() - player.yBodyRot));
         player.setYBodyRot(player.yBodyRot + 0.5F * diffY);
      }
   }

   @Inject(method = "getBoundingBox()Lnet/minecraft/world/phys/AABB;", at = @At("RETURN"), cancellable = true)
   private void getBoundingBox(CallbackInfoReturnable<AABB> cir) {
      if (this.getVehicle() instanceof VehicleEntity vehicle) {
         cir.cancel();
         float s = vehicle.getPassengerRenderScale();
         double x = this.bb.getXsize() - this.bb.getXsize() * s;
         double y = this.bb.getYsize() - this.bb.getYsize() * s;
         double z = this.bb.getZsize() - this.bb.getZsize() * s;
         cir.setReturnValue(this.bb.deflate(x, y, z));
      }
   }

   @Inject(method = "getEyeY()D", at = @At("RETURN"), cancellable = true)
   private void getEyeY(CallbackInfoReturnable<Double> cir) {
      if (this.getVehicle() instanceof VehicleEntity vehicle) {
         cir.cancel();
         float s = vehicle.getPassengerRenderScale();
         cir.setReturnValue(this.position.y + (double)this.eyeHeight * s);
      }
   }

   @Inject(method = "getEyeHeight()F", at = @At("RETURN"), cancellable = true)
   private void getEyeHeight(CallbackInfoReturnable<Float> cir) {
      if (this.getVehicle() instanceof VehicleEntity vehicle) {
         cir.cancel();
         float s = vehicle.getPassengerRenderScale();
         cir.setReturnValue(this.eyeHeight * s);
      }
   }

   @Inject(method = "getEyeHeight(Lnet/minecraft/world/entity/Pose;)F", at = @At("RETURN"), cancellable = true)
   private void getEyeHeightDimensions(Pose pose, CallbackInfoReturnable<Float> cir) {
      if (this.getVehicle() instanceof VehicleEntity vehicle) {
         cir.cancel();
         float s = vehicle.getPassengerRenderScale();
         cir.setReturnValue(this.getDimensions(pose).height() * 0.85F * s);
      }
   }
}
