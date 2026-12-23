package dev.kostromdan.mods.crash_assistant.common_config.mod_list;

import dev.kostromdan.mods.crash_assistant.common_config.config.CrashAssistantConfig;
import dev.kostromdan.mods.crash_assistant.common_config.lang.LanguageProvider;
import java.util.Collection;
import java.util.Collections;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.Map.Entry;
import java.util.function.Function;
import java.util.stream.Collectors;

public class ModListDiff {
   private final LinkedHashSet<Mod> savedMods;
   private final LinkedHashSet<Mod> currentMods;
   private final LinkedHashSet<Mod> addedMods;
   private final LinkedHashSet<Mod> removedMods;
   private final LinkedHashSet<UpdatedPair> updatedMods;
   private static String filePrefix = null;

   public ModListDiff(LinkedHashSet<Mod> saved, LinkedHashSet<Mod> current) {
      this.savedMods = saved == null ? new LinkedHashSet<>() : new LinkedHashSet<>(saved);
      this.currentMods = current == null ? new LinkedHashSet<>() : new LinkedHashSet<>(current);
      this.addedMods = this.currentMods.stream().filter(mod -> !this.savedMods.contains(mod)).collect(Collectors.toCollection(LinkedHashSet::new));
      this.removedMods = this.savedMods.stream().filter(mod -> !this.currentMods.contains(mod)).collect(Collectors.toCollection(LinkedHashSet::new));
      this.updatedMods = new LinkedHashSet<>();
      Set<Mod> hashUpdatedOldMods = Collections.newSetFromMap(new IdentityHashMap<>());
      Set<Mod> hashUpdatedNewMods = Collections.newSetFromMap(new IdentityHashMap<>());
      Set<Mod> groupedHashMismatchNewMods = Collections.newSetFromMap(new IdentityHashMap<>());
      Map<String, ModListDiff.HashMatchCandidates> hashCandidatesByJarName = new TreeMap<>(String.CASE_INSENSITIVE_ORDER);
      int currentOrder = 0;

      for (Mod newMod : this.currentMods) {
         String jarName = newMod.getJarName();
         if (jarName != null && (newMod.getModrinthHash() != null || newMod.getCurseForgeHash() != null)) {
            hashCandidatesByJarName.computeIfAbsent(jarName, ignored -> new ModListDiff.HashMatchCandidates()).add(newMod, currentOrder);
         }

         currentOrder++;
      }

      for (Mod oldMod : this.savedMods) {
         if (oldMod.getJarName() != null) {
            ModListDiff.HashMatchCandidates candidates = hashCandidatesByJarName.get(oldMod.getJarName());
            if (candidates != null) {
               Mod newMod = candidates.takeFirstWithDifferentComparableHash(oldMod);
               if (newMod != null) {
                  if (oldMod.getModId() != null && oldMod.getModId().equals(newMod.getModId())) {
                     groupedHashMismatchNewMods.add(newMod);
                  } else {
                     LinkedHashSet<Mod> oldHashMods = new LinkedHashSet<>();
                     oldHashMods.add(oldMod);
                     LinkedHashSet<Mod> newHashMods = new LinkedHashSet<>();
                     newHashMods.add(newMod);
                     UpdatedPair hashUpdatedPair = new UpdatedPair(oldHashMods, newHashMods);
                     hashUpdatedPair.markMismatchedHash(newMod);
                     this.updatedMods.add(hashUpdatedPair);
                     hashUpdatedOldMods.add(oldMod);
                     hashUpdatedNewMods.add(newMod);
                  }
               }
            }
         }
      }

      LinkedHashMap<String, UpdatedPair> updatedPairCandidates = new LinkedHashMap<>();

      for (Mod mod : this.savedMods) {
         if (!hashUpdatedOldMods.contains(mod) && mod.getModId() != null) {
            updatedPairCandidates.computeIfAbsent(mod.getModId(), k -> new UpdatedPair(new LinkedHashSet<>(), new LinkedHashSet<>())).getOldMods().add(mod);
         }
      }

      for (Mod mod : this.currentMods) {
         if (!hashUpdatedNewMods.contains(mod) && mod.getModId() != null) {
            updatedPairCandidates.computeIfAbsent(mod.getModId(), k -> new UpdatedPair(new LinkedHashSet<>(), new LinkedHashSet<>())).getNewMods().add(mod);
         }
      }

      for (Mod mod : groupedHashMismatchNewMods) {
         updatedPairCandidates.get(mod.getModId()).markMismatchedHash(mod);
      }

      Iterator<Entry<String, UpdatedPair>> iterator = updatedPairCandidates.entrySet().iterator();

      while (iterator.hasNext()) {
         Entry<String, UpdatedPair> entry = iterator.next();
         UpdatedPair pair = entry.getValue();
         if (pair.getOldMods().isEmpty() || pair.getNewMods().isEmpty() || pair.oldModsEqualsNewMods()) {
            iterator.remove();
         }
      }

      this.updatedMods.addAll(updatedPairCandidates.values());
      this.addedMods.removeIf(addedMod -> hashUpdatedNewMods.contains(addedMod) || updatedPairCandidates.containsKey(addedMod.getModId()));
      this.removedMods.removeIf(removedMod -> hashUpdatedOldMods.contains(removedMod) || updatedPairCandidates.containsKey(removedMod.getModId()));
   }

