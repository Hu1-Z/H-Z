package net.mehvahdjukaar.supplementaries.mixins.neoforge.compat;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.llamalad7.mixinextras.sugar.Local;
import net.mehvahdjukaar.moonlight.api.misc.OptionalMixin;
import net.mehvahdjukaar.supplementaries.reg.ModFluids;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.LightTexture;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.material.Fluid;
import net.minecraft.world.level.material.FluidState;
import org.embeddedt.embeddium.impl.model.color.ColorProvider;
import org.embeddedt.embeddium.impl.model.light.LightMode;
import org.embeddedt.embeddium.impl.model.light.LightPipeline;
import org.embeddedt.embeddium.impl.model.light.data.QuadLightData;
import org.embeddedt.embeddium.impl.model.quad.ModelQuadView;
import org.embeddedt.embeddium.impl.render.chunk.compile.pipeline.FluidRenderer;
import org.embeddedt.embeddium.impl.world.WorldSlice;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Pseudo;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@OptionalMixin("org.embeddedt.embeddium.impl.render.chunk.compile.pipeline.FluidRenderer")
@Pseudo
@Mixin(FluidRenderer.class)
public abstract class CompatEmbFluidRendererMixin {
   @Shadow
   @Final
   private QuadLightData quadLightData;

   @WrapOperation(
      method = "fluidHeight",
      remap = false,
      at = @At(value = "INVOKE", remap = true, target = "Lnet/minecraft/world/level/material/Fluid;isSame(Lnet/minecraft/world/level/material/Fluid;)Z")
   )
   public boolean supplementaries$modifyLumiseneHeight(Fluid instance, Fluid above, Operation<Boolean> original) {
      return (Boolean)original.call(new Object[]{instance, above}) || above.isSame(ModFluids.LUMISENE_FLUID.get());
   }

   @Inject(
      method = "updateQuad",
      at = @At(
         value = "INVOKE",
         remap = true,
         shift = Shift.AFTER,
         target = "Lorg/embeddedt/embeddium/impl/model/color/ColorProvider;getColors(Lorg/embeddedt/embeddium/api/render/chunk/EmbeddiumBlockAndTintGetter;Lnet/minecraft/core/BlockPos;Ljava/lang/Object;Lorg/embeddedt/embeddium/impl/model/quad/ModelQuadView;[I)V"
      ),
      remap = false
   )
   public void supplementaries$modifyLumiseneEmissivity(
      ModelQuadView quad,
      WorldSlice world,
      BlockPos pos,
      LightPipeline lighter,
      Direction dir,
      float brightness,
      ColorProvider<FluidState> colorProvider,
      FluidState fluidState,
      CallbackInfo ci
   ) {
      if (fluidState.is(ModFluids.LUMISENE_FLUID.get())) {
         QuadLightData light = this.quadLightData;
         int minLight = 8;

         for (int j = 0; j < light.lm.length; j++) {
            int l = light.lm[j];
            int bl = LightTexture.block(l);
            int sl = LightTexture.sky(l);
            if (bl < minLight) {
               bl = minLight;
            }

            light.lm[j] = LightTexture.pack(bl, sl);
            light.br[j] = 1.0F;
         }
      }
   }

   @ModifyArg(
      method = "render",
      remap = false,
      at = @At(
         value = "INVOKE",
         remap = false,
         target = "Lorg/embeddedt/embeddium/impl/model/light/LightPipelineProvider;getLighter(Lorg/embeddedt/embeddium/impl/model/light/LightMode;)Lorg/embeddedt/embeddium/impl/model/light/LightPipeline;"
      )
   )
   public LightMode supplementaries$modifyLumiseneLight(LightMode lightMode, @Local Fluid fluid) {
      if (fluid == ModFluids.LUMISENE_FLUID.get()) {
         return Minecraft.getInstance().options.ambientOcclusion().get() ? LightMode.SMOOTH : LightMode.FLAT;
      } else {
         return lightMode;
      }
   }
}
