package net.geforcemods.securitycraft.misc;

import java.util.ArrayList;
import java.util.List;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IDoorActivator;
import net.geforcemods.securitycraft.blocks.SecurityCameraBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Direction.Axis;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.AttachFace;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;

public class CommonDoorActivator implements IDoorActivator {
   private static final List<Block> BLOCKS = new ArrayList<>(
      List.of(
         (Block)SCContent.BLOCK_CHANGE_DETECTOR.get(),
         (Block)SCContent.KEYCARD_LOCK.get(),
         (Block)SCContent.KEYCARD_READER.get(),
         (Block)SCContent.KEYPAD.get(),
         (Block)SCContent.KEY_PANEL_BLOCK.get(),
         (Block)SCContent.LASER_BLOCK.get(),
         (Block)SCContent.PANIC_BUTTON.get(),
         (Block)SCContent.PORTABLE_RADAR.get(),
         (Block)SCContent.REINFORCED_LEVER.get(),
         (Block)SCContent.REINFORCED_OBSERVER.get(),
         (Block)SCContent.RETINAL_SCANNER.get(),
         (Block)SCContent.RIFT_STABILIZER.get(),
         (Block)SCContent.SECURE_TRADING_STATION.get(),
         (Block)SCContent.SECURITY_CAMERA.get(),
         (Block)SCContent.SONIC_SECURITY_SYSTEM.get()
      )
   );

   public static boolean addActivator(Block block) {
      return BLOCKS.contains(block) ? false : BLOCKS.add(block);
   }

   @Override
   public boolean isPowering(Level level, BlockPos pos, BlockState state, BlockEntity be, Direction direction, int distance) {
      if (!(Boolean)state.getValue(BlockStateProperties.POWERED)) {
         return false;
      }

      if (distance == 2) {
         if (state.hasProperty(BlockStateProperties.ATTACH_FACE) && state.hasProperty(BlockStateProperties.HORIZONTAL_FACING)) {
            Axis offsetAxis = direction.getAxis();
            Direction facing = (Direction)state.getValue(BlockStateProperties.HORIZONTAL_FACING);
            AttachFace attachFace = (AttachFace)state.getValue(BlockStateProperties.ATTACH_FACE);
            switch (offsetAxis) {
               case X:
               case Z:
                  if (attachFace != AttachFace.WALL || direction != facing) {
                     return false;
                  }
                  break;
               case Y:
                  if (direction == Direction.UP && attachFace != AttachFace.FLOOR || direction == Direction.DOWN && attachFace != AttachFace.CEILING) {
                     return false;
                  }
            }
         } else {
            if (state.hasProperty(BlockStateProperties.FACING)) {
               return state.getValue(BlockStateProperties.FACING) == direction;
            }

            if (state.hasProperty(SecurityCameraBlock.FACING)) {
               return state.getValue(SecurityCameraBlock.FACING) == direction;
            }
         }
      }

      return true;
   }

   @Override
   public List<Block> getBlocks() {
      return BLOCKS;
   }
}
