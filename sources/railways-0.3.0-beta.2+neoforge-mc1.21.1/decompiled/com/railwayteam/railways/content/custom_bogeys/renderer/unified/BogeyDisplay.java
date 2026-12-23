package com.railwayteam.railways.content.custom_bogeys.renderer.unified;

import com.railwayteam.railways.content.custom_bogeys.renderer.unified.impl.UnifiedBogeyRenderer;
import com.railwayteam.railways.content.custom_bogeys.renderer.unified.impl.UnifiedBogeyVisual;
import com.simibubi.create.content.trains.bogey.BogeyRenderer;
import com.simibubi.create.content.trains.bogey.BogeyVisualizer;
import com.simibubi.create.content.trains.bogey.BogeyStyle.SizeRenderer;
import com.simibubi.create.content.trains.entity.CarriageContraptionEntity;
import net.minecraft.nbt.CompoundTag;
import org.jetbrains.annotations.Nullable;
import org.jetbrains.annotations.ApiStatus.NonExtendable;

public interface BogeyDisplay {
   void update(CompoundTag var1, float var2);

   static SizeRenderer createSizeRenderer(BogeyDisplay.Factory factory) {
      return new SizeRenderer(new UnifiedBogeyRenderer(factory), UnifiedBogeyVisual.create(factory));
   }

   static SizeRenderer createSizeRenderer(BogeyDisplay.SimpleFactory factory) {
      return new SizeRenderer(new UnifiedBogeyRenderer(factory), UnifiedBogeyVisual.create(factory));
   }

   interface EntityAware extends BogeyDisplay {
      void entityUpdate(CarriageContraptionEntity var1);
   }

   @FunctionalInterface
   interface Factory {
      BogeyDisplay create(ElementProvider<?> var1, boolean var2);

      @Nullable
      default BogeyRenderer createCustomRenderer() {
         return null;
      }

      @Nullable
      default BogeyVisualizer createCustomVisualizer() {
         return null;
      }
   }

   @FunctionalInterface
   interface SimpleFactory extends BogeyDisplay.Factory {
      BogeyDisplay create(ElementProvider<?> var1);

      @NonExtendable
      @Override
      default BogeyDisplay create(ElementProvider<?> prov, boolean inContraption) {
         return this.create(prov);
      }
   }
}
