package com.concorddeco.item;

import com.concorddeco.client.bussol.NotebookScreen;
import com.concorddeco.platform.ItemData;
import com.concorddeco.platform.Nbt;
import java.util.List;
import java.util.Optional;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.level.Level;

public class ArtilleryNotebookItem extends Item {
   private static final String TARGET = "Target";

   public ArtilleryNotebookItem(Properties properties) {
      super(properties);
   }

   public static Optional<BlockPos> target(ItemStack stack) {
      CompoundTag tag = ItemData.read(stack);
      return tag != null && tag.contains("Target", 10) ? Optional.of(Nbt.readPos(tag, "Target")) : Optional.empty();
   }

   public static void setTarget(ItemStack stack, @Nullable BlockPos target) {
      if (target == null) {
         ItemData.edit(stack, stored -> stored.remove("Target"));
      } else {
         ItemData.edit(stack, stored -> stored.put("Target", NbtUtils.writeBlockPos(target)));
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (level.isClientSide) {
         NotebookScreen.open(hand, target(stack));
      }

      return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      Optional<BlockPos> target = target(stack);
      if (target.isPresent()) {
         BlockPos pos = target.get();
         tooltip.add(
            Component.translatable("item.concord_deco.artillery_notebook.target", new Object[]{pos.getX(), pos.getY(), pos.getZ()})
               .withStyle(ChatFormatting.GOLD)
         );
      } else {
         tooltip.add(Component.translatable("item.concord_deco.artillery_notebook.empty").withStyle(ChatFormatting.GRAY));
      }

      tooltip.add(Component.translatable("item.concord_deco.artillery_notebook.tooltip").withStyle(ChatFormatting.DARK_GRAY));
   }
}
