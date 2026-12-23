package com.railwayteam.railways.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplayHolder;
import com.simibubi.create.content.contraptions.render.ContraptionVisual;
import com.simibubi.create.content.trains.bogey.BogeyVisual;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageContraptionVisual;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import net.minecraft.nbt.CompoundTag;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(CarriageContraptionVisual.class)
public abstract class MixinCarriageContraptionVisual extends ContraptionVisual<CarriageContraptionEntity> {
   private MixinCarriageContraptionVisual(VisualizationContext ctx, CarriageContraptionEntity entity, float partialTick) {
      super(ctx, entity, partialTick);
   }

   @WrapOperation(
      method = "animate",
      at = @At(
         value = "INVOKE",
         target = "Lcom/simibubi/create/content/trains/bogey/BogeyVisual;update(Lnet/minecraft/nbt/CompoundTag;FLcom/mojang/blaze3d/vertex/PoseStack;)V"
      )
   )
   private void updateEntity(BogeyVisual instance, CompoundTag compoundTag, float v, PoseStack poseStack, Operation<Void> original) {
      if (instance instanceof BogeyDisplayHolder holder) {
         holder.runWithDisplay(display -> {
            if (display instanceof BogeyDisplay.EntityAware entityAware) {
               entityAware.entityUpdate((CarriageContraptionEntity)this.entity);
            }
         });
      }

      original.call(new Object[]{instance, compoundTag, v, poseStack});
   }
}
