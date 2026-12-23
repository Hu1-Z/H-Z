package com.macatmovie.livingwind.mixin;

import com.macatmovie.livingwind.server.AeronauticsKineticBearingWind;
import dev.ryanhcode.sable.api.physics.handle.RigidBodyHandle;
import dev.ryanhcode.sable.sublevel.ServerSubLevel;
import net.minecraft.world.level.block.entity.BlockEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "com.enxv.aerouniversaljoint.content.DampingStressBearingBlockEntity", remap = false)
public abstract class AeronauticsKineticBearingMixin {
   @Unique
   private final AeronauticsKineticBearingWind.RotorCache livingwind$rotor = new AeronauticsKineticBearingWind.RotorCache();

   @Inject(method = "aeronautics$runResistancePhysicsTick", at = @At("TAIL"), remap = false, require = 0)
   private void livingwind$driveRotor(ServerSubLevel subLevel, RigidBodyHandle handle, double timeStep, CallbackInfo ci) {
      this.livingwind$rotor.physicsTick((BlockEntity)this, subLevel, handle, timeStep);
   }
}
