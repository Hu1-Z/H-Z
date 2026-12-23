package tailorworks.betterbloodoverlay_1_20_1;

import net.neoforged.bus.api.IEventBus;

final class EpicFightLegacyHook {
   private EpicFightLegacyHook() {
   }

   static void register(IEventBus modEventBus) {
      modEventBus.addListener(event -> EpicFightCompat.modify(event::get));
   }
}
