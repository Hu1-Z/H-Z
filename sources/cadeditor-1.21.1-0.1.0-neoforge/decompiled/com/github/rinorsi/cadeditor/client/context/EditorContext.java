package com.github.rinorsi.cadeditor.client.context;

import com.github.rinorsi.cadeditor.client.ClientCache;
import com.github.rinorsi.cadeditor.client.ClientUtil;
import com.github.rinorsi.cadeditor.common.ModTexts;
import java.util.List;
import java.util.function.Consumer;
import net.minecraft.client.Minecraft;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;

public abstract class EditorContext<T extends EditorContext<T>> {
   private CompoundTag tag;
   protected Component errorTooltip;
   protected boolean canSaveToVault;
   private boolean isSaveToVault = false;
   private boolean isCopyCommand = false;
   private final Consumer<T> action;

   public EditorContext(CompoundTag tag, Component errorTooltip, boolean canSaveToVault, Consumer<T> action) {
      this.tag = tag;
      this.errorTooltip = errorTooltip;
      this.canSaveToVault = canSaveToVault;
      this.action = action;
   }

   public CompoundTag getTag() {
      return this.tag;
   }

   public void setTag(CompoundTag tag) {
      this.tag = tag;
   }

   public Component getErrorTooltip() {
      return this.errorTooltip;
   }

   public boolean hasPermission() {
      return this.errorTooltip == null;
   }

   public void update() {
      if (this.isSaveToVault() && this.canSaveToVault()) {
         this.saveToVault();
      }

      if (this.isCopyCommand()) {
         Minecraft.getInstance().keyboardHandler.setClipboard(this.getCommand());
         ClientUtil.showMessage(this.getCopySuccessMessage());
      }

      if (this.hasPermission() && this.action != null) {
         this.action.accept((T)this);
      }
   }

   public boolean canSaveToVault() {
      return this.canSaveToVault;
   }

   public boolean isSaveToVault() {
      return this.isSaveToVault;
   }

   public void setSaveToVault(boolean isSaveToVault) {
      this.isSaveToVault = isSaveToVault;
   }

   public boolean isCopyCommand() {
      return this.isCopyCommand;
   }

   public void setCopyCommand(boolean copyCommand) {
      this.isCopyCommand = copyCommand;
   }

   public void saveToVault() {
   }

   public abstract MutableComponent getTargetName();

   public MutableComponent getCommandTooltip() {
      return ModTexts.copyCommand(this.getCommandName());
   }

   public abstract String getCommandName();

   protected abstract String getCommand();

   protected MutableComponent getCopySuccessMessage() {
      return ModTexts.Messages.successCopyClipboard(this.getCommandName());
   }

   public List<String> getStringSuggestions(List<String> path) {
      if (path != null && !path.isEmpty()) {
         String key = lastKey(path);
         if (key == null) {
            return List.of();
         } else {
            return equalsAnyIgnoreCase(key, "LootTable", "LootTableId", "loot_table", "loot_table_id") ? ClientCache.getLootTableSuggestions() : List.of();
         }
      } else {
         return List.of();
      }
   }

   protected static String lastKey(List<String> path) {
      return path != null && !path.isEmpty() ? path.get(path.size() - 1) : null;
   }

   protected static String previousNamedKey(List<String> path, int depth) {
      if (path != null && !path.isEmpty() && depth > 0) {
         int remaining = depth;

         for (int i = path.size() - 2; i >= 0; i--) {
            String candidate = path.get(i);
            if (!isIndexElement(candidate)) {
               if (--remaining == 0) {
                  return candidate;
               }
            }
         }

         return null;
      } else {
         return null;
      }
   }

   protected static boolean pathContains(List<String> path, String key) {
      if (path != null && key != null) {
         for (String element : path) {
            if (!isIndexElement(element) && key.equals(element)) {
               return true;
            }
         }

         return false;
      } else {
         return false;
      }
   }

   protected static boolean equalsAnyIgnoreCase(String value, String... candidates) {
      if (value == null) {
         return false;
      }

      for (String candidate : candidates) {
         if (candidate != null && value.equalsIgnoreCase(candidate)) {
            return true;
         }
      }

      return false;
   }

   private static boolean isIndexElement(String value) {
      return value != null && value.startsWith("[") && value.endsWith("]");
   }
}
