package com.mrh0.createaddition.blocks.electric_pump;

import com.mrh0.createaddition.index.CAPartials;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual.Context;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import java.util.function.Consumer;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.minecraft.core.Direction;
import org.joml.Quaternionf;

public class ElectricPumpVisual extends AbstractBlockEntityVisual<ElectricPumpBlockEntity> implements SimpleDynamicVisual {
   private final TransformedInstance[] partials = new TransformedInstance[ElectricPumpBlockEntity.PARTIAL_OFFSETS.length];

   public ElectricPumpVisual(VisualizationContext context, ElectricPumpBlockEntity blockEntity, float partialTick) {
      super(context, blockEntity, partialTick);

      for (int i = 0; i < this.partials.length; i++) {
         this.partials[i] = (TransformedInstance)this.instancerProvider()
            .instancer(InstanceTypes.TRANSFORMED, Models.partial(CAPartials.ELECTRIC_PUMP_PARTIAL))
            .createInstance();
      }

      this.animatePartials(partialTick);
   }

   public void beginFrame(Context ctx) {
      this.animatePartials(ctx.partialTick());
   }

   private void animatePartials(float partialTick) {
      float renderTime = AnimationTickHolder.getRenderTime(((ElectricPumpBlockEntity)this.blockEntity).getLevel());
      Direction facing = (Direction)((ElectricPumpBlockEntity)this.blockEntity).getBlockState().getValue(ElectricPumpBlock.FACING);
      Quaternionf rotation = ElectricPumpBlockEntity.getFacingRotation(facing);

      for (int i = 0; i < this.partials.length; i++) {
         float[] offset = ElectricPumpBlockEntity.PARTIAL_OFFSETS[i];
         float scale = ElectricPumpBlockEntity.getPulseScale(
            ((ElectricPumpBlockEntity)this.blockEntity).isActive(),
            ((ElectricPumpBlockEntity)this.blockEntity).getPumpSpeed(),
            renderTime,
            ElectricPumpBlockEntity.PARTIAL_PHASE_OFFSETS[i]
         );
         ((TransformedInstance)((TransformedInstance)((TransformedInstance)this.partials[i].setIdentityTransform().translate(this.getVisualPosition()))
                  .rotateCentered(rotation))
               .translate(offset[0], offset[1], offset[2])
               .scale(scale))
            .setChanged();
      }
   }

   public void updateLight(float partialTick) {
      this.relight(this.partials);
   }

   protected void _delete() {
      for (TransformedInstance partial : this.partials) {
         partial.delete();
      }
   }

   public void collectCrumblingInstances(Consumer<Instance> consumer) {
      for (TransformedInstance partial : this.partials) {
         consumer.accept(partial);
      }
   }
}
