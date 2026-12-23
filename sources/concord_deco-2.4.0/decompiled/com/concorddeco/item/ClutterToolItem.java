package com.concorddeco.item;

import com.concorddeco.clutter.Cavity;
import com.concorddeco.clutter.ClutterData;
import com.concorddeco.clutter.ClutterGenerator;
import com.concorddeco.clutter.Decal;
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

public class ClutterToolItem extends RoomToolItem {
   private static final String DENSITY = "Density";

   public ClutterToolItem(Properties properties) {
      super(properties);
   }

   @Nullable
   @Override
   public Set<BlockPos> hollow(Level level, BlockPos start) {
      Set<BlockPos> closed = Cavity.find(level, start);
      return closed != null ? closed : Cavity.findCovered(level, start, 8);
   }

   public static int density(ItemStack stack) {
      return ItemData.read(stack) == null ? 1 : Math.floorMod(ItemData.read(stack).getInt("Density"), ClutterGenerator.DENSITIES);
   }

   public static Component densityName(int density) {
      return Component.translatable("item.concord_deco.clutter_tool.density." + density);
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
            tell(player, Cavity.isOpen(level, start, level.getBlockState(start)) ? "too_big" : "no_room", 8000);
            return InteractionResult.FAIL;
         } else {
            ClutterData data = ClutterData.get((ServerLevel)level);
            if (player.isShiftKeyDown()) {
               int removed = data.clear(cavity);
               deselect(stack);
               level.playSound(null, start, SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 1.0F, 1.3F);
               tell(player, removed > 0 ? "cleared" : "already_clean", removed);
               return InteractionResult.CONSUME;
            } else {
               RoomToolItem.Selection selection = selectionIn(stack, level);
               if (selection != null && cavity.contains(selection.origin())) {
                  List<Decal> decals = ClutterGenerator.generate(ClutterGenerator.Space.of(level), cavity, level.random, density(stack));
                  data.replace(cavity, decals);
                  deselect(stack);
                  level.playSound(null, start, SoundEvents.BRUSH_GENERIC, SoundSource.PLAYERS, 1.0F, 0.7F);
                  level.playSound(null, start, SoundEvents.SAND_BREAK, SoundSource.PLAYERS, 0.4F, 0.6F);
                  tell(player, "applied", decals.size());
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
            int next = (density(stack) + 1) % ClutterGenerator.DENSITIES;
            ItemData.edit(stack, stored -> stored.putInt("Density", next));
            player.displayClientMessage(Component.translatable("message.concord_deco.clutter_tool.density", new Object[]{densityName(next)}), true);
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
      player.displayClientMessage(Component.translatable("message.concord_deco.clutter_tool." + key, new Object[]{value}), true);
   }

   public void appendHoverText(ItemStack stack, TooltipContext level, List<Component> tooltip, TooltipFlag flag) {
      tooltip.add(Component.translatable("item.concord_deco.clutter_tool.tooltip").withStyle(ChatFormatting.GRAY));
      tooltip.add(Component.translatable("item.concord_deco.clutter_tool.level", new Object[]{densityName(density(stack))}).withStyle(ChatFormatting.DARK_AQUA));
      if (selection(stack) != null) {
         tooltip.add(Component.translatable("item.concord_deco.clutter_tool.selected", new Object[]{selection(stack).size()}).withStyle(ChatFormatting.YELLOW));
      }
   }
}
