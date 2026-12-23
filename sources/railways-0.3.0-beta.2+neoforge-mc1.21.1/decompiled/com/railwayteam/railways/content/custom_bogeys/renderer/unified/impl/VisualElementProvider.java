package com.railwayteam.railways.content.custom_bogeys.renderer.unified.impl;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ElementProvider;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.ScrollHandle;
import com.simibubi.create.content.processing.burner.ScrollTransformedInstance;
import com.simibubi.create.foundation.render.AllInstanceTypes;
import com.simibubi.create.foundation.render.SpecialModels;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.InstanceTypes;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import dev.engine_room.flywheel.lib.model.baked.PartialModel;
import dev.engine_room.flywheel.lib.transform.Affine;
import java.util.Arrays;
import java.util.List;
import net.createmod.catnip.data.Pair;
import net.createmod.catnip.render.SpriteShiftEntry;
import org.jetbrains.annotations.NotNull;

class VisualElementProvider implements ElementProvider<TransformedInstance> {
   private static final Affine<TransformedInstance>[] EMPTY = new Affine[0];
   private VisualizationContext ctx;
   private final List<TransformedInstance> instances;

   VisualElementProvider(VisualizationContext ctx, List<TransformedInstance> instances) {
      this.ctx = ctx;
      this.instances = instances;
   }

   @NotNull
   @Override
   public Affine<TransformedInstance> create(@NotNull PartialModel model) {
      if (this.ctx == null) {
         throw new IllegalStateException("Cannot create elements after build");
      }

      TransformedInstance instance = (TransformedInstance)this.ctx
         .instancerProvider()
         .instancer(InstanceTypes.TRANSFORMED, SpecialModels.smoothLit(model))
         .createInstance();
      this.instances.add(instance);
      return instance;
   }

   @NotNull
   @Override
   public Affine<TransformedInstance>[] create(@NotNull PartialModel model, int count) {
      if (this.ctx == null) {
         throw new IllegalStateException("Cannot create elements after build");
      }

      if (count == 0) {
         return EMPTY;
      }

      TransformedInstance[] result = new TransformedInstance[count];
      this.ctx.instancerProvider().instancer(InstanceTypes.TRANSFORMED, SpecialModels.smoothLit(model)).createInstances(result);
      this.instances.addAll(Arrays.asList(result));
      return result;
   }

   @NotNull
   @Override
   public Pair<Affine<TransformedInstance>, ScrollHandle> createScrolling(@NotNull PartialModel model, @NotNull SpriteShiftEntry shift) {
      if (this.ctx == null) {
         throw new IllegalStateException("Cannot create elements after build");
      }

      ScrollTransformedInstance result = ((ScrollTransformedInstance)this.ctx
            .instancerProvider()
            .instancer(AllInstanceTypes.SCROLLING_TRANSFORMED, SpecialModels.smoothLit(model))
            .createInstance())
         .setSpriteShift(shift);
      this.instances.add(result);
      return Pair.of(result, new VisualElementProvider.VisualScrollHandle(result));
   }

   @Override
   public void freeze() {
      this.ctx = null;
   }

   private record VisualScrollHandle(ScrollTransformedInstance instance) implements ScrollHandle {
      @Override
      public void scroll(float shiftV) {
         this.instance.offset(0.0F, shiftV);
      }
   }
}
