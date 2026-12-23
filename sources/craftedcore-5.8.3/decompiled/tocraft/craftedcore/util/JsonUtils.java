package tocraft.craftedcore.util;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.Map.Entry;

public class JsonUtils {
   public static String addComments(String json, Map<String, String> keyToComment) {
      List<String> lines = new ArrayList<>(json.lines().toList());
      Map<Integer, String> insertions = new TreeMap<>();

      for (int i = 0; i < lines.size(); i++) {
         String s = lines.get(i);
         String indentation = " ".repeat(s.length() - s.trim().length());

         for (Entry<String, String> entry : keyToComment.entrySet()) {
            String comment = entry.getValue();
            if (s.trim().startsWith(String.format("\"%s\"", entry.getKey()))) {
               if (comment.contains("\n")) {
                  comment = indentation + "// " + String.join(String.format("\n%s// ", indentation), comment.split("\n"));
               } else {
                  comment = String.format("%s// %s", indentation, comment);
               }

               insertions.put(i + insertions.size(), comment);
               break;
            }
         }
      }

      StringBuilder sb = new StringBuilder();
      insertions.forEach(lines::add);
      lines.forEach(sx -> sb.append(String.format("%s%n", sx)));
      return sb.toString();
   }
}
