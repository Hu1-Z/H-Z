package com.copycatsplus.copycats.compat.recipe_viewers;

import com.copycatsplus.copycats.CCCreativeTabs;
import com.copycatsplus.copycats.config.FeatureToggle;
import com.tterrag.registrate.util.entry.ItemProviderEntry;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.stack.EmiStack;

@EmiEntrypoint
public class CopycatsEMI implements EmiPlugin {
   public static EmiRegistry REGISTRY;

   public void register(EmiRegistry emiRegistry) {
      REGISTRY = emiRegistry;
   }

   public static void refreshItemList() {
      if (REGISTRY != null) {
         CCCreativeTabs.DECORATIVE.stream().map(ItemProviderEntry::asStack).map(EmiStack::of).forEach(REGISTRY::removeEmiStacks);
         CCCreativeTabs.FUNCTIONAL.stream().map(ItemProviderEntry::asStack).map(EmiStack::of).forEach(REGISTRY::removeEmiStacks);
         CCCreativeTabs.DECORATIVE
            .stream()
            .filter(x -> FeatureToggle.isEnabled(x.getId()))
            .map(ItemProviderEntry::asStack)
            .map(EmiStack::of)
            .forEach(REGISTRY::addEmiStack);
         CCCreativeTabs.FUNCTIONAL
            .stream()
            .filter(x -> FeatureToggle.isEnabled(x.getId()))
            .map(ItemProviderEntry::asStack)
            .map(EmiStack::of)
            .forEach(REGISTRY::addEmiStack);
      }
   }
}
