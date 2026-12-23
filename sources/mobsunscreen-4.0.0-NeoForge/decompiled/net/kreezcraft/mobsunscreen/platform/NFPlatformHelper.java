package net.kreezcraft.mobsunscreen.platform;

import java.util.List;
import net.kreezcraft.mobsunscreen.config.NFConfig;
import net.kreezcraft.mobsunscreen.platform.services.IPlatformHelper;

public class NFPlatformHelper implements IPlatformHelper {
   @Override
   public boolean printIDs() {
      return (Boolean)NFConfig.GENERAL.printIDs.get();
   }

   @Override
   public boolean protectAllMobs() {
      return (Boolean)NFConfig.GENERAL.protectAllMobs.get();
   }

   @Override
   public List<? extends String> mobsToProtect() {
      return (List<? extends String>)NFConfig.GENERAL.mobs.get();
   }

   @Override
   public List<? extends String> modsToProtect() {
      return (List<? extends String>)NFConfig.GENERAL.mods.get();
   }
}
