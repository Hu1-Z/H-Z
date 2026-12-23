package com.mrcrayfish.furniture.refurbished.data;

import java.util.function.BiConsumer;
import java.util.function.Consumer;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootPool.Builder;

public class PlatformLootBuilder {
   public static class Block implements LootBuilder.Block {
      private final Consumer<net.minecraft.world.level.block.Block> dropSelf;
      private final BiConsumer<net.minecraft.world.level.block.Block, Builder> add;

      public Block(Consumer<net.minecraft.world.level.block.Block> dropSelf, BiConsumer<net.minecraft.world.level.block.Block, Builder> add) {
         this.dropSelf = dropSelf;
         this.add = add;
      }

      @Override
      public void self(net.minecraft.world.level.block.Block block) {
         this.dropSelf.accept(block);
      }

      @Override
      public void custom(net.minecraft.world.level.block.Block block, Builder builder) {
         this.add.accept(block, builder);
      }
   }

   public static class Entity implements LootBuilder.Entity {
      private final BiConsumer<EntityType<?>, net.minecraft.world.level.storage.loot.LootTable.Builder> add;

      public Entity(BiConsumer<EntityType<?>, net.minecraft.world.level.storage.loot.LootTable.Builder> add) {
         this.add = add;
      }

      @Override
      public void add(EntityType<?> type, net.minecraft.world.level.storage.loot.LootTable.Builder builder) {
         this.add.accept(type, builder);
      }
   }
}
