package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.client.DefaultEntryVisibility;
import com.macatmovie.livingwind.config.WindConfig;
import com.macatmovie.livingwind.wind.BuiltinProjectileBlacklist;
import com.macatmovie.livingwind.wind.ProjectileWindBlacklist;
import java.util.ArrayList;
import java.util.Collection;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class ProjectileBlacklistScreen extends GroupedConfigListScreen {
   private final List<String> custom = new ArrayList<>();
   private final Set<String> exceptions = new LinkedHashSet<>();

   public ProjectileBlacklistScreen(Screen parent) {
      super(parent, "Entity Wind - Projectile Blacklist");
      this.custom.addAll((Collection<? extends String>)WindConfig.ENTITY_WIND_PROJECTILE_BLACKLIST.get());
      this.exceptions.addAll((Collection<? extends String>)WindConfig.ENTITY_WIND_PROJECTILE_BLACKLIST_EXCEPTIONS.get());
   }

   @Override
   protected String helpText() {
      return "Listed projectile types ignore entity wind when projectile wind is enabled.";
   }

   @Override
   protected List<GroupedConfigListScreen.Entry> entries() {
      Map<String, GroupedConfigListScreen.Entry> map = new LinkedHashMap<>();

      for (String id : BuiltinProjectileBlacklist.IDS) {
         if (!this.exceptions.contains(id) && (!DefaultEntryVisibility.installedOnly() || DefaultEntryVisibility.entityInstalled(id))) {
            map.put(id, new GroupedConfigListScreen.Entry(id, true, false));
         }
      }

      for (String id : this.custom) {
         map.put(id, new GroupedConfigListScreen.Entry(id, BuiltinProjectileBlacklist.contains(id), true));
      }

      return new ArrayList<>(map.values());
   }

   @Override
   protected void addEntryWidgets(GroupedConfigListScreen.Entry e, int left, int y) {
      if (!e.builtin() || this.editDefaults) {
         this.addRowWidget(Button.builder(Component.literal("×"), b -> {
            if (e.builtin()) {
               this.exceptions.add(e.id());
               this.custom.remove(e.id());
            } else {
               this.custom.remove(e.id());
            }

            this.refreshRows();
         }).tooltip(Tooltip.create(Component.literal("Remove exclusion"))).bounds(left + 413, y, 25, 20).build());
      }
   }

   @Override
   protected void addExtraFooter(int left, int y) {
      this.addRenderableWidget(Button.builder(Component.literal("Restore Defaults"), b -> {
         this.exceptions.clear();
         this.refreshRows();
      }).tooltip(Tooltip.create(Component.literal("Restore all removed built-in projectile exclusions"))).bounds(left, y, 107, 20).build());
   }

   private void add(String id) {
      if (BuiltinProjectileBlacklist.contains(id)) {
         this.exceptions.remove(id);
         this.custom.remove(id);
      } else if (!this.custom.contains(id)) {
         this.custom.add(id);
      }

      this.refreshRows();
   }

   @Override
   protected void onAddEntry() {
      Set<String> ids = new HashSet<>();

      for (GroupedConfigListScreen.Entry e : this.entries()) {
         ids.add(e.id());
      }

      this.minecraft
         .setScreen(
            new ProjectileTypePickerScreen(
               this,
               ids,
               this::add,
               Component.literal("Add Projectile Exclusion"),
               id -> BuiltinProjectileBlacklist.contains(id) && !this.exceptions.contains(id)
            )
         );
   }

   @Override
   protected void onSave() {
      WindConfig.ENTITY_WIND_PROJECTILE_BLACKLIST.set(new ArrayList<>(this.custom));
      WindConfig.ENTITY_WIND_PROJECTILE_BLACKLIST_EXCEPTIONS.set(new ArrayList<>(this.exceptions));
      WindConfig.ENTITY_WIND_PROJECTILE_BLACKLIST.save();
      WindConfig.ENTITY_WIND_PROJECTILE_BLACKLIST_EXCEPTIONS.save();
      ProjectileWindBlacklist.refresh();
      this.minecraft.setScreen(this.parent);
   }
}
