package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.injector.v2.WrapWithCondition;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.railwayteam.railways.registry.CRBogeyStyles;
import com.railwayteam.railways.registry.CRSounds;
import com.simibubi.create.AllSoundEvents;
import com.simibubi.create.AllSoundEvents.SoundEntry;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageSounds;
import com.simibubi.create.content.trains.entity.Carriage.DimensionalCarriageEntity;
import net.createmod.catnip.animation.LerpedFloat;
import net.minecraft.client.resources.sounds.AbstractTickableSoundInstance;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CarriageSounds.class)
public class MixinCarriageSounds {
   @Shadow(remap = false)
   LerpedFloat seatCrossfade;
   @Unique
   private boolean railways$skip;
   @Unique
   private boolean railways$isHandcar;

   @Inject(method = "<init>", at = @At("RETURN"), remap = false)
   private void skipIfInvisible(CarriageContraptionEntity entity, CallbackInfo ci) {
      this.railways$skip = entity.getCarriage()
         .bogeys
         .both(b -> b == null || b.getStyle() == CRBogeyStyles.INVISIBLE || b.getStyle() == CRBogeyStyles.INVISIBLE_MONOBOGEY);
      this.railways$isHandcar = entity.getCarriage().bogeys.both(b -> b == null || b.getStyle() == CRBogeyStyles.HANDCAR);
   }

   @Inject(method = "tick", at = @At("HEAD"), cancellable = true, remap = false)
   private void actuallySkip(DimensionalCarriageEntity dce, CallbackInfo ci) {
      if (this.railways$skip) {
         ci.cancel();
      }
   }

   @WrapOperation(
      method = {"tick", "submitSharedSoundVolume"},
      at = @At(value = "INVOKE", target = "Lcom/simibubi/create/AllSoundEvents$SoundEntry;getMainEvent()Lnet/minecraft/sounds/SoundEvent;")
   )
   private SoundEvent useCogRumble(SoundEntry instance, Operation<SoundEvent> original) {
      return this.railways$isHandcar && instance == AllSoundEvents.TRAIN
         ? (SoundEvent)CRSounds.HANDCAR_COGS.get()
         : (SoundEvent)original.call(new Object[]{instance});
   }

   @WrapWithCondition(
      method = "tick",
      at = {
            @At(
               value = "INVOKE",
               target = "Lcom/simibubi/create/AllSoundEvents$SoundEntry;playAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;FFZ)V",
               ordinal = 0
            ),
            @At(
               value = "INVOKE",
               target = "Lcom/simibubi/create/AllSoundEvents$SoundEntry;playAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;FFZ)V",
               ordinal = 1
            )
      },
      remap = true
   )
   private boolean shouldPlaySteamSound(SoundEntry instance, Level world, Vec3 pos, float volume, float pitch, boolean fade) {
      return instance != AllSoundEvents.STEAM || !this.railways$isHandcar;
   }

   @WrapWithCondition(
      method = "tick",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/AllSoundEvents$SoundEntry;playAt(Lnet/minecraft/world/level/Level;Lnet/minecraft/world/phys/Vec3;FFZ)V",
         ordinal = 2
      ),
      remap = true
   )
   private boolean shouldPlaySteamReleaseSound(SoundEntry instance, Level world, Vec3 pos, float volume, float pitch, boolean fade) {
      return instance != AllSoundEvents.STEAM || !this.railways$isHandcar;
   }

   @WrapWithCondition(
      method = "tick",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/level/Level;playLocalSound(DDDLnet/minecraft/sounds/SoundEvent;Lnet/minecraft/sounds/SoundSource;FFZ)V"
      ),
      remap = true
   )
   private boolean shouldPlaySteamReleaseSound3(
      Level instance, double x, double y, double z, SoundEvent sound, SoundSource category, float volume, float pitch, boolean distanceDelay
   ) {
      return !this.railways$isHandcar;
   }

   @WrapOperation(
      method = "finalizeSharedVolume",
      at = @At(value = "INVOKE", target = "Lcom/simibubi/create/content/trains/entity/CarriageSounds$LoopingSound;setVolume(F)V", ordinal = 0)
   )
   private void handcarNoCrossfade(@Coerce AbstractTickableSoundInstance instance, float volume, Operation<Void> original) {
      if (this.railways$isHandcar) {
         float crossfade = this.seatCrossfade.getValue();
         volume = (1.0F - crossfade * 0.125F) * volume * 1024.0F;
      }

      original.call(new Object[]{instance, volume});
   }
}
