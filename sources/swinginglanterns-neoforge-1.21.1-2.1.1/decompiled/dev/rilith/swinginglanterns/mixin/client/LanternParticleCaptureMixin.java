package dev.rilith.swinginglanterns.mixin.client;

import dev.rilith.swinginglanterns.client.util.LanternParticleFollow;
import dev.rilith.swinginglanterns.client.util.LanternParticlePoses;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.core.BlockPos.MutableBlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(value = ClientLevel.class, priority = 900)
public abstract class LanternParticleCaptureMixin {
   @Inject(
      method = "randomBlockDisplayTick(IIIILnet/minecraft/util/math/random/Random;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos$Mutable;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/block/Block;randomDisplayTick(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/random/Random;)V"
      ),
      require = 0
   )
   private void swinginglanterns$armParticleFollow(
      int centerX, int centerY, int centerZ, int radius, RandomSource random, Block markerBlock, MutableBlockPos pos, CallbackInfo ci
   ) {
      LanternParticleFollow.markCaptureBound();
      LanternParticleFollow.disarm();
      if (!LanternParticlePoses.isEmpty()) {
         ClientLevel world = (ClientLevel)this;
         LanternParticlePoses.Pose pose = LanternParticlePoses.find(world, pos.asLong(), world.getGameTime());
         if (pose != null && pose.block() == world.getBlockState(pos).getBlock()) {
            LanternParticleFollow.arm(pose.matrix(), pos.getX(), pos.getY(), pos.getZ());
         }
      }
   }

   @Inject(
      method = "randomBlockDisplayTick(IIIILnet/minecraft/util/math/random/Random;Lnet/minecraft/block/Block;Lnet/minecraft/util/math/BlockPos$Mutable;)V",
      at = @At(
         value = "INVOKE",
         target = "Lnet/minecraft/block/Block;randomDisplayTick(Lnet/minecraft/block/BlockState;Lnet/minecraft/world/World;Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/random/Random;)V",
         shift = Shift.AFTER
      ),
      require = 0
   )
   private void swinginglanterns$disarmParticleFollow(
      int centerX, int centerY, int centerZ, int radius, RandomSource random, Block markerBlock, MutableBlockPos pos, CallbackInfo ci
   ) {
      LanternParticleFollow.disarm();
   }
}
