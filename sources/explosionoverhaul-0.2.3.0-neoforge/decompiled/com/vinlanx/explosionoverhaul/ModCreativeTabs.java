package com.vinlanx.explosionoverhaul;

import java.util.function.Supplier;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredRegister;

public class ModCreativeTabs {
   public static final DeferredRegister<CreativeModeTab> CREATIVE_MODE_TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "explosionoverhaul");
   public static final Supplier<CreativeModeTab> MAIN = CREATIVE_MODE_TABS.register(
      "main",
      () -> CreativeModeTab.builder()
         .icon(() -> new ItemStack((ItemLike)ModItems.MOD_LOGO.get()))
         .title(Component.translatable("itemGroup.explosionoverhaul.main"))
         .displayItems((parameters, output) -> output.accept((ItemLike)ModItems.VINLANX_THE_LIGHT.get()))
         .build()
   );

   public static void register(IEventBus eventBus) {
      CREATIVE_MODE_TABS.register(eventBus);
   }
}
