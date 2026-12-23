package noppes.npcs.mixin;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.level.levelgen.NoiseBasedChunkGenerator;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(NoiseBasedChunkGenerator.class)
public class NoiseChunkGeneratorMixin {
   @Inject(at = @At("HEAD"), method = "spawnOriginalMobs", cancellable = false)
   private void spawnOriginalMobs(WorldGenRegion region, CallbackInfo ci) {
   }
}
