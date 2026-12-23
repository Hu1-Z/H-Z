package signplates.mixin;

import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.level.chunk.storage.ChunkStorage;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import signplates.LegacyPlateUpgrade;

@Mixin(ChunkStorage.class)
public abstract class ChunkStorageMixin {
   @Inject(method = "upgradeChunkTag", at = @At("RETURN"), remap = false)
   private void signplates$upgrade(CallbackInfoReturnable<CompoundTag> callback) {
      LegacyPlateUpgrade.chunk((CompoundTag)callback.getReturnValue());
   }
}
