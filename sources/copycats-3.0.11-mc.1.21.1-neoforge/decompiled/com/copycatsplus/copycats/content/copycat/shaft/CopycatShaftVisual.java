package com.copycatsplus.copycats.content.copycat.shaft;

import com.copycatsplus.copycats.CCCopycatPartialModels;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.CopycatInstance;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.CopycatInstanceManager;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.KineticCopycatRenderData;
import com.copycatsplus.copycats.foundation.copycat.model.kinetic.KineticCopycatRenderer;
import com.simibubi.create.content.kinetics.base.KineticBlockEntity;
import com.simibubi.create.content.kinetics.base.KineticBlockEntityVisual;
import com.simibubi.create.content.kinetics.base.RotatingInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.FlatLit;
import dev.engine_room.flywheel.lib.visual.AbstractBlockEntityVisual;
import java.util.function.Consumer;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.core.Direction.AxisDirection;

public class CopycatShaftVisual extends KineticBlockEntityVisual<CopycatShaftBlockEntity> {
   protected Direction from;
   protected CopycatInstanceManager<CopycatShaftBlockEntity, RotatingInstance> instances;

   public CopycatShaftVisual(VisualizationContext context, CopycatShaftBlockEntity blockEntity, float partialTick) {
      this(
         context,
         blockEntity,
         partialTick,
         Direction.fromAxisAndDirection((Axis)blockEntity.getBlockState().getValue(CopycatShaftBlock.AXIS), AxisDirection.POSITIVE)
      );
   }

   public CopycatShaftVisual(VisualizationContext context, CopycatShaftBlockEntity blockEntity, float partialTick, Direction from) {
      super(context, blockEntity, partialTick);
      this.from = from;
      this.instances = new CopycatInstanceManager<CopycatShaftBlockEntity, RotatingInstance>(this, blockEntity, new String[]{"material"}) {
         @Override
         public void updateInstance(CopycatInstance<RotatingInstance> instance) {
            ((RotatingInstance)instance.instance()).setup((KineticBlockEntity)this.blockEntity).setChanged();
         }

         @Override
         public CopycatInstance<RotatingInstance> createInstance(String key) {
            return CopycatInstance.of(
               KineticCopycatRenderData.of(CCCopycatPartialModels.SHAFT, this.blockEntity),
               ((RotatingInstance)CopycatShaftVisual.this.instancerProvider()
                     .instancer(AllInstanceTypes.ROTATING, KineticCopycatRenderer.getInstancedModel(CCCopycatPartialModels.SHAFT, this.blockEntity))
                     .createInstance())
                  .rotateToFace(from, CopycatShaftVisual.this.rotationAxis())
                  .setup((KineticBlockEntity)this.blockEntity)
                  .setPosition(CopycatShaftVisual.this.getVisualPosition())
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
