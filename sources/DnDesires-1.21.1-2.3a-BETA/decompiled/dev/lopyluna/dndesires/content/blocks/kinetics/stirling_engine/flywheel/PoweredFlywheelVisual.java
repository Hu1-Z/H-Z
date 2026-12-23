package dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine.flywheel;

import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual.Context;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import java.util.function.Consumer;
import net.minecraft.core.Direction.Axis;

public class PoweredFlywheelVisual extends KineticBlockEntityVisual<PoweredFlywheelBE> implements SimpleDynamicVisual {
   protected final RotatingInstance shaft;
   protected float lastAngle = Float.NaN;

   public PoweredFlywheelVisual(VisualizationContext context, PoweredFlywheelBE blockEntity, float partialTick) {
      super(context, blockEntity, partialTick);
      Axis axis = this.rotationAxis();
      this.shaft = (RotatingInstance)this.instancerProvider().instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT)).createInstance();
      this.shaft.setup((KineticBlockEntity)this.blockEntity).setPosition(this.getVisualPosition()).rotateToFace(axis).setChanged();
   }

   public void beginFrame(Context ctx) {
      float partialTicks = ctx.partialTick();
      float speed = ((PoweredFlywheelBE)this.blockEntity).visualSpeed.getValue(partialTicks) * 3.0F / 10.0F;
      float angle = ((PoweredFlywheelBE)this.blockEntity).angle + speed * partialTicks;
      if (!(Math.abs(angle - this.lastAngle) < 0.001)) {
         this.lastAngle = angle;
      }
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
