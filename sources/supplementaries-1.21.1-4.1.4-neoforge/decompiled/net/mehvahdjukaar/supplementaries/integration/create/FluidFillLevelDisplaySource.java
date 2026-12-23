package net.mehvahdjukaar.supplementaries.integration.create;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.PercentOrProgressBarDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import net.mehvahdjukaar.moonlight.api.block.ISoftFluidTankProvider;
import net.mehvahdjukaar.supplementaries.integration.CreateCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class FluidFillLevelDisplaySource extends PercentOrProgressBarDisplaySource {
   protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
      return context.sourceConfig().getInt("Mode") == 2 && context.getSourceBlockEntity() instanceof ISoftFluidTankProvider tp
         ? Component.literal(tp.getSoftFluidTank().getFluidCount() + " mBtl")
         : super.provideLine(context, stats);
   }

   protected Float getProgress(DisplayLinkContext context) {
      return context.getSourceBlockEntity() instanceof ISoftFluidTankProvider tp ? tp.getSoftFluidTank().getHeight(1.0F) : null;
   }

   protected boolean progressBarActive(DisplayLinkContext context) {
      return context.sourceConfig().getInt("Mode") == 1;
   }

   protected String getTranslationKey() {
      return "fluid_amount";
   }

   @OnlyIn(Dist.CLIENT)
   public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
      super.initConfigurationWidgets(context, builder, isFirstLine);
      if (!isFirstLine) {
         CreateCompat.addDisplaySourceModeConfig(
            builder, 120, "Mode", "display_source.fill_level.display", "display_source.fill_level", "percent", "progress_bar", "fluid_amount"
         );
      }
   }

   protected boolean allowsLabeling(DisplayLinkContext context) {
      return true;
   }
}