   public LinkedHashSet<Mod> getCurrentMods() {
      return new LinkedHashSet<>(this.currentMods);
   }

   public LinkedHashSet<Mod> getSavedMods() {
      return new LinkedHashSet<>(this.savedMods);
   }

   public LinkedHashSet<Mod> getAddedMods() {
      return this.addedMods;
   }

   public LinkedHashSet<Mod> getRemovedMods() {
      return this.removedMods;
   }

   public LinkedHashSet<UpdatedPair> getUpdatedMods() {
      return this.updatedMods;
   }

   public int getTotalChanges() {
      return this.addedMods.size() + this.removedMods.size() + this.updatedMods.size();
   }

   public static synchronized ModListDiff getDiff(boolean useCache) {
      return new ModListDiff(ModListUtils.getSavedModList(), ModListUtils.getCurrentModList(useCache));
   }

   public boolean isEmpty() {
      return this.addedMods.isEmpty() && this.removedMods.isEmpty() && this.updatedMods.isEmpty();
   }

   public static boolean isModpackCreator() {
      List<String> modpackCreators = CrashAssistantConfig.getModpackCreators();
      return modpackCreators.isEmpty() && !CrashAssistantConfig.getBoolean("modpack_modlist.enabled")
         ? false
         : modpackCreators.contains(ModListUtils.getCurrentUsername()) || modpackCreators.isEmpty();
   }

   public static String getFirstString(boolean forMsg, boolean isMd, String link) {
      Function<String, String> langFunc = LanguageProvider.getLangFunction(forMsg);
      String part1;
      String part2;
      if (isModpackCreator()) {
         part1 = langFunc.apply("msg.modlist_changes_latest_launch_1");
         part2 = langFunc.apply("msg.modlist_changes_latest_launch_2");
      } else {
         part1 = langFunc.apply("msg.modlist_changes_modpack_1");
         part2 = langFunc.apply("msg.modlist_changes_modpack_2");
      }

      return isMd && link != null
         ? CrashAssistantConfig.get("generated_message.modlist_header_pattern", false)
            .replace("$PART1$", part1)
            .replace("$PART2$", part2)
            .replace("$LINK$", link)
         : part1 + part2;
   }

   public ModListDiffStringBuilder generateDiffMsg(boolean forMsg) {
      return this.generateDiffMsg(forMsg, getFirstString(forMsg, false, null), true);
   }

   public ModListDiffStringBuilder generateDiffMsg(boolean forMsg, String header) {
      return this.generateDiffMsg(forMsg, header, false);
   }

