package com.concorddeco.block;

import com.concorddeco.init.DecoBlock;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.component.DataComponents;
import net.minecraft.world.item.DyeColor;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.BlockItemStateProperties;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.StateDefinition.Builder;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class PaintableBlock extends DecoStructureBlock {
   public static final EnumProperty<DyeColor> LIGHT = EnumProperty.create("light", DyeColor.class);
   public static final EnumProperty<DyeColor> DARK = EnumProperty.create("dark", DyeColor.class);

   public PaintableBlock(Properties properties, DecoBlock definition) {
      super(properties, definition);
   }

   @Override
   protected void createBlockStateDefinition(Builder<Block, BlockState> builder) {
      super.createBlockStateDefinition(builder);
      builder.add(new Property[]{LIGHT, DARK});
   }

   @Override
   public BlockState stateFor(Direction facing, int cell) {
      return PaintableBlock.Part.unpainted(super.stateFor(facing, cell));
   }

   public static int tint(DyeColor color) {
      return switch (color) {
         case WHITE -> 16777215;
         case BLACK -> 0;
         default -> color.getTextureDiffuseColor() & 16777215;
      };
   }

   public static DyeColor colorOf(ItemStack stack, PaintableBlock.Part part) {
      String value = (String)((BlockItemStateProperties)stack.getOrDefault(DataComponents.BLOCK_STATE, BlockItemStateProperties.EMPTY))
         .properties()
         .get(part.key());
      return value == null ? part.original : DyeColor.byName(value, part.original);
   }

   public static boolean isPainted(ItemStack stack) {
      for (PaintableBlock.Part part : PaintableBlock.Part.values()) {
         if (colorOf(stack, part) != part.original) {
            return true;
         }
      }

      return false;
   }

   public static ItemStack painted(ItemStack stack, PaintableBlock.Part part, DyeColor color) {
      ItemStack result = stack.copyWithCount(1);
      Map<String, String> colours = new LinkedHashMap<>();

      for (PaintableBlock.Part each : PaintableBlock.Part.values()) {
         DyeColor wanted = each == part ? color : colorOf(stack, each);
         if (wanted != each.original) {
            colours.put(each.key(), wanted.getSerializedName());
         }
      }

      if (colours.isEmpty()) {
         result.remove(DataComponents.BLOCK_STATE);
      } else {
         result.set(DataComponents.BLOCK_STATE, new BlockItemStateProperties(colours));
      }

      return result;
   }

   private static ItemStack withColorsOf(ItemStack stack, BlockState state) {
      for (PaintableBlock.Part part : PaintableBlock.Part.values()) {
         stack = painted(stack, part, (DyeColor)state.getValue(part.property)).copyWithCount(stack.getCount());
      }

      return stack;
   }

   @Nullable
   @Override
   public BlockState getStateForPlacement(BlockPlaceContext context) {
      BlockState state = super.getStateForPlacement(context);
      if (state == null) {
         return null;
      }

      for (PaintableBlock.Part part : PaintableBlock.Part.values()) {
         state = (BlockState)state.setValue(part.property, colorOf(context.getItemInHand(), part));
      }

      return state;
   }

   @Override
   protected BlockState otherCell(BlockState placed, BlockState cell) {
      for (PaintableBlock.Part part : PaintableBlock.Part.values()) {
         cell = (BlockState)cell.setValue(part.property, (DyeColor)placed.getValue(part.property));
      }

      return cell;
   }

   public List<ItemStack> getDrops(BlockState state, net.minecraft.world.level.storage.loot.LootParams.Builder params) {
      return super.getDrops(state, params).stream().map(stack -> stack.is(this.asItem()) ? withColorsOf(stack, state) : stack).toList();
   }

   public ItemStack getCloneItemStack(LevelReader level, BlockPos pos, BlockState state) {
      return withColorsOf(super.getCloneItemStack(level, pos, state), state);
   }

   public enum Part {
      LIGHT(PaintableBlock.LIGHT, DyeColor.WHITE),
      DARK(PaintableBlock.DARK, DyeColor.BLACK);

      private final EnumProperty<DyeColor> property;
      private final DyeColor original;

      Part(EnumProperty<DyeColor> property, DyeColor original) {
         this.property = property;
         this.original = original;
      }

      public EnumProperty<DyeColor> property() {
         return this.property;
      }

      public DyeColor original() {
         return this.original;
      }

      public String key() {
         return this.name().toLowerCase(Locale.ROOT);
      }

      @Nullable
      public static PaintableBlock.Part byIndex(int index) {
         return index >= 0 && index < values().length ? values()[index] : null;
      }

      static BlockState unpainted(BlockState state) {
         for (PaintableBlock.Part part : values()) {
            state = (BlockState)state.setValue(part.property, part.original);
         }

         return state;
      }
   }
}
