package com.railwayteam.railways.ponder;

import com.railwayteam.railways.registry.CRPonderTags;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.minecraft.resources.ResourceLocation;
import org.jetbrains.annotations.NotNull;

public class CRPonderPlugin implements PonderPlugin {
   @NotNull
   public String getModId() {
      return "railways";
   }

   public void registerScenes(@NotNull PonderSceneRegistrationHelper<ResourceLocation> helper) {
      CRPonderIndex.register(helper);
   }

   public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
      CRPonderTags.register(helper);
   }
}
