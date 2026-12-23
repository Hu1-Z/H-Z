package com.railwayteam.railways.content.distant_signals;

import com.simibubi.create.content.trains.signal.SignalBlockEntity;
import com.simibubi.create.content.trains.signal.SignalBlockEntity.SignalState;
import java.util.Optional;
import org.jetbrains.annotations.Nullable;

public interface IOverridableSignal {
   default void railways$refresh(@Nullable SignalBlockEntity signalBE, SignalState state, int ticks) {
      this.railways$refresh(signalBE, state, ticks, false);
   }

   void railways$refresh(@Nullable SignalBlockEntity var1, SignalState var2, int var3, boolean var4);

   Optional<SignalState> railways$getOverriddenState();
}
