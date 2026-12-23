package top.cnpcplus.anvil.client;

import java.util.ArrayList;
import java.util.List;
import top.cnpcplus.anvil.AnvilRecipeData;

public final class AnvilClientData {
   private static List<AnvilRecipeData> list = new ArrayList<>();

   private AnvilClientData() {
   }

   public static void set(List<AnvilRecipeData> data) {
      list = new ArrayList<>(data);
   }

   public static List<AnvilRecipeData> get() {
      return list;
   }

   public static AnvilRecipeData byId(int id) {
      for (AnvilRecipeData d : list) {
         if (d.id == id) {
            return d;
         }
      }

      return null;
   }
}
