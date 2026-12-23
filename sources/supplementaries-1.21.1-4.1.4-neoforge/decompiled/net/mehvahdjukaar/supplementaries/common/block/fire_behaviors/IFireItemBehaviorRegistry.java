package net.mehvahdjukaar.supplementaries.common.block.fire_behaviors;

import net.minecraft.world.level.ItemLike;

public interface IFireItemBehaviorRegistry {
   void registerCannonBehavior(ItemLike var1, IFireItemBehavior var2);

   void registerPresentBehavior(ItemLike var1, IFireItemBehavior var2);
}
