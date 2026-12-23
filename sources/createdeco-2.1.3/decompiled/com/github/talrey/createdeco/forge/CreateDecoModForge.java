package com.github.talrey.createdeco.forge;

import com.github.talrey.createdeco.CreateDecoMod;
import com.github.talrey.createdeco.CreativeTabs;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.common.Mod;

@Mod("createdeco")
public class CreateDecoModForge {
   public CreateDecoModForge(IEventBus eventBus) {
      CreativeTabs.register(eventBus);
      CreateDecoMod.REGISTRATE.registerEventListeners(eventBus);
      CreateDecoMod.init();
   }
}
