package com.railwayteam.railways.neoforge.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.shadow_realm.ShadowRealm;
import com.simibubi.create.content.trains.entity.TrainRelocationPacket;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import java.util.UUID;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = TrainRelocationPacket.class, priority = 500)
public class TrainRelocationPacketMixin {
   @Shadow
   @Final
   UUID trainId;
   @Shadow
   @Final
   BlockPos pos;
   @Shadow
   @Final
   BezierTrackPointLocation hoveredBezier;
   @Shadow
   @Final
   boolean direction;
   @Shadow
   @Final
   Vec3 lookAngle;

   @WrapOperation(
      method = "handle",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;canInteractWithBlock(Lnet/minecraft/core/BlockPos;D)Z", ordinal = 0)
   )
   private boolean unrestrictRange_Block(ServerPlayer sender, BlockPos pos, double distance, Operation<Boolean> original) {
      return sender.isCreative() && CRConfigs.server().unlimitedCreativeRelocation.get() ? true : (Boolean)original.call(new Object[]{sender, pos, distance});
   }

   @WrapOperation(
      method = "handle",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/server/level/ServerPlayer;canInteractWithEntity(Lnet/minecraft/world/entity/Entity;D)Z", ordinal = 0)
   )
   private boolean unrestrictRange_Entity(ServerPlayer sender, Entity entity, double distance, Operation<Boolean> original) {
      return sender.isCreative() && CRConfigs.server().unlimitedCreativeRelocation.get()
         ? true
         : (Boolean)original.call(new Object[]{sender, entity, distance});
   }

   @Inject(method = "handle", at = @At("HEAD"), cancellable = true)
   private void relocateShadowTrain(ServerPlayer sender, CallbackInfo ci) {
      ShadowRealm.RestorationTarget target = new ShadowRealm.RestorationTarget(sender.level(), this.pos, this.hoveredBezier, this.direction, this.lookAngle);
      ShadowRealm.handleTrainRelocationPacket(sender, this.trainId, target, ci);
   }
}
