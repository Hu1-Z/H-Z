package com.railwayteam.railways.content.conductor;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.blaze3d.vertex.VertexConsumer;
import com.mojang.math.Axis;
import com.railwayteam.railways.content.conductor.toolbox.MountedToolbox;
import com.railwayteam.railways.registry.CRBlockPartials;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.AllTags.AllItemTags;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import net.createmod.catnip.data.Iterate;
import net.createmod.catnip.render.CachedBuffers;
import net.createmod.catnip.render.SuperByteBuffer;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.client.renderer.RenderType;
import net.minecraft.client.renderer.entity.RenderLayerParent;
import net.minecraft.client.renderer.entity.layers.RenderLayer;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.NotNull;

@OnlyIn(Dist.CLIENT)
public class ConductorToolboxLayer<T extends ConductorEntity, M extends EntityModel<T>> extends RenderLayer<T, M> {
   public ConductorToolboxLayer(RenderLayerParent<T, M> pRenderer) {
      super(pRenderer);
   }

   public void render(
      @NotNull PoseStack poseStack,
      @NotNull MultiBufferSource buffer,
      int packedLight,
      @NotNull T conductorEntity,
      float limbSwing,
      float limbSwingAmount,
      float partialTick,
      float ageInTicks,
      float netHeadYaw,
      float headPitch
   ) {
      ItemStack itemstack = conductorEntity.getToolboxDisplayStack();
      if (itemstack.is(AllItemTags.TOOLBOXES.tag) && conductorEntity.isCarryingToolbox()) {
         MountedToolbox holder = conductorEntity.getToolbox();
         BlockState blockState = ((BlockItem)itemstack.getItem()).getBlock().defaultBlockState();
         SuperByteBuffer body = CachedBuffers.partial(CRBlockPartials.TOOLBOX_BODIES.get(holder.getColor()), blockState);
         SuperByteBuffer lid = CachedBuffers.partial((PartialModel)AllPartialModels.TOOLBOX_LIDS.get(holder.getColor()), blockState);
         SuperByteBuffer drawer = CachedBuffers.partial(AllPartialModels.TOOLBOX_DRAWER, blockState);
         float lidAngle = holder.lid.getValue(partialTick);
         float drawerOffset = holder.drawers.getValue(partialTick);
         poseStack.pushPose();
         poseStack.mulPose(Axis.XP.rotationDegrees(180.0F));
         poseStack.translate(-0.5, -1.2, -0.94);
         double rotate = 0.0;
         VertexConsumer builder = buffer.getBuffer(RenderType.cutoutMipped());
         ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)body.center()).rotateY((float)rotate)).uncenter())
                  .translate(0.0F, 0.375F, 0.75F))
               .translate(0.0F, -0.375F, -0.75F))
            .light(packedLight)
            .renderInto(poseStack, builder);
         ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)lid.center()).rotateY((float)rotate))
                        .uncenter())
                     .translate(0.0F, 0.375F, 0.75F))
                  .rotateXDegrees(60.0F * lidAngle))
               .translate(0.0F, -0.375F, -0.75F))
            .light(packedLight)
            .renderInto(poseStack, builder);

         for (int offset : Iterate.zeroAndOne) {
            ((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)((SuperByteBuffer)drawer.center()).rotateY((float)rotate)).uncenter())
                  .translate(0.0F, offset / 8.0F, -drawerOffset * 0.175F * (2 - offset)))
               .light(packedLight)
               .renderInto(poseStack, builder);
         }

         poseStack.popPose();
      }
   }
}
