package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.content.coupling.TrainUtils;
import com.railwayteam.railways.mixin_interfaces.IHandcarTrain;
import com.railwayteam.railways.mixin_interfaces.IOccupiedCouplers;
import com.railwayteam.railways.mixin_interfaces.IUpdateCount;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Navigation;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TrainRelocator;
import com.simibubi.create.content.trains.track.BezierTrackPointLocation;
import java.util.ArrayDeque;
import java.util.Deque;
import net.createmod.catnip.data.Pair;
import net.minecraft.core.BlockPos;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(TrainRelocator.class)
public class MixinTrainRelocator {
   @Unique
   private static final ThreadLocal<Deque<MixinTrainRelocator.TrainStateSnapshot>> railways$preRelocateState = ThreadLocal.withInitial(ArrayDeque::new);

   @WrapOperation(
      method = "relocate",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/entity/Train;findCollidingTrain(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/world/phys/Vec3;Lnet/minecraft/resources/ResourceKey;)Lnet/createmod/catnip/data/Pair;"
      )
   )
   private static Pair<Train, Vec3> railways$ignoreCrashedTrainCollisions(
      Train train, Level level, Vec3 start, Vec3 end, ResourceKey<Level> dimension, Operation<Pair<Train, Vec3>> original
   ) {
      Pair<Train, Vec3> collision = (Pair<Train, Vec3>)original.call(new Object[]{train, level, start, end, dimension});
      if (collision == null) {
         return null;
      } else {
         Train other = (Train)collision.getFirst();
         if (other == null) {
            return collision;
         } else {
            return !other.derailed && !other.invalid && other.graph != null ? collision : null;
         }
      }
   }

   @Inject(
      method = "relocate",
      at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/Train;collectInitiallyOccupiedSignalBlocks()V", shift = Shift.AFTER)
   )
   private static void tryToApproachStation(
      Train train,
      Level level,
      BlockPos pos,
      BezierTrackPointLocation bezier,
      boolean bezierDirection,
      Vec3 lookAngle,
      boolean simulate,
      CallbackInfoReturnable<Boolean> cir
   ) {
      if (!simulate && !level.isClientSide && !((IHandcarTrain)train).railways$isHandcar()) {
         TrainUtils.tryToParkNearby(train, 1.25);
      }
   }

   @Inject(method = "relocate", at = @At("HEAD"))
   private static void railways$prepareRelocate(
      Train train,
      Level level,
      BlockPos pos,
      BezierTrackPointLocation bezier,
      boolean bezierDirection,
      Vec3 lookAngle,
      boolean simulate,
      CallbackInfoReturnable<Boolean> cir
   ) {
      if (!simulate && !level.isClientSide) {
         Deque<MixinTrainRelocator.TrainStateSnapshot> stack = railways$preRelocateState.get();
         stack.push(new MixinTrainRelocator.TrainStateSnapshot(train.derailed, train.invalid));
         train.derailed = false;
         train.invalid = false;
      }
   }

   @Inject(method = "relocate", at = @At("RETURN"))
   private static void railways$finalizeRelocate(
      Train train,
      Level level,
      BlockPos pos,
      BezierTrackPointLocation bezier,
      boolean bezierDirection,
      Vec3 lookAngle,
      boolean simulate,
      CallbackInfoReturnable<Boolean> cir
   ) {
      if (!simulate && !level.isClientSide) {
         Deque<MixinTrainRelocator.TrainStateSnapshot> stack = railways$preRelocateState.get();
         MixinTrainRelocator.TrainStateSnapshot previous = stack.poll();
         if (stack.isEmpty()) {
            railways$preRelocateState.remove();
         }

         if (previous != null) {
            if (Boolean.TRUE.equals(cir.getReturnValue())) {
               train.derailed = false;
               train.invalid = false;
               train.speed = 0.0;
               train.navigation = new Navigation(train);
               train.updateSignalBlocks = true;
               ((IOccupiedCouplers)train).railways$getOccupiedCouplers().clear();
               railways$rebindCarriages(train);
            } else {
               train.derailed = previous.derailed();
               train.invalid = previous.invalid();
            }
         }
      }
   }

   @Unique
   private static void railways$rebindCarriages(Train train) {
      for (int index = 0; index < train.carriages.size(); index++) {
         Carriage carriage = (Carriage)train.carriages.get(index);
         if (carriage != null) {
            int finalIndex = index;
            carriage.forEachPresentEntity(cce -> {
               cce.carriageIndex = finalIndex;
               cce.trainId = train.id;
               ((AccessorCarriageContraptionEntity)cce).railways$setCarriage(carriage);
               ((AccessorCarriageContraptionEntity)cce).railways$bindCarriage();
               ((IUpdateCount)cce).railways$markUpdate();
            });
         }
      }
   }

   @Unique
   private record TrainStateSnapshot(boolean derailed, boolean invalid) {
   }
}
