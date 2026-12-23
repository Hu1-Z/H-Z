package com.macatmovie.livingwind.client.gui;

import com.macatmovie.livingwind.client.AmbientEmitterBlocks;
import com.macatmovie.livingwind.client.DefaultEntryVisibility;
import com.macatmovie.livingwind.config.ClientWindConfig;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public final class AmbientEmitterListScreen extends GroupedConfigListScreen {
   private final Map<String, AmbientEmitterBlocks.Kind> overrides = new LinkedHashMap<>();

   public AmbientEmitterListScreen(Screen parent) {
      super(parent, "Ambient Pixel Block Emitters");

      for (String raw : (List)ClientWindConfig.AMBIENT_BLOCK_EMITTER_OVERRIDES.get()) {
         if (AmbientEmitterBlocks.validEntry(raw)) {
            int eq = raw.lastIndexOf(61);
            this.overrides
               .put(
                  raw.substring(0, eq).trim().toLowerCase(Locale.ROOT),
                  AmbientEmitterBlocks.Kind.valueOf(raw.substring(eq + 1).trim().toUpperCase(Locale.ROOT))
               );
         }
      }
   }

   @Override
   protected String helpText() {
      return "Click emitter types to cycle; NONE disables pixels for the selected block.";
   }

   @Override
   protected List<GroupedConfigListScreen.Entry> entries() {
      Set<String> ids = new LinkedHashSet<>(
         DefaultEntryVisibility.installedOnly() ? AmbientEmitterBlocks.installedDefaults() : AmbientEmitterBlocks.allDefaults()
      );
      ids.addAll(this.overrides.keySet());
      List<GroupedConfigListScreen.Entry> result = new ArrayList<>();

      for (String id : ids) {
         result.add(new GroupedConfigListScreen.Entry(id, AmbientEmitterBlocks.isDefault(id), this.overrides.containsKey(id)));
      }

      return result;
   }

   private AmbientEmitterBlocks.Kind value(String id) {
      return this.overrides.getOrDefault(id, AmbientEmitterBlocks.defaultKind(id));
   }

   @Override
   protected void addEntryWidgets(GroupedConfigListScreen.Entry e, int left, int y) {
      Button b = Button.builder(Component.literal(this.value(e.id()).name()), button -> {
         AmbientEmitterBlocks.Kind[] kinds = AmbientEmitterBlocks.Kind.values();
         AmbientEmitterBlocks.Kind next = kinds[(this.value(e.id()).ordinal() + 1) % kinds.length];
         if (e.builtin() && next == AmbientEmitterBlocks.defaultKind(e.id())) {
            this.overrides.remove(e.id());
         } else {
            this.overrides.put(e.id(), next);
         }

         button.setMessage(Component.literal(next.name()));
      }).tooltip(Tooltip.create(Component.literal("Cycle emitter category; NONE disables this block"))).bounds(left + 301, y, 101, 20).build();
      b.active = !e.builtin() || this.editDefaults;
      this.addRowWidget(b);
      if (!e.builtin() || this.editDefaults) {
         OnPress reset = button -> {
            this.overrides.remove(e.id());
            this.refreshRows();
         };
         this.addRowWidget(
            e.builtin()
               ? new RestoreDefaultButton(left + 413, y, 25, 20, reset, "Reset to built-in type")
               : Button.builder(Component.literal("×"), reset)
                  .tooltip(Tooltip.create(Component.literal("Remove custom entry")))
                  .bounds(left + 413, y, 25, 20)
                  .build()
         );
      }
   }

   private void add(String id) {
      this.overrides.putIfAbsent(id, AmbientEmitterBlocks.Kind.DUST);
      this.refreshRows();
   }

   @Override
   protected void onAddEntry() {
      Set<String> ids = new HashSet<>();

      for (GroupedConfigListScreen.Entry e : this.entries()) {
         ids.add(e.id());
      }

      this.minecraft.setScreen(new BlockPickerScreen(this, ids, this::add));
   }

   @Override
   protected void onSave() {
      List<String> encoded = new ArrayList<>();

      for (Map.Entry<String, AmbientEmitterBlocks.Kind> e : this.overrides.entrySet()) {
         encoded.add(e.getKey() + "=" + e.getValue().name());
      }

      ClientWindConfig.AMBIENT_BLOCK_EMITTER_OVERRIDES.set(encoded);
      ClientWindConfig.AMBIENT_BLOCK_EMITTER_OVERRIDES.save();
      this.minecraft.setScreen(this.parent);
   }
}
