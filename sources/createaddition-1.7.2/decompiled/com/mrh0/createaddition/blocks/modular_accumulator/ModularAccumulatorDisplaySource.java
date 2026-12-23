package com.mrh0.createaddition.blocks.modular_accumulator;

import com.mrh0.createaddition.util.Util;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.PercentOrProgressBarDisplaySource;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import java.util.List;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import org.jetbrains.annotations.Nullable;

public class ModularAccumulatorDisplaySource extends PercentOrProgressBarDisplaySource {
   protected MutableComponent formatNumeric(DisplayLinkContext context, Float currentLevel) {
      int mode = this.getMode(context);
      return mode == 1 ? super.formatNumeric(context, currentLevel) : Util.getTextComponent(Math.round(currentLevel), "fe");
   }

   private int getMode(DisplayLinkContext context) {
      return context.sourceConfig().getInt("Mode");
   }

   @Nullable
   protected Float getProgress(DisplayLinkContext context) {
      if (context.getSourceBlockEntity() instanceof ModularAccumulatorBlockEntity be) {
         ModularAccumulatorBlockEntity var5 = be.getControllerBE();
         if (var5 == null) {
            return null;
         }

         float capacity = var5.energyCapability.getMaxEnergyStored();
         float stored = var5.energyCapability.getEnergyStored();
         if (capacity == 0.0F) {
            return 0.0F;
         }

         return switch (this.getMode(context)) {
            case 0, 1 -> stored / capacity;
            case 2 -> stored;
            case 3 -> capacity;
            case 4 -> capacity - stored;
            default -> 0.0F;
         };
      } else {
         return null;
      }
   }

   protected boolean allowsLabeling(DisplayLinkContext context) {
      return true;
   }

   protected boolean progressBarActive(DisplayLinkContext context) {
      return this.getMode(context) == 0;
   }

   @OnlyIn(Dist.CLIENT)
   public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
      super.initConfigurationWidgets(context, builder, isFirstLine);
      if (!isFirstLine) {
         builder.addSelectionScrollInput(
            0,
            120,
            (si, l) -> si.forOptions(
                  List.of(
                     Component.translatable("createaddition.display_source.accumulator.progress_bar"),
                     Component.translatable("createaddition.display_source.accumulator.percent"),
                     Component.translatable("createaddition.display_source.accumulator.current"),
                     Component.translatable("createaddition.display_source.accumulator.max"),
                     Component.translatable("createaddition.display_source.accumulator.remaining")
                  )
               )
               .titled(Component.translatable("createaddition.display_source.accumulator.display")),
            "Mode"
         );
      }
   }

   protected String getTranslationKey() {
      return "modular_accumulator";
   }
}
