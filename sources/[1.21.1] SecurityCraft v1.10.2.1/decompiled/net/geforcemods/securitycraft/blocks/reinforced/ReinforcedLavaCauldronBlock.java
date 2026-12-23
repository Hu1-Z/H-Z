package net.geforcemods.securitycraft.blocks.reinforced;

import net.geforcemods.securitycraft.SCContent;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.HitResult;

public class ReinforcedLavaCauldronBlock extends ReinforcedCauldronBlock {
   public ReinforcedLavaCauldronBlock(Properties properties) {
      super(properties, ReinforcedCauldronBlock.IReinforcedCauldronInteraction.LAVA);
   }

   protected double getContentHeight(BlockState state) {
      return 0.9375;
   }

   @Override
   public boolean isFull(BlockState state) {
      return true;
   }

   public void entityInside(BlockState state, Level level, BlockPos pos, Entity entity) {
      if (this.isEntityInsideContent(state, pos, entity)) {
         entity.lavaHurt();
      }
   }

   public int getAnalogOutputSignal(BlockState state, Level level, BlockPos pos) {
      return 3;
   }

   @Override
   public Block getVanillaBlock() {
      return Blocks.LAVA_CAULDRON;
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return new ItemStack((ItemLike)SCContent.REINFORCED_CAULDRON.get());
   }
}
