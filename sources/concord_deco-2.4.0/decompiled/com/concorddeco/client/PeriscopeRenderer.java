package com.concorddeco.client;

import com.concorddeco.block.DecoStructureBlock;
import com.concorddeco.block.Periscope;
import com.concorddeco.block.PeriscopePartBlock;
import com.concorddeco.block.entity.PeriscopeBlockEntity;
import com.concorddeco.client.sight.SightView;
import com.concorddeco.util.Gunnery;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.block.BlockRenderDispatcher;
import net.minecraft.client.renderer.blockentity.BlockEntityRenderer;
import net.minecraft.client.resources.model.BakedModel;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.client.RenderTypeHelper;
import net.neoforged.neoforge.client.model.data.ModelData;

public class PeriscopeRenderer implements BlockEntityRenderer<BlockEntity> {
   private final RandomSource random = RandomSource.create();

   public void render(BlockEntity entity, float partialTick, PoseStack pose, MultiBufferSource buffers, int light, int overlay) {
      BlockState state = entity.getBlockState();
      if (state.getBlock() instanceof PeriscopePartBlock block && entity.getLevel() != null) {
         Periscope.Assembly assembly = Periscope.containing(entity.getLevel(), entity.getBlockPos());
         float facing;
         if (assembly != null && entity.getLevel().getBlockEntity(assembly.oculus()) instanceof PeriscopeBlockEntity eyepiece) {
            if (block.part() == PeriscopePartBlock.Part.VISOR && SightView.isLookingThrough(assembly.oculus())) {
               return;
            }

            float view = eyepiece.viewAzimuth(partialTick);
            facing = block.part() == PeriscopePartBlock.Part.VISOR ? view : view + 180.0F;
         } else {
            facing = (float)Gunnery.azimuthOfYaw(((Direction)state.getValue(DecoStructureBlock.FACING)).toYRot());
         }

         pose.pushPose();
         pose.translate(0.5, 0.0, 0.5);
         pose.mulPose(Axis.YP.rotationDegrees(-facing));
         pose.translate(-0.5, 0.0, -0.5);
         renderModel((BlockState)state.setValue(DecoStructureBlock.FACING, Direction.NORTH), pose, buffers, light, overlay, this.random);
         pose.popPose();
      }
   }

   static void renderModel(BlockState state, PoseStack pose, MultiBufferSource buffers, int light, int overlay, RandomSource random) {
      BlockRenderDispatcher dispatcher = Minecraft.getInstance().getBlockRenderer();
      BakedModel model = dispatcher.getBlockModel(state);
      random.setSeed(42L);

      for (RenderType type : model.getRenderTypes(state, random, ModelData.EMPTY)) {
         dispatcher.getModelRenderer()
            .renderModel(
               pose.last(),
               buffers.getBuffer(RenderTypeHelper.getEntityRenderType(type, false)),
               state,
               model,
               1.0F,
               1.0F,
               1.0F,
               light,
               overlay,
               ModelData.EMPTY,
               type
            );
      }
   }
}
