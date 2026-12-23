package glitchcore.neoforge;

import glitchcore.core.GlitchCore;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod("glitchcore")
public class GlitchCoreNeoForge {
   public GlitchCoreNeoForge() {
      GlitchCore.init();
   }

   @Deprecated
   public static void prepareModEventHandlers(IEventBus modEventBus) {
   }
}
