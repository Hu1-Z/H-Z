package net.geforcemods.securitycraft.blocks.reinforced;

import java.util.function.BiConsumer;
import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.api.OwnableBlockEntity;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.SnowyDirtBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.levelgen.feature.configurations.TreeConfiguration;
import net.neoforged.neoforge.common.NeoForge;
import net.neoforged.neoforge.common.util.TriState;

public class ReinforcedSnowyDirtBlock extends SnowyDirtBlock implements IReinforcedBlock, EntityBlock {
   private Block vanillaBlock;
   private final float destroyTimeForOwner;

   public ReinforcedSnowyDirtBlock(Properties properties, Block vB) {
      super(OwnableBlock.withReinforcedDestroyTime(properties));
      this.vanillaBlock = vB;
      this.destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return BlockUtils.getDestroyProgress(
         (x$0, x$1, x$2, x$3) -> super.getDestroyProgress(x$0, x$1, x$2, x$3), this.destroyTimeForOwner, state, player, level, pos
      );
   }

   public void animateTick(BlockState state, Level level, BlockPos pos, RandomSource rand) {
      if (this == SCContent.REINFORCED_MYCELIUM.get()) {
         Blocks.MYCELIUM.animateTick(state, level, pos, rand);
      }
   }

   public TriState canSustainPlant(BlockState state, BlockGetter level, BlockPos pos, Direction facing, BlockState plant) {
      return ((BaseReinforcedBlock)SCContent.REINFORCED_DIRT.get()).canSustainPlant(state, level, pos, facing, plant);
   }

   public boolean onTreeGrow(
      BlockState state, LevelReader level, BiConsumer<BlockPos, BlockState> placeFunction, RandomSource randomSource, BlockPos pos, TreeConfiguration config
   ) {
      return true;
   }

   @Override
   public Block getVanillaBlock() {
      return this.vanillaBlock;
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (placer instanceof Player player) {
         NeoForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
      }
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new OwnableBlockEntity(pos, state);
   }
}
