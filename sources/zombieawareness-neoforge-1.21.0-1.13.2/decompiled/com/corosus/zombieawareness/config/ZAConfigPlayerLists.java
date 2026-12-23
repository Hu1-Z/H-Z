package com.corosus.zombieawareness.config;

import com.corosus.modconfig.ConfigComment;
import com.corosus.modconfig.IConfigCategory;
import java.io.File;

public class ZAConfigPlayerLists implements IConfigCategory {
   @ConfigComment("Uses list of people to have omniscient targetting effect")
   public static boolean whiteListUsedOmniscient = false;
   @ConfigComment("Uses list of people to have senses spawned for")
   public static boolean whiteListUsedSenses = false;
   @ConfigComment("List of people to have omniscient targetting effect")
   public static String whitelistOmniscientTargettedPlayers = "Corosus, SomeDude";
   @ConfigComment("List of people to have senses spawned for")
   public static String whitelistSenses = "Corosus, SomeDude";

   public String getName() {
      return "PlayerRulesAndLists";
   }

   public String getRegistryName() {
      return "zaconfigplayerlists";
   }

   public String getConfigFileName() {
      return "zombieawareness" + File.separator + this.getName();
   }

   public String getCategory() {
      return "Zombie Awareness: Player Rules & Lists";
   }

   public void hookUpdatedValues() {
   }
}
