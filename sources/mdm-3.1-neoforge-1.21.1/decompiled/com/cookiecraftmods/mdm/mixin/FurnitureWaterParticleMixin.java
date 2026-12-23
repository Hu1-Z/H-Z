package com.cookiecraftmods.mdm.mixin;

import com.cookiecraftmods.mdm.block.RunningSinkBlock;
import com.cookiecraftmods.mdm.placement.PrecisePlacement;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.particle.Particle;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleOptions;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(targets = "net.minecraft.client.particle.DripParticle$FallAndLandParticle")
public abstract class FurnitureWaterParticleMixin extends Particle {
   @Shadow
   @Final
   protected ParticleOptions landParticle;
   @Unique
   private boolean mdm$furnitureWater;

   protected FurnitureWaterParticleMixin(ClientLevel level, double x, double y, double z) {
      super(level, x, y, z);
   }

   @Inject(method = "<init>", at = @At("RETURN"))
   private void mdm$identifyOutlet(CallbackInfo callback) {
      if (this.landParticle == ParticleTypes.SPLASH) {
         BlockPos pos = BlockPos.containing(this.x, this.y, this.z);

         for (int dx = -1; dx <= 1 && !this.mdm$furnitureWater; dx++) {
            for (int dz = -1; dz <= 1 && !this.mdm$furnitureWater; dz++) {
               BlockPos candidate = pos.offset(dx, 0, dz);
               this.mdm$furnitureWater = this.mdm$isOutlet(candidate) || this.mdm$isOutlet(candidate.below());
            }
         }

         if (this.mdm$furnitureWater) {
            this.xd = 0.0;
            this.yd = -0.08;
            this.zd = 0.0;
         }
      }
   }

   @Unique
   private boolean mdm$isOutlet(BlockPos pos) {
      BlockState state = this.level.getBlockState(pos);
      Vec3 offset = PrecisePlacement.offset(this.level, pos);
      return state.getBlock() instanceof RunningSinkBlock sink && sink.isWaterOutlet(state, pos, this.x - offset.x, this.y - offset.y, this.z - offset.z);
   }

   @Inject(method = "postMoveUpdate", at = @At("HEAD"), cancellable = true)
   private void mdm$stopSplash(CallbackInfo callback) {
      if (this.mdm$furnitureWater && this.onGround) {
         this.remove();
         callback.cancel();
      }
   }
}
