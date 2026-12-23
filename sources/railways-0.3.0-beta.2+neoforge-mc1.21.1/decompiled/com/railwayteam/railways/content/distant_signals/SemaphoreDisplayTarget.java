package com.railwayteam.railways.content.distant_signals;

import com.simibubi.create.api.behaviour.display.DisplayTarget;
import com.simibubi.create.content.redstone.displayLink.DisplayLinkContext;
import com.simibubi.create.content.redstone.displayLink.target.DisplayTargetStats;
import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import java.util.List;
import java.util.Optional;
import net.createmod.catnip.data.Pair;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public class SemaphoreDisplayTarget extends DisplayTarget {
   public void acceptText(int line, List<MutableComponent> text, DisplayLinkContext context) {
      Pair<SignalState, Optional<SignalBlockEntity>> state = SignalDisplaySource.getSignalState(context, text.get(0));
      if (context.getTargetBlockEntity() instanceof IOverridableSignal overridableSignal) {
         overridableSignal.railways$refresh(
            (SignalBlockEntity)((Optional)state.getSecond()).orElse(null),
            (SignalState)state.getFirst(),
            context.getSourceBlockEntity() instanceof SignalBlockEntity ? 43 : 103,
            line != 0
         );
      }
   }

   public DisplayTargetStats provideStats(DisplayLinkContext context) {
      return new DisplayTargetStats(2, 2, this);
   }

   public Component getLineOptionText(int line) {
      return Component.translatable("railways.display_target.semaphore." + (line != 0 ? "distant" : "normal"));
   }
}
