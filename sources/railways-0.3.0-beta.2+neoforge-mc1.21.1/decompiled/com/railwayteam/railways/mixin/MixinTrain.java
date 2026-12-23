package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.sugar.Local;
import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.content.buffer.TrackBuffer;
import com.railwayteam.railways.content.coupling.TrainUtils;
import com.railwayteam.railways.content.coupling.coupler.TrackCoupler;
import com.railwayteam.railways.content.fuel.LiquidFuelTrainHandler;
import com.railwayteam.railways.mixin_interfaces.IBufferBlockedTrain;
import com.railwayteam.railways.mixin_interfaces.ICrashAdvancement;
import com.railwayteam.railways.mixin_interfaces.IFuelInventory;
import com.railwayteam.railways.mixin_interfaces.IHandcarTrain;
import com.railwayteam.railways.mixin_interfaces.IIndexedSchedule;
import com.railwayteam.railways.mixin_interfaces.IOccupiedCouplers;
import com.railwayteam.railways.mixin_interfaces.IShadowTrain;
import com.railwayteam.railways.mixin_interfaces.IStrictSignalTrain;
import com.railwayteam.railways.mixin_interfaces.IWaypointableNavigation;
import com.railwayteam.railways.registry.CRBlocks;
import com.railwayteam.railways.registry.CREdgePointTypes;
import com.simibubi.create.Create;
import com.simibubi.create.api.contraption.storage.fluid.MountedFluidStorageWrapper;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.Navigation;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TravellingPoint.IEdgePointListener;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.graph.TrackGraph;
import com.simibubi.create.content.trains.graph.TrackNode;
import com.simibubi.create.content.trains.signal.SignalBoundary;
import com.simibubi.create.content.trains.signal.SignalEdgeGroup;
import com.simibubi.create.content.trains.signal.TrackEdgePoint;
import com.simibubi.create.content.trains.station.GlobalStation;
import com.simibubi.create.foundation.advancement.AllAdvancements;
import com.simibubi.create.infrastructure.config.AllConfigs;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import net.createmod.catnip.data.Couple;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.nbt.NBTHelper;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.Mth;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.apache.commons.lang3.mutable.MutableObject;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Train.class, remap = false)
public abstract class MixinTrain
   implements IOccupiedCouplers,
   IIndexedSchedule,
   IHandcarTrain,
   IStrictSignalTrain,
   IBufferBlockedTrain,
   ICrashAdvancement,
   IShadowTrain {
   @Shadow
   public TrackGraph graph;
   @Shadow
   public Navigation navigation;
   @Shadow
   public List<Carriage> carriages;
   @Shadow
   public boolean invalid;
   @Shadow
   public double speed;
   @Shadow
   public int fuelTicks;
   @Shadow
   public Player backwardsDriver;
   @Unique
   public Set<UUID> railways$occupiedCouplers;
   @Unique
   protected int railways$index = 0;
   @Unique
   protected boolean railways$isHandcar = false;
   @Unique
   protected boolean railways$isStrictSignalTrain = false;
   @Unique
   protected int railways$controlBlockedTicks = -1;
   @Unique
   protected int railways$controlBlockedSign = 0;
   @Unique
   @Nullable
   protected ResourceLocation railways$shadowKey = null;

   @Shadow
   public abstract void arriveAt(GlobalStation var1);

   @Override
   public boolean railways$isControlBlocked() {
      return this.railways$controlBlockedTicks > 0;
   }

   @Override
   public void railways$setControlBlocked(boolean controlBlocked, boolean forceBackwards) {
      this.railways$controlBlockedTicks = controlBlocked ? 3 : -1;
      this.railways$controlBlockedSign = forceBackwards ? -1 : Mth.sign(this.speed);
   }

   @Override
   public int railways$getBlockedSign() {
      return this.railways$controlBlockedSign;
   }

   @Override
   public void railways$setStrictSignals(boolean strictSignals) {
      this.railways$isStrictSignalTrain = strictSignals;
   }

   @Override
   public boolean railways$isHandcar() {
      return this.railways$isHandcar;
   }

   @Override
   public void railways$setHandcar(boolean handcar) {
      this.railways$isHandcar = handcar;
   }

   @Override
   public int railways$getIndex() {
      return this.railways$index;
   }

   @Override
   public void railways$setIndex(int index) {
      this.railways$index = index;
   }

   @Override
   public Set<UUID> railways$getOccupiedCouplers() {
      return this.railways$occupiedCouplers;
   }

   @Inject(
      method = "<init>(Ljava/util/UUID;Ljava/util/UUID;Lcom/simibubi/create/content/trains/graph/TrackGraph;Ljava/util/List;Ljava/util/List;ZI)V",
      at = @At("RETURN")
   )
   private void initCouplers(
      UUID id, UUID owner, TrackGraph graph, List<Carriage> carriages, List<Integer> carriageSpacing, boolean doubleEnded, int mapColorIndex, CallbackInfo ci
   ) {
      this.railways$occupiedCouplers = new HashSet<>();
   }

   @Inject(method = "earlyTick", at = @At("HEAD"))
   private void killEmptyTrains(Level level, CallbackInfo ci) {
      if (this.carriages.isEmpty()) {
         this.invalid = true;
      }

      if (this.railways$controlBlockedTicks > 0) {
         this.railways$controlBlockedTicks--;
      }
   }

   @Inject(
      method = "earlyTick",
      at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/Train;addToSignalGroups(Ljava/util/Collection;)V", ordinal = 2)
   )
   private void tickOccupiedCouplers(Level level, CallbackInfo ci) {
      Train train = (Train)this;

      for (UUID uuid : this.railways$occupiedCouplers) {
         TrackCoupler coupler = (TrackCoupler)this.graph.getPoint(CREdgePointTypes.COUPLER, uuid);
         if (coupler != null) {
            coupler.keepAlive(train);
         }
      }
   }

   @Inject(method = "frontSignalListener", at = @At("RETURN"), cancellable = true)
   private void frontCouplerListener(CallbackInfoReturnable<IEdgePointListener> cir) {
      IEdgePointListener originalListener = (IEdgePointListener)cir.getReturnValue();
      cir.setReturnValue((IEdgePointListener)(distance, couple) -> {
         if (couple.getFirst() instanceof TrackCoupler trackCoupler) {
            this.railways$occupiedCouplers.add(trackCoupler.getId());
            return false;
         } else {
            if (couple.getFirst() instanceof TrackBuffer) {
               this.speed = 0.0;
               return true;
            }

            if (((IWaypointableNavigation)this.navigation).railways$isWaypointMode() && couple.getFirst() instanceof GlobalStation station) {
               if (station.canApproachFrom((TrackNode)((Couple)couple.getSecond()).getSecond()) && this.navigation.destination == station) {
                  this.navigation.distanceToDestination = 0.0;
                  ((AccessorNavigation)this.navigation).getCurrentPath().clear();
                  this.arriveAt(this.navigation.destination);
                  this.navigation.destination = null;
                  return true;
               } else {
                  return false;
               }
            } else {
               if (this.railways$isStrictSignalTrain && couple.getFirst() instanceof SignalBoundary signal) {
                  UUID groupId = signal.getGroup((TrackNode)((Couple)couple.getSecond()).getSecond());
                  SignalEdgeGroup signalEdgeGroup = (SignalEdgeGroup)Create.RAILWAYS.signalEdgeGroups.get(groupId);
                  if (signalEdgeGroup != null && signalEdgeGroup.isOccupiedUnless((Train)this)) {
                     return true;
                  }
               }

               return originalListener.test(distance, couple);
            }
         }
      });
   }

   @Inject(method = {"lambda$backSignalListener$12", "lambda$backSignalListener$10"}, at = @At("HEAD"), cancellable = true)
   private void backCouplerListener(Double distance, Pair<TrackEdgePoint, Couple<TrackNode>> couple, CallbackInfoReturnable<Boolean> cir) {
      if (couple.getFirst() instanceof TrackCoupler coupler) {
         this.railways$occupiedCouplers.add(coupler.getId());
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "collectInitiallyOccupiedSignalBlocks", at = @At(value = "INVOKE", target = "Ljava/util/Set;clear()V", ordinal = 0))
   private void clearOccupiedCouplers(CallbackInfo ci) {
      this.railways$occupiedCouplers.clear();
   }

   @Inject(method = {"lambda$collectInitiallyOccupiedSignalBlocks$20", "lambda$collectInitiallyOccupiedSignalBlocks$18"}, at = @At("HEAD"), cancellable = true)
   private void reAddOccupiedCouplers(
      MutableObject<UUID> prevGroup, Double distance, Pair<TrackEdgePoint, Couple<TrackNode>> couple, CallbackInfoReturnable<Boolean> cir
   ) {
      if (couple.getFirst() instanceof TrackCoupler coupler) {
         this.railways$occupiedCouplers.add(coupler.getId());
         cir.setReturnValue(false);
      }
   }

   @Inject(method = "write", at = @At("RETURN"))
   private void writeOccupiedCouplers(DimensionPalette dimensions, Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag tag = (CompoundTag)cir.getReturnValue();
      tag.put("OccupiedCouplers", NBTHelper.writeCompoundList(this.railways$occupiedCouplers, uid -> {
         CompoundTag compoundTag = new CompoundTag();
         compoundTag.putUUID("Id", uid);
         return compoundTag;
      }));
      tag.putInt("ScheduleHolderIndex", this.railways$index);
      tag.putBoolean("IsHandcar", this.railways$isHandcar);
      if (this.railways$shadowKey != null) {
         tag.putString("ShadowKey", this.railways$shadowKey.toString());
      }
   }

   @Inject(method = "read", at = @At("RETURN"))
   private static void readOccupiedCouplers(
      CompoundTag tag,
      Provider registries,
      Map<UUID, TrackGraph> trackNetworks,
      DimensionPalette dimensions,
      CallbackInfoReturnable<Train> cir,
      @Local Train train
   ) {
      NBTHelper.iterateCompoundList(tag.getList("OccupiedCouplers", 10), c -> ((IOccupiedCouplers)train).railways$getOccupiedCouplers().add(c.getUUID("Id")));
      ((IIndexedSchedule)train).railways$setIndex(tag.getInt("ScheduleHolderIndex"));
      ((IHandcarTrain)train).railways$setHandcar(tag.getBoolean("IsHandcar"));
      if (tag.contains("ShadowKey", 8)) {
         ((IShadowTrain)train).railways$setShadow(ResourceLocation.parse(tag.getString("ShadowKey")));
      } else {
         ((IShadowTrain)train).railways$clearShadow();
      }
   }

   @Inject(
      method = "collideWithOtherTrains",
      at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/Train;crash()V", ordinal = 0),
      cancellable = true
   )
   private void railways$handcarCollision(
      Level level, Carriage carriage, CallbackInfo ci, @Local(name = "train") Train train, @Local Pair<Train, Vec3> collision
   ) {
      Vec3 v = (Vec3)collision.getSecond();
      if (this.railways$isHandcar()) {
         if (!this.invalid) {
            TrainUtils.discardTrain((Train)this);
            Containers.dropItemStack(level, v.x, v.y, v.z, CRBlocks.HANDCAR.asStack());
         }

         this.railways$awardCrashAdvancements();
         ci.cancel();
      }

      if (((IHandcarTrain)train).railways$isHandcar()) {
         if (!train.invalid) {
            TrainUtils.discardTrain(train);
            Containers.dropItemStack(level, v.x, v.y, v.z, CRBlocks.HANDCAR.asStack());
         }

         ((ICrashAdvancement)train).railways$awardCrashAdvancements();
         ci.cancel();
      }
   }

   @Inject(method = "burnFuel", at = @At(value = "INVOKE", target = "Ljava/util/List;size()I", shift = Shift.AFTER))
   private void railways$fluidFuelsSystem(CallbackInfo ci) {
      boolean iterateFromBack = this.speed < 0.0;
      int carriageCount = this.carriages.size();

      for (int index = 0; index < carriageCount; index++) {
         int i = iterateFromBack ? carriageCount - 1 - index : index;
         Carriage carriage = this.carriages.get(i);
         MountedFluidStorageWrapper fuelFluids = ((IFuelInventory)carriage.storage).railways$getFluidFuels();
         if (fuelFluids != null) {
            this.fuelTicks = this.fuelTicks + LiquidFuelTrainHandler.handleFuelDraining(fuelFluids);
         }
      }
   }

   @Inject(method = "maxSpeed", at = @At("RETURN"), cancellable = true)
   public void maxSpeed(CallbackInfoReturnable<Float> cir) {
      if (this.railways$isHandcar) {
         cir.setReturnValue((Float)cir.getReturnValue() * 0.5F);
      } else if ((Boolean)CRConfigs.server().realism.realisticTrains.get() && this.fuelTicks <= 0) {
         cir.setReturnValue(AllConfigs.server().trains.trainTopSpeed.getF() / 400.0F);
      }
   }

   @Inject(method = "maxTurnSpeed", at = @At("RETURN"), cancellable = true)
   public void maxTurnSpeed(CallbackInfoReturnable<Float> cir) {
      if (this.railways$isHandcar) {
         cir.setReturnValue((Float)cir.getReturnValue() * 0.75F);
      } else if ((Boolean)CRConfigs.server().realism.realisticTrains.get() && this.fuelTicks <= 0) {
         cir.setReturnValue(AllConfigs.server().trains.trainTurningTopSpeed.getF() / 400.0F);
      }
   }

   @Inject(method = "acceleration", at = @At("HEAD"), cancellable = true)
   public void acceleration(CallbackInfoReturnable<Float> cir) {
      if (!this.railways$isHandcar && (Boolean)CRConfigs.server().realism.realisticTrains.get() && this.fuelTicks <= 0) {
         cir.setReturnValue(AllConfigs.server().trains.trainAcceleration.getF() / 8000.0F);
      }
   }

   @Override
   public void railways$awardCrashAdvancements() {
      for (Carriage carriage : this.carriages) {
         carriage.forEachPresentEntity(e -> e.getIndirectPassengers().forEach(entity -> {
            if (entity instanceof Player p) {
               Optional<UUID> controllingPlayer = e.getControllingPlayer();
               if (!controllingPlayer.isPresent() || !controllingPlayer.get().equals(p.getUUID())) {
                  AllAdvancements.TRAIN_CRASH.awardTo(p);
               }
            }
         }));
      }

      if (this.backwardsDriver != null) {
         AllAdvancements.TRAIN_CRASH_BACKWARDS.awardTo(this.backwardsDriver);
      }
   }

   @Override
   public void railways$setShadow(ResourceLocation shadowKey) {
      this.railways$shadowKey = shadowKey;
   }

   @Override
   public void railways$clearShadow() {
      this.railways$shadowKey = null;
   }

   @Nullable
   @Override
   public ResourceLocation railways$getShadowKey() {
      return this.railways$shadowKey;
   }
}
