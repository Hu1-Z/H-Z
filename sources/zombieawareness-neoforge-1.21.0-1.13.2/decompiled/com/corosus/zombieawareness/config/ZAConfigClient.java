package com.corosus.zombieawareness.config;

import com.corosus.modconfig.IConfigCategory;
import java.io.File;

public class ZAConfigClient implements IConfigCategory {
   public static boolean client_renderBlood = true;
   public static boolean client_debugSensesVisual = false;

   public String getName() {
      return "ClientConfig";
   }

   public String getRegistryName() {
      return "zaconfigclient";
   }

   public String getConfigFileName() {
      return "zombieawareness" + File.separator + this.getName();
   }

   public String getCategory() {
      return "Zombie Awareness: " + this.getName();
   }

   public void hookUpdatedValues() {
   }
}
