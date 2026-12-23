package com.github.razorplay01.sway.platform.neoforge;

import com.github.razorplay01.sway.ModTemplate;
import net.neoforged.fml.common.Mod;

@Mod("sway")
public class NeoforgeEntrypoint {
   public NeoforgeEntrypoint() {
      ModTemplate.onInitialize();
   }
}
