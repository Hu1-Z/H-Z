package com.concorddeco.init;

import com.concorddeco.platform.Reg;
import com.concorddeco.platform.Registrar;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import javax.annotation.Nullable;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTabs;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

public class ModCreativeTabs {
   public static final Registrar<CreativeModeTab> CREATIVE_MODE_TABS = Registrar.of(Registries.CREATIVE_MODE_TAB);
   public static final Reg<CreativeModeTab> CONCORD_DECO_TAB = CREATIVE_MODE_TABS.register(
      "concord_deco_tab",
      () -> CreativeModeTab.builder()
         .withTabsBefore(new ResourceKey[]{CreativeModeTabs.SPAWN_EGGS})
         .title(Component.translatable("itemGroup.concord_deco"))
         .icon(() -> ModBlocks.BOX_2.asItem().getDefaultInstance())
         .displayItems((parameters, output) -> {
            output.accept(new ItemStack((ItemLike)ModItems.GUIDE_BOOK.get()));
            List<ItemStack> stacks = new ArrayList<>();
            ModBlocks.all().forEach(block -> stacks.add(new ItemStack(block)));
            ModItems.WORKBENCH.forEach(entry -> stacks.add(new ItemStack((ItemLike)entry.item().get())));
            stacks.sort(Comparator.comparingInt(stack -> {
               Category category = categoryOf(stack);
               return category == null ? Integer.MAX_VALUE : category.ordinal();
            }));
            stacks.forEach(output::accept);
         })
         .build()
   );

   @Nullable
   public static Category categoryOf(ItemStack stack) {
      DecoBlock block = DecoBlock.of(stack.getItem());
      return block != null
         ? block.category()
         : ModItems.WORKBENCH.stream().filter(entry -> entry.item().get() == stack.getItem()).map(ModItems.WorkbenchItem::category).findFirst().orElse(null);
   }
}
