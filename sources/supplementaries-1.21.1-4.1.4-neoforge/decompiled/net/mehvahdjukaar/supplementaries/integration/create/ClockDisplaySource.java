package net.mehvahdjukaar.supplementaries.integration.create;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.content.trains.display.FlapDisplaySection;
import com.simibubi.create.foundation.gui.ModularGuiLineBuilder;
import net.mehvahdjukaar.supplementaries.common.block.tiles.ClockBlockTile;
import net.mehvahdjukaar.supplementaries.integration.CreateCompat;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;

public class ClockDisplaySource extends SingleLineDisplaySource {
   public static final MutableComponent EMPTY_TIME = Component.literal("--:--");

   protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
      if (context.level() instanceof ServerLevel sLevel && context.getSourceBlockEntity() instanceof ClockBlockTile tile) {
         boolean c12 = context.sourceConfig().getInt("Cycle") == 0;
         boolean isNatural = sLevel.dimensionType().natural();
         int dayTime = (int)(sLevel.getDayTime() % 24000L);
         int hours = (dayTime / 1000 + 6) % 24;
         int minutes = dayTime % 1000 * 60 / 1000;
         MutableComponent suffix = Component.translatable("create.generic.daytime." + (hours > 11 ? "pm" : "am"));
         minutes = minutes / 5 * 5;
         if (c12) {
            hours %= 12;
            if (hours == 0) {
               hours = 12;
            }
         }

         if (!isNatural) {
            hours = sLevel.random.nextInt(70) + 24;
            minutes = sLevel.random.nextInt(40) + 60;
         }

         MutableComponent component = Component.literal((hours < 10 ? " " : "") + hours + ":" + (minutes < 10 ? "0" : "") + minutes + (c12 ? " " : ""));
         return c12 ? component.append(suffix) : component;
      } else {
         return EMPTY_TIME;
      }
   }

   protected String getFlapDisplayLayoutName(DisplayLinkContext context) {
      return "Instant";
   }

   protected FlapDisplaySection createSectionForValue(DisplayLinkContext context, int size) {
      return new FlapDisplaySection(size * 7.0F, "instant", false, false);
   }

   protected String getTranslationKey() {
      return "time_of_day";
   }

   @OnlyIn(Dist.CLIENT)
   public void initConfigurationWidgets(DisplayLinkContext context, ModularGuiLineBuilder builder, boolean isFirstLine) {
      super.initConfigurationWidgets(context, builder, isFirstLine);
      if (!isFirstLine) {
         CreateCompat.addDisplaySourceModeConfig(builder, 60, "Cycle", "display_source.time.format", "display_source.time", "12_hour", "24_hour");
      }
   }

   protected boolean allowsLabeling(DisplayLinkContext context) {
      return true;
   }
}
