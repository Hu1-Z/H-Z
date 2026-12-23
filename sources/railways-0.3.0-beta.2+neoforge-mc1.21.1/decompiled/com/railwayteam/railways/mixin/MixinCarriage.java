package com.railwayteam.railways.mixin;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.content.conductor.ConductorEntity;
import com.railwayteam.railways.mixin_interfaces.CarriageBogeyUtils;
import com.railwayteam.railways.mixin_interfaces.ICarriageBufferDistanceTracker;
import com.railwayteam.railways.mixin_interfaces.ICarriageConductors;
import com.railwayteam.railways.registry.CRTrackMaterials;
import com.railwayteam.railways.util.MixinVariables;
import com.simibubi.create.content.trains.entity.Carriage;
import com.simibubi.create.content.trains.entity.CarriageBogey;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.entity.TravellingPoint;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import com.simibubi.create.content.trains.graph.TrackGraph;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;
import net.createmod.catnip.data.Couple;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.nbt.Tag;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.level.Level;
import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(value = Carriage.class, remap = false)
public abstract class MixinCarriage implements ICarriageConductors, ICarriageBufferDistanceTracker {
   @Shadow
   public Train train;
   private final List<UUID> railways$controllingConductors = new ArrayList<>();
   @Unique
   @Nullable
   private Integer railways$leadingBufferDistance = null;
   @Unique
   @Nullable
   private Integer railways$trailingBufferDistance = null;

   @Shadow
   public abstract CarriageBogey leadingBogey();

   @Shadow
   public abstract CarriageBogey trailingBogey();

   @Shadow
   public abstract TravellingPoint getLeadingPoint();

   @Shadow
   public abstract TravellingPoint getTrailingPoint();

   @Override
   public List<UUID> railways$getControllingConductors() {
      return this.railways$controllingConductors;
   }

   @Nullable
   @Override
   public Integer railways$getLeadingDistance() {
      return this.railways$leadingBufferDistance;
   }

   @Nullable
   @Override
   public Integer railways$getTrailingDistance() {
      return this.railways$trailingBufferDistance;
   }

   @Override
   public void railways$setLeadingDistance(int distance) {
      this.railways$leadingBufferDistance = distance;
   }

   @Override
   public void railways$setTrailingDistance(int distance) {
      this.railways$trailingBufferDistance = distance;
   }

