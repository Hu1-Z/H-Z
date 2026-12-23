package snownee.snow.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.Vec3;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import snownee.snow.CoreModule;
import snownee.snow.SnowCommonConfig;
import snownee.snow.block.SnowVariant;

@Mixin(Camera.class)
public abstract class CameraMixin {
   @Shadow
   private BlockGetter level;

   @WrapOperation(
      method = "getFluidInCamera",
      at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/block/state/BlockState;is(Lnet/minecraft/world/level/block/Block;)Z")
   )
   private boolean srm_getFluidInCamera(
      BlockState blockState, Block powderSnow, Operation<Boolean> original, @Local BlockPos pos, @Local(ordinal = 1) Vec3 point
   ) {
      boolean originalValue = (Boolean)original.call(new Object[]{blockState, powderSnow});
      if (!originalValue && SnowCommonConfig.thinnerBoundingBox) {
         return blockState.is(CoreModule.SNOWY_SETTING)
               && blockState.getBlock() instanceof SnowVariant snowVariant
               && snowVariant.srm$layers(blockState, this.level, pos) >= 2
            ? snowVariant.srm$getSnowState(blockState, this.level, pos)
               .getOcclusionShape(this.level, pos)
               .bounds()
               .contains(point.subtract(pos.getX(), pos.getY(), pos.getZ()))
            : false;
      } else {
         return originalValue;
      }
   }
}
