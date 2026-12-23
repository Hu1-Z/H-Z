package snownee.snow.mixin;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.SnowLayerBlock;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import snownee.snow.SnowCommonConfig;
import snownee.snow.block.SnowVariant;

@Mixin(LivingEntity.class)
public class LivingEntityMixin {
   @Inject(method = "maxUpStep", at = @At("RETURN"), cancellable = true)
   private void srm_snowStepHeight(CallbackInfoReturnable<Float> cir) {
      LivingEntity entity = (LivingEntity)this;
      if (!(SnowCommonConfig.snowStepUpMultiplier <= 0.0F)
         && !(SnowCommonConfig.snowStepUpMaxIncrease <= 0.0F)
         && (entity instanceof Player || entity.getControllingPassenger() instanceof Player)
         && entity.onGround()) {
         BlockState state = entity.getBlockStateOn();
         if (state.getBlock() instanceof SnowLayerBlock
            || state.getBlock() instanceof SnowVariant
               && (!state.hasProperty(SnowVariant.OPTIONAL_LAYERS) || (Integer)state.getValue(SnowVariant.OPTIONAL_LAYERS) != 0)) {
            float stepHeight = cir.getReturnValueF();
            float increase = stepHeight * SnowCommonConfig.snowStepUpMultiplier;
            cir.setReturnValue(stepHeight + Math.min(increase, SnowCommonConfig.snowStepUpMaxIncrease));
         }
      }
   }
}
