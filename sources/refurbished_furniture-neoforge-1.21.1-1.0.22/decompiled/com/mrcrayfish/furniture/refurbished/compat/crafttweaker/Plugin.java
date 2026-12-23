package com.mrcrayfish.furniture.refurbished.compat.crafttweaker;

import com.blamejared.crafttweaker.api.CraftTweakerAPI;
import com.blamejared.crafttweaker.api.plugin.CraftTweakerPlugin;
import com.blamejared.crafttweaker.api.plugin.ICraftTweakerPlugin;
import com.blamejared.crafttweaker.api.plugin.IRecipeComponentRegistrationHandler;
import org.apache.logging.log4j.Logger;

@CraftTweakerPlugin("refurbished_furniture:plugin")
public class Plugin implements ICraftTweakerPlugin {
   public static final Logger LOGGER = CraftTweakerAPI.getLogger("RefurbishedFurniture");

   public void registerRecipeComponents(IRecipeComponentRegistrationHandler handler) {
      handler.registerRecipeComponent(CustomRecipeComponents.Metadata.PROCESSING_CATEGORY);
   }
}
