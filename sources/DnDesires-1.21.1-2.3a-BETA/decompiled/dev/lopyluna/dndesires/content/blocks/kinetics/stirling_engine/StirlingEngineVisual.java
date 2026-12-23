package dev.lopyluna.dndesires.content.blocks.kinetics.stirling_engine;

import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visual.DynamicVisual.Context;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.Models;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import dev.engine_room.flywheel.lib.visual.SimpleDynamicVisual;
import dev.lopyluna.dndesires.register.client.DesiresPartialModels;
import java.util.Objects;
import java.util.function.Consumer;
import net.createmod.catnip.math.AngleHelper;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.util.Mth;
import org.jetbrains.annotations.Nullable;

public class StirlingEngineVisual extends AbstractBlockEntityVisual<StirlingEngineBE> implements SimpleDynamicVisual {
   protected TransformedInstance piston;
   protected TransformedInstance linkage;
   private Float lastAngle = Float.NaN;
   protected TransformedInstance frame;

   public StirlingEngineVisual(VisualizationContext ctx, StirlingEngineBE blockEntity, float partialTick) {
      super(ctx, blockEntity, partialTick);
      this.piston = (TransformedInstance)this.instancerProvider()
         .instancer(InstanceTypes.TRANSFORMED, Models.partial(DesiresPartialModels.ENGINE_PISTON))
         .createInstance();
      this.linkage = (TransformedInstance)this.instancerProvider()
         .instancer(InstanceTypes.TRANSFORMED, Models.partial(DesiresPartialModels.ENGINE_LINKAGE))
         .createInstance();
      this.animate();
      Direction facing = (Direction)this.blockState.getValue(StirlingEngineBlock.FACING);
      float angle = AngleHelper.rad(AngleHelper.horizontalAngle(facing));
      this.frame = (TransformedInstance)this.instancerProvider()
         .instancer(InstanceTypes.TRANSFORMED, Models.partial(DesiresPartialModels.FRAME))
         .createInstance();
      ((TransformedInstance)((TransformedInstance)((TransformedInstance)this.frame.setIdentityTransform().translate(this.getVisualPosition()))
               .nudge(this.pos.hashCode()))
            .rotateCentered(angle, Direction.UP))
         .translate(0.0F, 0.0F, -1.0F);
   }

   public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
      consumer.accept(this.piston);
      consumer.accept(this.linkage);
      consumer.accept(this.frame);
   }

   public void updateLight(float partialTick) {
      this.relight(new FlatLit[]{this.piston, this.linkage, this.frame});
   }

   protected void _delete() {
      this.piston.delete();
      this.linkage.delete();
      this.frame.delete();
   }

   public void beginFrame(Context ctx) {
      this.animate();
   }

   private void animate() {
      Float angle = ((StirlingEngineBE)this.blockEntity).getTargetAngle();
      if (!Objects.equals(angle, this.lastAngle)) {
         this.lastAngle = angle;
         if (angle == null) {
            this.piston.setVisible(false);
            this.linkage.setVisible(false);
         } else {
            this.piston.setVisible(true);
            this.linkage.setVisible(true);
            Direction facing = StirlingEngineBlock.getFacing(this.blockState);
            Axis facingAxis = facing.getAxis();
            boolean roll90 = !facingAxis.isHorizontal();
            float sine = Mth.sin(angle);
            float sine2 = Mth.sin(angle - (float) (Math.PI / 2));
            float piston = (1.0F - sine) / 4.0F * 24.0F / 16.0F;
            this.transformed(this.piston, facing, roll90).translate(0.0F, piston, 0.0F).setChanged();
            ((TransformedInstance)((TransformedInstance)((TransformedInstance)this.transformed(this.linkage, facing, roll90).center())
                     .translate(0.0F, 1.0F, 0.0F)
                     .uncenter())
                  .translate(0.0F, piston, 0.0F)
                  .translate(0.0F, 0.25F, 0.5F)
                  .rotateXDegrees(sine2 * 23.0F))
               .translate(0.0F, -0.25F, -0.5F)
               .setChanged();
         }
      }
   }

   protected TransformedInstance transformed(TransformedInstance modelData, Direction facing, boolean roll90) {
      return (TransformedInstance)((TransformedInstance)((TransformedInstance)((TransformedInstance)((TransformedInstance)((TransformedInstance)modelData.setIdentityTransform()
                        .translate(this.getVisualPosition()))
                     .center())
                  .rotateYDegrees(AngleHelper.horizontalAngle(facing)))
               .rotateXDegrees(AngleHelper.verticalAngle(facing) + 90.0F))
            .rotateYDegrees(roll90 ? -90.0F : 0.0F))
         .uncenter();
   }
}
