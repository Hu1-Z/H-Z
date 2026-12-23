package com.railwayteam.railways.content.buffer;

import com.tterrag.registrate.util.nullness.NonNullBiFunction;
import com.tterrag.registrate.util.nullness.NonNullFunction;
import com.tterrag.registrate.util.nullness.NonNullSupplier;
import java.util.Map;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class BlockStateBlockItem<T extends Comparable<T>> extends BlockItem {
   protected final Property<T> property;
   protected final T value;
   protected final boolean primary;

   protected BlockStateBlockItem(Block block, Properties properties, Property<T> property, T value, boolean primary) {
      super(block, properties);
      this.property = property;
      this.value = value;
      this.primary = primary;
   }

   public static <T extends Comparable<T>> NonNullBiFunction<Block, Properties, BlockStateBlockItem<T>> create(Property<T> property, T value, boolean primary) {
      return (b, p) -> new BlockStateBlockItem(b, p, property, value, primary);
   }

   public static <T extends Comparable<T>> NonNullFunction<Properties, BlockStateBlockItem<T>> create(
      NonNullSupplier<Block> blockSupplier, Property<T> property, T value, boolean primary
   ) {
      return p -> new BlockStateBlockItem((Block)blockSupplier.get(), p, property, value, primary);
   }

   @NotNull
   public String getDescriptionId() {
      return this.getOrCreateDescriptionId();
   }

   @Nullable
   protected BlockState getPlacementState(@NotNull BlockPlaceContext context) {
      BlockState blockState = this.getBlock().getStateForPlacement(context);
      if (blockState != null) {
         blockState = (BlockState)blockState.setValue(this.property, this.value);
      }

      return blockState != null && this.canPlace(context, blockState) ? blockState : null;
   }

   public void registerBlocks(@NotNull Map<Block, Item> blockToItemMap, @NotNull Item item) {
      if (this.primary) {
         super.registerBlocks(blockToItemMap, item);
      }
   }
}
