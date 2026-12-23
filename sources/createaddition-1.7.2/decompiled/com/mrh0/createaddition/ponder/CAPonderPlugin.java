package com.mrh0.createaddition.ponder;

import com.mrh0.createaddition.index.CAPonders;
import net.createmod.ponder.api.registration.IndexExclusionHelper;
import net.createmod.ponder.api.registration.PonderPlugin;
import net.createmod.ponder.api.registration.PonderSceneRegistrationHelper;
import net.createmod.ponder.api.registration.PonderTagRegistrationHelper;
import net.createmod.ponder.api.registration.SharedTextRegistrationHelper;
import net.minecraft.resources.ResourceLocation;

public class CAPonderPlugin implements PonderPlugin {
   public String getModId() {
      return "createaddition";
   }

   public void registerScenes(PonderSceneRegistrationHelper<ResourceLocation> helper) {
      CAPonders.registerScenes(helper);
   }

   public void registerTags(PonderTagRegistrationHelper<ResourceLocation> helper) {
      CAPonders.registerTags(helper);
   }

   public void registerSharedText(SharedTextRegistrationHelper helper) {
   }

   public void indexExclusions(IndexExclusionHelper helper) {
   }
}
