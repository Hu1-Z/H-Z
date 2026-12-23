package com.copycatsplus.copycats.content.copycat.cogwheel;

import com.copycatsplus.copycats.CCCopycatPartialModels;
import com.copycatsplus.copycats.content.copycat.shaft.CopycatShaftBlock;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.CopycatInstance;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.CopycatInstanceManager;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.ICopycatPartialModel;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.KineticCopycatRenderData;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.KineticCopycatRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.content.kinetics.simpleRelays.ICogWheel;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;

public class CopycatCogWheelVisual extends KineticBlockEntityVisual<CopycatCogWheelBlockEntity> {
   protected Direction from;
   protected CopycatInstanceManager<CopycatCogWheelBlockEntity, RotatingInstance> instances;

   public CopycatCogWheelVisual(VisualizationContext context, CopycatCogWheelBlockEntity blockEntity, float partialTick) {
      this(
         context,
         blockEntity,
         partialTick,
         Direction.fromAxisAndDirection((Axis)blockEntity.getBlockState().getValue(CopycatShaftBlock.AXIS), AxisDirection.POSITIVE)
      );
   }

   public CopycatCogWheelVisual(VisualizationContext context, CopycatCogWheelBlockEntity blockEntity, float partialTick, Direction from) {
      super(context, blockEntity, partialTick);
      this.from = from;
      this.instances = new CopycatInstanceManager<CopycatCogWheelBlockEntity, RotatingInstance>(
         this, blockEntity, new String[]{CopycatCogWheelBlock.Part.SHAFT.getSerializedName(), CopycatCogWheelBlock.Part.COGWHEEL.getSerializedName()}
      ) {
         @Override
         public void updateInstance(CopycatInstance<RotatingInstance> instance) {
            ((RotatingInstance)instance.instance()).setup((KineticBlockEntity)this.blockEntity).setChanged();
         }

         @Override
         public CopycatInstance<RotatingInstance> createInstance(String key) {
            ICopycatPartialModel partialModel;
            if (key.equals(CopycatCogWheelBlock.Part.SHAFT.getSerializedName())) {
               partialModel = CCCopycatPartialModels.SHAFT;
            } else {
               partialModel = ICogWheel.isLargeCog(this.blockEntity.getBlockState()) ? CCCopycatPartialModels.LARGE_COGWHEEL : CCCopycatPartialModels.COGWHEEL;
            }

            return CopycatInstance.of(
               KineticCopycatRenderData.of(partialModel, this.blockEntity, key),
               ((RotatingInstance)CopycatCogWheelVisual.this.instancerProvider()
                     .instancer(AllInstanceTypes.ROTATING, KineticCopycatRenderer.getInstancedModel(partialModel, this.blockEntity, key))
                     .createInstance())
                  .rotateToFace(from, CopycatCogWheelVisual.this.rotationAxis())
                  .setup((KineticBlockEntity)this.blockEntity)
                  .setPosition(CopycatCogWheelVisual.this.getVisualPosition())
            );
         }
      };
   }

   public void update(float pt) {
      this.instances.update(pt);
   }

   public void updateLight(float partialTick) {
      this.instances.forEach(i -> this.relight(new FlatLit[]{(FlatLit)i.instance()}));
   }

   protected void _delete() {
      this.instances.forEach(i -> ((RotatingInstance)i.instance()).delete());
   }

   public void collectCrumblingInstances(Consumer<Instance> consumer) {
      this.instances.forEach(i -> consumer.accept(i.instance()));
   }
}
