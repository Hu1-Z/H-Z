package com.railwayteam.railways.registry;

import com.railwayteam.railways.Railways;
import com.railwayteam.railways.content.coupling.TrackCouplerDisplaySource;
import com.railwayteam.railways.content.switches.SwitchDisplaySource;
import com.simibubi.create.api.behaviour.display.DisplaySource;
import com.tterrag.registrate.util.entry.RegistryEntry;
import java.util.function.Supplier;

public class CRDisplaySources {
   public static RegistryEntry<DisplaySource, TrackCouplerDisplaySource> TRACK_COUPLER_INFO = simple("track_coupler_info", TrackCouplerDisplaySource::new);
   public static RegistryEntry<DisplaySource, SwitchDisplaySource> TRACK_SWITCH = simple("track_switch", SwitchDisplaySource::new);

   private static <T extends DisplaySource> RegistryEntry<DisplaySource, T> simple(String name, Supplier<T> supplier) {
      return Railways.registrate().displaySource(name, supplier).register();
   }

   public static void register() {
   }
}
