package dev.kostromdan.mods.crash_assistant.common_config.mod_list;

import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashSet;
import java.util.Map.Entry;

public class UpdatedPair {
   private final LinkedHashSet<Mod> oldMods;
   private final LinkedHashSet<Mod> newMods;
   private final LinkedHashSet<Mod> mismatchedHashNewMods = new LinkedHashSet<>();
   private boolean modMessedUpWithVersion;

   public UpdatedPair(LinkedHashSet<Mod> oldMods, LinkedHashSet<Mod> newMods) {
      this.oldMods = oldMods;
      this.newMods = newMods;
   }

   public LinkedHashSet<Mod> getOldMods() {
      return this.oldMods;
   }

   public LinkedHashSet<Mod> getNewMods() {
      return this.newMods;
   }

   public boolean oldModsEqualsNewMods() {
      if (!this.mismatchedHashNewMods.isEmpty()) {
         return false;
      } else if (this.oldMods.equals(this.newMods)) {
         return true;
      } else {
         return this.oldMods.size() == this.newMods.size() && this.oldMods.size() == 1
            ? this.oldMods.iterator().next().getJarName().equalsIgnoreCase(this.newMods.iterator().next().getJarName())
            : false;
      }
   }

   void markMismatchedHash(Mod newMod) {
      this.mismatchedHashNewMods.add(newMod);
      this.modMessedUpWithVersion = true;
   }

   public boolean hasMismatchedHash(Mod newMod) {
      return this.mismatchedHashNewMods.contains(newMod);
   }

   static boolean haveDifferentComparableHashes(Mod oldMod, Mod newMod) {
      if (oldMod != null && newMod != null) {
         boolean modrinthHashesDiffer = oldMod.getModrinthHash() != null
            && newMod.getModrinthHash() != null
            && !oldMod.getModrinthHash().equalsIgnoreCase(newMod.getModrinthHash());
         boolean curseForgeHashesDiffer = oldMod.getCurseForgeHash() != null
            && newMod.getCurseForgeHash() != null
            && !oldMod.getCurseForgeHash().equals(newMod.getCurseForgeHash());
         return modrinthHashesDiffer || curseForgeHashesDiffer;
      } else {
         return false;
      }
   }

   public String getModId() {
      return this.oldMods.iterator().next().getModId();
   }

   public boolean isAnyModMessedUpWithVersion() {
      if (this.modMessedUpWithVersion) {
         return true;
      }

      HashMap<String, HashSet<String>> versionToJarNames = new HashMap<>();

      for (Mod mod : this.oldMods) {
         String version = mod.getVersion();
         if (version == null || version.isEmpty()) {
            return this.oldMods.stream().anyMatch(Mod::isModMessedUpWithVersion) || this.newMods.stream().anyMatch(Mod::isModMessedUpWithVersion);
         }

         versionToJarNames.computeIfAbsent(version, k -> new HashSet<>()).add(mod.getJarName());
      }

      for (Mod mod : this.newMods) {
         String version = mod.getVersion();
         if (version == null || version.isEmpty()) {
            return this.oldMods.stream().anyMatch(Mod::isModMessedUpWithVersion) || this.newMods.stream().anyMatch(Mod::isModMessedUpWithVersion);
         }

         versionToJarNames.computeIfAbsent(version, k -> new HashSet<>()).add(mod.getJarName());
      }

      Iterator var6 = versionToJarNames.entrySet().iterator();

      HashSet<String> jarNames;
      do {
         if (!var6.hasNext()) {
            return this.oldMods.stream().anyMatch(Mod::isModMessedUpWithVersion) || this.newMods.stream().anyMatch(Mod::isModMessedUpWithVersion);
         }

         Entry<String, HashSet<String>> entry = (Entry<String, HashSet<String>>)var6.next();
         jarNames = entry.getValue();
      } while (jarNames.size() < 2);

      return true;
   }
}
