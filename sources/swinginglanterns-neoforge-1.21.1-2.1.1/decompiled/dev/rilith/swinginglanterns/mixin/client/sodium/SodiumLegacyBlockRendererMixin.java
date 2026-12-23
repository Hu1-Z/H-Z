package dev.rilith.swinginglanterns.mixin.client.sodium;

import dev.rilith.swinginglanterns.client.util.ClientLanternChainHelper;
import dev.rilith.swinginglanterns.client.util.ClientLanternRenderHelper;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Coerce;
import org.spongepowered.asm.mixin.injection.Group;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Pseudo
@Mixin(targets = "me.jellysquid.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", remap = false)
public class SodiumLegacyBlockRendererMixin {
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
      if (ClientLanternChainHelper.shouldHideChainCached(pos, state)) {
         ci.cancel();
      }
   }
}
