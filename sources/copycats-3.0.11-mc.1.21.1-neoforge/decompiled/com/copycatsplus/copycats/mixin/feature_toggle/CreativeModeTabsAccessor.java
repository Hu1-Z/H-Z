package com.copycatsplus.copycats.mixin.feature_toggle;

import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.CreativeModeTab.ItemDisplayParameters;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.gen.Invoker;

@Mixin(CreativeModeTabs.class)
public interface CreativeModeTabsAccessor {
   @Invoker("buildAllTabContents")
   static void callBuildAllTabContents(ItemDisplayParameters pParameters) {
      throw new UnsupportedOperationException();
   }

   @Accessor("CACHED_PARAMETERS")
   static ItemDisplayParameters getCACHED_PARAMETERS() {
      throw new UnsupportedOperationException();
   }
}
