package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.client.BuiltinParticleResponseMultipliers;
import com.macatmovie.livingwind.client.DefaultEntryVisibility;
import com.macatmovie.livingwind.client.ParticleWindFilter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ParticleResponseMultiplierListScreen extends GroupedConfigListScreen {
   private final Map<String, String> overrides = new LinkedHashMap<>();
   private final Map<String, EditBox> boxes = new LinkedHashMap<>();

   public ParticleResponseMultiplierListScreen(Screen parent) {
      super(parent, "Particle Wind Response Multipliers");
      ParticleWindFilter.migrateLegacyStreamsDefaults();
      Iterator var2 = ((List)ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.get()).iterator();

      while (true) {
         String id;
         String value;
         while (true) {
            if (!var2.hasNext()) {
               return;
            }

            String raw = (String)var2.next();
            int eq = raw.lastIndexOf(61);
            if (eq > 0) {
               id = raw.substring(0, eq).trim();
               value = raw.substring(eq + 1).trim();

               try {
                  if (!BuiltinParticleResponseMultipliers.isDefault(id) || Float.parseFloat(value) != BuiltinParticleResponseMultipliers.defaultValue(id)) {
                     break;
                  }
               } catch (NumberFormatException var8) {
                  break;
               }
            }
         }

         this.overrides.put(id, value);
      }
   }

   @Override
   protected String helpText() {
      return "1.0 = normal response, 0 = stationary, 10 = maximum response.";
   }

   @Override
   protected List<GroupedConfigListScreen.Entry> entries() {
      Set<String> all = new LinkedHashSet<>(
         DefaultEntryVisibility.installedOnly() ? BuiltinParticleResponseMultipliers.installedDefaults() : BuiltinParticleResponseMultipliers.allDefaults()
      );
      all.addAll(this.overrides.keySet());
      List<GroupedConfigListScreen.Entry> result = new ArrayList<>();

      for (String id : all) {
         result.add(new GroupedConfigListScreen.Entry(id, BuiltinParticleResponseMultipliers.isDefault(id), this.overrides.containsKey(id)));
      }

      return result;
   }

   private String value(String id) {
      return this.overrides.getOrDefault(id, Float.toString(BuiltinParticleResponseMultipliers.defaultValue(id)));
   }

   @Override
   protected void addEntryWidgets(GroupedConfigListScreen.Entry e, int left, int y) {
      EditBox box = new EditBox(this.font, left + 301, y, 80, 20, Component.literal("Multiplier"));
      box.setFilter(v -> v.isEmpty() || v.matches("\\d*(?:\\.\\d*)?"));
      box.setValue(this.value(e.id()));
      box.setEditable(!e.builtin() || this.editDefaults);
      box.setResponder(v -> this.update(e.id(), v));
      this.boxes.put(e.id(), this.addRowWidget(box));
      if (!e.builtin() || this.editDefaults) {
         OnPress reset = b -> {
            this.commitVisible();
            this.overrides.remove(e.id());
            this.refreshRows();
         };
         this.addRowWidget(
            e.builtin()
               ? new RestoreDefaultButton(left + 413, y, 25, 20, reset, "Reset to default multiplier")
               : Button.builder(Component.literal("×"), reset)
                  .tooltip(Tooltip.create(Component.literal("Remove custom multiplier")))
                  .bounds(left + 413, y, 25, 20)
                  .build()
         );
      }
   }

   private void update(String id, String raw) {
      if (raw != null && !raw.isBlank()) {
         try {
            double n = Double.parseDouble(raw);
            if (Double.isFinite(n) && n >= 0.0 && n <= 10.0) {
               this.overrides.put(id, raw);
            }
         } catch (NumberFormatException var5) {
         }
      }
   }

   @Override
   protected void beforeRowsChange() {
      this.commitVisible();
   }

   private void commitVisible() {
      for (Map.Entry<String, EditBox> e : this.boxes.entrySet()) {
         if (!BuiltinParticleResponseMultipliers.isDefault(e.getKey()) || this.overrides.containsKey(e.getKey())) {
            this.update(e.getKey(), e.getValue().getValue());
         }
      }

      this.boxes.clear();
   }

   private void add(String id) {
      this.overrides.putIfAbsent(id, "1.0");
      this.refreshRows();
   }

   @Override
   protected void onAddEntry() {
      this.minecraft
         .setScreen(new ParticlePickerScreen(this, new HashSet<>(this.allIds()), this::add, Component.literal("Add Particle Response"), id -> false));
   }

   private List<String> allIds() {
      List<String> ids = new ArrayList<>();

      for (GroupedConfigListScreen.Entry e : this.entries()) {
         ids.add(e.id());
      }

      return ids;
   }

   @Override
   protected void onSave() {
      List<String> encoded = new ArrayList<>();

      for (Map.Entry<String, String> e : this.overrides.entrySet()) {
         encoded.add(e.getKey() + "=" + e.getValue());
      }

      ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.set(encoded);
      ClientWindConfig.PARTICLE_RESPONSE_MULTIPLIERS.save();
      ParticleWindFilter.refresh();
      this.minecraft.setScreen(this.parent);
   }
}
