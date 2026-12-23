package org.teacon.xkdeco.mixin.air_duct;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.MoverType;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.teacon.xkdeco.duck.XKDPlayer;
import org.teacon.xkdeco.util.CommonProxy;

@Mixin(Entity.class)
public abstract class EntityMixin {
   @Shadow
   private Level level;
   @Shadow
   public boolean noPhysics;
   @Shadow
   public boolean horizontalCollision;
   @Shadow
   public boolean minorHorizontalCollision;
   @Shadow
   private BlockPos blockPosition;

   @Shadow
   public abstract BlockState getInBlockState();

   @Shadow
   public abstract AABB getBoundingBox();

   @Shadow
   public abstract boolean hasPose(Pose var1);

   @Inject(method = "isInvisible", at = @At("HEAD"), cancellable = true)
   private void xkdeco$isInvisible(CallbackInfoReturnable<Boolean> cir) {
      if (this instanceof XKDPlayer player && player.xkdeco$isHidingInAirDuct()) {
         cir.setReturnValue(true);
      }
   }

   @Inject(method = "move", at = @At("TAIL"))
   private void xkdeco$move(MoverType pType, Vec3 pPos, CallbackInfo ci) {
      if (this instanceof XKDPlayer player) {
         CommonProxy.moveEntity(player, (Entity)this, pPos);
      }
   }
}
