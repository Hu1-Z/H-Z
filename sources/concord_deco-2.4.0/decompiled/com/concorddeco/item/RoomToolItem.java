package com.concorddeco.item;

import com.concorddeco.platform.ItemData;
import com.concorddeco.platform.Nbt;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.level.Level;

public abstract class RoomToolItem extends Item {
   private static final String SELECTION = "Selection";

   protected RoomToolItem(Properties properties) {
      super(properties);
   }

   @Nullable
   public abstract Set<BlockPos> hollow(Level var1, BlockPos var2);

   @Nullable
   public static RoomToolItem.Selection selection(ItemStack stack) {
      CompoundTag tag = ItemData.read(stack);
      if (tag != null && tag.contains("Selection")) {
         CompoundTag selection = tag.getCompound("Selection");
         return new RoomToolItem.Selection(Nbt.readPos(selection, "Pos"), selection.getString("Dimension"), selection.getInt("Size"));
      } else {
         return null;
      }
   }

   @Nullable
   public static RoomToolItem.Selection selectionIn(ItemStack stack, Level level) {
      RoomToolItem.Selection selection = selection(stack);
      return selection != null && selection.dimension().equals(level.dimension().location().toString()) ? selection : null;
   }

   protected static void select(ItemStack stack, Level level, BlockPos origin, int size) {
      CompoundTag selection = new CompoundTag();
      selection.put("Pos", NbtUtils.writeBlockPos(origin));
      selection.putString("Dimension", level.dimension().location().toString());
      selection.putInt("Size", size);
      ItemData.edit(stack, stored -> stored.put("Selection", selection));
   }

   protected static void deselect(ItemStack stack) {
      if (ItemData.read(stack) != null) {
         ItemData.edit(stack, stored -> stored.remove("Selection"));
      }
   }

   public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged) {
      return slotChanged || oldStack.getItem() != newStack.getItem();
   }

   public record Selection(BlockPos origin, String dimension, int size) {
   }
}
