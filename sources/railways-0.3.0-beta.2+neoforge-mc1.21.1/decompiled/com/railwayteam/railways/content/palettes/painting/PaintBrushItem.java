package com.railwayteam.railways.content.palettes.painting;

import com.railwayteam.railways.content.palettes.PalettesColor;
import javax.annotation.ParametersAreNonnullByDefault;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.UseAnim;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

@ParametersAreNonnullByDefault
public class PaintBrushItem extends Item {
   public PaintBrushItem(Properties properties) {
      super(properties);
   }

   public InteractionResult useOn(UseOnContext context) {
      Player player = context.getPlayer();
      Level level = context.getLevel();
      BlockPos clickedPos = context.getClickedPos();
      if (context.getHand() != InteractionHand.MAIN_HAND) {
         return InteractionResult.PASS;
      }

      if (player == null) {
         return InteractionResult.PASS;
      }

      ItemStack offhandStack = player.getOffhandItem();
      if (offhandStack.getItem() instanceof PaintPitcherItem paintPitcher) {
         BlockState var10 = level.getBlockState(clickedPos);
         PalettesColor pitcherColor = paintPitcher.getColor();
         if (pitcherColor == null) {
            return InteractionResult.PASS;
         }

         RepaintingTarget target = RepaintingTarget.get(level, clickedPos, var10);
         if (target == null) {
            return InteractionResult.PASS;
         }

         if (target.getColor() == pitcherColor) {
            return InteractionResult.PASS;
         }

         if (level.isClientSide) {
            return InteractionResult.SUCCESS;
         }

         if (!target.repaint(pitcherColor)) {
            return InteractionResult.FAIL;
         }

         PaintPitcherItem.usePaint(player, InteractionHand.OFF_HAND);
         player.getMainHandItem().hurtAndBreak(1, player, EquipmentSlot.MAINHAND);
         return InteractionResult.SUCCESS;
      } else {
         return InteractionResult.PASS;
      }
   }

   public UseAnim getUseAnimation(ItemStack stack) {
      return UseAnim.BRUSH;
   }
}
