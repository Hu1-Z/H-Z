package com.moulberry.axiom.utils;

import com.moulberry.axiom.Axiom;
import net.minecraft.class_124;
import net.minecraft.class_2561;
import net.minecraft.class_310;
import net.minecraft.class_746;

public class ChatUtils {
   public static void sendCommand(String command) {
      class_746 localPlayer = class_310.method_1551().field_1724;
      if (localPlayer != null) {
         localPlayer.field_3944.method_45731(command);
      }
   }

   public static void info(class_2561 tip) {
      class_746 localPlayer = class_310.method_1551().field_1724;
      if (localPlayer != null) {
         class_310.method_1551().field_1705.method_1743().method_1812(class_2561.method_43470("[Axiom] ").method_10852(tip).method_27692(class_124.field_1060));
      } else {
         Axiom.LOGGER.info(tip.getString());
      }
   }

   public static void info(String tip) {
      class_746 localPlayer = class_310.method_1551().field_1724;
      if (localPlayer != null) {
         class_310.method_1551().field_1705.method_1743().method_1812(class_2561.method_43470("[Axiom] " + tip).method_27692(class_124.field_1060));
      } else {
         Axiom.LOGGER.info(tip);
      }
   }

   public static void warning(class_2561 component) {
      class_746 localPlayer = class_310.method_1551().field_1724;
      if (localPlayer != null) {
         class_310.method_1551()
            .field_1705
            .method_1743()
            .method_1812(class_2561.method_43470("[Axiom] ").method_10852(component).method_27692(class_124.field_1054));
      } else {
         Axiom.LOGGER.warn(component.getString());
      }
   }

   public static void warning(String warning) {
      class_746 localPlayer = class_310.method_1551().field_1724;
      if (localPlayer != null) {
         class_310.method_1551().field_1705.method_1743().method_1812(class_2561.method_43470("[Axiom] " + warning).method_27692(class_124.field_1054));
      } else {
         Axiom.LOGGER.warn(warning);
      }
   }

   public static void error(class_2561 error) {
      class_746 localPlayer = class_310.method_1551().field_1724;
      if (localPlayer != null) {
         class_310.method_1551()
            .field_1705
            .method_1743()
            .method_1812(class_2561.method_43470("[Axiom] ").method_10852(error).method_27692(class_124.field_1061));
      } else {
         Axiom.LOGGER.error(error.getString());
      }
   }

   public static void error(String error) {
      class_746 localPlayer = class_310.method_1551().field_1724;
      if (localPlayer != null) {
         class_310.method_1551().field_1705.method_1743().method_1812(class_2561.method_43470("[Axiom] " + error).method_27692(class_124.field_1061));
      } else {
         Axiom.LOGGER.error(error);
      }
   }
}
