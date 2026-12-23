package top.cnpcplus.smithing.client;

import java.util.ArrayList;
import java.util.List;
import top.cnpcplus.smithing.SmithingRecipeData;

public final class SmithingClientData {
   private static List<SmithingRecipeData> list = new ArrayList<>();

   private SmithingClientData() {
   }

   public static void set(List<SmithingRecipeData> data) {
      list = new ArrayList<>(data);
   }

   public static List<SmithingRecipeData> get() {
      return list;
   }

   public static SmithingRecipeData byId(int id) {
      for (SmithingRecipeData d : list) {
         if (d.id == id) {
            return d;
         }
      }

      return null;
   }
}
