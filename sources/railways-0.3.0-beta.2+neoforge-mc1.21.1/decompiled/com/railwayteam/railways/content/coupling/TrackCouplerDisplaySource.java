package com.railwayteam.railways.content.coupling;

import com.google.common.collect.ImmutableList;
import com.railwayteam.railways.content.coupling.coupler.TrackCouplerBlockEntity;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.BoilerDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.content.trains.display.FlapDisplayBlockEntity;
import com.simibubi.create.content.trains.display.FlapDisplayLayout;
import com.simibubi.create.content.trains.display.FlapDisplaySection;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class TrackCouplerDisplaySource extends DisplaySource {
   public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
      if (stats.maxRows() < 2) {
         return BoilerDisplaySource.notEnoughSpaceSingle;
      }

      if (context.getSourceBlockEntity() instanceof TrackCouplerBlockEntity te) {
         TrackCouplerBlockEntity.OperationInfo var5 = te.getOperationInfo();
         switch (var5.mode()) {
            case NONE:
               return ImmutableList.of(
                  Component.translatable("railways.display_source.coupler.no_action").withStyle(ChatFormatting.BOLD), te.getClientInfo().error
               );
            case COUPLING:
               return ImmutableList.of(
                  Component.translatable("railways.display_source.coupler.coupling").append(var5.frontCarriage().train.name),
                  Component.translatable("railways.display_source.coupler.coupling.to").append(var5.backCarriage().train.name)
               );
            case DECOUPLING:
               return ImmutableList.of(Component.translatable("railways.display_source.coupler.decoupling").append(var5.frontCarriage().train.name));
            default:
               return null;
         }
      } else {
         return EMPTY;
      }
   }

   protected String getTranslationKey() {
      return "track_coupler_info";
   }

   public void loadFlapDisplayLayout(DisplayLinkContext context, FlapDisplayBlockEntity flapDisplay, FlapDisplayLayout layout) {
      if (!layout.isLayout("Default")) {
         layout.configure("Default", ImmutableList.of(this.createSectionForValue(context, flapDisplay.getMaxCharCount())));
      }
   }

   protected FlapDisplaySection createSectionForValue(DisplayLinkContext context, int size) {
      return new FlapDisplaySection(size * 7.0F, "alphabet", false, false);
   }

   public int getPassiveRefreshTicks() {
      return 40;
   }
}
