package com.moulberry.axiom.editor.widgets;

import com.moulberry.axiom.Axiom;
import com.moulberry.axiom.VersionUtilsNbt;
import com.moulberry.axiom.editor.ImGuiHelper;
import com.moulberry.axiom.i18n.AxiomI18n;
import com.moulberry.axiom.tools.Tool;
import com.moulberry.axiοm.utils.Authorization;
import imgui.moulberry92.ImGui;
import imgui.moulberry92.type.ImString;
import java.nio.file.DirectoryStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Set;
import java.util.Map.Entry;
import java.util.function.Consumer;
import net.minecraft.class_2487;
import net.minecraft.class_2505;
import net.minecraft.class_2507;
import net.minecraft.class_4239;
import org.jetbrains.annotations.Nullable;

public class PresetWidget {
   private final Consumer<class_2487> loadSettings;
   private final Consumer<class_2487> writeSettings;
   private final Path path;
   private final int[] activePreset = new int[]{0};
   private final ImString createPresetName = new ImString(64);
   private PresetWidget.NamedPreset[] loadedPresets = new PresetWidget.NamedPreset[0];
   private String[] presetNames = new String[]{AxiomI18n.getOrDefault("axiom.preset.default", "Default")};
   private final SearchableCombo searchableCombo = new SearchableCombo(new String[0]);
   private boolean loaded = false;
   private Map<String, class_2487> defaultPresets;

   public PresetWidget(Consumer<class_2487> loadSettings, Consumer<class_2487> writeSettings, String identifier, Map<String, class_2487> defaultPresets) {
      this.loadSettings = loadSettings;
      this.writeSettings = writeSettings;
      this.path = Axiom.getInstance().getConfigDirectory().resolve("tool_presets").resolve(identifier);
      this.activePreset[0] = 0;
      this.defaultPresets = defaultPresets;
   }

   public PresetWidget(Consumer<class_2487> loadSettings, Consumer<class_2487> writeSettings, String identifier) {
      this(loadSettings, writeSettings, identifier, null);
   }

   public PresetWidget(Tool tool, String identifier) {
      this(tool::loadSettings, tool::writeSettings, identifier);
   }

   private Set<String> getLoadedDefaults() {
      try {
         Set<String> defaults = new HashSet<>();

         try (DirectoryStream<Path> stream = Files.newDirectoryStream(this.path)) {
            for (Path child : stream) {
               if (child.endsWith(".defaults")) {
                  defaults.addAll(Files.readAllLines(child));
               }
            }
         }

         return defaults;
      } catch (Exception e) {
         return Set.of();
      }
   }

   private void loadPresetsFromDisk(@Nullable Path select) {
      try {
         List<PresetWidget.NamedPreset> namedPresets = new ArrayList<>();

         try (DirectoryStream<Path> stream = Files.newDirectoryStream(this.path)) {
            for (Path child : stream) {
               if (child.toString().endsWith(".nbt")) {
                  class_2487 preset = class_2507.method_30613(child, class_2505.method_53898());
                  Optional<String> nameOptional = VersionUtilsNbt.helperCompoundTagGetString(preset, "Name");
                  if (!nameOptional.isEmpty()) {
                     Optional<class_2487> settingsOptional = VersionUtilsNbt.helperCompoundTagGetCompound(preset, "Settings");
                     if (!settingsOptional.isEmpty()) {
                        String name = nameOptional.get();
                        class_2487 settings = settingsOptional.get();
                        namedPresets.add(new PresetWidget.NamedPreset(name, child, settings));
                     }
                  }
               }
            }
         }

         namedPresets.sort(
            Comparator.<PresetWidget.NamedPreset, String>comparing(presetx -> ((PresetWidget.NamedPreset)presetx).name(), String::compareToIgnoreCase)
               .thenComparing(presetx -> ((PresetWidget.NamedPreset)presetx).path().toString(), String::compareToIgnoreCase)
         );
         List<String> presetNames = new ArrayList<>();
         presetNames.add(AxiomI18n.getOrDefault("axiom.preset.default", "Default"));
         int selectedIndex = -1;

         for (int i = 0; i < namedPresets.size(); i++) {
            PresetWidget.NamedPreset preset = namedPresets.get(i);
            presetNames.add(preset.name());
            if (preset.path.equals(select)) {
               selectedIndex = i + 1;
            }
         }

         this.activePreset[0] = selectedIndex;
         this.presetNames = presetNames.toArray(new String[0]);
         this.searchableCombo.setElements(this.presetNames);
         this.loadedPresets = namedPresets.toArray(new PresetWidget.NamedPreset[0]);
      } catch (Exception e) {
         e.printStackTrace();
         this.activePreset[0] = -1;
         this.presetNames = new String[]{AxiomI18n.getOrDefault("axiom.preset.default", "Default")};
         this.searchableCombo.setElements(this.presetNames);
         this.loadedPresets = new PresetWidget.NamedPreset[0];
      }
   }

