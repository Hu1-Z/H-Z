package com.github.talrey.createdeco;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class CreativeTabs {
   public static final String PROPS_KEY = "props_tab";
   public static final String BRICKS_KEY = "bricks_tab";
   private static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "createdeco");
   private static final Supplier<CreativeModeTab> PROPS = TABS.register(
      "props_tab", () -> group("props_tab", () -> BlockRegistry.GREEN_CAGE_LAMPS.get("Brass").asStack())
   );
   private static final Supplier<CreativeModeTab> BRICKS = TABS.register(
      "bricks_tab", () -> group("bricks_tab", () -> BlockRegistry.BRICKS.get(DyeColor.LIGHT_BLUE).get("blue_bricks").asStack())
   );

   public static void register(IEventBus eventBus) {
      TABS.register(eventBus);
   }

   public static CreativeModeTab props() {
      return PROPS.get();
   }

   private static CreativeModeTab group(String name, Supplier<ItemStack> item) {
      return CreativeModeTab.builder().icon(item).title(Component.translatableWithFallback("itemGroup.createdeco." + name, "Create Deco")).build();
   }

   public static CreativeModeTab bricks() {
      return BRICKS.get();
   }
}
