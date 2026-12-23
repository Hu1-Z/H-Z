package top.cnpcplus.drop.client;

import java.util.ArrayList;
import java.util.List;
import top.cnpcplus.drop.DropRecipeData;

public final class DropClientData {
   private static List<DropRecipeData> list = new ArrayList<>();

   private DropClientData() {
   }

   public static void set(List<DropRecipeData> data) {
      list = data == null ? new ArrayList<>() : new ArrayList<>(data);
   }

   public static List<DropRecipeData> get() {
      return new ArrayList<>(list);
   }

   public static DropRecipeData byId(int id) {
      for (DropRecipeData d : list) {
         if (d.id == id) {
            return d;
         }
      }

      return null;
   }
}
