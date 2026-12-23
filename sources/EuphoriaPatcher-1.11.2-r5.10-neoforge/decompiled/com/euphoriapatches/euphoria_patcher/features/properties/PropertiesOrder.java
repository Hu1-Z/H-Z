package com.euphoriapatches.euphoria_patcher.features.properties;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.List;

public class PropertiesOrder {
   private static final List<PropertiesOrder.OrderEntry> MERGE_ORDER = Arrays.asList(
      new PropertiesOrder.OrderEntry("instructions"),
      new PropertiesOrder.OrderEntry("tags"),
      new PropertiesOrder.OrderEntry("1.13+", new PropertiesOrder.OrderEntry("block\\.5000-.*\\.properties")),
      new PropertiesOrder.OrderEntry("1.8+"),
      new PropertiesOrder.OrderEntry("1.7.10"),
      new PropertiesOrder.OrderEntry("renderlayers")
   );

   public static List<PropertiesOrder.OrderEntry> getMergeOrder() {
      return Collections.unmodifiableList(MERGE_ORDER);
   }

   public static boolean isInMergeOrder(String folderName) {
      return findEntry(folderName, MERGE_ORDER) != null;
   }

   public static int getOrderIndex(String folderName) {
      for (int i = 0; i < MERGE_ORDER.size(); i++) {
         if (MERGE_ORDER.get(i).getName().equals(folderName)) {
            return i;
         }
      }

      return -1;
   }

   private static PropertiesOrder.OrderEntry findEntry(String name, List<PropertiesOrder.OrderEntry> entries) {
      for (PropertiesOrder.OrderEntry entry : entries) {
         if (entry.getName().equals(name)) {
            return entry;
         }

         if (entry.hasChildren()) {
            PropertiesOrder.OrderEntry found = findEntry(name, entry.getChildren());
            if (found != null) {
               return found;
            }
         }
      }

      return null;
   }

   public static class OrderEntry {
      private final String name;
      private final List<PropertiesOrder.OrderEntry> children;

      public OrderEntry(String name) {
         this.name = name;
         this.children = new ArrayList<>();
      }

      public OrderEntry(String name, PropertiesOrder.OrderEntry... children) {
         this.name = name;
         this.children = new ArrayList<>(Arrays.asList(children));
      }

      public String getName() {
         return this.name;
      }

      public List<PropertiesOrder.OrderEntry> getChildren() {
         return this.children;
      }

      public boolean hasChildren() {
         return !this.children.isEmpty();
      }
   }
}
