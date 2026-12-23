package net.geforcemods.securitycraft.items;

import java.util.List;
import java.util.Objects;
import net.geforcemods.securitycraft.ClientHandler;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDisguisable;
import net.geforcemods.securitycraft.api.ILockable;
import net.geforcemods.securitycraft.api.IOwnable;
import net.geforcemods.securitycraft.blocks.SonicSecuritySystemBlock;
import net.geforcemods.securitycraft.components.GlobalPositions;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.GlobalPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.Properties;
import net.minecraft.world.item.Item.TooltipContext;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;

public class SonicSecuritySystemItem extends BlockItem {
   public static final GlobalPositions DEFAULT_POSITIONS = GlobalPositions.sized(30);

   public SonicSecuritySystemItem(Properties properties) {
      super((Block)SCContent.SONIC_SECURITY_SYSTEM.get(), properties);
   }

   public InteractionResult onItemUseFirst(ItemStack stack, UseOnContext ctx) {
      Level level = ctx.getLevel();
      Player player = ctx.getPlayer();
      if (!player.isShiftKeyDown()) {
         BlockPos pos = ctx.getClickedPos();
         BlockEntity be = level.getBlockEntity(pos);
         if (be instanceof ILockable) {
            if (be instanceof IOwnable ownable && !ownable.isOwnedBy(player)) {
               if (!(be.getBlockState().getBlock() instanceof IDisguisable) || !IDisguisable.getDisguisedBlockState(be).isPresent()) {
                  PlayerUtils.sendMessageToPlayer(
                     player,
                     Utils.localize(((SonicSecuritySystemBlock)SCContent.SONIC_SECURITY_SYSTEM.get()).getDescriptionId()),
                     Utils.localize("messages.securitycraft:notOwned", ownable.getOwner().getName()),
                     ChatFormatting.GREEN
                  );
                  return InteractionResult.SUCCESS;
               }
            } else {
               GlobalPositions positions = (GlobalPositions)stack.get(SCContent.SSS_LINKED_BLOCKS);
               if (positions != null) {
                  GlobalPos globalPos = new GlobalPos(level.dimension(), pos);
                  if (positions.remove(SCContent.SSS_LINKED_BLOCKS, stack, globalPos)) {
                     PlayerUtils.sendMessageToPlayer(
                        player,
                        Utils.localize(((SonicSecuritySystemBlock)SCContent.SONIC_SECURITY_SYSTEM.get()).getDescriptionId()),
                        Utils.localize(
                           "messages.securitycraft:sonic_security_system.blockUnlinked",
                           Utils.localize(level.getBlockState(pos).getBlock().getDescriptionId()),
                           pos
                        ),
                        ChatFormatting.GREEN
                     );
                  } else {
                     if (!positions.add(SCContent.SSS_LINKED_BLOCKS, stack, globalPos)) {
                        PlayerUtils.sendMessageToPlayer(
                           player,
                           Utils.localize(((SonicSecuritySystemBlock)SCContent.SONIC_SECURITY_SYSTEM.get()).getDescriptionId()),
                           Utils.localize("messages.securitycraft:sonic_security_system.linkMaxReached", 30),
                           ChatFormatting.DARK_RED
                        );
                        return InteractionResult.FAIL;
                     }

                     PlayerUtils.sendMessageToPlayer(
                        player,
                        Utils.localize(((SonicSecuritySystemBlock)SCContent.SONIC_SECURITY_SYSTEM.get()).getDescriptionId()),
                        Utils.localize(
                           "messages.securitycraft:sonic_security_system.blockLinked",
                           Utils.localize(level.getBlockState(pos).getBlock().getDescriptionId()),
                           pos
                        ),
                        ChatFormatting.GREEN
                     );
                  }

                  return InteractionResult.SUCCESS;
               }
            }
         }
      }

      GlobalPositions sssLinkedBlocks = (GlobalPositions)stack.get(SCContent.SSS_LINKED_BLOCKS);
      if (sssLinkedBlocks != null && sssLinkedBlocks.isEmpty()) {
         PlayerUtils.sendMessageToPlayer(
            player,
            Utils.localize(((SonicSecuritySystemBlock)SCContent.SONIC_SECURITY_SYSTEM.get()).getDescriptionId()),
            Utils.localize("messages.securitycraft:sonic_security_system.notLinked"),
            ChatFormatting.DARK_RED
         );
         return InteractionResult.FAIL;
      } else {
         return InteractionResult.PASS;
      }
   }

   public InteractionResultHolder<ItemStack> use(Level level, Player player, InteractionHand hand) {
      if (level.isClientSide) {
         ClientHandler.displaySSSItemScreen(player.getItemInHand(hand));
      }

      return InteractionResultHolder.success(player.getItemInHand(hand));
   }

   public void appendHoverText(ItemStack stack, TooltipContext ctx, List<Component> tooltip, TooltipFlag flag) {
      GlobalPositions sssLinkedBlocks = (GlobalPositions)stack.get(SCContent.SSS_LINKED_BLOCKS);
      if (sssLinkedBlocks != null) {
         long numOfLinkedBlocks = sssLinkedBlocks.positions().stream().filter(Objects::nonNull).count();
         if (numOfLinkedBlocks > 0L) {
            tooltip.add(Utils.localize("tooltip.securitycraft:sonicSecuritySystem.linkedTo", numOfLinkedBlocks).withStyle(Utils.GRAY_STYLE));
         }
      }
   }
}
