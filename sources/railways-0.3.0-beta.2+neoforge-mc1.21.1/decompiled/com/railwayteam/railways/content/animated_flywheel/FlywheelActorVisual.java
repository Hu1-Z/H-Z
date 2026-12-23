package com.railwayteam.railways.content.animated_flywheel;

import com.railwayteam.railways.config.CRConfigs;
import com.railwayteam.railways.mixin_interfaces.IDistanceTravelled;
import com.simibubi.create.AllPartialModels;
import com.simibubi.create.content.contraptions.behaviour.MovementContext;
import com.simibubi.create.content.contraptions.render.ActorVisual;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.trains.entity.CarriageContraption;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.simibubi.create.foundation.virtualWorld.VirtualRenderWorld;
import dev.engine_room.flywheel.api.instance.Instancer;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import net.createmod.catnip.animation.AnimationTickHolder;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.joml.Matrix4f;
import org.joml.Quaternionf;

class FlywheelActorVisual extends ActorVisual {
   private static final double FLYWHEEL_DIAMETER = 2.8125;
   private final RotatingInstance shaft;
   private final TransformedInstance wheel;
   private final Matrix4f baseTransform;
   private float angle;
   private float lastRenderTime;

   FlywheelActorVisual(VisualizationContext visualizationContext, VirtualRenderWorld simulationWorld, MovementContext context) {
      super(visualizationContext, simulationWorld, context);
      BlockState state = context.state;
      BlockPos localPos = context.localPos;
      Axis axis = (Axis)state.getValue(BlockStateProperties.AXIS);
      Instancer<RotatingInstance> shaftInstancer = this.instancerProvider.instancer(AllInstanceTypes.ROTATING, Models.partial(AllPartialModels.SHAFT));
      this.shaft = (RotatingInstance)shaftInstancer.createInstance();
      this.shaft
         .setRotationAxis(axis)
         .setRotationOffset(KineticBlockEntityVisual.rotationOffset(state, axis, localPos))
         .setPosition(localPos)
         .light(this.localBlockLight(), 0)
         .setChanged();
      Instancer<TransformedInstance> wheelInstancer = this.instancerProvider.instancer(InstanceTypes.TRANSFORMED, Models.partial(AllPartialModels.FLYWHEEL));
      this.wheel = (TransformedInstance)wheelInstancer.createInstance();
      Direction facing = Direction.fromAxisAndDirection(axis, AxisDirection.POSITIVE);
      ((TransformedInstance)((TransformedInstance)this.wheel.setIdentityTransform().translate(localPos)).center())
         .rotate(new Quaternionf().rotateTo(0.0F, 1.0F, 0.0F, facing.getStepX(), facing.getStepY(), facing.getStepZ()));
      this.baseTransform = new Matrix4f(this.wheel.pose);
      this.lastRenderTime = Float.NaN;
      this.applyWheelAngle(0.0F);
   }

   public void beginFrame() {
      float renderTime = AnimationTickHolder.getRenderTime();
      if (Float.isNaN(this.lastRenderTime)) {
         this.lastRenderTime = renderTime;
      }

      float deltaTicks = renderTime - this.lastRenderTime;
      this.lastRenderTime = renderTime;
      if (deltaTicks < 0.0F) {
         deltaTicks = 0.0F;
      }

      float speedMultiplier = CRConfigs.client().flywheelSpeedMultiplier.getF();
      float rpm = this.computeRpm() * speedMultiplier;
      float degreesPerTick = rpm * 360.0F / 1200.0F;
      this.angle = (this.angle + degreesPerTick * deltaTicks) % 360.0F;
      this.shaft.setRotationalSpeed(rpm).setChanged();
      this.applyWheelAngle(this.angle);
   }

   private float computeRpm() {
      if (!(Boolean)CRConfigs.client().animatedFlywheels.get()) {
         return 0.0F;
      }

      if (this.context.contraption instanceof CarriageContraption carriageContraption) {
         if (!(carriageContraption.entity instanceof CarriageContraptionEntity carriageContraptionEntity)) {
            return 0.0F;
         } else {
            Axis axis = (Axis)this.context.state.getValue(BlockStateProperties.AXIS);
            if (axis.isVertical()) {
               return 0.0F;
            }

            Direction assemblyDirection = carriageContraption.getAssemblyDirection();
            if (assemblyDirection.getAxis() == axis) {
               return 0.0F;
            }

            double distancePerTick = ((IDistanceTravelled)carriageContraptionEntity).railways$getDistanceTravelled();
            double circumference = 8.835729338221293;
            double rpm = distancePerTick / circumference * 1200.0;
            if (assemblyDirection == Direction.SOUTH || assemblyDirection == Direction.WEST) {
               rpm = -rpm;
            }

            return !Double.isFinite(rpm) ? 0.0F : (float)rpm;
         }
      } else {
         return 0.0F;
      }
   }

   private void applyWheelAngle(float angleDegrees) {
      ((TransformedInstance)this.wheel.setTransform(this.baseTransform).rotateY(AngleHelper.rad(angleDegrees)).uncenter())
         .light(this.localBlockLight(), 0)
         .setChanged();
   }

   protected void _delete() {
      this.shaft.delete();
      this.wheel.delete();
   }
}
