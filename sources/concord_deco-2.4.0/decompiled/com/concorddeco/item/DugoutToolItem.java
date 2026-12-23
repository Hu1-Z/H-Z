package com.concorddeco.item;

import com.concorddeco.clutter.Cavity;
import com.concorddeco.dugout.DugoutData;
import com.concorddeco.dugout.DugoutGenerator;
import com.concorddeco.dugout.Lining;
import com.concorddeco.platform.ItemData;
import java.util.List;
import java.util.Set;
import javax.annotation.Nullable;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;

public class DugoutToolItem extends RoomToolItem {
   private static final String STYLE = "Style";

   public DugoutToolItem(Properties properties) {
      super(properties);
   }

   @Nullable
   @Override
   public Set<BlockPos> hollow(Level level, BlockPos start) {
      return Cavity.findCovered(level, start, 4);
   }

   public static int style(ItemStack stack) {
      return ItemData.read(stack) == null ? 0 : Math.floorMod(ItemData.read(stack).getInt("Style"), 3);
   }

   public static Component styleName(int style) {
      return Component.translatable("item.concord_deco.dugout_tool.style." + style);
   }

   public InteractionResult useOn(UseOnContext context) {
      Level level = context.getLevel();
      Player player = context.getPlayer();
      ItemStack stack = context.getItemInHand();
      BlockPos start = context.getClickedPos().relative(context.getClickedFace());
      if (player == null) {
         return InteractionResult.PASS;
      } else if (level.isClientSide) {
         return InteractionResult.SUCCESS;
      } else {
         Set<BlockPos> cavity = this.hollow(level, start);
         if (cavity == null) {
            String problem = !Cavity.isOpen(level, start, level.getBlockState(start)) ? "no_room" : (!Cavity.covered(level, start, 4) ? "sky" : "too_big");
            tell(player, problem, problem.equals("sky") ? 4 : 8000);
            return InteractionResult.FAIL;
         } else {
            DugoutData data = DugoutData.get((ServerLevel)level);
            if (player.isShiftKeyDown()) {
               int removed = data.clear(cavity);
               deselect(stack);
               level.playSound(null, start, SoundEvents.WOOD_BREAK, SoundSource.PLAYERS, 1.0F, 0.8F);
               tell(player, removed > 0 ? "cleared" : "nothing", removed);
               return InteractionResult.CONSUME;
            } else {
               RoomToolItem.Selection selection = selectionIn(stack, level);
               if (selection != null && cavity.contains(selection.origin())) {
                  List<Lining> linings = DugoutGenerator.generate(DugoutGenerator.Site.of(level), cavity, level.random, style(stack));
                  data.replace(cavity, linings);
                  deselect(stack);
                  level.playSound(null, start, SoundEvents.WOOD_PLACE, SoundSource.PLAYERS, 1.0F, 0.8F);
                  level.playSound(null, start, SoundEvents.WOOL_PLACE, SoundSource.PLAYERS, 0.8F, 0.9F);
                  level.playSound(null, start, SoundEvents.GRAVEL_BREAK, SoundSource.PLAYERS, 0.5F, 0.7F);
                  tell(player, "applied", linings.size());
                  return InteractionResult.CONSUME;
               } else {
                  select(stack, level, start, cavity.size());
                  level.playSound(null, start, SoundEvents.BOOK_PAGE_TURN, SoundSource.PLAYERS, 1.0F, 1.0F);
                  tell(player, "selected", cavity.size());
                  return InteractionResult.CONSUME;
               }
            }
         }
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      ItemStack stack = player.getItemInHand(hand);
      if (player.isShiftKeyDown()) {
         if (!level.isClientSide) {
            int next = (style(stack) + 1) % 3;
            ItemData.edit(stack, stored -> stored.putInt("Style", next));
            player.displayClientMessage(Component.translatable("message.concord_deco.dugout_tool.style", new Object[]{styleName(next)}), true);
         }

         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
      } else if (selection(stack) != null) {
         if (!level.isClientSide) {
            deselect(stack);
            tell(player, "deselected", 0);
         }

         return InteractionResultHolder.sidedSuccess(stack, level.isClientSide);
      } else {
         return InteractionResultHolder.pass(stack);
      }
   }

   private static void tell(Player player, String key, int value) {
      player.displayClientMessage(Component.translatable("message.concord_deco.dugout_tool." + key, new Object[]{value}), true);
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.concord_deco.dugout_tool.tooltip").withStyle(ChatFormatting.GRAY));
      tooltip.add(Component.translatable("item.concord_deco.dugout_tool.walls", new Object[]{styleName(style(stack))}).withStyle(ChatFormatting.DARK_AQUA));
      if (selection(stack) != null) {
         tooltip.add(Component.translatable("item.concord_deco.dugout_tool.selected", new Object[]{selection(stack).size()}).withStyle(ChatFormatting.YELLOW));
      }
   }
}