   public int getPresetCount() {
      this.loadIfNeeded();
      return this.loadedPresets.length;
   }

   public void setDefault() {
      this.activePreset[0] = 0;
   }

   public void displayImgui(boolean changed) {
      this.displayImgui(changed, true);
   }

   public void displayImgui(boolean changed, boolean canCreatePreset) {
      this.loadIfNeeded();
      if (changed || this.activePreset[0] >= this.presetNames.length) {
         this.activePreset[0] = -1;
      }

      if (this.searchableCombo.render("##PresetCombo", this.activePreset)) {
         if (this.activePreset[0] == 0) {
            this.loadSettings.accept(new class_2487());
         } else if (this.activePreset[0] > 0) {
            this.loadSettings.accept(this.loadedPresets[this.activePreset[0] - 1].settings);
         }
      }

      if (ImGuiHelper.beginPopup("CreatePreset")) {
         ImGui.setNextItemWidth(160.0F);
         ImGui.inputText(AxiomI18n.get("axiom.preset.name"), this.createPresetName);
         if (ImGui.button(AxiomI18n.get("axiom.preset.save"))) {
            String name = ImGuiHelper.getString(this.createPresetName);
            Path saveTo = null;

            try {
               String filename = class_4239.method_19773(this.path, name.toLowerCase(Locale.ROOT).replace(" ", "_"), ".nbt");
               class_2487 settings = new class_2487();
               this.writeSettings.accept(settings);
               class_2487 preset = new class_2487();
               preset.method_10582("Name", name);
               preset.method_10582("Version", Authorization.getUserAgent());
               preset.method_10566("Settings", settings);
               saveTo = this.path.resolve(filename);
               class_2507.method_30614(preset, saveTo);
            } catch (Exception e) {
               e.printStackTrace();
            }

            this.loadPresetsFromDisk(saveTo);
            ImGui.closeCurrentPopup();
         }

         ImGui.endPopup();
      }

      if (this.activePreset[0] < 0) {
         if (canCreatePreset) {
            ImGui.sameLine();
            if (ImGui.button("+")) {
               ImGui.openPopup("CreatePreset");
               this.createPresetName.set("", false);
            }

            ImGuiHelper.tooltip(AxiomI18n.get("axiom.preset.create_new_preset"));
         }
      } else if (this.activePreset[0] > 0) {
         String tooltip = AxiomI18n.get("axiom.preset.delete", this.presetNames[this.activePreset[0]]);
         ImGui.sameLine();
         if (ImGui.button("X")) {
            try {
               PresetWidget.NamedPreset preset = this.loadedPresets[this.activePreset[0] - 1];
               Files.delete(preset.path);
            } catch (Exception e) {
               e.printStackTrace();
            }

            this.loadPresetsFromDisk(null);
         }

         ImGuiHelper.tooltip(tooltip);
      }
   }

   private void loadIfNeeded() {
      if (!this.loaded) {
         this.loaded = true;

         try {
            Files.createDirectories(this.path);
         } catch (Exception e) {
            e.printStackTrace();
         }

         this.loadPresetsFromDisk(null);
         boolean reloadFromDisk = false;
         if (this.defaultPresets != null) {
            Set<String> alreadyLoaded = this.getLoadedDefaults();
            if (!alreadyLoaded.containsAll(this.defaultPresets.keySet())) {
               StringBuilder defaultFile = new StringBuilder();

               label63:
               for (Entry<String, class_2487> entry : this.defaultPresets.entrySet()) {
                  defaultFile.append(entry.getKey());
                  defaultFile.append("\n");
                  if (!alreadyLoaded.contains(entry.getKey())) {
                     for (PresetWidget.NamedPreset loadedPreset : this.loadedPresets) {
                        if (loadedPreset.name.trim().equalsIgnoreCase(entry.getKey().trim())) {
                           continue label63;
                        }
                     }

                     String name = entry.getKey();
                     class_2487 settings = entry.getValue();

                     try {
                        String filename = class_4239.method_19773(this.path, name.toLowerCase(Locale.ROOT).replace(" ", "_"), ".nbt");
                        class_2487 preset = new class_2487();
                        preset.method_10582("Name", name);
                        preset.method_10582("Version", Authorization.getUserAgent());
                        preset.method_10566("Settings", settings);
                        class_2507.method_30614(preset, this.path.resolve(filename));
                        reloadFromDisk = true;
                     } catch (Exception e) {
                        e.printStackTrace();
                     }
                  }
               }

               try {
                  Files.writeString(this.path.resolve(".defaults"), defaultFile.toString());
               } catch (Exception var10) {
               }
            }
         }

         if (reloadFromDisk) {
            this.loadPresetsFromDisk(null);
         }

         this.activePreset[0] = 0;
      }
   }

   private record NamedPreset(String name, Path path, class_2487 settings) {
   }
}
