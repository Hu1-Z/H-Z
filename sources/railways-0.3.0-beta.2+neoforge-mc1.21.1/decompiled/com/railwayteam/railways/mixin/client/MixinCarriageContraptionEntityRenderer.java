package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplayHolder;
import com.simibubi.create.content.trains.bogey.BogeyStyle;
import com.simibubi.create.content.trains.bogey.BogeySizes.BogeySize;
import com.simibubi.create.content.trains.bogey.BogeyStyle.SizeRenderer;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntityRenderer;
import net.minecraft.client.renderer.MultiBufferSource;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CarriageContraptionEntityRenderer.class)
public class MixinCarriageContraptionEntityRenderer {
   @WrapOperation(
      method = "lambda$render$1",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/bogey/BogeyStyle;render(Lcom/simibubi/create/content/trains/bogey/BogeySizes$BogeySize;FLcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/MultiBufferSource;IIFLnet/minecraft/nbt/CompoundTag;Z)V"
      )
   )
   private static void updateEntity(
      BogeyStyle instance,
      BogeySize size,
      float partialTick,
      PoseStack poseStack,
      MultiBufferSource buffers,
      int light,
      int overlay,
      float wheelAngle,
      CompoundTag bogeyData,
      boolean inContraption,
      Operation<Void> original,
      CarriageContraptionEntity entity
   ) {
      SizeRenderer renderer = ((AccessorBogeyStyle)instance).getSizeRenderers().get(size);
      if (renderer != null && renderer.renderer() instanceof BogeyDisplayHolder holder) {
         holder.runWithDisplay(display -> {
            if (display instanceof BogeyDisplay.EntityAware entityAware) {
               entityAware.entityUpdate(entity);
            }
         });
      }

      original.call(new Object[]{instance, size, partialTick, poseStack, buffers, light, overlay, wheelAngle, bogeyData, inContraption});
   }
}
