package com.vinlanx.explosionoverhaul;

import java.util.function.Supplier;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModItems {
   public static final DeferredRegister<Item> ITEMS = DeferredRegister.create(BuiltInRegistries.ITEM, "explosionoverhaul");
   public static final Supplier<Item> VINLANX_THE_LIGHT = ITEMS.register(
      "vinlanx_the_light", () -> new VinlanxTheLightItem(ModBlocks.VINLANX_THE_LIGHT.get(), new Properties())
   );
   public static final Supplier<Item> MOD_LOGO = ITEMS.register("mod_logo", () -> new Item(new Properties()));

   public static void register(IEventBus eventBus) {
      ITEMS.register(eventBus);
   }
}
