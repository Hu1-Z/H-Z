package com.mrh0.createaddition.blocks.rolling_mill;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.model.Models;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import org.jetbrains.annotations.Nullable;

public class RollingMillVisual extends KineticBlockEntityVisual<RollingMillBlockEntity> {
   protected RotatingInstance rotatingModel1;
   protected RotatingInstance rotatingModel2;

   public RollingMillVisual(VisualizationContext context, RollingMillBlockEntity blockEntity, float partialTick) {
      super(context, blockEntity, partialTick);
      Direction direction = (Direction)this.blockState.getValue(RollingMillBlock.HORIZONTAL_FACING);
      Axis axis = direction.getAxis();
      Instancer<RotatingInstance> instancer = this.instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT));
      this.rotatingModel1 = ((RotatingInstance)instancer.createInstance()).rotateToFace(Direction.UP, axis);
      this.rotatingModel2 = ((RotatingInstance)instancer.createInstance()).rotateToFace(Direction.UP, axis);
      this.rotatingModel1.setup(blockEntity, axis).setPosition(this.getVisualPosition()).setChanged();
      this.rotatingModel2
         .setup(blockEntity, axis)
         .setPosition(this.getVisualPosition())
         .nudge(0.0F, 0.25F, 0.0F)
         .setRotationalSpeed(-blockEntity.getSpeed() * partialTick * 8.0F)
         .setChanged();
   }

   public void update(float v) {
      Direction direction = (Direction)this.blockState.getValue(RollingMillBlock.HORIZONTAL_FACING);
      Axis axis = direction.getAxis();
      this.rotatingModel1.setup((KineticBlockEntity)this.blockEntity, axis, ((RollingMillBlockEntity)this.blockEntity).getSpeed()).setChanged();
      this.rotatingModel2.setup((KineticBlockEntity)this.blockEntity, axis, -((RollingMillBlockEntity)this.blockEntity).getSpeed()).setChanged();
   }

   public void updateLight(float v) {
      this.relight(this.pos, new FlatLit[]{this.rotatingModel1, this.rotatingModel2});
   }

   public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
      consumer.accept(this.rotatingModel1);
      consumer.accept(this.rotatingModel2);
   }

   protected void _delete() {
      this.rotatingModel1.delete();
      this.rotatingModel2.delete();
   }
}
