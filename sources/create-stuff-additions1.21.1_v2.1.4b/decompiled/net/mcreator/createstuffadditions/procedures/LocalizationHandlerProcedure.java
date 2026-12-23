package net.mcreator.createstuffadditions.procedures;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.network.chat.Component;

public class LocalizationHandlerProcedure {
   public static List<Component> execute(String text, int type) {
      int limit = 38;
      String[] words = text.split(" ");
      List<Component> lines = new ArrayList<>();
      String format = "";
      if (type == 0) {
         format = "§5";
      }

      if (type == 1) {
         format = " §5";
      }

      if (type == 2) {
         format = "";
      }

      StringBuilder currentLine = new StringBuilder();

      for (String word : words) {
         if (word.replace("§d", "").replace("§5", "").replace("§7", "").length() > limit) {
            if (currentLine.length() > 0) {
               lines.add(Component.literal(format + currentLine.toString().trim()));
               currentLine.setLength(0);
            }

            lines.add(Component.literal(format + word));
         } else if (currentLine.toString().trim().replace("§d", "").replace("§5", "").replace("§7", "").length()
               + word.replace("§d", "").replace("§5", "").replace("§7", "").length()
               + 1
            <= limit) {
            if (currentLine.length() > 0) {
               currentLine.append(" ");
            }

            currentLine.append(word);
         } else {
            lines.add(Component.literal(format + currentLine.toString().trim()));
            currentLine.setLength(0);
            currentLine.append(word);
         }
      }

      if (currentLine.length() > 0) {
         lines.add(Component.literal(format + currentLine.toString().trim()));
      }

      return lines;
   }
}
