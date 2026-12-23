package dev.rilith.swinginglanterns.neoforge.mixin.client;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import dev.rilith.swinginglanterns.client.util.ClientLanternRenderHelper;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.ModelBlockRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.BlockPos;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.model.data.ModelData;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Desc;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin(ModelBlockRenderer.class)
public class NeoForgeBlockModelRendererMixin {
   @ModifyVariable(
      target = @Desc(
         value = "tesselateBlock",
         args = {
               BlockAndTintGetter.class,
               BakedModel.class,
               BlockState.class,
               BlockPos.class,
               PoseStack.class,
               VertexConsumer.class,
               boolean.class,
               RandomSource.class,
               long.class,
               int.class,
               ModelData.class,
               RenderType.class
         }
      ),
      at = @At("HEAD"),
      argsOnly = true,
      ordinal = 0,
      remap = false,
      require = 1
   )
   private BakedModel swinginglanterns$renderStaticLanternMicroscopically(
      BakedModel originalModel,
      BlockAndTintGetter world,
      BakedModel model,
      BlockState state,
      BlockPos pos,
      PoseStack matrices,
      VertexConsumer vertexConsumer,
      boolean cull,
      RandomSource random,
      long seed,
      int overlay,
      ModelData modelData,
      RenderType renderLayer
   ) {
      return !ClientLanternRenderHelper.shouldRenderStaticLanternMicroscopically(world, state)
         ? originalModel
         : ClientLanternRenderHelper.wrapMicroscopic(originalModel);
   }
}
