package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.Owner;
import net.geforcemods.securitycraft.blockentities.KeycardLockBlockEntity;
import net.geforcemods.securitycraft.components.KeycardData;
import net.geforcemods.securitycraft.components.OwnerData;
import net.geforcemods.securitycraft.items.KeycardItem;
import net.geforcemods.securitycraft.items.UniversalKeyChangerItem;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.TeamUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class KeycardLockBlock extends AbstractPanelBlock {
   public static final VoxelShape FLOOR_NS = Block.box(4.0, 0.0, 3.0, 12.0, 3.0, 13.0);
   public static final VoxelShape FLOOR_EW = Block.box(3.0, 0.0, 4.0, 13.0, 3.0, 12.0);
   public static final VoxelShape CEILING_NS = Block.box(4.0, 13.0, 3.0, 12.0, 16.0, 13.0);
   public static final VoxelShape CEILING_EW = Block.box(3.0, 13.0, 4.0, 13.0, 16.0, 12.0);
   public static final VoxelShape WALL_N = Block.box(4.0, 3.0, 13.0, 12.0, 13.0, 16.0);
   public static final VoxelShape WALL_E = Block.box(0.0, 3.0, 4.0, 3.0, 13.0, 12.0);
   public static final VoxelShape WALL_S = Block.box(4.0, 3.0, 0.0, 12.0, 13.0, 3.0);
   public static final VoxelShape WALL_W = Block.box(13.0, 3.0, 4.0, 16.0, 13.0, 12.0);

   public KeycardLockBlock(Properties properties) {
      super(properties);
   }

   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      return KeycardReaderBlock.useItemOn(
         stack,
         state,
         level,
         pos,
         player,
         hand,
         be -> {
            if (!be.isSetUp()) {
               PlayerUtils.sendMessageToPlayer(
                  player, Utils.localize(this.getDescriptionId()), Utils.localize("messages.securitycraft:keycard_lock.not_set_up"), ChatFormatting.RED
               );
            } else if (!(stack.getItem() instanceof KeycardItem)) {
               if (stack.getItem() instanceof UniversalKeyChangerItem) {
                  if (be.isOwnedBy(player)) {
                     stack.hurtAndBreak(1, player, LivingEntity.getSlotForHand(hand));
                     be.reset();
                     PlayerUtils.sendMessageToPlayer(
                        player, Utils.localize(this.getDescriptionId()), Utils.localize("messages.securitycraft:keycard_lock.reset"), ChatFormatting.GREEN
                     );
                  } else {
                     PlayerUtils.sendMessageToPlayer(
                        player,
                        Utils.localize(this.getDescriptionId()),
                        Utils.localize("messages.securitycraft:notOwned", be.getOwner().getName()),
                        ChatFormatting.RED
                     );
                  }
               }
            } else {
               KeycardData keycardData = (KeycardData)stack.get(SCContent.KEYCARD_DATA);
               if (keycardData == null) {
                  PlayerUtils.sendMessageToPlayer(
                     player,
                     Utils.localize(this.getDescriptionId()),
                     Utils.localize("messages.securitycraft:keycard_lock.unlinked_keycard"),
                     ChatFormatting.RED
                  );
               } else {
                  Owner keycardOwner = ((OwnerData)stack.getOrDefault(SCContent.OWNER_DATA, OwnerData.DEFAULT)).toOwner();
                  if (!TeamUtils.areOnSameTeam(be.getOwner(), keycardOwner) || !be.getOwner().getUUID().equals(keycardOwner.getUUID())) {
                     PlayerUtils.sendMessageToPlayer(
                        player,
                        Utils.localize(this.getDescriptionId()),
                        Utils.localize("messages.securitycraft:keycard_lock.different_owner"),
                        ChatFormatting.RED
                     );
                  }
               }
            }
         }
      );
   }

   public VoxelShape getShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return switch ((AttachFace)state.getValue(FACE)) {
         case FLOOR -> {
            switch ((Direction)state.getValue(FACING)) {
               case NORTH:
               case SOUTH:
                  yield FLOOR_NS;
               case EAST:
               case WEST:
                  yield FLOOR_EW;
               default:
                  yield Shapes.empty();
            }
         }
         case CEILING -> {
            switch ((Direction)state.getValue(FACING)) {
               case NORTH:
               case SOUTH:
                  yield CEILING_NS;
               case EAST:
               case WEST:
                  yield CEILING_EW;
               default:
                  yield Shapes.empty();
            }
         }
         case WALL -> {
            switch ((Direction)state.getValue(FACING)) {
               case NORTH:
                  yield WALL_N;
               case SOUTH:
                  yield WALL_S;
               case EAST:
                  yield WALL_E;
               case WEST:
                  yield WALL_W;
               default:
                  yield Shapes.empty();
            }
         }
         default -> throw new MatchException(null, null);
      };
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new KeycardLockBlockEntity(pos, state);
   }
}
