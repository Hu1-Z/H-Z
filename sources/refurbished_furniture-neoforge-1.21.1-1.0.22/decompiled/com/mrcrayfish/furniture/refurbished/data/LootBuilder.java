package com.mrcrayfish.furniture.refurbished.data;

import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootPool.Builder;

public class LootBuilder {
   public interface Block {
      void self(net.minecraft.world.level.block.Block var1);

      void custom(net.minecraft.world.level.block.Block var1, Builder var2);
   }

   public interface Entity {
      void add(EntityType<?> var1, net.minecraft.world.level.storage.loot.LootTable.Builder var2);
   }
}
