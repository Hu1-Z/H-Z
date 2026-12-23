package dev.lopyluna.dndesires.content.blocks.kinetics.cog_crank;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual.Context;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Quaternionf;

public class CogCrankVisual extends KineticBlockEntityVisual<CogCrankBE> implements SimpleDynamicVisual {
   private final RotatingInstance rotatingModel;
   private final TransformedInstance crank;

   public CogCrankVisual(VisualizationContext modelManager, CogCrankBE be, float partialTick) {
      super(modelManager, be, partialTick);
      boolean isLarge = be.isLarge();
      this.crank = (TransformedInstance)this.instancerProvider()
         .instancer(InstanceTypes.TRANSFORMED, Models.partial(DesiresPartialModels.COG_CRANK_HANDLE))
         .createInstance();
      this.rotateCrank(partialTick);
      this.rotatingModel = (RotatingInstance)this.instancerProvider()
         .instancer(AllInstanceTypes.ROTATING, Models.partial(isLarge ? AllPartialModels.SHAFTLESS_LARGE_COGWHEEL : AllPartialModels.SHAFTLESS_COGWHEEL))
         .createInstance();
      this.rotatingModel
         .setup((KineticBlockEntity)this.blockEntity)
         .setPosition(this.getVisualPosition())
         .rotateToFace((Axis)this.blockState.getValue(BlockStateProperties.AXIS))
         .setChanged();
   }

   public void beginFrame(Context ctx) {
      this.rotateCrank(ctx.partialTick());
   }

   private void rotateCrank(float pt) {
      Axis axis = (Axis)this.blockState.getValue(BlockStateProperties.AXIS);
      Direction facing = Direction.get(AxisDirection.POSITIVE, axis);
      float angle = ((CogCrankBE)this.blockEntity).getIndependentAngle(pt);
      ((TransformedInstance)((TransformedInstance)((TransformedInstance)((TransformedInstance)this.crank
                     .setIdentityTransform()
                     .translate(this.getVisualPosition()))
                  .center())
               .rotate(angle, facing))
            .rotate(new Quaternionf().rotateTo(0.0F, 0.0F, -1.0F, facing.getStepX(), facing.getStepY(), facing.getStepZ()))
            .uncenter())
         .setChanged();
   }

   protected void _delete() {
      this.crank.delete();
      this.rotatingModel.delete();
   }

   public void update(float pt) {
      this.rotatingModel.setup((KineticBlockEntity)this.blockEntity).setChanged();
   }

   public void updateLight(float partialTick) {
      this.relight(new FlatLit[]{this.crank, this.rotatingModel});
   }

   public void collectCrumblingInstances(Consumer<Instance> consumer) {
      consumer.accept(this.crank);
      consumer.accept(this.rotatingModel);
   }
}
