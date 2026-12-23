package net.geforcemods.securitycraft.blocks;

import net.geforcemods.securitycraft.blockentities.KeyPanelBlockEntity;
import net.geforcemods.securitycraft.util.PlayerUtils;
import net.geforcemods.securitycraft.util.Utils;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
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

public class KeyPanelBlock extends AbstractPanelBlock {
   public static final VoxelShape FLOOR_NS = Block.box(2.0, 0.0, 1.0, 14.0, 1.0, 15.0);
   public static final VoxelShape FLOOR_EW = Block.box(1.0, 0.0, 2.0, 15.0, 1.0, 14.0);
   public static final VoxelShape CEILING_NS = Block.box(2.0, 15.0, 1.0, 14.0, 16.0, 15.0);
   public static final VoxelShape CEILING_EW = Block.box(1.0, 15.0, 2.0, 15.0, 16.0, 14.0);
   public static final VoxelShape WALL_N = Block.box(2.0, 1.0, 15.0, 14.0, 15.0, 16.0);
   public static final VoxelShape WALL_E = Block.box(0.0, 1.0, 2.0, 1.0, 15.0, 14.0);
   public static final VoxelShape WALL_S = Block.box(2.0, 1.0, 0.0, 14.0, 15.0, 1.0);
   public static final VoxelShape WALL_W = Block.box(15.0, 1.0, 2.0, 16.0, 15.0, 14.0);

   public KeyPanelBlock(Properties properties) {
      super(properties);
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult hit) {
      KeyPanelBlockEntity be = (KeyPanelBlockEntity)level.getBlockEntity(pos);
      if ((Boolean)state.getValue(POWERED) && be.getSignalLength() > 0) {
         return InteractionResult.PASS;
      }

      if (!level.isClientSide) {
         if (be.isDisabled()) {
            player.displayClientMessage(Utils.localize("gui.securitycraft:scManual.disabled"), true);
         } else if (be.verifyPasscodeSet(level, pos, be, player)) {
            if (be.isDenied(player)) {
               if (be.sendsDenylistMessage()) {
                  PlayerUtils.sendMessageToPlayer(
                     player, Utils.localize(this.getDescriptionId()), Utils.localize("messages.securitycraft:module.onDenylist"), ChatFormatting.RED
                  );
               }
            } else if (be.isAllowed(player)) {
               if (be.sendsAllowlistMessage()) {
                  PlayerUtils.sendMessageToPlayer(
                     player, Utils.localize(this.getDescriptionId()), Utils.localize("messages.securitycraft:module.onAllowlist"), ChatFormatting.GREEN
                  );
               }

               this.activate(state, level, pos, be.getSignalLength());
            } else {
               be.openPasscodeGUI(level, pos, player);
            }
         }
      }

      return InteractionResult.SUCCESS;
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

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext ctx) {
      return Shapes.empty();
   }

   @Override
   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new KeyPanelBlockEntity(pos, state);
   }
}
