package dev.rilith.swinginglanterns.mixin.client.sodium;

import dev.rilith.swinginglanterns.client.util.ClientLanternChainHelper;
import dev.rilith.swinginglanterns.client.util.ClientLanternRenderHelper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public class SodiumBlockRendererMixin {
   @Unique
   private BlockAndTintGetter swinginglanterns$level;

   @Inject(method = "prepare", at = @At("TAIL"), require = 0)
   private void swinginglanterns$captureLevel(@Coerce Object buffers, @Coerce Object level, @Coerce Object collector, CallbackInfo ci) {
      this.swinginglanterns$level = level instanceof BlockAndTintGetter view ? view : null;
   }

   @Inject(method = "release", at = @At("HEAD"), require = 0)
   private void swinginglanterns$releaseLevel(CallbackInfo ci) {
      this.swinginglanterns$level = null;
   }

   @ModifyVariable(method = "renderModel", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
   @Group(name = "swinginglanterns$microScaleStaticLantern", min = 1)
   private BakedModel swinginglanterns$microScaleStaticLanternNew(BakedModel model, BakedModel modelArg, BlockState state, BlockPos pos, BlockPos origin) {
      return !ClientLanternRenderHelper.shouldRenderStaticLanternMicroscopically(state) ? model : ClientLanternRenderHelper.wrapMicroscopic(model);
   }

   @ModifyVariable(method = "renderModel", at = @At("HEAD"), argsOnly = true, ordinal = 0, require = 0)
   @Group(name = "swinginglanterns$microScaleStaticLantern", min = 1)
   private Object swinginglanterns$microScaleStaticLanternCoerceNew(
      @Coerce Object model, @Coerce Object modelArg, BlockState state, BlockPos pos, BlockPos origin
   ) {
      return !ClientLanternRenderHelper.shouldRenderStaticLanternMicroscopically(state) ? model : ClientLanternRenderHelper.wrapMicroscopicIfSupported(model);
   }

   @Inject(method = "renderModel", at = @At("HEAD"), cancellable = true)
   private void swinginglanterns$skipChain(@Coerce Object model, BlockState state, BlockPos pos, BlockPos origin, CallbackInfo ci) {
      if (ClientLanternChainHelper.shouldHideChainCached(pos, state) || ClientLanternChainHelper.shouldHideChain(this.swinginglanterns$level, pos, state)) {
         ci.cancel();
      }
   }
}
