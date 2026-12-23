package net.geforcemods.securitycraft.blocks.reinforced;

import net.geforcemods.securitycraft.SCContent;
import net.geforcemods.securitycraft.api.IReinforcedBlock;
import net.geforcemods.securitycraft.blockentities.ReinforcedCauldronBlockEntity;
import net.geforcemods.securitycraft.blocks.OwnableBlock;
import net.geforcemods.securitycraft.util.BlockUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.cauldron.CauldronInteraction.InteractionMap;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.ItemInteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.ItemLike;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import net.minecraft.world.level.biome.Biome.Precipitation;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.EntityBlock;
import net.minecraft.world.level.block.LayeredCauldronBlock;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.level.gameevent.GameEvent.Context;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.shapes.CollisionContext;
import net.minecraft.world.phys.shapes.EntityCollisionContext;
import net.minecraft.world.phys.shapes.Shapes;
import net.minecraft.world.phys.shapes.VoxelShape;

public class ReinforcedLayeredCauldronBlock extends LayeredCauldronBlock implements IReinforcedBlock, EntityBlock {
   private final Block vanillaBlock;
   private final float destroyTimeForOwner;

   public ReinforcedLayeredCauldronBlock(Precipitation precipitation, InteractionMap interactions, Properties properties, Block vanillaBlock) {
      super(precipitation, interactions, OwnableBlock.withReinforcedDestroyTime(properties));
      this.vanillaBlock = vanillaBlock;
      this.destroyTimeForOwner = OwnableBlock.getStoredDestroyTime();
   }

   public float getDestroyProgress(BlockState state, Player player, BlockGetter level, BlockPos pos) {
      return BlockUtils.getDestroyProgress(
         (x$0, x$1, x$2, x$3) -> super.getDestroyProgress(x$0, x$1, x$2, x$3), this.destroyTimeForOwner, state, player, level, pos
      );
   }

   public VoxelShape getCollisionShape(BlockState state, BlockGetter level, BlockPos pos, CollisionContext collisionContext) {
      if (!(collisionContext instanceof EntityCollisionContext ctx && ctx.getEntity() != null && ctx.getEntity() instanceof Player player)) {
         return SHAPE;
      } else {
         return level.getBlockEntity(pos) instanceof ReinforcedCauldronBlockEntity be && be.isAllowedToInteract(player) ? SHAPE : Shapes.block();
      }
   }

   public ItemInteractionResult useItemOn(ItemStack stack, BlockState state, Level level, BlockPos pos, Player player, InteractionHand hand, BlockHitResult hit) {
      return level.getBlockEntity(pos) instanceof ReinforcedCauldronBlockEntity be && be.isAllowedToInteract(player)
         ? super.useItemOn(stack, state, level, pos, player, hand, hit)
         : ItemInteractionResult.PASS_TO_DEFAULT_BLOCK_INTERACTION;
   }

   public static void lowerFillLevel(BlockState state, Level level, BlockPos pos) {
      int fillLevel = (Integer)state.getValue(LEVEL) - 1;
      BlockState newState = fillLevel == 0
         ? ((ReinforcedCauldronBlock)SCContent.REINFORCED_CAULDRON.get()).defaultBlockState()
         : (BlockState)state.setValue(LEVEL, fillLevel);
      ReinforcedCauldronBlock.updateBlockState(level, pos, newState);
      level.gameEvent(GameEvent.BLOCK_CHANGE, pos, Context.of(newState));
   }

   public void handleEntityOnFireInside(BlockState state, Level level, BlockPos pos) {
      lowerFillLevel(state, level, pos);
   }

   @Override
   public Block getVanillaBlock() {
      return this.vanillaBlock;
   }

   public BlockEntity newBlockEntity(BlockPos pos, BlockState state) {
      return new ReinforcedCauldronBlockEntity(pos, state);
   }

   public ItemStack getCloneItemStack(BlockState state, HitResult target, LevelReader level, BlockPos pos, Player player) {
      return new ItemStack((ItemLike)SCContent.REINFORCED_CAULDRON.get());
   }
}