   private ModListDiffStringBuilder generateDiffMsg(boolean forMsg, String header, boolean legacyFirstLaunchHandling) {
      Function<String, String> langFunc = LanguageProvider.getLangFunction(forMsg);
      ModListDiffStringBuilder sb = new ModListDiffStringBuilder();
      if (!CrashAssistantConfig.getBoolean("modpack_modlist.enabled")) {
         return sb;
      }

      sb.append(header == null ? "" : header);
      if (legacyFirstLaunchHandling
         && isModpackCreator()
         && ModListUtils.getSavedModList().isEmpty()
         && CrashAssistantConfig.getBoolean("modpack_modlist.auto_update")) {
         sb.append(langFunc.apply("msg.modlist_first_launch"), "blue");
         return sb;
      }

      if (this.isEmpty()) {
         sb.append(langFunc.apply("msg.modlist_unmodified"), "blue");
         return sb;
      }

      if (!this.getAddedMods().isEmpty()) {
         sb.append(langFunc.apply("msg.added_mods"));

         for (Mod mod : this.getAddedMods()) {
            sb.append(mod.getJarName(), "green");
         }

         sb.append("");
      }

      if (!this.getRemovedMods().isEmpty()) {
         sb.append(langFunc.apply("msg.removed_mods"));

         for (Mod mod : this.getRemovedMods()) {
            sb.append(mod.getJarName(), "red");
         }

         sb.append("");
      }

      if (!this.getUpdatedMods().isEmpty()) {
         sb.append(langFunc.apply("msg.updated_mods"));

         for (UpdatedPair updatedPair : this.getUpdatedMods()) {
            if (isSameJarWithMismatchedHash(updatedPair)) {
               Mod currentMod = updatedPair.getNewMods().iterator().next();
               sb.append(currentMod.getJarName(), "blue", false);
               sb.append(" (mismatched hash)");
            } else if (!updatedPair.isAnyModMessedUpWithVersion()) {
               sb.append(updatedPair.getModId(), "blue", false);
               sb.append(" (", false);
               this.appendModAttributes(sb, updatedPair.getOldMods(), Mod::getVersion, "red");
               sb.append(" > ", false);
               this.appendModAttributes(sb, updatedPair.getNewMods(), Mod::getVersion, "green");
               sb.append(")");
            } else {
               this.appendModAttributes(sb, updatedPair.getOldMods(), Mod::getJarName, "red");
               sb.append(" > ", false);
               this.appendModAttributes(
                  sb, updatedPair.getNewMods(), mod -> mod.getJarName() + (updatedPair.hasMismatchedHash(mod) ? " (mismatched hash)" : ""), "green"
               );
               sb.append("");
            }
         }
      }

      return sb;
   }

   private static boolean isSameJarWithMismatchedHash(UpdatedPair updatedPair) {
      return updatedPair.getOldMods().size() == 1 && updatedPair.getNewMods().size() == 1
         ? updatedPair.hasMismatchedHash(updatedPair.getNewMods().iterator().next())
         : false;
   }

   private void appendModAttributes(ModListDiffStringBuilder sb, Collection<Mod> mods, Function<Mod, String> attributeExtractor, String color) {
      if (mods.size() == 1) {
         sb.append(attributeExtractor.apply(mods.iterator().next()), color, false);
      } else {
         sb.append("(", false);
         Iterator<Mod> iterator = mods.iterator();

         while (iterator.hasNext()) {
            Mod mod = iterator.next();
            sb.append(attributeExtractor.apply(mod), color, false);
            if (iterator.hasNext()) {
               sb.append(", ", false);
            }
         }

         sb.append(")", false);
      }
   }

   public static String getFilePrefix() {
      if (filePrefix == null) {
         filePrefix = CrashAssistantConfig.get("generated_message.prefix", false);
      }

      return filePrefix;
   }

   private static final class AttributeIndex<K> {
      private final Map<K, ModListDiff.CandidateBucket> bucketsByValue;
      private final TreeMap<Integer, ModListDiff.CandidateBucket> bucketMinima = new TreeMap<>();

      private AttributeIndex(Map<K, ModListDiff.CandidateBucket> bucketsByValue) {
         this.bucketsByValue = bucketsByValue;
      }

      private void add(K value, ModListDiff.IndexedCandidate candidate) {
         ModListDiff.CandidateBucket bucket = this.bucketsByValue.get(value);
         if (bucket == null) {
            bucket = new ModListDiff.CandidateBucket();
            this.bucketsByValue.put(value, bucket);
         } else {
            this.bucketMinima.remove(bucket.firstOrder());
         }

         bucket.candidates.put(candidate.order, candidate);
         this.bucketMinima.put(bucket.firstOrder(), bucket);
      }

      private ModListDiff.IndexedCandidate firstExcluding(K excludedValue) {
         Entry<Integer, ModListDiff.CandidateBucket> first = this.bucketMinima.firstEntry();
         if (first == null) {
            return null;
         }

         ModListDiff.CandidateBucket excludedBucket = this.bucketsByValue.get(excludedValue);
         if (first.getValue() == excludedBucket) {
            first = this.bucketMinima.higherEntry(first.getKey());
         }

         return first == null ? null : first.getValue().firstCandidate();
      }

