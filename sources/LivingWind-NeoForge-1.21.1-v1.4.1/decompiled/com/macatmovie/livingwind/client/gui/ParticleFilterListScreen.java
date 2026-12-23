package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.client.BuiltinParticleBlacklist;
import com.macatmovie.livingwind.client.DefaultEntryVisibility;
import com.macatmovie.livingwind.client.ParticleWindFilter;
import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ParticleFilterListScreen extends GroupedConfigListScreen {
   private final List<String> custom = new ArrayList<>();
   private final Set<String> exceptions = new HashSet<>();

   public ParticleFilterListScreen(Screen parent) {
      super(parent, "Living Wind Particle Blacklist");
      this.custom.addAll((Collection<? extends String>)ClientWindConfig.PARTICLE_FILTER.get());
      this.exceptions.addAll((Collection<? extends String>)ClientWindConfig.BUILTIN_BLACKLIST_EXCEPTIONS.get());
   }

   @Override
   protected String helpText() {
      return "Listed particles ignore generic wind. Unlock to exempt a built-in preset.";
   }

   @Override
   protected List<GroupedConfigListScreen.Entry> entries() {
      Map<String, GroupedConfigListScreen.Entry> map = new LinkedHashMap<>();

      for (String id : BuiltinParticleBlacklist.installedIds()) {
         if (!this.exceptions.contains(id) && (!DefaultEntryVisibility.installedOnly() || DefaultEntryVisibility.particleInstalled(id))) {
            map.put(id, new GroupedConfigListScreen.Entry(id, true, false));
         }
      }

      for (String id : this.custom) {
         map.put(id, new GroupedConfigListScreen.Entry(id, BuiltinParticleBlacklist.contains(id), true));
      }

      return new ArrayList<>(map.values());
   }

   @Override
   protected void addEntryWidgets(GroupedConfigListScreen.Entry entry, int left, int y) {
      if (!entry.builtin() || this.editDefaults) {
         this.addRowWidget(Button.builder(Component.literal("×"), b -> {
            if (entry.builtin()) {
               this.exceptions.add(entry.id());
               this.custom.remove(entry.id());
            } else {
               this.custom.remove(entry.id());
            }

            this.refreshRows();
         }).tooltip(Tooltip.create(Component.literal("Remove this entry (built-ins can be restored)"))).bounds(left + 413, y, 25, 20).build());
      }
   }

   @Override
   protected void addExtraFooter(int left, int y) {
      this.addRenderableWidget(Button.builder(Component.literal("Restore Defaults"), b -> {
         this.exceptions.clear();
         this.refreshRows();
      }).tooltip(Tooltip.create(Component.literal("Restore all removed built-in particle blacklist entries"))).bounds(left, y, 107, 20).build());
   }

   private void add(String id) {
      if (BuiltinParticleBlacklist.contains(id)) {
         this.exceptions.remove(id);
         this.custom.remove(id);
      } else if (!this.custom.contains(id)) {
         this.custom.add(id);
      }

      this.refreshRows();
   }

   @Override
   protected void onAddEntry() {
      this.minecraft
         .setScreen(
            new ParticlePickerScreen(
               this,
               new HashSet<>(this.currentEntries()),
               this::add,
               Component.literal("Add Particles to Blacklist"),
               id -> BuiltinParticleBlacklist.contains(id) && !this.exceptions.contains(id)
            )
         );
   }

   private List<String> currentEntries() {
      List<String> ids = new ArrayList<>();

      for (GroupedConfigListScreen.Entry e : this.entries()) {
         ids.add(e.id());
      }

      return ids;
   }

   @Override
   protected void onSave() {
      ClientWindConfig.PARTICLE_FILTER.set(new ArrayList<>(this.custom));
      ClientWindConfig.BUILTIN_BLACKLIST_EXCEPTIONS.set(new ArrayList<>(this.exceptions));
      ClientWindConfig.PARTICLE_FILTER.save();
      ClientWindConfig.BUILTIN_BLACKLIST_EXCEPTIONS.save();
      ParticleWindFilter.refresh();
      this.minecraft.setScreen(this.parent);
   }
}
