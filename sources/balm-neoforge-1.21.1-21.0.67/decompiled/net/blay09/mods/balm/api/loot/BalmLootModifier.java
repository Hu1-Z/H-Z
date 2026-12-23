package net.blay09.mods.balm.api.loot;

import java.util.List;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.storage.loot.LootContext;
import net.minecraft.world.level.storage.loot.LootTable;
import org.jetbrains.annotations.Nullable;

public interface BalmLootModifier {
   @Deprecated
   default void apply(LootContext context, List<ItemStack> loot) {
      this.apply(context, loot, null);
   }

   default void apply(LootContext context, List<ItemStack> loot, @Nullable ResourceKey<LootTable> lootTableId) {
      this.apply(context, loot);
   }
}
