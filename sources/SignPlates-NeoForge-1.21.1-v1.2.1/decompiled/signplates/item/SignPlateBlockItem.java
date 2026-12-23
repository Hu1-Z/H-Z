package signplates.item;

import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import signplates.PlateAppearance;
import signplates.PlateCatalog;
import signplates.PlateStyle;
import signplates.PlateWax;
import signplates.SignPlatesConfig;
import signplates.block.PlateBlock;
import signplates.block.PlateBlockEntity;

public class SignPlateBlockItem extends BlockItem {
   public SignPlateBlockItem(Block block, Properties properties) {
      super(block, properties);
   }

   public Component getName(ItemStack stack) {
      int symbol = PlateStyle.appearance(stack).symbol();
      return Component.translatable(symbol == 0 ? "block.sign_plates.sign_plate" : "block.sign_plates.plate_" + PlateCatalog.SYMBOLS.get(symbol));
   }

   public InteractionResult place(BlockPlaceContext context) {
      PlateAppearance appearance = PlateStyle.appearance(context.getItemInHand());
      boolean waxed = PlateWax.isWaxed(context.getItemInHand());
      InteractionResult result = super.place(context);
      if (result.consumesAction()
         && !context.getLevel().isClientSide()
         && context.getLevel().getBlockEntity(context.getClickedPos()) instanceof PlateBlockEntity plate) {
         plate.update(appearance);
         BlockState placed = context.getLevel().getBlockState(context.getClickedPos());
         context.getLevel().setBlock(context.getClickedPos(), (BlockState)placed.setValue(PlateBlock.WAXED, waxed), 3);
      }

      return result;
   }

   public void appendHoverText(ItemStack stack, TooltipContext context, List<Component> tooltip, TooltipFlag flag) {
      super.appendHoverText(stack, context, tooltip, flag);
      if (SignPlatesConfig.showTooltips()) {
         if (!Screen.hasShiftDown()) {
            tooltip.add(Component.translatable("tooltip.sign_plates.hold_shift").withStyle(ChatFormatting.GOLD));
         } else {
            tooltip.add(Component.translatable("tooltip.sign_plates.wax_hint").withStyle(ChatFormatting.GRAY));
            if (PlateWax.isWaxed(stack)) {
               tooltip.add(Component.translatable("tooltip.sign_plates.waxed").withStyle(ChatFormatting.GRAY));
            }

            boolean blank = PlateStyle.appearance(stack).symbol() == 0;
            if (blank) {
               tooltip.add(Component.translatable("tooltip.sign_plates.blank_edit").withStyle(ChatFormatting.GRAY));
               tooltip.add(Component.translatable("tooltip.sign_plates.blank_style").withStyle(ChatFormatting.GRAY));
            } else {
               tooltip.add(Component.translatable("tooltip.sign_plates.symbol_origin").withStyle(ChatFormatting.GRAY));
            }
         }
      }
   }
}
