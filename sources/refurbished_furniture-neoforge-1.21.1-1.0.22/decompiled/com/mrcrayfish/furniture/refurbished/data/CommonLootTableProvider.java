package com.mrcrayfish.furniture.refurbished.data;

import com.mrcrayfish.framework.Registration;
import com.mrcrayfish.furniture.refurbished.block.DoorMatBlock;
import com.mrcrayfish.furniture.refurbished.core.ModDataComponents;
import net.minecraft.core.component.DataComponentType;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.storage.loot.LootPool;
import net.minecraft.world.level.storage.loot.LootPool.Builder;
import net.minecraft.world.level.storage.loot.entries.LootItem;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction;
import net.minecraft.world.level.storage.loot.functions.CopyNameFunction;
import net.minecraft.world.level.storage.loot.functions.CopyComponentsFunction.Source;
import net.minecraft.world.level.storage.loot.functions.CopyNameFunction.NameSource;
import net.minecraft.world.level.storage.loot.providers.number.ConstantValue;

public class CommonLootTableProvider {
   public static class Block {
      public static void accept(LootBuilder.Block builder) {
         Registration.get(Registries.BLOCK).stream().filter(entry -> entry.getId().getNamespace().equals("refurbished_furniture")).forEach(entry -> {
            net.minecraft.world.level.block.Block block = (net.minecraft.world.level.block.Block)entry.get();
            if (block instanceof DropWithName) {
               builder.custom(block, createDropWithName(block));
            } else if (block instanceof DoorMatBlock) {
               builder.custom(block, createDoorMatLootPool(block));
            } else {
               builder.self(block);
            }
         });
      }

      private static Builder createDoorMatLootPool(net.minecraft.world.level.block.Block block) {
         return LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1.0F))
            .add(
               LootItem.lootTableItem(block)
                  .apply(CopyComponentsFunction.copyComponents(Source.BLOCK_ENTITY).include((DataComponentType)ModDataComponents.PALETTE_IMAGE.get()))
            );
      }

      private static Builder createDropWithName(net.minecraft.world.level.block.Block block) {
         return LootPool.lootPool()
            .setRolls(ConstantValue.exactly(1.0F))
            .add(LootItem.lootTableItem(block).apply(CopyNameFunction.copyName(NameSource.BLOCK_ENTITY)));
      }
   }

   public static class Entity {
      public static void accept(LootBuilder.Entity builder) {
      }
   }
}
