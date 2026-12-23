package net.geforcemods.securitycraft.misc;

import java.util.function.Supplier;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.items.ModuleItem;

public enum ModuleType {
   REDSTONE(SCContent.REDSTONE_MODULE),
   ALLOWLIST(SCContent.ALLOWLIST_MODULE),
   DENYLIST(SCContent.DENYLIST_MODULE),
   HARMING(SCContent.HARMING_MODULE),
   SMART(SCContent.SMART_MODULE),
   STORAGE(SCContent.STORAGE_MODULE),
   DISGUISE(SCContent.DISGUISE_MODULE),
   SPEED(SCContent.SPEED_MODULE);

   private Supplier<ModuleItem> module;

   ModuleType(Supplier<ModuleItem> moduleItem) {
      this.module = moduleItem;
   }

   public ModuleItem getItem() {
      return this.module.get();
   }

   public String getTranslationKey() {
      return this.getItem().getDescriptionId();
   }
}
