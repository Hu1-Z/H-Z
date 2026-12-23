package net.mehvahdjukaar.moonlight.api.client.gui;

import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import net.mehvahdjukaar.moonlight.api.platform.configs.ModConfigHolder;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigOption;
import net.mehvahdjukaar.moonlight.api.platform.configs.options.ConfigReloadType;
import net.minecraft.client.gui.screens.Screen;
import org.jetbrains.annotations.Nullable;

public final class ConfigEditSession {
   @Nullable
   private final ModConfigHolder holder;
   private final Screen returnScreen;
   private final Map<ConfigOption<?>, Object> pendingValuesByOption = new IdentityHashMap<>();
   @Nullable
   private ConfigOption<?> expanded;
   private ConfigReloadType requestedReloadType = ConfigReloadType.NONE;

   public ConfigEditSession(ModConfigHolder holder, Screen returnScreen) {
      this.holder = holder;
      this.returnScreen = returnScreen;
   }

   public static ConfigEditSession scratch(Screen returnScreen) {
      return new ConfigEditSession(null, returnScreen);
   }

   public ModConfigHolder configHolder() {
      return this.holder;
   }

   public Screen returnScreen() {
      return this.returnScreen;
   }

   public <T> T valueOrPendingValue(ConfigOption<T> v) {
      return (T)(this.pendingValuesByOption.containsKey(v) ? this.pendingValuesByOption.get(v) : v.get());
   }

   public void put(ConfigOption<?> v, Object value) {
      this.pendingValuesByOption.put(v, value);
   }

   public int unsavedCount() {
      int count = 0;

      for (Entry<ConfigOption<?>, Object> e : this.pendingValuesByOption.entrySet()) {
         if (!Objects.equals(e.getValue(), e.getKey().get())) {
            count++;
         }
      }

      return count;
   }

   public void apply() {
      if (this.holder != null) {
         this.pendingValuesByOption.forEach((v, value) -> {
            if (!Objects.equals(value, v.get())) {
               v.apply(this.holder, value);
               if (v.reloadType().ordinal() > this.requestedReloadType.ordinal()) {
                  this.requestedReloadType = v.reloadType();
               }
            }
         });
      }
   }

   public ConfigReloadType appliedReload() {
      return this.requestedReloadType;
   }

   public void clearPending() {
      this.pendingValuesByOption.clear();
   }

   public boolean isExpanded(ConfigOption<?> v) {
      return this.expanded == v;
   }

   public void toggleExpanded(ConfigOption<?> v) {
      this.expanded = this.expanded == v ? null : v;
   }
}