      private void remove(K value, ModListDiff.IndexedCandidate candidate) {
         ModListDiff.CandidateBucket bucket = this.bucketsByValue.get(value);
         if (bucket != null) {
            this.bucketMinima.remove(bucket.firstOrder());
            bucket.candidates.remove(candidate.order);
            if (bucket.candidates.isEmpty()) {
               this.bucketsByValue.remove(value);
            } else {
               this.bucketMinima.put(bucket.firstOrder(), bucket);
            }
         }
      }
   }

   private static final class CandidateBucket {
      private final TreeMap<Integer, ModListDiff.IndexedCandidate> candidates = new TreeMap<>();

      private CandidateBucket() {
      }

      private int firstOrder() {
         return this.candidates.firstKey();
      }

      private ModListDiff.IndexedCandidate firstCandidate() {
         return this.candidates.firstEntry().getValue();
      }
   }

   private static final class HashMatchCandidates {
      private ModListDiff.IndexedCandidate soleCandidate;
      private ModListDiff.AttributeIndex<String> modrinthHashes;
      private ModListDiff.AttributeIndex<Long> curseForgeHashes;
      private boolean indexed;

      private HashMatchCandidates() {
      }

      private void add(Mod mod, int order) {
         ModListDiff.IndexedCandidate candidate = new ModListDiff.IndexedCandidate(mod, order);
         if (!this.indexed && this.soleCandidate == null) {
            this.soleCandidate = candidate;
         } else {
            if (!this.indexed) {
               this.indexed = true;
               this.addToIndexes(this.soleCandidate);
               this.soleCandidate = null;
            }

            this.addToIndexes(candidate);
         }
      }

      private Mod takeFirstWithDifferentComparableHash(Mod oldMod) {
         if (!this.indexed) {
            if (this.soleCandidate != null && UpdatedPair.haveDifferentComparableHashes(oldMod, this.soleCandidate.mod)) {
               Mod selected = this.soleCandidate.mod;
               this.soleCandidate = null;
               return selected;
            } else {
               return null;
            }
         } else {
            ModListDiff.IndexedCandidate modrinthCandidate = oldMod.getModrinthHash() != null && this.modrinthHashes != null
               ? this.modrinthHashes.firstExcluding(oldMod.getModrinthHash())
               : null;
            ModListDiff.IndexedCandidate curseForgeCandidate = oldMod.getCurseForgeHash() != null && this.curseForgeHashes != null
               ? this.curseForgeHashes.firstExcluding(oldMod.getCurseForgeHash())
               : null;
            ModListDiff.IndexedCandidate selected = earlier(modrinthCandidate, curseForgeCandidate);
            if (selected == null) {
               return null;
            }

            Mod selectedMod = selected.mod;
            if (selectedMod.getModrinthHash() != null) {
               this.modrinthHashes.remove(selectedMod.getModrinthHash(), selected);
            }

            if (selectedMod.getCurseForgeHash() != null) {
               this.curseForgeHashes.remove(selectedMod.getCurseForgeHash(), selected);
            }

            return selectedMod;
         }
      }

      private void addToIndexes(ModListDiff.IndexedCandidate candidate) {
         Mod mod = candidate.mod;
         if (mod.getModrinthHash() != null) {
            if (this.modrinthHashes == null) {
               this.modrinthHashes = new ModListDiff.AttributeIndex<>(new TreeMap<>(String.CASE_INSENSITIVE_ORDER));
            }

            this.modrinthHashes.add(mod.getModrinthHash(), candidate);
         }

         if (mod.getCurseForgeHash() != null) {
            if (this.curseForgeHashes == null) {
               this.curseForgeHashes = new ModListDiff.AttributeIndex<>(new HashMap());
            }

            this.curseForgeHashes.add(mod.getCurseForgeHash(), candidate);
         }
      }

      private static ModListDiff.IndexedCandidate earlier(ModListDiff.IndexedCandidate left, ModListDiff.IndexedCandidate right) {
         if (left == null) {
            return right;
         } else if (right == null) {
            return left;
         } else {
            return left.order <= right.order ? left : right;
         }
      }
   }

   private static final class IndexedCandidate {
      private final Mod mod;
      private final int order;

      private IndexedCandidate(Mod mod, int order) {
         this.mod = mod;
         this.order = order;
      }
   }
}
