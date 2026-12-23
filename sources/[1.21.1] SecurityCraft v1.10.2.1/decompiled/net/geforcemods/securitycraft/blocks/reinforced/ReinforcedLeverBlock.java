package net.geforcemods.securitycraft.blocks.reinforced;

import java.util.function.BiConsumer;
import net.geforcemods.securitycraft.ConfigHandler;
import net.geforcemods.securitycraft.api.IModuleInventory;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blockentities.AllowlistOnlyBlockEntity;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.misc.OwnershipEvent;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Explosion;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LeverBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.phys.BlockHitResult;
import net.neoforged.neoforge.common.NeoForge;

public class ReinforcedLeverBlock extends LeverBlock implements IReinforcedBlock, EntityBlock {
   private final float destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();

   public ReinforcedLeverBlock(Properties properties) {
      super(OwnableBlock.withReinforcedDestroyTime(properties));
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return BlockUtils.getDestroyProgress(
         (x$0, x$1, x$2, x$3) -> super.getDestroyProgress(x$0, x$1, x$2, x$3), this.destroyTimeForOwner, state, player, level, pos
      );
   }

   public void onExplosionHit(BlockState state, Level level, BlockPos pos, Explosion explosion, BiConsumer<ItemStack, BlockPos> dropConsumer) {
      if (!explosion.canTriggerBlocks()) {
         super.onExplosionHit(state, level, pos, explosion, dropConsumer);
      }
   }

   public InteractionResult useWithoutItem(BlockState state, Level level, BlockPos pos, Player player, BlockHitResult result) {
      return this.isAllowedToPress((AllowlistOnlyBlockEntity)level.getBlockEntity(pos), player)
         ? super.useWithoutItem(state, level, pos, player, result)
         : InteractionResult.FAIL;
   }

   public BlockState playerWillDestroy(Level level, BlockPos pos, BlockState state, Player player) {
      if (player.isCreative() && level.getBlockEntity(pos) instanceof IModuleInventory inv) {
         inv.getInventory().clear();
      }

      return super.playerWillDestroy(level, pos, state, player);
   }

   public void onRemove(BlockState state, Level level, BlockPos pos, BlockState newState, boolean isMoving) {
      if (!state.is(newState.getBlock())) {
         if (!(Boolean)ConfigHandler.SERVER.vanillaToolBlockBreaking.get() && level.getBlockEntity(pos) instanceof IModuleInventory inv) {
            inv.dropAllModules();
         }

         if (!isMoving && (Boolean)state.getValue(POWERED)) {
            level.updateNeighborsAt(pos, this);
            level.updateNeighborsAt(pos.relative(getConnectedDirection(state).getOpposite()), this);
         }
      }

      super.onRemove(state, level, pos, newState, isMoving);
   }

   public boolean isAllowedToPress(AllowlistOnlyBlockEntity be, Player entity) {
      return be.isOwnedBy(entity) || be.isAllowed(entity);
   }

   @Override
   public Block getVanillaBlock() {
      return Blocks.LEVER;
   }

   public void setPlacedBy(Level level, BlockPos pos, BlockState state, LivingEntity placer, ItemStack stack) {
      if (placer instanceof Player player) {
         NeoForge.EVENT_BUS.post(new OwnershipEvent(level, pos, player));
      }
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new AllowlistOnlyBlockEntity(pos, state);
   }
}
