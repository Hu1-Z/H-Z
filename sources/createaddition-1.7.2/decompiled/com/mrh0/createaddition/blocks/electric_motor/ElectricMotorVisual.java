package com.mrh0.createaddition.blocks.electric_motor;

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
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class ElectricMotorVisual extends KineticBlockEntityVisual<ElectricMotorBlockEntity> {
   protected final RotatingInstance shaft;

   public ElectricMotorVisual(VisualizationContext context, ElectricMotorBlockEntity blockEntity, float partialTick) {
      super(context, blockEntity, partialTick);
      Direction facing = (Direction)this.blockState.getValue(BlockStateProperties.FACING);
      Instancer<RotatingInstance> instancer = this.instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT_HALF));
      this.shaft = ((RotatingInstance)instancer.createInstance())
         .rotateToFace(Direction.SOUTH, facing)
         .setup(blockEntity)
         .setPosition(this.getVisualPosition());
      this.shaft.setChanged();
   }

   public void update(float pt) {
      this.shaft.setup((KineticBlockEntity)this.blockEntity).setChanged();
   }

   public void updateLight(float partialTick) {
      this.relight(new FlatLit[]{this.shaft});
   }

   protected void _delete() {
      this.shaft.delete();
   }

   public void collectCrumblingInstances(Consumer<Instance> consumer) {
      consumer.accept(this.shaft);
   }
}
