package com.railwayteam.railways.mixin;

import com.google.common.collect.Iterables;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.mixin_interfaces.IShadowTrain;
import com.railwayteam.railways.mixin_interfaces.RailwaySavedDataDuck;
import com.simibubi.create.content.trains.RailwaySavedData;
import com.simibubi.create.content.trains.entity.Train;
import com.simibubi.create.content.trains.graph.DimensionPalette;
import java.util.HashMap;
import java.util.Iterator;
import java.util.Map;
import java.util.UUID;
import java.util.function.Function;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

@Mixin(value = RailwaySavedData.class, remap = false)
public class MixinRailwaySavedData implements RailwaySavedDataDuck {
   @Shadow
   private Map<UUID, Train> trains;
   @Unique
   private Map<UUID, Train> railways$shadowTrains = new HashMap<>();
   @Unique
   private Map<ResourceLocation, UUID> railways$shadowKeys = new HashMap<>();

   @Override
   public Map<UUID, Train> railway$getShadowTrains() {
      return this.railways$shadowTrains;
   }

   @Override
   public Map<ResourceLocation, UUID> railways$getShadowKeys() {
      return this.railways$shadowKeys;
   }

   @Inject(
      method = "lambda$load$5",
      at = @At(value = "INVOKE", target = "Ljava/util/Map;put(Ljava/lang/Object;Ljava/lang/Object;)Ljava/lang/Object;"),
      cancellable = true,
      locals = LocalCapture.CAPTURE_FAILSOFT
   )
   private static void railways$deleteEmptyTrains(
      Provider registries, RailwaySavedData sd, DimensionPalette dimensions, CompoundTag c, CallbackInfo ci, Train train
   ) {
      if (train.carriages.isEmpty()) {
         ci.cancel();
      }
   }

   @Inject(method = "lambda$load$5", at = @At("TAIL"), locals = LocalCapture.CAPTURE_FAILSOFT)
   private static void loadShadowTrains(Provider registries, RailwaySavedData sd, DimensionPalette dimensions, CompoundTag c, CallbackInfo ci, Train train) {
   }

   @Inject(method = "load(Lnet/minecraft/nbt/CompoundTag;)Lcom/simibubi/create/content/trains/RailwaySavedData;", at = @At("RETURN"))
   private static void loadShadowTrains(CompoundTag nbt, Provider registries, CallbackInfoReturnable<RailwaySavedData> cir) {
      RailwaySavedData sd = (RailwaySavedData)cir.getReturnValue();
      if (sd != null) {
         MixinRailwaySavedData self = (MixinRailwaySavedData)sd;
         self.railways$shadowTrains = new HashMap<>();
         self.railways$shadowKeys = new HashMap<>();
         Iterator<Train> iter = self.trains.values().iterator();

         while (iter.hasNext()) {
            Train train = iter.next();
            ResourceLocation shadowKey = ((IShadowTrain)train).railways$getShadowKey();
            if (shadowKey != null) {
               iter.remove();
               self.railways$shadowTrains.put(train.id, train);
               self.railways$shadowKeys.put(shadowKey, train.id);
            }
         }
      }
   }

   @WrapOperation(
      method = "save",
      at = @At(
         value = "INVOKE",
         target = "Lnet/createmod/catnip/nbt/NBTHelper;writeCompoundList(Ljava/lang/Iterable;Ljava/util/function/Function;)Lnet/minecraft/nbt/ListTag;",
         ordinal = 2
      )
   )
   private <T> ListTag saveShadowTrains(Iterable<T> list, Function<T, CompoundTag> serializer, Operation<ListTag> original) {
      return (ListTag)original.call(new Object[]{Iterables.concat(list, this.railways$shadowTrains.values()), serializer});
   }
}
