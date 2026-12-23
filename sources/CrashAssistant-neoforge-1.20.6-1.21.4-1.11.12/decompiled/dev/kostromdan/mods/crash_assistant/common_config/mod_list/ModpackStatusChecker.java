package dev.kostromdan.mods.crash_assistant.common_config.mod_list;

import dev.kostromdan.mods.crash_assistant.common_config.config.CrashAssistantConfig;
import dev.kostromdan.mods.crash_assistant.common_config.platform.PlatformHelp;
import java.util.HashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Objects;

public class ModpackStatusChecker {
   private static ModpackStatusChecker instance;
   private final Map<String, Mod> currentModsById;
   private final Map<String, Mod> currentModsByJarName;
   private final Map<String, Mod> savedModsById;
   private final Map<String, Mod> savedModsByJarName;
   private final Map<String, Mod> jijRootContainerMap;
   private final boolean isEnabled = CrashAssistantConfig.getBoolean("modpack_modlist.enabled") && !PlatformHelp.isLinkDefault();
   private final boolean hasSavedData;

   private ModpackStatusChecker() {
      this.currentModsById = new HashMap<>();
      this.currentModsByJarName = new HashMap<>();
      this.savedModsById = new HashMap<>();
      this.savedModsByJarName = new HashMap<>();
      this.jijRootContainerMap = new HashMap<>();
      if (this.isEnabled) {
         LinkedHashSet<Mod> currentList = ModListUtils.getCurrentModList(true);
         if (currentList != null) {
            for (Mod rootMod : currentList) {
               if (rootMod.getModId() != null) {
                  this.currentModsById.put(rootMod.getModId(), rootMod);
               }

               if (rootMod.getJarName() != null) {
                  this.currentModsByJarName.put(rootMod.getJarName(), rootMod);
               }

               this.mapChildrenToRoot(rootMod, rootMod);
            }
         }

         LinkedHashSet<Mod> savedList = ModListUtils.getSavedModList();
         this.hasSavedData = savedList != null && !savedList.isEmpty();
         if (this.hasSavedData) {
            for (Mod mod : savedList) {
               if (mod.getModId() != null) {
                  this.savedModsById.put(mod.getModId(), mod);
               }

               if (mod.getJarName() != null) {
                  this.savedModsByJarName.put(mod.getJarName(), mod);
               }
            }
         }
      } else {
         this.hasSavedData = false;
      }
   }

   private void mapChildrenToRoot(Mod current, Mod rootContainer) {
      List<Mod> children = current.getJarJarMods();
      if (children != null && !children.isEmpty()) {
         for (Mod child : children) {
            if (child.getModId() != null) {
               this.currentModsById.put(child.getModId(), child);
               this.jijRootContainerMap.put(child.getModId(), rootContainer);
            }

            this.mapChildrenToRoot(child, rootContainer);
         }
      }
   }

   private static synchronized ModpackStatusChecker getInstance() {
      if (instance == null) {
         instance = new ModpackStatusChecker();
      }

      return instance;
   }

   public static ModpackStatus getStatusById(String modId) {
      return modId == null ? ModpackStatus.UNKNOWN : getInstance().resolveStatusById(modId);
   }

   public static ModpackStatus getStatusByFileName(String jarName) {
      return jarName == null ? ModpackStatus.UNKNOWN : getInstance().resolveStatusByFileName(jarName);
   }

   private ModpackStatus resolveStatusById(String modId) {
      if (this.isEnabled && this.hasSavedData) {
         Mod currentMod = this.currentModsById.get(modId);
         if (currentMod != null) {
            Mod rootContainer = this.jijRootContainerMap.get(modId);
            if (rootContainer != null) {
               return this.resolveJarInJarStatus(rootContainer);
            } else {
               Mod savedMod = this.savedModsById.get(modId);
               if (savedMod == null) {
                  return ModpackStatus.ADDED;
               } else {
                  return Objects.equals(currentMod.getVersion(), savedMod.getVersion()) ? ModpackStatus.UNCHANGED : ModpackStatus.UPDATED;
               }
            }
         } else {
            return this.savedModsById.containsKey(modId) ? ModpackStatus.REMOVED : ModpackStatus.UNKNOWN;
         }
      } else {
         return ModpackStatus.UNKNOWN;
      }
   }

   private ModpackStatus resolveStatusByFileName(String jarName) {
      if (this.isEnabled && this.hasSavedData) {
         Mod currentMod = this.currentModsByJarName.get(jarName);
         Mod savedMod = this.savedModsByJarName.get(jarName);
         if (currentMod == null) {
            return savedMod != null ? ModpackStatus.REMOVED : ModpackStatus.UNKNOWN;
         } else if (savedMod == null) {
            return ModpackStatus.ADDED;
         } else {
            return Objects.equals(currentMod.getVersion(), savedMod.getVersion()) ? ModpackStatus.UNCHANGED : ModpackStatus.UPDATED;
         }
      } else {
         return ModpackStatus.UNKNOWN;
      }
   }

   private ModpackStatus resolveJarInJarStatus(Mod currentRootContainer) {
      Mod savedParent = null;
      if (currentRootContainer.getModId() != null) {
         savedParent = this.savedModsById.get(currentRootContainer.getModId());
      }

      if (savedParent == null && currentRootContainer.getJarName() != null) {
         savedParent = this.savedModsByJarName.get(currentRootContainer.getJarName());
      }

      if (savedParent == null) {
         return ModpackStatus.ADDED;
      } else {
         return Objects.equals(savedParent.getVersion(), currentRootContainer.getVersion()) ? ModpackStatus.UNCHANGED : ModpackStatus.UPDATED;
      }
   }
}
