package com.railwayteam.railways.content.switches;

import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.source.SingleLineDisplaySource;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class SwitchDisplaySource extends SingleLineDisplaySource {
   protected MutableComponent provideLine(DisplayLinkContext context, DisplayTargetStats stats) {
      return context.getSourceBlockEntity() instanceof TrackSwitchBlockEntity sw
         ? Component.translatable("railways.display_source.switch." + sw.getState().getSerializedName())
         : Component.empty();
   }

   protected boolean allowsLabeling(DisplayLinkContext context) {
      return true;
   }

   public int getPassiveRefreshTicks() {
      return 40;
   }
}
