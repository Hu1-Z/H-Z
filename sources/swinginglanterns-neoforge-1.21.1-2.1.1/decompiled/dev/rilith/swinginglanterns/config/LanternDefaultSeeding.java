package dev.rilith.swinginglanterns.config;

import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

public final class LanternDefaultSeeding {
   private LanternDefaultSeeding() {
   }

   public static LanternDefaultSeeding.Seeding seed(String listName, Collection<String> current, Collection<String> shipped, Collection<String> alreadyOffered) {
      List<String> toAdd = new ArrayList<>();
      List<String> toRecord = new ArrayList<>();
      if (listName != null && shipped != null) {
         for (String entry : shipped) {
            if (entry != null && !entry.isBlank()) {
               String key = key(listName, entry);
               if (alreadyOffered == null || !alreadyOffered.contains(key)) {
                  toRecord.add(key);
                  if (current == null || !current.contains(entry)) {
                     toAdd.add(entry);
                  }
               }
            }
         }

         return new LanternDefaultSeeding.Seeding(toAdd, toRecord);
      } else {
         return new LanternDefaultSeeding.Seeding(toAdd, toRecord);
      }
   }

   public static String key(String listName, String entry) {
      return listName + "|" + entry;
   }

   public record Seeding(List<String> toAdd, List<String> toRecord) {
      public boolean isEmpty() {
         return this.toAdd.isEmpty() && this.toRecord.isEmpty();
      }
   }
}
