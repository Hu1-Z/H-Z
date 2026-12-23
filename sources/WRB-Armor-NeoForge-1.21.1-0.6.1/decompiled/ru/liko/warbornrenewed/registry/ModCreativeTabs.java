package ru.liko.warbornrenewed.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.ItemLike;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;
import ru.liko.warbornrenewed.content.item.BinocularItem;
import ru.liko.warbornrenewed.content.item.RebBackpackItem;

public final class ModCreativeTabs {
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "warbornrenewed");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> ARMOR = TABS.register(
      "armor",
      () -> CreativeModeTab.builder()
         .title(Component.translatable("itemGroup.warbornrenewed.armor"))
         .icon(
            () -> ModItems.armorPieces()
               .stream()
               .findFirst()
               .map(entry -> new ItemStack((ItemLike)entry.get()))
               .orElseGet(() -> new ItemStack(Items.NETHERITE_HELMET))
         )
         .displayItems((parameters, output) -> {
            ModItems.armorPieces().forEach(entry -> output.accept(((Item)entry.get()).getDefaultInstance()));
            output.accept(((BinocularItem)ModItems.BINOCULAR.get()).getDefaultInstance());
            ModItems.rebBackpacks().forEach(entry -> output.accept(((RebBackpackItem)entry.get()).getDefaultInstance()));
         })
         .build()
   );

   private ModCreativeTabs() {
   }

   public static void register(IEventBus eventBus) {
      TABS.register(eventBus);
   }
}
