package com.railwayteam.railways.content.custom_bogeys.renderer.unified.impl;

import com.mojang.blaze3d.vertex.PoseStack;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplay;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.BogeyDisplayHolder;
import com.simibubi.create.content.trains.bogey.BogeyVisual;
import com.simibubi.create.content.trains.bogey.BogeyVisualizer;
import dev.engine_room.flywheel.api.instance.Instance;
import dev.engine_room.flywheel.api.visualization.VisualizationContext;
import dev.engine_room.flywheel.lib.instance.TransformedInstance;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.Internal;

@Internal
public class UnifiedBogeyVisual implements BogeyVisual, BogeyDisplayHolder {
   private final BogeyDisplay display;
   private final List<TransformedInstance> instances = new ArrayList<>();
   @Nullable
   private final BogeyVisual customVisual;

   public static BogeyVisualizer create(BogeyDisplay.Factory factory) {
      return (ctx, partialTick, inContraption) -> new UnifiedBogeyVisual(ctx, partialTick, inContraption, factory);
   }

   private UnifiedBogeyVisual(VisualizationContext ctx, float partialTick, boolean inContraption, BogeyDisplay.Factory displayFactory) {
      VisualElementProvider prov = new VisualElementProvider(ctx, this.instances);
      this.display = displayFactory.create(prov, inContraption);
      prov.freeze();
      BogeyVisualizer customVisualizer = displayFactory.createCustomVisualizer();
      if (customVisualizer != null) {
         this.customVisual = customVisualizer.createVisual(ctx, partialTick, inContraption);
      } else {
         this.customVisual = null;
      }
   }

   @Override
   public void runWithDisplay(Consumer<BogeyDisplay> consumer) {
      consumer.accept(this.display);
      if (this.customVisual instanceof BogeyDisplayHolder customDisplayHolder) {
         customDisplayHolder.runWithDisplay(consumer);
      }
   }

   public void update(CompoundTag bogeyData, float wheelAngle, PoseStack poseStack) {
      for (TransformedInstance i : this.instances) {
         i.setTransform(poseStack);
      }

      this.display.update(bogeyData, wheelAngle);

      for (TransformedInstance i : this.instances) {
         i.setChanged();
      }

      if (this.customVisual != null) {
         this.customVisual.update(bogeyData, wheelAngle, poseStack);
      }
   }

   public void hide() {
      for (TransformedInstance i : this.instances) {
         i.setZeroTransform().setChanged();
      }

      if (this.customVisual != null) {
         this.customVisual.hide();
      }
   }

   public void updateLight(int packedLight) {
      for (TransformedInstance i : this.instances) {
         i.light(packedLight).setChanged();
      }

      if (this.customVisual != null) {
         this.customVisual.updateLight(packedLight);
      }
   }

   public void collectCrumblingInstances(Consumer<@Nullable Instance> consumer) {
      for (TransformedInstance i : this.instances) {
         consumer.accept(i);
      }

      if (this.customVisual != null) {
         this.customVisual.collectCrumblingInstances(consumer);
      }
   }

   public void delete() {
      for (TransformedInstance i : this.instances) {
         i.delete();
      }

      this.instances.clear();
      if (this.customVisual != null) {
         this.customVisual.delete();
      }
   }
}
