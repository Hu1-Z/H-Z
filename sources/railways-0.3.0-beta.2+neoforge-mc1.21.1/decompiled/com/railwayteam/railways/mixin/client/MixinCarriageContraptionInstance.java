package com.railwayteam.railways.mixin.client;

import com.railwayteam.railways.mixin_interfaces.IUpdateCount;
import com.simibubi.create.content.contraptions.render.ContraptionVisual;
import com.simibubi.create.content.trains.bogey.BogeyVisual;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.content.trains.entity.CarriageContraptionVisual;
import dev.engine_room.flywheel.api.visual.DynamicVisual.Context;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(CarriageContraptionVisual.class)
public abstract class MixinCarriageContraptionInstance extends ContraptionVisual<CarriageContraptionEntity> implements IUpdateCount {
   @Unique
   private int railways$updateCount = 0;
   @Shadow(remap = false)
   private int numBogeys;
   @Shadow(remap = false)
   private BogeyVisual[] visuals;

   public MixinCarriageContraptionInstance(VisualizationContext ctx, CarriageContraptionEntity entity, float partialTick) {
      super(ctx, entity, partialTick);
   }

   @Override
   public int railways$getUpdateCount() {
      return this.railways$updateCount;
   }

   @Override
   public void railways$fromParent(IUpdateCount parent) {
      this.railways$updateCount = parent.railways$getUpdateCount();
   }

   @Override
   public void railways$markUpdate() {
      this.railways$updateCount++;
   }

   @Inject(method = "beginFrame", at = @At("HEAD"), remap = false)
   private void railways$refreshBogeys(Context context, CallbackInfo ci) {
      if (IUpdateCount.outOfSync(this, (IUpdateCount)this.entity)) {
         if (this.visuals != null) {
            for (int i = 0; i < this.visuals.length; i++) {
               BogeyVisual visual = this.visuals[i];
               if (visual != null) {
                  visual.delete();
                  this.visuals[i] = null;
               }
            }
         }

         this.numBogeys = 0;
         this.railways$fromParent((IUpdateCount)this.entity);
      }
   }
}
