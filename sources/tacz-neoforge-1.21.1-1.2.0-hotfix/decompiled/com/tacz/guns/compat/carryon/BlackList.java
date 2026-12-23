package com.tacz.guns.compat.carryon;

import net.minecraft.core.registries.BuiltInRegistries;
import net.neoforged.fml.InterModComms;

public class BlackList {
   private static final String CARRY_ON_ID = "carryon";

   public static void addBlackList() {
      BuiltInRegistries.BLOCK
         .keySet()
         .stream()
         .filter(id -> id.getNamespace().equals("tacz"))
         .forEach(id -> InterModComms.sendTo("carryon", "blacklistBlock", id::toString));
   }
}
