package com.mrh0.createaddition.blocks.servo_motor;

import com.mojang.math.Axis;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual.Context;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.OrientedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import java.util.function.Consumer;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Quaternionf;

public class ServoMotorVisual extends KineticBlockEntityVisual<ServoMotorBlockEntity> implements SimpleDynamicVisual {
   private final OrientedInstance topInstance;
   private final Axis rotationAxis;
   private final Quaternionf blockOrientation;

   public ServoMotorVisual(VisualizationContext context, ServoMotorBlockEntity blockEntity, float partialTick) {
      super(context, blockEntity, partialTick);
      Direction facing = (Direction)this.blockState.getValue(BlockStateProperties.FACING);
      this.rotationAxis = Axis.of(Direction.get(AxisDirection.POSITIVE, facing.getAxis()).step());
      if (facing.getAxis().isHorizontal()) {
         this.blockOrientation = Axis.YP.rotationDegrees(AngleHelper.horizontalAngle(facing.getOpposite()));
      } else {
         this.blockOrientation = new Quaternionf();
      }

      this.blockOrientation.mul(Axis.XP.rotationDegrees(-90.0F - AngleHelper.verticalAngle(facing)));
      this.topInstance = (OrientedInstance)this.instancerProvider()
         .instancer(InstanceTypes.ORIENTED, Models.partial(AllPartialModels.BEARING_TOP))
         .createInstance();
      this.topInstance.position(this.getVisualPosition()).rotation(this.blockOrientation).setChanged();
   }

   public void beginFrame(Context ctx) {
      float interpolatedAngle = ((ServoMotorBlockEntity)this.blockEntity).getInterpolatedAngle(ctx.partialTick() - 1.0F);
      Quaternionf rot = this.rotationAxis.rotationDegrees(interpolatedAngle);
      rot.mul(this.blockOrientation);
      this.topInstance.rotation(rot).setChanged();
   }

   public void update(float pt) {
      this.topInstance.setChanged();
   }

   public void updateLight(float partialTick) {
      this.relight(new FlatLit[]{this.topInstance});
   }

   protected void _delete() {
      this.topInstance.delete();
   }

   public void collectCrumblingInstances(Consumer<Instance> consumer) {
      consumer.accept(this.topInstance);
   }
}
