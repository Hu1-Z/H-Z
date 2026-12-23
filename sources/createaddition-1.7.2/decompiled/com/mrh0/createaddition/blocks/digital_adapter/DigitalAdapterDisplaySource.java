package com.mrh0.createaddition.blocks.digital_adapter;

import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import java.util.List;
import net.minecraft.network.chat.MutableComponent;

public class DigitalAdapterDisplaySource extends DisplaySource {
   public List<MutableComponent> provideText(DisplayLinkContext context, DisplayTargetStats stats) {
      if (context.getSourceBlockEntity() == null) {
         return List.of();
      } else {
         return context.getSourceBlockEntity() instanceof DigitalAdapterBlockEntity date ? date.textLines : List.of();
      }
   }
}