   @WrapOperation(
      method = "updateConductors",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/entity/CarriageContraptionEntity;checkConductors()Lnet/createmod/catnip/data/Couple;"
      )
   )
   private Couple<Boolean> addControllingConductors(CarriageContraptionEntity instance, Operation<Couple<Boolean>> original) {
      this.railways$controllingConductors.clear();
      if (instance.getContraption() instanceof CarriageContraption cc) {
         for (Entity passenger : instance.getPassengers()) {
            if (passenger instanceof ConductorEntity) {
               BlockPos seatOf = cc.getSeatOf(passenger.getUUID());
               if (seatOf != null) {
                  Couple<Boolean> validSides = (Couple<Boolean>)cc.conductorSeats.get(seatOf);
                  if (validSides != null && ((Boolean)validSides.getFirst() || (Boolean)validSides.getSecond())) {
                     this.railways$controllingConductors.add(passenger.getUUID());
                  }
               }
            }
         }
      }

      return (Couple<Boolean>)original.call(new Object[]{instance});
   }

   @Inject(method = "write", at = @At("RETURN"))
   private void writeControllingConductors(DimensionPalette dimensions, Provider registries, CallbackInfoReturnable<CompoundTag> cir) {
      CompoundTag tag = (CompoundTag)cir.getReturnValue();
      ListTag listTag = new ListTag();

      for (UUID uuid : this.railways$controllingConductors) {
         CompoundTag uuidTag = new CompoundTag();
         uuidTag.putUUID("UUID", uuid);
         listTag.add(uuidTag);
      }

      tag.put("ControllingConductors", listTag);
      if (this.railways$leadingBufferDistance != null) {
         tag.putInt("LeadingBufferDistance", this.railways$leadingBufferDistance);
      }

      if (this.railways$trailingBufferDistance != null) {
         tag.putInt("TrailingBufferDistance", this.railways$trailingBufferDistance);
      }
   }

   @Inject(method = "read", at = @At("RETURN"))
   private static void readControllingConductors(
      CompoundTag tag, Provider registries, TrackGraph graph, DimensionPalette dimensions, CallbackInfoReturnable<Carriage> cir
   ) {
      Carriage carriage = (Carriage)cir.getReturnValue();
      List<UUID> controllingConductors = ((ICarriageConductors)carriage).railways$getControllingConductors();
      controllingConductors.clear();
      if (tag.contains("ControllingConductors", 9)) {
         for (Tag item : tag.getList("ControllingConductors", 10)) {
            if (item instanceof CompoundTag uuidTag && uuidTag.hasUUID("UUID")) {
               controllingConductors.add(uuidTag.getUUID("UUID"));
            }
         }
      }

      if (tag.contains("LeadingBufferDistance", 3)) {
         ((ICarriageBufferDistanceTracker)carriage).railways$setLeadingDistance(tag.getInt("LeadingBufferDistance"));
      }

      if (tag.contains("TrailingBufferDistance", 3)) {
         ((ICarriageBufferDistanceTracker)carriage).railways$setTrailingDistance(tag.getInt("TrailingBufferDistance"));
      }
   }

   @Inject(method = "travel", at = @At("HEAD"))
   private void markTravelStart(
      Level level,
      TrackGraph graph,
      double distance,
      TravellingPoint toFollowForward,
      TravellingPoint toFollowBackward,
      int type,
      CallbackInfoReturnable<Double> cir
   ) {
      if (this.train.navigation.isActive()) {
         MixinVariables.trackEdgeCarriageTravelling = true;
      }
   }

   @Inject(method = "travel", at = @At("RETURN"))
   private void markTravelEnd(
      Level level,
      TrackGraph graph,
      double distance,
      TravellingPoint toFollowForward,
      TravellingPoint toFollowBackward,
      int type,
      CallbackInfoReturnable<Double> cir
   ) {
      MixinVariables.trackEdgeCarriageTravelling = false;
   }

   @ModifyExpressionValue(
      method = "isOnIncompatibleTrack",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/bogey/AbstractBogeyBlock;isOnIncompatibleTrack(Lcom/simibubi/create/content/trains/entity/Carriage;Z)Z",
         ordinal = 0
      )
   )
   private boolean allowUniversalTrackLeading(boolean original) {
      return this.railways$isIncompatible(original, true);
   }

   @ModifyExpressionValue(
      method = "isOnIncompatibleTrack",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/bogey/AbstractBogeyBlock;isOnIncompatibleTrack(Lcom/simibubi/create/content/trains/entity/Carriage;Z)Z",
         ordinal = 1
      )
   )
   private boolean allowUniversalTrackTrailing(boolean original) {
      return this.railways$isIncompatible(original, false);
   }

   @Unique
   private boolean railways$isIncompatible(boolean original, boolean leading) {
      CarriageBogey bogey = leading ? this.leadingBogey() : this.trailingBogey();
      TravellingPoint point = leading ? this.getLeadingPoint() : this.getTrailingPoint();
      if (point.edge == null) {
         return false;
      } else if (point.edge.getTrackMaterial().trackType == CRTrackMaterials.CRTrackType.UNIVERSAL) {
         return false;
      } else {
         return CarriageBogeyUtils.getType(bogey).getTrackType(bogey.getStyle()) == CRTrackMaterials.CRTrackType.UNIVERSAL ? false : original;
      }
   }

   @Inject(method = "manageEntities", at = @At("HEAD"), cancellable = true)
   private void allowTravellingWithoutLevel(Level level, CallbackInfo ci) {
      if (level == null) {
         ci.cancel();
      }
   }
}
